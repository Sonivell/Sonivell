package com.juscelino.sonivell.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import android.os.Bundle
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.juscelino.sonivell.MainActivity
import com.juscelino.sonivell.R
import com.juscelino.sonivell.playback.PlaybackService
import com.juscelino.sonivell.ui.components.capaGeradaEmImagem
import com.juscelino.sonivell.ui.components.corDaCapaGerada
import com.juscelino.sonivell.ui.components.dominant
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.corDeBloco
import java.util.concurrent.Executors
import kotlin.math.ceil

/** Widget grande (4×2): capa, título, artista e anterior / tocar / próxima. */
class SonivellWidgetLarge : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = SonivellWidgets.refresh(context)

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, opcoes: Bundle) = SonivellWidgets.refresh(context)
}

/** Widget compacto (2×2): capa, título e tocar/pausar. */
class SonivellWidgetSmall : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = SonivellWidgets.refresh(context)

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, opcoes: Bundle) = SonivellWidgets.refresh(context)
}

/**
 * Toques nos botões do widget: conecta à sessão do player por um instante e manda o comando.
 * Assim o comando chega mesmo com o app fechado (o serviço sobe e continua de onde parou).
 */
class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pending = goAsync()
        val app = context.applicationContext
        val token = SessionToken(app, ComponentName(app, PlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        future.addListener({
            val controller = runCatching { future.get() }.getOrNull()
            if (controller != null) {
                when (action) {
                    ACTION_TOGGLE -> {
                        if (controller.mediaItemCount == 0) openApp(app)
                        else if (controller.isPlaying) controller.pause() else controller.play()
                    }
                    ACTION_NEXT -> controller.seekToNextMediaItem()
                    ACTION_PREVIOUS -> controller.seekToPrevious()
                }
                controller.release()
            } else {
                openApp(app)
            }
            pending.finish()
        }, MoreExecutors.directExecutor())
    }

    /** Sem nada na fila não há o que tocar: abre o app (quando o sistema deixa). */
    private fun openApp(context: Context) {
        runCatching { context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    companion object {
        const val ACTION_TOGGLE = "com.juscelino.sonivell.widget.TOGGLE"
        const val ACTION_NEXT = "com.juscelino.sonivell.widget.NEXT"
        const val ACTION_PREVIOUS = "com.juscelino.sonivell.widget.PREVIOUS"
    }
}

/** Estado mostrado nos widgets, guardado para redesenhar sem o serviço rodando. */
object SonivellWidgets {
    private const val PREFS = "sonivell_widget"
    private val io = Executors.newSingleThreadExecutor()

    /** Chamado pelo serviço quando a faixa ou o tocar/pausar mudam. */
    fun publish(context: Context, title: String?, artist: String?, album: String?, artUri: Uri?, playing: Boolean) {
        val app = context.applicationContext
        app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("title", title)
            .putString("artist", artist)
            .putString("album", album)
            .putString("art", artUri?.toString())
            .putBoolean("playing", playing)
            .apply()
        refresh(app)
        com.juscelino.sonivell.system.PlayTileService.refresh(app)
    }

    /** Redesenha todos os widgets com o último estado salvo. A capa é lida fora da thread principal. */
    fun refresh(context: Context) {
        val app = context.applicationContext
        val manager = AppWidgetManager.getInstance(app)
        val large = manager.getAppWidgetIds(ComponentName(app, SonivellWidgetLarge::class.java))
        val small = manager.getAppWidgetIds(ComponentName(app, SonivellWidgetSmall::class.java))
        if (large.isEmpty() && small.isEmpty()) return
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val faixa = Faixa(
            prefs.getString("title", null), prefs.getString("artist", null), prefs.getString("album", null),
            prefs.getString("art", null)?.let(Uri::parse), prefs.getBoolean("playing", false),
        )
        io.execute {
            val capa = faixa.arte?.let { loadCover(app, it) }
            large.forEach { id -> manager.updateAppWidget(id, grande(app, faixa, capa, manager.getAppWidgetOptions(id))) }
            small.forEach { id -> manager.updateAppWidget(id, compacto(app, faixa, capa, manager.getAppWidgetOptions(id))) }
        }
    }

    internal class Faixa(val titulo: String?, val artista: String?, val album: String?, val arte: Uri?, val tocando: Boolean)

    /** Um bloco na cor da capa: capa à esquerda; nome, artista e botões à direita. */
    internal fun grande(context: Context, f: Faixa, capa: Bitmap?, tamanho: Bundle): RemoteViews {
        val largura = tamanho.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0).takeIf { it > 0 } ?: 320
        val altura = tamanho.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0).takeIf { it > 0 } ?: 160
        // Em pé sobra a altura menos as folgas; num widget estreito a capa cede lugar aos botões (180 dp).
        val lado = minOf(124, altura - 36, largura - 36 - 16 - 172).coerceAtLeast(0)
        return base(context, R.layout.widget_large, f, capa, lado, 28f).apply {
            val nome = f.titulo ?: context.getString(R.string.widget_idle_title)
            setImageViewBitmap(R.id.widget_nome, nomeEmImagem(context, nome, largura - 36 - (if (lado >= CAPA_MINIMA) lado + 16 else 0)))
            setContentDescription(R.id.widget_nome, nome)
            setTextViewText(R.id.widget_artist, if (f.titulo == null) context.getString(R.string.widget_idle_sub) else f.artista.orEmpty())
            // Baixo demais para tudo: o artista sai e as folgas encolhem, para os botões não serem cortados.
            val baixo = altura < 150
            val dp = context.resources.displayMetrics.density
            val lados = (18 * dp).toInt()
            val folga = ((if (baixo) 6 else 18) * dp).toInt()
            setViewVisibility(R.id.widget_artist, if (baixo) View.GONE else View.VISIBLE)
            setViewPadding(R.id.widget_conteudo, lados, folga, lados, folga)
            setViewPadding(R.id.widget_botoes, 0, ((if (baixo) 2 else 12) * dp).toInt(), 0, 0)
            setViewPadding(R.id.widget_coluna, if (lado >= CAPA_MINIMA) (16 * dp).toInt() else 0, 0, 0, 0)
            setOnClickPendingIntent(R.id.widget_next, action(context, WidgetActionReceiver.ACTION_NEXT, 2))
            setOnClickPendingIntent(R.id.widget_prev, action(context, WidgetActionReceiver.ACTION_PREVIOUS, 3))
        }
    }

    /** Quadrado com capa, nome e tocar. Quem deixou o widget com uma linha de altura vê tudo lado a lado. */
    internal fun compacto(context: Context, f: Faixa, capa: Bitmap?, tamanho: Bundle): RemoteViews {
        val altura = tamanho.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0).takeIf { it > 0 } ?: 176
        val views = if (altura < 130) base(context, R.layout.widget_small_row, f, capa, minOf(48, altura - 12), 14f)
        else base(context, R.layout.widget_small, f, capa, minOf(76, altura - 32 - 48 - 8), 22f)
        return views.apply { setTextViewText(R.id.widget_title, f.titulo ?: context.getString(R.string.widget_idle_title)) }
    }

    /** O que os widgets têm em comum: a cor do bloco, a capa de [lado] dp e o botão de tocar. */
    private fun base(context: Context, layout: Int, f: Faixa, capa: Bitmap?, lado: Int, canto: Float) = RemoteViews(context.packageName, layout).apply {
        val album = f.album?.takeIf { it.isNotBlank() } ?: f.titulo.orEmpty()
        val cor = when {
            f.titulo == null -> Bloco.Lima
            capa != null -> corDeBloco(dominant(Bitmap.createScaledBitmap(capa, 48, 48, true)))
            else -> corDaCapaGerada(f.artista.orEmpty())
        }.let(::corDeBloco)
        setInt(R.id.widget_fundo, "setColorFilter", cor.toArgb())
        if (lado >= CAPA_MINIMA) {
            val px = (lado * context.resources.displayMetrics.density).toInt()
            // Antes da primeira música, o ícone do app faz as vezes da capa.
            val imagem = if (f.titulo == null) ContextCompat.getDrawable(context, R.mipmap.ic_launcher)?.toBitmap(px, px)?.apply { density = context.resources.displayMetrics.densityDpi }
            else arredondar(context, capa ?: capaGeradaEmImagem(album, f.artista.orEmpty(), px), px, canto)
            setImageViewBitmap(R.id.widget_cover, imagem)
            setViewVisibility(R.id.widget_cover, View.VISIBLE)
        } else {
            setViewVisibility(R.id.widget_cover, View.GONE)
        }
        setImageViewResource(R.id.widget_play, if (f.tocando) R.drawable.ic_w_pause else R.drawable.ic_w_play)
        setContentDescription(R.id.widget_play, context.getString(if (f.tocando) R.string.cd_pause else R.string.cd_play))
        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        // Sem faixa ainda (app nunca tocou nada): o botão abre o app em vez de tentar tocar.
        setOnClickPendingIntent(R.id.widget_play, if (f.titulo == null) open else action(context, WidgetActionReceiver.ACTION_TOGGLE, 1))
        setOnClickPendingIntent(R.id.widget_root, open)
    }

    private fun action(context: Context, action: String, code: Int): PendingIntent = PendingIntent.getBroadcast(
        context, code,
        Intent(context, WidgetActionReceiver::class.java).setAction(action),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /** O nome da música na fonte dos títulos, numa linha de até [larguraDp]. */
    private fun nomeEmImagem(context: Context, nome: String, larguraDp: Int): Bitmap {
        val metrics = context.resources.displayMetrics
        val pincel = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = ResourcesCompat.getFont(context, R.font.bricolage_titulo)
            textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 24f, metrics)
            letterSpacing = -0.03f
            color = Bloco.Tinta.toArgb()
        }
        val texto = TextUtils.ellipsize(nome, pincel, larguraDp.coerceAtLeast(80) * metrics.density, TextUtils.TruncateAt.END).toString()
        val f = pincel.fontMetrics
        val imagem = Bitmap.createBitmap(ceil(pincel.measureText(texto)).toInt().coerceAtLeast(1), ceil(f.descent - f.ascent).toInt(), Bitmap.Config.ARGB_8888)
        imagem.density = metrics.densityDpi
        Canvas(imagem).drawText(texto, 0f, -f.ascent, pincel)
        return imagem
    }

    /** Recorta a capa num quadrado de cantos redondos: o corte por contorno só funciona do Android 12 em diante. */
    private fun arredondar(context: Context, capa: Bitmap, px: Int, cantoDp: Float): Bitmap {
        val imagem = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        imagem.density = context.resources.displayMetrics.densityDpi
        val escala = px / minOf(capa.width, capa.height).toFloat()
        val pincel = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            shader = BitmapShader(capa, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
                setLocalMatrix(Matrix().apply { setScale(escala, escala); postTranslate((px - capa.width * escala) / 2f, (px - capa.height * escala) / 2f) })
            }
        }
        val r = cantoDp * context.resources.displayMetrics.density
        Canvas(imagem).drawRoundRect(0f, 0f, px.toFloat(), px.toFloat(), r, r, pincel)
        return imagem
    }

    /** Capa reduzida para ~256 px: widgets têm limite de memória para bitmaps. */
    private fun loadCover(context: Context, uri: Uri): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= COVER_PX && bounds.outHeight / (sample * 2) >= COVER_PX) sample *= 2
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        }?.let { bmp ->
            if (bmp.width <= COVER_PX * 2) bmp else Bitmap.createScaledBitmap(bmp, COVER_PX, COVER_PX * bmp.height / bmp.width, true)
        }
    }.getOrNull()

    private const val COVER_PX = 256

    /** Menor que isto, a capa sai e o espaço fica para os botões. */
    private const val CAPA_MINIMA = 40
}

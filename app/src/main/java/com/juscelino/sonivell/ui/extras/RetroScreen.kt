package com.juscelino.sonivell.ui.extras

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.StatsState
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.BlocoCor
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.IconesDoSistemaEscuros
import com.juscelino.sonivell.ui.components.NumeroGigante
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import java.io.File

/** Seu mês em música: um cartaz em pêssego com as horas em número gigante e os mais ouvidos dos últimos 30 dias. */
@Composable
fun RetroScreen(stats: StatsState, contentPadding: PaddingValues, onBack: () -> Unit, onPlayTop: () -> Unit) {
    IconesDoSistemaEscuros()
    val context = LocalContext.current
    val destaque = LocalBlocos.current.destaque
    val icons = SonivellTheme.icons
    // Antes da primeira hora o cartaz conta em minutos.
    val minutos = (stats.listenedMs / 60_000L).toInt()
    val numero = if (minutos >= 60) minutos / 60 else minutos
    val unidade = pluralStringResource(if (minutos >= 60) R.plurals.retro_unit_hours else R.plurals.retro_unit_minutes, numero)
    val musica = stats.topTracks.firstOrNull()
    val artista = stats.topArtists.firstOrNull()?.item
    val genero = stats.topGenres.firstOrNull()?.item

    BoxWithConstraints(Modifier.fillMaxSize().background(Bloco.Pessego), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = Medidas.larguraMaxima).verticalScroll(rememberScrollState()).heightIn(min = maxHeight).fillMaxWidth()
                .padding(start = Medidas.margem, end = Medidas.margem, top = contentPadding.calculateTopPadding() + 16.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            BotaoIcone(icons.back, stringResource(R.string.cd_back), onBack, fundo = Bloco.VeuTinta, tinta = Bloco.Tinta)
            Titulo(stringResource(R.string.retro_title), Titulos.folha, cor = Bloco.Tinta)
            if (stats.isEmpty) {
                Text(stringResource(R.string.stats_empty), color = Bloco.Tinta, style = Textos.aviso)
                return@Column
            }
            // Três dígitos ou letra grande do Android: um degrau menor, para o número não sair da tela.
            NumeroGigante("$numero", if (numero < 100 && LocalDensity.current.fontScale <= 1.15f) Titulos.cartaz else Titulos.numeroGigante)
            Titulo(unidade, Titulos.unidade, cor = Bloco.Tinta, maxLinhas = 1)
            Text(stringResource(R.string.retro_tracks, stats.distinctTracks, stats.firstListens), color = Bloco.Tinta, style = Textos.aviso)
            if (musica != null) BlocoCor(Bloco.Lilas, onClick = onPlayTop) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AlbumArt(musica.item, Modifier.size(84.dp), corner = Medidas.cantoCartao, sobreBloco = true)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(stringResource(R.string.retro_top_track), color = Bloco.Tinta, style = Textos.filtro)
                        Titulo(musica.item.title, Titulos.premio, cor = Bloco.Tinta, maxLinhas = 2)
                        Text(pluralStringResource(R.plurals.times_count, musica.plays, musica.plays), color = Bloco.Tinta, style = Textos.sobreBloco)
                    }
                }
            }
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Medidas.entreLadrilhos)) {
                artista?.let { Premio(stringResource(R.string.retro_top_artist), it, destaque, Bloco.Tinta, Bloco.Tinta, Modifier.weight(1f).fillMaxHeight()) }
                genero?.let { Premio(stringResource(R.string.retro_top_genre), it, Bloco.Tinta, Bloco.GrafiteApoio, Color.White, Modifier.weight(1f).fillMaxHeight()) }
            }
            Spacer(Modifier.weight(1f))
            Botao(
                stringResource(R.string.retro_share),
                { compartilhar(context, "$numero", unidade, musica?.item?.let { it.title to it.artist }, artista, genero, destaque.toArgb()) },
                Modifier.fillMaxWidth(), TipoBotao.SobreBloco, icons.shareFilled, altura = 62.dp,
            )
        }
    }
}

@Composable
private fun Premio(rotulo: String, valor: String, fundo: Color, corRotulo: Color, corValor: Color, modifier: Modifier) {
    BlocoCor(fundo, modifier, padding = PaddingValues(20.dp), espaco = 6.dp) {
        Text(rotulo, color = corRotulo, style = Textos.filtro)
        Titulo(valor, Titulos.premio, cor = corValor)
    }
}

/** Desenha o mesmo cartaz em 1080 por 1350 e abre o compartilhar do Android. */
private fun compartilhar(context: Context, numero: String, unidade: String, musica: Pair<String, String>?, artista: String?, genero: String?, destaque: Int) {
    val bmp = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val titulo = ResourcesCompat.getFont(context, R.font.bricolage_titulo) ?: Typeface.DEFAULT_BOLD
    val corpo = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    val tinta = Bloco.Tinta.toArgb()
    fun escreve(s: String, x: Float, y: Float, tamanho: Float, cor: Int = tinta, fonte: Typeface = titulo, largura: Float = 960f) {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = tamanho; color = cor; typeface = fonte; if (fonte === titulo) letterSpacing = -0.03f }
        canvas.drawText(TextUtils.ellipsize(s, p, largura, TextUtils.TruncateAt.END).toString(), x, y, p)
    }
    fun bloco(l: Float, t: Float, r: Float, b: Float, cor: Int) = canvas.drawRoundRect(l, t, r, b, 64f, 64f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cor })

    canvas.drawColor(Bloco.Pessego.toArgb())
    escreve(context.getString(R.string.retro_title), 60f, 120f, 64f)
    escreve(numero, 50f, 500f, if (numero.length <= 2) 480f else 360f)
    escreve(unidade, 60f, 640f, 130f)
    musica?.let { (nome, quem) ->
        bloco(60f, 720f, 1020f, 960f, Bloco.Lilas.toArgb())
        escreve(context.getString(R.string.retro_top_track), 110f, 790f, 36f, fonte = corpo, largura = 860f)
        escreve(nome, 110f, 865f, 68f, largura = 860f)
        escreve(quem, 110f, 920f, 38f, fonte = corpo, largura = 860f)
    }
    artista?.let {
        bloco(60f, 985f, 530f, 1185f, destaque)
        escreve(context.getString(R.string.retro_top_artist), 110f, 1060f, 36f, fonte = corpo, largura = 380f)
        escreve(it, 110f, 1135f, 60f, largura = 380f)
    }
    genero?.let {
        bloco(550f, 985f, 1020f, 1185f, tinta)
        escreve(context.getString(R.string.retro_top_genre), 600f, 1060f, 36f, Bloco.GrafiteApoio.toArgb(), corpo, 380f)
        escreve(it, 600f, 1135f, 60f, Color.White.toArgb(), largura = 380f)
    }
    escreve("Sonivell", 60f, 1290f, 56f)

    val dir = File(context.cacheDir, "share").apply { mkdirs() }
    val file = File(dir, "retrospectiva.png")
    runCatching { file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) } }
    bmp.recycle()
    val uri = FileProvider.getUriForFile(context, context.packageName + ".share", file)
    val send = Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    runCatching { context.startActivity(Intent.createChooser(send, context.getString(R.string.share_chooser))) }
}

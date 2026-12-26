package tmpshot
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.*
import com.juscelino.sonivell.data.*
import com.juscelino.sonivell.smart.SmartProgress
import com.juscelino.sonivell.ui.components.*
import com.juscelino.sonivell.ui.sonivell.*
import com.juscelino.sonivell.playback.*
import com.juscelino.sonivell.ui.nowplaying.*
import com.juscelino.sonivell.ui.queue.*
import com.juscelino.sonivell.ui.lyrics.*
import com.juscelino.sonivell.ui.theme.*
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "pt-rBR-w412dp-h1470dp-xhdpi", application = android.app.Application::class)
class ShotTest {
    @get:Rule val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private fun t(i: Long, a: String, b: String, al: String, d: Long) = Track(i, android.net.Uri.EMPTY, a, b, al, i, d, "audio/flac", "Music", 0L, rawAlbum = al, albumArtist = b)
    private val ts = listOf(t(1,"Última balsa","Dois Faróis","Travessia",312_000), t(2,"Neon no asfalto","Nave Baixa","Turno da noite",198_000), t(3,"Pé de vento","Marola","Sal e sol",227_000), t(4,"Carta pra domingo","Tereza Lume","Cartas",176_000), t(5,"Rua de trás","Quintal 7","Quintal 7",210_000), t(6,"Varanda acesa","Lina Prado","Casa de esquina",222_000))
    private fun shot(nome: String, escuro: Boolean, estilo: UiStyle = UiStyle.SONIVELL, ui: @Composable () -> Unit) {
        coil.Coil.setImageLoader(coil.ImageLoader.Builder(rule.activity).components { add(coil.intercept.Interceptor { ch -> coil.request.ErrorResult(null, ch.request, RuntimeException()) }) }.build())
        rule.setContent { SonivellTheme(darkTheme = escuro, style = estilo, iconStyle = estilo.iconStyle) { Box(Modifier.background(LocalBlocos.current.fundo).fillMaxSize()) { ui() } } }
        rule.waitForIdle(); Thread.sleep(1200); rule.waitForIdle()
        val v = rule.activity.window.decorView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { v.draw(android.graphics.Canvas(b)) }
        File("/tmp/shots").mkdirs(); File("/tmp/shots/$nome.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    @Composable private fun Home() {
        val ic = SonivellTheme.icons
        Column {
            Box(Modifier.weight(1f)) { SvHomeScreen(PaddingValues(top = 24.dp), LibraryState(false, ts, recentAlbums = ts.reversed().map { x -> Album(x.albumId, x.album, x.artist, listOf(x)) }), 128, ts.subList(1, 4), true, SmartProgress(true, 1012, 1248), {}, {}, {}, {}, ts[0], 108_000) }
            Column(Modifier.padding(horizontal = 12.dp)) {
                MiniPlayerSonivell(ts[5], true, .38f, {}, {}, {})
                BarraAbas("a", listOf(AbaBloco("a","Para você",ic.home,ic.homeActive), AbaBloco("b","Explorar",ic.search,ic.search), AbaBloco("c","Biblioteca",ic.books,ic.booksActive), AbaBloco("d","Perfil",ic.profile,ic.profileActive)), {})
            }
        }
    }
    @Test fun homeEscuro() = shot("home-escuro", true) { Home() }
    @Test fun homeClaro() = shot("home-claro", false) { Home() }
    @Test fun flow() = shot("flow-escuro", true) { SvFlowScreen(ForYouState(unfinished = listOf(ts[0], ts[5]), forgottenFavorites = listOf(ts[3], ts[4]), resumeAtMs = mapOf(1L to 108_000L, 6L to 152_000L)), ts, PaddingValues(top = 24.dp), {}, { _, _ -> }, { _, _ -> }, {}, {}) }
    @Test @Config(qualifiers = "pt-rBR-w320dp-h1500dp-xhdpi") fun estreito() { org.robolectric.RuntimeEnvironment.setFontScale(1.5f); shot("home-320-letra150", true) { Home() } }

    private val atual = t(6,"Varanda acesa","Lina Prado","Casa de esquina",222_000)
    private val na = NowPlayingActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    @Composable private fun Player(faixa: Track = atual, smart: Boolean = true) = NowPlayingScreenVidro(faixa, PlayerState(isPlaying = true, positionMs = 84_000, durationMs = 222_000), ShuffleMode.SMART, smart, true, "Seu Flow de hoje", na)
    @Composable private fun Fila() = QueueScreen(atual, ts.take(5).mapIndexed { i, x -> IndexedValue(i + 1, x) }, false, true, true, QueueActions({}, {}, {}, {}, { _, _ -> }, {}, {}))
    private val la = LyricsActions({}, {}, {}, {}, {}, {}, {})
    private val letra = Lyrics(listOf("Acende a luz da varanda","que a tarde já vai virar","deixa o rádio baixinho","o resto a gente vê lá","segunda eu volto pra rua","hoje eu só quero ficar").mapIndexed { i, s -> LyricLine(i * 30_000L, s) }, true, true)
    @Composable private fun Letra() = LyricsScreen(atual, LyricsState.Loaded(letra), 84_000, 222_000, true, 0, true, la)
    @Composable private fun SemLetra() = LyricsScreen(ts[1], LyricsState.None, 0, 198_000, true, 0, false, la)
    private val alto = "pt-rBR-w412dp-h915dp-xhdpi"
    @Test @Config(qualifiers = "pt-rBR-w412dp-h891dp-xhdpi") fun player() = shot("player", true) { Player() }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h891dp-xhdpi") fun filaE() = shot("fila-escuro", true) { Fila() }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h891dp-xhdpi") fun filaC() = shot("fila-claro", false) { Fila() }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h891dp-xhdpi") fun letraT() = shot("letra", true) { Letra() }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h891dp-xhdpi") fun semLetra() = shot("semletra", true) { SemLetra() }
    @Test @Config(qualifiers = "pt-rBR-w320dp-h640dp-xhdpi") fun playerPequeno() = shot("player-320", true) { Player(atual.copy(title = "Uma música com o nome bem comprido que não acaba")) }
    @Test @Config(qualifiers = "pt-rBR-w360dp-h740dp-xhdpi") fun player200() { org.robolectric.RuntimeEnvironment.setFontScale(2f); shot("player-200", true) { Player() } }
    @Test @Config(qualifiers = "pt-rBR-w320dp-h640dp-xhdpi") fun fila150() { org.robolectric.RuntimeEnvironment.setFontScale(1.5f); shot("fila-320-150", true) { Fila() } }
    @Test @Config(qualifiers = "pt-rBR-w840dp-h390dp-land-xhdpi") fun deitado() = shot("player-deitado", true) { Player() }
    @Test @Config(qualifiers = "pt-rBR-w840dp-h390dp-land-xhdpi") fun letraDeitada() = shot("letra-deitada", true) { Letra() }
    @Test fun e1() = shot("estilo-ondas-escuro", true, UiStyle.ONDAS) { Home() }
    @Test fun e2() = shot("estilo-ondas-claro", false, UiStyle.ONDAS) { Home() }
    @Test fun e3() = shot("estilo-essencial-escuro", true, UiStyle.ESSENCIAL) { Home() }
    @Test fun e4() = shot("estilo-essencial-claro", false, UiStyle.ESSENCIAL) { Home() }
    @Test fun e5() = shot("estilo-contraste-escuro", true, UiStyle.CONTRASTE) { Home() }
    @Test fun e6() = shot("estilo-contraste-claro", false, UiStyle.CONTRASTE) { Home() }
    @Test fun e7() = shot("estilo-classico-escuro", true, UiStyle.CLASSICA) { Home() }
    @Test fun e8() = shot("estilo-classico-claro", false, UiStyle.CLASSICA) { Home() }
}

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
import com.juscelino.sonivell.ui.library.*
import com.juscelino.sonivell.ui.collection.*
import com.juscelino.sonivell.ui.smartlist.*
import com.juscelino.sonivell.ui.settings.*
import com.juscelino.sonivell.ui.extras.*
import com.juscelino.sonivell.ui.organize.*
import com.juscelino.sonivell.update.*
import com.juscelino.sonivell.ui.*
import com.juscelino.sonivell.ui.theme.*
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "pt-rBR-w412dp-h915dp-xhdpi", application = android.app.Application::class)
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

    private val pad = PaddingValues(top = 24.dp, bottom = 12.dp)
    private val lib = LibraryState(false, ts, ts, albums = ts.map { Album(it.albumId, it.album, it.artist, listOf(it)) }, artists = ts.map { Artist(it.artist, listOf(it)) }, folders = listOf(Folder("Music/Baixadas/", ts), Folder("Download/", ts.take(2))), genres = listOf(Genre("MPB", ts), Genre("Rock", ts.take(3)), Genre("Samba", ts.takeLast(3)), Genre("Forró", ts.take(1))), recentAlbums = ts.map { Album(it.albumId, it.album, it.artist, listOf(it)) })
    private val pls = listOf(Playlist(1, "Pra cozinhar", listOf(1, 2, 3, 4), 0, 0), Playlist(2, "Estrada", listOf(5, 6, 1), 0, 0), Playlist(3, "Só violão", listOf(), 0, 0))
    private val la0 = LibraryActions(onQuery = {}, onTab = {}, onSort = {}, onRefresh = {}, onPlay = { _, _, _ -> }, onShuffleAll = {})
    @Composable private fun Exp(q: String = "") = ExplorarScreen(lib.copy(query = q), 6, pad, la0, pls, emptyList(), emptyList(), Ranked("MPB", 40, 0), listOf("marola", "ano:1990-1999", "varanda"))
    @Composable private fun Bib(a: Int) = BibliotecaScreen(lib, setOf(1, 2, 3), 6, pls, listOf(SmartPlaylist(9, "Novidades de MPB", emptyList())), pad, la0, a, {})
    private val ca = CollectionActions({}, {}, {}, { _, _ -> }, onMore = {})
    private val T = "pt-rBR-w412dp-h1500dp-xhdpi"
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1100dp-xhdpi") fun a1() = shot("explorar", true) { Exp() }
    @Test fun a2() = shot("busca", true) { Exp("mar") }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1300dp-xhdpi") fun a3() = shot("biblioteca", true) { Bib(0) }
    @Test fun a4() = shot("musicas", true) { Bib(1) }
    @Test fun a5() = shot("albuns", false) { Bib(2) }
    @Test fun a6() = shot("artistas", true) { Bib(3) }
    @Test fun a7() = shot("generos", true) { Bib(4) }
    @Test fun a8() = shot("pastas", false) { Bib(5) }
    @Test fun b1() = shot("album", true) { CollectionScreen("Casa de esquina", TipoColecao.Album, ts, 6, pad, ca) }
    @Test fun b2() = shot("artista", true) { CollectionScreen("Lina Prado", TipoColecao.Artista, ts, 6, pad, ca) }
    @Test fun b3() = shot("playlist", false) { CollectionScreen("Pra cozinhar", TipoColecao.Capas("Playlist"), ts, 6, pad, ca.copy(onMove = { _, _ -> })) }
    @Test fun b4() = shot("curtidas", true) { CollectionScreen("Curtidas", TipoColecao.Simbolo(SonivellTheme.icons.liked, Bloco.Pessego), ts, 6, pad, ca) }
    @Test fun b5() = shot("inteligente", true) { SmartPlaylistEditor(SmartPlaylist(9, "Novidades de MPB", listOf(SmartRule(RuleField.Genero, RuleOp.Contem, "MPB"))), pad, SmartEditorActions({}, {}, {}, { 42 })) }
    private val dia = List(24) { h -> if (h < 6) 2L else (h * 7 % 23 + 4).toLong() }
    private val st = StatsState(listenedMs = 96_000_000, previousListenedMs = 85_700_000, plays = 412, distinctTracks = 187, firstListens = 31, topTracks = listOf(Ranked(ts[5], 21, 0), Ranked(ts[0], 17, 0), Ranked(ts[1], 14, 0)), topArtists = listOf(Ranked("Lina Prado", 40, 14_700_000), Ranked("Marola", 31, 12_120_000)), topGenres = listOf(Ranked("MPB", 88, 40_000_000)), byHour = dia, byWeekday = listOf(12, 30, 25, 40, 33, 52, 44))
    @Test fun c1() = shot("perfil", true) { SvProfileScreen(1248, 96, 93_600_000, true, 1012, 1248, pad, {}, {}, {}, {}) }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1900dp-xhdpi") fun c2() = shot("estatisticas", true) { StatsScreen(st, pad, {}, {}, {}, {}, { ts[5] }, { ts[2] }) }
    @Test fun c3() = shot("analise", true) { SvAnalysisScreen(SmartProgress(true, 1012, 1248), pad, {}) }
    @Test fun c4() = shot("retro", true) { RetroScreen(st, pad, {}, {}) }
    @Composable private fun Aj(p: SettingsPage, s: AppSettings = AppSettings(theme = ThemeMode.DARK, crossfade = true)) = PaginaDeAjustes(p, s, true, "1.6.0", pad, SettingsActions({}, {}, {}, {}, {}, {}, {}), listOf(ts[1]), listOf("Dois Faróis"), TasteModel.Status(true, 412, 300, 112, System.currentTimeMillis() - 86_400_000, .78f), listOf("Música/", "Download/", "Notas de voz/"), mapOf("Música/" to 702, "Download/" to 214), 412, { BlocoDeAtualizacao(EstadoDaAtualizacao.Parado, {}, {}, {}, {}) }, {})
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1250dp-xhdpi") fun d1() = shot("ajustes", true) { Aj(SettingsPage.Index) }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1500dp-xhdpi") fun d2() = shot("aparencia", true) { Aj(SettingsPage.Aparencia) }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1500dp-xhdpi") fun d2c() = shot("aparencia-claro", false) { Aj(SettingsPage.Aparencia, AppSettings(theme = ThemeMode.LIGHT)) }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1250dp-xhdpi") fun d3() = shot("reproducao", true) { Aj(SettingsPage.Reproducao) }
    @Test fun d4() = shot("transicoes", true) { Aj(SettingsPage.Transicoes) }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1250dp-xhdpi") fun d5() = shot("aj-smart", true) { Aj(SettingsPage.Smart) }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1250dp-xhdpi") fun d6() = shot("aj-biblioteca", true) { Aj(SettingsPage.Biblioteca, AppSettings(ignoredFolders = setOf("Notas de voz/"))) }
    @Test fun d7() = shot("historico", true) { Aj(SettingsPage.Historico) }
    @Test fun d8() = shot("dados", false) { Aj(SettingsPage.Dados) }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1050dp-xhdpi") fun d9() = shot("sobre", true) { Aj(SettingsPage.Sobre) }
    @Test fun e10() = shot("equalizador", true) { EqualizerScreen(EqualizerState(EqualizerInfo(-1500, 1500, listOf(60, 230, 910, 3600, 14000), listOf(EqPreset("Rock", listOf(0, 0, 0, 0, 0))), true), true, listOf(500, 200, 0, 100, 400), 400, "Fone de ouvido"), pad, EqualizerActions({}, {}, { _, _ -> }, {})) }
    @Test fun e11() = shot("permissao", true) { PermissionScreen(onRequest = {}) }
    @Test fun e12() = shot("boasvindas", true) { WelcomeScreen(1248, false, true, SmartProgress(true, 214, 1248)) {} }
    @Test fun e13() = shot("carro", true) { CarModeScreen(ts[5], true, true, {}, {}, {}, {}, {}, {}) }
    @Test @Config(qualifiers = "pt-rBR-w840dp-h390dp-land-xhdpi") fun e14() = shot("carro-deitado", true) { CarModeScreen(ts[5], true, true, {}, {}, {}, {}, {}, {}) }
    private val oa = OrganizeActions({}, {}, {}, {}, {})
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1100dp-xhdpi") fun e15() = shot("organizar", true) { OrganizeScreen(listOf(DuplicateGroup("a", listOf(ts[5], ts[5].copy(id = 60, mimeType = "audio/mpeg")), ts[5]), DuplicateGroup("b", listOf(ts[2], ts[2].copy(id = 61)), ts[2])), MetadataIssues(), true, pad, oa) }
    @Test fun e16() = shot("seminfo", true) { OrganizeScreen(emptyList(), MetadataIssues(ts.take(3), ts, ts, ts), true, pad, oa, 1) }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1050dp-xhdpi") fun e17() = shot("tags", true) { TagEditorScreen(ts[3], TagEdit(title = "x"), pad, {}, {}) }
    @Test fun f1() = shot("menu", true) { FolhaConteudo { val ic = SonivellTheme.icons; MenuDaFolha(listOf(MenuOption(ic.playNext, "Tocar a seguir") {}, MenuOption(ic.queue, "Adicionar à fila") {}, MenuOption(ic.addToPlaylist, "Adicionar à playlist", abre = true) {}, MenuOption(ic.album, "Ir para o álbum", abre = true) {}, MenuOption(ic.share, "Compartilhar") {}), {}) { TrackHeader(ts[5], liked = true) {} } } }
    @Test fun f2() = shot("temporizador", true) { FolhaConteudo { TemporizadorConteudo(null, 30, false, {}, {}, {}) } }
    @Test fun f3() = shot("porque", true) { FolhaConteudo { PorQueTocou(ts[5], PlayReason.Smart(ts[0], -1), "Smart") {} } }
    @Test @Config(qualifiers = "pt-rBR-w320dp-h1500dp-xhdpi") fun g1() = shot("aparencia-320", true) { Aj(SettingsPage.Aparencia) }
    @Test @Config(qualifiers = "pt-rBR-w320dp-h1500dp-xhdpi") fun g2() { org.robolectric.RuntimeEnvironment.setFontScale(1.5f); shot("transicoes-320-150", true) { Aj(SettingsPage.Transicoes) } }
    @Test @Config(qualifiers = "pt-rBR-w320dp-h1500dp-xhdpi") fun g3() { org.robolectric.RuntimeEnvironment.setFontScale(1.5f); shot("estat-320-150", true) { StatsScreen(st, pad, {}, {}, {}, {}, { ts[5] }, { ts[2] }) } }
    @Test @Config(qualifiers = "pt-rBR-w320dp-h640dp-xhdpi") fun g4() { org.robolectric.RuntimeEnvironment.setFontScale(1.5f); shot("carro-320-150", true) { CarModeScreen(ts[5], true, true, {}, {}, {}, {}, {}, {}) } }
    @Test @Config(qualifiers = "pt-rBR-w320dp-h900dp-xhdpi") fun g5() { org.robolectric.RuntimeEnvironment.setFontScale(1.5f); shot("biblioteca-320-150", true) { Bib(0) } }
    @Test @Config(qualifiers = "pt-rBR-w320dp-h900dp-xhdpi") fun g6() { org.robolectric.RuntimeEnvironment.setFontScale(1.5f); shot("retro-320-150", true) { RetroScreen(st, pad, {}, {}) } }

    private fun faixaW(a: String, b: String, al: String) = com.juscelino.sonivell.widget.SonivellWidgets.Faixa(a, b, al, null, true)
    @Test fun w1() = shot("widgets", true) {
        Column(Modifier.background(androidx.compose.ui.graphics.Color(0xFF3C4A63)).fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(26.dp)) {
            val b = { w: Int, h: Int -> android.os.Bundle().apply { putInt("appWidgetMinWidth", w); putInt("appWidgetMaxHeight", h) } }
            val ws = com.juscelino.sonivell.widget.SonivellWidgets
            @Composable fun W(w: Int, h: Int, f: (android.content.Context) -> android.widget.RemoteViews) = androidx.compose.ui.viewinterop.AndroidView({ c -> android.widget.FrameLayout(c).also { it.addView(f(c).apply(c, it)) } }, Modifier.size(w.dp, h.dp))
            W(372, 160) { ws.grande(it, faixaW("Varanda acesa", "Lina Prado", "Casa de esquina"), null, b(372, 160)) }
            W(250, 110) { ws.grande(it, faixaW("Uma música com o nome comprido", "Nave Baixa", "Turno da noite"), null, b(250, 110)) }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                W(176, 176) { ws.compacto(it, faixaW("Carta pra domingo", "Tereza Lume", "Cartas"), null, b(176, 176)) }
                W(176, 70) { ws.compacto(it, faixaW("Neon no asfalto", "Nave Baixa", "Turno da noite"), null, b(176, 70)) }
            }
            W(372, 160) { ws.grande(it, com.juscelino.sonivell.widget.SonivellWidgets.Faixa(null, null, null, null, false), null, b(372, 160)) }
        }
    }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1250dp-xhdpi") fun h1() = shot("ajustes-ondas", false, UiStyle.ONDAS) { Aj(SettingsPage.Index) }
    @Test fun h2() = shot("perfil-contraste", true, UiStyle.CONTRASTE) { SvProfileScreen(1248, 96, 93_600_000, true, 1012, 1248, pad, {}, {}, {}, {}) }
    @Test @Config(qualifiers = "pt-rBR-w412dp-h1300dp-xhdpi") fun h3() = shot("biblioteca-essencial", false, UiStyle.ESSENCIAL) { Bib(0) }
    @Test fun h4() = shot("equalizador-classico", false, UiStyle.CLASSICA) { EqualizerScreen(EqualizerState(EqualizerInfo(-1500, 1500, listOf(60, 230, 910, 3600, 14000), listOf(EqPreset("Rock", listOf(0, 0, 0, 0, 0))), true), true, listOf(500, 200, 0, 100, 400), 400, "Fone de ouvido"), pad, EqualizerActions({}, {}, { _, _ -> }, {})) }

    @Test fun z1() = shot("permissao-bloqueada", true) { PermissionScreen(permanentlyDenied = true, onRequest = {}) }
    @Test @Config(qualifiers = "pt-rBR-w640dp-h320dp-land-xhdpi") fun z2() = shot("carro-baixo", true) { CarModeScreen(ts[5], true, true, {}, {}, {}, {}, {}, {}) }
    @Test fun z3() = shot("eq-dez", true) { EqualizerScreen(EqualizerState(EqualizerInfo(-1500, 1500, listOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000), listOf(EqPreset("Rock", List(10) { 0 })), true), true, List(10) { it * 100 }, 400, "Fone de ouvido"), pad, EqualizerActions({}, {}, { _, _ -> }, {})) }
}

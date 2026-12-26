package com.juscelino.sonivell.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.BlocosColors
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.juscelino.sonivell.ui.theme.blocosClaro
import com.juscelino.sonivell.ui.theme.blocosEscuro

/** O bloco do Flow no Início: título, uma linha de apoio, a onda e o play. */
@Composable
fun BlocoFlow(titulo: String, apoio: String, tocar: String, onAbrir: () -> Unit) {
    BlocoCor(LocalBlocos.current.destaque, canto = Medidas.cantoDestaque, espaco = 8.dp, onClick = onAbrir) {
        Titulo(titulo, Titulos.bloco, cor = Bloco.Tinta)
        Text(apoio, color = Bloco.Tinta, style = Textos.corpo)
        Row(
            Modifier.padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OndaGrossa(Modifier.weight(1f).height(92.dp), voltas = 2, traco = 22.dp)
            // O bloco inteiro é o botão: o play de dentro não recebe foco separado.
            BotaoPlay(SonivellTheme.icons.play, tocar, onAbrir, Modifier.clearAndSetSemantics {}, lado = 72.dp)
        }
    }
}

@Composable
private fun Amostra(cores: BlocosColors) = CompositionLocalProvider(LocalBlocos provides cores) {
    Column(
        Modifier.background(cores.fundo).padding(Medidas.margem),
        verticalArrangement = Arrangement.spacedBy(Medidas.entreBlocos),
    ) {
        Titulo("Para você", Titulos.tela)
        BlocoFlow("Seu Flow de hoje", "Uma sequência feita para o seu momento.", "Tocar", {})
        Botao("Começar a ouvir", {})
        Cartao { Linha("Normalizar volume", "As músicas tocam num volume parecido", null, fim = { Interruptor(true, {}) }) }
        OndaProgresso(84_000, 222_000, {}, "Posição da música", cor = cores.texto)
    }
}

@Preview(widthDp = 412)
@Composable
private fun BlocosEscuroPreview() = SonivellTheme(darkTheme = true) { Amostra(blocosEscuro()) }

@Preview(widthDp = 412)
@Composable
private fun BlocosClaroPreview() = SonivellTheme(darkTheme = false) { Amostra(blocosClaro()) }

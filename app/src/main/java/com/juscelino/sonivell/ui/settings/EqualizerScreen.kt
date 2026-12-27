package com.juscelino.sonivell.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.EqualizerState
import com.juscelino.sonivell.R
import com.juscelino.sonivell.ui.components.Cabecalho
import com.juscelino.sonivell.ui.components.Cartao
import com.juscelino.sonivell.ui.components.Filtro
import com.juscelino.sonivell.ui.components.LinhaLiga
import com.juscelino.sonivell.ui.components.TelaColuna
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.Textos
import kotlin.math.roundToInt

data class EqualizerActions(
    val onBack: () -> Unit,
    val onEnabled: (Boolean) -> Unit,
    /** Novos níveis; [preset] é o nome da predefinição escolhida, ou null para ajuste próprio. */
    val onLevels: (levels: List<Int>, preset: String?) -> Unit,
    val onBass: (Int) -> Unit,
)

/** Predefinições do Sonivell, além das do aparelho: pensadas para o tipo de saída. */
private enum class OutputPreset { Fone, AltoFalante }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerScreen(state: EqualizerState, contentPadding: PaddingValues, actions: EqualizerActions) {
    val c = LocalBlocos.current
    val info = state.info
    TelaColuna(contentPadding, espaco = 14.dp) {
        Cabecalho(stringResource(R.string.equalizer), actions.onBack)
        if (info == null || info.bandFrequencies.isEmpty()) {
            Text(stringResource(R.string.equalizer_unavailable), color = c.apoio, style = Textos.corpo)
            return@TelaColuna
        }
        Cartao { LinhaLiga(stringResource(R.string.equalizer_on), null, state.enabled, actions.onEnabled) }

        val levels = info.bandFrequencies.indices.map { state.levels.getOrNull(it) ?: 0 }
        val plano = stringResource(R.string.eq_flat)
        val fone = stringResource(R.string.eq_headphones)
        val caixa = stringResource(R.string.eq_speaker)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Filtro(fone, state.preset == PRESET_HEADPHONES || state.preset == fone) { actions.onLevels(outputCurve(OutputPreset.Fone, info.bandFrequencies, info.minLevel, info.maxLevel), PRESET_HEADPHONES) }
            Filtro(caixa, state.preset == PRESET_SPEAKER || state.preset == caixa) { actions.onLevels(outputCurve(OutputPreset.AltoFalante, info.bandFrequencies, info.minLevel, info.maxLevel), PRESET_SPEAKER) }
            Filtro(plano, state.preset == PRESET_FLAT || state.preset == plano) { actions.onLevels(List(levels.size) { 0 }, PRESET_FLAT) }
            info.presets.forEach { p -> Filtro(p.name, state.preset == p.name) { actions.onLevels(p.levels, p.name) } }
        }

        TituloSecao(stringResource(R.string.eq_bands))
        val bandRowModifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Medidas.cantoBloco)).background(c.cartao).padding(horizontal = 14.dp, vertical = 18.dp)
        Row(
            if (info.bandFrequencies.size > 6) bandRowModifier.horizontalScroll(rememberScrollState()) else bandRowModifier,
            horizontalArrangement = Arrangement.spacedBy(if (info.bandFrequencies.size > 6) 8.dp else 9.dp),
        ) {
            info.bandFrequencies.forEachIndexed { band, hz ->
                val bandMod = if (info.bandFrequencies.size > 6) Modifier.width(48.dp) else Modifier.weight(1f)
                Banda(formatHz(hz), levels[band], info.minLevel, info.maxLevel, bandMod) { novo ->
                    actions.onLevels(levels.toMutableList().also { it[band] = novo }, null)
                }
            }
        }

        if (info.bassSupported) {
            var bass by remember(state.bass) { mutableFloatStateOf(state.bass.toFloat()) }
            val nome = stringResource(R.string.eq_bass)
            TituloSecao(nome) { Text("${(bass / 10).roundToInt()}%", color = c.texto, style = Textos.ladrilho) }
            Slider(
                value = bass,
                onValueChange = { bass = it },
                onValueChangeFinished = { actions.onBass(bass.roundToInt()) },
                valueRange = 0f..1000f,
                modifier = Modifier.semantics { contentDescription = nome },
                thumb = { Box(Modifier.size(18.dp).clip(CircleShape).background(c.barra)) },
                track = { estado ->
                    Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(c.alto)) {
                        Box(Modifier.fillMaxWidth(estado.value / 1000f).fillMaxHeight().background(c.barra))
                    }
                },
            )
        }
        Text(stringResource(R.string.equalizer_note), color = c.apoio, style = Textos.apoioMaior)
    }
}

/**
 * Uma banda: barra larga que enche de baixo para cima, com a tampa na altura do valor. Arrastar muda
 * aos poucos e tocar pula para o ponto; o som só muda ao soltar.
 */
@Composable
private fun Banda(nome: String, valorMb: Int, min: Int, max: Int, modifier: Modifier, onMudar: (Int) -> Unit) {
    val c = LocalBlocos.current
    var valor by remember(valorMb) { mutableFloatStateOf(valorMb.toFloat()) }
    val soltar by rememberUpdatedState(onMudar)
    val faixa = (max - min).toFloat().coerceAtLeast(1f)
    val db = (valor / 100f).roundToInt()
    val texto = if (db > 0) "+$db" else "$db"
    fun naAltura(y: Float, altura: Int) = (max - y / altura * faixa).coerceIn(min.toFloat(), max.toFloat())
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(texto, color = c.texto, style = Textos.apoioForte, maxLines = 1)
        Box(
            Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(c.alto)
                .semantics {
                    contentDescription = nome
                    stateDescription = "$texto dB"
                    progressBarRangeInfo = ProgressBarRangeInfo(valor, min.toFloat()..max.toFloat())
                    setProgress { v -> soltar(v.coerceIn(min.toFloat(), max.toFloat()).roundToInt()); true }
                }
                .pointerInput(min, max) { detectTapGestures { valor = naAltura(it.y, size.height); soltar(valor.roundToInt()) } }
                .pointerInput(min, max) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { m, _ -> m.consume(); valor = naAltura(m.position.y, size.height) },
                        onDragEnd = { soltar(valor.roundToInt()) },
                        onDragCancel = { valor = valorMb.toFloat() },
                    )
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            // No mínimo ainda sobra a tampa, para dar para pegar.
            val fracao = ((valor - min) / faixa).coerceIn(0.12f, 1f)
            Box(Modifier.fillMaxWidth().fillMaxHeight(fracao).clip(RoundedCornerShape(20.dp)).background(if (c.escuro) Color.White else Bloco.Tinta)) {
                Box(Modifier.fillMaxWidth().padding(top = 10.dp).fillMaxHeight().clip(RoundedCornerShape(20.dp)).background(c.destaque))
            }
        }
        Text(nome, color = c.apoio, style = Textos.aba, maxLines = 1, softWrap = false)
    }
}

private const val PRESET_HEADPHONES = "sonivell:headphones"
private const val PRESET_SPEAKER = "sonivell:speaker"
private const val PRESET_FLAT = "sonivell:flat"

private fun formatHz(hz: Int) = if (hz >= 1000) String.format(java.util.Locale.getDefault(), "%.1f kHz", hz / 1000f).replace(Regex("[.,]0 "), " ") else "$hz Hz"

/**
 * Curvas simples por tipo de saída, a partir da frequência de cada banda:
 * fone = graves e agudos um pouco realçados; alto-falante = sem subgraves, médios mais presentes.
 */
private fun outputCurve(kind: OutputPreset, freqs: List<Int>, min: Int, max: Int): List<Int> = freqs.map { hz ->
    val mb = when (kind) {
        OutputPreset.Fone -> when {
            hz < 120 -> 300
            hz < 500 -> 100
            hz < 2_000 -> 0
            hz < 8_000 -> 150
            else -> 250
        }
        OutputPreset.AltoFalante -> when {
            hz < 120 -> -400
            hz < 500 -> -100
            hz < 4_000 -> 250
            else -> 100
        }
    }
    mb.coerceIn(min, max)
}

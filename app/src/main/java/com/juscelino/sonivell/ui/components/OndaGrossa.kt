package com.juscelino.sonivell.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.data.formatDuration
import com.juscelino.sonivell.ui.theme.Bloco
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin

/**
 * A onda do Sonivell: uma senoide de traço grosso e pontas redondas, que começa subindo.
 * [ate] vai de 0 a 1 e corta a onda na horizontal; é assim que ela vira progresso.
 */
internal fun caminhoOnda(area: Size, voltas: Int, traco: Float, ate: Float = 1f): Path {
    val margem = traco / 2f + 1f
    val largura = area.width - 2 * margem
    val altura = area.height / 2f - margem
    val pontos = (voltas * 48 * ate).let { ceil(it).toInt() }.coerceAtLeast(1)
    return Path().apply {
        for (i in 0..pontos) {
            val t = ate * i / pontos
            val x = margem + largura * t
            val y = area.height / 2f - altura * sin(2 * PI * voltas * t).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
}

/** Onda de enfeite. Só aparece uma por tela, e sempre em cima de um bloco de cor. */
@Composable
fun OndaGrossa(modifier: Modifier = Modifier, voltas: Int = 2, traco: Dp = 22.dp, cor: Color = Bloco.Tinta) {
    Canvas(modifier) {
        val w = traco.toPx()
        drawPath(caminhoOnda(size, voltas, w), cor, style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Barra de progresso do player: cinco voltas, traço de 11 dp; o que falta fica a 22%. */
@Composable
fun OndaProgresso(
    posicaoMs: Long,
    duracaoMs: Long,
    onIrPara: (Long) -> Unit,
    descricao: String,
    modifier: Modifier = Modifier,
    cor: Color = Bloco.Tinta,
    altura: Dp = 56.dp,
    traco: Dp = 11.dp,
) {
    var arraste by remember { mutableStateOf<Float?>(null) }
    val duracao by rememberUpdatedState(duracaoMs)
    val irPara by rememberUpdatedState(onIrPara)
    val fracao = arraste ?: if (duracaoMs > 0) (posicaoMs.toFloat() / duracaoMs).coerceIn(0f, 1f) else 0f
    fun soltar(f: Float) {
        if (duracao > 0) irPara((f * duracao).toLong())
    }
    Canvas(
        modifier
            .fillMaxWidth()
            .height(altura)
            .semantics {
                contentDescription = descricao
                stateDescription = formatDuration(posicaoMs) + " / " + formatDuration(duracaoMs)
                progressBarRangeInfo = ProgressBarRangeInfo(fracao, 0f..1f)
                setProgress { f -> soltar(f.coerceIn(0f, 1f)); true }
            }
            .pointerInput(Unit) { detectTapGestures { soltar((it.x / size.width).coerceIn(0f, 1f)) } }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { arraste = (it.x / size.width).coerceIn(0f, 1f) },
                    onHorizontalDrag = { m, _ -> arraste = (m.position.x / size.width).coerceIn(0f, 1f) },
                    onDragEnd = { arraste?.let(::soltar); arraste = null },
                    onDragCancel = { arraste = null },
                )
            },
    ) {
        val w = traco.toPx()
        val estilo = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(caminhoOnda(size, 5, w), cor.copy(alpha = 0.22f), style = estilo)
        drawPath(caminhoOnda(size, 5, w, fracao), cor, style = estilo)
    }
}

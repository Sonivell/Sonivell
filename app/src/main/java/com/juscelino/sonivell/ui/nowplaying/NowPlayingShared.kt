package com.juscelino.sonivell.ui.nowplaying

import android.content.Context
import android.content.Intent
import android.media.MediaRouter2
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.formatDuration

/** Ações do player, as mesmas em todos os estilos. */
data class NowPlayingActions(
    val onClose: () -> Unit,
    val onMore: () -> Unit,
    val onTogglePlay: () -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onSeek: (Long) -> Unit,
    val onShuffle: () -> Unit,
    val onRepeat: () -> Unit,
    val onFavorite: () -> Unit,
    val onLyrics: () -> Unit,
    val onQueue: () -> Unit,
    val onSleepTimer: () -> Unit = {},
    /** Aleatório e Smart são independentes: o aleatório é um botão, o Smart um interruptor. */
    val onSetShuffle: (com.juscelino.sonivell.ShuffleMode) -> Unit = {},
)

// ---- Estrutura comum do player (proposta visual: igual em todos os estilos) ----

/** Tempo restante com sinal de menos de verdade ("−32:21"): mais útil que o total em sets longos. */
fun remainingLabel(positionMs: Long, durationMs: Long): String =
    "−" + formatDuration((durationMs - positionMs).coerceAtLeast(0L))

/**
 * Abre a escolha de saída de áudio do sistema (fone, Bluetooth, alto-falante). No Android 14+ é o
 * seletor do próprio sistema; no 11–13, o painel de saída de mídia; antes disso, os ajustes de Bluetooth.
 */
fun openOutputSwitcher(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= 34) {
            MediaRouter2.getInstance(context).showSystemOutputSwitcher()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.startActivity(
                Intent("com.android.settings.panel.action.MEDIA_OUTPUT")
                    .putExtra("com.android.settings.panel.extra.PACKAGE_NAME", context.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return
        }
        context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

/** Texto do [SpatialBadge] para o áudio tocando agora, ou null quando o som é estéreo comum. */
@Composable
fun rememberSpatialLabel(audio: com.juscelino.sonivell.playback.AudioInfo, sonivellSpatial: Boolean, systemSpatial: Boolean): String? {
    val context = androidx.compose.ui.platform.LocalContext.current
    val system = androidx.compose.runtime.remember(audio, systemSpatial) {
        systemSpatial && com.juscelino.sonivell.playback.SpatialAudio.systemStatus(context).let {
            it == com.juscelino.sonivell.playback.SpatialAudio.SystemStatus.On ||
                it == com.juscelino.sonivell.playback.SpatialAudio.SystemStatus.OnHeadTracking
        }
    }
    val layout = when (audio.channels) {
        6 -> "5.1"
        8 -> "7.1"
        else -> audio.channels.toString()
    }
    return when {
        audio.isAtmos -> stringResource(R.string.spatial_badge_atmos)
        audio.isMultichannel -> if (system) stringResource(R.string.spatial_badge_system, layout) else stringResource(R.string.spatial_badge_channels, layout)
        audio.channels == 2 && sonivellSpatial -> stringResource(R.string.spatial_badge_sonivell)
        else -> null
    }
}

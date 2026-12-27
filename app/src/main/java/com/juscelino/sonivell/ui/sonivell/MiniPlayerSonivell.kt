package com.juscelino.sonivell.ui.sonivell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.corDaCapa
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos

/** Mini player: a faixa toma a cor da capa, com texto em tinta e a linha do progresso na base. */
@Composable
fun MiniPlayerSonivell(
    track: Track,
    isPlaying: Boolean,
    progress: Float,
    onOpen: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icons = SonivellTheme.icons
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Medidas.cantoFaixa))
            .background(corDaCapa(track))
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.cd_open_player), onClick = onOpen),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 62.dp).padding(start = 8.dp, top = 8.dp, end = 10.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlbumArt(track, Modifier.size(46.dp), corner = 14.dp, sobreBloco = true)
            Column(Modifier.weight(1f)) {
                Text(track.title, color = Bloco.Tinta, style = Textos.item, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, color = Bloco.Tinta, style = Textos.apoio, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            BotaoIcone(
                if (isPlaying) icons.pause else icons.play,
                stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
                onTogglePlay,
                lado = Medidas.toque, icon = 20.dp, canto = 16.dp, fundo = Bloco.Tinta, tinta = Color.White,
            )
            BotaoIcone(icons.skipNext, stringResource(R.string.cd_next), onNext, lado = Medidas.toque, fundo = Color.Transparent, tinta = Bloco.Tinta)
        }
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth(progress.coerceIn(0f, 1f)).height(3.dp).background(Bloco.Tinta))
    }
}

package com.juscelino.sonivell.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.theme.SonivellTheme

/**
 * Capa real do álbum; sem ela, a capa gerada ([CapaGerada]), igual em todos os estilos.
 */
@Composable
fun AlbumArt(
    track: Track?,
    modifier: Modifier = Modifier,
    corner: Dp = 10.dp,
    @Suppress("UNUSED_PARAMETER") detailed: Boolean = false,
    /** Em cima de um bloco da mesma cor: a capa gerada escurece um pouco para aparecer. */
    sobreBloco: Boolean = false,
) {
    val shape = RoundedCornerShape(corner)
    Box(modifier.clip(shape)) {
        if (track == null) {
            CapaGerada("", "", Modifier.fillMaxSize())
        } else {
            val context = LocalContext.current
            val album = track.rawAlbum?.takeIf { it.isNotBlank() } ?: track.title
            val artista = track.albumArtist?.takeIf { it.isNotBlank() } ?: track.artist
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(track.artUri)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                // Só o fundo enquanto carrega, para não piscar a capa vazia antes da capa real.
                loading = {
                    Box(Modifier.fillMaxSize().background(SonivellTheme.colors.surfaceHigh))
                },
                error = {
                    CapaGerada(album, artista, Modifier.fillMaxSize(), sobreBloco)
                },
            )
        }
    }
}

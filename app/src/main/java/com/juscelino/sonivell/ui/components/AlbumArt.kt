package com.juscelino.sonivell.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.ui.theme.SonivellTheme

/**
 * Capa real do álbum; sem ela, a capa gerada ([CapaGerada]), igual em todos os estilos.
 * Usa [AsyncImage] em vez de SubcomposeAsyncImage para manter boa performance em listas longas.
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
            var failed by remember(track.artUri) { mutableStateOf(false) }
            if (failed) {
                CapaGerada(album, artista, Modifier.fillMaxSize(), sobreBloco)
            } else {
                val request = remember(context, track.artUri) {
                    ImageRequest.Builder(context)
                        .data(track.artUri)
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().background(SonivellTheme.colors.surfaceHigh),
                    onError = { failed = true },
                )
            }
        }
    }
}

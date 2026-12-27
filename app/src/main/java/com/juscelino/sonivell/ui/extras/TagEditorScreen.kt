package com.juscelino.sonivell.ui.extras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.TagEdit
import com.juscelino.sonivell.data.Track
import com.juscelino.sonivell.data.isGenericGenre
import com.juscelino.sonivell.ui.components.AlbumArt
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.Cabecalho
import com.juscelino.sonivell.ui.components.Campo
import com.juscelino.sonivell.ui.components.TelaColuna
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Textos

/**
 * Editor de tags: corrige título, artista, álbum, gênero e ano. As correções ficam no Sonivell (valem em
 * todo o app e no Smart); o arquivo de música não é alterado.
 */
@Composable
fun TagEditorScreen(original: Track, current: TagEdit?, contentPadding: PaddingValues, onSave: (TagEdit) -> Unit, onBack: () -> Unit) {
    val c = LocalBlocos.current
    var title by rememberSaveable { mutableStateOf(current?.title ?: original.rawTitle ?: original.title) }
    var artist by rememberSaveable { mutableStateOf(current?.artist ?: original.rawArtist.orEmpty()) }
    var album by rememberSaveable { mutableStateOf(current?.album ?: original.rawAlbum.orEmpty()) }
    var genre by rememberSaveable { mutableStateOf(current?.genre ?: original.genre.orEmpty()) }
    var year by rememberSaveable { mutableStateOf((current?.year ?: original.year)?.toString().orEmpty()) }

    fun edit(): TagEdit {
        fun changed(value: String, from: String?): String? = value.trim().takeIf { it.isNotEmpty() && it != from.orEmpty() }
        return TagEdit(
            title = changed(title, original.rawTitle ?: original.title),
            artist = changed(artist, original.rawArtist),
            album = changed(album, original.rawAlbum),
            genre = changed(genre, original.genre),
            year = year.trim().toIntOrNull()?.takeIf { it in 1000..2999 && it != original.year },
        )
    }

    val faltando = stringResource(R.string.tags_missing)
    val yearInvalid = year.isNotBlank() && (year.trim().toIntOrNull()?.let { it !in 1000..2999 } ?: true)
    fun vazio(v: String) = faltando.takeIf { v.isBlank() }
    TelaColuna(contentPadding) {
        Cabecalho(stringResource(R.string.tags_title), onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AlbumArt(original, Modifier.size(76.dp), corner = 22.dp)
            Column(Modifier.weight(1f)) {
                Text(title.ifBlank { original.title }, color = c.texto, style = Textos.nomeDaFila, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(artist.ifBlank { original.artist }, color = c.apoio, style = Textos.explicacao, maxLines = 1, overflow = TextOverflow.Ellipsis)
                // O nome do arquivo ajuda a lembrar que música é essa quando faltam as tags.
                original.fileName?.let { Text(it, color = c.apoio, style = Textos.apoio, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
        Campo(title, { title = it }, stringResource(R.string.tags_field_title), aviso = vazio(title))
        Campo(artist, { artist = it }, stringResource(R.string.tags_field_artist), aviso = vazio(artist))
        Campo(album, { album = it }, stringResource(R.string.tags_field_album), aviso = vazio(album))
        Campo(
            genre, { genre = it }, stringResource(R.string.tags_field_genre),
            aviso = vazio(genre) ?: if (isGenericGenre(genre)) stringResource(R.string.tags_generic) else null,
        )
        Campo(
            year, { year = it.filter(Char::isDigit).take(4) }, stringResource(R.string.tags_field_year),
            aviso = if (yearInvalid) stringResource(R.string.tags_invalid_year) else vazio(year),
            teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Text(stringResource(R.string.tags_note), color = c.apoio, style = Textos.apoioMaior)
        Botao(stringResource(R.string.tags_save), { onSave(edit()); onBack() }, Modifier.fillMaxWidth(), altura = 60.dp, ativo = !yearInvalid)
        if (current != null && !current.isEmpty) {
            Botao(stringResource(R.string.tags_restore), { onSave(TagEdit()); onBack() }, Modifier.fillMaxWidth(), TipoBotao.Neutro, fundoProprio = Color.Transparent)
        }
    }
}

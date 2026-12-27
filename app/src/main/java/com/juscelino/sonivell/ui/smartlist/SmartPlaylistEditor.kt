package com.juscelino.sonivell.ui.smartlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.juscelino.sonivell.R
import com.juscelino.sonivell.data.RuleField
import com.juscelino.sonivell.data.RuleOp
import com.juscelino.sonivell.data.SmartPlaylist
import com.juscelino.sonivell.data.SmartRule
import com.juscelino.sonivell.data.SmartSort
import com.juscelino.sonivell.ui.components.BlocoCor
import com.juscelino.sonivell.ui.components.Botao
import com.juscelino.sonivell.ui.components.BotaoIcone
import com.juscelino.sonivell.ui.components.Cabecalho
import com.juscelino.sonivell.ui.components.Campo
import com.juscelino.sonivell.ui.components.Cartao
import com.juscelino.sonivell.ui.components.CartaoDeLinhas
import com.juscelino.sonivell.ui.components.Etiqueta
import com.juscelino.sonivell.ui.components.Filtro
import com.juscelino.sonivell.ui.components.Folha
import com.juscelino.sonivell.ui.components.LinhaMarcada
import com.juscelino.sonivell.ui.components.Segmentos
import com.juscelino.sonivell.ui.components.TelaColuna
import com.juscelino.sonivell.ui.components.TipoBotao
import com.juscelino.sonivell.ui.components.Titulo
import com.juscelino.sonivell.ui.components.TituloSecao
import com.juscelino.sonivell.ui.components.peca
import com.juscelino.sonivell.ui.theme.Bloco
import com.juscelino.sonivell.ui.theme.LocalBlocos
import com.juscelino.sonivell.ui.theme.Medidas
import com.juscelino.sonivell.ui.theme.SonivellTheme
import com.juscelino.sonivell.ui.theme.Textos
import com.juscelino.sonivell.ui.theme.Titulos

private enum class Kind { Text, Number, Bool }

private fun RuleField.kind() = when (this) {
    RuleField.Genero, RuleField.Artista, RuleField.Album, RuleField.Titulo, RuleField.Formato -> Kind.Text
    RuleField.Ano, RuleField.DuracaoMin, RuleField.AdicionadaDias, RuleField.Reproducoes -> Kind.Number
    RuleField.NuncaTocada, RuleField.Curtida -> Kind.Bool
}

private fun defaultRule(field: RuleField) = when (field.kind()) {
    Kind.Text -> SmartRule(field, RuleOp.Contem)
    Kind.Number -> SmartRule(field, RuleOp.AoMenos, a = if (field == RuleField.Ano) 2000 else 1)
    Kind.Bool -> SmartRule(field, RuleOp.Sim)
}

private val fieldLabels = mapOf(
    RuleField.Genero to R.string.rule_genre,
    RuleField.Artista to R.string.rule_artist,
    RuleField.Album to R.string.rule_album,
    RuleField.Titulo to R.string.rule_title,
    RuleField.Formato to R.string.rule_format,
    RuleField.Ano to R.string.rule_year,
    RuleField.DuracaoMin to R.string.rule_duration,
    RuleField.AdicionadaDias to R.string.rule_added_days,
    RuleField.Reproducoes to R.string.rule_plays,
    RuleField.NuncaTocada to R.string.rule_never_played,
    RuleField.Curtida to R.string.rule_liked,
)

private val opLabels = mapOf(
    RuleOp.Contem to R.string.op_contains,
    RuleOp.NaoContem to R.string.op_not_contains,
    RuleOp.Igual to R.string.op_equals,
    RuleOp.AoMenos to R.string.op_at_least,
    RuleOp.NoMaximo to R.string.op_at_most,
    RuleOp.Entre to R.string.op_between,
    RuleOp.Sim to R.string.op_yes,
    RuleOp.Nao to R.string.op_no,
)

private val sortLabels = mapOf(
    SmartSort.Aleatoria to R.string.ssort_random,
    SmartSort.MaisOuvidas to R.string.auto_most,
    SmartSort.MenosOuvidas to R.string.auto_least,
    SmartSort.Recentes to R.string.sort_recent,
    SmartSort.Titulo to R.string.sort_title,
    SmartSort.Artista to R.string.sort_artist,
    SmartSort.Ano to R.string.sort_year,
)

data class SmartEditorActions(
    val onBack: () -> Unit,
    val onSave: (SmartPlaylist) -> Unit,
    val onDelete: (() -> Unit)?,
    /** Quantas faixas a playlist teria com estas regras (prévia ao vivo). */
    val preview: (SmartPlaylist) -> Int,
)

/** Que folha está aberta no editor. */
private enum class Aberta { Nenhuma, Ordem, Limite }

private val SmartPlaylistSaver = listSaver<SmartPlaylist, Any>(
    save = { p ->
        val arr = org.json.JSONArray()
        p.rules.forEach { r ->
            arr.put(org.json.JSONObject().put("f", r.field.ordinal).put("o", r.op.ordinal).put("t", r.text).put("a", r.a).put("b", r.b))
        }
        listOf(p.id, p.name, p.matchAll, p.sort.ordinal, p.limitCount, p.limitMinutes, arr.toString())
    },
    restore = { list ->
        val arr = org.json.JSONArray(list[6] as String)
        val rules = List(arr.length()) { j ->
            val r = arr.getJSONObject(j)
            SmartRule(
                field = RuleField.entries.getOrElse(r.getInt("f")) { RuleField.Genero },
                op = RuleOp.entries.getOrElse(r.getInt("o")) { RuleOp.Contem },
                text = r.optString("t"),
                a = r.optInt("a"),
                b = r.optInt("b"),
            )
        }
        SmartPlaylist(
            id = list[0] as Long,
            name = list[1] as String,
            rules = rules,
            matchAll = list[2] as Boolean,
            sort = SmartSort.entries.getOrElse(list[3] as Int) { SmartSort.Aleatoria },
            limitCount = list[4] as Int,
            limitMinutes = list[5] as Int,
        )
    },
)

@Composable
fun SmartPlaylistEditor(initial: SmartPlaylist, contentPadding: PaddingValues, actions: SmartEditorActions) {
    val c = LocalBlocos.current
    val icons = SonivellTheme.icons
    var draft by rememberSaveable(initial.id, stateSaver = SmartPlaylistSaver) { mutableStateOf(initial) }
    var aberta by remember { mutableStateOf(Aberta.Nenhuma) }
    // Índice da regra que está sendo editada; -1 = nenhuma.
    var regra by remember { mutableIntStateOf(-1) }
    // Só reavalia quando regras, ordem, limites ou a biblioteca mudam (não ao digitar o nome).
    val combinam = remember(actions.preview, draft.rules, draft.matchAll, draft.sort) {
        actions.preview(draft.copy(limitCount = 0, limitMinutes = 0))
    }
    val fica = remember(actions.preview, draft.rules, draft.matchAll, draft.sort, draft.limitCount, draft.limitMinutes) {
        actions.preview(draft)
    }

    TelaColuna(contentPadding) {
        Cabecalho(stringResource(if (initial.id > 0) R.string.edit_smart_playlist else R.string.new_smart_playlist), actions.onBack, estilo = Titulos.bloco) {
            actions.onDelete?.let { BotaoIcone(icons.delete, stringResource(R.string.delete), it, tinta = c.perigo) }
        }
        Campo(draft.name, { draft = draft.copy(name = it) }, stringResource(R.string.name))

        TituloSecao(stringResource(R.string.rules))
        Segmentos(listOf(stringResource(R.string.match_all), stringResource(R.string.match_any)), if (draft.matchAll) 0 else 1, { draft = draft.copy(matchAll = it == 0) })
        if (draft.rules.isNotEmpty()) Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            draft.rules.forEachIndexed { i, r ->
                CartaoDaRegra(r, { regra = i }) { draft = draft.copy(rules = draft.rules.toMutableList().also { it.removeAt(i) }) }
            }
        }
        Botao(stringResource(R.string.add_rule), {
            draft = draft.copy(rules = draft.rules + defaultRule(RuleField.Genero))
            regra = draft.rules.lastIndex
        }, Modifier.fillMaxWidth(), TipoBotao.Neutro, icons.add)

        TituloSecao(stringResource(R.string.order_and_limit))
        CartaoDeLinhas(
            listOf(
                peca { LinhaDeEscolha(stringResource(R.string.order), stringResource(sortLabels.getValue(draft.sort))) { aberta = Aberta.Ordem } },
                peca { LinhaDeEscolha(stringResource(R.string.limit), textoDoLimite(draft)) { aberta = Aberta.Limite } },
            ),
        )

        BlocoCor(Bloco.Lilas, canto = Medidas.cantoCartao, espaco = 4.dp) {
            Titulo(pluralStringResource(R.plurals.songs_count, combinam, combinam), Titulos.folha, cor = Bloco.Tinta)
            Text(
                if (fica < combinam) pluralStringResource(R.plurals.smart_match_limited, fica, fica) else stringResource(R.string.smart_match_all),
                color = Bloco.Tinta, style = Textos.sobreBloco,
            )
        }
        Botao(
            stringResource(R.string.save), { actions.onSave(draft.copy(name = draft.name.trim())) }, Modifier.fillMaxWidth(),
            altura = 60.dp, ativo = draft.name.isNotBlank(),
        )
    }

    when (aberta) {
        Aberta.Ordem -> Folha({ aberta = Aberta.Nenhuma }) {
            Titulo(stringResource(R.string.order), Titulos.folha)
            Column {
                SmartSort.entries.forEach { s ->
                    LinhaMarcada(stringResource(sortLabels.getValue(s)), draft.sort == s) { aberta = Aberta.Nenhuma; draft = draft.copy(sort = s) }
                }
            }
        }
        Aberta.Limite -> Folha({ aberta = Aberta.Nenhuma }) {
            Titulo(stringResource(R.string.limit), Titulos.folha)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoNumero(stringResource(R.string.limit_songs), draft.limitCount, Modifier.weight(1f)) { draft = draft.copy(limitCount = it) }
                CampoNumero(stringResource(R.string.limit_minutes), draft.limitMinutes, Modifier.weight(1f)) { draft = draft.copy(limitMinutes = it) }
            }
            Text(stringResource(R.string.limit_hint), color = c.apoio, style = Textos.apoioMaior)
            Botao(stringResource(R.string.done), { aberta = Aberta.Nenhuma }, Modifier.fillMaxWidth())
        }
        Aberta.Nenhuma -> Unit
    }
    draft.rules.getOrNull(regra)?.let { r ->
        Folha({ regra = -1 }) {
            EditorDaRegra(r) { nova -> draft = draft.copy(rules = draft.rules.toMutableList().also { it[regra] = nova }) }
            Botao(stringResource(R.string.done), { regra = -1 }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun textoDoLimite(p: SmartPlaylist): String = listOfNotNull(
    p.limitCount.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.songs_count, it, it) },
    p.limitMinutes.takeIf { it > 0 }?.let { stringResource(R.string.browse_minutes, it) },
).joinToString(" · ").ifEmpty { stringResource(R.string.limit_none) }

@Composable
private fun LinhaDeEscolha(nome: String, valor: String, onClick: () -> Unit) {
    val c = LocalBlocos.current
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(nome, Modifier.weight(1f), color = c.texto, style = Textos.nome)
        Botao(valor, onClick, tipo = TipoBotao.Neutro, icone = SonivellTheme.icons.openMenu, altura = 44.dp, estilo = Textos.botaoMenor, margem = 14.dp, fundoProprio = c.alto)
    }
}

/** A regra como frase curta: o campo em cima, a condição numa etiqueta e o valor grande. Tocar edita. */
@Composable
private fun CartaoDaRegra(rule: SmartRule, onEditar: () -> Unit, onTirar: () -> Unit) {
    val c = LocalBlocos.current
    Cartao {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable(role = Role.Button, onClick = onEditar).padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(fieldLabels.getValue(rule.field)), color = c.apoio, style = Textos.apoioForte)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    val sim = rule.field.kind() == Kind.Bool
                    Etiqueta(stringResource(if (sim) R.string.op_equals else opLabels.getValue(rule.op)), if (c.escuro) Bloco.Gelo else c.alto)
                    Titulo(valorDaRegra(rule), Titulos.secao, maxLinhas = 2)
                }
            }
            BotaoIcone(SonivellTheme.icons.close, stringResource(R.string.remove_rule), onTirar, fundo = Color.Transparent, tinta = c.apoio)
        }
    }
}

@Composable
private fun valorDaRegra(r: SmartRule): String = when (r.field.kind()) {
    Kind.Text -> r.text.ifBlank { "…" }
    Kind.Number -> if (r.op == RuleOp.Entre) "${r.a}–${r.b}" else "${r.a}"
    Kind.Bool -> stringResource(opLabels.getValue(r.op))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditorDaRegra(rule: SmartRule, onChange: (SmartRule) -> Unit) {
    var escolhendo by remember { mutableStateOf(false) }
    val c = LocalBlocos.current
    if (escolhendo) {
        Column {
            RuleField.entries.forEach { f ->
                LinhaMarcada(stringResource(fieldLabels.getValue(f)), f == rule.field) { escolhendo = false; if (f != rule.field) onChange(defaultRule(f)) }
            }
        }
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Titulo(stringResource(fieldLabels.getValue(rule.field)), Titulos.folha, Modifier.weight(1f))
        Botao(stringResource(R.string.change), { escolhendo = true }, tipo = TipoBotao.Neutro, altura = 44.dp, estilo = Textos.botaoMenor, margem = 14.dp, fundoProprio = c.alto)
    }
    val ops = when (rule.field.kind()) {
        Kind.Text -> listOf(RuleOp.Contem, RuleOp.NaoContem, RuleOp.Igual)
        Kind.Number -> listOf(RuleOp.AoMenos, RuleOp.NoMaximo, RuleOp.Entre, RuleOp.Igual)
        Kind.Bool -> listOf(RuleOp.Sim, RuleOp.Nao)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ops.forEach { op -> Filtro(stringResource(opLabels.getValue(op)), rule.op == op, fundo = c.alto) { onChange(rule.copy(op = op)) } }
    }
    val valor = stringResource(R.string.rule_value)
    when (rule.field.kind()) {
        Kind.Text -> Campo(rule.text, { onChange(rule.copy(text = it)) }, valor, fundo = c.fundo)
        Kind.Number -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoNumero(valor, rule.a, Modifier.weight(1f)) { onChange(rule.copy(a = it)) }
            if (rule.op == RuleOp.Entre) CampoNumero(stringResource(R.string.rule_value_to), rule.b, Modifier.weight(1f)) { onChange(rule.copy(b = it)) }
        }
        Kind.Bool -> Unit
    }
}

@Composable
private fun CampoNumero(rotulo: String, valor: Int, modifier: Modifier, onMudar: (Int) -> Unit) {
    Campo(
        if (valor == 0) "" else valor.toString(),
        { raw -> onMudar(raw.filter(Char::isDigit).take(6).toIntOrNull() ?: 0) },
        rotulo, modifier.heightIn(min = 52.dp), fundo = LocalBlocos.current.fundo,
        teclado = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}

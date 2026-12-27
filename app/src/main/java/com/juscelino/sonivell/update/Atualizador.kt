package com.juscelino.sonivell.update

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.juscelino.sonivell.data.BoundedRead
import com.juscelino.sonivell.smart.SMART_EDITION
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** O APK de uma versão publicada. [sha256] vem do GitHub; null se ele não informar. */
data class VersaoNova(val nome: String, val url: String, val bytes: Long, val sha256: String?)

sealed interface EstadoDaAtualizacao {
    data object Parado : EstadoDaAtualizacao
    data object Procurando : EstadoDaAtualizacao
    data object EmDia : EstadoDaAtualizacao
    data class Disponivel(val versao: VersaoNova) : EstadoDaAtualizacao
    data class Baixando(val versao: VersaoNova, val fracao: Float) : EstadoDaAtualizacao
    /** Baixado e conferido: falta a pessoa confirmar no instalador do Android. */
    data class Pronto(val versao: VersaoNova, val erroInstalador: Boolean = false) : EstadoDaAtualizacao
    data object SemConexao : EstadoDaAtualizacao
    data object Falhou : EstadoDaAtualizacao
}

/**
 * Atualização pelo próprio app. É a única parte do Sonivell que usa a internet, e só quando a pessoa toca
 * no botão: pergunta ao GitHub qual é a última versão publicada e baixa o APK da mesma edição. Quem
 * instala é o Android, que só aceita um APK assinado com a mesma chave.
 */
class Atualizador(private val app: Application, private val scope: CoroutineScope) {

    private val _estado = MutableStateFlow<EstadoDaAtualizacao>(EstadoDaAtualizacao.Parado)
    val estado: StateFlow<EstadoDaAtualizacao> = _estado.asStateFlow()

    private var tarefa: Job? = null
    private val versaoInstalada get() = app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty().substringBefore('-')
    private val pasta get() = File(app.cacheDir, "atualizacao")

    fun buscar() = iniciar {
        _estado.value = EstadoDaAtualizacao.Procurando
        val nova = withContext(Dispatchers.IO) {
            val conexao = abrir(API)
            val body = try {
                conexao.inputStream.use { BoundedRead.bytes(it, API_MAX_BYTES)?.decodeToString() }
                    ?: error("Resposta da API grande demais")
            } finally {
                conexao.disconnect()
            }
            versaoNova(body, versaoInstalada, edicao)
        }
        _estado.value = if (nova == null) EstadoDaAtualizacao.EmDia else EstadoDaAtualizacao.Disponivel(nova)
    }

    fun baixar(versao: VersaoNova) = iniciar {
        _estado.value = EstadoDaAtualizacao.Baixando(versao, 0f)
        val apk = withContext(Dispatchers.IO) { baixarArquivo(versao) }
        val abriu = instalar(app, apk)
        _estado.value = EstadoDaAtualizacao.Pronto(versao, erroInstalador = !abriu)
    }

    /** Abre de novo o instalador, se a pessoa saiu dele sem confirmar. */
    fun instalar() {
        val apk = File(pasta, ARQUIVO)
        val atual = _estado.value
        if (!apk.exists()) {
            _estado.value = EstadoDaAtualizacao.Parado
            return
        }
        val abriu = instalar(app, apk)
        if (atual is EstadoDaAtualizacao.Pronto) {
            _estado.value = atual.copy(erroInstalador = !abriu)
        }
    }

    fun cancelar() {
        tarefa?.cancel()
        _estado.value = EstadoDaAtualizacao.Parado
    }

    private fun iniciar(bloco: suspend () -> Unit) {
        if (tarefa?.isActive == true) return
        tarefa = scope.launch {
            try {
                bloco()
            } catch (e: CancellationException) {
                throw e
            } catch (_: IOException) {
                _estado.value = EstadoDaAtualizacao.SemConexao
            } catch (_: Exception) {
                _estado.value = EstadoDaAtualizacao.Falhou
            }
        }
    }

    private suspend fun baixarArquivo(versao: VersaoNova): File = withContext(Dispatchers.IO) {
        pasta.deleteRecursively()
        pasta.mkdirs()
        val parcial = File(pasta, "$ARQUIVO.parcial")
        val soma = MessageDigest.getInstance("SHA-256")
        val conexao = abrir(versao.url)
        try {
            conexao.inputStream.use { entrada ->
                parcial.outputStream().use { saida ->
                    val bloco = ByteArray(64 * 1024)
                    var lidos = 0L
                    while (true) {
                        val n = entrada.read(bloco)
                        if (n < 0) break
                        ensureActive()
                        saida.write(bloco, 0, n)
                        soma.update(bloco, 0, n)
                        lidos += n
                        _estado.value = EstadoDaAtualizacao.Baixando(versao, (lidos.toFloat() / versao.bytes.coerceAtLeast(1)).coerceAtMost(1f))
                    }
                }
            }
        } finally {
            conexao.disconnect()
        }
        val calculado = soma.digest().joinToString("") { "%02x".format(it) }
        // Arquivo cortado ou trocado no caminho não chega ao instalador.
        val esperado = versao.sha256?.lowercase()
        check(parcial.length() == versao.bytes && (esperado == null || calculado == esperado))
        // Só entra o próprio Sonivell: outro pacote seria instalado ao lado, sem atualizar nada.
        check(app.packageManager.getPackageArchiveInfo(parcial.path, 0)?.packageName == app.packageName)
        File(pasta, ARQUIVO).also { check(parcial.renameTo(it)) }
    }

    private fun abrir(url: String): HttpURLConnection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        setRequestProperty("Accept", if (url == API) "application/vnd.github+json" else "application/octet-stream")
        setRequestProperty("User-Agent", "Sonivell")
        if (responseCode != HttpURLConnection.HTTP_OK) {
            disconnect()
            throw IllegalStateException("HTTP $responseCode")
        }
    }

    private fun instalar(context: Context, apk: File): Boolean = runCatching {
        if (!context.packageManager.canRequestPackageInstalls()) {
            context.startActivity(
                Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return true
        }
        val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".share", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }.isSuccess

    companion object {
        private const val API = "https://api.github.com/repos/Sonivell/Sonivell/releases/latest"
        private const val API_MAX_BYTES = 1024 * 1024
        private const val ARQUIVO = "sonivell.apk"
        private val SHA256_HEX = Regex("^[0-9a-f]{64}$")
        private val edicao = if (SMART_EDITION) "smart" else "lite"

        /** A versão publicada em [resposta], se for mais nova que [atual] e tiver o APK da edição. */
        internal fun versaoNova(resposta: String, atual: String, edicao: String): VersaoNova? {
            val release = JSONObject(resposta)
            if (release.optBoolean("prerelease", false) || release.optBoolean("draft", false)) return null
            val nome = release.getString("tag_name").removePrefix("v")
            if (!maisNova(nome, atual)) return null
            val arquivos = release.getJSONArray("assets")
            for (i in 0 until arquivos.length()) {
                val a = arquivos.getJSONObject(i)
                if (!a.getString("name").endsWith("-$edicao.apk")) continue
                val url = a.getString("browser_download_url")
                if (!url.startsWith("https://github.com/Sonivell/Sonivell/")) return null
                val digest = a.optString("digest").removePrefix("sha256:").lowercase().takeIf { SHA256_HEX.matches(it) }
                return VersaoNova(nome, url, a.getLong("size"), digest)
            }
            return null
        }

        internal fun maisNova(nome: String, atual: String): Boolean {
            if ('-' in nome.substringBefore('+')) return false
            fun partes(v: String) = v.substringBefore('-').substringBefore('+').split('.').map { it.toIntOrNull() ?: 0 }
            val a = partes(nome)
            val b = partes(atual)
            for (i in 0 until maxOf(a.size, b.size)) {
                val d = (a.getOrElse(i) { 0 }).compareTo(b.getOrElse(i) { 0 })
                if (d != 0) return d > 0
            }
            return false
        }
    }
}

# Desenvolver o Sonivell

## Stack

- Kotlin, Jetpack Compose (Material 3), Navigation Compose
- AndroidX Media3 (ExoPlayer, Session)
- Coil para capas
- minSdk 26, targetSdk 35

## Compilar

Abra no Android Studio, ou rode:

```
./gradlew assembleLiteDebug
```

A cada push na `main`, o GitHub Actions compila os APKs de release das duas edições — baixe em **Actions → Build APK → Artifacts** (`sonivell-lite-apk` e `sonivell-smart-apk`).

Localmente: `./gradlew assembleLiteRelease` ou `./gradlew assembleSmartRelease` (a edição SMART precisa do NDK e do CMake, que o Android Studio instala sozinho).

### Assinatura

O release é assinado com a **chave de release**, que nunca fica no repositório. Ela entra pelas variáveis `SONIVELL_KEYSTORE` (caminho do `.jks`), `SONIVELL_STORE_PASSWORD`, `SONIVELL_KEY_ALIAS` e `SONIVELL_KEY_PASSWORD`. No GitHub Actions, cadastre os secrets `KEYSTORE_BASE64` (o `.jks` em base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS` e `KEY_PASSWORD` no environment **`release`** (*Settings → Environments → release → Environment secrets*), não nos secrets do repositório: só o job de build usa esse environment, então nenhum outro workflow recebe a chave. O workflow os repassa ao Gradle com os nomes acima.

Não há chave de teste no repositório. Sem a chave de release, o build de release para com uma explicação; para testar no aparelho, use `./gradlew assembleLiteDebug`. No CI, o build confere a chave antes de compilar e, no fim, registra a impressão digital (SHA-256) do certificado de cada APK, para conferir que saíram com a sua chave.

APKs antigos assinados com a chave de teste (que era pública) não atualizam para os novos: o Android exige o mesmo certificado. Desinstale a versão antiga e instale a nova.

### Release

A versão é uma só para tudo: o `versionName` em [`version.properties`](../version.properties) vale para o APK lite e o APK SMART. O `versionCode` do Android sai dele (`X*10000 + Y*100 + Z`, então 1.2.0 = 10200), e todo build da mesma versão tem o mesmo código.

Para lançar: aumente o `versionName`, faça o merge na `main` e rode **Actions → Release → Run workflow**. O workflow compila os APKs assinados, confere que os dois saíram com a mesma versão e publica o release `v<versão>` com os dois APKs e um `SHA256SUMS.txt`. Uma versão que já foi lançada não é publicada de novo.

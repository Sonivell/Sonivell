# O que o Sonivell faz

## O que já funciona

- **Biblioteca** lida direto do MediaStore (sem banco próprio): músicas, álbuns, artistas e pastas, com busca e ordenação.
- **Tocando agora** com capa grande, onda de progresso com arrasto, aleatório, repetir (todas/uma), curtidas e selo do formato do arquivo (FLAC, MP3…).
- **Fila**: faixa atual, "a seguir" com reordenação por arrasto, limpar e embaralhar.
- **Reprodução em segundo plano** com Media3 (ExoPlayer + MediaSession): notificação, tela de bloqueio, fones Bluetooth e pausa ao desconectar o fone.
- Capas geradas (onda, mar, barras, disco e serra) quando a música não tem arte.

## Duas edições

| | **Sonivell LITE** | **Sonivell** |
|---|---|---|
| Player, biblioteca, fila | ✓ | ✓ |
| Aleatório SMART | — | ✓ |
| Tamanho do APK | ~2 MB | maior (modelos + ONNX Runtime) |

O **aleatório SMART** usa o motor do [LatentJam](https://github.com/Nikita-sud/latentjam): o app analisa no próprio celular como cada música *soa* (modelo de áudio), além de gênero, artista, ano e idioma, e monta uma fila de faixas parecidas com a que você escolheu. Nada sai do aparelho.

Como usar: toque no botão de aleatório até aparecer o selo **SMART** e escolha uma música. Na primeira abertura a biblioteca é analisada em segundo plano (o progresso aparece em Início); o SMART já funciona com os metadados e melhora conforme a análise do áudio avança.

O SMART também **aprende com a sessão**: pular uma música (ouvir menos de 30 s) refaz o "a seguir" levando o pulo em conta, e o histórico de escuta (só no aparelho) entra em cada fila nova. A análise continua com a tela desligada, com uma notificação de progresso que some ao terminar.

**Para você** (as duas edições): um destaque do dia para redescobrir, músicas que ficaram pela metade, o que você costuma ouvir neste horário e favoritas esquecidas. Na edição SMART, também **mixes pelo som**, cada um começando de um artista que você ouve.

As duas edições podem ficar instaladas ao mesmo tempo.

## Também tem

- Playlists (com importação e exportação M3U), menu de cada música, telas de álbum, artista, gênero e pasta.
- Sessão salva: a fila e a posição voltam como estavam.
- Temporizador, controle de volume, equalizador com predefinições e reforço de graves.
- Tema claro, escuro ou automático; oito cores de destaque, incluindo verde #1DB954.
- Cinco estilos com as mesmas telas, feitas de blocos de cor, letras grandes e a onda. Muda a cor de base: Sonivell (tinta), Ondas (verde), Essencial (cinza), Contraste (vinho) e Clássico (grafite), no claro e no escuro.
- Player na cor da capa: a onda é a barra de progresso, com embaralhar · anterior · tocar · próxima · repetir. "Por que tocou" e o temporizador ficam no menu de opções.
- "Fundo com a capa" (Aparência): o fundo das telas puxa para a cor da música que está tocando.
- Widgets na cor da capa: o player largo e o compacto.
- Atualização pelo próprio app, em Ajustes → Sobre: busca a última versão no GitHub só quando você toca no botão. É a única hora em que o Sonivell usa a internet.
- Estatísticas de audição por período, com exportação do histórico em CSV.
- Letras: embutidas no arquivo ou em .lrc (pasta escolhida por você), sincronizadas, com toque para pular e ajuste de sincronia.
- Normalização de volume pelo ReplayGain das tags.
- Playlists automáticas (mais/menos ouvidas, nunca tocadas, recentes, por década) e inteligentes, com regras combinadas, ordem e limite por quantidade ou duração.
- Busca tolerante a erros de digitação e acentos, com anos e décadas ("anos 80", "1997"), resultados agrupados e, na edição SMART, busca pelo estilo.
- Organizar biblioteca: duplicatas (com sugestão de qual manter e exclusão confirmada pelo Android) e músicas sem informação.
- "Não recomendar" faixas ou artistas no SMART e no Para você.

## Ainda por vir

Android Auto.

#!/usr/bin/env python3
"""Gera app/src/main/java/com/juscelino/sonivell/ui/theme/FluentIcons.kt.

Lê os SVGs oficiais do Fluent UI System Icons (https://github.com/microsoft/fluentui-system-icons,
licença MIT) no tamanho 24 e grava os caminhos de cada ícone nas variantes Regular e Filled. Para
trocar ou acrescentar um ícone, edite NAMES, rode o script e use o novo campo em AppIcons.kt.

Uso (só os SVGs de 24, sem baixar o repositório inteiro):
    git clone --depth 1 --filter=blob:none --sparse https://github.com/microsoft/fluentui-system-icons /tmp/fluent
    git -C /tmp/fluent sparse-checkout set --no-cone '/assets/*/SVG/*_24_regular.svg' '/assets/*/SVG/*_24_filled.svg'
    python3 tools/gen_fluent_icons.py /tmp/fluent
"""
import pathlib
import re
import subprocess
import sys

NAMES = """
arrow_left dismiss checkmark add subtract search settings more_vertical more_horizontal chevron_down chevron_right
play pause previous next arrow_shuffle sparkle arrow_repeat_all arrow_repeat_1 heart text_bullet_list_ltr
text_bullet_list_add subtract_circle re_order_dots_vertical record person guitar folder folder_open
share edit delete arrow_export_ltr weather_moon timer timer_off music_note_1 mic data_bar_vertical phone speaker_2
speaker_1 home music_note_2 grid list person_circle arrow_trending arrow_trending_down star_emphasis
clock star image image_off alert_on prohibited person_prohibited options save color vehicle_car play_circle
library arrow_swap cloud_arrow_up info text_quote
tag question_circle lock_closed calendar_ltr headphones layer arrow_sync checkmark_circle arrow_download history
""".split()

VARIANTS = ["regular", "filled"]
OUT = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/java/com/juscelino/sonivell/ui/theme/FluentIcons.kt"


def camel(name: str) -> str:
    return "".join(part.capitalize() for part in name.split("_"))


def path_of(repo: pathlib.Path, name: str, variant: str) -> str:
    found = list(repo.glob(f"assets/*/SVG/ic_fluent_{name}_24_{variant}.svg"))
    if len(found) != 1:
        sys.exit(f"{name}-{variant}: {len(found)} arquivos encontrados")
    svg = found[0].read_text()
    if re.search(r"<(circle|rect|line|polyline|polygon|ellipse)\b|transform=|fill-rule", svg):
        sys.exit(f"{name}-{variant}: só caminhos <path> simples são aceitos")
    paths = re.findall(r'<path d="([^"]+)"', svg)
    if not paths:
        sys.exit(f"{name}-{variant}: nenhum caminho")
    return " ".join(paths)


def main() -> None:
    repo = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "/tmp/fluent")
    commit = subprocess.run(["git", "-C", str(repo), "rev-parse", "--short", "HEAD"], capture_output=True, text=True).stdout.strip() or "?"
    out = [
        f"// Gerado a partir de microsoft/fluentui-system-icons @{commit}, licença MIT.",
        "// Copyright (c) 2020 Microsoft Corporation. Não edite à mão: os caminhos vêm dos SVGs oficiais.",
        "package com.juscelino.sonivell.ui.theme",
        "",
        "/** Um ícone do Fluent nas duas variantes que o Sonivell usa (viewBox 0 0 24 24). */",
        "internal class FluentPath(val regular: String, val filled: String)",
        "",
        "/** Os ícones do Fluent UI System Icons usados no app. */",
        "internal object Fluent {",
    ]
    for name in sorted(NAMES):
        out.append(f"    val {camel(name)} = FluentPath(")
        out += [f'        "{path_of(repo, name, v)}",' for v in VARIANTS]
        out.append("    )")
    out.append("}")
    OUT.write_text("\n".join(out) + "\n")
    print(f"{len(NAMES)} ícones gravados em {OUT}")


if __name__ == "__main__":
    main()

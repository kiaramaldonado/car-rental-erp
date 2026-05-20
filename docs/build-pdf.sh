#!/usr/bin/env bash
# Build a single PDF from all the documentation markdown files.
# Requires: pandoc + a LaTeX engine (mactex / texlive / miktex)
#
# Install on macOS:
#   brew install pandoc
#   brew install --cask mactex      (large, ~4 GB)  or
#   brew install --cask basictex    (small, ~100 MB; install missing pkgs ad hoc)
#
set -euo pipefail
cd "$(dirname "$0")"

OUT="CarFleet-ERP-Proyecto-Completo.pdf"

if ! command -v pandoc &>/dev/null; then
  echo "❌ Pandoc no está instalado. Ejecuta: brew install pandoc"
  exit 1
fi

echo "📄 Generando $OUT…"
pandoc \
  00-indice.md \
  01-memoria-descriptiva.md \
  02-memoria-tecnica.md \
  03-pliego-condiciones.md \
  04-presupuesto.md \
  05-planimetria.md \
  06-manual-usuario.md \
  07-lopd-rgpd.md \
  --toc --toc-depth=3 \
  -V geometry:margin=2.5cm \
  -V documentclass=article \
  -V colorlinks=true \
  -V linkcolor=blue \
  -V urlcolor=blue \
  --pdf-engine=xelatex \
  -o "$OUT"

echo "✅ Generado: $(pwd)/$OUT"
ls -lh "$OUT"

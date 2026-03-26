#!/bin/bash
# Script para liberar espacio en disco - OXOO-ANDROID
# Variante SIN tocar Gradle (no borra ~/.gradle)

set -e
echo "=== Liberando espacio en disco (sin Gradle) ==="

# 1. Simuladores iOS no disponibles (~10-30 GB)
echo ""
echo "1. Eliminando simuladores iOS no disponibles..."
xcrun simctl delete unavailable 2>/dev/null || echo "   (ninguno o error)"
echo "   Hecho."

# 2. Caché ShipIt (Cursor updates) (~1.1 GB)
echo ""
echo "2. Limpiando caché ShipIt (Cursor)..."
rm -rf ~/Library/Caches/com.todesktop.230313mzl4w4u92.ShipIt 2>/dev/null || true
echo "   Hecho."

# 3. DMGs ya instalados en Downloads (~600 MB)
echo ""
echo "3. Eliminando DMGs de instalación en Downloads..."
rm -f ~/Downloads/Cursor-darwin-universal.dmg 2>/dev/null || true
rm -f ~/Downloads/Brave-Browser.dmg 2>/dev/null || true
echo "   Hecho."

# 4. Xcode Archives antiguos (~2-3 GB)
echo ""
echo "4. Eliminando Xcode Archives antiguos..."
cd ~/Library/Developer/Xcode/Archives 2>/dev/null || true
if [ -d "$HOME/Library/Developer/Xcode/Archives" ]; then
  cd "$HOME/Library/Developer/Xcode/Archives"
  for dir in 2024-* 2025-0[1-9]-* 2025-10-* 2025-11-*; do
    [ -d "$dir" ] && rm -rf "$dir" && echo "   Eliminado: $dir"
  done
fi
echo "   Hecho."

# 5. Caché general de Cursor
echo ""
echo "5. Limpiando caché de Cursor (Code Cache)..."
rm -rf ~/Library/Caches/Cursor 2>/dev/null || true
echo "   Hecho."

# 6. Caché de Android Studio (si existe)
echo ""
echo "6. Limpiando caché local de Android Studio..."
rm -rf ~/.android/cache 2>/dev/null || true
rm -rf ~/Library/Caches/Google/AndroidStudio* 2>/dev/null || true
echo "   Hecho."

echo ""
echo "=== Resumen ==="
echo "   ShipIt:      ~1.1 GB"
echo "   DMGs:        ~0.6 GB"
echo "   Simulators:  variable"
echo "   Xcode:       ~2-3 GB"
echo "   Cursor:      variable"
echo ""
echo "Ejecuta: df -h /   para ver espacio actual"
echo ""
echo "NOTA: Gradle NO fue modificado."

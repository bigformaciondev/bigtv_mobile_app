#!/bin/bash
# Script para liberar espacio en disco - OXOO-ANDROID
# Estado: ~2.2 GB libres, necesitas ~4+ GB para compilar

set -e
echo "=== Liberando espacio en disco ==="

# 1. Simuladores iOS no disponibles (~puede liberar 10-30 GB)
echo ""
echo "1. Eliminando simuladores iOS no disponibles..."
xcrun simctl delete unavailable 2>/dev/null || echo "   (ninguno o error)"
echo "   Hecho."

# 2. Caché de Gradle (~1.1 GB) - se volverá a descargar
echo ""
echo "2. Limpiando caché de Gradle..."
rm -rf ~/.gradle/caches
rm -rf ~/.gradle/daemon
echo "   Hecho."

# 3. Caché de actualizaciones Cursor (~1.1 GB)
echo ""
echo "3. Limpiando caché ShipIt (Cursor updates)..."
rm -rf ~/Library/Caches/com.todesktop.230313mzl4w4u92.ShipIt 2>/dev/null || true
echo "   Hecho."

# 4. DMGs ya instalados en Downloads (~600 MB)
echo ""
echo "4. Eliminando DMGs de instalación en Downloads..."
rm -f ~/Downloads/Cursor-darwin-universal.dmg 2>/dev/null || true
rm -f ~/Downloads/Brave-Browser.dmg 2>/dev/null || true
echo "   Hecho."

# 5. Archives viejos de Xcode (mantener últimos 3 meses)
echo ""
echo "5. Eliminando Xcode Archives antiguos (antes de dic 2025)..."
cd ~/Library/Developer/Xcode/Archives 2>/dev/null || exit 0
for dir in 2024-* 2025-0[1-9]-* 2025-10-* 2025-11-*; do
  [ -d "$dir" ] && rm -rf "$dir" && echo "   Eliminado: $dir"
done
echo "   Hecho."

echo ""
echo "=== Resumen de espacio liberado (aproximado) ==="
echo "   Gradle:     ~1.1 GB"
echo "   ShipIt:     ~1.1 GB"
echo "   DMGs:       ~0.6 GB"
echo "   Simulators: variable (ver arriba)"
echo "   Xcode:      ~2–3 GB"
echo ""
echo "Ejecuta: df -h /   para ver espacio actual"
echo "Luego:   ./gradlew assembleDebug   para compilar"

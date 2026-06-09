#!/usr/bin/env bash
# =============================================================================
# build.sh – Compile and package the BlueJ AI Assistant extension
#
# Prerequisites:
#   - Java 17+ JDK  (javac must be on PATH)
#   - bluej-extensions2.jar in the lib/ directory
#
# Usage:
#   chmod +x build.sh
#   ./build.sh
#
# Output:
#   dist/BlueJAIAssistant.jar   ← copy this into BlueJ's extensions2/ folder
# =============================================================================

set -e  # exit immediately on any error

# ---------------------------------------------------------------------------
# 0. Verify javac is available
# ---------------------------------------------------------------------------
if ! command -v javac &> /dev/null; then
  echo "[ERROR] javac not found. Please install Java 17+ JDK and add it to PATH."
  exit 1
fi
echo "[INFO] Using javac $(javac -version 2>&1)"

# ---------------------------------------------------------------------------
# 1. Verify BlueJ Extensions API jar is present
# ---------------------------------------------------------------------------
EXTENSIONS_JAR="lib/bluej-extensions2.jar"
if [ ! -f "$EXTENSIONS_JAR" ]; then
  echo "[ERROR] $EXTENSIONS_JAR not found."
  echo ""
  echo "  Download it from your BlueJ installation:"
  echo "    Linux/macOS : <bluej-install>/lib/extensions2/bluej-extensions2.jar"
  echo "    Windows     : C:\\Program Files\\BlueJ\\lib\\extensions2\\bluej-extensions2.jar"
  echo ""
  echo "  Then copy it to lib/bluej-extensions2.jar and re-run this script."
  exit 1
fi

# ---------------------------------------------------------------------------
# 2. Prepare output directories
# ---------------------------------------------------------------------------
echo "[INFO] Cleaning previous build..."
rm -rf build/classes dist
mkdir -p build/classes dist

# ---------------------------------------------------------------------------
# 3. Compile
# ---------------------------------------------------------------------------
echo "[INFO] Compiling sources..."
javac --release 17 \
  -cp "$EXTENSIONS_JAR" \
  -d build/classes \
  src/extension/util/ConfigLoader.java \
  src/extension/ai/OpenRouterClient.java \
  src/extension/ui/ResultDialog.java \
  src/extension/ui/BaseAIDialog.java \
  src/extension/ui/ExplainDialog.java \
  src/extension/ui/GenerateMethodDialog.java \
  src/extension/ui/GenerateJavaDocDialog.java \
  src/extension/BlueJAIAssistant.java

echo "[INFO] Compilation successful."

# ---------------------------------------------------------------------------
# 4. Add service descriptor (BlueJ extension discovery)
# ---------------------------------------------------------------------------
mkdir -p build/classes/META-INF/services
echo "extension.BlueJAIAssistant" > build/classes/META-INF/services/bluej.extensions2.Extension

# ---------------------------------------------------------------------------
# 5. Bundle config.properties template inside the JAR
# ---------------------------------------------------------------------------
cp config.properties build/classes/config.properties

# ---------------------------------------------------------------------------
# 6. Package JAR
# ---------------------------------------------------------------------------
echo "[INFO] Packaging JAR..."
jar cf dist/BlueJAIAssistant.jar -C build/classes .

echo ""
echo "============================================================"
echo "  Build complete!"
echo "  Output: dist/BlueJAIAssistant.jar"
echo ""
echo "  Installation:"
echo "    1. Edit config.properties – add your OPENROUTER_API_KEY"
echo "    2. Copy dist/BlueJAIAssistant.jar to:"
echo "         Linux/macOS : ~/.bluej/extensions2/"
echo "         Windows     : %APPDATA%\\BlueJ\\extensions2\\"
echo "    3. Copy config.properties to the same directory"
echo "    4. Restart BlueJ"
echo "    5. Use menu: Tools > AI Assistant > Explain Code"
echo "============================================================"

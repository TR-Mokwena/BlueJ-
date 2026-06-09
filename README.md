# BlueJ AI Assistant – Extension

A BlueJ extension that adds an **AI Assistant** menu to the IDE.  
Click **AI Assistant → Explain Code**, paste Java code, and get a  
beginner-friendly explanation powered by OpenRouter (GPT-4o-mini).

---

## Project Structure

```
bluej-ai-assistant/
├── src/
│   └── extension/
│       ├── BlueJAIAssistant.java      ← Extension entry point + menu
│       ├── ai/
│       │   └── OpenRouterClient.java  ← HTTP calls to OpenRouter API
│       ├── ui/
│       │   ├── ExplainDialog.java     ← Code-input dialog + loading indicator
│       │   └── ResultDialog.java      ← Scrollable explanation dialog
│       └── util/
│           └── ConfigLoader.java      ← Reads config.properties
├── lib/
│   └── bluej-extensions2.jar          ← BlueJ API (copy from your BlueJ install)
├── dist/
│   └── BlueJAIAssistant.jar           ← Built extension (after running build.sh)
├── config.properties                   ← API key configuration
├── build.sh                            ← Build script
└── README.md
```

---

## Class Descriptions

### `extension.BlueJAIAssistant`
The main extension class. BlueJ discovers it via the service loader file at  
`META-INF/services/bluej.extensions2.Extension`.  
- Extends `bluej.extensions2.Extension`
- Registers a custom `MenuGenerator` that injects an **AI Assistant** top-level menu
- Inner class `AIMenuGenerator` returns a `JMenu` containing the "Explain Code" item

### `extension.ai.OpenRouterClient`
Handles all HTTP communication with OpenRouter.
- Uses Java 11+ `HttpClient` (no external libraries)
- Builds the JSON request body manually (no Jackson/Gson needed)
- Parses the `content` field from the response JSON with a lightweight scanner
- Loads the API key via `ConfigLoader`

### `extension.ui.ExplainDialog`
A modal Swing dialog with a code-input text area.
- Monospaced font text area with placeholder text
- "Explain ▶" button launches a `SwingWorker` background thread
- Shows a `LoadingDialog` (indeterminate progress bar) during the API call
- On success: closes itself and opens `ResultDialog`
- On error: shows an `JOptionPane` error message

### `extension.ui.ResultDialog`
A non-modal scrollable dialog that displays the AI explanation.
- Word-wrapped read-only `JTextArea`
- "Copy to Clipboard" button with visual confirmation
- "Close" button (also triggered by Enter key)

### `extension.util.ConfigLoader`
Reads `config.properties` with a two-step search:
1. Current working directory (filesystem)
2. Classpath (inside JAR) as fallback

Thread-safe via double-checked locking.

---

## Prerequisites

- **Java 17+** JDK installed (`javac` on PATH)
- **BlueJ 5.x** installed (provides the real `bluej-extensions2.jar` at runtime)
- An **OpenRouter account** and API key – free tier available at https://openrouter.ai

---

## Build Instructions

### Step 1 – Get the BlueJ Extensions API JAR

Copy `bluej-extensions2.jar` from your BlueJ installation into the `lib/` directory:

| OS | Path |
|----|------|
| Linux | `/usr/share/bluej/lib/extensions2/bluej-extensions2.jar` |
| macOS | `/Applications/BlueJ.app/Contents/Resources/Java/lib/extensions2/bluej-extensions2.jar` |
| Windows | `C:\Program Files\BlueJ\lib\extensions2\bluej-extensions2.jar` |

```bash
cp /usr/share/bluej/lib/extensions2/bluej-extensions2.jar lib/
```

### Step 2 – Add your API key

Edit `config.properties`:

```properties
OPENROUTER_API_KEY=sk-or-v1-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

### Step 3 – Build

```bash
chmod +x build.sh
./build.sh
```

This produces `dist/BlueJAIAssistant.jar`.

### Manual compilation (without build.sh)

```bash
mkdir -p build/classes dist

javac --release 17 \
  -cp lib/bluej-extensions2.jar \
  -d build/classes \
  src/extension/util/ConfigLoader.java \
  src/extension/ai/OpenRouterClient.java \
  src/extension/ui/ResultDialog.java \
  src/extension/ui/ExplainDialog.java \
  src/extension/BlueJAIAssistant.java

mkdir -p build/classes/META-INF/services
echo "extension.BlueJAIAssistant" > build/classes/META-INF/services/bluej.extensions2.Extension
cp config.properties build/classes/config.properties

jar cf dist/BlueJAIAssistant.jar -C build/classes .
```

---

## BlueJ Installation Instructions

### Per-user installation (recommended)

| OS | Directory |
|----|-----------|
| Linux/macOS | `~/.bluej/extensions2/` |
| Windows | `%APPDATA%\BlueJ\extensions2\` |

```bash
# Linux/macOS example
mkdir -p ~/.bluej/extensions2
cp dist/BlueJAIAssistant.jar ~/.bluej/extensions2/
cp config.properties ~/.bluej/extensions2/
```

> **Important:** Place `config.properties` in the **same directory** as the JAR.  
> `ConfigLoader` looks there first so you don't need to rebuild when changing the key.

### System-wide installation

Copy the JAR to BlueJ's own `lib/extensions2/` folder inside the installation directory.

### Verify installation

1. Start (or restart) BlueJ
2. Open **Tools** menu → you should see **AI Assistant**
3. Click **AI Assistant → Explain Code**

---

## Usage

1. Open BlueJ and load any project (or start a new one)
2. Go to **Tools → AI Assistant → Explain Code**
3. Paste Java code into the text area
4. Click **Explain ▶**
5. Wait for the loading indicator to finish (~5–15 seconds)
6. Read the explanation in the result dialog
7. Optionally click **Copy to Clipboard**

---

## Troubleshooting

| Symptom | Fix |
|---------|-----|
| "AI Assistant" menu not visible | Ensure the JAR is in the correct `extensions2/` folder and BlueJ was restarted |
| "OPENROUTER_API_KEY is not set" error | Add your key to `config.properties` next to the JAR |
| HTTP 401 error | Your API key is invalid or expired – check at https://openrouter.ai/keys |
| HTTP 429 error | Rate limit hit – wait a moment and try again |
| Extension not listed in BlueJ Preferences > Extensions | BlueJ may not support Extensions2; ensure you are on BlueJ 5.x |

---

## API Details

- **Endpoint:** `POST https://openrouter.ai/api/v1/chat/completions`
- **Model:** `openai/gpt-4o-mini`
- **Max tokens:** 1500
- **Timeout:** 60 seconds

The prompt instructs the model to explain code for a beginner, covering:
1. What the code does
2. How it works
3. Important Java concepts used
4. Potential improvements

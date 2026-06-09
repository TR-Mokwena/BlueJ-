# BlueJ AI Assistant – Extension

A BlueJ extension that adds an **AI Assistant** menu to the IDE, powered by OpenRouter (GPT-4o-mini).  
Built for beginner Java students to get instant help without leaving BlueJ.

**Features:**
- **Explain Code** – paste any Java snippet and get a beginner-friendly breakdown
- **Generate Method** – describe what you want in plain English, get working Java code
- **Generate JavaDoc** – auto-generate professional Javadoc comments for your methods and classes

---

## Project Structure

```
BlueJ-AI-Assistant/
├── src/
│   └── extension/
│       ├── BlueJAIAssistant.java          ← Extension entry point + JavaFX menu
│       ├── ai/
│       │   └── OpenRouterClient.java      ← HTTP calls to OpenRouter API
│       ├── ui/
│       │   ├── BaseAIDialog.java          ← Shared Swing dialog skeleton + SwingWorker
│       │   ├── ExplainDialog.java         ← "Explain Code" dialog
│       │   ├── GenerateMethodDialog.java  ← "Generate Method" dialog
│       │   ├── GenerateJavaDocDialog.java ← "Generate JavaDoc" dialog
│       │   └── ResultDialog.java          ← Scrollable AI output dialog
│       └── util/
│           └── ConfigLoader.java          ← Reads config.properties
├── lib/
│   └── bluej-extensions2.jar             ← BlueJ API (copy from your BlueJ install)
├── config.properties.example             ← API key template (safe to commit)
├── config.properties                     ← Your real API key (DO NOT commit)
├── build.bat                             ← Windows build script
├── build.sh                              ← Linux/macOS build script
└── README.md
```

---

## Class Descriptions

### `extension.BlueJAIAssistant`
Main extension class — discovered by BlueJ via `META-INF/services/bluej.extensions2.Extension`.
- Registers an `AIMenuGenerator` that injects an **AI Assistant** JavaFX menu into the Tools menu
- Menu items use `.setOnAction()` and open Swing dialogs via `SwingUtilities.invokeLater`

### `extension.ui.BaseAIDialog`
Abstract base class shared by all three feature dialogs. Provides:
- Standard dialog layout (instruction label → input panel → Cancel/Action buttons)
- `SwingWorker` background thread for API calls so the UI stays responsive
- A non-closeable `LoadingDialog` (indeterminate progress bar) shown during requests
- Shared `buildCodeArea()` helper for monospaced text areas with placeholder text

### `extension.ui.ExplainDialog`
Paste Java code → AI explains it for a beginner.
Covers: what the code does, how it works, key concepts, and potential improvements.

### `extension.ui.GenerateMethodDialog`
Describe a method in plain English → AI generates complete, documented Java code.
Optional fields: method name, return type, and surrounding class context.

### `extension.ui.GenerateJavaDocDialog`
Paste methods or a full class → AI inserts Javadoc comments throughout.
Three verbosity styles: Standard, Verbose (full detail), Brief (one-liners).

### `extension.ui.ResultDialog`
Non-modal scrollable dialog for displaying AI output.
- Word-wrapped, read-only monospaced text area
- "Copy to Clipboard" button with 2-second confirmation feedback

### `extension.ai.OpenRouterClient`
Handles all HTTP communication with OpenRouter.
- Uses Java 11+ `HttpClient` (no external libraries)
- Builds and parses JSON manually (no Jackson/Gson)
- Single public method: `sendPrompt(String)` — used by all three dialogs

### `extension.util.ConfigLoader`
Reads `config.properties` with a two-step search:
1. Current working directory (filesystem — for user overrides)
2. Classpath inside the JAR (fallback)

Thread-safe via double-checked locking.

---

## Prerequisites

- **Java 17+** JDK (`javac` on PATH)
- **BlueJ 5.x** installed
- An **OpenRouter account** and API key — free tier available at https://openrouter.ai

---

## Build Instructions

### Step 1 – Get the BlueJ API JAR

In newer BlueJ versions the extensions API is bundled inside `bluej.jar`. Copy it into `lib/`:

**Windows:**
```powershell
Copy-Item "D:\BlueJ\lib\bluej.jar" "lib\bluej-extensions2.jar"
```

**Linux/macOS:**
```bash
cp /usr/share/bluej/lib/bluej.jar lib/bluej-extensions2.jar
# or from macOS app bundle:
cp /Applications/BlueJ.app/Contents/Resources/Java/lib/bluej.jar lib/bluej-extensions2.jar
```

> If your BlueJ install has a standalone `bluej-extensions2.jar` in `lib/extensions2/`, use that instead.

### Step 2 – Add your API key

Copy the template and fill in your key:
```powershell
Copy-Item config.properties.example config.properties
```
Then edit `config.properties`:
```properties
OPENROUTER_API_KEY=sk-or-v1-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

### Step 3 – Build

**Windows:**
```powershell
.\build.bat
```

**Linux/macOS:**
```bash
chmod +x build.sh
./build.sh
```

Output: `dist\BlueJAIAssistant.jar`

---

## Installation

Copy the built JAR and your `config.properties` into BlueJ's extensions folder:

**Windows:**
```powershell
New-Item -ItemType Directory -Force "$env:APPDATA\BlueJ\extensions2"
Copy-Item "dist\BlueJAIAssistant.jar" "$env:APPDATA\BlueJ\extensions2\"
Copy-Item "config.properties"         "$env:APPDATA\BlueJ\extensions2\"
```

**Linux/macOS:**
```bash
mkdir -p ~/.bluej/extensions2
cp dist/BlueJAIAssistant.jar ~/.bluej/extensions2/
cp config.properties ~/.bluej/extensions2/
```

> Place `config.properties` in the **same directory** as the JAR. `ConfigLoader` looks there first,  
> so you can update your API key without rebuilding.

Restart BlueJ — the **Tools → AI Assistant** menu should appear.

---

## Usage

| Feature | How to access | What to provide |
|---|---|---|
| Explain Code | Tools → AI Assistant → Explain Code | Paste any Java code |
| Generate Method | Tools → AI Assistant → Generate Method | Plain-English description + optional name/return type/context |
| Generate JavaDoc | Tools → AI Assistant → Generate JavaDoc | Paste methods or a full class; choose verbosity style |

All features show a loading spinner while waiting for the AI (~5–15 seconds) and open a result dialog with a **Copy to Clipboard** button.

---

## Troubleshooting

| Symptom | Fix |
|---|---|
| "AI Assistant" menu not visible | Ensure the JAR is in `extensions2/` and BlueJ was restarted |
| "OPENROUTER_API_KEY is not set" | Add your key to `config.properties` next to the JAR |
| HTTP 401 | API key invalid or expired — check at https://openrouter.ai/keys |
| HTTP 429 | Rate limit hit — wait a moment and try again |
| Compilation error: `MenuItem not found` | Add JavaFX jars to the classpath (see `build.bat` — they are pulled from your BlueJ install) |
| Extension not listed in BlueJ Preferences → Extensions | Ensure you are on BlueJ 5.x+ |

---

## API Details

- **Provider:** [OpenRouter](https://openrouter.ai)
- **Endpoint:** `POST https://openrouter.ai/api/v1/chat/completions`
- **Model:** `openai/gpt-4o-mini`
- **Max tokens:** 2000
- **Timeout:** 90 seconds

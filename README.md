# BlueJ AI Assistant

A BlueJ extension that adds an **AI Assistant** menu with three tools:

- **Explain Code** – paste Java code, get a beginner-friendly explanation
- **Generate Method** – describe what you want, get working Java code
- **Generate JavaDoc** – paste your code, get Javadoc comments added automatically

---

## Setup

### 1. Get an API key
Sign up at [openrouter.ai](https://openrouter.ai) (free), go to **Keys**, and create a new key.

### 2. Add your key
Open `config.properties` and replace the placeholder:
```
OPENROUTER_API_KEY=your_key_here
```

### 3. Build
```
build.bat
```

### 4. Install
Copy both files into BlueJ's extensions folder:

| File | Destination |
|------|-------------|
| `dist\BlueJAIAssistant.jar` | `%APPDATA%\BlueJ\extensions2\` |
| `config.properties` | `%APPDATA%\BlueJ\extensions2\` |

### 5. Restart BlueJ
The menu appears under **Tools → AI Assistant**.

---

## Requirements

- Java 17+
- BlueJ 5.x
- The `bluej.jar` from your BlueJ install copied to `lib\bluej-extensions2.jar`

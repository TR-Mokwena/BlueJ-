# Installation Guide

## Step 1 – Download

Go to the [latest release](https://github.com/TR-Mokwena/BlueJ-/releases/tag/v2.1.0) and download:

- `BlueJAIAssistant.jar`
- `config.properties`

## Step 2 – Get an API key

1. Sign up at [openrouter.ai](https://openrouter.ai) (free)
2. Go to **Keys** and create a new key
3. Open `config.properties` and replace `your_key_here` with your key:

```
OPENROUTER_API_KEY=sk-or-v1-xxxxxxxxxxxxxxxx
```

## Step 3 – Install

Copy both files to BlueJ's extensions folder:

1. Press `Win + R`, type `%APPDATA%\BlueJ\extensions2\` and hit Enter
2. If the folder doesn't exist, create it
3. Copy `BlueJAIAssistant.jar` and `config.properties` into that folder

## Step 4 – Restart BlueJ

Close and reopen BlueJ. You should see **Tools → AI Assistant** in the menu bar.

---

## Using the extension

| Feature | How to access | What to do |
|---|---|---|
| Explain Code | Tools → AI Assistant → Explain Code | Paste any Java code and click Explain |
| Generate Method | Tools → AI Assistant → Generate Method | Describe what the method should do |
| Generate JavaDoc | Tools → AI Assistant → Generate JavaDoc | Paste your code and choose a style |
| Generate Class | Tools → AI Assistant → Generate Class | Describe a class — it gets added to your open project |
| Generate Project | Tools → AI Assistant → Generate Project | Describe an entire app — all files are created automatically |

---

## Troubleshooting

| Problem | Fix |
|---|---|
| Menu doesn't appear | Make sure both files are in `%APPDATA%\BlueJ\extensions2\` and BlueJ was restarted |
| "API key not set" error | Check that `config.properties` is in the same folder as the JAR |
| HTTP 401 error | Your API key is invalid — regenerate it at openrouter.ai/keys |
| Dialog doesn't open after first use | Click the menu item again — it may have opened behind the BlueJ window |

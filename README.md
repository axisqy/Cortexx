# Cortex — offline local-LLM chatbot for Android

A local AI chatbot app. No cloud, no API keys — it runs a GGUF model straight
on your phone via `llama.cpp`, with a dark, animated Compose UI.

**Features**
- Pick any `.gguf` model from your phone with the native Android file picker
- Change the system prompt any time from Settings (persisted across restarts)
- Adjustable max response length
- Remembers the last model you loaded and reloads it automatically
- Streaming token-by-token responses with a typing indicator
- No PC needed to build — compiles into an APK via GitHub Actions

## Build it from your phone (Termux / GitHub, no PC)

1. Create a new **empty** GitHub repo (don't initialize with a README).
2. Push this project to it:
   ```
   cd Cortex
   git init
   git add .
   git commit -m "Cortex: offline local LLM chat app"
   git branch -M main
   git remote add origin https://github.com/<your-username>/<your-repo>.git
   git push -u origin main
   ```
3. Go to your repo on GitHub → **Actions** tab → you should see the
   "Build Cortex APK" workflow run automatically (it also runs on every push
   to `main`, or trigger it manually with the "Run workflow" button).
4. Wait for the run to finish (native `llama.cpp` build takes a while, ~20-40 min
   the first time). Open the finished run → scroll to **Artifacts** →
   download `cortex-debug-apk` (or `cortex-release-apk`, smaller/faster).
5. Unzip the artifact on your phone, tap the `.apk`, allow install from this
   source if prompted, install.

## Using the app

- First launch: tap **Choose GGUF model**, pick a `.gguf` file from your
  phone's storage (downloaded from HuggingFace, etc). The app copies it into
  private app storage and loads it.
- Tap the sliders icon (top right) to open **Settings**:
  - Edit the **system prompt** any time — it re-applies live if a model is loaded.
  - Change the **model** (swap to a different GGUF file).
  - Adjust **max tokens per reply**.
  - Clear the on-screen chat history.
- The colored dot under "Cortex" in the top bar shows model status:
  gray = no model, orange = generating, green = ready.

## Notes

- Min Android version: Android 13 (minSdk 33), arm64-v8a and x86_64 supported.
- Bigger models = slower + more RAM. Start with a small quantized model
  (e.g. a Q4_K_M GGUF in the 1–4B parameter range) to make sure everything
  works before trying anything huge.
- The release build is signed with the default debug key (so it installs
  without any keystore setup) — fine for personal use, not for the Play Store.
- The native build pulls `llama.cpp` source automatically during the GitHub
  Actions build (pinned to a fixed commit for reproducibility) — you don't
  need to vendor it yourself.

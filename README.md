# Script Engine - Podcast Reformatting Application

Script Engine is a pristine, premium-styled Android application that adapts the **slow, contemplative, observational narrative tradition of Sir David Attenborough** to reformat podcast briefs, outlines, and raw drafts into broadcast-ready, masterpiece scripts of exactly 19,000 to 20,000 characters.

## Features

### 🎨 Visual & Architectural Design
- **Elegant Dark Theme**: Fully integrated Material 3 theme featuring a warm slate canvas (`#1C1B1F`), cozy dark violet elevated panels (`#2B2930` card surfaces), rich lavender active accents (`#D0BCFF`), and high-contrast text layers (`#E6E1E5` and `#938F99`).
- **Fluid Capsule Shapes & Rounding**: Consistent layout curvatures representing high-fidelity Material Design 3 guidelines:
  - Deep elevated layouts and main editor text cards styled with `24.dp` / `28.dp` corner roundings.
  - Interactive chip sliders, connection parameter overrides, and archive files styled with sleek `12.dp` and `16.dp` capsule boundaries.
  - Primary script expansion trigger button shaped into a gorgeous `28.dp` pill with an implicit high-contrast violet label over deep lavender backdrop.
- **Ergonomic Bottom Navigation**: A beautiful responsive mobile tab controller at the bottom edge of the portaged interface, leveraging clean active pills (`#4A4458` highlighted container) for instant eye-guided focus tracking.
- **Asymmetric Typography**: Beautiful integration of technical monospace for settings/trackers and high-contrast system serif for deep, focused reading.

### 🧠 Model Engine Configuration
- **Unmatched Versatility**: Full system support for five provider endpoints:
  - **Gemini API**: Native, direct integration of Gemini models with auto-fallback to AI Studio user keys.
  - **Ollama**: Local containerized connectivity (configured with default emulator loopback `http://10.0.2.2:11434`).
  - **OpenRouter**: Meta Llama completions with technical referring headers.
  - **Nous**: Inference endpoints using Hermes models.
  - **Remote Custom Server**: Flexible, OpenAI-compatible REST configurations.
- **User Settings Toggle**: Clean expanding parameters pane to toggle base URLs, API keys, and target models in real-time.

### 💾 Local History (Room Database)
- **Automatic Saving**: Executing expansions instantly saves outputs to reactive, persistent SQLite tables.
- **Historical Recalls**: Instantly reload past scripts back into perspective, copy, check lengths, or delete individual files automatically via the archive viewer.

### 📏 Script Budget Tracker
- **Budget Metrics**: Character counters dynamically gauge letter allocations in real-time.
- **Color Indication States**:
  - `Amber`: Under budget (< 19k characters).
  - `Green`: In-budget alignment range (19k - 20k characters).
  - `Red`: Budget excess (> 20k characters).

---

## Technical Specifications
- **Development Toolchain**: Jetpack Compose, Kotlin, Coroutines, Room Persistence, Retrofit, and Moshi Serialization.
- **Robust Networking**: OkHttp connection boundaries boosted to 90 seconds to secure long-standing generation intervals completely.
- **Edge-to-Edge Fluidity**: WindowInsets safe boundaries implemented meticulously to prevent notch or navigation overlaps on all physical devices.

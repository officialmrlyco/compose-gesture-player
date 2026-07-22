# compose-gesture-player 🎬

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](https://opensource.org/licenses/MIT)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-1.6.0-4285F4?style=for-the-badge&logo=android)](https://developer.android.com/jetpack/compose)
[![Media3 ExoPlayer](https://img.shields.io/badge/Media3_ExoPlayer-1.2.1-FF1744?style=for-the-badge&logo=android)](https://developer.android.com/guide/topics/media/media3)

A high-performance, standalone **Jetpack Compose + Media3 ExoPlayer library** that equips Android video players with YouTube/VLC-style touch gestures, glassmorphism HUD toasts, and aspect ratio scaling.

## 👆 The Universal Gesture SDK (New!)

We have completely overhauled the architecture to move beyond a simple ExoPlayer wrapper. `compose-gesture-player` is now a massive, multi-module **Universal Interaction Framework** for Jetpack Compose!

### 1. The Universal Modifier
You can now attach the intelligent gesture engine to **ANY** Compose component (Images, PDFs, AR Canvases, Video Players) using a single modifier:
```kotlin
Modifier.mediaGestures(gestureEngine)
```

### 2. The Plugin Ecosystem
Don't want to build gestures from scratch? Swap out your entire UX paradigm with a single line of code!
*   **`YouTubeGesturesPlugin`**: Adds double-tap to seek, vertical swipe for volume/brightness.
*   **`TikTokGesturesPlugin`**: Adds vertical swipe to scroll feeds, single tap to pause, double tap to like.

### 3. The Overlay Framework
No more Z-indexing nightmares. The SDK includes a strict `OverlayFramework` that intelligently layers:
1.  **Media Layer** (ExoPlayer, Image)
2.  **Gesture Interceptor Layer**
3.  **Animations Layer** (Physics-based Seek Ripples)
4.  **Controls Layer** (Material 3 or Minimal Themes)
5.  **Interactive Layer** (Live Chat, Quizzes, Ads)

### 4. Player Agnostic
ExoPlayer is now completely hidden behind the `GesturePlayerController` interface in the `:player-exoplayer` module. Want to swap to VLC or Media3 in the future? Your gesture and UI code won't have to change at all!

---

## 🚀 Quick Start

## ⚡ Key Features
- 💡 **Left-Side Vertical Drag**: Smooth screen brightness adjustment with live percentage HUD.
- ⏩ **Double-Tap Seek**: Double-tap left/right screen half to rewind (-10s) or fast-forward (+10s) with animated ripple feedback.
- ⏱️ **Horizontal Seek Drag**: Drag anywhere across the player for high-precision timeline scrubbing.
- 📐 **Aspect Ratio Modes**: Toggle seamlessly between `Fit` (letterbox), `Crop` (zoom), and `Stretch` (fill).
- 🔒 **Lock Screen Mode (Anti-Touch)**: Disable all touch gestures and controls to prevent accidental interruptions.
- 🏎️ **Playback Speed Cycler**: Easily switch playback speeds (0.5x, 1x, 1.25x, 1.5x, 2x).
- 🖼️ **Picture-in-Picture (PiP)**: Built-in trigger to enter Android's native PiP mode and automatically hide controls.
- ⏱️ **Customizable Timeout**: Configure the auto-hide delay for controls (`controlsTimeoutMs`).
- 🛡️ **Fail-Safe Recovery**: Gracefully handles network drops or invalid stream URLs with a clean, retriable error screen.
- 🎨 **Pure-Black Aesthetics**: Designed in pure `#000000` dark theme with brand customizable accent colors.

---

## 🖐️ Touch Gesture Map

```
  ┌───────────────────────────┬───────────────────────────┐
  │                           │                           │
  │   Left 40% Drag Up/Down   │   Right 40% Drag Up/Down  │
  │     [ Brightness HUD ]    │       [ Volume HUD ]      │
  │                           │                           │
  ├───────────────────────────┼───────────────────────────┤
  │   Double Tap Left Half    │   Double Tap Right Half   │
  │       [ -10s Rewind ]     │    [ +10s Fast-Forward ]  │
  │                           │                           │
  └───────────────────────────┴───────────────────────────┘
               Horizontal Drag = Precision Seek Scrub
```

---

## 📦 Installation

Add the dependency to your module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.officialmrlyco:compose-gesture-player:1.1.0")

    // Media3 ExoPlayer dependencies
    implementation("androidx.media3:media3-exoplayer:1.2.1")
    implementation("androidx.media3:media3-ui:1.2.1")
}
```

---

## 💡 Usage Example

```kotlin
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.officialmrlyco.gestureplayer.GestureVideoPlayer

@Composable
fun VideoPlayerScreen() {
    GestureVideoPlayer(
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        modifier = Modifier.fillMaxSize(),
        brandAccent = Color(0xFFFF1744),
        autoPlay = true,
        onError = { errorMessage ->
            println("Playback error encountered: $errorMessage")
        }
    )
}
```

---

## 📄 License

Distributed under the **MIT License**. See `LICENSE` for details.
Created by **[@officialmrlyco](https://github.com/officialmrlyco)** — *LYCO TECHNOLOGIES ("We all Have Magic Inside Us")*.

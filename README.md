# NEXSUS VISION 1.0.0 — integration candidate

Native Android floating pet for Xiaomi Pad 8 Pro / HyperOS 3. Kotlin + Android Views/Canvas.

## Implemented in this branch
- Existing neon palettes and five-part color customizer.
- Animated idle bob and blinking; simple mood states (happy, sleepy, curious, irritated).
- Holographic ring treatment.
- Basic accessory overlays: glasses, headphones, mask and collar.
- Local module switches persisted in SharedPreferences.
- Local clock HUD.
- Basic digital-room frame scene.
- Existing overlay show/hide and drag behavior.

## Module status
| Module | Status |
|---|---|
| Live reactions | Basic animation implemented |
| Hologram | Basic visual effect implemented |
| Radial menu | Basic visual overlay; actions are not fully wired |
| Mood system | Basic moods; persistence/automatic mood logic not implemented |
| Mini-HUD | Clock only; battery/network/weather not implemented |
| Music mode | Placeholder switch; MediaSession integration not implemented |
| Teleportation | Placeholder interaction; actual window relocation not implemented |
| Wardrobe | Basic accessory drawing; selection is not persisted |
| Voice personality | Placeholder switch; no voice provider or microphone integration |
| Digital room | Basic visual frame only; no separate interactive room |

## Permissions and privacy
The app currently requests only the overlay permission. It does not activate a microphone, camera, notification listener, or Accessibility service. No AI provider or paid API is connected.

## Build and verification
This branch contains source code. It has not yet been compiled, installed, or tested on the physical tablet. Import it in Code on the Go, run Gradle Sync, then build the debug APK. Fix any toolchain or compile errors before treating this as a stable release.

## Development branch
`release/v1.0.0` — integration candidate based on the v0.3.0 main branch. The version number is set to 1.0.0 for integration work; it is not a claim that every roadmap feature is complete.

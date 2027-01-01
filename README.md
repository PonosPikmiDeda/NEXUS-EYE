# NEXUS EYE v0.3.0

Native Android floating pet prototype for Xiaomi Pad 8 Pro / HyperOS 3.

## v0.3.0
- Added monochrome **Void / Пустоты** skin: near-black body, white outline and eyes, silver accents.
- Five independently configurable parts: outline, body, eyes, accents and drag bubble.
- In-app constructor cycles each part through a color palette; settings persist in SharedPreferences.
- Reset action and live overlay refresh.
- Preserved show/hide, drag bubble and thinking rotation.

## Build
Open in Code on the Go, sync Gradle and build the debug APK.

## Limitations
Source-only; not yet compiled or tested on the physical tablet. Overlay permission must be granted manually. Voice, microphone, notifications, Accessibility and Android system actions are not implemented in this version.
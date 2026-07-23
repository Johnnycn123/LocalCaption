# Real-device validation / 真机验证

Validation date: 2026-07-23

| Item | Result |
| --- | --- |
| Device | OnePlus PHB110 |
| Android | Android 16 |
| ABI | `arm64-v8a` |
| Debug APK install | Passed via `adb install -r` |
| App launch | Passed |
| Offline Accurate model startup | Passed |
| Live recognition state | Passed |
| Real transcript observed | `那` / `那呢` |
| Debug APK SHA-256 | `c551d4b985d7634a52dcf88c046c0278b1c04db42c5b9eea2229e1981652b3d2` |
| 30-minute multi-device soak/power test | Skipped by request |

## Captured media

- `oneplus-phb110-home.png` — idle caption screen
- `oneplus-phb110-live-caption.png` — real offline recognition result
- `oneplus-phb110-mode-sheet.png` — recognition-mode selector
- `oneplus-phb110-settings.png` — accessibility and model settings
- `oneplus-phb110-demo.gif` — GitHub-native animated walkthrough assembled only from the real device captures above

The device's OxygenOS security policy rejected ADB `screenrecord` with `Permission denied`, and the system-recorder consent surface is intentionally hidden from ADB capture. The animated walkthrough is therefore used as the repository demo. No mock UI or generated screenshot is included.

# Status — release ledger

Single source of truth for what is shipped, how it was verified, and what is next.
Updated at each milestone; automated asset checksums and build provenance live on GitHub Releases.

## Version line

| Version | Channel | Assets | Notes |
|---|---|---|---|
| `v0.9.0` | baseline tag | — | MGP feature parity + factory bootstrap. No release. |
| `v0.10.0-dev.1` | `dev` prerelease | `patches-0.10.0-dev.1.mpp`, `SHA256SUMS` | First dev-channel build of the Ultimate line. |
| `v0.10.0` | `main` stable | `patches-0.10.0.mpp`, `SHA256SUMS` | Backup Health v1 (observability). |
| `v0.11.0` | `main` stable | `patches-0.11.0.mpp`, `SHA256SUMS` | Comfort & Cleanup declutter toggles (4 flag-backed). |
| `v0.11.1` | `main` stable | `patches-0.11.1.mpp`, `SHA256SUMS` | Honesty pass: README shipped-vs-planned ledger, non-functional retry toggle removed. |
| `v1.0.0` | `main` stable | `patches-1.0.0.mpp`, `SHA256SUMS`, SLSA provenance | First stable release: Full-Speed Background Network Engine + scheduler, Pipeline & Storage Ledger, Comfort & Cleanup (7 filters), Flag Snapshots & Diff, 100% real-APK bindings (8.0.0 & 8.3.0), 18/18 Android 10 emulator E2E verified, brand & homepage overhaul. |

Version numbers are computed by `semantic-release` from conventional commits since the previous tag.
`dev` publishes prereleases (`vX.Y.Z-dev.N`), `main` publishes stable releases.

---

## What shipped in v1.0.0

- **Full-Speed Background Network Engine (`OFF` by default):** non-exported `FOREGROUND_SERVICE_TYPE_DATA_SYNC` service (`FullSpeedNetworkService`), `WIFI_MODE_FULL_LOW_LATENCY` / `WIFI_MODE_FULL_HIGH_PERF` + bounded `PARTIAL_WAKE_LOCK`, `AlarmManager` schedule window transitions (`FullSpeedScheduleReceiver`), Wi-Fi & charging guards, `ThermalGovernor` thermal cut-out (≥ 46 °C pause / < 42 °C resume), live kernel `TrafficStats` metering, and cold-start `START_NOT_STICKY` foreground promotion (verified crash-free across force-stop + cold relaunch).
- **Backup Health & Pipeline Storage Ledger (`OFF` by default):** classified error console over the real `MORPHE_BACKUP` log ring buffer, plus read-only Photos SQLite (`gphotos*.db`) local/cloud ledger and live self-check (spoofed identity, storage policy alignment, GmsCore detection, patch-time Toolkit bindings, Doze exemption, export permissions).
- **Comfort & Cleanup (`OFF` by default):** dedicated Material 3 declutter sheet with 7 independent, reversible Phenotype filters (`Memories Explore`, `Photo Puzzle`, `Create hero banner`, `Create suggestion chips`, `Made-For-You promo shelf`, `Google One avatar ring`, `Gemini blue aura ring`) + one-tap `Reset All`.
- **Flag Snapshots & Diff:** timestamped JSON backups in app-private storage, live diff with risk tiers (`Safe UI`, `Feature Gate`, `High Impact`), and one-tap restore.
- **100% MGP parity:** all 4 consolidated patches (`Morphe Core`, `AMOLED dark theme`, `GmsCore support`, `Custom branding`) targeting Google Photos `8.0.0.1011730683` (stable anchor) through `8.3.0.1032258758` (experimental latest).

---

## Verification ledger — v1.0.0

| Check | Evidence |
|---|---|
| Offline regression suites | **438 / 438 passed** (`tests/security/run.sh`: 193, `tests/fixes/run.sh`: 154 + 5 SQLite timeline assertions, `tests/ultimate/run.sh`: 86) |
| Real stock APK verification | Google Photos `8.0.0.1011730683` and `8.3.0.1032258758` acquired and verified against official Google signing certificate |
| Patch-time symbol bindings | `scripts/verify-bindings.sh` passed **100% bindings, 0 warnings/errors** on both `8.0.0.1011730683` and `8.3.0.1032258758` |
| Real patched APK signature | `morphe-cli patch` → `zipalign` → `apksigner verify` (APK Signature Scheme v2 + v3) verified cleanly |
| Android 10 (API 29) Dual-Build Live-Release E2E | **38 / 38 passed** using the exact published `patches-1.0.0.mpp` (`sha256: f6baeea1...`, verified via `sha256sum -c`) on both **`8.0.0.1011730683`** (**19 / 19**, 0 crashes) and **`8.3.0.1032258758`** (**19 / 19**, 0 crashes) via `scripts/e2e/colab_live_release_e2e.py` with MicroG-RE `7.5.0`: stock-first OFF, live `v1.0.0` settings badge, schedule dialog, foreground `dataSync` service + `MorphePhotos:FullSpeedNetwork` WakeLock + monochrome notification `id=49102`, unfocused survival (`KEYCODE_HOME`), `AlarmManager` schedule tick, force-stop + cold-relaunch auto-restore (stable ≥10s), clean disable, Pipeline Ledger (`Pixel XL`, `GmsCore: Detected`, `Toolkit bindings: Bound`), Comfort & Cleanup (`45763041=false` written & reset), Flag Snapshots (`snap_*.json` saved & diffed), and **0 `FATAL EXCEPTION` / `RemoteServiceException` crashes** |
| Live UI screenshots | 6 fresh `v1.0.0` emulator captures checked into `docs/assets/screenshots/emu-02..07.png` and visually verified |
| Project site & distribution | Live GitHub Pages site (`https://mjyoke1111.github.io/gphotos-ultimate/`), GitHub Discussions, `SECURITY.md`, CI-gated `semantic-release`, `SHA256SUMS`, SLSA provenance attestation, and jsDelivr CDN purge |

Full reproduction commands: [docs/TESTING.md](TESTING.md).

---

## Infrastructure note — hosted runners (resolved)

GitHub-hosted `ubuntu-latest` runners run both `CI` and `Release` normally on the public repository.
The Colab E2E harness ([scripts/e2e/colab_e2e_factory.py](../scripts/e2e/colab_e2e_factory.py)) and Colab release runner (`scripts/colab/release_from_colab.py`) remain available for heavy Android emulator E2E runs and fallback publishing.

---

## Next milestones (`v1.x` / `v2.x`)

1. **Backup Health v2:** item-level failure list + queue retry hooks (`v1.x`).
2. **Storage Rescue:** on-device re-encode to Storage Saver + verified free-up-space ledger (`v1.x`).
3. **Library Power:** smart albums, embedding-based cloud dedup, Takeout date restorer, migration exporter (`v1.x`).
4. **Automation:** local IF-THIS-THEN rules on new media (`v2.x`).

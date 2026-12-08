# Testing & verification

Everything in this document is executed by CI or by the reproducible Colab harness that ships in
[`scripts/e2e/colab_e2e_factory.py`](../scripts/e2e/colab_e2e_factory.py). Nothing here is a
manual "works on my machine" claim.

---

## 1. Offline gates (fast, run on every push)

| Suite | Command | What it proves |
|---|---|---|
| Security | `sh tests/security/run.sh` | URL/host allow-listing, redirect handling, diagnostic redaction — 193 assertions, zero network |
| Fixes | `sh tests/fixes/run.sh` | Timeline SQL rewriting against a real SQLite schema, smali label hygiene, bundle icon, toolkit trash/branding invariants — 154 checks + 5 end-to-end SQLite queries |
| Ultimate | `sh tests/ultimate/run.sh` | Schedule maths (overnight wrap, 24 h, boundary exclusivity), failure classifier, flag-snapshot codec/diff, settings-hook invariants, cold-start service contract, monochrome FGS icon & Android 15 timeout guard — 86 checks |

CI runs all three before the bundle build (`ci.yml → regression`), and the release job refuses to
publish unless CI is green **for that exact commit**.

```bash
sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh
```

---

## 2. Bundle + binding verification

```bash
./gradlew :patches:buildAndroid generatePatchesList
MORPHE_CLI=/path/to/morphe-cli \
  bash scripts/verify-bindings.sh patches/build/libs/patches-*.mpp stock_apks/*.apk
```

`verify-bindings.sh` patches a **real stock APK** with the produced bundle and asserts:

* every required patch-time binding resolved (`Bound …` lines present, no `null`),
* `PhotosBackupHelper` fields bound on 8.1+ targets,
* `Applied: GmsCore support`,
* **zero** `WARNING:` / `ERROR:` / `Exception` lines in the patcher log.

Verified matrix at release time: `8.0.0.1011730683` (stable anchor) and `8.3.0.1032258758`
(latest experimental).

---

## 3. Android runtime end-to-end

The harness boots a **pure AOSP Android 10 (API 29) x86_64** emulator inside a Colab CPU VM (no KVM,
software TCG), installs MicroG-RE and the freshly patched APK, and drives the UI through
`uiautomator` with viewport-safe scrolling.

```bash
colab new -s gphotos-e2e --high-mem
colab exec -s gphotos-e2e -f scripts/e2e/colab_e2e_factory.py \
  --env "GITHUB_TOKEN=$TOKEN" --env "BRANCH=main" --timeout 0
```

### The 19 live-release checks (verified on both `8.0.0.1011730683` and `8.3.0.1032258758` = `38 / 38`)

Run directly against the published GitHub Release `patches-1.0.0.mpp` (`scripts/e2e/colab_live_release_e2e.py`):

| # | Check | Assertion |
|---|---|---|
| 1 | MicroG-RE installed | `app.revanced.android.gms` present |
| 2 | Patched APK installed | `app.morphe.android.apps.photos` present |
| 3 | Cold launch | `HomeActivity` alive, pid non-empty |
| 4 | **Stock-first** | `FullSpeedNetworkService` **not** foreground with defaults |
| 5 | Settings render | Morphe Settings + Full-Speed + Backup Health visible |
| 6 | Live version pill | Settings header displays `v1.0.0` from published `.mpp` manifest |
| 7 | Schedule dialog | `Start: 23:00`, `End: 07:00`, guards, presets |
| 8 | Foreground service | `isForeground=true` for the DataSync service |
| 9 | Locks + notification | `MorphePhotos:FullSpeedNetwork` WakeLock, monochrome notification `id=49102` |
| 10 | Unfocused survival | service still foreground after `KEYCODE_HOME` |
| 11 | Live status | settings chip/subtitle reflects `Full Active` |
| 12 | Schedule window | prefs `1380 → 420` persisted + `AlarmManager` tick registered |
| 13 | Cold restart | force-stop → relaunch restores the service and stays stable ≥10 s |
| 14 | Disable | toggling off stops the service and writes `false` |
| 15 | Pipeline ledger | Pixel spoof + GmsCore detected + bindings bound |
| 16 | Comfort dialog | all 7 declutter filters rendered cleanly |
| 17 | Phenotype write | flag `45763041` written `false` |
| 18 | Flag snapshots | snapshot file written + diff card rendered |
| 19 | Crash scan | zero `FATAL EXCEPTION` / `RemoteServiceException` in logcat |

Screenshots are captured to `docs/assets/screenshots/` (`emu-*.png`) and the machine-readable report
to `/content/e2e/e2e_results.json`.

### Known environment limits

* The Colab VM has **no `/dev/kvm`**; the emulator runs under TCG. Boot ≈3–4 min, install ≈10 min,
  full suite ≈20 min. This is a measurement of emulator speed, not app speed.
* API 29 is used because it is the fastest AOSP image that still covers every code path we ship:
  `FOREGROUND_SERVICE_TYPE_DATA_SYNC`, `WIFI_MODE_FULL_LOW_LATENCY`, `PowerManager.getCurrentThermalStatus`,
  `START_NOT_STICKY` semantics, and dark-mode resource switching. Android 12+/13+ specific
  foreground-start restrictions are covered by the `IllegalStateException` fallback in
  `FullSpeedNetworkManager.startService` and by the code path review in `ARCHITECTURE.md`.
* Google sign-in and real cloud uploads are **not** exercised (no account in CI). Backup behaviour is
  validated at the binding + pipeline level, plus the on-device ledger self-check.

---

## 4. Reproducing a green run from scratch

```bash
# 1. offline gates
sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh

# 2. bundle
./gradlew :patches:buildAndroid generatePatchesList

# 3. bindings against real APKs (8.0.0 stable + 8.3.0 latest)
MORPHE_CLI=... bash scripts/verify-bindings.sh patches/build/libs/patches-*.mpp stock_apks/*.apk

# 4. emulator E2E (Colab)
colab exec -s gphotos-e2e -f scripts/e2e/colab_e2e_factory.py --timeout 0
```

Exit code `0` means every check in §3 passed; `e2e_results.json` lists each one with its detail
string. A non-zero exit prints the failing assertions — treat that as a release blocker.

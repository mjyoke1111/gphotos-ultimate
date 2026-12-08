<div align="center">

<img src="docs/assets/brand/banner.png" alt="GPhotos Ultimate — Morphe patch bundle for Google Photos" width="100%" />

# GPhotos Ultimate

**Stock Google Photos by default. Unlimited backup out of the box. Every power tool opt-in, live, reversible.**

[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-22c55e?style=flat-square)](LICENSE)
[![Patch bundle](https://img.shields.io/github/v/release/mjyoke1111/gphotos-ultimate?style=flat-square&label=bundle&color=0ea5e9)](../../releases)
[![Google Photos](https://img.shields.io/badge/supports%208.0.0%20%E2%80%93%208.3.0-2dd4bf?style=flat-square)](#-supported-google-photos-versions)
[![Emulator E2E](https://img.shields.io/badge/E2E-Android%2010%20emulator%20verified-8b5cf6?style=flat-square)](docs/TESTING.md)
[![Morphe Manager](https://img.shields.io/badge/Morphe-Manager%20compatible-f59e0b?style=flat-square)](https://github.com/MorpheApp)

[Install](#-install--three-steps-zero-setup) &nbsp;·&nbsp; [Features](#-the-ultimate-engine) &nbsp;·&nbsp; [Screenshots](#-screenshots) &nbsp;·&nbsp; [Verification](docs/TESTING.md) &nbsp;·&nbsp; [Architecture](ARCHITECTURE.md) &nbsp;·&nbsp; [Status](docs/STATUS.md) &nbsp;·&nbsp; [Credits](NOTICE.md)

</div>

---

## Why this exists

Morphe Google Photos (MGP) solved the hard part: unmetered Pixel backup, DCIM decoupling, GmsCore
support, and a real settings surface inside Google Photos. GPhotos Ultimate keeps **100% of that**
and adds the things a daily photo library actually needs — fast background transfers, honest backup
diagnostics, and a declutter layer — behind toggles that change nothing until you flip them.

Three commitments define the product more than any feature list:

| Commitment | What it means in practice |
|---|---|
| **Stock-first** | Install it and Google Photos behaves exactly like stock. Only the invisible backup plumbing is default-on. Every Ultimate section ships **OFF**. |
| **Reversible** | Settings are live. No re-patch, no data migration, no "uninstall to go back". Turning a toggle off removes its override entirely. |
| **Honest** | Every number the app shows is computed from real device state (kernel `TrafficStats`, read-only Photos SQLite, `PowerManager`, package manager). No fabricated metrics, no green checkmark for unshipped work. |

---

## ⚡ The Ultimate engine

| Section | What it does | Default |
|---|---|:---:|
| **Full-Speed Background Network** | Foreground `dataSync` priority, high-performance Wi-Fi lock and bounded CPU WakeLock so uploads/downloads stop being throttled when Photos is unfocused or the screen is off — with a schedule window, Wi-Fi/charging guards, and thermal cut-out. | `OFF` |
| **Backup Health** | Classified backup-error console (Identity / Account / Quota / Permission / Network / Server) over the real `MORPHE_BACKUP` log path. | `OFF` |
| **Pipeline & Storage Ledger** | Verifies the active spoof profile, GmsCore binding, patch-time Toolkit bindings, Doze state, and reads cloud/local item counts from read-only Photos SQLite. | `OFF` (read-only) |
| **Comfort & Cleanup** | Seven independent, reversible declutter filters: Memories Explore lane, Photo Puzzle card, Create hero banner, suggestion chips, Made-For-You promo shelf, Google One avatar ring, Gemini aura ring. | `OFF` |
| **Flag Snapshots & Diff** | Saves your Phenotype overrides, diffs them against current state with risk tiers, and restores in one tap after a bad experiment. | — |
| **Everything from MGP** | Backup profiles (Pixel XL / Pixel 5 / Original Device, auto-sync), per-folder backup control, DCIM decoupling, creation interception, AI model seeding, AMOLED theme, GmsCore support, embedded Google-Photos-Toolkit. | as upstream |

<details>
<summary><b>Full-Speed Background Network — how it actually works</b></summary>

Android demotes a backgrounded app out of foreground priority, applies Doze network restrictions,
and puts the Wi-Fi radio into power-save mode. The result: a 2 GB backup trickles at kilobytes per
second unless you sit and stare at the app.

When you enable it, Ultimate:

1. starts a **non-exported `FOREGROUND_SERVICE_TYPE_DATA_SYNC` service** inside Google Photos,
2. acquires `WIFI_MODE_FULL_LOW_LATENCY` (API 29+) / `WIFI_MODE_FULL_HIGH_PERF` plus a **bounded
   `PARTIAL_WAKE_LOCK`** slice that renews only while the session is healthy,
3. registers an **`AlarmManager` boundary alarm** for the schedule window, so the boost starts and
   stops on time even after a reboot or a cold start,
4. watches **thermal state** via the in-tree `ThermalGovernor` and releases every lock at
   battery ≥ 46 °C or critical OS thermal status,
5. reports **real kernel UID byte counters** (`TrafficStats.getUidTxBytes/RxBytes`) in the live
   status card and notification — no synthetic telemetry.

Guards: Wi-Fi-only (default on), charging-only (default off), and a 24-hour or overnight window
(e.g. `23:00 – 07:00`). The service is `START_NOT_STICKY` and re-arms from the app's own
`setContext` hook, which is why a force-stop + relaunch restores it without an Android
`RemoteServiceException`.

</details>

---

## 📸 Screenshots

<div align="center">
  <img src="docs/assets/screenshots/emu-02-settings-top.png" alt="Morphe Settings — Ultimate sections" width="30%" />
  <img src="docs/assets/screenshots/emu-03-schedule-dialog.png" alt="Full-Speed schedule, guards and presets" width="30%" />
  <img src="docs/assets/screenshots/emu-04-settings-active.png" alt="Full-Speed active — live chip and transfer counters" width="30%" />
</div>
<div align="center">
  <img src="docs/assets/screenshots/emu-05-pipeline-ledger.png" alt="Backup pipeline and storage ledger self-check" width="30%" />
  <img src="docs/assets/screenshots/emu-06-comfort.png" alt="Comfort &amp; Cleanup declutter filters" width="30%" />
  <img src="docs/assets/screenshots/emu-07-flag-snapshots.png" alt="Flag snapshots, diff and one-tap restore" width="30%" />
</div>

<p align="center"><sub>Captured by the automated Android 10 emulator end-to-end suite on a real patched APK — see <a href="docs/TESTING.md">docs/TESTING.md</a>.</sub></p>

---

## 🚀 Install — Three Steps, Zero Setup

1. **Patch** — open [Morphe Manager](https://github.com/MorpheApp), pick Google Photos, apply this
   bundle. Defaults are safe: stock behaviour plus the invisible plumbing that makes unlimited
   backup work.
2. **Sign in** — the manager checks for GmsCore/MicroG and guides you if it is missing. With it
   installed, log into your Google account inside the patched app. **No root required.**
3. **Back up** — Photos uploads through the Pixel pipeline at **0 bytes quota**. Open
   *Photos → Settings → Morphe Settings* whenever you want the extras.

<details>
<summary><b>What "zero setup" means, exactly</b></summary>

* The default profile spoofs a Pixel XL identity for unmetered Original Quality backup. This is the
  only always-on behaviour beyond stock.
* Themes, toolbox, and every Ultimate section are **opt-in, default OFF**, and toggle live without
  re-patching.
* Turn everything off and the app is functionally identical to stock Google Photos.

</details>

---

## 🎯 Supported Google Photos Versions

<!-- PATCHES_START EXPANDED -->
> **[v1.0.0](https://github.com/mjyoke1111/gphotos-ultimate/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 4 | `8.0.0.1011730683` (stable)<br><sub>+ 7 experimental (`8.1`–`8.3`)</sub> | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
<!-- PATCHES_END -->

<details>
<summary><b>All targeted versions</b></summary>

| Version | Tier |
|---|---|
| `8.0.0.1011730683` | **Stable anchor** — used for the automated emulator E2E run |
| `8.1.0.1020990585` | Experimental |
| `8.1.0.1023737660` | Experimental |
| `8.2.0.1023899193` | Experimental |
| `8.2.0.1026567706` | Experimental |
| `8.2.1.1030128190` | Experimental |
| `8.2.1.1030301731` | Experimental |
| `8.3.0.1032258758` | Experimental (latest) |

</details>

---

## 🧩 Everything from Morphe Google Photos — kept

Ultimate is a superset: 100% of [MGP](https://github.com/Akash-Sriram/morphe-google-photos) is intact.

| Patch | Default | Description |
|---|:---:|---|
| **Morphe Core** | `ON` | The invisible engine: backup identity spoofing with live-switchable profiles, per-folder backup toggles, on-device AI model seeding, Phenotype flag manager with vetted presets, Material 3 Morphe Settings. |
| **AMOLED dark theme** | `ON` | Pure pitch-black (`#000000`) surfaces on OLED, clean light theme preserved. |
| **GmsCore support** | `ON` | Non-root MicroG operation, push notifications for background uploads, synced account avatars. |
| **Custom branding** | `OFF` | Renames launcher title and icon to Morphe branding. |

Plus dynamic backup profiles with auto-sync, Video Boost passthrough for Pixel 8/9 Pro, creation
interception that exports Made-For-You items locally with original timestamps (so they re-backup at
0 bytes), and the embedded **Google-Photos-Toolkit** utilities.

<details>
<summary><b>⚠️ Server-side nuances inherited from MGP</b></summary>

* **Cloud-rendered creations** — Google's renderer debits real quota. Ultimate intercepts and exports
  them locally with original EXIF, then backs them up through the Pixel pipeline at 0 bytes.
* **Video Boost / Night Sight Video** — only processed for eligible physical devices. Switch to
  Original Device for the upload, switch back to Pixel XL afterwards.
* **"Free up space" percentage** — measures whole-device storage, not spoofed Pixel capacity.

</details>

---

## ✅ Verification — what "it works" means here

| Gate | Evidence |
|---|---|
| Offline regression suites | 436 checks: 193 security, 154 fix + 5 SQLite timeline, 84 Ultimate feature checks (`tests/`) |
| Patch-time symbol bindings | `scripts/verify-bindings.sh` — 100% bindings, 0 warnings on **8.0.0.1011730683** *and* **8.3.0.1032258758** |
| Real patched APK | `morphe-cli patch` → `zipalign` → `apksigner verify` (v2 + v3), official Google certificate asserted on the stock input |
| Android runtime E2E | Android 10 (API 29) emulator on Colab: install → cold launch → settings → enable → foreground service + WakeLock + notification → unfocused survival → schedule alarm → force-stop auto-restore → disable → ledger → comfort → snapshots → crash scan |
| Release pipeline | GitHub Actions CI (tests + bundle) gated before semantic-release publishes `.mpp` + `SHA256SUMS` |

Full reproduction steps, emulator matrix and known limits: **[docs/TESTING.md](docs/TESTING.md)**.

---

## 🗺️ Honest shipped-vs-planned

| Section | Today | Next |
|---|---|---|
| **Full-Speed Background Network** | ✅ shipped — foreground engine, schedule, guards, thermal cut-out, live counters | per-app transfer diagnostics |
| **Backup Health** | ✅ shipped — classified error console | item-level retry + queue priority (`v1.x`) |
| **Pipeline & Storage Ledger** | ✅ shipped — spoof/GmsCore/bindings/Doze self-check, SQLite counts | quota history (`v1.x`) |
| **Comfort & Cleanup** | ✅ shipped — 7 reversible flag-backed filters | upsell/print-store view suppression (`v1.x`) |
| **Flag Snapshots & Diff** | ✅ shipped — save, diff with risk tiers, one-tap restore | import/export bundles (`v1.x`) |
| **Storage Rescue** | 🧭 planned | re-encode to Storage Saver, verified free-up-space (`v1.x`) |
| **Library Power** | 🧭 planned | smart albums, cloud dedup, date restorer, migration exporter (`v1.x`) |
| **Automation** | 🧭 planned | IF-THIS-THEN rules on new media (`v2.x`) |

🧭 means **not in the bundle**. This table is the contract; per-release evidence lives in
[docs/STATUS.md](docs/STATUS.md).

---

<details>
<summary><b>🛠 Build from source / contribute</b></summary>

```bash
git clone https://github.com/mjyoke1111/gphotos-ultimate
cd gphotos-ultimate

# offline gates
sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh

# build the patch bundle (.mpp) + patch list
./gradlew :patches:buildAndroid generatePatchesList
```

Release flow: conventional commits → semantic-release. `dev` publishes `v1.x.y-dev.N` prereleases,
`main` publishes stable. See [docs/RELEASING.md](docs/RELEASING.md) and
[CONTRIBUTING.md](CONTRIBUTING.md).

**Upstream policy:** additivity only. Upstream-owned files are never rewritten without a marker, so
`git fetch upstream && git merge` stays mechanical. Architecture and merge rules:
[ARCHITECTURE.md](ARCHITECTURE.md).

### Upstream lineage

```
RookieEnough/De-Vanced
  └─ Akash-Sriram/morphe-google-photos (MGP)
       └─ mjyoke1111/gphotos-ultimate (this repo, GPL-3.0 derivative)
```

</details>

---

## 🙏 Credits

Built on [MorpheApp](https://github.com/MorpheApp) (patcher + extension toolchain), derived from
[Morphe Google Photos](https://github.com/Akash-Sriram/morphe-google-photos) and
[De-Vanced](https://github.com/RookieEnough/De-Vanced). Toolkit conventions and the embedded
userscript come from [xob0t](https://github.com/xob0t/Google-Photos-Toolkit) (MIT). Additional
inspiration and roadmap credit: Baltiapps/Pixelify-Google-Photos, mtalcott/google-photos-deduper,
TheLastGimbus/GooglePhotosTakeoutHelper, mattwilson1024/google-photos-exif,
anderbggo/GooglePhotosMatcher, garzj/google-photos-migrate, hmy0901/GPhotos-MediaScanner,
polodarb/GMS-Flags-Reborn, RevealedSoulEven/XposedPhotosFIX.

Full component-level provenance, license texts and obligations: **[NOTICE.md](NOTICE.md)** and
**[ATTRIBUTION.md](ATTRIBUTION.md)**.

## ⚖️ Legal

GPL-3.0. This is an independent, **modified** patch bundle — not Morphe, not MGP, not De-Vanced, and
not affiliated with Google LLC. "Google", "Google Photos", "Google One", "Pixel" and "Android" are
trademarks of Google LLC, used only to describe interoperability.

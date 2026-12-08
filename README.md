<div align="center">

<img src="docs/assets/brand/banner.png" alt="GPhotos Ultimate — Morphe patch bundle for Google Photos" width="100%" />

<br />

# GPhotos Ultimate

**Stock Google Photos by default. Unlimited backup out of the box. Every power tool opt-in, live, reversible.**

<p>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/actions/workflows/ci.yml"><img src="https://github.com/mjyoke1111/gphotos-ultimate/actions/workflows/ci.yml/badge.svg" alt="CI" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/releases/latest"><img src="https://img.shields.io/github/v/release/mjyoke1111/gphotos-ultimate?style=flat-square&label=release&color=0ea5e9" alt="Latest Release" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-22c55e?style=flat-square" alt="License: GPL-3.0" /></a>
  <a href="#-supported-google-photos-versions"><img src="https://img.shields.io/badge/Google%20Photos-8.0.0%20%E2%80%93%208.3.0-2dd4bf?style=flat-square" alt="Supported Google Photos 8.0.0 - 8.3.0" /></a>
  <a href="docs/TESTING.md"><img src="https://img.shields.io/badge/emulator%20E2E-18%2F18%20passing-8b5cf6?style=flat-square" alt="Emulator E2E Verified" /></a>
  <a href="https://morphe.software"><img src="https://img.shields.io/badge/Morphe%20Manager-compatible-f59e0b?style=flat-square" alt="Morphe Manager Compatible" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&amp;name=GPhotos%20Ultimate">
    <img src=".github/assets/add-to-morphe.svg" alt="Add GPhotos Ultimate to Morphe Manager" height="44" />
  </a>
</p>

<p>
  <a href="#-install--three-steps-zero-setup">Install</a> &nbsp;&middot;&nbsp;
  <a href="#-the-ultimate-engine">Features</a> &nbsp;&middot;&nbsp;
  <a href="#-live-screenshots">Screenshots</a> &nbsp;&middot;&nbsp;
  <a href="#-architecture">Architecture</a> &nbsp;&middot;&nbsp;
  <a href="#-supported-google-photos-versions">Versions</a> &nbsp;&middot;&nbsp;
  <a href="#-verification--what-it-works-means-here">Verification</a> &nbsp;&middot;&nbsp;
  <a href="#%EF%B8%8F-honest-shipped-vs-planned">Roadmap</a> &nbsp;&middot;&nbsp;
  <a href="NOTICE.md">Credits</a>
</p>

</div>

---

## Why GPhotos Ultimate

[Morphe Google Photos (MGP)](https://github.com/Akash-Sriram/morphe-google-photos) solved the hard part: unmetered Pixel backup, decoupled DCIM, non-root GmsCore support, and a native Material 3 settings screen inside Google Photos. **GPhotos Ultimate** keeps **100% of MGP intact** and adds the daily-driver engine power users actually need — unthrottled background transfers on a schedule, honest backup diagnostics & local SQLite ledger, reversible UI decluttering, and safe flag snapshots — all behind live toggles that change nothing until you flip them.

| Commitment | What it means in practice |
|---|---|
| **Stock-first** | Install it and Google Photos behaves like stock. Only the invisible backup plumbing is default-on. Every Ultimate section ships **OFF**. |
| **Live & reversible** | Every setting toggles live inside *Photos → Settings → Morphe Settings*. No re-patch, no data migration. Turning a toggle off removes its override cleanly. |
| **Honest telemetry** | Every number shown on screen comes from real device state (kernel `TrafficStats`, read-only Photos SQLite, `PowerManager`, `PackageManager`). Zero synthetic metrics, zero claims for unshipped features. |

---

## 🚀 Install — Three Steps, Zero Setup

1. **Add the source** — tap **[Add to Morphe](https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&name=GPhotos%20Ultimate)** on your phone, or paste `mjyoke1111/gphotos-ultimate` into *Morphe Manager → Sources → Add Remote*.
2. **Patch & install** — pick a supported Google Photos APK (`8.0.0.1011730683` stable anchor, or `8.1`–`8.3` experimental), keep the safe defaults (`Morphe Core`, `AMOLED dark theme`, `GmsCore support`), and install.
3. **Sign in & back up** — install **[Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases)** (**no root required**), sign into your Google account, and let Photos back up through the Pixel pipeline at **0 bytes quota**. Open *Photos → Settings → Morphe Settings* whenever you want the Ultimate controls.

<details>
<summary><b>What "zero setup" means — and MicroG note</b></summary>

* The default profile spoofs a **Pixel XL** identity for unmetered Original Quality backup. This is the only always-on behavior beyond stock.
* Every Ultimate section (`Full-Speed Background Network`, `Backup Health`, `Comfort & Cleanup`, `Flag Snapshots`) is **opt-in, default OFF**, and toggles live without re-patching.
* **MicroG requirement:** Use **[Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases)** for non-root installs. Rooted installs with native Google Play Services can disable the `GmsCore support` patch before patching.

</details>

---

## ⚡ The Ultimate Engine

| Section | What it does | Default |
|---|---|:---:|
| **Full-Speed Background Network** | Non-exported `FOREGROUND_SERVICE_TYPE_DATA_SYNC` priority, high-performance / low-latency Wi-Fi lock, and bounded CPU WakeLock so uploads and downloads stay fast when Google Photos is unfocused or the screen is off — with an overnight/custom schedule window, Wi-Fi & charging guards, `AlarmManager` boundary transitions, live `TrafficStats` metering, and automatic thermal cut-out. | `OFF` |
| **Backup Health** | Classified backup-error console (`Identity` · `Account` · `Quota` · `Permission` · `Network` · `Server`) backed directly by the real `MORPHE_BACKUP` diagnostic log ring buffer, with category counts and one-tap copy. | `OFF` |
| **Pipeline & Storage Ledger** | On-device self-check verifying the active spoof profile, GmsCore detection, patch-time Toolkit bindings, Doze exemption, and real cloud vs. local item counts from read-only Photos SQLite (`gphotos*.db`). | `OFF` (read-only) |
| **Comfort & Cleanup** | Seven independent, reversible Phenotype declutter filters in a dedicated Material 3 sheet: Memories Explore lane, Photo Puzzle card, Create hero banner, suggestion chips, Made-For-You promo shelf, Google One avatar ring, and Gemini blue aura ring. | `OFF` |
| **Flag Snapshots & Diff** | Captures timestamped JSON snapshots of your Phenotype overrides, computes live diffs with risk tiers (`Safe UI` · `Feature Gate` · `High Impact`), and rolls back in one tap after any experiment. | — |
| **100% MGP Core** | Live-switchable Pixel XL / Pixel 5 / Original Device profiles with auto-sync, Video Boost passthrough, decoupled DCIM & per-folder backup toggles, timeline folder filter, creation interception, on-device AI model seeding, AMOLED dark theme, GmsCore support, and embedded Google-Photos-Toolkit. | as upstream |

<details>
<summary><b>Deep dive: how Full-Speed Background Network eliminates Android throttling</b></summary>

When Google Photos leaves the foreground, Android demotes the process out of foreground priority, engages Doze network throttling, and drops the Wi-Fi radio into power-save mode — turning a 2 GB library backup into a trickle unless you keep the screen awake.

When enabled, GPhotos Ultimate:

1. Promotes Google Photos via a **non-exported `FOREGROUND_SERVICE_TYPE_DATA_SYNC` service** (`FullSpeedNetworkService`), using foreground `startService()` with an `IllegalStateException` fallback to `startForegroundService()` and `START_NOT_STICKY` semantics — eliminating Android 8–15 cold-start `RemoteServiceException` crashes.
2. Acquires `WIFI_MODE_FULL_LOW_LATENCY` (API 29+) / `WIFI_MODE_FULL_HIGH_PERF` plus a **bounded `PARTIAL_WAKE_LOCK`** slice renewed only while guards and thermals remain healthy.
3. Arms an **`AlarmManager` transition alarm** (`FullSpeedScheduleReceiver`, non-exported) for schedule window boundaries — including overnight wrap-around windows like `23:00 – 07:00` — and re-arms cleanly across cold launches.
4. Monitors device thermals through **`ThermalGovernor`** and automatically releases locks at battery ≥ 46 °C or OS critical thermal status, resuming cleanly once cooled below 42 °C.
5. Displays **real kernel UID counters** (`TrafficStats.getUidTxBytes` / `getUidRxBytes`) in both the live notification (`id=49102`) and the settings sheet.

Read the full spec in [docs/specs/full-speed-network.md](docs/specs/full-speed-network.md).

</details>

---

## 📸 Live Screenshots

Every screen below is captured directly from a real patched `gphotos-ultimate` APK running with **Morphe MicroG-RE** on our automated Android 10 emulator end-to-end suite — zero mockups.

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/emu-02-settings-top.png" alt="Morphe Settings — Ultimate sections" width="100%" /><br />
      <sub><b>Morphe Settings Hub</b><br />Live status chips, Backup, Full-Speed &amp; Health</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/emu-03-schedule-dialog.png" alt="Full-Speed schedule, guards and presets" width="100%" /><br />
      <sub><b>Speed Schedule &amp; Guards</b><br />Time-window pickers, presets, Wi-Fi &amp; thermal guards</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/emu-04-settings-active.png" alt="Full-Speed active — live chip and transfer counters" width="100%" /><br />
      <sub><b>Full-Speed Active</b><br />Live <code>Full Active</code> chip &amp; foreground DataSync priority</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/emu-05-pipeline-ledger.png" alt="Backup pipeline and storage ledger self-check" width="100%" /><br />
      <sub><b>Pipeline &amp; Storage Ledger</b><br />Spoof profile, SQLite counts, GmsCore &amp; binding audit</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/emu-06-comfort.png" alt="Comfort &amp; Cleanup declutter filters" width="100%" /><br />
      <sub><b>Comfort &amp; Cleanup</b><br />7 independent, reversible declutter switches</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screenshots/emu-07-flag-snapshots.png" alt="Flag snapshots, diff and one-tap restore" width="100%" /><br />
      <sub><b>Flag Snapshots &amp; Diff</b><br />Timestamped JSON backups, risk tiers &amp; 1-tap restore</sub>
    </td>
  </tr>
</table>

---

## 🏗 Architecture

<div align="center">
  <img src="docs/assets/brand/poster.png" alt="GPhotos Ultimate — Three-layer architecture and verification summary" width="100%" />
</div>

<p align="center"><sub>Three-layer modular design: Patch-Time Kotlin bindings → Injected Material 3 runtime (<code>shared.mpe</code>) → Native Toolkit &amp; 4-step symbol resolver ladder. Full engineering reference: <a href="ARCHITECTURE.md">ARCHITECTURE.md</a>.</sub></p>

---

## 🎯 Supported Google Photos Versions

<!-- PATCHES_START EXPANDED -->
> **[v1.0.0](https://github.com/mjyoke1111/gphotos-ultimate/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 4 | `8.0.0.1011730683` (stable)<br><sub>+ 7 experimental (`8.1`–`8.3`)</sub> | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
<!-- PATCHES_END -->

<details>
<summary><b>All targeted builds (8.0.0 stable anchor → 8.3.0 latest)</b></summary>

| Version | Tier | Binding Verification |
|---|---|---|
| `8.0.0.1011730683` | **Stable anchor** | 100% bindings + 18/18 Android emulator E2E |
| `8.1.0.1020990585` | Experimental | Supported in bundle |
| `8.1.0.1023737660` | Experimental | Supported in bundle |
| `8.2.0.1023899193` | Experimental | Supported in bundle |
| `8.2.0.1026567706` | Experimental | Supported in bundle |
| `8.2.1.1030128190` | Experimental | Supported in bundle |
| `8.2.1.1030301731` | Experimental | Supported in bundle |
| `8.3.0.1032258758` | Experimental (latest) | 100% bindings verified (`0` warnings/errors) |

</details>

---

## 🧩 Everything From Morphe Google Photos — Kept

Ultimate is a strict superset of [Morphe Google Photos (MGP)](https://github.com/Akash-Sriram/morphe-google-photos). Permanent patch-time choices are minimized to four consolidated patches:

| Patch | Default | Description |
|---|:---:|---|
| **Morphe Core** | `ON` | Master engine: backup identity spoofing with live profiles, DCIM decoupling & per-folder backup, timeline folder filter, AI model seeding, Phenotype flag manager + snapshots, Full-Speed Background Network, Backup Health & Ledger, Comfort & Cleanup, and Material 3 Morphe Settings. |
| **AMOLED dark theme** | `ON` | Pure pitch-black (`#000000`) surfaces on OLED displays while keeping the light theme intact. |
| **GmsCore support** | `ON` | Non-root Morphe MicroG-RE operation, push notifications for background uploads, and synced account avatars. |
| **Custom branding** | `OFF` | Optional custom app name, package name, and Morphe launcher icon. |

<details>
<summary><b>⚠️ Server-side nuances inherited from MGP</b></summary>

* **Cloud-rendered creations** — Google's server renderer debits real quota. Ultimate intercepts and exports Made-For-You creations locally with original EXIF timestamps so they re-upload through the Pixel pipeline at 0 bytes.
* **Video Boost / Night Sight Video** — only processed for eligible physical devices. Switch to *Original Device* for the upload, then switch back to *Pixel XL* afterwards.
* **"Free up space" percentage** — measures whole-device storage, not spoofed Pixel capacity.

</details>

---

## ✅ Verification — What "It Works" Means Here

Nothing is claimed shipped without an executable gate. Full reproduction steps and emulator report format live in **[docs/TESTING.md](docs/TESTING.md)** and the per-release ledger in **[docs/STATUS.md](docs/STATUS.md)**.

| Gate | Evidence |
|---|---|
| **Offline regression suites** | **438 checks** passing in CI on every push: 193 security, 154 fix + 5 real SQLite timeline queries, 86 Ultimate engine/schedule/codec/contract checks (`tests/`) |
| **Patch-time symbol bindings** | `scripts/verify-bindings.sh` — **100% bindings resolved, 0 warnings/errors** on both `8.0.0.1011730683` (stable) and `8.3.0.1032258758` (latest) |
| **Real patched APK** | `morphe-cli patch` → `zipalign` → `apksigner verify` (APK Signature Scheme v2 + v3), official Google certificate verified on stock inputs |
| **Android runtime E2E** | **18 / 18 checks passing** on Android 10 (API 29) emulator (`scripts/e2e/colab_e2e_factory.py`): cold launch, stock-first OFF, Morphe Settings, schedule dialog, live `dataSync` foreground service + `WakeLock` + notification (`49102`), unfocused survival (`KEYCODE_HOME`), `AlarmManager` scheduling, force-stop + cold-relaunch auto-restore, clean disable, Pipeline Ledger, Comfort & Cleanup Phenotype write, Flag Snapshots save + diff, and zero `FATAL EXCEPTION` / `RemoteServiceException` crashes |
| **Release supply chain** | CI-gated `semantic-release` publishing `.mpp` bundle, `SHA256SUMS`, SLSA build provenance attestation, and instant jsDelivr CDN purge for Morphe Manager |

---

## 🗺️ Honest Shipped-vs-Planned

| Section | Status | Shipped in `v1.0.0` | Next |
|---|:---:|---|---|
| **Full-Speed Background Network** | ✅ | Foreground `dataSync` engine, time-window schedule, Wi-Fi/charging guards, `ThermalGovernor` cut-out, live `TrafficStats` counters | Per-transfer diagnostics (`v1.x`) |
| **Backup Health** | ✅ | Classified error console over real `MORPHE_BACKUP` log path | Item-level retry + queue priority (`v1.x`) |
| **Pipeline & Storage Ledger** | ✅ | Spoof / GmsCore / Toolkit bindings / Doze self-check + read-only SQLite counts | Historical quota ledger (`v1.x`) |
| **Comfort & Cleanup** | ✅ | 7 reversible Phenotype-backed declutter filters | Upsell / print-store view suppression (`v1.x`) |
| **Flag Snapshots & Diff** | ✅ | Local JSON snapshots, diff with risk tiers, one-tap restore | Portable share/import bundles (`v1.x`) |
| **Storage Rescue** | 🧭 | — | Local re-encode to Storage Saver, verified free-up-space (`v1.x`) |
| **Library Power** | 🧭 | — | Smart albums, cloud dedup, Takeout date restorer, migration exporter (`v1.x`) |
| **Automation** | 🧭 | — | IF-THIS-THEN rules on new media (`v2.x`) |

> 🧭 **Planned is not shipped.** Unshipped sections are not in the bundle and are never claimed as active capabilities.

---

<details>
<summary><b>🛠 Build from source, release pipeline &amp; upstream lineage</b></summary>

```bash
git clone https://github.com/mjyoke1111/gphotos-ultimate
cd gphotos-ultimate

# 1. Run all 438 offline regression checks
sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh

# 2. Build the Morphe patch bundle (.mpp) and patch index
./gradlew :patches:buildAndroid generatePatchesList

# 3. Verify patch-time bindings against real stock Google Photos APKs
MORPHE_CLI=/path/to/morphe-cli bash scripts/verify-bindings.sh patches/build/libs/patches-*.mpp stock_apks/*.apk
```

* **Release pipeline:** Conventional commits → CI (`ci.yml`) → `semantic-release` (`release.yml`). `dev` publishes prereleases (`v1.x.y-dev.N`), `main` publishes stable releases. See [docs/RELEASING.md](docs/RELEASING.md) and [CONTRIBUTING.md](CONTRIBUTING.md).
* **Upstream merge contract:** Strictly additive in upstream-owned paths (`patches/.../shared/`, `patches/.../all/`) so `git fetch upstream && git merge` remains mechanical. See [ARCHITECTURE.md](ARCHITECTURE.md).

```text
RookieEnough/De-Vanced
  └─ Akash-Sriram/morphe-google-photos (MGP)
       └─ mjyoke1111/gphotos-ultimate (this repo — GPL-3.0 derivative)
```

</details>

---

## 🙏 Credits & Legal Provenance

Built on [MorpheApp](https://github.com/MorpheApp) (`morphe-patcher` + Gradle toolchain), derived from [Morphe Google Photos](https://github.com/Akash-Sriram/morphe-google-photos) and [De-Vanced](https://github.com/RookieEnough/De-Vanced). The embedded userscript (`google_photos_toolkit.user.js` v3.3.0) and toolkit conventions come from [xob0t/Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit) (MIT). Additional inspiration and roadmap attribution: Baltiapps/Pixelify-Google-Photos, mtalcott/google-photos-deduper, TheLastGimbus/GooglePhotosTakeoutHelper, mattwilson1024/google-photos-exif, anderbggo/GooglePhotosMatcher, garzj/google-photos-migrate, hmy0901/GPhotos-MediaScanner, polodarb/GMS-Flags-Reborn, and RevealedSoulEven/XposedPhotosFIX.

Component-level provenance, full license texts, and derivative obligations: **[NOTICE.md](NOTICE.md)** · **[ATTRIBUTION.md](ATTRIBUTION.md)** · **[LICENSE](LICENSE)**.

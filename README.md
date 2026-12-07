# gphotos-ultimate

[![Dev Release](https://img.shields.io/github/v/release/mjyoke1111/gphotos-ultimate?include_prereleases&label=Dev%20Release&color=blue)](https://github.com/mjyoke1111/gphotos-ultimate/releases)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3.0-green.svg)](LICENSE)

**It's your Google Photos — exactly as Google made it, until you decide otherwise.**

A Morphe-compatible patch bundle for Google Photos. Install it, sign in, and unlimited unmetered backup just works — out of the box, zero setup. Everything else stays stock until you turn it on yourself, live, in Morphe Settings.

[📦 Patch Bundle (.mpp)](https://github.com/mjyoke1111/gphotos-ultimate/releases) &nbsp;&bull;&nbsp; [📖 Architecture](docs/ARCHITECTURE.md) &nbsp;&bull;&nbsp; [📐 Feature Specs](docs/specs/) &nbsp;&bull;&nbsp; [📜 NOTICE](NOTICE.md) &nbsp;&bull;&nbsp; [🗒️ Patch List](PATCHES.md)

---

## 🚀 Install — Three Steps, Zero Setup

1. **Patch** — open [Morphe Manager](https://github.com/MorpheApp), select Google Photos, apply this bundle (`gphotos-ultimate`). Defaults are safe: stock behavior plus the invisible plumbing that makes unlimited backup work.
2. **Sign in** — Morphe Manager auto-checks for GmsCore/MicroG; with it installed, log into your Google account inside the patched app. No root required.
3. **Back up** — Photos backs up every photo and video at **0 bytes quota** via the Pixel pipeline. Done.

<details>
<summary><b>🔍 What "zero setup" means</b></summary>

* The default profile spoofs a Pixel XL identity for unmetered Original Quality backup. This is the only always-on behavior beyond stock.
* Every other capability — themes, tooling, and all six Ultimate sections below — is **opt-in, default OFF**, and toggled live in Morphe Settings without re-patching.
* If you ever turn everything off, the app is functionally identical to stock Google Photos.

</details>

---

## 🎯 Supported Google Photos Versions

<!-- PATCHES_START EXPANDED -->
> **[v0.10.0](https://github.com/mjyoke1111/gphotos-ultimate/releases/tag/v0.10.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 4 | `8.0.0.1011730683` (stable)<br><sub>+ 7 experimental (`8.1`–`8.3`)</sub> | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
<!-- PATCHES_END -->

<details>
<summary><b>🔍 View All Specific Target Versions</b></summary>

* `8.0.0.1011730683` *(Recommended Stable Anchor)*
* `8.1.0.1020990585` *(Experimental)*
* `8.1.0.1023737660` *(Experimental)*
* `8.2.0.1023899193` *(Experimental)*
* `8.2.0.1026567706` *(Experimental)*
* `8.2.1.1030128190` *(Experimental)*
* `8.2.1.1030301731` *(Experimental)*
* `8.3.0.1032258758` *(Experimental Latest)*

</details>

---

## 🧩 Everything From Morphe Google Photos — Kept

Ultimate is a superset: 100% of [Morphe Google Photos (MGP)](https://github.com/Akash-Sriram/morphe-google-photos) is intact.

| Patch | Default | Description |
|---|:---:|---|
| **Morphe Core** | `ON` | The invisible engine: unlimited-backup identity spoofing (Pixel XL / Pixel 5 / Original Device profiles, live-switchable), per-folder backup toggles for every device folder, on-device AI model seeding, an in-app experimental-flag manager with vetted presets, and the Material 3 Morphe Settings screen. |
| **AMOLED dark theme** | `ON` | Pure pitch-black (`#000000`) surfaces for OLED displays, clean light theme preserved. |
| **GmsCore support** | `ON` | Non-root MicroG operation, push notifications for background uploads, synced account avatars. |
| **Custom branding** | `OFF` | Renames launcher title and icon to Morphe branding. |

Plus: dynamic backup profiles with auto-sync mode, Video Boost passthrough for Pixel 8/9 Pro users, creation interception that exports Made-For-You items locally with original timestamps (so they re-backup at 0 bytes), and the embedded **Google-Photos-Toolkit** utilities (batch creation downloader, local dedup, media filtering, storage/cache cleaner, safe offload exporter).

<details>
<summary><b>⚠️ Nuances inherited from MGP (server-side limits)</b></summary>

* **Cloud-rendered creations** — Google's server renderer debits real quota. Ultimate intercepts and exports them locally to `Pictures/Google Photos` with original EXIF, then backs them up through the Pixel pipeline at 0 bytes.
* **Video Boost / Night Sight Video** — only processed for eligible physical devices. Switch to Original Device for the upload, switch back to Pixel XL after the boost completes.
* **"Free up space" percentage** — measures whole-device storage, not spoofed Pixel capacity.

</details>

---

## ⭐ What's Extra — and What Is Actually Shipped

Every Ultimate addition lives in **Morphe Settings**, defaults to **OFF**, and toggles live
without re-patching. This table is the honest ledger — see [docs/STATUS.md](docs/STATUS.md)
for build evidence per release.

| Section | Shipped today | Planned (not in the bundle yet) |
|---|---|---|
| **Backup Health** | `v0.10.0` — opt-in section with a classified backup-error console (Identity / Account / Quota / Permission / Network / Server) and copy-all. | Item-level retry, quota ledger, scheduler, queue priority — need per-item pipeline hooks verified on device (`v1.x`). |
| **Comfort & Cleanup** | `v0.11.0` — four declutter toggles bound to registered flags: Memories Explore lane, Photo Puzzle card, Create-tab hero banner, suggestion chips. | Google One upsell / print-store ad / nag suppression — needs patch-time view work verified on device (`v1.x`). |
| **Storage Rescue** | — | Re-encode to Storage Saver with EXIF intact; checksum-verified free-up-space (`v1.x`). |
| **Library Power** | — | Smart albums, embedding cloud dedup, in-app date restorer, migration exporter (`v1.x`). |
| **Automation** | — | IF-THIS-THEN rules on new media (`v2.x`). |
| **Developer Mode** | — | Flag risk labels, snapshot/diff, companion API (`v2.x`). |

### Roadmap

| Release | Scope | Status |
|---|---|---|
| `v0.10.0` | MGP feature-complete + Backup Health (observability) | **Shipped** |
| `v0.11.0` | Comfort & Cleanup declutter toggles | **Shipped** |
| `v1.0.0` | On-device verified build of the above + item-level backup retry | Next |
| `v1.x` | Storage Rescue + Library Power | Planned |
| `v2.x` | Automation + Developer Mode | Planned |
| `v3.x` | Pixelify crossover + companion API | Planned |

## 📊 Capability Matrix

Honest marks. ✅ = shipped in a release of this repo today. 🧭 = planned here, not in the bundle
yet — it is **not** claimed as a capability. For other projects, ✅/⚠️/❌ are inferred from their
public descriptions.

| Capability | gphotos-ultimate | MGP | [Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit) | [Pixelify-Google-Photos](https://github.com/Baltiapps/Pixelify-Google-Photos) | [google-photos-deduper](https://github.com/mtalcott/google-photos-deduper) | Takeout tooling¹ |
|---|:---:|:---:|:---:|:---:|:---:|:---:|
| Unlimited unmetered backup | ✅ | ✅ | ❌ | ✅ | ❌ | ❌ |
| Non-root operation (GmsCore/MicroG) | ✅ | ✅ | N/A² | ⚠️ (needs Xposed/root) | N/A² | N/A² |
| Per-folder backup control | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ |
| On-device AI model seeding | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ |
| In-app flag manager + presets | ✅ | ✅ | ❌ | ⚠️ | ❌ | ❌ |
| AMOLED theme | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ |
| Custom branding | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ |
| Backup Health (error console) | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| Storage Rescue (laddering, verified free-up) | 🧭 | ❌ | ⚠️ (hide-from-timeline tools) | ❌ | ❌ | ❌ |
| Library Power (smart albums, dedup, restore, export) | 🧭 | ❌ | ⚠️ (batch tools) | ❌ | ⚠️ (cloud dedup only) | ⚠️ (dates/export only) |
| Comfort & Cleanup (declutter toggles) | ✅ | ❌ | ⚠️ (some hiding) | ❌ | ❌ | ❌ |
| Automation rules | 🧭 | ❌ | ❌ | ❌ | ❌ | ❌ |
| Developer Mode (flag diff, diagnostics) | 🧭 | ❌ | ❌ | ❌ | ❌ | ❌ |

<sub>¹ Takeout tooling = [GooglePhotosTakeoutHelper](https://github.com/TheLastGimbus/GooglePhotosTakeoutHelper), [google-photos-exif](https://github.com/mattwilson1024/google-photos-exif), [GooglePhotosMatcher](https://github.com/anderbggo/GooglePhotosMatcher), [google-photos-migrate](https://github.com/garzj/google-photos-migrate) — desktop-side Takeout repair/migration utilities, not an app patch.</sub>
<sub>² Runs on desktop/browser or as a standalone script — the "non-root app patch" row does not apply.</sub>

---

## 🙏 Credits

gphotos-ultimate is a GPL-3.0 derivative work standing on a long chain of open source. Short list:

| Project | Author | Role |
|---|---|---|
| [De-Vanced](https://github.com/RookieEnough/De-Vanced) | RookieEnough | Original patching foundation |
| [morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos) | Akash Sriram | Direct upstream; Morphe Core and beyond |
| [Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit) (MIT), [gpmc](https://github.com/xob0t/gpmc), [gotohp](https://github.com/xob0t/gotohp) | xob0t | Toolkit utilities, API clients, media tooling |
| [Pixelify-Google-Photos](https://github.com/Baltiapps/Pixelify-Google-Photos) | Baltiapps | Backup spoofing hook set (v3.x crossover) |
| [google-photos-deduper](https://github.com/mtalcott/google-photos-deduper) | mtalcott | Cloud deduplication approach |
| [GooglePhotosTakeoutHelper](https://github.com/TheLastGimbus/GooglePhotosTakeoutHelper) | TheLastGimbus | Takeout repair approach |
| [google-photos-exif](https://github.com/mattwilson1024/google-photos-exif) | mattwilson1024 | Sidecar/EXIF fixing approach |
| [GooglePhotosMatcher](https://github.com/anderbggo/GooglePhotosMatcher) | anderbggo | Album/media matching approach |
| [google-photos-migrate](https://github.com/garzj/google-photos-migrate) | garzj | Migration manifest approach |
| [GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner) | hmy0901 | Library scanning approach |
| [GMS-Flags-Reborn](https://github.com/polodarb/GMS-Flags-Reborn) | polodarb | Flag manipulation concepts and databases |
| [XposedPhotosFIX](https://github.com/RevealedSoulEven/XposedPhotosFIX) | RevealedSoulEven | Folder-backup decoupling implementations |
| [MorpheApp](https://github.com/MorpheApp) | Morphe | Patch engine, runtime extensions, patcher ecosystem |

Full attribution and license obligations: [NOTICE.md](NOTICE.md). This project is licensed under **GPL-3.0** — see [LICENSE](LICENSE).

---

<details>
<summary><b>🛠️ For Developers</b></summary>

### Repo Layout

```
gphotos-ultimate/
├── patches/            # Kotlin patch sources (app.morphe.patches.*), stub + build
├── extensions/         # Morphe runtime extensions
├── local-repo/         # Vendored local dependencies
├── scripts/            # Build & release helper scripts
├── tests/              # Test suite
├── docs/               # ARCHITECTURE.md, GOOGLE_PHOTOS_KNOWLEDGE.md, flags/, specs/
├── .github/workflows/  # build.yml, release.yml, format_issue_logs.yml, open_pull_request.yml
├── patches-bundle.json # Generated patch bundle manifest
├── PATCHES.md          # Human-readable patch list (generated)
├── COMMANDS.md         # Executable command runbook
└── .releaserc          # semantic-release config (dev = prerelease, main = stable)
```

### Build Commands

```bash
# Build the patch bundle (.mpp) + patch list
./gradlew :patches:buildAndroid generatePatchesList

# Fast Kotlin-only compile check
./gradlew :patches:compileKotlin

# Clean
./gradlew clean
```

Releases are conventional-commit driven via semantic-release: `dev` publishes `v1.0.0-dev.N` prereleases, `main` publishes stable. Releases are manual (`workflow_dispatch`) — see [COMMANDS.md](COMMANDS.md).

### Upstream Lineage

```
RookieEnough/De-Vanced
  └─ Akash-Sriram/morphe-google-photos (upstream)
       └─ mjyoke1111/gphotos-ultimate (this repo; GPL-3.0 derivative)
```

External integrations credited above: xob0t (Toolkit, gpmc, gotohp), Baltiapps (Pixelify), mtalcott, TheLastGimbus, mattwilson1024, anderbggo, garzj, hmy0901, polodarb, RevealedSoulEven, and the MorpheApp patch engine.

</details>

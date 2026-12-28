# Auto-download AI models

> Patch selection: included by default. Runtime auto-download switch: OFF until enabled in Morphe Settings.

## Purpose

Keep Gemini Nano, Magic Eraser, and other supported on-device editing models manageable from the in-app **AI & ML Model Manager**, without silently downloading model assets on a fresh install.

## Runtime behavior

- **Auto-download AI models** is an in-app switch and defaults OFF.
- Enabling the switch starts the model seeder; disabling it cancels automatic downloads and prevents subsequent background seeding.
- Startup hooks return before manifest changes, model cleanup, or background work while the switch is OFF.
- **Check & Repair** and **Verify & Seed All Models** remain explicit, user-initiated actions and are available independently of the automatic-download switch.
- Existing saved `PREF_KEY_AUTO_DOWNLOAD_MODELS` values are preserved; only the fallback for users without a saved value changes to OFF.

## Build-time behavior

- The `bypass-auto-download` option defaults ON, preserving stock `ModelDownloadManager` readiness behavior in the default build.
- Turning that build-time option OFF opts into the legacy readiness overrides; it does not change the runtime switch's OFF default.

## Acceptance criteria

- The patch is selected by default while automatic downloads remain OFF on a fresh install.
- With automatic downloads OFF, startup does not start a seeding worker, inject manifests, purge model files, or begin downloads.
- Enabling automatic downloads in-app starts the seeder; disabling it cancels automatic work.
- Manual verification and seeding remain available as explicit actions.

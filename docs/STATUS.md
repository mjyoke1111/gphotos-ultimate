# Status — release ledger

Single source of truth for what is shipped, how it was verified, and what is blocked.
Updated by hand at each milestone; automated detail lives in the GitHub Releases page.

## Version line

| Version | Channel | Assets | Notes |
|---|---|---|---|
| `v0.9.0` | baseline tag | — | MGP feature parity + factory bootstrap. No release. |
| `v0.10.0-dev.1` | `dev` prerelease | `patches-0.10.0-dev.1.mpp`, `SHA256SUMS` | First dev-channel build of the Ultimate line. |
| `v0.10.0` | `main` stable | `patches-0.10.0.mpp`, `SHA256SUMS` | Backup Health v1 (observability). |
| `v0.11.0` | `main` stable | `patches-0.11.0.mpp`, `SHA256SUMS` | Comfort & Cleanup declutter toggles (4 flag-backed). Released via the Colab runner. |
| `v0.11.1` | `main` stable | `patches-0.11.1.mpp`, `SHA256SUMS` | Honesty pass: README shipped-vs-planned ledger, non-functional retry toggle removed. |

Version numbers are computed by semantic-release from conventional commits since the
previous tag. `dev` publishes prereleases, `main` publishes stable releases.

## What shipped in 0.10.0

- **Backup Health (v1, opt-in, default OFF)** — new Morphe Settings section after
  *Backup & Storage*: master toggle, classified backup-error console
  (`Identity` / `Account` / `Quota` / `Permission` / `Network` / `Server`), copy-all,
  retry preference.
- Data source is the pre-existing `MORPHE_BACKUP` log path; nothing new is logged,
  nothing is invented.
- Rebundle of the whole MGP feature set under the `GPhotos Ultimate` identity
  (verified in the shipped `META-INF/MANIFEST.MF`).

## Verification ledger — v0.10.0

| Check | Evidence |
|---|---|
| Compile / unit gate | GitHub Actions `CI` green on `main` and `dev` at `2e6979a` |
| Bundle produced by CI | `patches-0.10.0.mpp` attached to the release |
| Bundle checksum | `SHA256SUMS` asset + local `sha256sum` match |
| Bundle identity | `unzip -p … META-INF/MANIFEST.MF` → `Name: GPhotos Ultimate` |
| New code actually ships | `extensions/shared.mpe` inside the bundle contains `BackupHealth`, `BackupHealthScreen` symbols |
| Release pipeline self-versioning | `v0.9.0` → `v0.10.0-dev.1` / `v0.10.0` from `feat(...)` commit, no manual tag |
| Colab factory | `scripts/colab/build_factory.ipynb` produced a byte-identical-class `.mpp` on a fresh Colab VM (JDK 17 path) |
| Factory notebook executed headless | `jupyter nbconvert --execute` returned `rc=0`, 11/11 cells ran, artifact assertions passed (2026-12-07) |

Reproduce the bundle check:

```bash
unzip -l patches-0.10.0.mpp | grep -E 'shared\.mpe|MANIFEST'
unzip -qo patches-0.10.0.mpp extensions/shared.mpe -d /tmp/chk
strings /tmp/chk/extensions/shared.mpe | grep BackupHealth
```

## Infrastructure note — hosted runners (resolved)

Between ~15:56 and 16:01 UTC on 2026-12-07, hosted jobs failed in ~3 s with
`runner_name=""` and zero steps (scheduling-level, not a code failure) while the repository was
private. Public repositories get free standard runners, and the jobs recovered once the repo was
made public: the runs after 16:01 UTC show real runners (`GitHub Actions 1000002221/2222`) with
9 and 16 executed steps and `success` conclusions.

Current state: `CI` and `Release` run normally on GitHub-hosted runners. The Colab release runner
(`scripts/colab/release_from_colab.py`) remains available as a fallback for heavy/nightly builds
and for publishing when hosted capacity is unavailable.

## Blocked work — needs a stock APK

Item-level retry, backup schedule/queue priority, and every **Comfort & Cleanup**
surface (upsell/nag suppression) require patch-time fingerprint work against a real
Google Photos build and on-device smoke testing.

- Target: Google Photos `8.0.0.1011730683` (stable anchor).
- Status: not yet acquired. APKMirror returns `403` to scripted fetches; a mirror
  download or a user-provided APK is required.
- Consequence: these features stay **out of the bundle** until verified. No toggles
  that pretend to work are shipped.

## Next milestones

1. Stock APK acquired → run `scripts/align-toolkit.sh`, verify `verify-bindings.sh`,
   smoke-test the patched APK.
2. Comfort & Cleanup v1: curated suppression set, verified on device.
3. Backup Health v2: item-level failure list + retry (pipeline hooks).
4. Flip repository public and test Morphe Manager discovery at the first stable release.

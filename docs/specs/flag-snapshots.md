# Flag Snapshots & Diff

> Patch selection: included by default. Runtime master switch: OFF until enabled in Morphe Settings.

## Purpose

Provide local, user-initiated snapshots of Google Photos Phenotype flag overrides, with risk-labelled diffs, validated JSON import/export, and rollback. The feature performs no background work and does not send snapshot data off-device.

## UX in Morphe Settings

- **Enable Flag Snapshots & Diff** — master switch, default OFF.
- **Manage Flag Snapshots** — opens the snapshot manager while enabled; while disabled, it explains that the master switch must be enabled first.
- Disabling the master switch blocks snapshot listing, saving, import, diff, and restore. Existing snapshots remain stored and become available again if the switch is re-enabled.

## Storage and safety

- The master state is stored in `morphe_settings` under `morphe_flag_snapshots_enabled`.
- Snapshot files remain in the app-private `morphe_flag_snapshots` directory.
- Up to 15 snapshots are kept locally. JSON import is limited to 2 MiB and remains schema-validated; no `content://` URI is accepted as a file path.
- No telemetry, network requests, background workers, or automatic flag changes are introduced.

## Acceptance criteria

- A fresh install has the master switch OFF.
- While OFF, manager entry points and snapshot operations are gated without deleting existing snapshot files.
- Turning the switch ON restores access to existing snapshots and permits explicit save, import, diff, and restore actions.
- Turning it OFF again blocks those actions without changing stored snapshot files.

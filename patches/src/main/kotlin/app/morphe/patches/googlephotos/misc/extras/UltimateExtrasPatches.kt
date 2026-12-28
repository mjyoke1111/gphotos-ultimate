package app.morphe.patches.googlephotos.misc.extras

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.setExtensionIsPatchIncluded

/**
 * GPhotos Ultimate extras — included by default and independently controllable.
 *
 * Each extra's settings row appears in Morphe Settings when its patch is applied;
 * runtime master switches remain OFF until the user enables them.
 */
@Suppress("unused")
val fullSpeedNetworkPatch = bytecodePatch(
    name = "Full-Speed Background Network",
    description = "Keeps Google Photos at foreground-service priority with optional high-performance Wi-Fi " +
        "and partial wake locks so uploads and downloads keep full throughput while unfocused. " +
        "Supports a time-window scheduler, timed boost, and Wi-Fi/charging guards. Runtime switch defaults OFF.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/network/FullSpeedNetworkManager;",
        )
    }
}

@Suppress("unused")
val backupHealthPatch = bytecodePatch(
    name = "Backup Health & Pipeline Ledger",
    description = "Adds a read-only Backup Health console for failed uploads plus a local pipeline & storage " +
        "ledger self-check (spoofed profile, GmsCore binding, local/cloud counts, Doze status).",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/backup/health/BackupHealth;",
        )
    }
}

@Suppress("unused")
val storageRescuePatch = bytecodePatch(
    name = "Storage Rescue Planner",
    description = "Dry-run quota and verified free-space audit of on-device photos with keep-recent-days, " +
        "RAW/HEIC and video skip rules. Never deletes anything without explicit confirmation.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/storage/StorageRescueManager;",
        )
    }
}

@Suppress("unused")
val libraryPowerPatch = bytecodePatch(
    name = "Library Power",
    description = "Smart Views, date-drift audit and a versioned local library manifest export for the " +
        "on-device photo library.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/library/LibraryPowerManager;",
        )
    }
}

@Suppress("unused")
val comfortCleanupPatch = bytecodePatch(
    name = "Comfort & Cleanup",
    description = "Quiet Google Photos: per-card declutter toggles for Explore/Memories promos, photo puzzles, " +
        "hero banners, suggestion chips, and Google One upsell rings.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/comfort/ComfortCleanup;",
        )
    }
}

@Suppress("unused")
val flagSnapshotsPatch = bytecodePatch(
    name = "Flag Snapshots & Diff",
    description = "Save, diff with risk labels, import/export JSON, and roll back Phenotype flag experiments " +
        "in one tap. Keeps up to 15 local snapshots.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/shared/patches/developer/FlagSnapshotManager;",
        )
    }
}

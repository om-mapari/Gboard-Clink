package dev.cliplink.patches

import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val clipboardLinkPatch = resourcePatch(
    name = "Clink Clipboard Sync",
    description = "Syncs your clipboard both ways between Gboard and the Clink desktop app over your local network. " +
        "Works alongside Gboard Patches and Gboard Rambler Enhancements.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    dependsOn(
        clinkExtensionPatch,
        clinkManifestPatch,
        clinkHistoryCapturePatch,
    )
}

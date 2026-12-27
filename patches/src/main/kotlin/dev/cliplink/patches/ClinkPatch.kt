package dev.cliplink.patches

import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val clipboardLinkPatch = resourcePatch(
    name = "Clink",
    description = "Link the clipboard of Gboard with a computer on the same network. " +
        "Adds a ${Constants.SETTINGS_ENTRY_TITLE} entry to the Gboard settings.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    dependsOn(
        clinkExtensionPatch,
        clinkManifestPatch,
        clinkHistoryCapturePatch,
    )
}

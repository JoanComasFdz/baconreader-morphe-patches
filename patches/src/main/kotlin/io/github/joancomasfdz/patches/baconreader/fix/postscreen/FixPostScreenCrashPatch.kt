// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.postscreen

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import io.github.joancomasfdz.patches.baconreader.misc.extension.EXTENSION_PACKAGE
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/postscreen/FixPostScreenCrashPatch;"
private const val ADAPTER_CLASS_DESCRIPTOR = "Lcom/onelouder/baconreader/adapters/DetailLinksetAdapter;"

// When Android replaces a post's screen while its posts load, the old screen's answer changes the list of posts the
// new screen shows, without telling it: "The application's PagerAdapter changed the adapter's contents without calling
// PagerAdapter#notifyDataSetChanged!".
@Suppress("unused")
val fixPostScreenCrashPatch = bytecodePatch(
    name = "Fix post screen crash",
    description = "Fixes a crash when Android restarts a post's screen while the post loads.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch)

    execute {
        mapOf(
            SingleLinkOnCompleteFingerprint to SINGLE_LINK_LISTENER_CLASS_DESCRIPTOR,
            LinksetOnCompleteFingerprint to LINKSET_LISTENER_CLASS_DESCRIPTOR,
        ).forEach { (fingerprint, listener) ->
            fingerprint.method.apply {
                addInstructionsWithLabels(
                    0,
                    """
                        iget-object v0, p0, $listener->this$0:$ADAPTER_CLASS_DESCRIPTOR
                        invoke-static { v0 }, $EXTENSION_CLASS_DESCRIPTOR->isScreenGone(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :original
                        return-void
                    """,
                    ExternalLabel("original", getInstruction(0)),
                )
            }
        }
    }
}

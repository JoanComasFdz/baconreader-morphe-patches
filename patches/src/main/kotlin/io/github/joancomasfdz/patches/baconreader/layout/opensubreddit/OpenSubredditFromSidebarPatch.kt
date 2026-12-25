// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.layout.opensubreddit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import io.github.joancomasfdz.patches.baconreader.misc.extension.EXTENSION_PACKAGE
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/opensubreddit/OpenSubredditFromSidebarPatch;"

// A search for a subreddit shows its sidebar, where the only way to its posts is the arrow next to its name, an icon
// with no text that looks like the search's own button. "Open in Browser" leaves the app.
@Suppress("unused")
val openSubredditFromSidebarPatch = bytecodePatch(
    name = "Open subreddit from sidebar",
    description = "Adds an \"Open subreddit\" button to a subreddit's sidebar, which a search for a subreddit " +
        "shows too, to open its posts in BaconReader.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch)

    execute {
        SidebarFragmentInitSubredditFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $SIDEBAR_FRAGMENT_DESCRIPTOR->subscribeOperationView:Landroid/widget/Button;
                invoke-static { v0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->addOpenButton(Landroid/widget/Button;$SUBREDDIT_DESCRIPTOR)V
            """,
        )
    }
}

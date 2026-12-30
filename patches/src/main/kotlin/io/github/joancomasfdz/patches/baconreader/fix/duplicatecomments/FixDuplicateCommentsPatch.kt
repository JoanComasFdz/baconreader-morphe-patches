// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.duplicatecomments

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

// BaconReader rebuilds a post's page when the post list loads more posts. When the page's comments are still loading,
// the new page asks for them again, and the first request isn't canceled. Both answers are for the same thread, and
// ThreadManager adds each one after the comments already there (LOAD_INIT), so every comment shows twice.
@Suppress("unused")
val fixDuplicateCommentsPatch = bytecodePatch(
    name = "Fix duplicate comments",
    description = "Fixes a post's comments showing twice.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    execute {
        // The answer is always the whole thread, so it replaces the comments (LOAD_REPLACE), as a refresh does.
        // "load more comments" has a listener of its own, and still adds to them.
        CommentsListenerConstructorFingerprint.method.addInstruction(0, "const/4 p2, 0x1")
    }
}

// SPDX-FileCopyrightText: 2026 ReVanced contributors
// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.errors

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import io.github.joancomasfdz.patches.baconreader.misc.extension.EXTENSION_PACKAGE
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/errors/ShowRequestErrorsPatch;"

private const val LINKS_ADAPTER = "Lcom/onelouder/baconreader/adapters/LinksAdapter;"

@Suppress("unused")
val showRequestErrorsPatch = bytecodePatch(
    name = "Show request errors",
    description = "Shows the actual error when a Reddit request fails, " +
        "instead of the message saying that BaconReader stopped working in July 2023.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch)

    execute {
        // Every Reddit request catches its IOException and throws a new one with the 2023 farewell message.
        // The app's own errors are already useful ("reddit: 404 Not Found", Reddit's explanation, a dropped connection, parse errors;
        // Reddit requests have no timeout):
        // rebuild the method without that try block, so they reach the screen.
        val method = RedditRequestRunTaskFingerprint.method
        val implementation = method.implementation!!
        val tryBlocks = implementation.tryBlocks.filterNot { tryBlock ->
            tryBlock.exceptionHandlers.any { it.exceptionType == "Ljava/io/IOException;" }
        }
        if (tryBlocks.size != implementation.tryBlocks.size - 1) {
            throw PatchException("Expected one IOException handler in ${method.definingClass}->runTask")
        }

        val rebuilt = ImmutableMethod(
            method.definingClass,
            method.name,
            method.parameters,
            method.returnType,
            method.accessFlags,
            method.annotations,
            method.hiddenApiRestrictions,
            ImmutableMethodImplementation(
                implementation.registerCount,
                implementation.instructions,
                tryBlocks,
                implementation.debugItems,
            ),
        ).toMutable()

        RedditRequestRunTaskFingerprint.classDef.methods.apply {
            remove(method)
            add(rebuilt)
        }

        // BaconReader also shows every 403 as "This subreddit is private". Reddit answers 403 to every request without
        // a login too, and hides NSFW subreddits in apps from users who moderate none.
        RedditHttpRequestFingerprint.method.apply {
            val index = RedditHttpRequestFingerprint.instructionMatches.first().index
            val message = getInstruction<FiveRegisterInstruction>(index).registerD
            addInstructions(
                index,
                """
                    invoke-static { v$message }, $EXTENSION_CLASS_DESCRIPTOR->explain(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$message
                """,
            )
        }

        SidebarRefusedFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $SIDEBAR_LISTENER_CLASS_DESCRIPTOR->this$0:Lcom/onelouder/baconreader/SidebarFragment;
                invoke-static { v0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->onSidebarRefused(Ljava/lang/Object;Ljava/lang/String;)V
            """,
        )

        AddToLinksetFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->onListingLoaded(" +
                "Lcom/onelouder/baconreader/data/LinksetKey;Lcom/onelouder/baconreader/reddit/Listing;)V",
        )

        FeedLoadedFingerprint.method.addInstructions(
            FeedLoadedFingerprint.instructionMatches.first().index,
            """
                iget-object v0, p0, $FEED_LISTENER_CLASS_DESCRIPTOR->this$0:$LINKS_ADAPTER
                invoke-static { v0 }, $EXTENSION_CLASS_DESCRIPTOR->onFeedLoaded($LINKS_ADAPTER)V
            """,
        )

        FeedRefusedFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $FEED_LISTENER_CLASS_DESCRIPTOR->this$0:$LINKS_ADAPTER
                    invoke-static { v0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->onFeedRefused(${LINKS_ADAPTER}Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}

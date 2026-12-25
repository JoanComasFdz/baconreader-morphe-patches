// SPDX-FileCopyrightText: 2026 ReVanced contributors
// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.errors

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/** The listener of the post list's feed. */
internal const val FEED_LISTENER_CLASS_DESCRIPTOR =
    "Lcom/onelouder/baconreader/adapters/LinksAdapter\$doLoadMore\$1;"

/** The listener of the subreddit's about, an anonymous class in SidebarFragment.loadSubreddit. */
internal const val SIDEBAR_LISTENER_CLASS_DESCRIPTOR = "Lcom/onelouder/baconreader/SidebarFragment\$1;"

/** The task of every Reddit API request (an anonymous class in RedditApi.request). */
internal object RedditRequestRunTaskFingerprint : Fingerprint(
    name = "runTask",
    filters = listOf(
        string("bittersweet news", StringComparisonType.CONTAINS),
    ),
)

/** Throws the error of an answer other than 200 to 299: "reddit: 403 Blocked". */
internal object RedditHttpRequestFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/reddit/RedditApi;",
    name = "httpRequest",
    filters = listOf(
        methodCall(definingClass = "Ljava/io/IOException;", name = "<init>"),
    ),
)

internal object SidebarRefusedFingerprint : Fingerprint(
    definingClass = SIDEBAR_LISTENER_CLASS_DESCRIPTOR,
    name = "onCancel",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object FeedLoadedFingerprint : Fingerprint(
    definingClass = FEED_LISTENER_CLASS_DESCRIPTOR,
    name = "onComplete",
    returnType = "V",
    parameters = listOf("Lcom/onelouder/baconreader/data/LinksetManager\$LinksetResult;"),
    filters = listOf(opcode(Opcode.RETURN_VOID)),
)

internal object FeedRefusedFingerprint : Fingerprint(
    definingClass = FEED_LISTENER_CLASS_DESCRIPTOR,
    name = "onCancel",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/** Adds a page of posts from Reddit to a feed. */
internal object AddToLinksetFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/data/LinksetManager;",
    name = "addToLinkset",
    returnType = "Z",
    parameters = listOf(
        "Lcom/onelouder/baconreader/data/LinksetKey;",
        "Lcom/onelouder/baconreader/reddit/Listing;",
        "I",
        "J",
    ),
)

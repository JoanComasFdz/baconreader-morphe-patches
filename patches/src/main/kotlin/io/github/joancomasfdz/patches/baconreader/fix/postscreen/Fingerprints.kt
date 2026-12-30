// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.postscreen

import app.morphe.patcher.Fingerprint

internal const val SINGLE_LINK_LISTENER_CLASS_DESCRIPTOR =
    "Lcom/onelouder/baconreader/adapters/DetailLinksetAdapter\$1;"
internal const val LINKSET_LISTENER_CLASS_DESCRIPTOR =
    "Lcom/onelouder/baconreader/adapters/DetailLinksetAdapter\$2;"

/** Puts a post opened by its ID, such as from a link, in the post screen's list. */
internal object SingleLinkOnCompleteFingerprint : Fingerprint(
    definingClass = SINGLE_LINK_LISTENER_CLASS_DESCRIPTOR,
    name = "onComplete",
    returnType = "V",
    parameters = listOf("Lcom/onelouder/baconreader/data/ThreadManager\$CommentData;"),
)

/** Puts the posts of a feed in the post screen's list. */
internal object LinksetOnCompleteFingerprint : Fingerprint(
    definingClass = LINKSET_LISTENER_CLASS_DESCRIPTOR,
    name = "onComplete",
    returnType = "V",
    parameters = listOf("Lcom/onelouder/baconreader/data/LinksetManager\$LinksetResult;"),
)

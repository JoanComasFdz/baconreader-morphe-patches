// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.layout.opensubreddit

import app.morphe.patcher.Fingerprint

internal const val SIDEBAR_FRAGMENT_DESCRIPTOR = "Lcom/onelouder/baconreader/SidebarFragment;"
internal const val SUBREDDIT_DESCRIPTOR = "Lcom/onelouder/baconreader/reddit/Subreddit;"

/** Fills the sidebar screen once the subreddit's about data has loaded. */
internal object SidebarFragmentInitSubredditFingerprint : Fingerprint(
    definingClass = SIDEBAR_FRAGMENT_DESCRIPTOR,
    name = "initSubreddit",
    returnType = "V",
    parameters = listOf(SUBREDDIT_DESCRIPTOR),
)

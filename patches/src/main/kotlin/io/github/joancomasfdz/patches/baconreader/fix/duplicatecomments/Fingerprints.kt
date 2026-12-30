// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.duplicatecomments

import app.morphe.patcher.Fingerprint

/** Gets a post's comments for ThreadManager.loadThread: CommentsListener(threadKey, loadPlan, listener). */
internal object CommentsListenerConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/data/ThreadManager\$CommentsListener;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Lcom/onelouder/baconreader/data/ThreadKey;",
        "I",
        "Lcom/onelouder/baconreader/connectivity/Tasks\$OnCompleteListener;",
    ),
)

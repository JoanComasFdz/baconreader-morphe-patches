// SPDX-FileCopyrightText: 2026 ReVanced contributors
// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.fix.inbox

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall

/** "Mark read" / "Mark unread" of an inbox item. */
internal object SetPostStatusFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/InboxHelper;",
    name = "setPostStatus",
    returnType = "V",
)

/** Shows the menu of an inbox item: Utils.getAlertBuilder(context), then builder.setAdapter(menu, listener). */
internal object InboxMenuFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/InboxHelper;",
    name = "onOpen",
    returnType = "V",
    filters = listOf(
        methodCall(name = "getAlertBuilder"),
        methodCall(name = "setAdapter", location = MatchAfterWithin(6)),
    ),
)

/** Reloads the inbox's tab from its first page: on opening it, on a tab change and on Refresh. */
internal object InboxLoadReplaceFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/InboxAdapter;",
    name = "loadReplace",
    returnType = "V",
    parameters = listOf(),
)

/** A page of the inbox's "All" tab sets the envelope: MessageManager.receiveInbox(page, true). */
internal object InboxReceiveFingerprint : Fingerprint(
    definingClass = "Lcom/onelouder/baconreader/adapters/InboxAdapter\$1;",
    name = "onComplete",
    returnType = "V",
    parameters = listOf("Lcom/onelouder/baconreader/reddit/Listing;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/onelouder/baconreader/data/MessageManager;", name = "receiveInbox"),
    ),
)

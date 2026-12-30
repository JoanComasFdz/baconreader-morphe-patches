// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.postscreen;

import android.app.Activity;

import java.lang.reflect.Field;

import app.morphe.extension.shared.Logger;

/**
 * Android can replace a post's screen while its posts load, such as when dark mode turns on. The new screen keeps the
 * old one's list of posts (LinkDetailViewModel), and an answer to the old screen changed it without telling the new
 * one, whose ViewPager then crashes. The new screen makes its own request, so the old one's answer isn't needed.
 */
@SuppressWarnings("unused")
public final class FixPostScreenCrashPatch {
    private FixPostScreenCrashPatch() {
    }

    /**
     * Injected at the start of onComplete in DetailLinksetAdapter's two listeners, which put the loaded posts in the
     * list. Returns whether the adapter's screen is gone.
     */
    public static boolean isScreenGone(Object adapter) {
        try {
            Field field = adapter.getClass().getDeclaredField("activity");
            field.setAccessible(true);
            Activity activity = (Activity) field.get(adapter);
            return activity != null && activity.isDestroyed();
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not check the post's screen", ex);
            return false;
        }
    }
}

// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.opensubreddit;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;
import android.content.Intent;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

import com.onelouder.baconreader.reddit.Subreddit;

import io.github.joancomasfdz.extension.baconreader.errors.ErrorDialog;

/** A button on a subreddit's sidebar that opens its posts. */
@SuppressWarnings("unused")
public final class OpenSubredditFromSidebarPatch {
    private static final String BUTTON_TAG = "baconreader_patches_open_subreddit";
    private static final String MAIN_ACTIVITY = "com.onelouder.baconreader.ui.main.MainActivity";
    private static final String EXTRA_REDDIT_ID = "redditId";

    private OpenSubredditFromSidebarPatch() {
    }

    /**
     * Called when the sidebar screen shows a subreddit, again for each one searched in it: Open subreddit, over
     * Subscribe and Message Mods.
     */
    public static void addOpenButton(Button subscribe, Subreddit subreddit) {
        try {
            if (subscribe == null || subreddit == null || subreddit.display_name == null) return;
            String name = subreddit.display_name;
            if (!(subscribe.getParent() instanceof ViewGroup)) return;
            ViewGroup row = (ViewGroup) subscribe.getParent();
            if (!(row.getParent() instanceof ViewGroup)) return;
            ViewGroup card = (ViewGroup) row.getParent();

            View button = card.findViewWithTag(BUTTON_TAG);
            if (button == null) {
                button = openButton(subscribe);
                addOver(card, row, button);
            }
            button.setOnClickListener(view -> openPosts(view.getContext(), name));
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not add Open subreddit to the sidebar", ex);
        }
    }

    /** The sidebar stays open under the posts, so Back returns to it, to subscribe or search again. */
    private static void openPosts(Context context, String name) {
        context.startActivity(new Intent().setClassName(context, MAIN_ACTIVITY).putExtra(EXTRA_REDDIT_ID, name));
    }

    /** Puts the button where the row was, with the row right under it. */
    private static void addOver(ViewGroup card, View row, View button) {
        ViewGroup.MarginLayoutParams rowParams = (ViewGroup.MarginLayoutParams) row.getLayoutParams();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = rowParams.topMargin;
        // The gap between Subscribe and Message Mods.
        rowParams.topMargin = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 3, card.getResources().getDisplayMetrics());
        row.setLayoutParams(rowParams);
        card.addView(button, card.indexOfChild(row), params);
    }

    /** A button that looks like Subscribe. */
    private static Button openButton(Button subscribe) {
        Context context = subscribe.getContext();
        int style = context.getResources().getIdentifier("accentButton", "style", context.getPackageName());
        Button button = new Button(context, null, 0, style);
        button.setTag(BUTTON_TAG);
        button.setText(str("revanced_baconreader_open_subreddit"));
        button.setTypeface(subscribe.getTypeface());
        button.setTextSize(TypedValue.COMPLEX_UNIT_PX, subscribe.getTextSize());
        button.setMinHeight(subscribe.getMinHeight());
        button.setMinimumHeight(subscribe.getMinimumHeight());
        return button;
    }
}

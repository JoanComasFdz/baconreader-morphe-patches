// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.errors;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;
import android.text.TextUtils;
import android.widget.TextView;

import com.onelouder.baconreader.RequestMethod;
import com.onelouder.baconreader.adapters.LinksAdapter;
import com.onelouder.baconreader.data.LinksetKey;
import com.onelouder.baconreader.data.SessionManager;
import com.onelouder.baconreader.data.SessionToken;
import com.onelouder.baconreader.reddit.Link;
import com.onelouder.baconreader.reddit.Listing;
import com.onelouder.baconreader.reddit.RedditApi;

import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class ShowRequestErrorsPatch {
    /** What BaconReader shows for every feed Reddit refuses with a 403. */
    private static final String PRIVATE = "This subreddit is private";

    /**
     * Where Reddit's placeholder is posted, "Go to Reddit to view mature content": the only post it sends of an NSFW
     * subreddit it hides.
     */
    private static final String PLACEHOLDER_SUBREDDIT = "u_redditmaturecontent";

    /** The feeds whose last page from Reddit had no posts, before BaconReader's own filters. */
    private static final Set<LinksetKey> EMPTY_FEEDS = feedSet();

    /** The feeds for which Reddit sent only its placeholder. */
    private static final Set<LinksetKey> HIDDEN_FEEDS = feedSet();

    private interface NsfwListener {
        void onAnswer(boolean nsfw);
    }

    private ShowRequestErrorsPatch() {
    }

    private static Set<LinksetKey> feedSet() {
        return Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    }

    private static String loggedOut() {
        return str("revanced_baconreader_request_error_logged_out");
    }

    private static String nsfw() {
        return str("revanced_baconreader_request_error_nsfw");
    }

    /**
     * Injected where a failed Reddit request throws its error: Reddit refuses every request without a login with a
     * 403, which BaconReader shows as a private subreddit.
     */
    public static String explain(String error) {
        return error != null && error.startsWith("reddit: 403") && SessionManager.getToken() == null
                ? loggedOut()
                : error;
    }

    /**
     * Injected before the sidebar shows an error: it shows only 403 errors, as a private subreddit, and no text for any
     * other.
     */
    public static void onSidebarRefused(Object sidebar, String error) {
        if (sidebar == null || !loggedOut().equals(error)) return;
        try {
            Field field = sidebar.getClass().getDeclaredField("errorTextView");
            field.setAccessible(true);
            TextView view = (TextView) field.get(sidebar);
            if (view != null) view.setText(error);
        } catch (ReflectiveOperationException ex) {
            Logger.printInfo(() -> "Could not show the sidebar's error", ex);
        }
    }

    /**
     * Injected before a page of posts is added to its feed. Remembers whether Reddit sent any: BaconReader's filters can
     * empty a feed too. Takes out its placeholder for a hidden NSFW subreddit, whose feed then shows "No data" and why.
     */
    public static void onListingLoaded(LinksetKey key, Listing listing) {
        if (key == null || listing == null) return;
        List<Link> links = listing.getChildren(Link.class);
        // An equal key from before would keep the entry only as long as that key lives.
        EMPTY_FEEDS.remove(key);
        HIDDEN_FEEDS.remove(key);
        if (links == null || links.isEmpty()) {
            EMPTY_FEEDS.add(key);
        } else if (isPlaceholder(key, links)) {
            Listing.ListingData data = (Listing.ListingData) listing.data;
            data.children = new ArrayList<>();
            data.after = null;
            HIDDEN_FEEDS.add(key);
        }
    }

    private static boolean isPlaceholder(LinksetKey key, List<Link> links) {
        if (key.redditId == null || !key.redditId.isPureSubreddit()
                || PLACEHOLDER_SUBREDDIT.equalsIgnoreCase(key.redditId.getName())) return false;
        for (Link link : links) {
            if (!PLACEHOLDER_SUBREDDIT.equalsIgnoreCase(link.subreddit)) return false;
        }
        return true;
    }

    /**
     * Injected after a feed loaded: Reddit sends an NSFW subreddit without its posts to those it doesn't let see them in
     * apps.
     */
    public static void onFeedLoaded(LinksAdapter adapter) {
        if (adapter == null) return;
        LinksetKey key = LinksAdapter.access$getLinksetKey$p(adapter);
        if (HIDDEN_FEEDS.contains(key)) {
            showNsfwDetails(adapter);
        } else if (EMPTY_FEEDS.contains(key)) {
            ifNsfw(adapter, nsfw -> {
                if (nsfw) showNsfwDetails(adapter);
            });
        }
    }

    private static void showNsfwDetails(LinksAdapter adapter) {
        if (!hasNoPosts(adapter)) return;
        // Its "No data" view shows the details once the list is drawn again.
        call(adapter, "setEmptyDetails", nsfw());
        adapter.notifyDataSetChanged();
    }

    /**
     * Injected before BaconReader shows a feed's error. Whether it shows it itself: a 403 with a login is a private
     * subreddit only when the subreddit isn't NSFW and Reddit isn't blocking the app.
     */
    public static boolean onFeedRefused(LinksAdapter adapter, String error) {
        if (adapter == null || error == null || !error.contains("403")) return false;
        if (error.contains("403 Blocked")) {
            call(adapter, "loadError", error);
            return true;
        }
        return ifNsfw(adapter, nsfw -> call(adapter, "loadError", nsfw ? nsfw() : PRIVATE));
    }

    /**
     * Asks Reddit whether the feed's subreddit is NSFW and hands the listener the answer on the main thread, false when
     * Reddit doesn't say. Returns false, without asking, when the feed isn't a subreddit without posts, opened with a
     * login.
     */
    private static boolean ifNsfw(LinksAdapter adapter, NsfwListener listener) {
        LinksetKey key = LinksAdapter.access$getLinksetKey$p(adapter);
        SessionToken token = SessionManager.getToken();
        if (token == null || key == null || key.redditId == null || !key.redditId.isPureSubreddit()) return false;
        // A search without results says nothing about the subreddit.
        if (!TextUtils.isEmpty(key.query) || !hasNoPosts(adapter)) return false;

        String subreddit = key.redditId.getName();
        Utils.runOnBackgroundThread(() -> {
            boolean nsfw = isNsfw(subreddit, token);
            Utils.runOnMainThread(() -> listener.onAnswer(nsfw));
        });
        return true;
    }

    private static boolean hasNoPosts(LinksAdapter adapter) {
        List<Object> items = LinksAdapter.access$getLinkItems$p(adapter);
        return items == null || items.isEmpty();
    }

    /** From the subreddit's about, through the app's own request code, which refreshes the login. */
    private static boolean isNsfw(String subreddit, SessionToken token) {
        try {
            Method httpRequest = RedditApi.class.getDeclaredMethod("httpRequest", Context.class, RequestMethod.class,
                    String.class, Map.class, SessionToken.class);
            httpRequest.setAccessible(true);
            String about = (String) httpRequest.invoke(null, Utils.getContext(), RequestMethod.GET,
                    "r/" + subreddit + "/about", new HashMap<String, String>(), token);
            JSONObject data = new JSONObject(about).optJSONObject("data");
            return data != null && data.optBoolean("over18");
        } catch (Exception ex) {
            Logger.printInfo(() -> "Reddit didn't say whether r/" + subreddit + " is NSFW", ex);
            return false;
        }
    }

    private static void call(LinksAdapter adapter, String name, String text) {
        try {
            Method method = LinksAdapter.class.getDeclaredMethod(name, String.class);
            method.setAccessible(true);
            method.invoke(adapter, text);
        } catch (ReflectiveOperationException ex) {
            Logger.printInfo(() -> "Could not call " + name, ex);
        }
    }
}

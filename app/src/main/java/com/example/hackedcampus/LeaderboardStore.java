package com.example.hackedcampus;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Saves the leaderboard on the phone (SharedPreferences, stored as JSON).
 * Ranking: higher score first; if the scores are equal, the faster player wins.
 */
public final class LeaderboardStore {

    private static final String PREFS = "leaderboard";
    private static final String KEY = "entries";
    private static final int MAX_ENTRIES = 100;

    public static class Entry {
        public final long id;
        public final String name;
        public final int score;
        public final long timeMillis;

        Entry(long id, String name, int score, long timeMillis) {
            this.id = id;
            this.name = name;
            this.score = score;
            this.timeMillis = timeMillis;
        }
    }

    private LeaderboardStore() {
    }

    /** Adds a result and returns the id of the new row. */
    public static long add(Context context, String name, int score, long timeMillis) {
        List<Entry> entries = load(context);
        long id = System.currentTimeMillis();
        entries.add(new Entry(id, name, score, timeMillis));
        sort(entries);
        if (entries.size() > MAX_ENTRIES) {
            entries = new ArrayList<>(entries.subList(0, MAX_ENTRIES));
        }
        save(context, entries);
        return id;
    }

    /** Returns all results, best first. */
    public static List<Entry> getAll(Context context) {
        List<Entry> entries = load(context);
        sort(entries);
        return entries;
    }

    private static void sort(List<Entry> entries) {
        Collections.sort(entries, (a, b) -> {
            if (a.score != b.score) {
                return Integer.compare(b.score, a.score);
            }
            return Long.compare(a.timeMillis, b.timeMillis);
        });
    }

    private static List<Entry> load(Context context) {
        List<Entry> entries = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                entries.add(new Entry(
                        o.getLong("id"),
                        o.getString("name"),
                        o.getInt("score"),
                        o.getLong("time")));
            }
        } catch (JSONException e) {
            // Corrupted data: start with an empty leaderboard.
            entries.clear();
        }
        return entries;
    }

    private static void save(Context context, List<Entry> entries) {
        JSONArray array = new JSONArray();
        try {
            for (Entry e : entries) {
                JSONObject o = new JSONObject();
                o.put("id", e.id);
                o.put("name", e.name);
                o.put("score", e.score);
                o.put("time", e.timeMillis);
                array.put(o);
            }
        } catch (JSONException ex) {
            return;
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, array.toString())
                .apply();
    }
}

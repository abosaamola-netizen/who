package com.example.hackedcampus;

import android.os.SystemClock;

import java.util.Locale;

/**
 * Keeps everything that has to survive between the screens of one play-through:
 * the player's name, the score and the game timer.
 */
public final class GameState {

    /** Code found in level 1 (the real server name shifted 3 letters forward). */
    public static final String ENCRYPTED_CODE = "ODE-4";
    /** The server the hacker attacked (level 3 answer, level 4 target). */
    public static final String TARGET_SERVER = "LAB-4";

    public static final int LEVEL_COUNT = 4;
    public static final int POINTS_PER_LEVEL = 25;
    public static final int MAX_SCORE = LEVEL_COUNT * POINTS_PER_LEVEL; // 100

    private static final int MIN_POINTS_PER_LEVEL = 10;
    private static final int PENALTY_PER_MISTAKE = 5;

    public static String playerName = "";
    public static int score = 0;
    /** Makes sure the result is written to the leaderboard only once. */
    public static boolean savedToLeaderboard = false;
    /** Id of the leaderboard row that belongs to the current player. */
    public static long lastEntryId = -1;

    private static long startTime = 0;
    private static long endTime = 0;

    private GameState() {
    }

    public static void newGame(String name) {
        playerName = name;
        score = 0;
        startTime = 0;
        endTime = 0;
        savedToLeaderboard = false;
        lastEntryId = -1;
    }

    public static void startTimer() {
        startTime = SystemClock.elapsedRealtime();
        endTime = 0;
    }

    public static void stopTimer() {
        if (startTime != 0 && endTime == 0) {
            endTime = SystemClock.elapsedRealtime();
        }
    }

    public static long elapsedMillis() {
        if (startTime == 0) {
            return 0;
        }
        long end = (endTime != 0) ? endTime : SystemClock.elapsedRealtime();
        return end - startTime;
    }

    /** Every level is worth 25 points; each wrong attempt costs 5 (never below 10). */
    public static void awardLevel(int mistakes) {
        score += Math.max(MIN_POINTS_PER_LEVEL, POINTS_PER_LEVEL - mistakes * PENALTY_PER_MISTAKE);
    }

    /** Formats milliseconds as mm{separator}ss, e.g. 06:44 or 06 : 44. */
    public static String formatTime(long millis, String separator) {
        long totalSeconds = millis / 1000;
        return String.format(Locale.US, "%02d%s%02d", totalSeconds / 60, separator, totalSeconds % 60);
    }

    /** Caesar cipher. A positive shift moves letters forward, a negative one backward. */
    public static String caesar(String text, int shift) {
        StringBuilder result = new StringBuilder();
        for (char ch : text.toCharArray()) {
            if (ch >= 'A' && ch <= 'Z') {
                result.append((char) ('A' + Math.floorMod(ch - 'A' + shift, 26)));
            } else if (ch >= 'a' && ch <= 'z') {
                result.append((char) ('a' + Math.floorMod(ch - 'a' + shift, 26)));
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }
}

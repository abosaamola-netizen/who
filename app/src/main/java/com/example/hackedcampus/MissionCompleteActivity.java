package com.example.hackedcampus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import java.util.Locale;

/** Screen 13: final result (name, score, time). The result is saved to the leaderboard here. */
public class MissionCompleteActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete);

        long timeMillis = GameState.elapsedMillis();

        if (!GameState.savedToLeaderboard) {
            GameState.lastEntryId = LeaderboardStore.add(
                    this, GameState.playerName, GameState.score, timeMillis);
            GameState.savedToLeaderboard = true;
        }

        ((TextView) findViewById(R.id.tvName)).setText(GameState.playerName);
        ((TextView) findViewById(R.id.tvScore)).setText(
                String.format(Locale.US, "%d / %d", GameState.score, GameState.MAX_SCORE));
        ((TextView) findViewById(R.id.tvTime)).setText(GameState.formatTime(timeMillis, " : "));

        findViewById(R.id.btnLeaderboard).setOnClickListener(v ->
                startActivity(new Intent(this, LeaderboardActivity.class)));

        findViewById(R.id.btnPlayAgain).setOnClickListener(v -> {
            Intent intent = new Intent(this, NameActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}

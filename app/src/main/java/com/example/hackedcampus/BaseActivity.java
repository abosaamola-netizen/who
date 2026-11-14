package com.example.hackedcampus;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/** Shared helpers for all game screens: the running timer, locked back button, selectable rows. */
public abstract class BaseActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView timerView;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            updateTimerText();
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (timerView != null) {
            handler.post(tick);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
    }

    /** Fills the top bar (timer + "Level x / 4"). Call after setContentView. */
    protected void bindTopBar(int level) {
        timerView = findViewById(R.id.tvTimer);
        TextView levelView = findViewById(R.id.tvLevel);
        levelView.setText(getString(R.string.level_fmt, level));
        updateTimerText();
    }

    private void updateTimerText() {
        if (timerView != null) {
            timerView.setText("⏱ " + GameState.formatTime(GameState.elapsedMillis(), ":"));
        }
    }

    /** The player can not leave a level with the back button. */
    protected void lockBackButton() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Toast.makeText(BaseActivity.this, R.string.back_locked, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Adds a tickable row (checkbox + text) to the container. */
    protected View addOption(ViewGroup parent, String text) {
        View row = getLayoutInflater().inflate(R.layout.row_option, parent, false);
        ((TextView) row.findViewById(R.id.tvOptText)).setText(text);
        parent.addView(row);
        return row;
    }

    protected static void setChecked(View row, boolean checked) {
        row.setSelected(checked);
        View icon = row.findViewById(R.id.tvOptIcon);
        if (icon instanceof TextView) {
            ((TextView) icon).setText(checked ? "☑" : "☐");
        }
    }

    /** Lets the player select at most {@code max} of the given rows. */
    protected void makeSelectable(final List<View> rows, final int max, final Runnable onChange) {
        for (View row : rows) {
            row.setOnClickListener(v -> {
                if (!v.isSelected() && countSelected(rows) >= max) {
                    Toast.makeText(this, getString(R.string.max_selected, max), Toast.LENGTH_SHORT).show();
                    return;
                }
                setChecked(v, !v.isSelected());
                onChange.run();
            });
        }
    }

    protected static int countSelected(List<View> rows) {
        int count = 0;
        for (View row : rows) {
            if (row.isSelected()) {
                count++;
            }
        }
        return count;
    }

    protected static void clearSelection(List<View> rows) {
        for (View row : rows) {
            setChecked(row, false);
        }
    }
}

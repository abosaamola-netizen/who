package com.example.hackedcampus;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen 7 - Level 2: AI Imposter.
 * A fake "university AI assistant" asks for a password and a verification code.
 * The player must select the two suspicious statements.
 */
public class Level2Activity extends BaseActivity {

    private static final int REQUIRED = 2;

    private final List<View> rows = new ArrayList<>();
    private View password;
    private View code;
    private Button btnSubmit;
    private int mistakes = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level2);
        lockBackButton();
        bindTopBar(2);

        ((TextView) findViewById(R.id.tvMsg1)).setText(getString(R.string.l2_msg1, GameState.playerName));

        ViewGroup container = findViewById(R.id.optionsContainer);
        View routine = addOption(container, getString(R.string.l2_opt_routine));
        password = addOption(container, getString(R.string.l2_opt_password));
        code = addOption(container, getString(R.string.l2_opt_code));
        View greeting = addOption(container, getString(R.string.l2_opt_greeting));
        rows.add(routine);
        rows.add(password);
        rows.add(code);
        rows.add(greeting);

        btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setEnabled(false);
        makeSelectable(rows, REQUIRED, () -> btnSubmit.setEnabled(countSelected(rows) == REQUIRED));
        btnSubmit.setOnClickListener(v -> submit());
    }

    private void submit() {
        boolean correct = countSelected(rows) == REQUIRED && password.isSelected() && code.isSelected();
        if (correct) {
            GameState.awardLevel(mistakes);
            ResultActivity.start(this, ResultActivity.TYPE_IMPOSTER);
            finish();
        } else {
            mistakes++;
            Toast.makeText(this, R.string.l2_wrong, Toast.LENGTH_LONG).show();
            clearSelection(rows);
            btnSubmit.setEnabled(false);
        }
    }
}

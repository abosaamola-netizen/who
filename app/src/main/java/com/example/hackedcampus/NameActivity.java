package com.example.hackedcampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;

/** Screen 2: the player enters a name; it is shown later on the leaderboard. */
public class NameActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_name);

        final EditText etName = findViewById(R.id.etName);
        final Button btnContinue = findViewById(R.id.btnContinue);

        // After "Play again" the previous name is already filled in.
        etName.setText(GameState.playerName);
        etName.setSelection(etName.getText().length());

        btnContinue.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                etName.setError(getString(R.string.err_name));
                return;
            }
            GameState.newGame(name);
            startActivity(new Intent(this, MissionBriefActivity.class));
        });

        etName.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                btnContinue.performClick();
                return true;
            }
            return false;
        });
    }
}

package com.example.hackedcampus;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Screen 9 - Level 3: Crack the Code.
 * "ODE-4" was encrypted with a Caesar cipher (shift +3). The player has to
 * shift every letter 3 places backward to get "LAB-4".
 */
public class Level3Activity extends BaseActivity {

    private static final int SHIFT = 3;

    private EditText etCode;
    private int mistakes = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level3);
        lockBackButton();
        bindTopBar(3);

        ((TextView) findViewById(R.id.tvEncrypted)).setText("🔒  " + GameState.ENCRYPTED_CODE);
        ((TextView) findViewById(R.id.tvCipherTable)).setText(buildCipherTable());

        etCode = findViewById(R.id.etCode);
        Button btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> submit());
        etCode.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });
    }

    /** Two-line alphabet table: the letter on top, what the attacker turned it into below. */
    private String buildCipherTable() {
        String plain = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String cipher = GameState.caesar(plain, SHIFT);
        StringBuilder sb = new StringBuilder();
        sb.append("Real  : ").append(spaced(plain.substring(0, 13))).append('\n');
        sb.append("Cipher: ").append(spaced(cipher.substring(0, 13))).append("\n\n");
        sb.append("Real  : ").append(spaced(plain.substring(13))).append('\n');
        sb.append("Cipher: ").append(spaced(cipher.substring(13)));
        return sb.toString();
    }

    private String spaced(String letters) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < letters.length(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(letters.charAt(i));
        }
        return sb.toString();
    }

    private void submit() {
        String answer = etCode.getText().toString().trim();
        String expected = GameState.caesar(GameState.ENCRYPTED_CODE, -SHIFT); // LAB-4

        if (answer.equalsIgnoreCase(expected)) {
            GameState.awardLevel(mistakes);
            ResultActivity.start(this, ResultActivity.TYPE_CIPHER);
            finish();
        } else {
            mistakes++;
            int message = (mistakes >= 2) ? R.string.l3_wrong_hint : R.string.l3_wrong;
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            etCode.selectAll();
        }
    }
}

package com.example.hackedcampus;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen 5 - Level 1: Phishing Trap.
 * The player taps the three suspicious parts of the e-mail: the sender domain,
 * the urgent threat and the link. The signature is a decoy.
 */
public class Level1Activity extends BaseActivity {

    private static final int REQUIRED = 3;

    private final List<View> parts = new ArrayList<>();
    private View sender;
    private View urgency;
    private View link;
    private TextView tvSelected;
    private Button btnSubmit;
    private int mistakes = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level1);
        lockBackButton();
        bindTopBar(1);

        sender = findViewById(R.id.emailFrom);
        urgency = findViewById(R.id.emailUrgent);
        link = findViewById(R.id.emailLink);
        View signature = findViewById(R.id.emailSig);
        parts.add(sender);
        parts.add(urgency);
        parts.add(link);
        parts.add(signature);

        tvSelected = findViewById(R.id.tvSelected);
        btnSubmit = findViewById(R.id.btnSubmit);

        makeSelectable(parts, REQUIRED, this::refresh);
        btnSubmit.setOnClickListener(v -> submit());
        refresh();
    }

    private void refresh() {
        int count = countSelected(parts);
        tvSelected.setText(getString(R.string.selected_fmt, count, REQUIRED));
        btnSubmit.setEnabled(count == REQUIRED);
    }

    private void submit() {
        boolean correct = countSelected(parts) == REQUIRED
                && sender.isSelected() && urgency.isSelected() && link.isSelected();
        if (correct) {
            GameState.awardLevel(mistakes);
            ResultActivity.start(this, ResultActivity.TYPE_PHISHING);
            finish();
        } else {
            mistakes++;
            Toast.makeText(this, R.string.l1_wrong, Toast.LENGTH_LONG).show();
            clearSelection(parts);
            refresh();
        }
    }
}

package com.example.hackedcampus;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

/**
 * Screens 6, 8, 10 and 12: the confirmation screen shown after each level.
 * One activity is reused; the EXTRA_TYPE decides what it shows.
 */
public class ResultActivity extends BaseActivity {

    public static final int TYPE_PHISHING = 1;  // screen 6
    public static final int TYPE_IMPOSTER = 2;  // screen 8
    public static final int TYPE_CIPHER = 3;    // screen 10
    public static final int TYPE_HACKER = 4;    // screen 12

    private static final String EXTRA_TYPE = "type";

    public static void start(Context context, int type) {
        Intent intent = new Intent(context, ResultActivity.class);
        intent.putExtra(EXTRA_TYPE, type);
        context.startActivity(intent);
    }

    private TextView tvTitle;
    private TextView tvMessage;
    private ViewGroup llItems;
    private View cardClue;
    private TextView tvCardHeader;
    private TextView tvCardLabel;
    private TextView tvCardMain;
    private TextView tvCardNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        lockBackButton();

        tvTitle = findViewById(R.id.tvResultTitle);
        tvMessage = findViewById(R.id.tvResultMessage);
        llItems = findViewById(R.id.llItems);
        cardClue = findViewById(R.id.cardClue);
        tvCardHeader = findViewById(R.id.tvCardHeader);
        tvCardLabel = findViewById(R.id.tvCardLabel);
        tvCardMain = findViewById(R.id.tvCardMain);
        tvCardNote = findViewById(R.id.tvCardNote);
        Button btnContinue = findViewById(R.id.btnContinue);

        int type = getIntent().getIntExtra(EXTRA_TYPE, TYPE_PHISHING);
        final Class<?> next;

        switch (type) {
            case TYPE_IMPOSTER:
                tvTitle.setText(R.string.correct);
                show(tvMessage, getString(R.string.r2_msg));
                showCard(getString(R.string.new_clue), getString(R.string.r2_clue),
                        null, getString(R.string.r2_clue_note));
                next = Level3Activity.class;
                break;

            case TYPE_CIPHER:
                tvTitle.setText(R.string.correct);
                findViewById(R.id.tvServerIcon).setVisibility(View.VISIBLE);
                show(tvMessage, getString(R.string.r3_msg));
                showCard(null, getString(R.string.r3_decrypted), GameState.TARGET_SERVER, null);
                next = Level4Activity.class;
                break;

            case TYPE_HACKER:
                tvTitle.setText(R.string.r4_title);
                show(tvMessage, getString(R.string.r4_msg));
                addRow("1", getString(R.string.l4_action_isolate), true);
                addRow("2", getString(R.string.l4_action_block), true);
                addRow("3", getString(R.string.l4_action_scan), true);
                addRow("4", getString(R.string.l4_action_restore), true);
                btnContinue.setText(R.string.btn_view_results);
                next = MissionCompleteActivity.class;
                break;

            case TYPE_PHISHING:
            default:
                tvTitle.setText(R.string.correct);
                addRow("✔", getString(R.string.r1_item1), false);
                addRow("✔", getString(R.string.r1_item2), false);
                addRow("✔", getString(R.string.r1_item3), false);
                showCard(getString(R.string.clue_found), getString(R.string.clue_ref),
                        GameState.ENCRYPTED_CODE, getString(R.string.clue_keep));
                next = Level2Activity.class;
                break;
        }

        btnContinue.setOnClickListener(v -> {
            startActivity(new Intent(this, next));
            finish();
        });
    }

    private void show(TextView view, String text) {
        view.setText(text);
        view.setVisibility(View.VISIBLE);
    }

    private void showCard(String header, String label, String main, String note) {
        cardClue.setVisibility(View.VISIBLE);
        setOptional(tvCardHeader, header);
        setOptional(tvCardLabel, label);
        setOptional(tvCardMain, main);
        setOptional(tvCardNote, note);
    }

    private void setOptional(TextView view, String text) {
        if (text == null) {
            view.setVisibility(View.GONE);
        } else {
            view.setText(text);
            view.setVisibility(View.VISIBLE);
        }
    }

    private void addRow(String left, String text, boolean checkOnRight) {
        View row = getLayoutInflater().inflate(R.layout.item_check_row, llItems, false);
        ((TextView) row.findViewById(R.id.tvLeft)).setText(left);
        ((TextView) row.findViewById(R.id.tvRowText)).setText(text);
        row.findViewById(R.id.tvRight).setVisibility(checkOnRight ? View.VISIBLE : View.GONE);
        llItems.addView(row);
    }
}

package com.example.hackedcampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

/** Screen 4: shows the four challenges. The game timer starts when level 1 starts. */
public class MissionFlowActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flow);

        fillStage(R.id.stage1, "✉", R.string.stage1_title, R.string.stage1_desc, R.drawable.bg_card_red, 1f);
        fillStage(R.id.stage2, "🤖", R.string.stage2_title, R.string.stage2_desc, R.drawable.bg_card, 0.75f);
        fillStage(R.id.stage3, "</>", R.string.stage3_title, R.string.stage3_desc, R.drawable.bg_card, 0.75f);
        fillStage(R.id.stage4, "🛡", R.string.stage4_title, R.string.stage4_desc, R.drawable.bg_card, 0.75f);

        findViewById(R.id.btnStartLevel1).setOnClickListener(v -> {
            GameState.startTimer();
            // Clear the setup screens from the back stack: the game starts fresh from here.
            Intent intent = new Intent(this, Level1Activity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void fillStage(int viewId, String icon, int titleRes, int descRes, int backgroundRes, float alpha) {
        View card = findViewById(viewId);
        card.setBackgroundResource(backgroundRes);
        card.setAlpha(alpha);
        ((TextView) card.findViewById(R.id.tvStageIcon)).setText(icon);
        ((TextView) card.findViewById(R.id.tvStageTitle)).setText(titleRes);
        ((TextView) card.findViewById(R.id.tvStageDesc)).setText(descRes);
    }
}

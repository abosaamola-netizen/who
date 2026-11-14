package com.example.hackedcampus;

import android.content.Intent;
import android.os.Bundle;

/** Screen 3: the story of the game. */
public class MissionBriefActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_brief);

        findViewById(R.id.btnStart).setOnClickListener(v ->
                startActivity(new Intent(this, MissionFlowActivity.class)));
    }
}

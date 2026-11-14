package com.example.hackedcampus;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.animation.LinearInterpolator;
import android.widget.ProgressBar;

/** Screen 1: title + hacker image + loading bar, then opens the name screen. */
public class SplashActivity extends BaseActivity {

    private static final long LOADING_TIME_MS = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ProgressBar progress = findViewById(R.id.splashProgress);
        ObjectAnimator animator = ObjectAnimator.ofInt(progress, "progress", 0, 100);
        animator.setDuration(LOADING_TIME_MS);
        animator.setInterpolator(new LinearInterpolator());
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (!isFinishing()) {
                    startActivity(new Intent(SplashActivity.this, NameActivity.class));
                    finish();
                }
            }
        });
        animator.start();
    }
}

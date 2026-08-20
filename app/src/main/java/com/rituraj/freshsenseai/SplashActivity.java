package com.rituraj.freshsenseai;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.RotateAnimation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.FirebaseDatabase;
import com.rituraj.freshsenseai.ui.auth.LoginActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 3000;
    private static final int NUM_FLOATING_FRUITS = 6;

    private ImageView logoIcon;
    private List<ImageView> floatingFruits;
    private View pulseCircle;
    private View dot1, dot2, dot3;
    private TextView appName, tagline;
    private Random random;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
//        try {
//            FirebaseDatabase.getInstance().setPersistenceEnabled(true);
//        } catch (Exception ignored) {
//        }
        random = new Random();
        floatingFruits = new ArrayList<>();

        initializeViews();
        startAllAnimations();

        // Navigate to main activity after delay
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                navigateToMainActivity();
            }
        }, SPLASH_DURATION);
    }

    private void initializeViews() {
        logoIcon = findViewById(R.id.logoIcon);
        pulseCircle = findViewById(R.id.pulseCircle);
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
        appName = findViewById(R.id.appName);
        tagline = findViewById(R.id.tagline);

        // Initialize floating fruits
        floatingFruits.add((ImageView) findViewById(R.id.fruitStrawberry));
        floatingFruits.add((ImageView) findViewById(R.id.fruitApple));
        floatingFruits.add((ImageView) findViewById(R.id.fruitBanana));
        floatingFruits.add((ImageView) findViewById(R.id.fruitOrange));
        floatingFruits.add((ImageView) findViewById(R.id.fruitGrape));
        floatingFruits.add((ImageView) findViewById(R.id.fruitWatermelon));
    }

    private void startAllAnimations() {
        startLogoAnimation();
        startFloatingFruitsAnimation();
        startPulseAnimation();
        startSensorDotsAnimation();
        startTextAnimations();
    }

    private void startLogoAnimation() {
        // Scale and fade animation for logo
        ScaleAnimation scaleAnimation = new ScaleAnimation(
                0.3f, 1.0f,
                0.3f, 1.0f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        scaleAnimation.setDuration(1200);
        scaleAnimation.setInterpolator(new AccelerateDecelerateInterpolator());

        AlphaAnimation alphaAnimation = new AlphaAnimation(0.0f, 1.0f);
        alphaAnimation.setDuration(1200);

        AnimationSet animationSet = new AnimationSet(true);
        animationSet.addAnimation(scaleAnimation);
        animationSet.addAnimation(alphaAnimation);
        animationSet.setFillAfter(true);

        logoIcon.startAnimation(animationSet);
    }

    private void startFloatingFruitsAnimation() {
        for (int i = 0; i < floatingFruits.size(); i++) {
            ImageView fruit = floatingFruits.get(i);

            // Random animation for each fruit
            switch (i % 4) {
                case 0: // Bouncing animation
                    startBounceAnimation(fruit);
                    break;
                case 1: // Rotating animation
                    startRotateAnimation(fruit);
                    break;
                case 2: // Pulsing animation
                    startPulseAnimation(fruit);
                    break;
                case 3: // Floating animation
                    startFloatAnimation(fruit);
                    break;
            }
        }
    }

    private void startBounceAnimation(View view) {
        ObjectAnimator bounce = ObjectAnimator.ofFloat(view, "translationY",
                view.getTranslationY(), view.getTranslationY() - 30f);
        bounce.setDuration(800 + random.nextInt(400));
        bounce.setRepeatCount(ValueAnimator.INFINITE);
        bounce.setRepeatMode(ValueAnimator.REVERSE);
        bounce.setInterpolator(new AccelerateDecelerateInterpolator());
        bounce.start();
    }

    private void startRotateAnimation(View view) {
        RotateAnimation rotate = new RotateAnimation(
                0, 360,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        rotate.setDuration(3000 + random.nextInt(2000));
        rotate.setRepeatCount(Animation.INFINITE);
        rotate.setInterpolator(new AccelerateDecelerateInterpolator());
        view.startAnimation(rotate);
    }

    private void startPulseAnimation(View view) {
        ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(view,
                PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.2f),
                PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.2f)
        );
        pulse.setDuration(800);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        pulse.start();
    }

    private void startFloatAnimation(View view) {
        ObjectAnimator floatX = ObjectAnimator.ofFloat(view, "translationX",
                view.getTranslationX(), view.getTranslationX() + 20f);
        floatX.setDuration(1200);
        floatX.setRepeatCount(ValueAnimator.INFINITE);
        floatX.setRepeatMode(ValueAnimator.REVERSE);
        floatX.setInterpolator(new AccelerateDecelerateInterpolator());
        floatX.start();

        ObjectAnimator floatY = ObjectAnimator.ofFloat(view, "translationY",
                view.getTranslationY(), view.getTranslationY() - 15f);
        floatY.setDuration(1000);
        floatY.setRepeatCount(ValueAnimator.INFINITE);
        floatY.setRepeatMode(ValueAnimator.REVERSE);
        floatY.setInterpolator(new AccelerateDecelerateInterpolator());
        floatY.start();
    }

    private void startPulseAnimation() {
        ObjectAnimator pulseAnimator = ObjectAnimator.ofPropertyValuesHolder(pulseCircle,
                PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.4f),
                PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.4f),
                PropertyValuesHolder.ofFloat("alpha", 0.6f, 0.0f)
        );
        pulseAnimator.setDuration(1500);
        pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        pulseAnimator.start();
    }

    private void startSensorDotsAnimation() {
        final Handler handler = new Handler();
        final Runnable runnable = new Runnable() {
            int count = 0;

            @Override
            public void run() {
                // Reset all dots
                dot1.setAlpha(0.3f);
                dot2.setAlpha(0.3f);
                dot3.setAlpha(0.3f);

                // Animate dots like a sensor scanning
                switch (count % 6) {
                    case 0:
                    case 3:
                        dot1.setAlpha(1.0f);
                        dot1.animate().scaleX(1.3f).scaleY(1.3f).setDuration(200).start();
                        break;
                    case 1:
                    case 4:
                        dot2.setAlpha(1.0f);
                        dot2.animate().scaleX(1.3f).scaleY(1.3f).setDuration(200).start();
                        break;
                    case 2:
                    case 5:
                        dot3.setAlpha(1.0f);
                        dot3.animate().scaleX(1.3f).scaleY(1.3f).setDuration(200).start();
                        break;
                }

                count++;
                handler.postDelayed(this, 300);
            }
        };
        handler.post(runnable);
    }

    private void startTextAnimations() {
        // App name slide-up animation
        appName.setTranslationY(100f);
        appName.setAlpha(0f);
        appName.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(800)
                .setStartDelay(400)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        // Tagline fade-in animation
        tagline.setAlpha(0f);
        tagline.animate()
                .alpha(1f)
                .setDuration(600)
                .setStartDelay(800)
                .start();
    }

    private void navigateToMainActivity() {
        // Fade out animation before transitioning
        findViewById(android.R.id.content).animate()
                .alpha(0f)
                .setDuration(500)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                        startActivity(intent);
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    }
                });
    }
}
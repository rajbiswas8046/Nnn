package com.terminalx999;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    static {
        try {
            System.loadLibrary("amith2");
        } catch (UnsatisfiedLinkError e) {
            android.util.Log.e("MainActivity", "Lib load failed: " + e.getMessage());
        }
    }

    private static final int REQUEST_OVERLAY_PERMISSION = 1234;
    private View splashLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Sabse pehle ActionBar hide aur background set karo
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#000000")));

        // Splash dikhao bina kisi security check ke
        showSplash();

        // 1.5 second baad overlay check aur login start karo
        new Handler().postDelayed(this::checkOverlayAndStartLogin, 1500);
    }

    private void checkOverlayAndStartLogin() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, REQUEST_OVERLAY_PERMISSION);
            } else {
                startLoginUI();
            }
        } else {
            startLoginUI();
        }
    }

    private void startLoginUI() {
        runCloseAnimationThen(() -> {
            new Handler().postDelayed(() -> {
                try {
                    // Login class call ho rahi hai
                    new Login(MainActivity.this);
                } catch (Exception e) {
                    android.util.Log.e("MainActivity", "Login Error: " + e.getMessage());
                }
            }, 100);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_OVERLAY_PERMISSION) {
            startLoginUI();
        }
    }

    private void showSplash() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.TRANSPARENT);
        layout.setPadding(50, 100, 50, 100);
        splashLayout = layout;

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER);

        TextView partRed = new TextView(this);
        partRed.setText("KUXL X ");
        partRed.setTextColor(Color.parseColor("#A855F7"));
        partRed.setTextSize(56);
        partRed.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            partRed.setLetterSpacing(0.14f);
        }
        partRed.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        partRed.setShadowLayer(5.0f, 0f, 0f, Color.parseColor("#88A855F7"));

        TextView partWhite = new TextView(this);
        partWhite.setText("A4HX");
        partWhite.setTextColor(Color.parseColor("#EC4899"));
        partWhite.setTextSize(56);
        partWhite.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            partWhite.setLetterSpacing(0.14f);
        }
        partWhite.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        partWhite.setShadowLayer(5.0f, 0f, 0f, Color.parseColor("#88EC4899"));

        titleRow.addView(partRed);
        titleRow.addView(partWhite);

        TextView subText = new TextView(this);
        subText.setText("© KUXL X A4HX");
        subText.setTextColor(Color.WHITE);
        subText.setTextSize(20);
        subText.setGravity(Gravity.CENTER);
        subText.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            subText.setLetterSpacing(0.06f);
        }
        subText.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        subText.setShadowLayer(1.5f, 0f, 0f, Color.BLACK);

        titleRow.setAlpha(0f);
        titleRow.setScaleX(0.35f);
        titleRow.setScaleY(0.35f);
        titleRow.setRotation(-6f);
        subText.setAlpha(0f);
        subText.setTranslationY(100f);

        layout.addView(titleRow);
        layout.addView(subText);
        setContentView(layout);

        titleRow.post(() -> {
            int w = titleRow.getWidth();
            int h = titleRow.getHeight();
            if (w > 0 && h > 0) {
                titleRow.setPivotX(w / 2f);
                titleRow.setPivotY(h / 2f);
            }
            titleRow.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .rotation(0f)
                    .setDuration(500)
                    .setStartDelay(50)
                    .setInterpolator(new OvershootInterpolator(2f))
                    .start();
        });

        subText.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setStartDelay(320)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();
    }

    private void runCloseAnimationThen(Runnable onEnd) {
        if (splashLayout == null) {
            if (onEnd != null) onEnd.run();
            return;
        }
        splashLayout.animate()
                .alpha(0f)
                .scaleX(0.88f)
                .scaleY(0.88f)
                .setDuration(280)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(onEnd)
                .start();
    }
}
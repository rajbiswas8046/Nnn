package com.terminalx999;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import java.util.concurrent.Executors;
import android.content.SharedPreferences;
import android.os.Environment;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class Login {
    public static native String getNativeString(int key);
    public static native void nativeOnLoginSuccess(Context context, String username, String password);

    public static final String URL = getNativeString(0);
    public static final String OWNER_ID = getNativeString(1);
    public static final String APP_NAME = getNativeString(2);
    public static final String VERSION = getNativeString(3);


    // Reference-style theme (neon gradient)
    private static final int PrimaryColor = 0xFF5B6CF5;
    private static final int AccentColor = 0xFFA855F7;
    private static final int MagentaColor = 0xFFEC4899;
    private static final int CardBgColor = 0xE6101010;
    private static final int CardBorderColor = 0x888B5CF6;

    private static String sLoginUsername = "";
    private static String sLoginPassword = "";
    public static String getStoredUsername() { return sLoginUsername; }
    public static String getStoredPassword() { return sLoginPassword; }

    private Context context;
    private Handler mainHandler;
    private EditText input_key;
    private Button loginBtn;
    private GradientDrawable btnBg;
    private int selectedInjectType = 0; // kept for Menu ctor
    private AuthManager authManager;

    private String selectedTargetPackage = "com.dts.freefireth";
    private ValueAnimator colorAnimator;

    public Login(Context ctx) {
        context = ctx;
        mainHandler = new Handler(Looper.getMainLooper());

        authManager = new AuthManager(ctx);
        initUI();
    }

    private String loadKeyFromStorage() {
        try {
            SharedPreferences prefs = context.getSharedPreferences("A4HX_Auth", Context.MODE_PRIVATE);
            String savedKey = prefs.getString("saved_key", "");

            File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
            File file = new File(dir, ".A4HX_Auth.txt");
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String fileKey = reader.readLine();
                reader.close();
                if (fileKey != null && !fileKey.trim().isEmpty()) {
                    return fileKey.trim();
                }
            }
            return savedKey;
        } catch (Exception e) {}
        return "";
    }

    private void saveKeyToStorage(String key) {
        try {
            SharedPreferences prefs = context.getSharedPreferences("A4HX_Auth", Context.MODE_PRIVATE);
            prefs.edit().putString("saved_key", key).apply();

            File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, ".A4HX_Auth.txt");
            FileWriter writer = new FileWriter(file);
            writer.write(key);
            writer.close();
        } catch (Exception e) {}
    }

    private int dp(int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density);
    }

    private void initUI() {
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(0xFF050505);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        int panelWidth = Math.min((int)(context.getResources().getDisplayMetrics().widthPixels * 0.78f), dp(320));

        LinearLayout contentContainer = new LinearLayout(context);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setGravity(Gravity.CENTER_HORIZONTAL);
        contentContainer.setPadding(0, dp(60), 0, 0);
        FrameLayout.LayoutParams containerParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        containerParams.setMargins(dp(8), 0, dp(8), 0);
        containerParams.gravity = Gravity.CENTER;
        root.addView(contentContainer, containerParams);

        // ===== Product card =====
        LinearLayout p1 = new LinearLayout(context);
        p1.setOrientation(LinearLayout.VERTICAL);
        p1.setGravity(Gravity.CENTER_HORIZONTAL);
        p1.setPadding(dp(12), dp(4), dp(12), dp(6));
        LinearLayout.LayoutParams p1Params = new LinearLayout.LayoutParams(panelWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        p1Params.setMargins(0, 0, 0, dp(12));
        p1.setLayoutParams(p1Params);
        GradientDrawable p1Bg = new GradientDrawable();
        p1Bg.setColor(CardBgColor);
        p1Bg.setCornerRadius(dp(8));
        p1Bg.setStroke(dp(1), CardBorderColor);
        p1.setBackground(p1Bg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) p1.setElevation(dp(3));

        TextView productName = new TextView(context);
        productName.setText("KUXL X A4HX");
        productName.setTextColor(PrimaryColor);
        productName.setTextSize(15);
        productName.setTypeface(Typeface.DEFAULT_BOLD);
        productName.setGravity(Gravity.CENTER_HORIZONTAL);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) productName.setLetterSpacing(0.06f);
        productName.setShadowLayer(dp(2), 0, 0, 0x66A855F7);
        LinearLayout.LayoutParams productParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        productParams.setMargins(0, dp(4), 0, 0);
        productName.setLayoutParams(productParams);
        
        Shader textShader = new LinearGradient(0, 0, dp(150), 0,
            new int[]{PrimaryColor, AccentColor, MagentaColor},
            new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
        productName.getPaint().setShader(textShader);
        
        p1.addView(productName);

        addShimmer(productName);

        TextView copyright = new TextView(context);
        copyright.setText("© KUXL X A4HX | SILENT COVER");
        copyright.setTextColor(0xFF666666);
        copyright.setTextSize(9);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) copyright.setLetterSpacing(0.03f);
        copyright.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams copyrightParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        copyrightParams.setMargins(0, dp(1), 0, 0);
        copyright.setLayoutParams(copyrightParams);
        p1.addView(copyright);

        p1.setAlpha(0f);
        p1.setTranslationY(dp(70));
        contentContainer.addView(p1);

        // ===== Login card =====
        LinearLayout p2 = new LinearLayout(context);
        p2.setOrientation(LinearLayout.VERTICAL);
        p2.setGravity(Gravity.CENTER_HORIZONTAL);
        p2.setPadding(dp(20), dp(14), dp(20), dp(16));
        LinearLayout.LayoutParams p2Params = new LinearLayout.LayoutParams(panelWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        p2.setLayoutParams(p2Params);
        GradientDrawable p2Bg = new GradientDrawable();
        p2Bg.setColor(CardBgColor);
        p2Bg.setCornerRadius(dp(8));
        p2Bg.setStroke(dp(1), CardBorderColor);
        p2.setBackground(p2Bg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) p2.setElevation(dp(3));

        TextView title = new TextView(context);
        title.setText("LOGIN");
        title.setTextColor(PrimaryColor);
        title.setTextSize(18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(10));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) title.setLetterSpacing(0.08f);
        title.setShadowLayer(dp(3), 0, 0, 0x66A855F7);
        title.setAlpha(0f);
        title.setTranslationY(dp(20));
        
        Shader titleShader = new LinearGradient(0, 0, dp(100), 0,
            new int[]{PrimaryColor, AccentColor, MagentaColor},
            new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
        title.getPaint().setShader(titleShader);
        
        p2.addView(title);

        addShimmer(title);

        input_key = new EditText(context);
        input_key.setHint("Enter The Key");
        styleInput(input_key, true);
        
        // Auto-fill key
        String loadedKey = loadKeyFromStorage();
        if (!loadedKey.isEmpty()) {
            input_key.setText(loadedKey);
        }

        input_key.setAlpha(0f);
        input_key.setTranslationY(dp(20));
        p2.addView(input_key);

        TextView injectLabel = new TextView(context);
        injectLabel.setText("SELECT GAME");
        injectLabel.setTextColor(0xFFAAAAAA);
        injectLabel.setTextSize(11);
        injectLabel.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) injectLabel.setLetterSpacing(0.05f);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.setMargins(dp(2), dp(10), 0, dp(6));
        injectLabel.setLayoutParams(labelParams);
        injectLabel.setAlpha(0f);
        injectLabel.setTranslationY(dp(20));
        p2.addView(injectLabel);

        // --- FF / FFM Toggle UI (reference requested) ---
        RadioGroup toggleContainer = new RadioGroup(context);
        toggleContainer.setOrientation(LinearLayout.HORIZONTAL);
        toggleContainer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        toggleContainer.setLayoutParams(tLp);

        RadioButton btnFF = new RadioButton(context);
        RadioButton btnFFM = new RadioButton(context);
        btnFF.setId(1001);
        btnFFM.setId(1002);

        ColorStateList colorStateList = new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{-android.R.attr.state_checked}
                },
                new int[]{
                        PrimaryColor,
                        0xFFB0B0B0
                }
        );

        RadioGroup.LayoutParams btnLpFF = new RadioGroup.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btnLpFF.setMargins(0, 0, dp(6), 0);
        btnFF.setLayoutParams(btnLpFF);
        btnFF.setText("FREE FIRE");
        btnFF.setTextColor(PrimaryColor);
        btnFF.setTypeface(Typeface.DEFAULT_BOLD);
        btnFF.setTextSize(11);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) btnFF.setButtonTintList(colorStateList);
        btnFF.setGravity(Gravity.CENTER_VERTICAL);
        btnFF.setPadding(dp(8), 0, 0, 0);
        btnFF.setBackground(null);

        RadioGroup.LayoutParams btnLpFFM = new RadioGroup.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btnLpFFM.setMargins(dp(6), 0, 0, 0);
        btnFFM.setLayoutParams(btnLpFFM);
        btnFFM.setText("FF MAX");
        btnFFM.setTextColor(0xFFB0B0B0);
        btnFFM.setTypeface(Typeface.DEFAULT_BOLD);
        btnFFM.setTextSize(11);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) btnFFM.setButtonTintList(colorStateList);
        btnFFM.setGravity(Gravity.CENTER_VERTICAL);
        btnFFM.setPadding(dp(8), 0, 0, 0);
        btnFFM.setBackground(null);

        toggleContainer.addView(btnFF);
        toggleContainer.addView(btnFFM);

        btnFF.setChecked(true);
        selectedTargetPackage = "com.dts.freefireth";

        toggleContainer.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == btnFF.getId()) {
                selectedTargetPackage = "com.dts.freefireth";
                btnFF.setTextColor(PrimaryColor);
                btnFFM.setTextColor(0xFFB0B0B0);
            } else if (checkedId == btnFFM.getId()) {
                selectedTargetPackage = "com.dts.freefiremax";
                btnFFM.setTextColor(PrimaryColor);
                btnFF.setTextColor(0xFFB0B0B0);
            }
        });

        toggleContainer.setAlpha(0f);
        toggleContainer.setTranslationY(dp(20));
        p2.addView(toggleContainer);

        btnBg = new GradientDrawable();
        btnBg.setCornerRadius(dp(8));
        btnBg.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
        btnBg.setColors(new int[]{ PrimaryColor, AccentColor, MagentaColor });
        btnBg.setStroke(0, 0);
        RippleDrawable ripple = new RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), btnBg, null);

        loginBtn = new Button(context);
        loginBtn.setText("CONTINUE");
        loginBtn.setTextColor(0xFFFFFFFF);
        loginBtn.setTextSize(13);
        loginBtn.setTypeface(Typeface.DEFAULT_BOLD);
        loginBtn.setBackground(ripple);
        loginBtn.setMinHeight(0);
        loginBtn.setMinimumHeight(0);
        loginBtn.setPadding(0, dp(12), 0, dp(12));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) loginBtn.setLetterSpacing(0.03f);
        loginBtn.setAllCaps(false);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, dp(14), 0, 0);
        loginBtn.setLayoutParams(btnParams);
        loginBtn.setOnClickListener(v -> handleLogin());
        loginBtn.setAlpha(0f);
        loginBtn.setTranslationY(dp(20));
        p2.addView(loginBtn);

        p2.setAlpha(0f);
        p2.setTranslationY(dp(80));
        contentContainer.addView(p2);

        ((Activity) context).setContentView(root);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = ((Activity) context).getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(0xFF050505);
        }

        mainHandler.postDelayed(() -> playEntranceAnimation(p1, p2, title, input_key, injectLabel, toggleContainer, loginBtn), 80);
        initializeKeyAuth();
    }

    private void styleInput(EditText input, boolean first) {
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFF888888);
        input.setTextSize(13);
        input.setPadding(dp(14), dp(12), dp(14), dp(12));

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(8));
        bg.setColor(0xFF1A1A1A);
        bg.setStroke(dp(1), CardBorderColor);
        input.setBackground(bg);

        input.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) bg.setStroke(dp(2), PrimaryColor);
            else bg.setStroke(dp(1), CardBorderColor);
        });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, first ? dp(0) : dp(10), 0, 0);
        input.setLayoutParams(params);
    }

    private void initializeKeyAuth() {
        // Initialization no longer needed for AuthManager
    }

    private void playEntranceAnimation(View p1, View p2, View title, View inputKey, View modeLabel, View modeRadio, View continueBtn) {
        int cardDuration = 280;
        int cardStagger = 120;

        if (p1 != null) {
            p1.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(cardDuration)
                    .setInterpolator(new DecelerateInterpolator(1.6f))
                    .start();
        }

        p2.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(cardDuration)
                .setStartDelay(cardStagger)
                .setInterpolator(new OvershootInterpolator(0.75f))
                .withEndAction(() -> animateLoginContents(title, inputKey, modeLabel, modeRadio, continueBtn))
                .start();
    }

    private void animateLoginContents(View title, View inputKey, View modeLabel, View modeRadio, View continueBtn) {
        int itemDuration = 220;
        int stagger = 45;
        DecelerateInterpolator decel = new DecelerateInterpolator(1.2f);

        title.animate().translationY(0f).alpha(1f).setDuration(itemDuration).setStartDelay(0).setInterpolator(decel).start();
        inputKey.animate().translationY(0f).alpha(1f).setDuration(itemDuration).setStartDelay(stagger).setInterpolator(decel).start();
        modeLabel.animate().translationY(0f).alpha(1f).setDuration(itemDuration).setStartDelay(stagger * 2L).setInterpolator(decel).start();
        modeRadio.animate().translationY(0f).alpha(1f).setDuration(itemDuration).setStartDelay(stagger * 3L).setInterpolator(decel).start();
        continueBtn.animate().translationY(0f).alpha(1f).setDuration(itemDuration).setStartDelay(stagger * 4L).setInterpolator(new OvershootInterpolator(0.8f)).start();
    }

    private void addShimmer(final TextView tv) {
        if (tv == null) return;
        tv.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (tv.getWidth() <= 0) return;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                    tv.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                } else {
                    tv.getViewTreeObserver().removeGlobalOnLayoutListener(this);
                }

                int[] colors = { PrimaryColor, 0xFFFFFFFF, PrimaryColor };
                float[] positions = { 0f, 0.5f, 1f };
                final LinearGradient shader = new LinearGradient(
                        0, 0, tv.getWidth(), 0,
                        colors, positions,
                        Shader.TileMode.CLAMP);
                tv.getPaint().setShader(shader);

                final Matrix matrix = new Matrix();
                ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
                animator.setDuration(2500);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.addUpdateListener(animation -> {
                    float v = (float) animation.getAnimatedValue();
                    float translate = (tv.getWidth() * 3f) * v - tv.getWidth();
                    matrix.setTranslate(translate, 0);
                    shader.setLocalMatrix(matrix);
                    tv.invalidate();
                });
                animator.start();
            }
        });
    }

    private void handleLogin() {
        String key = input_key.getText().toString().trim();
        if (key.isEmpty()) {
            Toast.makeText(context, "Please enter the key", Toast.LENGTH_SHORT).show();
            return;
        }

        startLoadingAnimation();

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // Reference-style: use key as both username and password
                UserData userData = authManager.login(key, key);
                mainHandler.post(() -> {
                    stopLoadingAnimation(true);
                    sLoginUsername = key;
                    sLoginPassword = key;
                    saveKeyToStorage(key);
                    nativeOnLoginSuccess(context, key, key);
                    try { new restart((Activity) context).startLoop(); } catch (Throwable ignored) {}
                    new Menu(context, selectedInjectType, selectedTargetPackage);
                    launchGame(selectedTargetPackage);
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    stopLoadingAnimation(false);
                    Toast.makeText(context, "Login Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void startLoadingAnimation() {
        loginBtn.setEnabled(false);
        loginBtn.setText("VERIFYING...");

        colorAnimator = ValueAnimator.ofArgb(PrimaryColor, AccentColor);
        colorAnimator.setDuration(500);
        colorAnimator.setRepeatCount(ValueAnimator.INFINITE);
        colorAnimator.setRepeatMode(ValueAnimator.REVERSE);
        colorAnimator.addUpdateListener(animator -> {
            int color = (int) animator.getAnimatedValue();
            btnBg.setColor(color);
        });
        colorAnimator.start();
    }

    private void stopLoadingAnimation(boolean success) {
        if (colorAnimator != null) colorAnimator.cancel();
        loginBtn.setEnabled(true);
        btnBg.setColor(PrimaryColor);
        loginBtn.setText(success ? "SUCCESS" : "CONTINUE");

        if (!success) {
            new Handler().postDelayed(() -> {
                btnBg.setColor(PrimaryColor);
                loginBtn.setText("CONTINUE");
            }, 1000);
        }
    }

    private void launchGame(String targetPackage) {
        PackageManager pm = context.getPackageManager();
        Intent i = pm.getLaunchIntentForPackage(targetPackage);
        if (i != null) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(i);
        }
    }
}
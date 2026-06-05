package com.terminalx999;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.topjohnwu.superuser.Shell;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Menu {

    // Native Functions - Init requires context; call nativeVerifyCredentials before
    // Init.
    public static native void Functions();

    public static native void ChangesID(int ID, int Value);

    /**
     * Must call nativeVerifyCredentials(context, user, pass) first. If false, do
     * not call Init (app corrupted).
     */
    public static native void Init(Context context);
    public static native boolean nativeVerifyCredentials(Context context, String username, String password);

    /**
     * Returns int[2]: { matchAlive, remainingTimeSeconds }. Used for keybind
     * overlay timer.
     */
    public static native int[] getMatchTimerStatus();

    private String target = "com.dts.freefireth";
    private int injectType;

    // Red/black theme matching requested reference UI
    private int buttonClick = 0;
    // Match reference project Menu theme (dark + deep red)
    public static int PrimaryColor = 0xFF5B6CF5;
    private static final int SecondaryColor = 0xFF181818;
    private static final int AccentBorderColor = 0xFFA855F7;
    private static final int MenuBgColor = 0xE0121212;
    private static final int MenuBorderColor = 0xFF2A2A2A;
    private static final int CardBgColor = 0xE01A1A1A;
    private static final int CardBorderColor = 0xFF383838;
    private static final int InactiveTabBgColor = 0xFF1A1A1A;
    private static final int InactiveTabBorderColor = 0xFF404040;
    private static final int InactiveTabTextColor = 0xFFB0B0B0;
    private static final int KeybindBtnBgColor = 0xFF2A2A2A;
    private static final int KeybindBtnBorderColor = 0xFF505050;
    private static final long MENU_ANIM_DURATION = 220L;
    private static final long PRESS_ANIM_DURATION = 110L;
    private static final String[] CUSTOM_FONT_ASSET_CANDIDATES = new String[] {
            "fonts/Ethnocentric.ttf",
            "fonts/ethnocentric.ttf",
            "fonts/Ethnocentric.otf",
            "fonts/ethnocentric.otf",
            "assest/fonts/Ethnocentric.ttf",
            "assest/fonts/ethnocentric.ttf",
            "assest/fonts/Ethnocentric.otf",
            "assest/fonts/ethnocentric.otf",
            "fonts/menu.ttf",
            "Ethnocentric.ttf",
            "ethnocentric.ttf"
    };
    private static Typeface customMenuTypeface;
    private static Context context;
    private static Utils utils;

    public static native String imageBase64();

    // Parte Do Sistema De Janela
    private WindowManager windowManager;
    private WindowManager.LayoutParams windowManagerParams;
    private FrameLayout frameLayout;

    // DrawView Global
    DrawView drawView;

    // Tab Management
    private static Map<String, LinearLayout> tabContentContainers = new HashMap<>();
    private static List<TextView> tabButtons = new ArrayList<>();
    private static String currentTab = "";
    private static String populateTab = "";

    // Keybind (ToggleBind) - verox style
    private static Map<Integer, Integer> idToKeyCode = new HashMap<>();
    private static Map<Integer, TextView> idToKeybindTv = new HashMap<>();
    private static final String KEYBIND_PREFS = "keybinds";
    private static final String PREF_KEYBIND_ENABLED = "keybind_enabled";
    private static final String PREF_KEYBIND_STATUS = "keybind_status";
    private static volatile boolean keybindDialogShowing = false;
    private static volatile Integer pendingKeybindId = null;
    private static Menu menuInstance;

    private static SharedPreferences getKeybindPrefs() {
        return context.getSharedPreferences(KEYBIND_PREFS, Context.MODE_PRIVATE);
    }

    private static int getKeybindForId(int id) {
        return getKeybindPrefs().getInt("keybind_" + id, -1);
    }

    private static String keyCodeToLabel(int keyCode) {
        String s = KeyEvent.keyCodeToString(keyCode);
        if (s != null && s.startsWith("KEYCODE_"))
            s = s.substring(7);
        else if (s == null)
            s = String.valueOf(keyCode);
        if (s != null)
            while (s.startsWith("_"))
                s = s.substring(1);
        return s != null ? s : String.valueOf(keyCode);
    }

    private static void setKeybindForId(int id, int keyCode) {
        getKeybindPrefs().edit().putInt("keybind_" + id, keyCode).apply();
        idToKeyCode.put(id, keyCode);
        for (Map.Entry<Integer, Integer> e : new HashMap<>(idToKeyCode).entrySet()) {
            if (e.getValue() == keyCode && e.getKey() != id) {
                idToKeyCode.remove(e.getKey());
                TextView other = idToKeybindTv.get(e.getKey());
                if (other != null)
                    other.setText("None");
                break;
            }
        }
        TextView tv = idToKeybindTv.get(id);
        if (tv != null)
            tv.setText(keyCodeToLabel(keyCode));
        if (menuInstance != null)
            menuInstance.updateKeybindOverlay();
    }

    private static void updateToggleBoxAppearance(CheckBox checkBox, boolean checked) {
        GradientDrawable box = new GradientDrawable();
        box.setCornerRadius(utils.FixDP(2));
        box.setStroke(utils.FixDP(1), checked ? 0xFF8B5CF6 : PrimaryColor);
        box.setColor(checked ? PrimaryColor : Color.TRANSPARENT);
        checkBox.setBackground(box);
        checkBox.setText(checked ? "✓" : "");
        checkBox.setTextColor(0xFF121212);
        checkBox.setTextSize(12);
        checkBox.setGravity(Gravity.CENTER);
    }

    private static void updateAllKeybindButtonVisibility() {
        int vis = keybindEnabled ? View.VISIBLE : View.GONE;
        for (TextView kbv : allKeybindButtons) {
            if (kbv != null) kbv.setVisibility(vis);
        }
    }

    // Switch rows are checkbox-based (reference style)
    private static Map<Integer, CheckBox> idToBindSwitch = new HashMap<>();
    private static Map<Integer, String> idToName = new HashMap<>();
    private static List<TextView> allKeybindButtons = new ArrayList<>();
    private static final int ID_TURN_ON_KEYBIND = 6000;
    private static final int ID_CLEAR_KEYBINDS = 6001;
    private static final int ID_SHOW_KEYBIND_STATUS = 6002;
    private static final int ID_SHOW_MATCH_TIMER = 6003;
    private static volatile boolean keybindEnabled = false;
    private static volatile boolean showKeybindStatus = false;
    private static volatile boolean showMatchTimer = false;
    private LinearLayout keybindOverlay;
    private LinearLayout keybindList;
    private WindowManager.LayoutParams keybindOverlayParams;
    private final android.os.Handler keybindOverlayHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable keybindOverlayRefreshRunnable;

    // Parte do Draw
    WindowManager.LayoutParams windowManagerDrawViewParams;

    public static native void OnDrawLoad(DrawView drawView, Canvas canvas);

    public void DrawCanvas() {
        int LAYOUT_FLAG;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE;
        }

        drawView = new DrawView(context);
        windowManagerDrawViewParams = new WindowManager.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
                LAYOUT_FLAG,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                        WindowManager.LayoutParams.FLAG_FULLSCREEN,
                PixelFormat.TRANSPARENT);
        windowManagerDrawViewParams.gravity = Gravity.CENTER;
        windowManager.addView(drawView, windowManagerDrawViewParams);
    }

    // Parte Do Template Do Menu
    private static ScrollView scrollView_center;
    private static LinearLayout tabsContainer;
    private static LinearLayout featuresScrollContainer;
    private static View tabBarView = null;
    private static FrameLayout container_menu;
    private static ImageBase64 icon_cheat;

    public Menu(Context globContext, int glob_injectType, String glob_target) {
        context = globContext;
        utils = new Utils(context);
        injectType = glob_injectType;
        target = glob_target;
        menuInstance = this;
        System.loadLibrary("amith2");
        onCreate();
    }

    public void onCreate() {
        onCreateSystemWindow();
        onCreateTemplate();
    }

    // Criar Template
    public void onCreateTemplate() {
        // Reference-like fixed sizing
        int menuWidth = utils.FixDP(195);

        // Deep black background, slightly smaller corner radius
        GradientDrawable gradientDrawable_container = new GradientDrawable();
        gradientDrawable_container.setColor(MenuBgColor);
        gradientDrawable_container.setCornerRadius(utils.FixDP(1));
        gradientDrawable_container.setStroke(utils.FixDP(1), MenuBorderColor);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Main menu container
        container_menu = new FrameLayout(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                menuWidth,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        container_menu.setLayoutParams(params);
        container_menu.setBackgroundColor(MenuBgColor);
        container_menu.setVisibility(View.GONE);
        container_menu.setBackground(gradientDrawable_container);

        // Reference menu has no particles background

        LinearLayout menuContent = new LinearLayout(context);
        menuContent.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        menuContent.setOrientation(LinearLayout.VERTICAL);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            container_menu.setElevation(utils.FixDP(4));
        }

        // Floating icon
        icon_cheat = new ImageBase64(context);
        icon_cheat.setLayoutParams(new LinearLayout.LayoutParams(
                utils.FixDP(40), // Floating logo - click par UI khulta hai
                utils.FixDP(40)));
        icon_cheat.setImageBase64(imageBase64());
        GradientDrawable iconBackground = new GradientDrawable();
        iconBackground.setShape(GradientDrawable.OVAL);
        iconBackground.setColor(Color.TRANSPARENT);
        icon_cheat.setBackground(iconBackground);
        icon_cheat.setPadding(utils.FixDP(4), utils.FixDP(4), utils.FixDP(4), utils.FixDP(4)); // 10% reduced
        icon_cheat.setOnTouchListener(onTouchListener());
        icon_cheat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                icon_cheat.setVisibility(View.GONE);
                showMenuAnimated();
                if (menuInstance != null) {
                    if (keybindEnabled) {
                        menuInstance.enableHotkeys();
                    }
                    menuInstance.requestKeybindFocus();
                }
            }
        });

        // Header (reference style): centered title, tap to close
        LinearLayout container_top = new LinearLayout(context);
        container_top.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                utils.FixDP(32)
        ));
        container_top.setPadding(utils.FixDP(8), utils.FixDP(6), utils.FixDP(6), utils.FixDP(6));
        container_top.setGravity(Gravity.CENTER_VERTICAL);
        container_top.setOrientation(LinearLayout.HORIZONTAL);

        GradientDrawable topBg = new GradientDrawable();
        topBg.setColor(0x0D000000);
        topBg.setCornerRadii(new float[]{utils.FixDP(1), utils.FixDP(1), utils.FixDP(1), utils.FixDP(1), 0, 0, 0, 0});
        container_top.setBackground(topBg);

        FrameLayout headerFrame = new FrameLayout(context);
        headerFrame.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView titleMain = new TextView(context);
        titleMain.setText("KUXL X A4HX");
        titleMain.setTextColor(PrimaryColor);
        titleMain.setTextSize(11);
        titleMain.setTypeface(Typeface.DEFAULT_BOLD);
        titleMain.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        titleMain.setShadowLayer((float) utils.FixDP(6), 0, 0, 0xDDA855F7);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
        );
        titleMain.setLayoutParams(titleLp);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) titleMain.setLetterSpacing(0.04f);

        // Reference-like moving shimmer animation on top title
        titleMain.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (titleMain.getWidth() <= 0) return;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                    titleMain.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                } else {
                    titleMain.getViewTreeObserver().removeGlobalOnLayoutListener(this);
                }
                int[] colors = { 0xFF5B6CF5, 0xFFA855F7, 0xFFEC4899 };
                float[] positions = { 0f, 0.5f, 1f };
                final LinearGradient shader = new LinearGradient(
                        0, 0, titleMain.getWidth(), 0,
                        colors, positions,
                        Shader.TileMode.CLAMP
                );
                titleMain.getPaint().setShader(shader);
                final Matrix matrix = new Matrix();
                ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
                animator.setDuration(2500);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.addUpdateListener(animation -> {
                    float v = (float) animation.getAnimatedValue();
                    float translate = (titleMain.getWidth() * 3f) * v - titleMain.getWidth();
                    matrix.setTranslate(translate, 0);
                    shader.setLocalMatrix(matrix);
                    titleMain.invalidate();
                });
                animator.start();
            }
        });

        View.OnClickListener closeMenuClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (icon_cheat != null) icon_cheat.setVisibility(View.VISIBLE);
                if (container_menu != null) container_menu.setVisibility(View.GONE);
                if (menuInstance != null && !keybindEnabled) menuInstance.disableHotkeys();
            }
        };
        headerFrame.setOnClickListener(closeMenuClick);
        titleMain.setOnClickListener(closeMenuClick);

        headerFrame.addView(titleMain);
        container_top.addView(headerFrame);

        // Tabs container (AIM / ESP / HUB) - fixed layout for AIM/ESP buttons (moved
        // up)
        HorizontalScrollView tabsScrollView = new HorizontalScrollView(context);
        tabBarView = tabsScrollView;
        LinearLayout.LayoutParams tabsScrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                utils.FixDP(28));
        tabsScrollParams.setMargins(0, utils.FixDP(2), 0, utils.FixDP(2));
        tabsScrollView.setLayoutParams(tabsScrollParams);
        tabsScrollView.setHorizontalScrollBarEnabled(false);
        tabsScrollView.setPadding(utils.FixDP(4), utils.FixDP(2), utils.FixDP(4), utils.FixDP(2));
        tabsScrollView.setBackgroundColor(0x00000000); // Transparent background to show borders clearly

        tabsContainer = new LinearLayout(context);
        tabsContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        tabsContainer.setOrientation(LinearLayout.HORIZONTAL);
        tabsContainer.setPadding(0, 0, 0, 0);
        tabsContainer.setGravity(Gravity.CENTER_VERTICAL); // Center vertically
        tabsContainer.setBackgroundColor(0x00000000); // Transparent background

        tabsScrollView.addView(tabsContainer);
        // Single-column menu like reference: hide tabs bar completely.
        tabsScrollView.setVisibility(View.GONE);

        // Center section where features will be displayed
        final LinearLayout container_center = new LinearLayout(context);
        LinearLayout.LayoutParams centerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                utils.FixDP(200)
        );
        container_center.setLayoutParams(centerParams);
        container_center.setMinimumHeight(utils.FixDP(200));
        container_center.setGravity(Gravity.CENTER);
        container_center.setOrientation(LinearLayout.VERTICAL);

        // Scroll view for features
        scrollView_center = new ScrollView(context);
        scrollView_center.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        scrollView_center.setPadding(0, 0, 0, 0);

        // Container for all feature tabs
        featuresScrollContainer = new LinearLayout(context);
        featuresScrollContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        featuresScrollContainer.setOrientation(LinearLayout.VERTICAL);

        scrollView_center.addView(featuresScrollContainer);

        // Loading spinner - TS CHEATS accent color
        final ProgressBar progressBar = new ProgressBar(context);
        progressBar.setLayoutParams(new LinearLayout.LayoutParams(
                utils.FixDP(48),
                utils.FixDP(48)));
        progressBar.getIndeterminateDrawable().setColorFilter(PrimaryColor, PorterDuff.Mode.SRC_IN);

        // Bottom section with inject/close button
        LinearLayout container_bottom = new LinearLayout(context);
        LinearLayout.LayoutParams bottomLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bottomLp.bottomMargin = 0;
        container_bottom.setLayoutParams(bottomLp);
        container_bottom.setMinimumHeight(utils.FixDP(44));
        container_bottom.setPadding(
                utils.FixDP(6),
                utils.FixDP(4),
                utils.FixDP(6),
                utils.FixDP(4)
        );
        container_bottom.setOrientation(LinearLayout.VERTICAL);
        container_bottom.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

        // Bottom button - TS CHEATS: solid yellow/orange CLOSE
        GradientDrawable gradientDrawable_inject_close = new GradientDrawable();
        gradientDrawable_inject_close.setColor(PrimaryColor);
        gradientDrawable_inject_close.setCornerRadius(utils.FixDP(4));
        gradientDrawable_inject_close.setStroke(utils.FixDP(1), AccentBorderColor);

        final Button inject_close = new Button(context);
        LinearLayout.LayoutParams injectCloseLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                utils.FixDP(28)
        );
        injectCloseLp.gravity = Gravity.CENTER_HORIZONTAL;
        inject_close.setLayoutParams(injectCloseLp);
        inject_close.setPadding(utils.FixDP(8), utils.FixDP(6), utils.FixDP(8), utils.FixDP(6));
        inject_close.setText("INJECT");
        inject_close.setTextSize(9);
        inject_close.setTypeface(getMenuTypeface(Typeface.DEFAULT_BOLD));
        inject_close.setTextColor(0xFF1A1A1A);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            android.graphics.drawable.RippleDrawable rippleDrawable = new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(0x40FFFFFF),
                    gradientDrawable_inject_close,
                    null);
            inject_close.setBackground(rippleDrawable);
        } else {
            inject_close.setBackground(gradientDrawable_inject_close);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            inject_close.setLetterSpacing(0.04f);
            inject_close.setElevation(utils.FixDP(3));
        }
        // Menu.java ke andar inject_close wala part aise update karein:

        inject_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (buttonClick == 0) {
                    animatePress(inject_close);
                    // Loading start
                    progressBar.setVisibility(View.VISIBLE);

                    // Injection Process
                    boolean success = false;
                    if (injectType == 0) {
                        success = InjectX32("libamith1.so");
                    } else {
                        success = InjectX86("libamith1.so");
                    }

                    if (success) {
                        String u = Login.getStoredUsername();
                        String p = Login.getStoredPassword();
                        if (u == null) u = "";
                        if (p == null) p = "";
                        if (!nativeVerifyCredentials(context, u, p)) {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(context, "Credential verification failed", Toast.LENGTH_LONG).show();
                            return;
                        }
                        // 1. Native initialization call
                        Init(context);

                        if (featuresScrollContainer != null && featuresScrollContainer.getChildCount() == 0) {
                            addCategory("Aim Hacks");
                        }
                        // 2. Native se tabs/functions load karna
                        Functions();

                        // 3. UI ko Refresh karna (YAHAN FIX HAI)
                        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                            progressBar.setVisibility(View.GONE);
                            inject_close.setText("CLOSE");

                            // Center container ko clear karke features dikhana
                            container_center.removeAllViews();
                            container_center.addView(scrollView_center);

                            buttonClick = 1; // Injection done
                            if (menuInstance != null && keybindEnabled)
                                menuInstance.enableHotkeys();

                            Toast.makeText(context, "Menu Loaded Successfully!", Toast.LENGTH_SHORT).show();
                        }, 100);

                    } else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(context, "Injection Failed!", Toast.LENGTH_LONG).show();
                    }
                } else {
                    // Agar pehle se injected hai toh menu minimize karein
                    hideMenuAnimated();
                    if (menuInstance != null && !keybindEnabled) {
                        menuInstance.disableHotkeys();
                    }
                }
            }
        });

        // Add all views to their respective containers
        frameLayout.addView(container);
        container.addView(icon_cheat);
        container.addView(container_menu);

        container_menu.addView(menuContent);
        menuContent.addView(container_top);
        menuContent.addView(tabsScrollView);
        menuContent.addView(container_center);
        container_center.addView(progressBar);
        menuContent.addView(container_bottom);
        container_bottom.addView(inject_close);
    }

    // Create System Window
    public void onCreateSystemWindow() {
        int LAYOUT_FLAG;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE;
        }

        frameLayout = new FrameLayout(context);
        frameLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        frameLayout.setOnTouchListener(onTouchListener());
        frameLayout.setAlpha(0.95f);

        windowManagerParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                LAYOUT_FLAG,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_OVERSCAN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM
                        | WindowManager.LayoutParams.FLAG_SPLIT_TOUCH,
                PixelFormat.TRANSPARENT);
        windowManagerParams.gravity = Gravity.TOP | Gravity.LEFT;
        windowManagerParams.x = 50;// 50
        windowManagerParams.y = 100;// 100

        windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DrawCanvas();
        windowManager.addView(frameLayout, windowManagerParams);
    }

    private void enableHotkeys() {
        if (windowManagerParams == null || frameLayout == null)
            return;
        createKeybindOverlay();
        windowManagerParams.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        windowManager.updateViewLayout(frameLayout, windowManagerParams);
        frameLayout.setFocusable(true);
        frameLayout.setFocusableInTouchMode(true);
        frameLayout.requestFocus();
        frameLayout.post(new Runnable() {
            @Override
            public void run() {
                if (frameLayout != null)
                    frameLayout.requestFocus();
            }
        });
        frameLayout.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != KeyEvent.ACTION_DOWN)
                    return false;

                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    if (keybindDialogShowing && pendingKeybindId != null) {
                        int cancelledId = pendingKeybindId;
                        pendingKeybindId = null;
                        keybindDialogShowing = false;
                        TextView tv = idToKeybindTv.get(cancelledId);
                        if (tv != null) {
                            int k = getKeybindForId(cancelledId);
                            tv.setText(k != -1 ? keyCodeToLabel(k) : "None");
                        }
                        Toast.makeText(context, "Key selection cancelled", Toast.LENGTH_SHORT).show();
                        if (!keybindEnabled) {
                            disableHotkeys();
                        }
                        return true;
                    }
                    // Handle BACK button to minimize menu
                    if (container_menu != null && icon_cheat != null && container_menu.getVisibility() == View.VISIBLE) {
                        hideMenuAnimated();
                        if (!keybindEnabled) {
                            disableHotkeys();
                        }
                        return true;
                    }
                    // If menu is closed, we still return false to try and pass it down
                }

                if (keybindDialogShowing && pendingKeybindId != null) {
                    int targetId = pendingKeybindId;
                    pendingKeybindId = null;
                    keybindDialogShowing = false;
                    setKeybindForId(targetId, keyCode);
                    Toast.makeText(context, "Key set: " + keyCodeToLabel(keyCode), Toast.LENGTH_SHORT).show();
                    if (!keybindEnabled) {
                        disableHotkeys();
                    }
                    return true;
                }
                if (keybindDialogShowing)
                    return false;
                if (!keybindEnabled)
                    return false;
                Map<Integer, Integer> keyCodeToId = new HashMap<>();
                for (Map.Entry<Integer, Integer> e : idToKeyCode.entrySet())
                    keyCodeToId.put(e.getValue(), e.getKey());
                Integer id = keyCodeToId.get(keyCode);
                if (id == null)
                    return false;
                CheckBox sw = idToBindSwitch.get(id);
                if (sw != null) {
                    boolean newState = !sw.isChecked();
                    sw.setChecked(newState);
                    // Instant overlay refresh on hotkey toggle (no 1s wait)
                    if (menuInstance != null) {
                        menuInstance.updateKeybindOverlay();
                    }
                }
                return true;
            }
        });
        updateKeybindOverlay();
    }

    private void createKeybindOverlay() {
        if (keybindOverlay != null)
            return;
        int LAYOUT_FLAG = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        keybindOverlay = new LinearLayout(context);
        keybindOverlay.setOrientation(LinearLayout.VERTICAL);
        keybindOverlay.setPadding(utils.FixDP(8), utils.FixDP(6), utils.FixDP(8), utils.FixDP(6));
        keybindOverlay.setMinimumWidth(utils.FixDP(130));
        GradientDrawable keybindBg = new GradientDrawable();
        keybindBg.setCornerRadius(utils.FixDP(6));
        keybindBg.setColor(MenuBgColor);
        keybindBg.setStroke(utils.FixDP(1), PrimaryColor);
        keybindOverlay.setBackground(keybindBg);

        TextView title = new TextView(context);
        title.setText("KEYBIND STATUS");
        title.setTextSize(9);
        title.setTextColor(0xFFFFFFFF);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setPadding(0, 0, 0, utils.FixDP(4));
        keybindOverlay.addView(title);

        keybindList = new LinearLayout(context);
        keybindList.setOrientation(LinearLayout.VERTICAL);
        keybindOverlay.addView(keybindList);

        keybindOverlayParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                LAYOUT_FLAG,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSPARENT);
        keybindOverlayParams.gravity = Gravity.TOP | Gravity.LEFT;
        keybindOverlayParams.x = utils.FixDP(8);
        keybindOverlayParams.y = utils.FixDP(12);

        keybindOverlay.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private int startParamsX, startParamsY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = (int) event.getRawX();
                        startY = (int) event.getRawY();
                        startParamsX = keybindOverlayParams.x;
                        startParamsY = keybindOverlayParams.y;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        keybindOverlayParams.x = startParamsX + (int) event.getRawX() - startX;
                        keybindOverlayParams.y = startParamsY + (int) event.getRawY() - startY;
                        windowManager.updateViewLayout(keybindOverlay, keybindOverlayParams);
                        return true;
                    default:
                        return false;
                }
            }
        });
        windowManager.addView(keybindOverlay, keybindOverlayParams);
        updateKeybindOverlay();
    }

    public void updateKeybindOverlay() {
        if (keybindOverlay == null) {
            if ((showKeybindStatus || showMatchTimer) && menuInstance != null)
                createKeybindOverlay();
            return;
        }
        if (keybindList == null)
            return;
        keybindList.removeAllViews();
        if (!showKeybindStatus && !showMatchTimer) {
            keybindOverlay.setVisibility(View.GONE);
            stopKeybindOverlayRefresh();
            return;
        }

        if (showMatchTimer) {
            int[] timerStatus = null;
            try {
                timerStatus = getMatchTimerStatus();
            } catch (Throwable ignored) {
            }
            int ma = (timerStatus != null && timerStatus.length >= 2) ? timerStatus[0] : 0;
            int rem = (timerStatus != null && timerStatus.length >= 2) ? timerStatus[1] : -1;
            String timerText;
            int timerColor = Color.WHITE;
            if (ma != 1) {
                timerText = "Timer: Not in match";
            } else if (rem <= 0) {
                timerText = "Timer: Finish match";
                timerColor = 0xFFA855F7;
            } else {
                int mm = rem / 60, ss = rem % 60;
                timerText = "Timer: " + String.format("%02d:%02d", mm, ss);
                if (rem > 120)
                    timerColor = 0xFF00FF00;
                else if (rem > 60)
                    timerColor = 0xFFFFFF00;
                else
                    timerColor = 0xFFFF9800;
            }
            TextView timerRow = new TextView(context);
            timerRow.setTextSize(8);
            timerRow.setPadding(0, 0, 0, utils.FixDP(4));
            timerRow.setTextColor(timerColor);
            timerRow.setTypeface(Typeface.DEFAULT);
            timerRow.setText(timerText);
            keybindList.addView(timerRow);
        }

        if (showKeybindStatus) {
            for (Map.Entry<Integer, CheckBox> e : new HashMap<>(idToBindSwitch).entrySet()) {
                int id = e.getKey();
                CheckBox sw = e.getValue();
                if (sw == null || !sw.isChecked())
                    continue;
                Integer keyCode = idToKeyCode.get(id);
                if (keyCode == null || keyCode == -1)
                    continue;
                String name = idToName.get(id);
                if (name == null)
                    name = "ID " + id;
                String keyLabel = keyCodeToLabel(keyCode);

                TextView row = new TextView(context);
                row.setTextSize(8);
                row.setPadding(0, utils.FixDP(1), 0, utils.FixDP(1));
                row.setTextColor(Color.WHITE);

                String statusSign = "● ON  ";
                String line = statusSign + name + "  [" + keyLabel + "]";
                SpannableString ss = new SpannableString(line);
                ss.setSpan(new ForegroundColorSpan(0xFF00FF00), 0, statusSign.length(),
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                ss.setSpan(new ForegroundColorSpan(Color.WHITE), statusSign.length(), line.length(),
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                row.setText(ss);
                keybindList.addView(row);
            }
        }
        keybindOverlay.setVisibility(View.VISIBLE);
        if (keybindOverlayRefreshRunnable == null)
            startKeybindOverlayRefresh();
    }

    private void startKeybindOverlayRefresh() {
        if (keybindOverlayRefreshRunnable != null)
            return;
        keybindOverlayRefreshRunnable = new Runnable() {
            @Override
            public void run() {
                if ((!showKeybindStatus && !showMatchTimer) || keybindOverlay == null
                        || keybindOverlay.getVisibility() != View.VISIBLE) {
                    keybindOverlayRefreshRunnable = null;
                    return;
                }
                updateKeybindOverlay();
                keybindOverlayHandler.postDelayed(this, 1000);
            }
        };
        keybindOverlayHandler.postDelayed(keybindOverlayRefreshRunnable, 1000);
    }

    private void stopKeybindOverlayRefresh() {
        if (keybindOverlayRefreshRunnable != null) {
            keybindOverlayHandler.removeCallbacks(keybindOverlayRefreshRunnable);
            keybindOverlayRefreshRunnable = null;
        }
    }

    private void disableHotkeys() {
        if (windowManagerParams == null || frameLayout == null)
            return;
        frameLayout.setOnKeyListener(null);
        frameLayout.setFocusable(false);
        frameLayout.setFocusableInTouchMode(false);
        windowManagerParams.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        windowManager.updateViewLayout(frameLayout, windowManagerParams);
    }

    /**
     * F1/F2 etc keys ke liye focus ensure karo - keybind set karte waqt call karo
     */
    public void requestKeybindFocus() {
        if (frameLayout == null)
            return;
        frameLayout.requestFocus();
        frameLayout.post(new Runnable() {
            @Override
            public void run() {
                if (frameLayout != null) {
                    frameLayout.requestFocus();
                    frameLayout.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (frameLayout != null)
                                frameLayout.requestFocus();
                        }
                    }, 150);
                }
            }
        });
    }

    // OnTouchListener for menu
    private View.OnTouchListener onTouchListener() {
        return new View.OnTouchListener() {
            private static final int TOUCH_MOVE_THRESHOLD = 8;
            private int x;
            private int y;
            private int initialX;
            private int initialY;
            private boolean isMoving = false;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        x = (int) event.getRawX();
                        y = (int) event.getRawY();
                        initialX = x;
                        initialY = y;
                        isMoving = false;
                        frameLayout.setAlpha(0.8f);
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        int nowX = (int) event.getRawX();
                        int nowY = (int) event.getRawY();

                        int totalMoveX = Math.abs(nowX - initialX);
                        int totalMoveY = Math.abs(nowY - initialY);

                        if (!isMoving && (totalMoveX > TOUCH_MOVE_THRESHOLD || totalMoveY > TOUCH_MOVE_THRESHOLD)) {
                            isMoving = true;
                        }

                        if (isMoving) {
                            int movedX = nowX - x;
                            int movedY = nowY - y;
                            x = nowX;
                            y = nowY;
                            windowManagerParams.x = windowManagerParams.x + movedX;
                            windowManagerParams.y = windowManagerParams.y + movedY;
                            windowManager.updateViewLayout(frameLayout, windowManagerParams);
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (!isMoving) {
                            v.performClick();
                        }
                        frameLayout.setAlpha(0.95f);
                        return true;

                    default:
                        break;
                }
                return false;
            }
        };
    }

    // -------------------- NEW TAB METHODS --------------------

    /**
     * Create a new tab and its content container
     *
     * @param tabName name of the tab
     */
    public static void addTab(final String tabName) {
        // Single-column menu like reference: ignore tabs completely.
        if (tabBarView != null) tabBarView.setVisibility(View.GONE);
        if (currentTab == null || currentTab.isEmpty()) currentTab = tabName;
        populateTab = tabName;
    }

    /**
     * Select a tab and show its content
     *
     * @param tabName name of the tab to select
     */
    private static void selectTab(String tabName) {
        // No-op: tabs are disabled (single-column layout).
        currentTab = tabName;
    }

    /**
     * Add a category heading within the current tab (Aim Hacks, Mark Pos style -
     * image jaisa)
     */
    public static void addCategory(String name) {
        if (featuresScrollContainer == null) return;
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(0xE01A1A1A); // Premium dark background
        gradientDrawable.setCornerRadius(utils.FixDP(6));
        gradientDrawable.setStroke(utils.FixDP(1), PrimaryColor); // Premium primary color border
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                utils.FixDP(24)));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setGravity(Gravity.CENTER);
        linearLayout.setPadding(utils.FixDP(10), utils.FixDP(4), utils.FixDP(10), utils.FixDP(4));
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) linearLayout.getLayoutParams();
        params.setMargins(0, utils.FixDP(1), 0, utils.FixDP(3));
        linearLayout.setLayoutParams(params);
        TextView textView = new TextView(context);
        textView.setText(name);
        textView.setTextSize(10);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(0xFFFFFFFF);
        textView.setGravity(Gravity.CENTER);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            textView.setLetterSpacing(0.03f);
        }
        linearLayout.addView(textView);
        featuresScrollContainer.addView(linearLayout);
    }

    /**
     * Add a switch to the current tab
     */
    public static void addSwitch(String name, final int ID) {
        if (featuresScrollContainer == null) return;

        // Card background - red/black compact toggle row
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(CardBgColor);
        cardBg.setCornerRadius(0);
        cardBg.setStroke(utils.FixDP(1), CardBorderColor);

        LinearLayout card = new LinearLayout(context);
        card.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams cardParams = (LinearLayout.LayoutParams) card.getLayoutParams();
        cardParams.setMargins(0, utils.FixDP(1), 0, 0);
        card.setLayoutParams(cardParams);
        card.setBackground(cardBg);
        card.setPadding(utils.FixDP(6), utils.FixDP(2), utils.FixDP(6), utils.FixDP(2));
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        linearLayout.setPadding(0, 0, 0, 0);
        linearLayout.setOrientation(LinearLayout.HORIZONTAL);
        linearLayout.setGravity(Gravity.CENTER_VERTICAL);

        TextView textView = new TextView(context);
        textView.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1));
        textView.setGravity(Gravity.CENTER_VERTICAL);
        textView.setText(name);
        textView.setTextColor(0xFFFFFFFF);
        textView.setTextSize(8);
        textView.setTypeface(getMenuTypeface(Typeface.DEFAULT_BOLD));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            textView.setLetterSpacing(0.02f);
        }

        final TextView keybindTv = new TextView(context);
        LinearLayout.LayoutParams keybindLp = new LinearLayout.LayoutParams(utils.FixDP(52), utils.FixDP(19));
        keybindLp.setMargins(utils.FixDP(3), 0, utils.FixDP(3), 0);
        keybindTv.setLayoutParams(keybindLp);
        keybindTv.setGravity(Gravity.CENTER);
        keybindTv.setTextSize(7);
        keybindTv.setTypeface(getMenuTypeface(Typeface.DEFAULT_BOLD));
        keybindTv.setTextColor(0xFFDADADA);
        GradientDrawable keybindBtnBg = new GradientDrawable();
        keybindBtnBg.setCornerRadius(utils.FixDP(3));
        keybindBtnBg.setColor(0xFF2A2D34);
        keybindBtnBg.setStroke(utils.FixDP(1), 0xFF4A4F5A);
        keybindTv.setBackground(keybindBtnBg);

        int savedKey = getKeybindForId(ID);
        if (savedKey != -1) {
            idToKeyCode.put(ID, savedKey);
            keybindTv.setText(keyCodeToLabel(savedKey));
        } else {
            keybindTv.setText("None");
        }
        idToKeybindTv.put(ID, keybindTv);

        keybindTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                keybindTv.setText("Press");
                pendingKeybindId = ID;
                keybindDialogShowing = true;
                if (menuInstance != null) {
                    menuInstance.enableHotkeys();
                    menuInstance.requestKeybindFocus();
                }
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (pendingKeybindId != null && pendingKeybindId == ID) {
                            pendingKeybindId = null;
                            keybindDialogShowing = false;
                            TextView tv = idToKeybindTv.get(ID);
                            if (tv != null) {
                                int k = getKeybindForId(ID);
                                tv.setText(k != -1 ? keyCodeToLabel(k) : "None");
                            }
                            Toast.makeText(context, "Key selection cancelled", Toast.LENGTH_SHORT).show();
                            if (menuInstance != null && !keybindEnabled) {
                                menuInstance.disableHotkeys();
                            }
                        }
                    }
                }, 10000);
            }
        });

        keybindTv.setVisibility(
                ID != ID_TURN_ON_KEYBIND && ID != ID_SHOW_KEYBIND_STATUS && ID != ID_SHOW_MATCH_TIMER && keybindEnabled
                        ? View.VISIBLE
                        : View.GONE);
        if (ID != ID_TURN_ON_KEYBIND && ID != ID_SHOW_KEYBIND_STATUS && ID != ID_SHOW_MATCH_TIMER) {
            allKeybindButtons.add(keybindTv);
        }

        final CheckBox checkBox = new CheckBox(context);
        checkBox.setLayoutParams(new LinearLayout.LayoutParams(
                utils.FixDP(18),
                utils.FixDP(18)));
        checkBox.setButtonDrawable(android.R.color.transparent);
        updateToggleBoxAppearance(checkBox, false);
        idToBindSwitch.put(ID, checkBox);
        idToName.put(ID, name);
        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateToggleBoxAppearance(checkBox, isChecked);
            if (ID == ID_CLEAR_KEYBINDS && isChecked) {
                clearAllKeybinds();
                Toast.makeText(context, "Keybinds cleared", Toast.LENGTH_SHORT).show();
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> checkBox.setChecked(false), 300);
                return;
            }
            if (ID == ID_TURN_ON_KEYBIND) {
                keybindEnabled = isChecked;
                updateAllKeybindButtonVisibility();
                try {
                    getKeybindPrefs().edit().putBoolean(PREF_KEYBIND_ENABLED, isChecked).apply();
                } catch (Throwable ignored) {}
                if (menuInstance != null) {
                    if (isChecked) menuInstance.enableHotkeys();
                    else menuInstance.disableHotkeys();
                }
            }
            if (ID == ID_SHOW_KEYBIND_STATUS) {
                showKeybindStatus = isChecked;
                try {
                    getKeybindPrefs().edit().putBoolean(PREF_KEYBIND_STATUS, isChecked).apply();
                } catch (Throwable ignored) {}
                if (menuInstance != null) menuInstance.updateKeybindOverlay();
            }
            if (ID == ID_SHOW_MATCH_TIMER) {
                showMatchTimer = isChecked;
                // Reference behavior: this toggle also opens keybind status panel.
                showKeybindStatus = isChecked;
                try {
                    getKeybindPrefs().edit().putBoolean(PREF_KEYBIND_STATUS, isChecked).apply();
                } catch (Throwable ignored) {}
                if (menuInstance != null) menuInstance.updateKeybindOverlay();
            }
            ChangesID(ID, isChecked ? 1 : 0);
        });

        if (ID == ID_TURN_ON_KEYBIND) {
            try {
                checkBox.setChecked(false);
                keybindEnabled = false;
                getKeybindPrefs().edit().putBoolean(PREF_KEYBIND_ENABLED, false).apply();
            } catch (Throwable ignored) {
                keybindEnabled = false;
            }
        }
        if (ID == ID_SHOW_KEYBIND_STATUS) {
            try {
                boolean savedStatus = getKeybindPrefs().getBoolean(PREF_KEYBIND_STATUS, false);
                if (savedStatus != checkBox.isChecked()) checkBox.setChecked(savedStatus);
                showKeybindStatus = savedStatus;
            } catch (Throwable ignored) {
                showKeybindStatus = checkBox.isChecked();
            }
        }

        // Default OFF for Active All
        if (ID == 102) {
            checkBox.setChecked(false);
        }

        View.OnClickListener toggleOnClick = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                animatePress(card);
                checkBox.setChecked(!checkBox.isChecked());
            }
        };
        card.setOnClickListener(toggleOnClick); // Pura card par click -> toggle
        linearLayout.setOnClickListener(toggleOnClick);

        linearLayout.addView(textView);
        if (ID != ID_TURN_ON_KEYBIND && ID != ID_SHOW_KEYBIND_STATUS && ID != ID_SHOW_MATCH_TIMER) {
            linearLayout.addView(keybindTv);
        }
        linearLayout.addView(checkBox);
        card.addView(linearLayout);
        featuresScrollContainer.addView(card);
    }

    /**
     * AdiButton - card with label (left) + button (right). Same card style as
     * switch.
     */
    public static void addButton(String label, String buttonText, final int ID) {
        if (featuresScrollContainer == null) return;

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(CardBgColor);
        cardBg.setCornerRadius(0);
        cardBg.setStroke(utils.FixDP(1), CardBorderColor);

        LinearLayout card = new LinearLayout(context);
        card.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams cardParams = (LinearLayout.LayoutParams) card.getLayoutParams();
        cardParams.setMargins(0, utils.FixDP(2), 0, 0);
        card.setLayoutParams(cardParams);
        card.setBackground(cardBg);
        card.setPadding(utils.FixDP(6), utils.FixDP(5), utils.FixDP(6), utils.FixDP(5));
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout row = new LinearLayout(context);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView labelTv = new TextView(context);
        labelTv.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1));
        labelTv.setGravity(Gravity.CENTER_VERTICAL);
        labelTv.setText(label);
        labelTv.setTextColor(0xFFFFFFFF);
        labelTv.setTextSize(9);
        labelTv.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            labelTv.setLetterSpacing(0.027f);
        }

        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(PrimaryColor);
        btnBg.setCornerRadius(0);
        btnBg.setStroke(utils.FixDP(1), CardBorderColor);

        Button adiBtn = new Button(context);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                utils.FixDP(24));
        btnLp.setMargins(utils.FixDP(4), 0, 0, 0);
        adiBtn.setLayoutParams(btnLp);
        adiBtn.setMinWidth(utils.FixDP(72));
        adiBtn.setPadding(utils.FixDP(10), 0, utils.FixDP(10), 0);
        adiBtn.setText(buttonText);
        adiBtn.setTextColor(0xFFFFFFFF);
        adiBtn.setTextSize(10);
        adiBtn.setTypeface(Typeface.DEFAULT_BOLD);
        adiBtn.setBackground(btnBg);
        adiBtn.setAllCaps(false);
        adiBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ID == ID_CLEAR_KEYBINDS) {
                    clearAllKeybinds();
                    Toast.makeText(context, "Keybinds cleared", Toast.LENGTH_SHORT).show();
                } else {
                    ChangesID(ID, 0);
                }
            }
        });

        row.addView(labelTv);
        row.addView(adiBtn);
        card.addView(row);
        featuresScrollContainer.addView(card);
    }

    private static void clearAllKeybinds() {
        android.content.SharedPreferences.Editor editor = getKeybindPrefs().edit();
        for (String key : getKeybindPrefs().getAll().keySet()) {
            editor.remove(key);
        }
        editor.apply();
        idToKeyCode.clear();
        for (Map.Entry<Integer, TextView> e : idToKeybindTv.entrySet()) {
            TextView tv = e.getValue();
            if (tv != null)
                tv.setText("None");
        }
    }

    /**
     * Add a ToggleBind row: Label + Keybind button (click to set key) + Toggle
     * switch.
     * Same card style as switch. Use for Active All etc. - keybind se toggle
     * on/off.
     */
    public static void addToggleBind(String name, final int ID) {
        if (featuresScrollContainer == null) return;

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(CardBgColor);
        cardBg.setCornerRadius(0);
        cardBg.setStroke(utils.FixDP(1), CardBorderColor);

        LinearLayout card = new LinearLayout(context);
        card.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams cardParams = (LinearLayout.LayoutParams) card.getLayoutParams();
        cardParams.setMargins(0, utils.FixDP(1), 0, 0);
        card.setLayoutParams(cardParams);
        card.setBackground(cardBg);
        card.setPadding(utils.FixDP(5), utils.FixDP(2), utils.FixDP(5), utils.FixDP(2));
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout row = new LinearLayout(context);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setPadding(0, 0, 0, 0);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView labelTv = new TextView(context);
        labelTv.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1));
        labelTv.setGravity(Gravity.CENTER_VERTICAL);
        labelTv.setText(name);
        labelTv.setTextColor(0xFFFFFFFF);
        labelTv.setTextSize(7);
        labelTv.setTypeface(Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            labelTv.setLetterSpacing(0.02f);
        }

        // Keybind button - compact, shows [(None)] when no key
        GradientDrawable keybindBtnBg = new GradientDrawable();
        keybindBtnBg.setCornerRadius(utils.FixDP(3));
        keybindBtnBg.setColor(KeybindBtnBgColor);
        keybindBtnBg.setStroke(utils.FixDP(1), KeybindBtnBorderColor);

        final TextView keybindTv = new TextView(context);
        LinearLayout.LayoutParams keybindLp = new LinearLayout.LayoutParams(
                utils.FixDP(52),
                utils.FixDP(19));
        keybindLp.setMargins(utils.FixDP(3), 0, utils.FixDP(3), 0);
        keybindTv.setLayoutParams(keybindLp);
        keybindTv.setGravity(Gravity.CENTER);
        keybindTv.setTextSize(7);
        keybindTv.setTypeface(Typeface.DEFAULT_BOLD);
        keybindTv.setTextColor(0xFFDADADA);
        keybindTv.setBackground(keybindBtnBg);
        int savedKey = getKeybindForId(ID);
        if (savedKey != -1) {
            idToKeyCode.put(ID, savedKey);
            keybindTv.setText(keyCodeToLabel(savedKey));
        } else {
            keybindTv.setText("None");
        }
        idToKeybindTv.put(ID, keybindTv);
        allKeybindButtons.add(keybindTv);
        keybindTv.setVisibility(keybindEnabled ? View.VISIBLE : View.GONE);
        keybindTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                keybindTv.setText("Press");
                pendingKeybindId = ID;
                keybindDialogShowing = true;
                if (menuInstance != null) {
                    menuInstance.enableHotkeys();
                    menuInstance.requestKeybindFocus();
                }
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (pendingKeybindId != null && pendingKeybindId == ID) {
                            pendingKeybindId = null;
                            keybindDialogShowing = false;
                            TextView tv = idToKeybindTv.get(ID);
                            if (tv != null) {
                                int k = getKeybindForId(ID);
                                tv.setText(k != -1 ? keyCodeToLabel(k) : "None");
                            }
                            Toast.makeText(context, "Key selection cancelled", Toast.LENGTH_SHORT).show();
                            if (menuInstance != null && !keybindEnabled) {
                                menuInstance.disableHotkeys();
                            }
                        }
                    }
                }, 10000);
            }
        });

        final CheckBox checkBox = new CheckBox(context);
        checkBox.setLayoutParams(new LinearLayout.LayoutParams(
                utils.FixDP(18),
                utils.FixDP(18)));
        checkBox.setButtonDrawable(android.R.color.transparent);
        updateToggleBoxAppearance(checkBox, false);
        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateToggleBoxAppearance(checkBox, isChecked);
            ChangesID(ID, isChecked ? 1 : 0);
            if (menuInstance != null) menuInstance.updateKeybindOverlay();
        });
        idToBindSwitch.put(ID, checkBox);
        idToName.put(ID, name);

        View.OnClickListener toggleOnClick = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                animatePress(card);
                checkBox.setChecked(!checkBox.isChecked());
            }
        };
        card.setOnClickListener(toggleOnClick);
        row.setOnClickListener(toggleOnClick);
        labelTv.setOnClickListener(toggleOnClick);

        row.addView(labelTv);
        row.addView(keybindTv);
        row.addView(checkBox);
        card.addView(row);
        featuresScrollContainer.addView(card);
    }

    /**
     * Add a seekbar to the current tab
     */
    public static void addSeekBar(final String name, int value, int max, final String type, final int ID) {
        if (featuresScrollContainer == null) return;

        // Card background - toggle jaisa seekbar bhi card me
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(CardBgColor);
        cardBg.setCornerRadius(0);
        cardBg.setStroke(utils.FixDP(1), CardBorderColor);

        LinearLayout card = new LinearLayout(context);
        card.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams cardParams = (LinearLayout.LayoutParams) card.getLayoutParams();
        cardParams.setMargins(0, utils.FixDP(3), 0, 0);
        card.setLayoutParams(cardParams);
        card.setBackground(cardBg);
        card.setPadding(utils.FixDP(5), utils.FixDP(4), utils.FixDP(5), utils.FixDP(4));
        card.setOrientation(LinearLayout.VERTICAL);

        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        linearLayout.setPadding(0, 0, 0, 0);
        linearLayout.setOrientation(LinearLayout.VERTICAL);

        final TextView textView = new TextView(context);
        textView.setText(name.concat(": ") + value + type);
        textView.setTextSize(8);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(0xFFFFFFFF);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            textView.setLetterSpacing(0.027f); // 10% reduced (0.03 * 0.9)
        }
        if (type.equals("Color")) {
            if (value == 0) {
                textView.setText(Html.fromHtml(name + ": <font color='#ffffff'>" + "White" + "</font>"));
            } else if (value == 1) {
                textView.setText(Html.fromHtml(name + ": <font color='#00FF00'>" + "Green" + "</font>"));
            } else if (value == 2) {
                textView.setText(Html.fromHtml(name + ": <font color='#FF5722'>" + "Orange" + "</font>"));
            } else if (value == 3) {
                textView.setText(Html.fromHtml(name + ": <font color='#A855F7'>" + "Pink" + "</font>"));
            } else if (value == 4) {
                textView.setText(Html.fromHtml(name + ": <font color='#000000'>" + "Black" + "</font>"));
            } else if (value == 5) {
                textView.setText(Html.fromHtml(name + ": <font color='#FFFF00'>" + "Yellow" + "</font>"));
            } else if (value == 6) {
                textView.setText(Html.fromHtml(name + ": <font color='#00FFFF'>" + "Cyan" + "</font>"));
            } else if (value == 7) {
                textView.setText(Html.fromHtml(name + ": <font color='#FF00FF'>" + "Magenta" + "</font>"));
            } else if (value == 8) {
                textView.setText(Html.fromHtml(name + ": <font color='#808080'>" + "Gray" + "</font>"));
            } else if (value == 9) {
                textView.setText(Html.fromHtml(name + ": <font color='#A020F0'>" + "Purple" + "</font>"));
            }
        } else if (type.equals("BoxType")) {
            if (value == 0) {
                textView.setText(name.concat(": Normal"));
            } else if (value == 1) {
                textView.setText(name.concat(": 3D"));
            } else if (value == 2) {
                textView.setText(name.concat(": Corner"));
            }
        } else if (type.equals("LineType")) {
            if (value == 0) {
                textView.setText(name.concat(": Top"));
            } else if (value == 1) {
                textView.setText(name.concat(": Center"));
            } else if (value == 2) {
                textView.setText(name.concat(": Bottom"));
            }
        }

        SeekBar seekBar = new SeekBar(context);
        LinearLayout.LayoutParams seekBarParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                utils.FixDP(16));
        seekBarParams.setMargins(0, utils.FixDP(2), 0, 0);
        seekBar.setLayoutParams(seekBarParams);

        seekBar.getThumb().setColorFilter(PrimaryColor, PorterDuff.Mode.SRC_IN);
        seekBar.getProgressDrawable().setColorFilter(PrimaryColor, PorterDuff.Mode.SRC_IN);

        seekBar.setProgress(value);
        seekBar.setMax(max);
        if (type.equals("Color")) {
            seekBar.setMax(9);
        } else if (type.equals("BoxType")) {
            seekBar.setMax(2);
        } else if (type.equals("LineType")) {
            seekBar.setMax(2);
        }

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                if (type.equals("Color")) {
                    if (i == 0) {
                        textView.setText(Html.fromHtml(name + ": <font color='#ffffff'>" + "White" + "</font>"));
                    } else if (i == 1) {
                        textView.setText(Html.fromHtml(name + ": <font color='#00FF00'>" + "Green" + "</font>"));
                    } else if (i == 2) {
                        textView.setText(Html.fromHtml(name + ": <font color='#FF5722'>" + "Orange" + "</font>"));
                    } else if (i == 3) {
                        textView.setText(Html.fromHtml(name + ": <font color='#A855F7'>" + "Pink" + "</font>"));
                    } else if (i == 4) {
                        textView.setText(Html.fromHtml(name + ": <font color='#000000'>" + "Black" + "</font>"));
                    } else if (i == 5) {
                        textView.setText(Html.fromHtml(name + ": <font color='#FFFF00'>" + "Yellow" + "</font>"));
                    } else if (i == 6) {
                        textView.setText(Html.fromHtml(name + ": <font color='#00FFFF'>" + "Cyan" + "</font>"));
                    } else if (i == 7) {
                        textView.setText(Html.fromHtml(name + ": <font color='#FF00FF'>" + "Magenta" + "</font>"));
                    } else if (i == 8) {
                        textView.setText(Html.fromHtml(name + ": <font color='#808080'>" + "Gray" + "</font>"));
                    } else if (i == 9) {
                        textView.setText(Html.fromHtml(name + ": <font color='#A020F0'>" + "Purple" + "</font>"));
                    }
                } else if (type.equals("BoxType")) {
                    if (i == 0) {
                        textView.setText(name.concat(": Normal"));
                    } else if (i == 1) {
                        textView.setText(name.concat(": 3D"));
                    } else if (i == 2) {
                        textView.setText(name.concat(": Corner"));
                    }
                } else if (type.equals("LineType")) {
                    if (i == 0) {
                        textView.setText(name.concat(": Top"));
                    } else if (i == 1) {
                        textView.setText(name.concat(": Center"));
                    } else if (i == 2) {
                        textView.setText(name.concat(": Bottom"));
                    }
                } else {
                    textView.setText(name.concat(": ") + i + type);
                }

                ChangesID(ID, i);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                seekBar.setAlpha(0.8f);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                seekBar.setAlpha(1.0f);
            }
        });

        linearLayout.addView(textView);
        linearLayout.addView(seekBar);
        card.addView(linearLayout);
        featuresScrollContainer.addView(card);
    }

    // Injection methods - Based on noonroot project approach
    private boolean InjectX86(String Lib) {
        try {
            String injector = context.getApplicationInfo().nativeLibraryDir + File.separator + "libinjectEmulator.so";
            String payload_source = context.getApplicationInfo().nativeLibraryDir + File.separator + Lib;

            String injector_dest = "/data/local/tmp/libinject";
            String payload_dest = "/data/local/tmp/" + Lib;
            String payload_alias = "/data/local/tmp/libmeuovo.so";

            Shell.su("rm -f " + injector_dest).exec();
            Shell.su("rm -f " + payload_dest).exec();
            Shell.su("rm -f " + payload_alias).exec();

            Shell.Result result = Shell.su("cat " + injector + " > " + injector_dest).exec();

            Shell.su("cat " + payload_source + " > " + payload_dest).exec();
            Shell.su("cat " + payload_source + " > " + payload_alias).exec();

            Shell.su("chmod 777 " + injector_dest).exec();
            Shell.su("chmod 777 " + payload_dest).exec();
            Shell.su("chmod 777 " + payload_alias).exec();

            String injectCmd = "su -c \"/data/local/tmp/libinject -pkg " + target + " -lib " + payload_dest
                    + " -open -dl_memfd\"";

            result = Shell.su(injectCmd).exec();

            Shell.su("rm -f " + injector_dest).exec();
            Shell.su("rm -f " + payload_dest).exec();
            Shell.su("rm -f " + payload_alias).exec();

            // Removed duplicated Functions() here
            Toast.makeText(context, "Injection Successful", Toast.LENGTH_SHORT).show();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean InjectX32(String Lib) {
        try {
            String injector = context.getApplicationInfo().nativeLibraryDir + File.separator + "libinjectEmulator.so";
            String payload_source = context.getApplicationInfo().nativeLibraryDir + File.separator + Lib;

            String injector_dest = "/data/local/tmp/libinject";
            String payload_dest = "/data/local/tmp/" + Lib;
            String payload_alias = "/data/local/tmp/libmeuovo.so";
            String suPath = "/boot/android/android/system/xbin/bstk/su";

            execWithCustomSu(suPath, "rm -f " + injector_dest);
            execWithCustomSu(suPath, "rm -f " + payload_dest);
            execWithCustomSu(suPath, "rm -f " + payload_alias);

            execWithCustomSu(suPath, "cat " + injector + " > " + injector_dest);

            execWithCustomSu(suPath, "cat " + payload_source + " > " + payload_dest);
            execWithCustomSu(suPath, "cat " + payload_source + " > " + payload_alias);

            execWithCustomSu(suPath, "chmod 777 " + injector_dest);
            execWithCustomSu(suPath, "chmod 777 " + payload_dest);
            execWithCustomSu(suPath, "chmod 777 " + payload_alias);

            String injectCmd = suPath + " -c \"/data/local/tmp/libinject -pkg " + target + " -lib " + payload_dest
                    + " -open -dl_memfd\"";
            execWithCustomSu(suPath, injectCmd);

            execWithCustomSu(suPath, "rm -f " + injector_dest);
            execWithCustomSu(suPath, "rm -f " + payload_dest);
            execWithCustomSu(suPath, "rm -f " + payload_alias);

            // Removed duplicated Functions() here

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }

    public static void execWithCustomSu(String str, String str2) {
        try {
            java.io.BufferedReader bufferedReader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(new ProcessBuilder(new String[] { str, "-c", str2 })
                            .redirectErrorStream(true).start().getInputStream()));
            while (true) {
                try {
                    str = bufferedReader.readLine();
                    if (str != null) {
                        java.io.PrintStream printStream = System.out;
                        StringBuilder stringBuilder = new StringBuilder();
                        stringBuilder.append("[SU OUTPUT] ");
                        stringBuilder.append(str);
                        printStream.println(stringBuilder.toString());
                    } else {
                        bufferedReader.close();
                        return;
                    }
                } catch (Throwable th) {
                    th.addSuppressed(th);
                }
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    private void toggleSu(boolean enable) {
        String from = enable ? "/system/xbin/su" : "/system/xbin/su1";
        String to = enable ? "/system/xbin/su1" : "/system/xbin/su";

        try {
            Process process = Runtime.getRuntime().exec(enable ? "su" : "su1");
            process.getOutputStream().write(("mount -o remount,rw /system\n").getBytes());
            process.getOutputStream().write(("mv " + from + " " + to + "\n").getBytes());
            process.getOutputStream().write("exit\n".getBytes());
            process.getOutputStream().flush();
            process.waitFor();
            Toast.makeText(context, "ROOT BYPASS " + (enable ? "ENABLED" : "DISABLED"), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            // Toast.makeText(context, "Root rename failed: " + e.getMessage(),
            // Toast.LENGTH_LONG).show();
        }
    }

    private void showMenuAnimated() {
        if (container_menu == null) return;
        container_menu.setVisibility(View.VISIBLE);
        container_menu.setPivotX(container_menu.getWidth() * 0.5f);
        container_menu.setPivotY(container_menu.getHeight() * 0.5f);
        container_menu.setScaleX(0.92f);
        container_menu.setScaleY(0.92f);
        container_menu.setAlpha(0f);
        container_menu.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(MENU_ANIM_DURATION)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void hideMenuAnimated() {
        if (container_menu == null || icon_cheat == null) return;
        container_menu.animate()
                .alpha(0f)
                .scaleX(0.92f)
                .scaleY(0.92f)
                .setDuration(MENU_ANIM_DURATION - 40)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        container_menu.setVisibility(View.GONE);
                        container_menu.setAlpha(1f);
                        container_menu.setScaleX(1f);
                        container_menu.setScaleY(1f);
                        icon_cheat.setVisibility(View.VISIBLE);
                        container_menu.animate().setListener(null);
                    }
                })
                .start();
    }

    private static void animatePress(final View view) {
        if (view == null) return;
        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.97f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.97f);
        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 0.97f, 1f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 0.97f, 1f);
        AnimatorSet pressSet = new AnimatorSet();
        pressSet.play(scaleDownX).with(scaleDownY);
        AnimatorSet releaseSet = new AnimatorSet();
        releaseSet.play(scaleUpX).with(scaleUpY);
        AnimatorSet fullSet = new AnimatorSet();
        fullSet.playSequentially(pressSet, releaseSet);
        fullSet.setDuration(PRESS_ANIM_DURATION);
        fullSet.start();
    }

    private static Typeface getMenuTypeface(Typeface fallback) {
        if (context == null) return fallback;
        if (customMenuTypeface != null) return customMenuTypeface;
        for (String path : CUSTOM_FONT_ASSET_CANDIDATES) {
            try {
                customMenuTypeface = Typeface.createFromAsset(context.getAssets(), path);
                return customMenuTypeface;
            } catch (Throwable ignored) {
                // Try next candidate
            }
        }
        return fallback;
    }

    private static String getDisplayTabName(String tabName) {
        if (tabName == null) return "";
        if ("SETTING".equalsIgnoreCase(tabName)) return "BRTL";
        return tabName;
    }
}

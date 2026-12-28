package com.zayedsarker.x1;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private static final String PREFS = "x1_settings";
    private static final String KEY_PROCESSING_MODE = "processing_mode";
    private static final int BG = Color.rgb(16, 17, 20);
    private static final int SURFACE = Color.rgb(25, 27, 32);
    private static final int SELECTED = Color.rgb(37, 41, 50);
    private static final int ACCENT = Color.rgb(182, 199, 255);
    private static final int PRIMARY = Color.rgb(241, 241, 245);
    private static final int SECONDARY = Color.rgb(191, 194, 204);
    private static final int MUTED = Color.rgb(146, 150, 162);
    private static final int BORDER = Color.rgb(52, 55, 65);

    private String currentPage = "Home";
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        Window window = getWindow();
        window.setStatusBarColor(BG);
        window.setNavigationBarColor(BG);
        render();
    }

    private void render() {
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackgroundColor(BG);

        screen.addView(createHeader(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(64)));

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(12), dp(20), dp(24));
        scrollView.addView(page);
        populatePage(page);
        screen.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        screen.addView(createNavigation(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(64)));
        setContentView(screen);
    }

    private View createHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(20), 0, dp(16), 0);

        TextView brand = text("X1", 22, PRIMARY, true);
        header.addView(brand, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView status = text("OFFLINE", 11, ACCENT, true);
        status.setLetterSpacing(0.08f);
        header.addView(status);

        Button settings = button("Settings", SURFACE, PRIMARY);
        settings.setContentDescription("Open settings");
        settings.setOnClickListener(view -> {
            currentPage = "Settings";
            render();
        });
        LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
        settingsParams.setMarginStart(dp(12));
        header.addView(settings, settingsParams);
        return header;
    }

    private View createNavigation() {
        LinearLayout navigation = new LinearLayout(this);
        navigation.setGravity(Gravity.CENTER);
        navigation.setPadding(dp(8), dp(8), dp(8), dp(8));
        navigation.setBackgroundColor(SURFACE);
        addNavigationItem(navigation, "Home");
        addNavigationItem(navigation, "Files");
        addNavigationItem(navigation, "Player");
        addNavigationItem(navigation, "Memory");
        return navigation;
    }

    private void addNavigationItem(LinearLayout navigation, String label) {
        TextView item = text(label, 12, currentPage.equals(label) ? ACCENT : SECONDARY,
                currentPage.equals(label));
        item.setGravity(Gravity.CENTER);
        item.setMinHeight(dp(44));
        item.setFocusable(true);
        item.setClickable(true);
        item.setContentDescription(label + " section");
        item.setOnClickListener(view -> {
            currentPage = label;
            render();
        });
        navigation.addView(item, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1));
    }

    private void populatePage(LinearLayout page) {
        switch (currentPage) {
            case "Files":
                showPlaceholder(page, "Files",
                        "Browse and manage folders you choose. File access will be added with Android’s document picker.");
                break;
            case "Player":
                showPlaceholder(page, "Mini player",
                        "Audio and video playback will be added here. Unsupported formats can be opened in an installed app.");
                break;
            case "Memory":
                showPlaceholder(page, "Memory & history",
                        "Saved preferences, routines, and command history will be reviewable and removable here.");
                break;
            case "Settings":
                showSettings(page);
                break;
            default:
                showHome(page);
        }
    }

    private void showHome(LinearLayout page) {
        addText(page, "Your local assistant", 26, PRIMARY, true, 0, 4);
        addText(page, "Give X1 a task in your own words.", 15, SECONDARY, false, 0, 20);

        LinearLayout offlineCard = card(page);
        addText(offlineCard, "Private by design", 16, PRIMARY, true, 0, 6);
        addText(offlineCard, "This starter app has no internet permission. Assistant actions are not connected yet.",
                14, SECONDARY, false, 0, 0);

        addText(page, "Try a command", 17, PRIMARY, true, 0, 10);
        EditText command = new EditText(this);
        command.setSingleLine(false);
        command.setMinLines(2);
        command.setGravity(Gravity.TOP | Gravity.START);
        command.setTextColor(PRIMARY);
        command.setHintTextColor(MUTED);
        command.setHint("Example: Find a PDF in Downloads");
        command.setTextSize(15);
        command.setPadding(dp(14), dp(12), dp(14), dp(12));
        command.setBackground(shape(SURFACE, BORDER, 12));
        page.addView(command, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button preview = button("Preview request", SELECTED, ACCENT);
        preview.setOnClickListener(view -> {
            String request = command.getText().toString().trim();
            if (request.isEmpty()) {
                command.setError("Enter a request first");
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("Request received")
                    .setMessage("“" + request + "”\n\nTask execution is not implemented in this starter yet.")
                    .setPositiveButton("OK", null)
                    .show();
        });
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        previewParams.topMargin = dp(12);
        page.addView(preview, previewParams);

        addText(page, "Quick access", 17, PRIMARY, true, 0, 8);
        addText(page, "Use Files, Player, and Memory below to view the planned X1 sections.",
                14, SECONDARY, false, 0, 0);
    }

    private void showSettings(LinearLayout page) {
        addText(page, "Settings", 26, PRIMARY, true, 0, 4);
        addText(page, "Choose how much local processing X1 may use.", 15,
                SECONDARY, false, 0, 18);

        LinearLayout modeCard = card(page);
        addText(modeCard, "Processing mode", 17, PRIMARY, true, 0, 4);
        addText(modeCard, "All modes stay offline. Higher modes may use more memory and battery.",
                13, SECONDARY, false, 0, 10);

        RadioGroup modes = new RadioGroup(this);
        modes.setOrientation(RadioGroup.VERTICAL);
        String selectedMode = preferences.getString(KEY_PROCESSING_MODE, "Mid");
        addMode(modes, "Light", "Fast basic commands; lowest resource use.", selectedMode);
        addMode(modes, "Mid", "Balanced local processing; recommended.", selectedMode);
        addMode(modes, "Full", "Use optional processing on demand; may be slower and heavier.", selectedMode);
        modeCard.addView(modes);
        modes.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton checked = group.findViewById(checkedId);
            if (checked != null) {
                preferences.edit().putString(KEY_PROCESSING_MODE,
                        checked.getTag().toString()).apply();
            }
        });

        LinearLayout limits = card(page);
        addText(limits, "Device-aware", 16, PRIMARY, true, 0, 6);
        addText(limits, "This phone is marked low-RAM. Full mode cannot guarantee large-model or visual-understanding features. Android may pause background work.",
                14, SECONDARY, false, 0, 0);

        addText(page, "Permissions", 17, PRIMARY, true, 0, 10);
        addText(page, "X1 requests no permissions in this starter. Permissions should be requested only when the related feature is implemented and needed.",
                14, SECONDARY, false, 0, 0);
    }

    private void addMode(RadioGroup group, String name, String description, String selectedMode) {
        RadioButton option = new RadioButton(this);
        option.setId(View.generateViewId());
        option.setTag(name);
        option.setText(name + "  —  " + description);
        option.setTextColor(PRIMARY);
        option.setTextSize(14);
        option.setPadding(0, dp(6), 0, dp(6));
        option.setButtonTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        group.addView(option, new RadioGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (name.equals(selectedMode)) {
            option.setChecked(true);
        }
    }

    private void showPlaceholder(LinearLayout page, String title, String description) {
        addText(page, title, 26, PRIMARY, true, 0, 4);
        addText(page, "Designed for local use", 15, SECONDARY, false, 0, 18);
        LinearLayout content = card(page);
        addText(content, "Not available yet", 16, PRIMARY, true, 0, 6);
        addText(content, description, 14, SECONDARY, false, 0, 0);
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(shape(SURFACE, BORDER, 14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(18);
        parent.addView(card, params);
        return card;
    }

    private void addText(LinearLayout parent, String value, int size, int color,
                         boolean bold, int topMargin, int bottomMargin) {
        TextView label = text(value, size, color, bold);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topMargin);
        params.bottomMargin = dp(bottomMargin);
        parent.addView(label, params);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        if (bold) {
            label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return label;
    }

    private Button button(String label, int background, int foreground) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(14);
        button.setTextColor(foreground);
        button.setAllCaps(false);
        button.setBackground(shape(background, BORDER, 12));
        return button;
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        if (stroke != Color.TRANSPARENT) {
            drawable.setStroke(dp(1), stroke);
        }
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

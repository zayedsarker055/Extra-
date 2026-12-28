package com.zayedsarker.x1;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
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

import com.zayedsarker.x1.command.LocalCommandRouter;
import com.zayedsarker.x1.command.SafeCalculator;
import com.zayedsarker.x1.files.FileActions;
import com.zayedsarker.x1.files.TreeFileStore;
import com.zayedsarker.x1.media.MiniPlayerActivity;
import com.zayedsarker.x1.memory.LocalMemoryStore;
import com.zayedsarker.x1.memory.MemoryEntry;
import com.zayedsarker.x1.settings.ProcessingMode;

import java.io.IOException;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final String PREFS = "x1_settings";
    private static final String KEY_PROCESSING_MODE = "processing_mode";
    private static final String KEY_SELECTED_FOLDER = "selected_folder_uri";
    private static final int REQUEST_OPEN_FILE = 1;
    private static final int REQUEST_PLAY_MEDIA = 2;
    private static final int REQUEST_SELECT_FOLDER = 3;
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
    private LocalMemoryStore memoryStore;
    private final LocalCommandRouter commandRouter = new LocalCommandRouter();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        memoryStore = new LocalMemoryStore(
                getSharedPreferences("x1_private_memory", MODE_PRIVATE));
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
                showFiles(page);
                break;
            case "Player":
                showPlayer(page);
                break;
            case "Memory":
                showMemory(page);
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
        addText(offlineCard, "Command processing and saved memory stay on this device. No internet permission is requested.",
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
            runCommand(request);
        });
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        previewParams.topMargin = dp(12);
        page.addView(preview, previewParams);

        addText(page, "Quick access", 17, PRIMARY, true, 0, 8);
        addText(page, "Manage user-selected files, play local media, or edit saved memory from the navigation bar.",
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
        ProcessingMode selectedMode = ProcessingMode.fromPreference(
                preferences.getString(KEY_PROCESSING_MODE, ProcessingMode.MID.getPreferenceValue()));
        for (ProcessingMode mode : ProcessingMode.values()) {
            addMode(modes, mode, selectedMode);
        }
        addText(modeCard, "The selected mode is saved locally. Advanced model processing is not integrated yet.",
                12, MUTED, false, 8, 0);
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

        addText(page, "Privacy & access", 17, PRIMARY, true, 0, 10);
        addText(page, "Files are accessed only after you choose them with Android’s file picker. Saved memory stays in X1’s private app storage.",
                14, SECONDARY, false, 0, 0);
    }

    private void showFiles(LinearLayout page) {
        addText(page, "Files", 26, PRIMARY, true, 0, 4);
        addText(page, "Use Android’s picker to grant access only to files or folders you choose.",
                14, SECONDARY, false, 0, 16);

        Button openFile = button("Open a file in another app", SELECTED, ACCENT);
        openFile.setOnClickListener(view -> startFilePicker(REQUEST_OPEN_FILE));
        page.addView(openFile, fullWidthButtonParams());

        Button playMedia = button("Play audio or video here", SURFACE, PRIMARY);
        playMedia.setOnClickListener(view -> startFilePicker(REQUEST_PLAY_MEDIA));
        page.addView(playMedia, fullWidthButtonParams());

        LinearLayout folderCard = card(page);
        addText(folderCard, "Create in a chosen folder", 17, PRIMARY, true, 0, 8);
        String selectedFolder = preferences.getString(KEY_SELECTED_FOLDER, null);
        addText(folderCard, selectedFolder == null
                        ? "Choose a folder to enable local file and folder creation."
                        : "A storage folder is selected. You can change it at any time.",
                13, SECONDARY, false, 0, 10);
        Button chooseFolder = button("Choose storage folder", SURFACE, PRIMARY);
        chooseFolder.setOnClickListener(view -> {
            try {
                startActivityForResult(FileActions.chooseFolder(), REQUEST_SELECT_FOLDER);
            } catch (ActivityNotFoundException exception) {
                showMessage("Folder access unavailable",
                        "This device does not provide Android’s folder picker.");
            }
        });
        folderCard.addView(chooseFolder, fullWidthButtonParams());

        EditText name = new EditText(this);
        name.setSingleLine(true);
        name.setTextColor(PRIMARY);
        name.setHintTextColor(MUTED);
        name.setHint("New file or folder name");
        name.setTextSize(14);
        name.setPadding(dp(12), dp(10), dp(12), dp(10));
        name.setBackground(shape(BG, BORDER, 10));
        LinearLayout.LayoutParams nameParams = fullWidthButtonParams();
        nameParams.topMargin = dp(12);
        folderCard.addView(name, nameParams);

        EditText contents = new EditText(this);
        contents.setMinLines(2);
        contents.setGravity(Gravity.TOP | Gravity.START);
        contents.setTextColor(PRIMARY);
        contents.setHintTextColor(MUTED);
        contents.setHint("Text file contents");
        contents.setTextSize(14);
        contents.setPadding(dp(12), dp(10), dp(12), dp(10));
        contents.setBackground(shape(BG, BORDER, 10));
        LinearLayout.LayoutParams contentsParams = fullWidthButtonParams();
        contentsParams.topMargin = dp(8);
        folderCard.addView(contents, contentsParams);

        Button createFile = button("Create text file", SELECTED, ACCENT);
        createFile.setOnClickListener(view -> createTextFile(name.getText().toString(),
                contents.getText().toString()));
        LinearLayout.LayoutParams createFileParams = fullWidthButtonParams();
        createFileParams.topMargin = dp(8);
        folderCard.addView(createFile, createFileParams);

        Button createFolder = button("Create folder", SURFACE, PRIMARY);
        createFolder.setOnClickListener(view -> createFolder(name.getText().toString()));
        LinearLayout.LayoutParams createFolderParams = fullWidthButtonParams();
        createFolderParams.topMargin = dp(8);
        folderCard.addView(createFolder, createFolderParams);
    }

    private void showPlayer(LinearLayout page) {
        addText(page, "Mini player", 26, PRIMARY, true, 0, 4);
        addText(page, "Play a local audio or video file. Supported formats depend on the device codecs.",
                14, SECONDARY, false, 0, 16);
        Button chooseMedia = button("Choose media", SELECTED, ACCENT);
        chooseMedia.setOnClickListener(view -> startFilePicker(REQUEST_PLAY_MEDIA));
        page.addView(chooseMedia, fullWidthButtonParams());
        addText(page, "Video opens with Android playback controls. Audio uses X1’s basic play/pause screen.",
                13, MUTED, false, 12, 0);
    }

    private void showMemory(LinearLayout page) {
        addText(page, "Memory", 26, PRIMARY, true, 0, 4);
        addText(page, "Save local notes for X1. Review, edit, or delete them whenever you want.",
                14, SECONDARY, false, 0, 16);

        EditText memoryInput = new EditText(this);
        memoryInput.setMinLines(2);
        memoryInput.setGravity(Gravity.TOP | Gravity.START);
        memoryInput.setTextColor(PRIMARY);
        memoryInput.setHintTextColor(MUTED);
        memoryInput.setHint("A preference or useful detail");
        memoryInput.setTextSize(14);
        memoryInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        memoryInput.setBackground(shape(SURFACE, BORDER, 10));
        page.addView(memoryInput, fullWidthButtonParams());

        Button save = button("Save memory", SELECTED, ACCENT);
        save.setOnClickListener(view -> {
            try {
                memoryStore.add(memoryInput.getText().toString());
                render();
            } catch (IllegalArgumentException | IllegalStateException exception) {
                showMessage("Could not save memory", exception.getMessage());
            }
        });
        LinearLayout.LayoutParams saveParams = fullWidthButtonParams();
        saveParams.topMargin = dp(8);
        page.addView(save, saveParams);

        List<MemoryEntry> entries;
        try {
            entries = memoryStore.getAll();
        } catch (IllegalStateException exception) {
            addText(page, "Could not read saved memory: " + exception.getMessage(),
                    14, SECONDARY, false, 16, 8);
            Button clearUnreadable = button("Clear unreadable memory", SURFACE, SECONDARY);
            clearUnreadable.setOnClickListener(view -> confirmClearMemory());
            page.addView(clearUnreadable, fullWidthButtonParams());
            return;
        }
        if (entries.isEmpty()) {
            addText(page, "No saved memories yet.", 14, MUTED, false, 20, 0);
            return;
        }

        addText(page, "Saved memories", 17, PRIMARY, true, 20, 8);
        for (MemoryEntry entry : entries) {
            LinearLayout item = card(page);
            addText(item, entry.getText(), 14, PRIMARY, false, 0, 10);
            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            Button edit = button("Edit", SELECTED, ACCENT);
            edit.setOnClickListener(view -> editMemory(entry));
            actions.addView(edit, new LinearLayout.LayoutParams(0, dp(44), 1));
            Button delete = button("Delete", SURFACE, SECONDARY);
            delete.setOnClickListener(view -> confirmDeleteMemory(entry));
            LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(0,
                    dp(44), 1);
            deleteParams.setMarginStart(dp(8));
            actions.addView(delete, deleteParams);
            item.addView(actions);
        }

        Button clear = button("Delete all saved memory", SURFACE, SECONDARY);
        clear.setOnClickListener(view -> confirmClearMemory());
        page.addView(clear, fullWidthButtonParams());
    }

    private void runCommand(String request) {
        LocalCommandRouter.Command command = commandRouter.route(request);
        switch (command.getAction()) {
            case CALCULATE:
                try {
                    double result = SafeCalculator.evaluate(command.getArgument());
                    showMessage("Result", formatNumber(result));
                } catch (IllegalArgumentException exception) {
                    showMessage("Cannot calculate", exception.getMessage());
                }
                break;
            case OPEN_APP:
                openApp(command.getArgument());
                break;
            case OPEN_SETTINGS:
                try {
                    startActivity(new Intent(Settings.ACTION_SETTINGS));
                } catch (ActivityNotFoundException exception) {
                    showMessage("Settings unavailable", "Android could not open system Settings.");
                }
                break;
            case PICK_FILE:
                startFilePicker(REQUEST_OPEN_FILE);
                break;
            case SHOW_DATE:
                showMessage("Today", DateFormat.getDateInstance(DateFormat.LONG).format(new Date()));
                break;
            case SHOW_TIME:
                showMessage("Current time", DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date()));
                break;
            case CLARIFY:
                showMessage("Which action do you mean?",
                        "Please name the app, file, or calculation so X1 can choose a supported action.");
                break;
            case UNSUPPORTED:
                showMessage("Action not available yet",
                        "This starter can open apps and files, show date/time, and calculate expressions. It did not perform: “"
                                + command.getArgument() + "”");
                break;
            default:
                showMessage("Unable to handle request", "Please try a simpler command.");
        }
    }

    private void openApp(String requestedName) {
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> activities = getPackageManager().queryIntentActivities(launcherIntent, 0);
        List<ResolveInfo> matches = new ArrayList<>();
        List<ResolveInfo> exactMatches = new ArrayList<>();
        String query = requestedName.toLowerCase(Locale.ROOT);
        for (ResolveInfo activity : activities) {
            CharSequence label = activity.loadLabel(getPackageManager());
            String appLabel = label == null ? "" : label.toString().toLowerCase(Locale.ROOT);
            if (appLabel.equals(query)) {
                exactMatches.add(activity);
            } else if (!appLabel.isEmpty()
                    && (appLabel.contains(query) || query.contains(appLabel))) {
                matches.add(activity);
            }
        }
        List<ResolveInfo> selectedMatches = exactMatches.isEmpty() ? matches : exactMatches;
        if (selectedMatches.size() == 1) {
            launchActivity(selectedMatches.get(0));
        } else if (selectedMatches.isEmpty()) {
            showMessage("App not found", "No installed app matched “" + requestedName + "”.");
        } else {
            String[] labels = new String[selectedMatches.size()];
            for (int index = 0; index < selectedMatches.size(); index++) {
                labels[index] = selectedMatches.get(index).loadLabel(getPackageManager()).toString();
            }
            new AlertDialog.Builder(this)
                    .setTitle("Choose an app")
                    .setItems(labels, (dialog, index) -> launchActivity(selectedMatches.get(index)))
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }

    private void launchActivity(ResolveInfo match) {
        String packageName = match.activityInfo.packageName;
        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launchIntent == null) {
            showMessage("Cannot open app", "Android did not provide a launch action for this app.");
            return;
        }
        try {
            startActivity(launchIntent);
        } catch (ActivityNotFoundException exception) {
            showMessage("Cannot open app", "The selected app is no longer available.");
        }
    }

    private void startFilePicker(int requestCode) {
        try {
            startActivityForResult(FileActions.chooseFile(), requestCode);
        } catch (ActivityNotFoundException exception) {
            showMessage("File picker unavailable",
                    "This device does not provide Android’s document picker.");
        }
    }

    private void createFolder(String name) {
        Uri folder = selectedFolder();
        if (folder == null) {
            showMessage("Choose a folder first", "Select a storage folder before creating items.");
            return;
        }
        try {
            new TreeFileStore(getContentResolver(), folder).createFolder(name);
            showMessage("Folder created", "Created “" + name.trim() + "”.");
        } catch (IOException | IllegalArgumentException | SecurityException exception) {
            showMessage("Could not create folder", exception.getMessage());
        }
    }

    private void createTextFile(String name, String contents) {
        Uri folder = selectedFolder();
        if (folder == null) {
            showMessage("Choose a folder first", "Select a storage folder before creating items.");
            return;
        }
        try {
            new TreeFileStore(getContentResolver(), folder).createTextFile(name, contents);
            showMessage("File created", "Created “" + name.trim() + "”.");
        } catch (IOException | IllegalArgumentException | SecurityException exception) {
            showMessage("Could not create file", exception.getMessage());
        }
    }

    private Uri selectedFolder() {
        String value = preferences.getString(KEY_SELECTED_FOLDER, null);
        return value == null ? null : Uri.parse(value);
    }

    private void editMemory(MemoryEntry entry) {
        EditText input = new EditText(this);
        input.setText(entry.getText());
        input.setSelection(input.length());
        new AlertDialog.Builder(this)
                .setTitle("Edit memory")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    try {
                        memoryStore.update(entry.getId(), input.getText().toString());
                        render();
                    } catch (IllegalArgumentException | IllegalStateException exception) {
                        showMessage("Could not update memory", exception.getMessage());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteMemory(MemoryEntry entry) {
        new AlertDialog.Builder(this)
                .setTitle("Delete memory?")
                .setMessage("This removes the saved item from X1.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    try {
                        memoryStore.delete(entry.getId());
                        render();
                    } catch (IllegalArgumentException | IllegalStateException exception) {
                        showMessage("Could not delete memory", exception.getMessage());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmClearMemory() {
        new AlertDialog.Builder(this)
                .setTitle("Delete all memory?")
                .setMessage("This permanently removes all saved memory from X1.")
                .setPositiveButton("Delete all", (dialog, which) -> {
                    try {
                        memoryStore.clear();
                        render();
                    } catch (IllegalStateException exception) {
                        showMessage("Could not clear memory", exception.getMessage());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showMessage(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message == null ? "The action could not be completed." : message)
                .setPositiveButton("OK", null)
                .show();
    }

    private String formatNumber(double value) {
        if (value == Math.rint(value) && Math.abs(value) <= Long.MAX_VALUE) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }

    private LinearLayout.LayoutParams fullWidthButtonParams() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQUEST_SELECT_FOLDER) {
            int grantFlags = data.getFlags()
                    & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            if ((grantFlags & Intent.FLAG_GRANT_WRITE_URI_PERMISSION) == 0) {
                showMessage("Folder is read-only",
                        "Choose a folder that allows X1 to create files and folders.");
                return;
            }
            try {
                getContentResolver().takePersistableUriPermission(uri, grantFlags);
                preferences.edit().putString(KEY_SELECTED_FOLDER, uri.toString()).apply();
                showMessage("Folder selected", "X1 can now create items in the folder you chose.");
            } catch (SecurityException exception) {
                showMessage("Folder access not retained",
                        "Android did not grant persistent access. Choose the folder again when needed.");
            }
            return;
        }
        if (requestCode == REQUEST_PLAY_MEDIA) {
            Intent player = new Intent(this, MiniPlayerActivity.class)
                    .setData(uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(player);
        } else if (requestCode == REQUEST_OPEN_FILE) {
            String mimeType = getContentResolver().getType(uri);
            Intent open = new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, mimeType == null ? "*/*" : mimeType)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                startActivity(open);
            } catch (ActivityNotFoundException exception) {
                showMessage("No compatible app",
                        "Install or choose an app that can open this file type.");
            }
        }
    }

    private void addMode(RadioGroup group, ProcessingMode mode, ProcessingMode selectedMode) {
        RadioButton option = new RadioButton(this);
        option.setId(View.generateViewId());
        option.setTag(mode.getPreferenceValue());
        option.setText(mode.getDisplayName() + "  —  " + mode.getDescription());
        option.setTextColor(PRIMARY);
        option.setTextSize(14);
        option.setPadding(0, dp(6), 0, dp(6));
        option.setButtonTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        group.addView(option, new RadioGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (mode == selectedMode) {
            option.setChecked(true);
        }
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

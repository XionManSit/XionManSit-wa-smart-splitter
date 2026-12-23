package io.github.wasmartsplitter;

import android.app.Activity;
import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.provider.ContactsContract.CommonDataKinds.Phone;
import android.telephony.PhoneNumberUtils;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.TextView;
import org.json.JSONObject;
import java.util.UUID;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int BG = 0xff101a16;
    private static final int INK = 0xffecf5ee;
    private static final int MUTED = 0xffaec2b7;
    private static final int GREEN = 0xff07664f;
    private static final int PALE = 0xff20372b;
    private static final int MAX_SOURCE_CHARS = 60_000;
    private static final int MAX_ENCODED_MESSAGE_CHARS = 64_000;
    private static final int CONTACT_PICK = 1;
    private static final int BUSINESS = 101;
    private static final int STANDARD = 102;
    private static final String WHATSAPP = "com.whatsapp";
    private static final String WHATSAPP_BUSINESS = "com.whatsapp.w4b";
    private static final Uri DEVELOPER_CHAT = Uri.parse(OfficialIdentity.CHAT);
    private static final int[] DELAYS = {1, 2, 3, 5};

    private final Handler timer = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::render;
    private final Runnable automaticDraft = this::openScheduledDraft;
    private final Runnable floatingTick = this::renderFloating;
    private ScrollView scroll;
    private LinearLayout setup, session;
    private EditText source, phone;
    private Spinner delay;
    private ImageButton updateButton;
    private RadioGroup client;
    private CheckBox consent, autoDraft, floatingOptIn, accessibilityOptIn, autoSendOptIn;
    private ProgressBar progress;
    private TextView normalized, destination, progressText, stageText, preview;
    private Button next, retry, pause, stop, start;
    private final Runnable saveDraft = this::saveDraftSilently;
    private DraftStore store;
    private boolean restoring;
    private boolean storageError;
    private boolean draftDirty;
    private String queueId;
    private int notificationCount;
    private boolean notificationAutomatic;
    private String pauseReason;
    private boolean autoSendArmed;
    private final Runnable autoSendWatchdog = this::checkAutoSendOnResume;
    private final BroadcastReceiver autoSendResult = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            handleAutoSendResult(intent);
        }
    };

    private MessageQueue queue;
    private String digits, contactName = "";
    private boolean foreground;
    private boolean awaitingDraftReturn;
    private boolean leftForDraft;
    private boolean showWelcome;
    private DeveloperWelcome welcome;
    private SignatureGuard.Status integrity;
    private UpdateController updates;
    private FloatingControls floating;
    private long floatingHandoffUntil;
    private final BroadcastReceiver screenOff = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (!Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) return;
            floatingHandoffUntil = 0;
            cancelAutoSendPending();
            cancelUnattendedDraft();
            if (queueActive()) {
                queue.pause();
                pauseReason = getString(R.string.floating_review_required);
            }
            if (floating != null) floating.hide();
        }
    };

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        if (android.os.Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        integrity = SignatureGuard.installed(this);
        showWelcome = state == null && (!getPreferences(0).getBoolean("welcomeV12Shown", false)
                || !canUseQueue());
        buildUi();
        updates = new UpdateController(this, updateButton, integrity,
                () -> foreground && (welcome == null || !welcome.isShowing()),
                () -> queue == null || queue.isStopped()
                        || queue.stage(SystemClock.elapsedRealtime()) == MessageQueue.Stage.DONE,
                this::saveDraftNow);
        store = new DraftStore(this);
        restoreDraft();
        IntentFilter off = new IntentFilter(Intent.ACTION_SCREEN_OFF);
        if (android.os.Build.VERSION.SDK_INT >= 33) registerReceiver(screenOff, off, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(screenOff, off);
        registerAutoSendReceiver();
        render();
    }

    @android.annotation.SuppressLint("UnspecifiedRegisterReceiverFlag")
    private void registerAutoSendReceiver() {
        IntentFilter auto = new IntentFilter(AutoSendPolicy.ACTION_RESULT);
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            registerReceiver(autoSendResult, auto, Context.RECEIVER_NOT_EXPORTED);
        } else {
            // The flags overload is unavailable before Android 13; package-scoped broadcasts remain internal.
            registerReceiver(autoSendResult, auto);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        saveDraftSilently();
        super.onSaveInstanceState(state);
    }

    private void restoreDraft() {
        restoring = true;
        try {
            JSONObject saved = store.read();
            if (saved == null) return;
            source.setText(saved.getString("source"));
            phone.setText(saved.getString("phone"));
            client.check(saved.optBoolean("business") ? BUSINESS : STANDARD);
            int selected = saved.optInt("delay", 1);
            if (selected < 0 || selected >= DELAYS.length) throw new IllegalArgumentException();
            delay.setSelection(selected);
            contactName = saved.optString("contact");
            autoDraft.setChecked(saved.optBoolean("autoDraft"));
            if (saved.has("queueId")) {
                queueId = UUID.fromString(saved.getString("queueId")).toString();
                digits = PhoneNumber.internationalDigits(phone.getText().toString());
                if (digits == null) throw new IllegalArgumentException();
                queue = new MessageQueue(MessageQueue.split(source.getText()), DELAYS[selected],
                        saved.getInt("confirmed"), saved.getBoolean("hasDraft"), true,
                        SystemClock.elapsedRealtime() + DELAYS[selected] * 1000L);
                if (queue.hasDraft() && !itemId().equals(saved.optString("pendingItem", itemId()))) {
                    throw new IllegalArgumentException();
                }
                if (saved.optBoolean("stopped")) queue.stop();
                if (queue.hasDraft() && !queue.isStopped()) {
                    pauseReason = getString(R.string.draft_status_unknown);
                }
            }
        } catch (Exception error) {
            storageError = true;
            queue = null;
        } finally {
            restoring = false;
            updateSetup();
        }
    }

    private boolean saveDraftNow() {
        timer.removeCallbacks(saveDraft);
        if (store == null || restoring || storageError || source.length() > MAX_SOURCE_CHARS) return false;
        try {
            JSONObject snapshot = new JSONObject();
            snapshot.put("source", source.getText().toString());
            snapshot.put("phone", phone.getText().toString());
            snapshot.put("contact", contactName);
            snapshot.put("business", isBusiness());
            snapshot.put("autoDraft", autoDraft.isChecked());
            snapshot.put("delay", delay.getSelectedItemPosition());
            if (queue != null) {
                snapshot.put("queueId", queueId);
                snapshot.put("confirmed", queue.confirmed());
                snapshot.put("hasDraft", queue.hasDraft());
                snapshot.put("stopped", queue.isStopped());
                if (queue.hasDraft()) snapshot.put("pendingItem", itemId());
            }
            store.write(snapshot);
            draftDirty = false;
            return true;
        } catch (Exception error) {
            storageError = true;
            if (queue != null) queue.pause();
            return false;
        }
    }

    private void saveDraftSilently() {
        if (!saveDraftNow() && storageError && foreground) render();
    }

    private String itemId() { return queueId + "/" + queue.confirmed(); }

    private void draftChanged() {
        if (!restoring && queue == null) {
            timer.removeCallbacks(saveDraft);
            draftDirty = true;
            timer.postDelayed(saveDraft, 500);
        }
        updateSetup();
    }

    private void deleteLocalDraft() {
        timer.removeCallbacks(saveDraft);
        cancelAutoSendPending();
        store.delete();
        draftDirty = false;
        restoring = true;
        storageError = false;
        queueId = null;
        source.setText("");
        phone.setText("");
        client.check(STANDARD);
        delay.setSelection(1);
        autoDraft.setChecked(false);
        consent.setChecked(false);
        contactName = "";
        restoring = false;
        updateSetup();
    }

    @Override
    protected void onResume() {
        super.onResume();
        foreground = true;
        floatingHandoffUntil = 0;
        updateFloatingPermissionLabel();
        updateAccessibilityLabel();
        updateAutoSendLabel();
        if (hasWindowFocus()) clearDraftHandoff();
        render();
        if (autoSendArmed) timer.postDelayed(autoSendWatchdog, 750);
        if (showWelcome) {
            showWelcome = false;
            if (canUseQueue()) {
                getPreferences(0).edit().putBoolean("welcomeV12Shown", true).apply();
                welcome = new DeveloperWelcome(this, () -> {
                    if (foreground && !isDestroyed()) updates.resume();
                });
                welcome.show();
            } else {
                showSecurityGuard();
            }
        }
        updates.resume();
    }

    @Override
    protected void onStop() {
        if (welcome != null) {
            welcome.dismissImmediately();
            welcome = null;
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (autoSendArmed) XmsAccessibilityService.cancelAutoSend();
        autoSendArmed = false;
        timer.removeCallbacksAndMessages(null);
        if (floating != null) floating.hide();
        unregisterReceiver(screenOff);
        unregisterReceiver(autoSendResult);
        updates.destroy();
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        foreground = false;
        timer.removeCallbacks(tick);
        timer.removeCallbacks(autoSendWatchdog);
        cancelUnattendedDraft();
        boolean autoHandoff = awaitingDraftReturn && autoSendArmed;
        if (queueActive() && !autoHandoff) {
            queue.pause();
            pauseReason = getString(R.string.floating_review_required);
        }
        renderFloating();
        if (queue == null && draftDirty) saveDraftSilently();
        super.onPause();
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused) {
            cancelUnattendedDraft();
            renderFloating();
        } else if (foreground) {
            clearDraftHandoff();
            render();
        }
    }

    private void cancelUnattendedDraft() {
        timer.removeCallbacks(automaticDraft);
        if (awaitingDraftReturn) leftForDraft = true;
        if (queue != null) queue.cancelAutomaticDraft();
    }

    private void clearDraftHandoff() {
        if (leftForDraft) {
            awaitingDraftReturn = false;
            leftForDraft = false;
        }
    }

    private void buildUi() {
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        LinearLayout page = column();
        page.setPadding(dp(20), dp(22), dp(20), dp(24));
        FrameLayout frame = new FrameLayout(this);
        int width = getResources().getConfiguration().screenWidthDp >= 700 ? dp(640) : -1;
        frame.addView(page, new FrameLayout.LayoutParams(width, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        scroll.addView(frame);
        setContentView(scroll);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            }
            return insets;
        });

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView appIcon = new ImageView(this);
        appIcon.setImageResource(R.drawable.ic_launcher);
        appIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        header.addView(appIcon, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout heading = column();
        heading.setPadding(dp(9), 0, 0, 0);
        header.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        add(heading, label(getString(R.string.app_name), 25, INK, true), 0);
        add(heading, label(getString(R.string.tagline), 13, MUTED, false), 3);
        TextView version = label(getString(R.string.version_badge), 12, MUTED, true);
        header.addView(version);
        updateButton = iconButton(R.drawable.ic_download, R.string.check_update);
        updateButton.setImageTintList(ColorStateList.valueOf(MUTED));
        updateButton.setOnClickListener(v -> updates.onClick());
        header.addView(updateButton, new LinearLayout.LayoutParams(dp(48), dp(48)));
        add(page, header, 0);
        setup = column();
        add(page, setup, 18);

        LinearLayout recipient = card(setup, getString(R.string.recipient_heading), 0);
        client = new RadioGroup(this);
        client.setOrientation(RadioGroup.VERTICAL);
        radio(STANDARD, getString(R.string.whatsapp));
        radio(BUSINESS, getString(R.string.business));
        client.check(STANDARD);
        add(recipient, client, 2);
        phone = field(getString(R.string.phone_hint), InputType.TYPE_CLASS_PHONE);
        phone.setSingleLine(true);
        phone.setFilters(new InputFilter[] { new InputFilter.LengthFilter(40) });
        add(recipient, phone, 6);
        normalized = label("", 12, MUTED, false);
        add(recipient, normalized, 3);
        Button pick = button(getString(R.string.pick_contact), false);
        pick.setOnClickListener(v -> pickContact());
        add(recipient, pick, 8);

        LinearLayout editor = card(setup, getString(R.string.text_heading), 12);
        source = new NumberedEditor(this);
        styleField(source, getString(R.string.text_hint), InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        source.setPadding(dp(45), dp(10), dp(12), dp(10));
        source.setMinLines(4);
        source.setMaxLines(9);
        source.setGravity(Gravity.TOP | Gravity.START);
        source.setHorizontallyScrolling(false);
        add(editor, source, 8);
        ImageButton clear = iconButton(R.drawable.ic_delete, R.string.clear_text);
        LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        clearParams.gravity = Gravity.END;
        editor.addView(clear, clearParams);
        clear.setOnClickListener(v -> {
            source.setText("");
            saveDraftSilently();
        });

        LinearLayout timing = card(setup, getString(R.string.delay_heading), 12);
        delay = new Spinner(this);
        String[] choices = new String[DELAYS.length];
        for (int i = 0; i < DELAYS.length; i++) choices[i] = getString(R.string.delay_seconds, DELAYS[i]);
        ArrayAdapter<String> options = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, choices);
        options.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        delay.setAdapter(options);
        delay.setSelection(1);
        delay.setMinimumHeight(dp(48));
        add(timing, delay, 4);
        add(timing, label(getString(R.string.delay_description), 14, MUTED, false), 7);
        autoDraft = new CheckBox(this);
        autoDraft.setText(R.string.auto_draft);
        autoDraft.setTextColor(INK);
        autoDraft.setTextSize(14);
        autoDraft.setMinHeight(dp(48));
        add(timing, autoDraft, 6);
        add(timing, label(getString(R.string.auto_draft_description), 14, MUTED, false), 2);
        floatingOptIn = new CheckBox(this);
        floatingOptIn.setText(R.string.floating_enable);
        floatingOptIn.setTextColor(INK);
        floatingOptIn.setTextSize(14);
        floatingOptIn.setMinHeight(dp(48));
        floatingOptIn.setChecked(getPreferences(0).getBoolean("floatingEnabled", false));
        floatingOptIn.setOnCheckedChangeListener((view, checked) -> {
            getPreferences(0).edit().putBoolean("floatingEnabled", checked).apply();
            updateFloatingPermissionLabel();
            if (checked && !Settings.canDrawOverlays(this)) requestFloatingPermission();
            renderFloating();
        });
        add(timing, floatingOptIn, 6);
        accessibilityOptIn = new CheckBox(this);
        accessibilityOptIn.setText(R.string.accessibility_enable);
        accessibilityOptIn.setTextColor(INK);
        accessibilityOptIn.setTextSize(14);
        accessibilityOptIn.setMinHeight(dp(48));
        accessibilityOptIn.setChecked(XmsAccessibilityService.isOptedIn(this));
        accessibilityOptIn.setOnCheckedChangeListener((view, checked) -> {
            if (checked) requestAccessibilityPermission();
            else {
                XmsAccessibilityService.setOptIn(this, false);
                updateAccessibilityLabel();
                renderFloating();
            }
        });
        add(timing, accessibilityOptIn, 6);
        add(timing, label(getString(R.string.accessibility_description), 14, MUTED, false), 2);
        autoSendOptIn = new CheckBox(this);
        autoSendOptIn.setText(R.string.auto_send_enable);
        autoSendOptIn.setTextColor(INK);
        autoSendOptIn.setTextSize(14);
        autoSendOptIn.setMinHeight(dp(48));
        autoSendOptIn.setChecked(XmsAccessibilityService.isAutoSendOptedIn(this));
        autoSendOptIn.setOnCheckedChangeListener((view, checked) -> {
            if (checked) requestAutoSendPermission();
            else {
                XmsAccessibilityService.setAutoSendOptIn(this, false);
                updateAutoSendLabel();
                renderFloating();
            }
        });
        add(timing, autoSendOptIn, 6);
        add(timing, label(getString(R.string.auto_send_description), 14, MUTED, false), 2);
        consent = new CheckBox(this);
        consent.setText(getString(R.string.consent));
        consent.setTextColor(INK);
        consent.setTextSize(14);
        consent.setMinHeight(dp(48));
        add(setup, consent, 8);
        start = button(getString(R.string.start), true);
        start.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_play, 0, 0, 0);
        start.setOnClickListener(v -> startQueue());
        add(setup, start, 10);
        addDeveloperFooter();
        Button delete = button(getString(R.string.delete_local), false);
        delete.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage(R.string.delete_local)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.end, (dialog, which) -> deleteLocalDraft()).show());
        add(setup, delete, 8);

        session = card(page, getString(R.string.queue), 18);
        destination = label("", 14, MUTED, false);
        add(session, destination, 5);
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setProgressTintList(ColorStateList.valueOf(GREEN));
        add(session, progress, 10);
        progressText = label("", 15, INK, true);
        progressText.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(session, progressText, 7);
        stageText = label("", 15, MUTED, false);
        add(session, stageText, 7);
        preview = label("", 15, INK, false);
        preview.setPadding(dp(12), dp(10), dp(12), dp(10));
        preview.setMaxLines(5);
        preview.setEllipsize(android.text.TextUtils.TruncateAt.END);
        preview.setBackground(surface(PALE, 14, false));
        add(session, preview, 10);
        next = button("", true);
        next.setOnClickListener(v -> advance());
        add(session, next, 12);
        retry = button(getString(R.string.retry), false);
        retry.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage(getString(R.string.retry_description))
                .setNegativeButton(getString(R.string.cancel), null)
                .setPositiveButton(getString(R.string.reopen), (dialog, which) -> openDraft(true)).show());
        add(session, retry, 8);
        pause = button(getString(R.string.pause_queue), false);
        pause.setOnClickListener(v -> {
            cancelAutoSendPending();
            queue.pause();
            saveDraftNow();
            render();
        });
        add(session, pause, 8);
        stop = button(getString(R.string.stop), false);
        stop.setOnClickListener(v -> {
            queue.cancelAutomaticDraft();
            render();
            new AlertDialog.Builder(this).setMessage(R.string.stop_description)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.stop, (dialog, which) -> stopQueue()).show();
        });
        add(session, stop, 8);
        Button reset = button(getString(R.string.reset), false);
        reset.setOnClickListener(v -> {
            if (queue.isStopped() || queue.stage(SystemClock.elapsedRealtime()) == MessageQueue.Stage.DONE) {
                resetQueue();
            } else {
                new AlertDialog.Builder(this).setMessage(getString(R.string.reset_description))
                        .setNegativeButton(getString(R.string.cancel), null)
                        .setPositiveButton(getString(R.string.end), (dialog, which) -> resetQueue()).show();
            }
        });
        add(session, reset, 8);

        source.addTextChangedListener(watcher(() -> {
            consent.setChecked(false);
            draftChanged();
        }));
        phone.addTextChangedListener(watcher(() -> {
            contactName = "";
            consent.setChecked(false);
            draftChanged();
        }));
        client.setOnCheckedChangeListener((group, id) -> {
            consent.setChecked(false);
            draftChanged();
        });
        consent.setOnCheckedChangeListener((view, checked) -> updateSetup());
        autoDraft.setOnCheckedChangeListener((view, checked) -> draftChanged());
        delay.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View row, int position, long id) {
                draftChanged();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        updateSetup();
    }

    private void addDeveloperFooter() {
        Button name = button(getString(R.string.footer_developer, OfficialIdentity.DEVELOPER), false);
        name.setTextColor(DeveloperWelcome.GOLD);
        name.setTextSize(10);
        name.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        name.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_chat, 0, 0, 0);
        name.setCompoundDrawableTintList(ColorStateList.valueOf(DeveloperWelcome.GOLD));
        name.setCompoundDrawablePadding(dp(7));
        name.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x30f0cd78),
                null, surface(Color.WHITE, 12, false)));
        name.setOnClickListener(v -> openDeveloperChat(selectedPackage()));
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-2, dp(48));
        size.topMargin = dp(9);
        setup.addView(name, size);
    }

    private void openDeveloperChat(String target) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, DEVELOPER_CHAT).setPackage(target));
        } catch (ActivityNotFoundException | SecurityException error) {
            String fallback = WHATSAPP.equals(target) ? WHATSAPP_BUSINESS : WHATSAPP;
            if (isInstalled(fallback) && !fallback.equals(selectedPackage())) {
                new AlertDialog.Builder(this).setMessage(R.string.developer_chat_alternative)
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.open_message, (dialog, which) -> openDeveloperChat(fallback))
                        .show();
            } else {
                showError(getString(R.string.developer_chat_unavailable));
            }
        }
    }

    private ImageButton iconButton(int icon, int description) {
        ImageButton button = new ImageButton(this);
        button.setImageResource(icon);
        button.setImageTintList(ColorStateList.valueOf(DeveloperWelcome.GOLD));
        button.setContentDescription(getString(description));
        button.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x30f0cd78),
                null, surface(Color.WHITE, 12, false)));
        return button;
    }

    private void pickContact() {
        try {
            startActivityForResult(new Intent(Intent.ACTION_PICK, Phone.CONTENT_URI), CONTACT_PICK);
        } catch (ActivityNotFoundException e) {
            showError(getString(R.string.picker_missing));
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != CONTACT_PICK || result != RESULT_OK || data == null || data.getData() == null) return;
        Uri selected = data.getData();
        if (!"content".equals(selected.getScheme())) {
            showError(getString(R.string.contact_unreadable));
            return;
        }
        try (Cursor row = getContentResolver().query(selected,
                new String[] { Phone.NUMBER, Phone.NORMALIZED_NUMBER, Phone.DISPLAY_NAME }, null, null, null)) {
            if (row == null || !row.moveToFirst() || row.getString(0) == null) {
                showError(getString(R.string.contact_unreadable));
                return;
            }
            String number = row.getString(1);
            String original = row.getString(0);
            if (number == null || PhoneNumber.internationalDigits(number) == null) {
                String region = Locale.getDefault().getCountry();
                number = PhoneNumber.internationalDigits(original) != null ? original
                        : region.isEmpty() ? null : PhoneNumberUtils.formatNumberToE164(original, region);
            }
            phone.setText(number == null ? original : number);
            contactName = row.getString(2) == null ? "" : row.getString(2);
            if (number == null) phone.setError(getString(R.string.add_country_code));
            consent.setChecked(false);
        } catch (IllegalArgumentException | SecurityException e) {
            showError(getString(R.string.contact_denied));
        }
    }

    private void startQueue() {
        if (!canUseQueue()) {
            showSecurityGuard();
            return;
        }
        if (source.length() > MAX_SOURCE_CHARS) {
            source.setError(getString(R.string.oversized_text));
            source.requestFocus();
            return;
        }
        List<String> messages = MessageQueue.split(source.getText());
        if (messages.isEmpty()) {
            source.setError(getString(R.string.empty_text));
            source.requestFocus();
            return;
        }
        for (int i = 0; i < messages.size(); i++) {
            if (Uri.encode(messages.get(i)).length() > MAX_ENCODED_MESSAGE_CHARS) {
                source.setError(getString(R.string.oversized_message, i + 1));
                source.requestFocus();
                return;
            }
        }
        String number = PhoneNumber.internationalDigits(phone.getText().toString());
        if (number == null) {
            phone.setError(getString(R.string.bad_phone));
            phone.requestFocus();
            return;
        }
        int seconds = DELAYS[delay.getSelectedItemPosition()];
        if (!isInstalled(selectedPackage()) || !safeNetworkAndScreen()) {
            showError(getString(R.string.network_or_screen));
            return;
        }
        if (!consent.isChecked()) {
            showError(getString(R.string.need_consent));
            return;
        }
        if (autoSendRequested() && !autoSendAvailable()) {
            showError(getString(R.string.auto_send_unavailable));
            return;
        }
        digits = number;
        queue = new MessageQueue(messages, seconds);
        queueId = UUID.randomUUID().toString();
        if (!saveDraftNow()) {
            queue = null;
            showError(getString(R.string.storage_error));
            render();
            return;
        }
        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(source.getWindowToken(), 0);
        render();
        scroll.post(() -> scroll.smoothScrollTo(0, 0));
        openDraft(false);
    }

    private void advance() {
        if (queue == null || awaitingDraftReturn || autoSendArmed) return;
        long now = SystemClock.elapsedRealtime();
        switch (queue.stage(now)) {
            case PAUSED:
                if (!consent.isChecked()) {
                    confirmRecoveredConsent();
                    return;
                }
                if (safeNetworkAndScreen()) {
                    pauseReason = null;
                    queue.resume();
                } else {
                    pauseReason = getString(R.string.network_or_screen);
                }
                render();
                break;
            case READY:
                openDraft(false);
                break;
            case DRAFT:
                queue.confirm(now, continueAutomatically());
                if (saveDraftNow() && queue.stage(now) == MessageQueue.Stage.DONE) notifyCompletion(false);
                render();
                break;
            default:
                break;
        }
    }

    private void openScheduledDraft() {
        if (foreground && hasWindowFocus() && queue != null && queue.hasAutomaticDraft()) {
            openDraft(false);
        }
    }

    private void openDraft(boolean reopen) {
        if (queue == null || !foreground || awaitingDraftReturn || !canUseQueue()) return;
        long now = SystemClock.elapsedRealtime();
        if (queue.stage(now) != (reopen ? MessageQueue.Stage.DRAFT : MessageQueue.Stage.READY)) return;
        Uri uri = new Uri.Builder().scheme("https").authority("wa.me").appendPath(digits)
                .appendQueryParameter("text", queue.current()).build();
        String packageName = selectedPackage();
        if (!safeNetworkAndScreen() || !isInstalled(packageName)) {
            pauseReason = getString(R.string.network_or_screen);
            queue.pause();
            render();
            return;
        }
        boolean fullAuto = !reopen && autoSendRequested() && autoSendAvailable();
        autoSendArmed = false;
        if (!reopen) queue.opened(now);
        if (!saveDraftNow()) {
            render();
            return;
        }
        if (fullAuto && XmsAccessibilityService.armAutoSend(itemId(), queue.current(), packageName)) {
            autoSendArmed = true;
        }
        awaitingDraftReturn = true;
        leftForDraft = false;
        if (floatingRequested()) {
            floatingHandoffUntil = now + FloatingPolicy.HANDOFF_LIMIT_MS;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri).setPackage(packageName));
            render();
        } catch (ActivityNotFoundException | SecurityException e) {
            cancelAutoSendPending();
            floatingHandoffUntil = 0;
            awaitingDraftReturn = false;
            leftForDraft = false;
            queue.pause();
            pauseReason = getString(R.string.open_error, clientName());
            render();
            showError(pauseReason);
        }
    }

    private void resetQueue() {
        cancelAutoSendPending();
        queue = null;
        floatingHandoffUntil = 0;
        digits = null;
        awaitingDraftReturn = false;
        leftForDraft = false;
        consent.setChecked(false);
        queueId = null;
        pauseReason = null;
        saveDraftNow();
        render();
    }

    private void render() {
        if (setup == null) return;
        timer.removeCallbacks(tick);
        timer.removeCallbacks(automaticDraft);
        setup.setVisibility(queue == null ? View.VISIBLE : View.GONE);
        session.setVisibility(queue != null ? View.VISIBLE : View.GONE);
        if (queue == null) {
            updateSetup();
            renderFloating();
            return;
        }
        long now = SystemClock.elapsedRealtime();
        MessageQueue.Stage state = queue.stage(now);
        boolean finished = state == MessageQueue.Stage.DONE || state == MessageQueue.Stage.STOPPED;
        int total = queue.messages.size();
        destination.setText(contactName.isEmpty() ? getString(R.string.destination, digits, clientName())
                : getString(R.string.destination_contact, contactName, digits, clientName()));
        progress.setMax(total);
        progress.setProgress(queue.confirmed());
        progress.setContentDescription(getString(R.string.confirmed_description, queue.confirmed(), total));
        progressText.setText(getString(R.string.confirmed_count, queue.confirmed(), total));
        preview.setVisibility(finished ? View.GONE : View.VISIBLE);
        if (!finished) preview.setText(getString(R.string.preview_message, queue.confirmed() + 1, queue.current()));
        next.setVisibility(finished ? View.GONE : View.VISIBLE);
        next.setEnabled(state != MessageQueue.Stage.WAITING && !awaitingDraftReturn
                && !queue.hasAutomaticDraft() && !autoSendArmed);
        retry.setVisibility(state == MessageQueue.Stage.DRAFT ? View.VISIBLE : View.GONE);
        retry.setEnabled(!awaitingDraftReturn && !autoSendArmed);
        pause.setVisibility(!finished && state != MessageQueue.Stage.PAUSED ? View.VISIBLE : View.GONE);
        stop.setVisibility(!finished ? View.VISIBLE : View.GONE);
        switch (state) {
            case READY:
                if (queue.hasAutomaticDraft() && foreground && hasWindowFocus()) {
                    stageText.setText(getString(R.string.auto_draft_opening, clientName()));
                    timer.post(automaticDraft);
                } else {
                    stageText.setText(getString(R.string.ready_message, clientName()));
                }
                next.setText(getString(R.string.open_message));
                break;
            case DRAFT:
                stageText.setText(autoSendArmed ? getString(R.string.auto_send_working)
                        : getString(R.string.draft_message, clientName()));
                next.setText(getString(R.string.confirm));
                break;
            case WAITING:
                long remaining = queue.readyAt() - now;
                next.setText(getString(R.string.open_next));
                stageText.setText(getString(R.string.wait_message, (remaining + 999) / 1000));
                if (foreground) timer.postDelayed(tick, (remaining - 1) % 1000 + 1);
                break;
            case PAUSED:
                stageText.setText(storageError ? getString(R.string.storage_error) :
                        pauseReason == null ? getString(R.string.paused_message, clientName()) : pauseReason);
                next.setEnabled(!storageError && !awaitingDraftReturn && !autoSendArmed);
                next.setText(getString(R.string.resume));
                break;
            case DONE:
                stageText.setText(getString(storageError ? R.string.storage_error : R.string.done));
                break;
            case STOPPED:
                stageText.setText(getString(queue.hasDraft() ? R.string.stopped_with_draft : R.string.stopped));
                break;
        }
        renderFloating();
    }

    private boolean queueActive() {
        return queue != null && !queue.isStopped() && queue.confirmed() < queue.messages.size();
    }

    private boolean floatingRequested() {
        return floatingOptIn != null && floatingOptIn.isChecked() && Settings.canDrawOverlays(this);
    }

    private void requestFloatingPermission() {
        AlertDialog dialog = new AlertDialog.Builder(this).setMessage(R.string.floating_permission_explanation)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.floating_settings, (prompt, which) -> {
                    try {
                        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:" + getPackageName())));
                    } catch (ActivityNotFoundException e) {
                        showError(getString(R.string.floating_settings_unavailable));
                    }
                }).create();
        showProtectedDialog(dialog);
    }

    private void updateFloatingPermissionLabel() {
        floatingOptIn.setText(floatingOptIn.isChecked() && !Settings.canDrawOverlays(this)
                ? R.string.floating_permission_pending : R.string.floating_enable);
    }

    private void requestAccessibilityPermission() {
        if (!XmsAccessibilityService.isEnabled(this)) {
            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setMessage(R.string.accessibility_permission_explanation)
                    .setNegativeButton(R.string.cancel, (prompt, which) -> accessibilityOptIn.setChecked(false))
                    .setPositiveButton(R.string.accessibility_settings, (prompt, which) -> {
                        XmsAccessibilityService.setOptIn(this, true);
                        updateAccessibilityLabel();
                        renderFloating();
                        try {
                            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                        } catch (ActivityNotFoundException e) {
                            XmsAccessibilityService.setOptIn(this, false);
                            accessibilityOptIn.setChecked(false);
                            updateAccessibilityLabel();
                            renderFloating();
                            showError(getString(R.string.accessibility_settings_unavailable));
                        }
                    }).create();
            showProtectedDialog(dialog);
            return;
        }
        XmsAccessibilityService.setOptIn(this, true);
        updateAccessibilityLabel();
        renderFloating();
    }

    private void updateAccessibilityLabel() {
        if (accessibilityOptIn == null) return;
        boolean optedIn = accessibilityOptIn.isChecked();
        boolean enabled = XmsAccessibilityService.isEnabled(this);
        accessibilityOptIn.setText(!optedIn ? R.string.accessibility_enable
                : enabled ? R.string.accessibility_enabled : R.string.accessibility_permission_pending);
    }

    private void requestAutoSendPermission() {
        if (XmsAccessibilityService.isAutoSendOptedIn(this)) {
            updateAutoSendLabel();
            return;
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.auto_send_enable)
                .setMessage(R.string.auto_send_permission_explanation)
                .setNegativeButton(R.string.cancel, (prompt, which) -> autoSendOptIn.setChecked(false))
                .setPositiveButton(R.string.auto_send_agree, (prompt, which) -> {
                    XmsAccessibilityService.setAutoSendOptIn(this, true);
                    updateAutoSendLabel();
                    renderFloating();
                    if (XmsAccessibilityService.isEnabled(this)) return;
                    try {
                        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                    } catch (ActivityNotFoundException e) {
                        XmsAccessibilityService.setAutoSendOptIn(this, false);
                        autoSendOptIn.setChecked(false);
                        updateAutoSendLabel();
                        renderFloating();
                        showError(getString(R.string.auto_send_settings_unavailable));
                    }
                }).create();
        showProtectedDialog(dialog);
    }

    private void updateAutoSendLabel() {
        if (autoSendOptIn == null) return;
        boolean optedIn = autoSendOptIn.isChecked();
        boolean enabled = XmsAccessibilityService.isEnabled(this);
        autoSendOptIn.setText(!optedIn ? R.string.auto_send_enable
                : enabled ? R.string.auto_send_enabled : R.string.auto_send_permission_pending);
    }

    private boolean autoSendRequested() {
        return autoSendOptIn != null && autoSendOptIn.isChecked();
    }

    private boolean autoSendAvailable() {
        return autoSendRequested() && XmsAccessibilityService.isAutoSendOptedIn(this)
                && XmsAccessibilityService.isEnabled(this) && !screenUnavailable();
    }

    private boolean continueAutomatically() {
        return autoDraft.isChecked() || (autoSendRequested() && autoSendAvailable());
    }

    private boolean cancelAutoSendPending() {
        timer.removeCallbacks(autoSendWatchdog);
        boolean wasArmed = autoSendArmed;
        autoSendArmed = false;
        if (wasArmed) XmsAccessibilityService.cancelAutoSend();
        return wasArmed;
    }

    private void checkAutoSendOnResume() {
        if (!autoSendArmed) return;
        autoSendArmed = false;
        XmsAccessibilityService.cancelAutoSend();
        if (queue != null && queue.hasDraft() && !queue.isStopped()) {
            long now = SystemClock.elapsedRealtime();
            if (queue.stage(now) == MessageQueue.Stage.DRAFT) queue.pause();
            pauseReason = getString(R.string.auto_send_failed_uncertain);
            saveDraftNow();
            render();
        }
    }

    private void handleAutoSendResult(Intent intent) {
        if (intent == null || !AutoSendPolicy.ACTION_RESULT.equals(intent.getAction())) return;
        if (!autoSendArmed || queue == null || !queue.hasDraft()) return;
        String id = intent.getStringExtra(AutoSendPolicy.EXTRA_ITEM_ID);
        if (id == null || !id.equals(itemId())) return;
        timer.removeCallbacks(autoSendWatchdog);
        autoSendArmed = false;
        long now = SystemClock.elapsedRealtime();
        boolean sent = intent.getBooleanExtra(AutoSendPolicy.EXTRA_SENT, false);
        if (sent) {
            if (queue.stage(now) == MessageQueue.Stage.PAUSED) queue.resume();
            if (queue.stage(now) == MessageQueue.Stage.DRAFT) {
                queue.confirm(now, autoDraft.isChecked() || autoSendRequested());
                boolean done = queue.stage(now) == MessageQueue.Stage.DONE;
                if (saveDraftNow() && done) notifyCompletion(true);
            }
        } else {
            if (queue.stage(now) == MessageQueue.Stage.DRAFT) queue.pause();
            pauseReason = autoSendFailureMessage(intent.getStringExtra(AutoSendPolicy.EXTRA_REASON));
            saveDraftNow();
        }
        if (foreground) render();
        else renderFloating();
    }

    private String autoSendFailureMessage(String reason) {
        if (AutoSendPolicy.REASON_LOCKED.equals(reason)) return getString(R.string.auto_send_failed_locked);
        if (AutoSendPolicy.REASON_DRAFT_MISMATCH.equals(reason)) return getString(R.string.auto_send_failed_mismatch);
        if (AutoSendPolicy.REASON_SEND_UNAVAILABLE.equals(reason)) return getString(R.string.auto_send_failed_send);
        if (AutoSendPolicy.REASON_UNCERTAIN.equals(reason)) return getString(R.string.auto_send_failed_uncertain);
        if (AutoSendPolicy.REASON_DISABLED.equals(reason)) return getString(R.string.auto_send_unavailable);
        if (AutoSendPolicy.REASON_NOT_READY.equals(reason)) return getString(R.string.auto_send_failed_not_ready);
        return getString(R.string.auto_send_failed_timeout);
    }

    private boolean navigationAvailable() {
        return XmsAccessibilityService.isOptedIn(this) && XmsAccessibilityService.isEnabled(this);
    }

    static void showProtectedDialog(AlertDialog dialog) {
        if (android.os.Build.VERSION.SDK_INT >= 31 && dialog.getWindow() != null) {
            dialog.getWindow().setHideOverlayWindows(true);
        }
        dialog.show();
    }

    private void renderFloating() {
        timer.removeCallbacks(floatingTick);
        long now = SystemClock.elapsedRealtime();
        boolean locked = screenUnavailable();
        boolean optedIn = floatingOptIn != null && floatingOptIn.isChecked();
        boolean focused = foreground && hasWindowFocus();
        boolean visible = FloatingPolicy.visible(optedIn, Settings.canDrawOverlays(this),
                queueActive(), locked, focused, !foreground, now, floatingHandoffUntil);
        if (!visible) {
            if (floating != null) floating.hide();
            return;
        }
        if (floating == null) {
            floating = new FloatingControls(this, getPreferences(0), this::toggleFloating, this::stopQueue,
                    this::navigateBack);
        }
        boolean showBack = !foreground && navigationAvailable();
        if (floating.update(!foreground || queue.isPaused(), queue.confirmed(),
                queue.messages.size(), showBack)) {
            if (!foreground) timer.postDelayed(floatingTick, Math.min(1_000, floatingHandoffUntil - now));
        }
    }

    private void navigateBack() {
        if (!queueActive() || !navigationAvailable()) return;
        XmsAccessibilityService.requestBack();
    }

    private void toggleFloating() {
        if (!queueActive()) return;
        if (!foreground || !hasWindowFocus()) {
            floatingHandoffUntil = 0;
            renderFloating();
            try {
                startActivity(new Intent(this, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP));
            } catch (ActivityNotFoundException | SecurityException ignored) {
                // The paused queue remains available from the launcher.
            }
        } else if (queue.isPaused()) {
            advance();
        } else {
            cancelAutoSendPending();
            queue.pause();
            saveDraftNow();
            render();
        }
    }

    private void stopQueue() {
        cancelAutoSendPending();
        if (!queueActive()) return;
        floatingHandoffUntil = 0;
        queue.stop();
        saveDraftNow();
        render();
    }

    private boolean isBusiness() { return client.getCheckedRadioButtonId() == BUSINESS; }
    private String clientName() { return isBusiness() ? getString(R.string.business) : getString(R.string.whatsapp); }
    private String selectedPackage() { return isBusiness() ? WHATSAPP_BUSINESS : WHATSAPP; }

    private boolean isInstalled(String packageName) {
        try {
            return getPackageManager().getApplicationInfo(packageName, 0).enabled;
        } catch (PackageManager.NameNotFoundException notInstalled) {
            return false;
        }
    }

    private boolean safeNetworkAndScreen() {
        if (screenUnavailable()) return false;
        ConnectivityManager manager = getSystemService(ConnectivityManager.class);
        NetworkCapabilities capabilities = manager.getNetworkCapabilities(manager.getActiveNetwork());
        return capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    private boolean screenUnavailable() {
        return !getSystemService(PowerManager.class).isInteractive()
                || getSystemService(KeyguardManager.class).isKeyguardLocked();
    }

    private void updateSetup() {
        if (start == null) return;
        String number = PhoneNumber.internationalDigits(phone.getText().toString());
        boolean installed = isInstalled(selectedPackage());
        normalized.setText(storageError ? getString(R.string.storage_error)
                : !installed ? getString(R.string.package_unavailable, clientName())
                : number != null ? getString(R.string.number_normalized, number) : "");
        boolean hasMessage = source.getText().codePoints().anyMatch(cp ->
                !Character.isWhitespace(cp) && !Character.isSpaceChar(cp) && cp != 0x85);
        start.setEnabled(canUseQueue() && !storageError && installed && number != null && hasMessage
                && source.length() <= MAX_SOURCE_CHARS && consent.isChecked());
    }

    private void confirmRecoveredConsent() {
        new AlertDialog.Builder(this)
                .setMessage(getString(R.string.resume_consent, "+" + digits, clientName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.resume, (dialog, which) -> {
                    consent.setChecked(true);
                    advance();
                }).show();
    }

    private void notifyCompletion(boolean automatic) {
        notificationCount = queue.confirmed();
        notificationAutomatic = automatic;
        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] { android.Manifest.permission.POST_NOTIFICATIONS }, 10);
            return;
        }
        postCompletionNotification();
    }

    @Override
    public void onRequestPermissionsResult(int request, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(request, permissions, grants);
        if (request == 10 && grants.length == 1 && grants[0] == PackageManager.PERMISSION_GRANTED
                && notificationCount > 0) postCompletionNotification();
    }

    private void postCompletionNotification() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel("queue-confirmed", getString(R.string.queue),
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.enableVibration(true);
        manager.createNotificationChannel(channel);
        manager.notify(12, new Notification.Builder(this, "queue-confirmed")
                .setSmallIcon(R.drawable.ic_chat)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getString(notificationAutomatic
                        ? R.string.notification_complete_auto : R.string.notification_complete,
                        notificationCount))
                .setAutoCancel(true).build());
    }

    private boolean canUseQueue() {
        return BuildConfig.DEBUG || integrity == SignatureGuard.Status.VALID;
    }

    private void showSecurityGuard() {
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(R.string.security_title)
                .setMessage(getString(R.string.security_message, OfficialIdentity.DEVELOPER))
                .setNegativeButton(R.string.welcome_close, null)
                .setPositiveButton(R.string.security_download, (d, which) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(OfficialIdentity.RELEASES)));
                    } catch (ActivityNotFoundException error) {
                        showError(OfficialIdentity.RELEASES);
                    }
                }).create();
        showProtectedDialog(dialog);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(DeveloperWelcome.GOLD);
    }

    private void showError(String message) {
        new AlertDialog.Builder(this).setMessage(message).setPositiveButton(getString(R.string.ok), null).show();
    }

    private void radio(int id, String text) {
        RadioButton view = new RadioButton(this);
        view.setId(id);
        view.setText(text);
        view.setTextColor(INK);
        view.setMinHeight(dp(48));
        client.addView(view);
    }

    private LinearLayout card(LinearLayout parent, String title, int margin) {
        LinearLayout card = column();
        card.setPadding(dp(16), dp(13), dp(16), dp(16));
        card.setBackground(surface(0xff172720, 18, true));
        add(card, label(title, 18, INK, true), 0);
        add(parent, card, margin);
        return card;
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private void add(LinearLayout parent, View child, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(top);
        parent.addView(child, p);
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private EditText field(String hint, int type) {
        EditText view = new EditText(this);
        styleField(view, hint, type);
        return view;
    }

    private void styleField(EditText view, String hint, int type) {
        view.setHint(hint);
        view.setTextColor(INK);
        view.setHintTextColor(MUTED);
        view.setTextSize(15);
        view.setInputType(type);
        view.setMinHeight(dp(48));
        view.setPadding(dp(12), dp(10), dp(12), dp(10));
        view.setBackground(surface(BG, 12, true));
    }

    private Button button(String text, boolean primary) {
        Button view = new Button(this);
        view.setText(text);
        view.setAllCaps(false);
        view.setTextSize(15);
        view.setMinHeight(dp(48));
        view.setPadding(dp(12), dp(9), dp(12), dp(9));
        int fill = primary ? GREEN : PALE;
        view.setTextColor(new ColorStateList(new int[][] { { -android.R.attr.state_enabled }, {} },
                new int[] { MUTED, primary ? Color.WHITE : INK }));
        android.graphics.drawable.StateListDrawable background = new android.graphics.drawable.StateListDrawable();
        background.addState(new int[] { -android.R.attr.state_enabled }, surface(0xff26322c, 13, false));
        background.addState(new int[0], surface(fill, 13, false));
        view.setBackground(new android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf(primary ? 0x55ffffff : 0x3307664f), background, null));
        return view;
    }

    private GradientDrawable surface(int fill, int radius, boolean border) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(radius));
        if (border) bg.setStroke(dp(1), 0xff32483c);
        return bg;
    }

    private static TextWatcher watcher(Runnable run) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { run.run(); }
            @Override public void afterTextChanged(Editable s) {}
        };
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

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
import android.graphics.drawable.ColorDrawable;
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
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.TextView;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.widget.Toast;
import org.json.JSONObject;
import java.util.UUID;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int BG = 0xff101a16;
    private static final int INK = 0xffecf5ee;
    private static final int MUTED = 0xffaec2b7;
    private static final int GREEN = 0xff07664f;
    private static final int GOLD = 0xffe0b06b;
    private static final int PALE = 0xff20372b;
    private static final int MAX_SOURCE_CHARS = 60_000;
    private static final int MAX_ENCODED_MESSAGE_CHARS = 64_000;
    private static final int CONTACT_PICK = 1;
    private static final int BUSINESS = 101;
    private static final int STANDARD = 102;
    private static final String WHATSAPP = "com.whatsapp";
    private static final String WHATSAPP_BUSINESS = "com.whatsapp.w4b";
    private static final Uri DEVELOPER_CHAT = Uri.parse(OfficialIdentity.CHAT);
    private static final int[] DELAYS = {1, 2, 3};

    private final Handler timer = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::render;
    private final Runnable automaticDraft = this::openScheduledDraft;
    private final Runnable floatingTick = this::renderFloating;
    private ScrollView scroll;
    private LinearLayout setup;
    private EditText source, phone;
    private Spinner delay;
    private ImageButton updateButton, contactPick, settingsButton;
    private Button whatsappButton, businessButton, start;
    private CheckBox consent, autoDraft, floatingOptIn, accessibilityOptIn, autoSendOptIn;
    private TextView normalized, messageCount, prefix, minimizedNote, delayInfo, stats, statusLine;
    private Button minimizeExpand, paste;
    private PopupWindow settingsPopup;
    private TextView floatingStatus, accessibilityStatus, autoSendStatus, notificationStatus, jedaValue;
    private boolean businessSelected, editorExpanded, finishedRecovered, sessionFinished;
    private boolean forcePage, resumedOnce, backgrounded;
    private String originalSource;
    private final Runnable saveDraft = this::saveDraftSilently;
    private DraftStore store;
    private boolean restoring;
    private boolean storageError;
    private boolean draftDirty;
    private String queueId;
    private int notificationCount;
    private boolean notificationAutomatic;
    private String notificationSummary;
    private String pauseReason;
    private boolean autoSendArmed;
    private final Runnable autoSendWatchdog = this::checkAutoSendOnResume;
    private final BroadcastReceiver autoSendResult = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            handleAutoSendResult(intent);
        }
    };

    private MessageQueue queue;
    private DeliveryLog log;
    private String digits, contactName = "";
    private boolean foreground;
    private boolean awaitingDraftReturn;
    private boolean leftForDraft;
    private boolean showWelcome;
    private DeveloperWelcome welcome;
    private SignatureGuard.Status integrity;
    private UpdateController updates;
    private FloatingControls floating;
    private final BroadcastReceiver screenOff = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (!Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) return;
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
            originalSource = saved.optString("originalSource");
            if (originalSource == null || originalSource.isEmpty()) originalSource = source.getText().toString();
            phone.setText(saved.getString("phone"));
            businessSelected = saved.optBoolean("business");
            if (whatsappButton != null) {
                styleClientChoice(whatsappButton, !businessSelected);
                styleClientChoice(businessButton, businessSelected);
            }
            int selected = saved.optInt("delay", 1);
            if (selected < 0 || selected >= DELAYS.length) selected = 1;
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
                String codes = saved.optString("log", "");
                if (codes.isEmpty()) codes = "W".repeat(queue.messages.size());
                log = DeliveryLog.decode(codes, saved.optString("logReasons", ""),
                        queue.messages.size());
                if (queue.hasDraft() && !itemId().equals(saved.optString("pendingItem", itemId()))) {
                    throw new IllegalArgumentException();
                }
                if (saved.optBoolean("stopped")) queue.stop();
                sessionFinished = saved.optBoolean("sessionFinished", false)
                        || saved.optBoolean("stopped", false)
                        || queue.confirmed() == queue.messages.size();
                if (queue.hasDraft() && !queue.isStopped()) {
                    pauseReason = getString(R.string.draft_status_unknown);
                }
            }
        } catch (Exception error) {
            storageError = true;
            queue = null;
            log = null;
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
            if (originalSource != null) snapshot.put("originalSource", originalSource);
            snapshot.put("autoDraft", autoDraft.isChecked());
            snapshot.put("delay", delay.getSelectedItemPosition());
            if (queue != null) {
                snapshot.put("queueId", queueId);
                snapshot.put("confirmed", queue.confirmed());
                snapshot.put("hasDraft", queue.hasDraft());
                snapshot.put("stopped", queue.isStopped());
                snapshot.put("sessionFinished", sessionFinished);
                if (queue.hasDraft()) snapshot.put("pendingItem", itemId());
                if (log != null) {
                    snapshot.put("log", log.encode());
                    snapshot.put("logReasons", log.encodeReasons());
                }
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

    /**
     * INTERNAL — tanpa tombol di antarmuka (UI-122-02 menghapus "Hapus Data
     * Lokal"). Kosongkan draf/log/antrean; penyimpanan lokal dan checkpoint
     * tetap berfungsi.
     */
    private void deleteLocalDataInternal() {
        timer.removeCallbacks(saveDraft);
        cancelAutoSendPending();
        timer.removeCallbacks(automaticDraft);
        if (queue != null) queue.stop();
        queue = null;
        log = null;
        awaitingDraftReturn = false;
        leftForDraft = false;
        pauseReason = null;
        store.delete();
        draftDirty = false;
        restoring = true;
        storageError = false;
        queueId = null;
        source.setText("");
        phone.setText("");
        businessSelected = false;
        if (whatsappButton != null) {
            styleClientChoice(whatsappButton, true);
            styleClientChoice(businessButton, false);
        }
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
        boolean returning = backgrounded;
        backgrounded = false;
        if (!resumedOnce || returning) forcePage = true;
        resumedOnce = true;
        updateFloatingPermissionLabel();
        updateAccessibilityLabel();
        updateAutoSendLabel();
        if (settingsPopup != null && settingsPopup.isShowing()) refreshSettingsPopup();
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
        backgrounded = true;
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
        settingsButton = iconButton(R.drawable.ic_settings, R.string.settings);
        settingsButton.setImageTintList(ColorStateList.valueOf(MUTED));
        settingsButton.setOnClickListener(v -> showSettingsPopup());
        header.addView(settingsButton, new LinearLayout.LayoutParams(dp(48), dp(48)));
        add(page, header, 0);

        // UI-122-02: roda gigi membuka Pop-Up kecil (bukan halaman).
        buildSettingsPopup();
        // UI-122-02: checkbox izin dan kontrol hidup di dalam pop-up
        // (buildSettingsPopup), bukan halaman pengaturan.

        setup = column();
        add(page, setup, 18);

        // UI-122-05: satu baris segmented WhatsApp | WA Business, tanpa judul.
        LinearLayout recipient = card(setup, "", 0);
        LinearLayout segmented = new LinearLayout(this);
        segmented.setOrientation(LinearLayout.HORIZONTAL);
        segmented.setPadding(dp(3), dp(3), dp(3), dp(3));
        segmented.setBackground(surface(0xff111c17, 14, true));
        whatsappButton = clientChoice(getString(R.string.whatsapp), true);
        businessButton = clientChoice(getString(R.string.business), false);
        LinearLayout.LayoutParams segW = new LinearLayout.LayoutParams(dp(0), dp(44), 1);
        segW.setMarginEnd(dp(3));
        segmented.addView(whatsappButton, segW);
        LinearLayout.LayoutParams segW2 = new LinearLayout.LayoutParams(dp(0), dp(44), 1);
        segmented.addView(businessButton, segW2);
        add(recipient, segmented, 0);
        LinearLayout numberRow = new LinearLayout(this);
        numberRow.setOrientation(LinearLayout.HORIZONTAL);
        numberRow.setGravity(Gravity.CENTER_VERTICAL);
        prefix = label("+62", 15, MUTED, false);
        numberRow.addView(prefix, new LinearLayout.LayoutParams(dp(44), dp(48)));
        phone = field(getString(R.string.phone_hint), InputType.TYPE_CLASS_PHONE);
        phone.setSingleLine(true);
        phone.setFilters(new InputFilter[] { new InputFilter.LengthFilter(40) });
        numberRow.addView(phone, new LinearLayout.LayoutParams(dp(0), dp(48), 1));
        contactPick = iconButton(R.drawable.ic_contact, R.string.pick_contact);
        numberRow.addView(contactPick, new LinearLayout.LayoutParams(dp(48), dp(48)));
        add(recipient, numberRow, 8);
        normalized = label("", 12, MUTED, false);
        add(recipient, normalized, 3);
        contactPick.setOnClickListener(v -> pickContact());

        LinearLayout editor = card(setup, getString(R.string.text_heading), 12);
        LinearLayout editorToolbar = new LinearLayout(this);
        editorToolbar.setOrientation(LinearLayout.HORIZONTAL);
        minimizeExpand = button("Minimize", false);
        minimizeExpand.setMinHeight(dp(40));
        paste = button("Tempel", false);
        paste.setMinHeight(dp(40));
        ImageButton clear = iconButton(R.drawable.ic_delete, R.string.clear_text);
        editorToolbar.addView(minimizeExpand, new LinearLayout.LayoutParams(dp(0), dp(44), 1));
        editorToolbar.addView(paste, new LinearLayout.LayoutParams(dp(0), dp(44), 1));
        editorToolbar.addView(clear, new LinearLayout.LayoutParams(dp(48), dp(48)));
        add(editor, editorToolbar, 4);
        source = new NumberedEditor(this);
        styleField(source, getString(R.string.text_hint), InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        source.setPadding(dp(45), dp(10), dp(12), dp(10));
        source.setMinLines(4);
        source.setMaxLines(9);
        source.setGravity(Gravity.TOP | Gravity.START);
        source.setHorizontallyScrolling(false);
        add(editor, source, 8);
        minimizedNote = label(getString(R.string.minimized_note), 13, MUTED, false);
        minimizedNote.setVisibility(View.GONE);
        add(editor, minimizedNote, 8);
        messageCount = label("", 12, MUTED, false);
        add(editor, messageCount, 4);
        minimizeExpand.setOnClickListener(v -> {
            editorExpanded = !editorExpanded;
            updateEditorVisibility();
        });
        paste.setOnClickListener(v -> pasteClipboard());
        clear.setOnClickListener(v -> {
            source.setText("");
            saveDraftSilently();
        });

        LinearLayout timing = card(setup, getString(R.string.delay_heading), 12);
        delayInfo = label("", 12, MUTED, false);
        add(timing, delayInfo, 4);
        autoDraft = new CheckBox(this);
        autoDraft.setText(R.string.auto_draft);
        autoDraft.setTextColor(INK);
        autoDraft.setTextSize(14);
        autoDraft.setMinHeight(dp(48));
        add(timing, autoDraft, 6);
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
        stats = label("", 12, INK, false);
        add(setup, stats, 6);
        statusLine = label("", 12, MUTED, false);
        add(setup, statusLine, 2);
        addDeveloperFooter();

        source.addTextChangedListener(watcher(() -> {
            consent.setChecked(false);
            draftChanged();
        }));
        phone.addTextChangedListener(watcher(() -> {
            contactName = "";
            consent.setChecked(false);
            draftChanged();
        }));
        whatsappButton.setOnClickListener(v -> selectClient(false));
        businessButton.setOnClickListener(v -> selectClient(true));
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

    /**
     * UI-122-02: Pop-Up kecil pengaturan (190-220 dp, menyesuaikan layar,
     * tepat di bawah ikon roda gigi). Isi hanya: Izin Floating,
     * Izin Aksesibilitas (+ Full Auto Send opt-in), Jeda pesan, Notifikasi.
     * X dan ketuk luar menutup; tidak membuka halaman baru.
     */
    private void buildSettingsPopup() {
        delay = new Spinner(this);
        String[] choices = new String[DELAYS.length];
        for (int i = 0; i < DELAYS.length; i++) choices[i] = getString(R.string.delay_seconds, DELAYS[i]);
        ArrayAdapter<String> options = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, choices);
        options.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        delay.setAdapter(options);
        delay.setSelection(1);

        floatingOptIn = new CheckBox(this);
        floatingOptIn.setText(R.string.floating_enable);
        floatingOptIn.setTextColor(INK);
        floatingOptIn.setTextSize(14);
        floatingOptIn.setMinHeight(dp(44));
        floatingOptIn.setChecked(getPreferences(0).getBoolean("floatingEnabled", false));
        floatingOptIn.setOnCheckedChangeListener((view, checked) -> {
            getPreferences(0).edit().putBoolean("floatingEnabled", checked).apply();
            updateFloatingPermissionLabel();
            if (checked && !Settings.canDrawOverlays(this)) requestFloatingPermission();
            renderFloating();
        });

        accessibilityOptIn = new CheckBox(this);
        accessibilityOptIn.setText(R.string.accessibility_enable);
        accessibilityOptIn.setTextColor(INK);
        accessibilityOptIn.setTextSize(14);
        accessibilityOptIn.setMinHeight(dp(44));
        accessibilityOptIn.setChecked(XmsAccessibilityService.isOptedIn(this));
        accessibilityOptIn.setOnCheckedChangeListener((view, checked) -> {
            if (checked) requestAccessibilityPermission();
            else {
                XmsAccessibilityService.setOptIn(this, false);
                updateAccessibilityLabel();
                renderFloating();
            }
        });

        autoSendOptIn = new CheckBox(this);
        autoSendOptIn.setText(R.string.auto_send_enable);
        autoSendOptIn.setTextColor(INK);
        autoSendOptIn.setTextSize(13);
        autoSendOptIn.setMinHeight(dp(44));
        autoSendOptIn.setChecked(XmsAccessibilityService.isAutoSendOptedIn(this));
        autoSendOptIn.setOnCheckedChangeListener((view, checked) -> {
            if (checked) requestAutoSendPermission();
            else {
                XmsAccessibilityService.setAutoSendOptIn(this, false);
                updateAutoSendLabel();
                renderFloating();
            }
        });

        int width = Math.min(dp(220), getResources().getDisplayMetrics().widthPixels - dp(32));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(12), dp(14), dp(12));
        root.setBackground(surface(0xff172720, 18, true));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(label(getString(R.string.settings), 16, INK, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        ImageButton close = iconButton(R.drawable.ic_close, R.string.cancel);
        close.setOnClickListener(v -> settingsPopup.dismiss());
        header.addView(close, new LinearLayout.LayoutParams(dp(40), dp(40)));
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        floatingStatus = popupStatus(root, getString(R.string.floating_enable), floatingOptIn,
                v -> openFloatingSettings());
        LinearLayout a11yRoot = new LinearLayout(this);
        a11yRoot.setOrientation(LinearLayout.VERTICAL);
        a11yRoot.setPadding(dp(0), 0, dp(0), 0);
        accessibilityStatus = popupStatus(a11yRoot, getString(R.string.accessibility_enable),
                accessibilityOptIn, v -> openAccessibilitySettings());
        LinearLayout autoRow = new LinearLayout(this);
        autoRow.setOrientation(LinearLayout.HORIZONTAL);
        autoRow.setGravity(Gravity.CENTER_VERTICAL);
        autoRow.setPadding(dp(30), dp(0), dp(4), dp(6));
        autoRow.addView(autoSendOptIn, new LinearLayout.LayoutParams(dp(0), dp(44), 0));
        autoSendStatus = new TextView(this);
        autoSendStatus.setTextSize(11);
        autoSendStatus.setMinimumWidth(dp(74));
        autoSendStatus.setTextColor(MUTED);
        autoRow.addView(autoSendStatus, new LinearLayout.LayoutParams(dp(0), dp(44), 1));
        a11yRoot.addView(autoRow, new LinearLayout.LayoutParams(-1, -2));
        root.addView(a11yRoot, new LinearLayout.LayoutParams(-1, -2));

        jedaValue = popupValue(root, getString(R.string.settings_delay), v -> showJedeDialog());
        notificationStatus = popupValue(root, getString(R.string.settings_notifications),
                v -> openNotificationSettings());

        PopupWindow popup = new PopupWindow(root, width, -2, true);
        popup.setFocusable(true);
        popup.setOutsideTouchable(true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setTouchable(true);
        settingsPopup = popup;
    }

    private TextView popupStatus(LinearLayout root, String text, CheckBox check, View.OnClickListener tap) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(6), dp(4), dp(6));
        row.addView(check, new LinearLayout.LayoutParams(dp(0), dp(44), 0));
        row.addView(label(text, 13, INK, false), new LinearLayout.LayoutParams(dp(0), -2, 1));
        TextView status = new TextView(this);
        status.setTextSize(11);
        status.setMinimumWidth(dp(74));
        status.setTextColor(MUTED);
        row.addView(status, new LinearLayout.LayoutParams(dp(0), dp(44), 0));
        row.setOnClickListener(tap);
        root.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return status;
    }

    private TextView popupValue(LinearLayout root, String text, View.OnClickListener tap) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(6), dp(4), dp(6));
        row.addView(label(text, 13, INK, false), new LinearLayout.LayoutParams(dp(0), -2, 1));
        TextView value = new TextView(this);
        value.setTextSize(13);
        value.setTextColor(GOLD);
        row.addView(value, new LinearLayout.LayoutParams(dp(0), dp(44), 0));
        row.setOnClickListener(tap);
        root.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return value;
    }

    private void showSettingsPopup() {
        if (settingsPopup == null) return;
        if (settingsPopup.isShowing()) {
            settingsPopup.dismiss();
            return;
        }
        settingsPopup.showAsDropDown(settingsButton, 0, dp(8), Gravity.START);
        refreshSettingsPopup();
    }

    private void refreshSettingsPopup() {
        if (settingsPopup == null || !settingsPopup.isShowing()) return;
        paintStatus(floatingStatus, Settings.canDrawOverlays(this) && floatingOptIn.isChecked());
        paintStatus(accessibilityStatus,
                XmsAccessibilityService.isEnabled(this) && accessibilityOptIn.isChecked());
        paintStatus(autoSendStatus,
                XmsAccessibilityService.isAutoSendOptedIn(this) && XmsAccessibilityService.isEnabled(this));
        paintStatus(notificationStatus, notificationGranted());
        jedaValue.setText(getString(R.string.delay_info, DELAYS[delay.getSelectedItemPosition()]));
    }

    private static void paintStatus(TextView status, boolean ok) {
        status.setText(ok ? R.string.permission_on : R.string.permission_off);
        status.setTextColor(ok ? GREEN : 0xffe07a7a);
    }

    private boolean notificationGranted() {
        if (android.os.Build.VERSION.SDK_INT < 33) return true;
        return checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void openFloatingSettings() {
        if (!floatingOptIn.isChecked()) {
            floatingOptIn.setChecked(true);
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            requestFloatingPermission();
            return;
        }
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
        } catch (ActivityNotFoundException e) {
            showError(getString(R.string.floating_settings_unavailable));
        }
    }

    private void openAccessibilitySettings() {
        if (!accessibilityOptIn.isChecked()) {
            accessibilityOptIn.setChecked(true);
            return;
        }
        if (!XmsAccessibilityService.isEnabled(this)) {
            requestAccessibilityPermission();
            return;
        }
        try {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        } catch (ActivityNotFoundException e) {
            showError(getString(R.string.accessibility_settings_unavailable));
        }
    }

    private void openNotificationSettings() {
        if (notificationGranted()) {
            try {
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
            } catch (ActivityNotFoundException ignored) {
                try {
                    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + getPackageName())));
                } catch (ActivityNotFoundException ignored2) { toast(getString(R.string.error_generic)); }
            }
            return;
        }
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[] { android.Manifest.permission.POST_NOTIFICATIONS }, 11);
        }
    }

    private void showJedeDialog() {
        String[] choices = new String[DELAYS.length];
        for (int i = 0; i < DELAYS.length; i++) choices[i] = getString(R.string.delay_seconds, DELAYS[i]);
        new AlertDialog.Builder(this)
                .setTitle(R.string.settings_delay)
                .setSingleChoiceItems(choices, delay.getSelectedItemPosition(), (dialog, which) -> {
                    delay.setSelection(which);
                    getPreferences(0).edit().putInt("delay", which).apply();
                    draftChanged();
                    updateSetup();
                    refreshSettingsPopup();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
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
        originalSource = source.getText().toString();
        finishedRecovered = false;
        sessionFinished = false;
        queue = new MessageQueue(messages, seconds);
        log = new DeliveryLog(messages.size());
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
        openDraft(false, false);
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
                openDraft(false, false);
                break;
            case DRAFT:
                if (log != null) log.markSent(queue.confirmed());
                queue.confirm(now, continueAutomatically());
                if (queue.confirmed() == queue.messages.size()) sessionFinished = true;
                if (saveDraftNow() && queue.stage(now) == MessageQueue.Stage.DONE) notifyCompletion(false);
                render();
                break;
            default:
                break;
        }
    }

    private void openScheduledDraft() {
        if (queue == null || !queue.hasAutomaticDraft()) return;
        // V1.2.1: draf berikutnya juga terbuka saat pengguna berada di WhatsApp,
        // selama sesi latar belakang valid (Smart Floating Direct Control).
        if (foreground ? hasWindowFocus() : sessionValidInBackground()) {
            openDraft(false, true);
        }
    }

    private void openDraft(boolean reopen, boolean allowBackground) {
        if (queue == null || awaitingDraftReturn || !canUseQueue()) return;
        if (!foreground && !allowBackground) return;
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
        if (!reopen) {
            queue.opened(now);
            if (log != null) log.markOpened(queue.confirmed());
        }
        if (!saveDraftNow()) {
            render();
            return;
        }
        if (fullAuto && XmsAccessibilityService.armAutoSend(itemId(), queue.current(), packageName)) {
            autoSendArmed = true;
        }
        awaitingDraftReturn = true;
        leftForDraft = false;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri).setPackage(packageName));
            render();
        } catch (RuntimeException e) {
            cancelAutoSendPending();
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
        log = null;
        digits = null;
        awaitingDraftReturn = false;
        leftForDraft = false;
        consent.setChecked(false);
        queueId = null;
        pauseReason = null;
        saveDraftNow();
        render();
    }

    private boolean isTerminal() {
        if (queue == null) return false;
        long now = SystemClock.elapsedRealtime();
        return sessionFinished
                || queue.stage(now) == MessageQueue.Stage.DONE
                || queue.stage(now) == MessageQueue.Stage.STOPPED;
    }

    private void render() {
        if (setup == null) return;
        timer.removeCallbacks(tick);
        timer.removeCallbacks(automaticDraft);
        if (queue != null && !finishedRecovered && isTerminal()) recoverFinishedIfNeeded();
        boolean floatingUsable = floatingOptIn != null && floatingOptIn.isChecked()
                && Settings.canDrawOverlays(this);
        boolean showSetup = forcePage
                || PageVisibility.showSetup(queue != null, floatingUsable, foreground,
                        queue, SystemClock.elapsedRealtime());
        forcePage = false;
        if (showSetup) {
            setup.setVisibility(View.VISIBLE);
            updateSetup();
        } else {
            setup.setVisibility(View.GONE);
        }
        renderFloating();
    }

    private boolean queueActive() {
        return queue != null && !queue.isStopped() && queue.confirmed() < queue.messages.size();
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
            if (log != null) log.markUncertain(queue.confirmed(), "uncertain");
            pauseReason = getString(R.string.auto_send_failed_uncertain);
            saveDraftNow();
            render();
        }
    }

    private void handleAutoSendResult(Intent intent) {
        if (intent == null || !AutoSendPolicy.ACTION_RESULT.equals(intent.getAction())) return;
        boolean wasArmed = autoSendArmed;
        if (!wasArmed || queue == null) return;
        String id = intent.getStringExtra(AutoSendPolicy.EXTRA_ITEM_ID);
        if (id == null) return;
        boolean sent = intent.getBooleanExtra(AutoSendPolicy.EXTRA_SENT, false);
        String reason = intent.getStringExtra(AutoSendPolicy.EXTRA_REASON);
        timer.removeCallbacks(autoSendWatchdog);
        autoSendArmed = false;
        if (!queue.hasDraft() || !id.equals(itemId())) return;
        long now = SystemClock.elapsedRealtime();
        if (sent) {
            awaitingDraftReturn = false;
            leftForDraft = false;
            if (queue.stage(now) == MessageQueue.Stage.PAUSED) queue.resume();
            if (queue.stage(now) == MessageQueue.Stage.DRAFT) {
                if (log != null) log.markSent(queue.confirmed());
                queue.confirm(now, autoDraft.isChecked() || autoSendRequested());
                boolean done = queue.stage(now) == MessageQueue.Stage.DONE;
                if (saveDraftNow() && done) notifyCompletion(true);
            }
        } else {
            if (queue.stage(now) == MessageQueue.Stage.DRAFT) queue.pause();
            if (log != null) applyFailureStatus(queue.confirmed(), reason);
            pauseReason = autoSendFailureMessage(reason);
            saveDraftNow();
        }
        if (foreground) render();
        else renderFloating();
    }

    /** Status gagal terkonfirmasi vs tidak pasti dari alasan Full Auto Send. */
    private void applyFailureStatus(int index, String reason) {
        if (log == null) return;
        boolean uncertain = reason == null || reason.isEmpty()
                || AutoSendPolicy.REASON_UNCERTAIN.equals(reason)
                || AutoSendPolicy.REASON_NOT_READY.equals(reason)
                || AutoSendPolicy.REASON_TIMEOUT.equals(reason);
        if (uncertain) log.markUncertain(index, reason == null || reason.isEmpty()
                ? "uncertain" : reason);
        else log.markFailed(index, reason);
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
                queueActive(), locked, focused, !foreground);
        if (!visible) {
            if (floating != null) floating.hide();
            return;
        }
        if (floating == null) {
            floating = new FloatingControls(this, getPreferences(0), this::toggleFloating,
                    this::stopQueue);
        }
        if (floating.update(!foreground || queue.isPaused(), processedCount(), queue.messages.size())) {
            if (!foreground) {
                timer.postDelayed(floatingTick, 1_000);
                if (queue.hasAutomaticDraft() || queue.stage(now) == MessageQueue.Stage.WAITING) {
                    timer.removeCallbacks(automaticDraft);
                    timer.postDelayed(automaticDraft, Math.max(100L, queue.readyAt() - now));
                }
            }
        }
    }

    /** Sesi latar belakang valid: izin overlay, persetujuan, jaringan, layar, dan aplikasi siap. */
    private boolean sessionValidInBackground() {
        return canUseQueue() && !storageError && consent.isChecked() && Settings.canDrawOverlays(this)
                && isInstalled(selectedPackage()) && safeNetworkAndScreen();
    }

    private int deliveryCount(DeliveryLog.Status status) {
        return log == null ? 0 : log.count(status);
    }

    /** Item diproses: berhasil verifikasi UI + gagal terkonfirmasi; bukan hanya berhasil. */
    private int processedCount() {
        if (queue == null) return 0;
        return log == null ? queue.confirmed() : Math.max(queue.confirmed(), log.processed());
    }

    private void toggleFloating() {
        if (!queueActive()) return;
        if (!foreground || !hasWindowFocus()) {
            resumeFromFloating();
        } else if (queue.isPaused()) {
            queue.resume();
            saveDraftNow();
            render();
        } else {
            cancelAutoSendPending();
            queue.pause();
            saveDraftNow();
            render();
        }
    }

    /**
     * V1.2.1 Smart Floating Direct Control: Play melanjutkan antrean dari
     * checkpoint terakhir tanpa membuka halaman utama. Sesi tidak valid
     * menghentikan otomatisasi dan menampilkan alasan di panel.
     */
    private void resumeFromFloating() {
        long now = SystemClock.elapsedRealtime();
        switch (queue.stage(now)) {
            case PAUSED:
                if (!sessionValidInBackground()) {
                    pauseReason = getString(consent.isChecked()
                            ? R.string.network_or_screen : R.string.need_consent);
                    renderFloating();
                    return;
                }
                pauseReason = null;
                queue.resume();
                saveDraftNow();
                if (queue.stage(now) == MessageQueue.Stage.READY) {
                    openDraft(false, true);
                }
                break;
            case READY:
                if (sessionValidInBackground()) openDraft(false, true);
                break;
            default:
                renderFloating();
                break;
        }
    }

    private void stopQueue() {
        cancelAutoSendPending();
        if (!queueActive()) return;
        if (log != null) log.markStopped();
        queue.stop();
        sessionFinished = true;
        saveDraftNow();
        render();
    }

    private boolean isBusiness() { return businessSelected; }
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


    private Button clientChoice(String text, boolean selected) {
        Button view = button(text, false);
        view.setMinHeight(dp(44));
        view.setTextSize(13);
        styleClientChoice(view, selected);
        return view;
    }

    private void styleClientChoice(Button view, boolean selected) {
        GradientDrawable background = surface(selected ? GREEN : PALE, 12, false);
        if (selected) background.setStroke(dp(1), 0xff3ba97f);
        view.setBackground(new android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf(selected ? 0x33ffffff : 0x3307664f), null, background));
        view.setTextColor(selected ? Color.WHITE : INK);
        view.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, selected ? R.drawable.ic_check : 0, 0);
        view.setCompoundDrawableTintList(ColorStateList.valueOf(selected ? GOLD : MUTED));
    }

    private void selectClient(boolean business) {
        if (queueActive() && !queue.isStopped()) {
            toast(getString(R.string.queue_locked_client));
            return;
        }
        if (!isInstalled(business ? WHATSAPP_BUSINESS : WHATSAPP)) {
            toast(getString(R.string.package_unavailable, business ? getString(R.string.business) : getString(R.string.whatsapp)));
            return;
        }
        businessSelected = business;
        styleClientChoice(whatsappButton, !business);
        styleClientChoice(businessButton, business);
        consent.setChecked(false);
        draftChanged();
    }

    private void updateEditorVisibility() {
        if (source == null) return;
        source.setVisibility(editorExpanded ? View.VISIBLE : View.GONE);
        if (minimizedNote != null) minimizedNote.setVisibility(editorExpanded ? View.GONE : View.VISIBLE);
        if (minimizeExpand != null) minimizeExpand.setText(editorExpanded ? "Minimize" : "Expand");
    }

    private void pasteClipboard() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        ClipData data = clipboard.getPrimaryClip();
        if (data == null || data.getItemCount() == 0) {
            Toast.makeText(this, R.string.clipboard_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        CharSequence text = data.getItemAt(0).coerceToText(this);
        if (text == null) return;
        String current = source.getText().toString();
        String merged = current.isEmpty() ? text.toString()
                : current + (current.endsWith("\n") ? "" : "\n") + text;
        source.setText(merged);
        source.setSelection(merged.length());
        saveDraftSilently();
    }

    private void recoverFinishedIfNeeded() {
        if (queue == null || log == null || finishedRecovered) return;
        FailureRecovery.Result result = FailureRecovery.plan(queue, log, originalSource,
                source.getText().toString());
        finishedRecovered = true;
        if (result.blocked) {
            queue = null;
            log = null;
            queueId = null;
            sessionFinished = false;
            saveDraftNow();
            Toast.makeText(this, R.string.draft_preserved, Toast.LENGTH_LONG).show();
            return;
        }
        restoring = true;
        if (result.recover) {
            source.setText(result.text == null ? "" : result.text);
            editorExpanded = true;
            updateEditorVisibility();
        } else if (result.clearDraft) {
            source.setText("");
        }
        restoring = false;
        queue = null;
        log = null;
        queueId = null;
        sessionFinished = false;
        awaitingDraftReturn = false;
        leftForDraft = false;
        pauseReason = null;
        saveDraftNow();
        renderFloating();
        String message = result.recover
                ? getString(R.string.recovered_draft, result.included, result.sent, result.uncertain)
                : getString(R.string.cleared_draft, result.sent, result.uncertain);
        if (result.uncertain > 0) message += " " + getString(R.string.uncertain_check);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void updateSetup() {
        if (start == null) return;
        String number = PhoneNumber.internationalDigits(phone.getText().toString());
        boolean installed = isInstalled(selectedPackage());
        normalized.setText(storageError ? getString(R.string.storage_error)
                : !installed ? getString(R.string.package_unavailable, clientName()) : "");
        if (prefix != null) {
            String raw = phone.getText().toString().trim();
            prefix.setText(raw.startsWith("0") ? "+62" : "");
        }
        boolean hasMessage = source.getText().codePoints().anyMatch(cp ->
                !Character.isWhitespace(cp) && !Character.isSpaceChar(cp) && cp != 0x85);
        start.setEnabled(canUseQueue() && !storageError && installed && number != null && hasMessage
                && source.length() <= MAX_SOURCE_CHARS && consent.isChecked());
        int counted = MessageQueue.split(source.getText()).size();
        messageCount.setText(counted == 0 ? "" : getString(R.string.message_count, counted));
        if (delayInfo != null) delayInfo.setText(getString(R.string.delay_info,
                DELAYS[delay.getSelectedItemPosition()]));
        if (stats != null) {
            int total = queue == null ? 0 : queue.messages.size();
            stats.setText(getString(R.string.stats_line, total,
                    deliveryCount(DeliveryLog.Status.SENT), deliveryCount(DeliveryLog.Status.FAILED)));
        }
        if (statusLine != null) statusLine.setText(statusText());
    }

    private String statusText() {
        if (storageError) return getString(R.string.storage_error);
        if (queue != null && queue.isPaused()) return getString(R.string.status_paused);
        if (queue != null && queue.hasDraft()) return getString(R.string.status_draft);
        if (queue != null) return getString(R.string.status_running);
        if (!isInstalled(selectedPackage())) return getString(R.string.package_unavailable, clientName());
        if (PhoneNumber.internationalDigits(phone.getText().toString()) == null)
            return getString(R.string.status_check_number);
        if (!hasMessageText()) return getString(R.string.status_type_message);
        if (!consent.isChecked()) return getString(R.string.status_check_consent);
        return getString(R.string.status_ready);
    }

    private boolean hasMessageText() {
        return source.getText().codePoints().anyMatch(cp ->
                !Character.isWhitespace(cp) && !Character.isSpaceChar(cp) && cp != 0x85);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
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
        notificationCount = deliveryCount(DeliveryLog.Status.SENT);
        notificationAutomatic = automatic;
        notificationSummary = getString(R.string.notification_summary, notificationCount,
                deliveryCount(DeliveryLog.Status.FAILED), deliveryCount(DeliveryLog.Status.UNCERTAIN),
                remainingCount());
        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] { android.Manifest.permission.POST_NOTIFICATIONS }, 10);
            return;
        }
        postCompletionNotification();
    }

    private int remainingCount() {
        int total = queue == null ? 0 : queue.messages.size();
        return Math.max(0, total - deliveryCount(DeliveryLog.Status.SENT)
                - deliveryCount(DeliveryLog.Status.FAILED) - deliveryCount(DeliveryLog.Status.UNCERTAIN));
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
                .setContentText(notificationSummary)
                .setStyle(new Notification.BigTextStyle().bigText(notificationSummary))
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

    private LinearLayout card(LinearLayout parent, String title, int margin) {
        LinearLayout card = column();
        card.setPadding(dp(16), dp(13), dp(16), dp(16));
        card.setBackground(surface(0xff172720, 18, true));
        if (!title.isEmpty()) add(card, label(title, 18, INK, true), 0);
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

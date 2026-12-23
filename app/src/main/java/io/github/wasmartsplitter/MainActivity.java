package io.github.wasmartsplitter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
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
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int BG = 0xfff3f7f5;
    private static final int INK = 0xff152920;
    private static final int MUTED = 0xff4c635a;
    private static final int GREEN = 0xff07664f;
    private static final int PALE = 0xffdcf0e7;
    private static final int MAX_SOURCE_CHARS = 60_000;
    private static final int MAX_ENCODED_MESSAGE_CHARS = 64_000;
    private static final int CONTACT_PICK = 1;
    private static final int BUSINESS = 101;
    private static final int STANDARD = 102;
    private static final String WHATSAPP = "com.whatsapp";
    private static final String WHATSAPP_BUSINESS = "com.whatsapp.w4b";
    private static final Uri DEVELOPER_CHAT = Uri.parse("https://wa.me/6285815190050");

    private final Handler timer = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::render;
    private final Runnable automaticDraft = this::openScheduledDraft;
    private ScrollView scroll;
    private LinearLayout setup, session;
    private EditText source, phone, delay;
    private RadioGroup client;
    private CheckBox consent, autoDraft;
    private ProgressBar progress;
    private TextView count, destination, progressText, stageText, preview;
    private Button next, retry, pause, stop;

    private MessageQueue queue;
    private String digits, contactName = "";
    private boolean foreground;
    private boolean awaitingDraftReturn;
    private boolean leftForDraft;
    private boolean showWelcome;
    private DeveloperWelcome welcome;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        showWelcome = state == null;
        if (android.os.Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        buildUi();
        if (state != null) {
            source.setText(state.getString("source", ""));
            phone.setText(state.getString("phone", ""));
            delay.setText(state.getString("delay", "3"));
            client.check(state.getBoolean("business") ? BUSINESS : STANDARD);
            contactName = state.getString("contact", "");
            consent.setChecked(state.getBoolean("consent"));
            autoDraft.setChecked(state.getBoolean("autoDraft"));
            ArrayList<String> messages = state.getStringArrayList("messages");
            if (messages != null) {
                digits = PhoneNumber.internationalDigits(phone.getText().toString());
                if (digits != null && consent.isChecked()) {
                    int seconds = state.getInt("queueDelay");
                    long readyAt = Math.min(state.getLong("readyAt"), SystemClock.elapsedRealtime() + seconds * 1000L);
                    queue = new MessageQueue(messages, seconds, state.getInt("confirmed"),
                            state.getBoolean("hasDraft"), true, readyAt);
                    if (state.getBoolean("stopped")) queue.stop();
                }
            }
        }
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (source.length() <= MAX_SOURCE_CHARS) state.putString("source", source.getText().toString());
        state.putString("phone", phone.getText().toString());
        state.putString("delay", delay.getText().toString());
        state.putString("contact", contactName);
        state.putBoolean("consent", consent.isChecked());
        state.putBoolean("autoDraft", autoDraft.isChecked());
        state.putBoolean("business", client.getCheckedRadioButtonId() == BUSINESS);
        if (queue != null) {
            state.putStringArrayList("messages", new ArrayList<>(queue.messages));
            state.putInt("queueDelay", queue.delaySeconds);
            state.putInt("confirmed", queue.confirmed());
            state.putBoolean("hasDraft", queue.hasDraft());
            state.putBoolean("stopped", queue.isStopped());
            state.putLong("readyAt", queue.readyAt());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        foreground = true;
        if (hasWindowFocus()) clearDraftHandoff();
        render();
        if (showWelcome) {
            showWelcome = false;
            welcome = new DeveloperWelcome(this);
            welcome.show();
        }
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
    protected void onPause() {
        foreground = false;
        timer.removeCallbacks(tick);
        cancelUnattendedDraft();
        super.onPause();
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused) {
            cancelUnattendedDraft();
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

        add(page, label(getString(R.string.app_name), 28, INK, true), 0);
        add(page, label(getString(R.string.tagline), 15, MUTED, false), 4);
        setup = column();
        add(page, setup, 18);

        LinearLayout editor = card(setup, getString(R.string.text_heading), 0);
        source = field(getString(R.string.text_hint), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        source.setMinLines(4);
        source.setMaxLines(7);
        source.setGravity(Gravity.TOP | Gravity.START);
        add(editor, source, 8);
        count = label(getString(R.string.zero_count), 14, MUTED, false);
        add(editor, count, 8);

        LinearLayout recipient = card(setup, getString(R.string.recipient_heading), 12);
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
        Button pick = button(getString(R.string.pick_contact), false);
        pick.setOnClickListener(v -> pickContact());
        add(recipient, pick, 8);

        LinearLayout timing = card(setup, getString(R.string.delay_heading), 12);
        delay = field(getString(R.string.delay_hint), InputType.TYPE_CLASS_NUMBER);
        delay.setSingleLine(true);
        delay.setFilters(new InputFilter[] { new InputFilter.LengthFilter(3) });
        delay.setText("3");
        add(timing, delay, 8);
        add(timing, label(getString(R.string.delay_description), 14, MUTED, false), 7);
        autoDraft = new CheckBox(this);
        autoDraft.setText(R.string.auto_draft);
        autoDraft.setTextColor(INK);
        autoDraft.setTextSize(14);
        autoDraft.setMinHeight(dp(48));
        add(timing, autoDraft, 6);
        add(timing, label(getString(R.string.auto_draft_description), 14, MUTED, false), 2);
        consent = new CheckBox(this);
        consent.setText(getString(R.string.consent));
        consent.setTextColor(INK);
        consent.setTextSize(14);
        consent.setMinHeight(dp(48));
        add(setup, consent, 8);
        Button start = button(getString(R.string.start), true);
        start.setOnClickListener(v -> startQueue());
        add(setup, start, 10);
        addDeveloperFooter();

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
            queue.pause();
            render();
        });
        add(session, pause, 8);
        stop = button(getString(R.string.stop), false);
        stop.setOnClickListener(v -> {
            queue.cancelAutomaticDraft();
            render();
            new AlertDialog.Builder(this).setMessage(R.string.stop_description)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.stop, (dialog, which) -> {
                        queue.stop();
                        render();
                    }).show();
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
            updateCount();
        }));
        phone.addTextChangedListener(watcher(() -> {
            contactName = "";
            consent.setChecked(false);
        }));
        client.setOnCheckedChangeListener((group, id) -> consent.setChecked(false));
        updateCount();
    }

    private void addDeveloperFooter() {
        LinearLayout footer = column();
        footer.setPadding(dp(16), dp(14), dp(16), dp(14));
        footer.setBackground(surface(0xff191815, 18, false));
        TextView version = label(getString(R.string.footer_version), 15, 0xfffaf0da, true);
        version.setGravity(Gravity.CENTER);
        add(footer, version, 0);
        TextView by = label(getString(R.string.footer_developed_by), 13, 0xffd9cdb6, false);
        by.setGravity(Gravity.CENTER);
        add(footer, by, 7);
        Button name = button(getString(R.string.developer_name), false);
        name.setTextColor(DeveloperWelcome.GOLD);
        name.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        name.setTextSize(18);
        name.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x30f0cd78),
                surface(0xff2c2519, 12, false), null));
        name.setOnClickListener(v -> openDeveloperChat());
        add(footer, name, 4);
        Button contact = button(getString(R.string.footer_contact), true);
        contact.setTextColor(0xff0a2d19);
        contact.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_chat, 0, 0, 0);
        contact.setCompoundDrawablePadding(dp(8));
        contact.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x250a2d19),
                surface(0xff25d366, 12, false), null));
        contact.setOnClickListener(v -> openDeveloperChat());
        add(footer, contact, 9);
        TextView copyright = label(getString(R.string.footer_copyright), 12, 0xffd9cdb6, false);
        copyright.setGravity(Gravity.CENTER);
        add(footer, copyright, 9);
        add(setup, footer, 20);
    }

    private void openDeveloperChat() {
        String preferred = isBusiness() ? WHATSAPP_BUSINESS : WHATSAPP;
        String fallback = isBusiness() ? WHATSAPP : WHATSAPP_BUSINESS;
        for (String target : new String[] {preferred, fallback}) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, DEVELOPER_CHAT).setPackage(target));
                return;
            } catch (ActivityNotFoundException | SecurityException ignored) {
                // Try the other supported WhatsApp app when the preferred app cannot handle the link.
            }
        }
        showError(getString(R.string.developer_chat_unavailable));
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
        int seconds;
        try {
            seconds = Integer.parseInt(delay.getText().toString());
            if (seconds < 0 || seconds > 300) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            delay.setError(getString(R.string.bad_delay));
            delay.requestFocus();
            return;
        }
        if (!consent.isChecked()) {
            showError(getString(R.string.need_consent));
            return;
        }
        digits = number;
        queue = new MessageQueue(messages, seconds);
        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(source.getWindowToken(), 0);
        render();
        scroll.post(() -> scroll.smoothScrollTo(0, 0));
        openDraft(false);
    }

    private void advance() {
        if (queue == null || awaitingDraftReturn) return;
        long now = SystemClock.elapsedRealtime();
        switch (queue.stage(now)) {
            case PAUSED:
                queue.resume();
                render();
                break;
            case READY:
                openDraft(false);
                break;
            case DRAFT:
                queue.confirm(now, autoDraft.isChecked());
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
        if (queue == null || !foreground || awaitingDraftReturn) return;
        long now = SystemClock.elapsedRealtime();
        if (queue.stage(now) != (reopen ? MessageQueue.Stage.DRAFT : MessageQueue.Stage.READY)) return;
        Uri uri = new Uri.Builder().scheme("https").authority("wa.me").appendPath(digits)
                .appendQueryParameter("text", queue.current()).build();
        String packageName = isBusiness() ? WHATSAPP_BUSINESS : WHATSAPP;
        awaitingDraftReturn = true;
        leftForDraft = false;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri).setPackage(packageName));
            if (!reopen) queue.opened(now);
            render();
        } catch (ActivityNotFoundException | SecurityException e) {
            awaitingDraftReturn = false;
            leftForDraft = false;
            queue.pause();
            render();
            showError(getString(R.string.open_error, clientName()));
        }
    }

    private void resetQueue() {
        queue = null;
        digits = null;
        awaitingDraftReturn = false;
        leftForDraft = false;
        consent.setChecked(false);
        render();
    }

    private void render() {
        if (setup == null) return;
        timer.removeCallbacks(tick);
        timer.removeCallbacks(automaticDraft);
        setup.setVisibility(queue == null ? View.VISIBLE : View.GONE);
        session.setVisibility(queue != null ? View.VISIBLE : View.GONE);
        if (queue == null) return;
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
                && !queue.hasAutomaticDraft());
        retry.setVisibility(state == MessageQueue.Stage.DRAFT ? View.VISIBLE : View.GONE);
        retry.setEnabled(!awaitingDraftReturn);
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
                stageText.setText(getString(R.string.draft_message, clientName()));
                next.setText(getString(R.string.confirm));
                break;
            case WAITING:
                long remaining = queue.readyAt() - now;
                next.setText(getString(R.string.open_next));
                stageText.setText(getString(R.string.wait_message, (remaining + 999) / 1000));
                if (foreground) timer.postDelayed(tick, (remaining - 1) % 1000 + 1);
                break;
            case PAUSED:
                stageText.setText(getString(R.string.paused_message, clientName()));
                next.setText(getString(R.string.resume));
                break;
            case DONE:
                stageText.setText(getString(R.string.done));
                break;
            case STOPPED:
                stageText.setText(getString(queue.hasDraft() ? R.string.stopped_with_draft : R.string.stopped));
                break;
        }
    }

    private boolean isBusiness() { return client.getCheckedRadioButtonId() == BUSINESS; }
    private String clientName() { return isBusiness() ? getString(R.string.business) : getString(R.string.whatsapp); }
    private void updateCount() { count.setText(getString(R.string.queued_count, MessageQueue.split(source.getText()).size())); }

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
        card.setBackground(surface(Color.WHITE, 18, true));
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
        view.setHint(hint);
        view.setTextColor(INK);
        view.setHintTextColor(MUTED);
        view.setTextSize(15);
        view.setInputType(type);
        view.setMinHeight(dp(48));
        view.setPadding(dp(12), dp(10), dp(12), dp(10));
        view.setBackground(surface(BG, 12, true));
        return view;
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
                new int[] { MUTED, primary ? Color.WHITE : GREEN }));
        android.graphics.drawable.StateListDrawable background = new android.graphics.drawable.StateListDrawable();
        background.addState(new int[] { -android.R.attr.state_enabled }, surface(0xffe5ebe7, 13, false));
        background.addState(new int[0], surface(fill, 13, false));
        view.setBackground(new android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf(primary ? 0x55ffffff : 0x3307664f), background, null));
        return view;
    }

    private GradientDrawable surface(int fill, int radius, boolean border) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(dp(radius));
        if (border) bg.setStroke(dp(1), 0xffd9e8df);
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

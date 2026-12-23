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

    private final Handler timer = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::render;
    private ScrollView scroll;
    private LinearLayout setup, session;
    private EditText source, phone, delay;
    private RadioGroup client;
    private CheckBox consent;
    private ProgressBar progress;
    private TextView count, destination, progressText, stageText, preview;
    private Button next, retry, stop;

    private MessageQueue queue;
    private String digits, contactName = "";
    private boolean foreground;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        if (android.os.Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        buildUi();
        if (state != null) {
            source.setText(state.getString("source", ""));
            phone.setText(state.getString("phone", ""));
            delay.setText(state.getString("delay", "3"));
            client.check(state.getBoolean("business") ? BUSINESS : STANDARD);
            contactName = state.getString("contact", "");
            consent.setChecked(state.getBoolean("consent"));
            ArrayList<String> messages = state.getStringArrayList("messages");
            if (messages != null) {
                digits = PhoneNumber.internationalDigits(phone.getText().toString());
                if (digits != null && consent.isChecked()) {
                    int seconds = state.getInt("queueDelay");
                    long readyAt = Math.min(state.getLong("readyAt"), SystemClock.elapsedRealtime() + seconds * 1000L);
                    queue = new MessageQueue(messages, seconds, state.getInt("confirmed"),
                            state.getBoolean("hasDraft"), true, readyAt);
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
        state.putBoolean("business", client.getCheckedRadioButtonId() == BUSINESS);
        if (queue != null) {
            state.putStringArrayList("messages", new ArrayList<>(queue.messages));
            state.putInt("queueDelay", queue.delaySeconds);
            state.putInt("confirmed", queue.confirmed());
            state.putBoolean("hasDraft", queue.hasDraft());
            state.putLong("readyAt", queue.readyAt());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        foreground = true;
        render();
    }

    @Override
    protected void onPause() {
        foreground = false;
        timer.removeCallbacks(tick);
        super.onPause();
    }

    private void buildUi() {
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        LinearLayout page = column();
        page.setPadding(dp(20), dp(22), dp(20), dp(24));
        scroll.addView(page);
        setContentView(scroll);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            }
            return insets;
        });

        add(page, label("WA Smart Splitter", 28, INK, true), 0);
        add(page, label("Satu baris, satu pesan WhatsApp.", 15, MUTED, false), 4);
        setup = column();
        add(page, setup, 18);

        LinearLayout editor = card(setup, "Teks pesan", 0);
        source = field("Tempel teks di sini", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        source.setMinLines(4);
        source.setMaxLines(7);
        source.setGravity(Gravity.TOP | Gravity.START);
        add(editor, source, 8);
        count = label("0 pesan", 14, MUTED, false);
        add(editor, count, 8);

        LinearLayout recipient = card(setup, "Tujuan", 12);
        client = new RadioGroup(this);
        client.setOrientation(RadioGroup.VERTICAL);
        radio(STANDARD, "WhatsApp");
        radio(BUSINESS, "WhatsApp Business");
        client.check(STANDARD);
        add(recipient, client, 2);
        phone = field("Nomor tujuan, mis. +628123456789", InputType.TYPE_CLASS_PHONE);
        phone.setSingleLine(true);
        phone.setFilters(new InputFilter[] { new InputFilter.LengthFilter(40) });
        add(recipient, phone, 6);
        Button pick = button("Pilih kontak", false);
        pick.setOnClickListener(v -> pickContact());
        add(recipient, pick, 8);

        LinearLayout timing = card(setup, "Jeda antar pesan", 12);
        delay = field("Detik (0–300)", InputType.TYPE_CLASS_NUMBER);
        delay.setSingleLine(true);
        delay.setFilters(new InputFilter[] { new InputFilter.LengthFilter(3) });
        delay.setText("3");
        add(timing, delay, 8);
        add(timing, label("Jeda dimulai setelah Anda menandai pesan sudah dikirim.", 14, MUTED, false), 7);
        consent = new CheckBox(this);
        consent.setText("Penerima setuju menerima rangkaian pesan ini.");
        consent.setTextColor(INK);
        consent.setTextSize(14);
        consent.setMinHeight(dp(48));
        add(setup, consent, 8);
        Button start = button("Mulai", true);
        start.setOnClickListener(v -> startQueue());
        add(setup, start, 10);

        session = card(page, "Antrean pesan", 18);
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
        retry = button("Buka ulang draf", false);
        retry.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage("Buka ulang hanya jika pesan ini belum Anda kirim.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Buka ulang", (dialog, which) -> openDraft(true)).show());
        add(session, retry, 8);
        stop = button("Berhenti", false);
        stop.setOnClickListener(v -> {
            queue.pause();
            render();
        });
        add(session, stop, 8);
        Button reset = button("Kembali ke pengaturan", false);
        reset.setOnClickListener(v -> {
            if (queue.stage(SystemClock.elapsedRealtime()) == MessageQueue.Stage.DONE) {
                resetQueue();
            } else {
                new AlertDialog.Builder(this).setMessage("Akhiri antrean ini dan hapus progresnya?")
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Akhiri", (dialog, which) -> resetQueue()).show();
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

    private void pickContact() {
        try {
            startActivityForResult(new Intent(Intent.ACTION_PICK, Phone.CONTENT_URI), CONTACT_PICK);
        } catch (ActivityNotFoundException e) {
            showError("Pemilih kontak tidak tersedia. Masukkan nomor tujuan secara manual.");
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != CONTACT_PICK || result != RESULT_OK || data == null || data.getData() == null) return;
        Uri selected = data.getData();
        if (!"content".equals(selected.getScheme())) {
            showError("Nomor kontak tidak dapat dibaca. Masukkan nomor tujuan secara manual.");
            return;
        }
        try (Cursor row = getContentResolver().query(selected,
                new String[] { Phone.NUMBER, Phone.NORMALIZED_NUMBER, Phone.DISPLAY_NAME }, null, null, null)) {
            if (row == null || !row.moveToFirst() || row.getString(0) == null) {
                showError("Nomor kontak tidak dapat dibaca. Masukkan nomor tujuan secara manual.");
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
            if (number == null) phone.setError("Tambahkan kode negara, misalnya +62.");
            consent.setChecked(false);
        } catch (IllegalArgumentException | SecurityException e) {
            showError("Kontak tidak dapat diakses. Masukkan nomor tujuan secara manual.");
        }
    }

    private void startQueue() {
        if (source.length() > MAX_SOURCE_CHARS) {
            source.setError("Teks mencapai lebih dari 60.000 karakter. Kurangi isi sebelum memulai.");
            source.requestFocus();
            return;
        }
        List<String> messages = MessageQueue.split(source.getText());
        if (messages.isEmpty()) {
            source.setError("Tempel teks yang berisi setidaknya satu pesan.");
            source.requestFocus();
            return;
        }
        for (int i = 0; i < messages.size(); i++) {
            if (Uri.encode(messages.get(i)).length() > MAX_ENCODED_MESSAGE_CHARS) {
                source.setError("Pesan " + (i + 1) + " terlalu panjang untuk draf tautan. Pecah menjadi beberapa baris.");
                source.requestFocus();
                return;
            }
        }
        String number = PhoneNumber.internationalDigits(phone.getText().toString());
        if (number == null) {
            phone.setError("Masukkan nomor internasional, misalnya +628123456789.");
            phone.requestFocus();
            return;
        }
        int seconds;
        try {
            seconds = Integer.parseInt(delay.getText().toString());
            if (seconds < 0 || seconds > 300) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            delay.setError("Masukkan jeda 0–300 detik.");
            delay.requestFocus();
            return;
        }
        if (!consent.isChecked()) {
            showError("Pastikan penerima setuju sebelum membuka rangkaian pesan.");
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
                queue.confirm(now);
                render();
                break;
            default:
                break;
        }
    }

    private void openDraft(boolean reopen) {
        if (queue == null || !foreground) return;
        long now = SystemClock.elapsedRealtime();
        if (queue.stage(now) != (reopen ? MessageQueue.Stage.DRAFT : MessageQueue.Stage.READY)) return;
        Uri uri = new Uri.Builder().scheme("https").authority("wa.me").appendPath(digits)
                .appendQueryParameter("text", queue.current()).build();
        String packageName = isBusiness() ? "com.whatsapp.w4b" : "com.whatsapp";
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri).setPackage(packageName));
            if (!reopen) queue.opened(now);
            render();
        } catch (ActivityNotFoundException | SecurityException e) {
            showError("Draf tidak dapat dibuka di " + clientName()
                    + ". Periksa pemasangan aplikasi dan coba lagi.");
        }
    }

    private void resetQueue() {
        queue = null;
        digits = null;
        consent.setChecked(false);
        render();
    }

    private void render() {
        if (setup == null) return;
        timer.removeCallbacks(tick);
        setup.setVisibility(queue == null ? View.VISIBLE : View.GONE);
        session.setVisibility(queue != null ? View.VISIBLE : View.GONE);
        if (queue == null) return;
        long now = SystemClock.elapsedRealtime();
        MessageQueue.Stage state = queue.stage(now);
        boolean finished = state == MessageQueue.Stage.DONE;
        int total = queue.messages.size();
        destination.setText((contactName.isEmpty() ? "" : contactName + " · ") + "+" + digits + " · " + clientName());
        progress.setMax(total);
        progress.setProgress(queue.confirmed());
        progress.setContentDescription(queue.confirmed() + " dari " + total + " pesan ditandai sudah dikirim");
        progressText.setText(queue.confirmed() + " dari " + total + " ditandai sudah dikirim");
        preview.setVisibility(finished ? View.GONE : View.VISIBLE);
        if (!finished) preview.setText("Pesan " + (queue.confirmed() + 1) + "\n" + queue.current());
        next.setVisibility(finished ? View.GONE : View.VISIBLE);
        next.setEnabled(state != MessageQueue.Stage.WAITING);
        retry.setVisibility(state == MessageQueue.Stage.DRAFT ? View.VISIBLE : View.GONE);
        stop.setVisibility(!finished && state != MessageQueue.Stage.PAUSED ? View.VISIBLE : View.GONE);
        switch (state) {
            case READY:
                stageText.setText("Siap membuka pesan di " + clientName() + ".");
                next.setText("Buka pesan");
                break;
            case DRAFT:
                stageText.setText("Kirim dari " + clientName() + ", lalu kembali dan tandai pesan ini.");
                next.setText("Tandai sudah dikirim");
                break;
            case WAITING:
                long remaining = queue.readyAt() - now;
                next.setText("Buka pesan berikutnya");
                stageText.setText("Jeda " + ((remaining + 999) / 1000) + " detik");
                if (foreground) timer.postDelayed(tick, (remaining - 1) % 1000 + 1);
                break;
            case PAUSED:
                stageText.setText("Antrean dijeda. Draf yang sudah dibuka tetap ada di " + clientName() + ".");
                next.setText("Lanjutkan antrean");
                break;
            case DONE:
                stageText.setText("Antrean selesai berdasarkan tanda yang Anda berikan.");
                break;
        }
    }

    private boolean isBusiness() { return client.getCheckedRadioButtonId() == BUSINESS; }
    private String clientName() { return isBusiness() ? "WhatsApp Business" : "WhatsApp"; }
    private void updateCount() { count.setText(MessageQueue.split(source.getText()).size() + " pesan siap dipisah"); }

    private void showError(String message) {
        new AlertDialog.Builder(this).setMessage(message).setPositiveButton("OK", null).show();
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

package io.github.wasmartsplitter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.provider.Settings;
import android.text.format.Formatter;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.function.BooleanSupplier;

final class UpdateController {
    private enum Status { IDLE, CHECKING, CURRENT, AVAILABLE, DOWNLOADING, VERIFYING, READY, INSTALLING, FAILED }

    private static final long CACHE_MS = 30 * 60_000L;
    private final Activity activity;
    private final ImageButton button;
    private final BooleanSupplier canPrompt, canInstall, checkpoint;
    private final SignatureGuard.Status integrity;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private volatile UpdateSource source;
    private Status status = Status.IDLE;
    private UpdateSource.Release release;
    private boolean shown, destroyed, autoChecked;
    private long cachedAt;
    private AlertDialog progress;

    UpdateController(Activity activity, ImageButton button, SignatureGuard.Status integrity,
            BooleanSupplier canPrompt, BooleanSupplier canInstall, BooleanSupplier checkpoint) {
        this.activity = activity;
        this.button = button;
        this.integrity = integrity;
        this.canPrompt = canPrompt;
        this.canInstall = canInstall;
        this.checkpoint = checkpoint;
        long lastDownload = activity.getPreferences(0).getLong("downloadedVersionCode", Long.MAX_VALUE);
        if (lastDownload <= BuildConfig.VERSION_CODE) UpdateApkProvider.staged(activity).delete();
    }

    void resume() {
        if (!autoChecked) {
            autoChecked = true;
            long checked = activity.getPreferences(0).getLong("successfulUpdateCheck", 0);
            long age = System.currentTimeMillis() - checked;
            if (valid() && (checked == 0 || age < 0 || age >= CACHE_MS)) check(false);
        }
        if (status == Status.INSTALLING) status = Status.READY;
        if (status == Status.AVAILABLE && !shown && canPrompt.getAsBoolean()) showAvailable();
    }

    void onClick() {
        if (!valid()) {
            message("Pembaruan resmi memerlukan APK release XionManSit dengan sertifikat resmi.");
            return;
        }
        switch (status) {
            case READY: offerInstall(); return;
            case AVAILABLE: showAvailable(); return;
            case CHECKING: case DOWNLOADING: case VERIFYING: case INSTALLING: return;
            case CURRENT:
                if (System.currentTimeMillis() - cachedAt < CACHE_MS) {
                    message("Versi terbaru sudah terpasang atau belum ada rilis resmi yang lebih baru.");
                    return;
                }
                break;
            default: break;
        }
        check(true);
    }

    void destroy() {
        destroyed = true;
        if (progress != null) progress.dismiss();
        UpdateSource running = source;
        if (running != null) running.cancel();
        worker.shutdownNow();
    }

    private boolean valid() { return !BuildConfig.DEBUG && integrity == SignatureGuard.Status.VALID; }

    private void check(boolean manual) {
        if (destroyed || !valid() || status == Status.CHECKING) return;
        status = Status.CHECKING;
        UpdateSource operation = new UpdateSource();
        source = operation;
        worker.execute(() -> {
            try {
                UpdateSource.Release result = operation.latest(activity);
                ui(() -> {
                    if (source != operation) return;
                    source = null;
                    cachedAt = System.currentTimeMillis();
                    activity.getPreferences(0).edit().putLong("successfulUpdateCheck", cachedAt).apply();
                    release = result;
                    status = result == null ? Status.CURRENT : Status.AVAILABLE;
                    button.setImageTintList(ColorStateList.valueOf(result == null ? 0xffaec2b7 : DeveloperWelcome.GOLD));
                    if (result == null && manual) message("Belum ada rilis resmi yang lebih baru.");
                    if (result != null && (manual || !shown) && canPrompt.getAsBoolean()) showAvailable();
                });
            } catch (Exception failure) {
                ui(() -> {
                    if (source != operation) return;
                    source = null;
                    status = Status.FAILED;
                    if (manual) message(explain(failure));
                });
            }
        });
    }

    private void showAvailable() {
        if (release == null || !canPrompt.getAsBoolean()) return;
        shown = true;
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle("Pembaruan tersedia")
                .setMessage("Versi sekarang " + BuildConfig.VERSION_NAME + "\nVersi terbaru " + release.version
                        + "\n" + Formatter.formatShortFileSize(activity, release.length) + "\n\n" + release.notes)
                .setNegativeButton("Nanti saja", null)
                .setPositiveButton("Update sekarang", (d, which) -> download()).create();
        show(dialog);
    }

    private void download() {
        if (!valid() || release == null || status != Status.AVAILABLE) return;
        UpdateSource.Release selected = release;
        UpdateSource operation = new UpdateSource();
        source = operation;
        status = Status.DOWNLOADING;
        LinearLayout view = new LinearLayout(activity);
        view.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(activity.getResources().getDisplayMetrics().density * 20);
        view.setPadding(pad, pad, pad, pad);
        TextView percent = new TextView(activity);
        percent.setText(activity.getString(R.string.update_progress, 0));
        view.addView(percent);
        ProgressBar bar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        view.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        progress = new AlertDialog.Builder(activity).setTitle("Mengunduh APK resmi")
                .setView(view).setCancelable(false)
                .setNegativeButton("Batalkan", (d, w) -> {
                    operation.cancel();
                    source = null;
                    status = Status.AVAILABLE;
                }).create();
        show(progress);
        worker.execute(() -> {
            try {
                operation.download(activity, selected, value -> ui(() -> {
                    if (source != operation) return;
                    bar.setProgress(value);
                    percent.setText(activity.getString(R.string.update_progress, value));
                }), () -> ui(() -> {
                    if (source != operation) return;
                    status = Status.VERIFYING;
                    percent.setText(R.string.update_verifying);
                }));
                ui(() -> {
                    if (source != operation) return;
                    source = null;
                    progress.dismiss();
                    progress = null;
                    status = Status.READY;
                    activity.getPreferences(0).edit().putLong("downloadedVersionCode", selected.code).apply();
                    if (canPrompt.getAsBoolean()) offerInstall();
                });
            } catch (Exception failure) {
                ui(() -> {
                    if (source != operation) return;
                    source = null;
                    progress.dismiss();
                    progress = null;
                    status = Status.AVAILABLE;
                    if (canPrompt.getAsBoolean()) message(explain(failure));
                });
            }
        });
    }

    private void offerInstall() {
        if (!canPrompt.getAsBoolean()) return;
        show(new AlertDialog.Builder(activity).setTitle("Siap dipasang")
                .setMessage("APK telah diverifikasi. Android akan meminta persetujuan Anda sebelum pemasangan.")
                .setNegativeButton("Nanti saja", null)
                .setPositiveButton("Pasang pembaruan", (d, which) -> install()).create());
    }

    private void install() {
        if (!valid() || release == null || status != Status.READY) return;
        if (!canInstall.getAsBoolean() || !checkpoint.getAsBoolean()) {
            message("Selesaikan atau hentikan antrean dan simpan data sebelum memasang pembaruan.");
            return;
        }
        try {
            if (!activity.getPackageManager().canRequestPackageInstalls()) {
                activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + activity.getPackageName())));
                return;
            }
        } catch (RuntimeException error) {
            message("Pengaturan izin pemasangan Android tidak tersedia.");
            return;
        }
        status = Status.VERIFYING;
        UpdateSource.Release selected = release;
        worker.execute(() -> {
            try {
                UpdateSource.validate(activity, UpdateApkProvider.staged(activity), selected, true);
                ui(() -> launchInstaller());
            } catch (Exception failure) {
                UpdateApkProvider.staged(activity).delete();
                ui(() -> {
                    status = Status.AVAILABLE;
                    message(explain(failure));
                });
            }
        });
    }

    private void launchInstaller() {
        if (!canPrompt.getAsBoolean() || !canInstall.getAsBoolean()) {
            status = Status.READY;
            return;
        }
        Intent install = new Intent(Intent.ACTION_INSTALL_PACKAGE).setDataAndType(UpdateApkProvider.uri(activity),
                "application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        ResolveInfo handler = activity.getPackageManager().resolveActivity(install, PackageManager.MATCH_DEFAULT_ONLY);
        if (handler == null || (handler.activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
            status = Status.READY;
            message("Installer sistem Android tidak tersedia.");
            return;
        }
        try {
            status = Status.INSTALLING;
            activity.startActivity(install.setClassName(handler.activityInfo.packageName, handler.activityInfo.name));
        } catch (RuntimeException failure) {
            status = Status.READY;
            message("Installer Android tidak dapat dibuka.");
        }
    }

    private void message(String message) {
        if (canPrompt.getAsBoolean()) show(new AlertDialog.Builder(activity).setMessage(message)
                .setPositiveButton("OK", null).create());
    }

    private void show(AlertDialog dialog) {
        MainActivity.showProtectedDialog(dialog);
        if (dialog.getButton(AlertDialog.BUTTON_POSITIVE) != null) {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(DeveloperWelcome.GOLD);
        }
    }

    private void ui(Runnable action) {
        activity.runOnUiThread(() -> {
            if (!destroyed && !activity.isFinishing() && !activity.isDestroyed()) action.run();
        });
    }

    private String explain(Exception failure) {
        if (failure instanceof IOException && !(failure instanceof java.net.SocketException)
                && !(failure instanceof java.net.SocketTimeoutException)
                && !(failure instanceof javax.net.ssl.SSLException)) {
            String reason = failure.getMessage();
            if (reason != null && reason.endsWith(".")) return reason;
        }
        return "Pembaruan gagal. Periksa koneksi, ruang penyimpanan, dan metadata rilis.";
    }
}

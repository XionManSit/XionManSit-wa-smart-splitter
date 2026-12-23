package io.github.wasmartsplitter;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.storage.StorageManager;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.function.IntConsumer;
import javax.net.ssl.HttpsURLConnection;

final class UpdateSource {
    private static final String API = "https://api.github.com/repos/" + OfficialIdentity.REPOSITORY + "/releases/latest";
    private volatile boolean canceled;
    private volatile HttpsURLConnection connection;

    static final class Release {
        final String version, notes, asset, digest;
        final long code, length;
        final int minSdk;

        Release(String version, String notes, String asset, String digest, long code, long length, int minSdk) {
            this.version = version;
            this.notes = notes;
            this.asset = asset;
            this.digest = digest;
            this.code = code;
            this.length = length;
            this.minSdk = minSdk;
        }
    }

    void cancel() {
        canceled = true;
        HttpsURLConnection active = connection;
        if (active != null) active.disconnect();
    }

    Release latest(Context context) throws Exception {
        String body = text(API, 512_000, true);
        if (body == null) return null;
        JSONObject release = new JSONObject(body);
        if (release.getBoolean("draft") || release.getBoolean("prerelease")) return null;
        String tag = release.getString("tag_name");
        if (!tag.startsWith("v") || UpdatePolicy.version(tag.substring(1)) < 0) return null;
        JSONArray assets = release.getJSONArray("assets");
        JSONObject metadata = new JSONObject(text(asset(assets, tag, "update.json").getString("browser_download_url"), 32_000, false));
        String version = metadata.getString("versionName");
        long code = metadata.getLong("versionCode");
        PackageInfo installed = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
        if (code <= SignatureGuard.code(installed) || UpdatePolicy.version(version) <= UpdatePolicy.version(installed.versionName)) return null;
        if (!UpdatePolicy.isNewer(installed.versionName, version, tag, SignatureGuard.code(installed), code)
                || !metadata.getString("packageId").equals(context.getPackageName())) {
            throw new IOException("Versi, tag atau paket rilis tidak cocok.");
        }
        String name = metadata.getString("apk");
        if (!name.equals("XMS-WA-Smart-V" + version + ".apk")) throw new IOException("Nama APK resmi tidak cocok.");
        String url = metadata.getString("url");
        long length = metadata.getLong("size");
        int minSdk = metadata.getInt("minSdk");
        String digest = metadata.getString("sha256");
        JSONObject apk = asset(assets, tag, name);
        if (!url.equals(apk.getString("browser_download_url")) || length != apk.getLong("size")
                || length <= 0 || length > UpdatePolicy.APK_LIMIT || !UpdatePolicy.isHash(digest)
                || minSdk < 26 || minSdk > Build.VERSION.SDK_INT) throw new IOException("Metadata APK tidak cocok atau Android tidak didukung.");
        String sums = text(asset(assets, tag, "SHA256SUMS").getString("browser_download_url"), 32_000, false);
        if (!digest.equals(UpdatePolicy.findChecksum(sums, name))) throw new IOException("Checksum rilis tidak cocok.");
        String notes = release.optString("body", "");
        return new Release(version, notes.substring(0, Math.min(notes.length(), 3_000)), url, digest, code, length, minSdk);
    }

    private JSONObject asset(JSONArray assets, String tag, String name) throws Exception {
        JSONObject result = null;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject item = assets.getJSONObject(i);
            if (!name.equals(item.optString("name"))) continue;
            if (result != null || !"uploaded".equals(item.optString("state"))
                    || !UpdatePolicy.officialAsset(item.optString("browser_download_url"), tag, name)) {
                throw new IOException("Aset rilis resmi tidak valid.");
            }
            result = item;
        }
        if (result == null) throw new IOException("Rilis belum menyediakan " + name + ".");
        return result;
    }

    void download(Context context, Release release, IntConsumer progress, Runnable verifying) throws Exception {
        File finalFile = UpdateApkProvider.staged(context);
        File temp = File.createTempFile("xms-update-", ".part", context.getCacheDir());
        finalFile.delete();
        try {
            StorageManager storage = context.getSystemService(StorageManager.class);
            if (storage.getAllocatableBytes(storage.getUuidForPath(context.getCacheDir()))
                    < release.length + 1_048_576L) {
                throw new IOException("Ruang penyimpanan tidak mencukupi.");
            }
            HttpsURLConnection web = open(release.asset, false);
            MessageDigest checksum = MessageDigest.getInstance("SHA-256");
            try (InputStream in = web.getInputStream(); FileOutputStream out = new FileOutputStream(temp)) {
                byte[] buffer = new byte[16_384];
                long bytes = 0;
                int percent = -1;
                for (int read; (read = in.read(buffer)) != -1;) {
                    checkCanceled();
                    bytes += read;
                    if (bytes > release.length) throw new IOException("Ukuran unduhan melebihi metadata.");
                    out.write(buffer, 0, read);
                    checksum.update(buffer, 0, read);
                    int value = (int) (bytes * 100 / release.length);
                    if (value != percent) progress.accept(value);
                    percent = value;
                }
                if (bytes != release.length || !release.digest.equals(SignatureGuard.hex(checksum.digest()))) {
                    throw new IOException("Ukuran atau SHA-256 APK tidak cocok.");
                }
                out.getFD().sync();
            } finally {
                close(web);
            }
            checkCanceled();
            verifying.run();
            validate(context, temp, release, false);
            checkCanceled();
            if (!temp.renameTo(finalFile)) throw new IOException("APK gagal disiapkan.");
        } finally {
            temp.delete();
        }
    }

    static void validate(Context context, File file, Release expected, boolean verifyHash) throws Exception {
        if (SignatureGuard.installed(context) != SignatureGuard.Status.VALID || file.length() != expected.length) {
            throw new IOException("Integritas pemasangan atau ukuran APK tidak cocok.");
        }
        PackageInfo installed = context.getPackageManager().getPackageInfo(context.getPackageName(), SignatureGuard.flags());
        PackageInfo apk = context.getPackageManager().getPackageArchiveInfo(file.getAbsolutePath(), SignatureGuard.flags());
        if (apk == null || apk.applicationInfo == null || !context.getPackageName().equals(apk.packageName)
                || SignatureGuard.code(apk) != expected.code || !expected.version.equals(apk.versionName)
                || !UpdatePolicy.isNewer(installed.versionName, apk.versionName, "v" + expected.version,
                        SignatureGuard.code(installed), SignatureGuard.code(apk))
                || expected.minSdk != apk.applicationInfo.minSdkVersion
                || !SignatureGuard.matches(apk)) throw new IOException("Paket, versi, SDK atau sertifikat APK tidak cocok.");
        if (verifyHash) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream stream = new java.io.FileInputStream(file)) {
                byte[] buffer = new byte[16_384];
                for (int read; (read = stream.read(buffer)) != -1;) digest.update(buffer, 0, read);
            }
            if (!expected.digest.equals(SignatureGuard.hex(digest.digest()))) throw new IOException("SHA-256 APK berubah.");
        }
    }

    private String text(String address, int limit, boolean api) throws Exception {
        HttpsURLConnection web = open(address, api);
        if (web == null) return null;
        try (InputStream input = web.getInputStream(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            for (int read; (read = input.read(buffer)) != -1;) {
                checkCanceled();
                if (bytes.size() + read > limit) throw new IOException("Metadata melebihi batas ukuran.");
                bytes.write(buffer, 0, read);
            }
            return bytes.toString(StandardCharsets.UTF_8.name());
        } finally {
            close(web);
        }
    }

    private HttpsURLConnection open(String address, boolean api) throws Exception {
        URL url = new URL(address);
        for (int hops = 0; hops <= 2; hops++) {
            checkCanceled();
            HttpsURLConnection web = (HttpsURLConnection) url.openConnection();
            connection = web;
            web.setInstanceFollowRedirects(false);
            web.setConnectTimeout(10_000);
            web.setReadTimeout(15_000);
            web.setRequestProperty("User-Agent", "XMS-WA-Smart/1.2");
            if (api) web.setRequestProperty("Accept", "application/vnd.github+json");
            try {
                int status = web.getResponseCode();
                if (status == 200) return web;
                if (api && status == 404) { close(web); return null; }
                if (status == 403 || status == 429) throw new IOException("Batas akses GitHub tercapai atau aset tidak dapat diakses.");
                if ((status == 301 || status == 302 || status == 303 || status == 307 || status == 308) && !api) {
                    String location = web.getHeaderField("Location");
                    URI redirect = location == null ? null : url.toURI().resolve(location);
                    if (redirect == null || !UpdatePolicy.allowedRedirect(redirect)) throw new IOException("Tujuan unduhan tidak resmi.");
                    close(web);
                    url = redirect.toURL();
                } else {
                    throw new IOException("GitHub tidak dapat menyediakan aset pembaruan.");
                }
            } catch (Exception error) {
                close(web);
                throw error;
            }
        }
        throw new IOException("Terlalu banyak pengalihan unduhan.");
    }

    private void close(HttpsURLConnection web) {
        web.disconnect();
        if (connection == web) connection = null;
    }

    private void checkCanceled() throws InterruptedIOException {
        if (canceled || Thread.currentThread().isInterrupted()) throw new InterruptedIOException("Unduhan dibatalkan.");
    }
}

package io.github.wasmartsplitter;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import java.security.MessageDigest;
import java.util.Locale;

final class SignatureGuard {
    enum Status { UNCHECKED, VALID, INVALID, ERROR }

    static Status installed(Context context) {
        if (!UpdatePolicy.isHash(BuildConfig.OFFICIAL_CERT_SHA256)) return Status.UNCHECKED;
        try {
            PackageInfo pkg = context.getPackageManager().getPackageInfo(context.getPackageName(), flags());
            return matches(pkg) ? Status.VALID : Status.INVALID;
        } catch (Exception error) {
            return Status.ERROR;
        }
    }

    static int flags() {
        return Build.VERSION.SDK_INT >= 28 ? PackageManager.GET_SIGNING_CERTIFICATES
                : PackageManager.GET_SIGNATURES;
    }

    static long code(PackageInfo pkg) {
        return Build.VERSION.SDK_INT >= 28 ? pkg.getLongVersionCode() : pkg.versionCode;
    }

    static boolean matches(PackageInfo pkg) throws Exception {
        if (pkg == null || !UpdatePolicy.isHash(BuildConfig.OFFICIAL_CERT_SHA256)) return false;
        Signature[] signatures = Build.VERSION.SDK_INT >= 28
                ? (pkg.signingInfo == null ? null : pkg.signingInfo.getApkContentsSigners()) : pkg.signatures;
        return signatures != null && signatures.length == 1 && BuildConfig.OFFICIAL_CERT_SHA256.equals(hex(
                MessageDigest.getInstance("SHA-256").digest(signatures[0].toByteArray())));
    }

    static String hex(byte[] bytes) {
        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) hex.append(String.format(Locale.ROOT, "%02x", value & 0xff));
        return hex.toString();
    }
}

package io.github.wasmartsplitter;

import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class UpdatePolicy {
    static final long APK_LIMIT = 80L * 1024 * 1024;
    private static final Pattern VERSION = Pattern.compile("(0|[1-9][0-9]{0,4})\\.(0|[1-9][0-9]{0,4})(?:\\.(0|[1-9][0-9]{0,4}))?");
    private static final Pattern SHA = Pattern.compile("[0-9a-f]{64}");

    static boolean isHash(String value) { return value != null && SHA.matcher(value).matches(); }

    static boolean isNewer(String current, String candidate, String tag, long oldCode, long newCode) {
        long oldVersion = version(current), newVersion = version(candidate);
        return tag != null && tag.startsWith("v") && oldVersion >= 0 && newVersion >= oldVersion
                && version(tag.substring(1)) == newVersion && newCode > oldCode && newCode <= Integer.MAX_VALUE;
    }

    static long version(String value) {
        if (value == null) return -1;
        Matcher match = VERSION.matcher(value);
        if (!match.matches()) return -1;
        return Long.parseLong(match.group(1)) * 10_000_000_000L + Long.parseLong(match.group(2)) * 100_000L
                + (match.group(3) == null ? 0 : Long.parseLong(match.group(3)));
    }

    static boolean officialAsset(String address, String tag, String name) {
        return address != null && tag != null && tag.startsWith("v") && version(tag.substring(1)) >= 0
                && (name.equals("update.json") || name.equals("SHA256SUMS")
                    || name.matches("XMS-WA-Smart-V[0-9]+\\.[0-9]+(?:\\.[0-9]+)?\\.apk"))
                && address.equals(OfficialIdentity.RELEASES + "/download/" + tag + "/" + name);
    }

    static boolean allowedRedirect(URI target) {
        String host = target.getHost();
        return "https".equals(target.getScheme()) && target.getRawUserInfo() == null
                && (target.getPort() == -1 || target.getPort() == 443)
                && ("release-assets.githubusercontent.com".equals(host)
                    || "objects.githubusercontent.com".equals(host));
    }

    static String findChecksum(String checksums, String apk) {
        String match = null;
        for (String line : checksums.split("\\R")) {
            if (line.length() != 66 + apk.length() || !line.substring(66).equals(apk)) continue;
            if (!(line.startsWith("  ", 64) || line.startsWith(" *", 64))) continue;
            String value = line.substring(0, 64);
            if (!isHash(value) || match != null) return null;
            match = value;
        }
        return match;
    }
}

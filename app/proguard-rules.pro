# XMS WA Smart V1.2.2 — Smart APK Protection V1
# R8: minifyEnabled + shrinkResources aktif pada release (app/build.gradle).
# Aturan keep minimum untuk komponen yang diakses sistem Android.

# Komponen AndroidManifest (activity/service/provider) diakses sistem
# berdasarkan nama kelas — jangan direname.
-keep class io.github.wasmartsplitter.MainActivity { *; }
-keep class io.github.wasmartsplitter.XmsAccessibilityService { *; }
-keep class io.github.wasmartsplitter.UpdateApkProvider { *; }

# Floating controller dibangun dan dikendalikan dari kode;
# pertahankan konstruktor agar R8 tidak membuang kelas yang dipakai panel.
-keep class io.github.wasmartsplitter.FloatingControls { <init>(...); }

# Nilai enum dipakai melalui values()/valueOf().
-keepclassmembers enum io.github.wasmartsplitter.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Catatan mapping: R8 menulis mapping.txt hanya ke direktori build runner
# (app/build/outputs/mapping/release/); tidak pernah dibundel ke APK,
# tidak diunggah ke artifact, dan tidak didistribusikan. Lihat SECURITY-REPORT.
# Jangan tambahkan -printmapping/-applymapping ke path distribusi.
package com.simple.workprofile;

import android.app.Activity;
import android.app.PendingIntent;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.UserManager;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class MainActivity extends Activity {
    private static final int REQUEST_PROVISION = 1;
    private static final int REQUEST_PICK_FILE = 2;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        boolean isWork = dpm.isProfileOwnerApp(getPackageName());
        String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 70, 60, 60);
        layout.setBackgroundColor(Color.parseColor("#121212"));

        // Logo Kodok & Judul Bergaya Rusia
        TextView tvLogo = new TextView(this);
        tvLogo.setText("🐸");
        tvLogo.setTextSize(54);
        tvLogo.setGravity(Gravity.CENTER);
        tvLogo.setPadding(0, 0, 0, 8);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("SЇМРLЄ ШФЯК РЯФҒЇLЄ");
        tvTitle.setTextSize(20);
        tvTitle.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tvTitle.setTextColor(Color.parseColor("#4CAF50"));
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setPadding(0, 0, 0, 30);

        TextView tvMode = new TextView(this);
        tvMode.setText(isWork ? "ЯЦДЙG ДКГЇҒ: ШФЯК РЯФҒЇLЄ" : "ЯЦДЙG ДКГЇҒ: РЄЯSФИДL (ЦГДМД)");
        tvMode.setTextSize(14);
        tvMode.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tvMode.setTextColor(isWork ? Color.parseColor("#00E676") : Color.parseColor("#B0BEC5"));
        tvMode.setPadding(0, 0, 0, 10);

        TextView tvDeviceId = new TextView(this);
        tvDeviceId.setText("ЇD РЄЯДЙGКДГ: " + (androidId != null ? androidId : "ЙЦLL"));
        tvDeviceId.setTextSize(14);
        tvDeviceId.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tvDeviceId.setTextColor(Color.WHITE);
        tvDeviceId.setPadding(0, 0, 0, 30);

        tvStatus = new TextView(this);
        tvStatus.setText("SГДГЦS: SЇДР DЇGЦЙДКДЙ");
        tvStatus.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        tvStatus.setTextColor(Color.parseColor("#FFD54F"));
        tvStatus.setPadding(0, 0, 0, 40);

        Button btnCreate = new Button(this);
        btnCreate.setText("1. БЦДГ ШФЯК РЯФҒЇLЄ");
        btnCreate.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        btnCreate.setOnClickListener(v -> startProvisioning());

        Button btnInstall = new Button(this);
        btnInstall.setText("2. РЇLЇН & ЇЙSГДL ДРК / ЖДРК");
        btnInstall.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        btnInstall.setOnClickListener(v -> openFilePicker());

        Button btnWipe = new Button(this);
        btnWipe.setText("3. НДРЦS ШФЯК РЯФҒЇLЄ");
        btnWipe.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        btnWipe.setOnClickListener(v -> wipeWorkProfile());

        layout.addView(tvLogo);
        layout.addView(tvTitle);
        layout.addView(tvMode);
        layout.addView(tvDeviceId);
        layout.addView(tvStatus);
        layout.addView(btnCreate);
        layout.addView(btnInstall);
        layout.addView(btnWipe);
        setContentView(layout);
    }

    private void startProvisioning() {
        ComponentName admin = new ComponentName(this, AdminReceiver.class);
        Intent intent = new Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE);
        intent.putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME, admin);

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, REQUEST_PROVISION);
        } else {
            Toast.makeText(this, "Perangkat tidak mendukung Work Profile", Toast.LENGTH_SHORT).show();
        }
    }

    private void openFilePicker() {
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(this, AdminReceiver.class);

        if (!dpm.isProfileOwnerApp(getPackageName())) {
            Toast.makeText(this, "Buka aplikasi ini dari tab WORK untuk menginstal!", Toast.LENGTH_LONG).show();
            return;
        }

        // Membuka kunci izin instalasi APK dari luar Play Store secara otomatis
        dpm.clearUserRestriction(admin, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES);
        dpm.clearUserRestriction(admin, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES_GLOBALLY);

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, REQUEST_PICK_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_FILE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                tvStatus.setText("SГДГЦS: МЄМБДСД & МЄМДSДЙG ҒЇLЄ...");
                new Thread(() -> installPackageFromUri(uri)).start();
            }
        }
    }

    private void installPackageFromUri(Uri uri) {
        try {
            PackageInstaller installer = getPackageManager().getPackageInstaller();
            PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(
                    PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            int sessionId = installer.createSession(params);
            PackageInstaller.Session session = installer.openSession(sessionId);

            boolean isSplitArchive = false;
            try (InputStream checkIs = getContentResolver().openInputStream(uri);
                 ZipInputStream zis = new ZipInputStream(new BufferedInputStream(checkIs))) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (!entry.isDirectory() && entry.getName().toLowerCase().endsWith(".apk")) {
                        isSplitArchive = true;
                        break;
                    }
                }
            }

            if (isSplitArchive) {
                try (InputStream is = getContentResolver().openInputStream(uri);
                     ZipInputStream zis = new ZipInputStream(new BufferedInputStream(is))) {
                    ZipEntry entry;
                    int index = 0;
                    while ((entry = zis.getNextEntry()) != null) {
                        if (!entry.isDirectory() && entry.getName().toLowerCase().endsWith(".apk")) {
                            try (OutputStream out = session.openWrite("split_" + (index++) + ".apk", 0, -1)) {
                                byte[] buffer = new byte[8192];
                                int len;
                                while ((len = zis.read(buffer)) != -1) {
                                    out.write(buffer, 0, len);
                                }
                                session.fsync(out);
                            }
                        }
                    }
                }
            } else {
                try (InputStream in = new BufferedInputStream(getContentResolver().openInputStream(uri));
                     OutputStream out = session.openWrite("base.apk", 0, -1)) {
                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = in.read(buffer)) != -1) {
                        out.write(buffer, 0, len);
                    }
                    session.fsync(out);
                }
            }

            Intent intent = new Intent(this, InstallReceiver.class);
            int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
                    : PendingIntent.FLAG_UPDATE_CURRENT;
            PendingIntent pendingIntent = PendingIntent.getBroadcast(this, sessionId, intent, flags);

            session.commit(pendingIntent.getIntentSender());
            session.close();
            runOnUiThread(() -> tvStatus.setText("SГДГЦS: SЄLЄSДЇ DЇКЇЯЇМ КЄ SЇSГЄМ!"));
        } catch (Exception e) {
            runOnUiThread(() -> tvStatus.setText("ЄЯЯФЯ: " + e.getMessage()));
        }
    }

    private void wipeWorkProfile() {
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        if (dpm.isProfileOwnerApp(getPackageName())) {
            dpm.wipeData(0);
        } else {
            Toast.makeText(this, "Jalankan tombol ini dari aplikasi di dalam tab WORK!", Toast.LENGTH_LONG).show();
        }
    }
}

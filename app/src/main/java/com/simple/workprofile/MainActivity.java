package com.simple.workprofile;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQUEST_PROVISION = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 120, 60, 60);

        Button btnCreate = new Button(this);
        btnCreate.setText("1. Buat Work Profile");
        btnCreate.setOnClickListener(v -> startProvisioning());

        Button btnEnableApps = new Button(this);
        btnEnableApps.setText("2. Munculkan WA Business & Super Proxy");
        btnEnableApps.setOnClickListener(v -> enableTargetApps());

        layout.addView(btnCreate);
        layout.addView(btnEnableApps);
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

    private void enableTargetApps() {
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(this, AdminReceiver.class);

        if (dpm.isProfileOwnerApp(getPackageName())) {
            String[] packages = {
                "com.whatsapp.w4b",
                "com.scheler.superproxy"
            };
            for (String pkg : packages) {
                try {
                    dpm.enableSystemApp(admin, pkg);
                } catch (Exception ignored) {
                }
            }
            Toast.makeText(this, "WA Business & Super Proxy berhasil dimunculkan!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Buka aplikasi ini dari tab WORK untuk menekan tombol ini!", Toast.LENGTH_LONG).show();
        }
    }
}

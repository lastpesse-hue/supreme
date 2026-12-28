package com.simple.workprofile;

import android.app.admin.DeviceAdminReceiver;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class AdminReceiver extends DeviceAdminReceiver {
    @Override
    public void onProfileProvisioningComplete(Context context, Intent intent) {
        DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName adminName = new ComponentName(context, AdminReceiver.class);

        dpm.setProfileName(adminName, "Work Profile");
        dpm.setProfileEnabled(adminName);

        String[] packages = {
            "com.whatsapp.w4b",
            "com.scheler.superproxy"
        };

        for (String pkg : packages) {
            try {
                dpm.enableSystemApp(adminName, pkg);
            } catch (Exception ignored) {
            }
        }

        Toast.makeText(context, "Work Profile, WA Business & Super Proxy Siap!", Toast.LENGTH_LONG).show();
    }
}

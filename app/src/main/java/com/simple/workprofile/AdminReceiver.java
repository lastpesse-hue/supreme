package com.simple.workprofile;

import android.app.admin.DeviceAdminReceiver;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.UserManager;
import android.widget.Toast;

public class AdminReceiver extends DeviceAdminReceiver {
    @Override
    public void onProfileProvisioningComplete(Context context, Intent intent) {
        DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName adminName = new ComponentName(context, AdminReceiver.class);

        dpm.setProfileName(adminName, "Work Profile");
        dpm.setProfileEnabled(adminName);

        // Membuka kunci izin instalasi APK luar (Unknown Sources) di Work Profile
        dpm.clearUserRestriction(adminName, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES);
        dpm.clearUserRestriction(adminName, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES_GLOBALLY);

        Toast.makeText(context, "Work Profile & Izin Instalasi Siap!", Toast.LENGTH_LONG).show();
    }
}

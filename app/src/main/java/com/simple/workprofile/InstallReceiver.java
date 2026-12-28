package com.simple.workprofile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.widget.Toast;

public class InstallReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        String msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);

        if (status == PackageInstaller.STATUS_SUCCESS) {
            Toast.makeText(context, "Instalasi Berhasil ke Work Profile!", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(context, "Gagal Instal: " + msg, Toast.LENGTH_LONG).show();
        }
    }
}

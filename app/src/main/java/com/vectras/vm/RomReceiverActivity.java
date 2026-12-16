package com.vectras.vm;

import android.Manifest;
import android.content.ClipData;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.vectras.vm.creator.VMCreatorActivity;
import com.vectras.vm.utils.PermissionUtils;
import com.vectras.vm.utils.UIUtils;

import java.io.File;
import java.util.Locale;

public class RomReceiverActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (PermissionUtils.storagepermission(this, false)) {
            UIUtils.edgeToEdge(this);
            setContentView(R.layout.activity_cqcm);
            UIUtils.setOnApplyWindowInsetsListener(findViewById(R.id.main));
            Button buttonallow = findViewById(R.id.buttonallow);
            buttonallow.setOnClickListener(v -> {
                if (shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    Intent settings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    settings.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(settings);
                    Toast.makeText(getApplicationContext(), getResources().getString(R.string.find_and_allow_access_to_storage_in_settings), Toast.LENGTH_LONG).show();
                } else {
                    ActivityCompat.requestPermissions(RomReceiverActivity.this,
                            new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1000);
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!PermissionUtils.storagepermission(this, false)) return;

        File filesDir = getFilesDir();
        if (!(new File(filesDir, "distro/usr/local/bin/qemu-system-x86_64").exists())
                && !(new File(filesDir, "distro/usr/bin/qemu-system-x86_64").exists())) {
            Toast.makeText(this, getResources().getString(R.string.you_need_to_complete_vectras_vm_setup_before_importing_this_file), Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, SplashActivity.class));
            finish();
            return;
        }

        Intent source = getIntent();
        Uri uri = null;
        if (Intent.ACTION_VIEW.equals(source.getAction())) {
            uri = source.getData();
        } else if (Intent.ACTION_SEND.equals(source.getAction())) {
            uri = source.getParcelableExtra(Intent.EXTRA_STREAM);
        }

        if (uri == null || !"content".equalsIgnoreCase(uri.getScheme())) {
            rejectImport();
            finish();
            return;
        }

        String displayName = getDisplayName(uri);
        if (displayName == null || !displayName.toLowerCase(Locale.ROOT).endsWith(".cvbi")) {
            rejectImport();
            finish();
            return;
        }

        Intent target = new Intent(this, VMCreatorActivity.class);
        target.putExtra("addromnow", "");
        target.putExtra("romextra", "");
        target.putExtra("romname", "");
        target.putExtra("romicon", "");
        target.putExtra("romfilename", displayName);
        target.putExtra("rompath", "");
        target.putExtra("romuri", uri.toString());
        target.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        target.setClipData(ClipData.newUri(getContentResolver(), displayName, uri));
        startActivity(target);
        finish();
    }

    private String getDisplayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) return cursor.getString(index);
            }
        } catch (Exception ignored) {
            // A provider that cannot supply metadata is not trusted for an import.
        }
        return null;
    }

    private void rejectImport() {
        Toast.makeText(this,
                getResources().getString(R.string.format_not_supported_please_select_file_with_format_cvbi),
                Toast.LENGTH_LONG).show();
    }
}
package com.mewmoew22.tekken6shortcut;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.UriPermission;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

// No UI: boots the saved Tekken 6 file in PPSSPP, or asks for it once.
public class MainActivity extends Activity {
    private static final int REQ_PICK = 1001;
    private static final String[] TARGETS = {"org.ppsspp.ppsspp", "org.ppsspp.ppssppgold"};
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("t6", MODE_PRIVATE);
        Uri uri = getSavedUri();
        if (uri != null) {
            launchGame(uri);
            finish();
        } else {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(i, REQ_PICK);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception e) {
                // Keep going.
            }
            prefs.edit().putString("uri", uri.toString()).apply();
            launchGame(uri);
        }
        finish();
    }

    private void launchGame(Uri uri) {
        for (String pkg : TARGETS) {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setClassName(pkg, "org.ppsspp.ppsspp.PpssppActivity");
            i.setData(uri);
            i.putExtra("org.ppsspp.ppsspp.Args", "--pause-menu-exit");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                startActivity(i);
                return;
            } catch (Exception e) {
                // Try the next PPSSPP package.
            }
        }
        Toast.makeText(this, "Install PPSSPP first", Toast.LENGTH_LONG).show();
    }

    private Uri getSavedUri() {
        String s = prefs.getString("uri", null);
        if (s == null) return null;
        Uri uri = Uri.parse(s);
        for (UriPermission p : getContentResolver().getPersistedUriPermissions()) {
            if (p.getUri().equals(uri) && p.isReadPermission()) return uri;
        }
        return null;
    }
}

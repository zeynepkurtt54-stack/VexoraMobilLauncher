package com.vexora.launcher;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String SERVER_IP = "vexorapvp.gamesrv.top";
    private static final String[] VERSIONS = {
            "1.21.11 (Önerilen)",
            "1.21.4",
            "1.20.4",
            "1.16.5",
            "1.8.9 PvP"
    };

    private EditText etUsername;
    private Spinner spinnerVersion;
    private RadioGroup rgLoader;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("VexoraLauncherPrefs", MODE_PRIVATE);

        etUsername = findViewById(R.id.etUsername);
        spinnerVersion = findViewById(R.id.spinnerVersion);
        rgLoader = findViewById(R.id.rgLoader);
        Button btnPlay = findViewById(R.id.btnPlay);
        TextView tvServerInfo = findViewById(R.id.tvServerInfo);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                VERSIONS
        );
        spinnerVersion.setAdapter(adapter);

        etUsername.setText(prefs.getString("username", ""));
        spinnerVersion.setSelection(prefs.getInt("versionIndex", 0));
        int savedLoaderId = prefs.getInt("loaderId", R.id.rbFabric);
        rgLoader.check(savedLoaderId);

        tvServerInfo.setOnClickListener(v -> copyServerIp());

        btnPlay.setOnClickListener(v -> launchGame());
    }

    private void copyServerIp() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Server IP", SERVER_IP));
            Toast.makeText(this, "Sunucu IP kopyalandı: " + SERVER_IP, Toast.LENGTH_SHORT).show();
        }
    }

    private void launchGame() {
        String username = etUsername.getText().toString().trim();
        if (username.isEmpty()) {
            Toast.makeText(this, "Lütfen önce bir oyuncu adı girin!", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedVersion = spinnerVersion.getSelectedItem().toString();
        int checkedId = rgLoader.getCheckedRadioButtonId();
        RadioButton selectedRadio = findViewById(checkedId);
        String loaderName = selectedRadio != null ? selectedRadio.getText().toString() : "Fabric";

        prefs.edit()
                .putString("username", username)
                .putInt("versionIndex", spinnerVersion.getSelectedItemPosition())
                .putInt("loaderId", checkedId)
                .apply();

        copyServerIp();

        PackageManager pm = getPackageManager();
        String[] targetPackages = {
                "git.artdeell.mojo",
                "net.kdt.pojavlaunch",
                "net.kdt.pojavlaunch.debug"
        };

        for (String pkg : targetPackages) {
            Intent launchIntent = pm.getLaunchIntentForPackage(pkg);
            if (launchIntent != null) {
                launchIntent.putExtra("vexora_username", username);
                launchIntent.putExtra("vexora_version", selectedVersion);
                launchIntent.putExtra("vexora_loader", loaderName);
                launchIntent.putExtra("vexora_server", SERVER_IP);
                Toast.makeText(this,
                        selectedVersion + " (" + loaderName + ") başlatılıyor...\nIP kopyalandı: " + SERVER_IP,
                        Toast.LENGTH_LONG).show();
                startActivity(launchIntent);
                return;
            }
        }

        Toast.makeText(this,
                "Cihazda Java mobil istemcisi (MojoLauncher / PojavLauncher) bulunamadı!",
                Toast.LENGTH_LONG).show();
    }
}

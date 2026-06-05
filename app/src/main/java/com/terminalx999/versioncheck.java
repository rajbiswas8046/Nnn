package com.terminalx999;

import android.app.Activity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class versioncheck {
    static {
        System.loadLibrary("amith2");
    }

    private final Activity context;
    public static native String getNativeString(int key);

    private final String appName = getNativeString(2);
    private final String ownerId = getNativeString(1);
    private final String version = getNativeString(3);
    private final String apiUrl = getNativeString(0);

    private boolean updateTriggered = false;

    public versioncheck(Activity context) {
        this.context = context;
    }

    public void startLoop() {
        new Thread(() -> {
            while (!updateTriggered) {
                try {
                    String serverVersion = fetchServerVersion();
                    if (serverVersion != null && !serverVersion.equals(version)) {
                        updateTriggered = true;
                        context.runOnUiThread(() -> {
                            if (context instanceof MainActivity) {
                                MainActivity mainActivity = (MainActivity) context;
                                //mainActivity.showUpdateDialog();
                            }
                        });
                        break;
                    }
                    Thread.sleep(3000);
                } catch (Exception ignored) {}
            }
        }).start();
    }

    private String fetchServerVersion() {
        try {
            String params = "type=init&name=" + appName + "&ownerid=" + ownerId + "&ver=" + version;
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.getOutputStream().write(params.getBytes("UTF-8"));

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) response.append(line);
            reader.close();

            JSONObject json = new JSONObject(response.toString());

            if (!json.getBoolean("success")) {
                // Expected version is returned in message
                return json.getString("message").replace("Invalid version. Expected ", "").trim();
            }
        } catch (Exception ignored) {}
        return version; // still current
    }
}
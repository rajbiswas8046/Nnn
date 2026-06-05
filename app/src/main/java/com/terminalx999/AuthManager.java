package com.terminalx999;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AuthManager {
    public static final String CURRENT_APP_ID = "Kushalsilentcover";
    public static final String SUPABASE_URL = "https://txdgaabillxfgywvfwlx.supabase.co";
    public static final String SUPABASE_KEY = "sb_publishable_oC-5he-T5N_As6AFsVxCSg_aGXniq_v";
    public static final String BACKUP_WEBHOOK = "https://discord.com/api/webhooks/1452295650552320110/sQCsO_rUusEan1EHiarGogDgo8IFMfNB6irrgGbFnxMoyGMgtfJpq9jyo8Z817TF8Nfo";

    private static String activeWebhookUrl = BACKUP_WEBHOOK;
    private Context context;

    public AuthManager(Context context) {
        this.context = context;
    }

    private String getHWID() {
        String androidId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        if (androidId == null || androidId.isEmpty()) androidId = "UNKNOWN_DEVICE";
        return androidId;
    }

    private String sha256(String base) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(base.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private String getPublicIP() {
        try {
            URL url = new URL("https://api.ipify.org");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            int responseCode = connection.getResponseCode();
            if (responseCode == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                return response.toString().trim();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "127.0.0.1";
    }

    private String getCurrentTimeISO() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    private boolean isExpired(String expiryStr) {
        if (expiryStr == null || expiryStr.isEmpty() || expiryStr.equals("null")) return false;
        try {
            String datePart = expiryStr.split("T")[0];
            String[] parts = datePart.split("-");
            if (parts.length >= 3) {
                int year = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]) - 1;
                int day = Integer.parseInt(parts[2]);

                Calendar expiryCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
                expiryCal.set(year, month, day, 0, 0, 0);
                expiryCal.set(Calendar.MILLISECOND, 0);

                Calendar nowCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));

                return nowCal.after(expiryCal);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private String formatExpiry(String expiryStr) {
        if (expiryStr == null || expiryStr.isEmpty() || expiryStr.equals("null")) return "Lifetime";
        try {
            String datePart = expiryStr.split("T")[0];
            String[] parts = datePart.split("-");
            if (parts.length >= 3) {
                int year = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]) - 1;
                int day = Integer.parseInt(parts[2]);

                Calendar cal = Calendar.getInstance();
                cal.set(year, month, day);

                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.US);
                return sdf.format(cal.getTime());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return expiryStr;
    }

    private String httpRequest(String host, String path, String method, JSONObject body) throws Exception {
        URL url = new URL(host + path);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        
        connection.setRequestProperty("apikey", SUPABASE_KEY);
        connection.setRequestProperty("Authorization", "Bearer " + SUPABASE_KEY);
        connection.setRequestProperty("Content-Type", "application/json");

        if (body != null) {
            connection.setDoOutput(true);
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = body.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }
        }

        int responseCode = connection.getResponseCode();
        
        BufferedReader reader;
        if (responseCode >= 200 && responseCode < 300) {
            if (connection.getInputStream() != null) {
                reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            } else {
                return ""; // 204 No Content
            }
        } else {
            if (connection.getErrorStream() != null) {
                reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
            } else {
                throw new Exception("HTTP error code: " + responseCode);
            }
        }

        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        connection.disconnect();

        if (responseCode >= 400) {
            throw new Exception("Supabase Error: " + response.toString());
        }

        return response.toString();
    }

    private void sendDiscordLog(String title, String description, int color, String webhookUrl) {
        new Thread(() -> {
            try {
                String targetWebhook = webhookUrl;
                if (targetWebhook == null || targetWebhook.isEmpty()) {
                    targetWebhook = activeWebhookUrl;
                }
                if (targetWebhook == null || targetWebhook.isEmpty()) return;

                JSONObject embed = new JSONObject();
                embed.put("title", title);
                embed.put("description", description);
                embed.put("color", color);
                
                JSONObject footer = new JSONObject();
                footer.put("text", "Kushal Auth System");
                embed.put("footer", footer);
                embed.put("timestamp", getCurrentTimeISO());

                JSONObject payload = new JSONObject();
                payload.put("username", "Gomu Gomu Logbook");
                payload.put("avatar_url", "https://i.imgur.com/4M34hi2.png");
                JSONArray embeds = new JSONArray();
                embeds.put(embed);
                payload.put("embeds", embeds);

                URL url = new URL(targetWebhook);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                conn.setDoOutput(true);
                
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = payload.toString().getBytes("utf-8");
                    os.write(input, 0, input.length);
                }
                conn.getResponseCode();
                conn.disconnect();
            } catch (Exception ignored) {}
        }).start();
    }

    public UserData login(String username, String password) throws Exception {
        // 1. Maintenance check
        String appInfoResStr = httpRequest(SUPABASE_URL, "/rest/v1/app_info?select=*", "GET", null);
        if (appInfoResStr != null && !appInfoResStr.isEmpty()) {
            try {
                JSONArray arr = new JSONArray(appInfoResStr);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject info = arr.getJSONObject(i);
                    if (info.has("status")) {
                        String status = info.getString("status");
                        if ("Maintenance".equals(status)) {
                            String msg = info.has("message") ? info.getString("message") : "";
                            throw new Exception("Status: Maintenance - " + msg);
                        }
                    }
                }
            } catch (Exception e) {
                if (e.getMessage() != null && e.getMessage().startsWith("Status: Maintenance")) {
                    throw e;
                }
            }
        }

        String currentHWIDStr = getHWID();

        // 2. Blacklist check
        String blacklistResStr = httpRequest(SUPABASE_URL, "/rest/v1/blacklist?hwid=eq." + currentHWIDStr + "&select=*", "GET", null);
        if (blacklistResStr != null && !blacklistResStr.isEmpty()) {
            try {
                JSONArray bl = new JSONArray(blacklistResStr);
                if (bl.length() > 0) {
                    sendDiscordLog("🚫 Ban Evasion",
                        "User **" + username + "** tried to login but is HWID Banned.", 15548997, null);
                    throw new Exception("Status: YOU ARE BANNED.");
                }
            } catch (Exception e) {
                if (e.getMessage() != null && e.getMessage().startsWith("Status: YOU ARE BANNED")) {
                    throw e;
                }
            }
        }

        // 3. Fetch webhook from settings
        String settingsResStr = httpRequest(SUPABASE_URL, "/rest/v1/settings?select=webhook", "GET", null);
        if (settingsResStr != null && !settingsResStr.isEmpty()) {
            try {
                JSONArray arr = new JSONArray(settingsResStr);
                if (arr.length() > 0 && arr.getJSONObject(0).has("webhook")) {
                    String wb = arr.getJSONObject(0).getString("webhook");
                    if (wb != null && !wb.isEmpty() && wb.startsWith("http")) {
                        activeWebhookUrl = wb;
                    }
                }
            } catch (Exception ignored) {}
        }

        // 4. Fetch user by username
        String userResStr = httpRequest(SUPABASE_URL, "/rest/v1/users?username=eq." + username + "&select=*", "GET", null);
        if (userResStr == null || userResStr.isEmpty()) {
            throw new Exception("Error: Could not reach server.");
        }

        JSONArray users;
        try {
            users = new JSONArray(userResStr);
        } catch (Exception e) {
            throw new Exception("Error: Invalid server response.");
        }

        if (users.length() == 0) {
            // New user registration / license redemption flow
            String licenseResStr = httpRequest(SUPABASE_URL, "/rest/v1/licenses?key=eq." + username + "&select=*", "GET", null);
            if (licenseResStr == null || licenseResStr.isEmpty()) {
                throw new Exception("Error: Could not reach server.");
            }
            JSONArray licenses = new JSONArray(licenseResStr);
            if (licenses.length() == 0) {
                throw new Exception("Status: Invalid credentials");
            }
            
            JSONObject license = licenses.getJSONObject(0);
            if (license.has("is_used") && license.getBoolean("is_used")) {
                throw new Exception("Status: Key is already used/registered");
            }
            
            // Calculate expiry date
            String newExpiryStr = null;
            if (license.has("duration_days") && !license.isNull("duration_days")) {
                int days = license.getInt("duration_days");
                Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
                cal.add(Calendar.DAY_OF_YEAR, days);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                newExpiryStr = sdf.format(cal.getTime());
            }
            
            // Insert into users table
            JSONObject newUser = new JSONObject();
            newUser.put("username", username);
            newUser.put("password", sha256(password));
            newUser.put("hwid", currentHWIDStr);
            newUser.put("is_hwid_locked", license.has("is_hwid_locked") ? license.getBoolean("is_hwid_locked") : true);
            if (newExpiryStr != null) {
                newUser.put("expiry_date", newExpiryStr);
            } else {
                newUser.put("expiry_date", JSONObject.NULL);
            }
            JSONArray allowedApps = new JSONArray();
            allowedApps.put(CURRENT_APP_ID);
            newUser.put("allowed_apps", allowedApps);
            newUser.put("ip", getPublicIP());
            newUser.put("last_login", getCurrentTimeISO());
            
            httpRequest(SUPABASE_URL, "/rest/v1/users", "POST", newUser);
            
            // Update licenses table
            JSONObject updateLicense = new JSONObject();
            updateLicense.put("is_used", true);
            updateLicense.put("used_by", username);
            updateLicense.put("used_at", getCurrentTimeISO());
            
            httpRequest(SUPABASE_URL, "/rest/v1/licenses?key=eq." + username, "PATCH", updateLicense);
            
            // Log to Discord
            sendDiscordLog("✅ New User Registered",
                "**" + username + "** successfully redeemed a key and logged in from " + currentHWIDStr, 3066993, null);
            
            // Return successful login
            JSONObject mockResponse = new JSONObject();
            JSONObject mockInfo = new JSONObject();
            mockInfo.put("username", username);
            JSONArray mockSubs = new JSONArray();
            JSONObject mockSub = new JSONObject();
            mockSub.put("subscription", CURRENT_APP_ID);
            mockSub.put("expiry", formatExpiry(newExpiryStr));
            mockSub.put("timeleft", "N/A");
            mockSubs.put(mockSub);
            mockInfo.put("subscriptions", mockSubs);
            mockResponse.put("info", mockInfo);
            
            return new UserData(null, mockResponse);
        }

        JSONObject user = users.getJSONObject(0);

        // Password check (hashed comparison)
        String hashedInput = sha256(password);
        if (!user.has("password") || !user.getString("password").equals(hashedInput)) {
            throw new Exception("Status: Invalid credentials");
        }

        // 5. App access check
        boolean hasApp = false;
        boolean allowedAppsEmpty = true;
        if (user.has("allowed_apps") && !user.isNull("allowed_apps")) {
            JSONArray allowedApps = user.getJSONArray("allowed_apps");
            if (allowedApps.length() > 0) {
                allowedAppsEmpty = false;
                for (int i = 0; i < allowedApps.length(); i++) {
                    if (CURRENT_APP_ID.equals(allowedApps.getString(i))) {
                        hasApp = true;
                        break;
                    }
                }
            }
        }
        if (!allowedAppsEmpty && !hasApp) {
            throw new Exception("Status: Access Denied (You don't own " + CURRENT_APP_ID + ")");
        }

        // 6. HWID check & bind
        String userHWID = "";
        if (user.has("hwid") && !user.isNull("hwid")) {
            userHWID = user.getString("hwid");
        }

        boolean hwidBind = false;
        if (userHWID.isEmpty() || userHWID.equals("null") || userHWID.equals("HWID-Error") || userHWID.equals("SID-Error")) {
            hwidBind = true;
        } else if (!userHWID.equals(currentHWIDStr)) {
            sendDiscordLog("⚠️ HWID Mismatch",
                "**" + username + "** tried logging in from a new PC.\n**Stored:** ||"
                + userHWID + "||\n**Current:** ||" + currentHWIDStr + "||", 16776960, null);
            throw new Exception("Status: HWID Mismatch.");
        }

        // 7. Expiry check
        String expiryDisplay = "Lifetime";
        if (user.has("expiry_date") && !user.isNull("expiry_date")) {
            String expStr = user.getString("expiry_date");
            if (isExpired(expStr)) {
                throw new Exception("Status: Subscription Expired (" + formatExpiry(expStr) + ")");
            }
            expiryDisplay = formatExpiry(expStr);
        }

        // 8. Update user via PATCH
        String currentIP = getPublicIP();
        JSONObject updatePayload = new JSONObject();
        updatePayload.put("ip", currentIP);
        updatePayload.put("last_login", getCurrentTimeISO());
        updatePayload.put("command", JSONObject.NULL);
        if (hwidBind) {
            updatePayload.put("hwid", currentHWIDStr);
        }
        if (allowedAppsEmpty) {
            JSONArray newAllowedApps = new JSONArray();
            newAllowedApps.put(CURRENT_APP_ID);
            updatePayload.put("allowed_apps", newAllowedApps);
        }

        String updatePath = "/rest/v1/users?username=eq." + username;
        httpRequest(SUPABASE_URL, updatePath, "PATCH", updatePayload);

        // 9. Send Discord Log
        sendDiscordLog("🟢 User Logged In",
            "**User:** " + username +
            "\n**App:** " + CURRENT_APP_ID +
            "\n**IP:** ||" + currentIP +
            "||\n**HWID:** ||" + currentHWIDStr +
            "||\n**Expiry:** " + expiryDisplay, 5763719, null);

        // 10. Return UserData
        JSONObject mockResponse = new JSONObject();
        JSONObject mockInfo = new JSONObject();
        mockInfo.put("username", username);
        JSONArray mockSubs = new JSONArray();
        JSONObject mockSub = new JSONObject();
        mockSub.put("subscription", CURRENT_APP_ID);
        mockSub.put("expiry", expiryDisplay);
        mockSubs.put(mockSub);
        mockInfo.put("subscriptions", mockSubs);
        mockResponse.put("info", mockInfo);
        
        return new UserData(context, mockResponse);
    }
}

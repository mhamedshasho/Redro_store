package com.redro.store;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class StoreUpdateWorker extends Worker {
    private static final String CHANNEL = "redro_store_updates";
    private static final String PREFS = "redro_store_notifications";
    private static final String CATALOG = "https://raw.githubusercontent.com/mhamedshasho/Redro_store/main/catalog.json";
    private static final String RELEASE = "https://api.github.com/repos/mhamedshasho/Redro_store/releases/latest";

    public StoreUpdateWorker(@NonNull Context context, @NonNull WorkerParameters params) { super(context, params); }

    @NonNull
    @Override
    public Result doWork() {
        try {
            createChannel();
            checkCatalog();
            checkStoreRelease();
            return Result.success();
        } catch (Exception error) {
            return Result.retry();
        }
    }

    private String fetch(String address) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(12000);
        connection.setRequestProperty("User-Agent", "Redro-Store-Android");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder body = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) body.append(line);
            return body.toString();
        } finally { connection.disconnect(); }
    }

    private void checkCatalog() throws Exception {
        JSONArray apps = new JSONArray(fetch(CATALOG));
        android.content.SharedPreferences prefs = getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean initialized = prefs.getBoolean("catalog_initialized", false);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        for (int i = 0; i < apps.length(); i++) {
            JSONObject app = apps.getJSONObject(i);
            String id = app.optString("id");
            String name = app.optString("name", "Redro app");
            String version = app.optString("version", "1.0") + "|" + app.optString("apkUrl", "") + "|" + app.optString("windowsUrl", "") + "|" + app.optString("windowsPortableUrl", "");
            if (id.isEmpty() || !"available".equals(app.optString("status", "available"))) continue;
            String previous = prefs.getString("app_" + id, null);
            if (initialized && previous == null) notify("new_" + id, "تطبيق جديد في Redro Store", name + " أصبح متاحاً للتنزيل");
            else if (initialized && previous != null && !previous.equals(version)) notify("update_" + id, "تحديث جديد متاح", name + " — الإصدار " + version);
            editor.putString("app_" + id, version);
        }
        editor.putBoolean("catalog_initialized", true).apply();
    }

    private void checkStoreRelease() throws Exception {
        JSONObject release = new JSONObject(fetch(RELEASE));
        String tag = release.optString("tag_name", "");
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("v1\\.0\\.(\\d+)$").matcher(tag);
        if (!matcher.find()) return;
        int latest = Integer.parseInt(matcher.group(1));
        int installed = 1;
        try {
            PackageInfo info;
            if (Build.VERSION.SDK_INT >= 33) info = getApplicationContext().getPackageManager().getPackageInfo(getApplicationContext().getPackageName(), PackageManager.PackageInfoFlags.of(0));
            else info = getApplicationContext().getPackageManager().getPackageInfo(getApplicationContext().getPackageName(), 0);
            installed = (int) info.getLongVersionCode();
        } catch (Exception ignored) { }
        android.content.SharedPreferences prefs = getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (latest > installed && prefs.getInt("store_update_notified", 0) < latest) {
            notify("store_update_" + latest, "تحديث جديد لمتجر Redro", "الإصدار الجديد " + tag + " جاهز للتنزيل");
            prefs.edit().putInt("store_update_notified", latest).apply();
        }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager manager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
            manager.createNotificationChannel(new NotificationChannel(CHANNEL, "Redro Store updates", NotificationManager.IMPORTANCE_DEFAULT));
        }
    }

    private void notify(String key, String title, String message) {
        Context context = getApplicationContext();
        Intent intent = new Intent(context, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pending = PendingIntent.getActivity(context, key.hashCode(), intent, flags);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(context.getApplicationInfo().icon)
            .setContentTitle(title).setContentText(message)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(pending).setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify(key.hashCode(), builder.build());
    }
}
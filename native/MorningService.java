package com.mrstock.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MorningService extends Service {
    private WebView web;
    private boolean posted = false;
    private final Handler h = new Handler(Looper.getMainLooper());

    static void post(Context c, String title, String text) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel("mrstock_morning", "Morning final call", NotificationManager.IMPORTANCE_HIGH));
        }
        Intent open = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        PendingIntent pi = PendingIntent.getActivity(c, 5503, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, "mrstock_morning")
                : new Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true);
        if (Build.VERSION.SDK_INT < 26) b.setPriority(Notification.PRIORITY_HIGH);
        nm.notify(9001, b.build());
    }

    public class Bridge {
        @JavascriptInterface
        public void show(String title, String text) {
            posted = true;
            post(getApplicationContext(), title, text);
            finishSoon();
        }

        @JavascriptInterface
        public void fail() {
            fallback();
        }
    }

    private void fallback() {
        if (!posted) {
            posted = true;
            post(getApplicationContext(), "Mr Stock", "Open the app to see the Bullish/Bearish final call.");
        }
        finishSoon();
    }

    private void finishSoon() {
        h.post(new Runnable() {
            @Override
            public void run() {
                stopSelf();
            }
        });
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void startFg() {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel("mrstock_work", "Preparing final call", NotificationManager.IMPORTANCE_LOW));
        }
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "mrstock_work")
                : new Notification.Builder(this);
        Notification n = b.setContentTitle("Mr Stock")
                .setContentText("Preparing the final call...")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(8, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(8, n);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startFg();
        if (web == null) {
            SharedPreferences sp = getSharedPreferences("mrstock", 0);
            String lang = sp.getString("lang", "en");
            web = new WebView(getApplicationContext());
            WebSettings s = web.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setAllowFileAccess(true);
            s.setAllowFileAccessFromFileURLs(true);
            s.setAllowUniversalAccessFromFileURLs(true);
            s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            web.addJavascriptInterface(new Bridge(), "Android");
            web.setWebViewClient(new WebViewClient());
            web.onResume();
            web.loadUrl("file:///android_asset/public/morning.html?l=" + lang);
            h.postDelayed(new Runnable() {
                @Override
                public void run() {
                    fallback();
                }
            }, 50000);
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        h.removeCallbacksAndMessages(null);
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}

package com.mrstock.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

public class OverlayService extends Service {
    private static final String CH = "mrstock_overlay";
    private WindowManager wm;
    private FrameLayout box;
    private WebView web;
    private WindowManager.LayoutParams lp;

    public class Bridge {
        @JavascriptInterface
        public void close() {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    stopSelf();
                }
            });
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startFg();
        String sym = "nifty";
        String lang = "en";
        if (intent != null) {
            if (intent.getStringExtra("symbol") != null) sym = intent.getStringExtra("symbol");
            if (intent.getStringExtra("lang") != null) lang = intent.getStringExtra("lang");
        }
        String url = "file:///android_asset/public/overlay.html?s=" + sym + "&l=" + lang;
        if (box == null) {
            build(url);
        } else {
            web.loadUrl(url);
        }
        return START_STICKY;
    }

    private void startFg() {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CH, "Floating widget", NotificationManager.IMPORTANCE_LOW));
        }
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CH)
                : new Notification.Builder(this);
        Notification n = b.setContentTitle("Mr Stock")
                .setContentText("Floating widget is running")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(7, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(7, n);
        }
    }

    private void build(String url) {
        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        final float d = getResources().getDisplayMetrics().density;
        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = (int) (16 * d);
        lp.y = (int) (140 * d);

        box = new FrameLayout(this) {
            float sx, sy;
            int ox, oy;
            boolean drag;

            @Override
            public boolean onInterceptTouchEvent(MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) {
                    sx = e.getRawX();
                    sy = e.getRawY();
                    ox = lp.x;
                    oy = lp.y;
                    drag = false;
                } else if (a == MotionEvent.ACTION_MOVE) {
                    if (!drag && (Math.abs(e.getRawX() - sx) > 12 * d || Math.abs(e.getRawY() - sy) > 12 * d)) {
                        drag = true;
                    }
                    if (drag) return true;
                }
                return false;
            }

            @Override
            public boolean onTouchEvent(MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                    lp.x = (int) (ox + e.getRawX() - sx);
                    lp.y = (int) (oy + e.getRawY() - sy);
                    wm.updateViewLayout(this, lp);
                }
                return true;
            }
        };

        web = new WebView(getApplicationContext());
        web.setBackgroundColor(Color.TRANSPARENT);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebViewClient(new WebViewClient());
        web.loadUrl(url);
        box.addView(web, new FrameLayout.LayoutParams((int) (190 * d), (int) (120 * d)));
        wm.addView(box, lp);
    }

    @Override
    public void onDestroy() {
        try {
            if (box != null && wm != null) wm.removeView(box);
        } catch (Exception ignored) {
        }
        if (web != null) web.destroy();
        box = null;
        web = null;
        super.onDestroy();
    }
}

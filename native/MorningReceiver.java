package com.mrstock.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.core.content.ContextCompat;
import java.util.Calendar;
import java.util.TimeZone;

public class MorningReceiver extends BroadcastReceiver {

    static PendingIntent alarmIntent(Context c) {
        Intent i = new Intent(c, MorningReceiver.class);
        i.setAction("com.mrstock.app.MORNING");
        return PendingIntent.getBroadcast(c, 5501, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void schedule(Context c) {
        SharedPreferences sp = c.getSharedPreferences("mrstock", 0);
        if (!sp.getBoolean("morning", false)) return;
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        cal.set(Calendar.HOUR_OF_DAY, sp.getInt("hour", 8));
        cal.set(Calendar.MINUTE, sp.getInt("minute", 45));
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis() + 1000) {
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        while (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY
                || cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        Intent open = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        PendingIntent show = PendingIntent.getActivity(c, 5502, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(cal.getTimeInMillis(), show), alarmIntent(c));
    }

    static void cancel(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(alarmIntent(c));
    }

    @Override
    public void onReceive(Context c, Intent i) {
        SharedPreferences sp = c.getSharedPreferences("mrstock", 0);
        if (!sp.getBoolean("morning", false)) return;
        schedule(c);
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) return;
        try {
            ContextCompat.startForegroundService(c, new Intent(c, MorningService.class));
        } catch (Exception e) {
            MorningService.post(c, "Mr Stock", "Open the app to see the Bullish/Bearish final call.");
        }
    }
}

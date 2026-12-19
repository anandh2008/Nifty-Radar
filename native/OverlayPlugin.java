package com.mrstock.app;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "Overlay")
public class OverlayPlugin extends Plugin {

    @PluginMethod
    public void canDraw(PluginCall call) {
        JSObject o = new JSObject();
        o.put("value", Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(getContext()));
        call.resolve(o);
    }

    @PluginMethod
    public void requestPermission(PluginCall call) {
        Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getContext().getPackageName()));
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(i);
        call.resolve();
    }

    @PluginMethod
    public void show(PluginCall call) {
        Intent i = new Intent(getContext(), OverlayService.class);
        i.putExtra("symbol", call.getString("symbol", "nifty"));
        i.putExtra("lang", call.getString("lang", "en"));
        ContextCompat.startForegroundService(getContext(), i);
        call.resolve();
    }

    @PluginMethod
    public void hide(PluginCall call) {
        getContext().stopService(new Intent(getContext(), OverlayService.class));
        call.resolve();
    }

    @PluginMethod
    public void requestNotif(PluginCall call) {
        if (Build.VERSION.SDK_INT >= 33
                && getContext().checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                && getActivity() != null) {
            ActivityCompat.requestPermissions(getActivity(),
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 4501);
        }
        call.resolve();
    }

    @PluginMethod
    public void scheduleMorning(PluginCall call) {
        Context c = getContext();
        c.getSharedPreferences("mrstock", 0).edit()
                .putBoolean("morning", true)
                .putInt("hour", call.getInt("hour", 8))
                .putInt("minute", call.getInt("minute", 45))
                .putString("lang", call.getString("lang", "en"))
                .apply();
        MorningReceiver.schedule(c);
        call.resolve();
    }

    @PluginMethod
    public void cancelMorning(PluginCall call) {
        Context c = getContext();
        c.getSharedPreferences("mrstock", 0).edit().putBoolean("morning", false).apply();
        MorningReceiver.cancel(c);
        call.resolve();
    }

    @PluginMethod
    public void testMorning(PluginCall call) {
        ContextCompat.startForegroundService(getContext(), new Intent(getContext(), MorningService.class));
        call.resolve();
    }
}

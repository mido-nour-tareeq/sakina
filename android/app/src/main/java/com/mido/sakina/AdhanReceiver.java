package com.mido.sakina;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class AdhanReceiver extends BroadcastReceiver {

    public static final String ACTION_ADHAN = "com.mido.sakina.ADHAN";

    @Override
    public void onReceive(Context ctx, Intent intent) {
        String prayer = intent.getStringExtra("prayer");
        Intent svc = new Intent(ctx, AdhanService.class);
        svc.putExtra("prayer", prayer);
        if (Build.VERSION.SDK_INT >= 26) {
            ctx.startForegroundService(svc);
        } else {
            ctx.startService(svc);
        }
        AdhanScheduler.refresh(ctx);
    }
}

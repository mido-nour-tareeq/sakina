package com.mido.sakina;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AdhanScheduler {

    public static void refresh(Context ctx) {
        new Thread(() -> {
            Calendar today = Calendar.getInstance();
            Calendar tomorrow = (Calendar) today.clone();
            tomorrow.add(Calendar.DAY_OF_MONTH, 1);

            List<PrayerApi.Slot> slots = new ArrayList<>();
            slots.addAll(PrayerApi.fetchForDate(today));
            slots.addAll(PrayerApi.fetchForDate(tomorrow));

            if (slots.isEmpty()) {
                slots = PrayerApi.load(ctx);
            } else {
                PrayerApi.save(ctx, slots);
            }
            schedule(ctx, slots);
        }).start();
    }

    static void schedule(Context ctx, List<PrayerApi.Slot> slots) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        long now = System.currentTimeMillis();

        int code = 100;
        for (PrayerApi.Slot s : slots) {
            Intent i = new Intent(ctx, AdhanReceiver.class);
            i.setAction(AdhanReceiver.ACTION_ADHAN);
            i.putExtra("prayer", s.name);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = PendingIntent.getBroadcast(ctx, code++, i, flags);
            am.cancel(pi);
            if (s.at <= now) continue;
            try {
                if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, s.at, pi);
                } else if (Build.VERSION.SDK_INT >= 23) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, s.at, pi);
                } else {
                    am.setExact(AlarmManager.RTC_WAKEUP, s.at, pi);
                }
            } catch (SecurityException e) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, s.at, pi);
            }
        }
    }
}

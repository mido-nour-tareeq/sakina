package com.mido.sakina;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Fetches Cairo prayer times from the Aladhan API (Egyptian General Authority method) and caches them. */
public class PrayerApi {

    private static final String TAG = "SakinaPrayer";
    private static final String[] NAMES = {"Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"};
    private static final String PREFS = "sakina_times";

    public static class Slot {
        public final String name;
        public final long at;
        Slot(String name, long at) { this.name = name; this.at = at; }
    }

    static List<Slot> fetchForDate(Calendar day) {
        List<Slot> out = new ArrayList<>();
        String date = new SimpleDateFormat("dd-MM-yyyy", Locale.US).format(day.getTime());
        String url = "https://api.aladhan.com/v1/timingsByCity?city=Cairo&country=Egypt&method=5&date=" + date;
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(15000);
            c.setReadTimeout(15000);
            c.setInstanceFollowRedirects(true);
            BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
            r.close();
            c.disconnect();

            JSONObject timings = new JSONObject(sb.toString()).getJSONObject("data").getJSONObject("timings");
            for (String name : NAMES) {
                String hhmm = timings.getString(name).substring(0, 5);
                String[] parts = hhmm.split(":");
                Calendar t = (Calendar) day.clone();
                t.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
                t.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
                t.set(Calendar.SECOND, 0);
                t.set(Calendar.MILLISECOND, 0);
                out.add(new Slot(name, t.getTimeInMillis()));
            }
        } catch (Exception e) {
            Log.w(TAG, "fetch failed: " + e.getMessage());
        }
        return out;
    }

    static void save(Context ctx, List<Slot> slots) {
        StringBuilder sb = new StringBuilder();
        for (Slot s : slots) sb.append(s.name).append('=').append(s.at).append(';');
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("slots", sb.toString()).apply();
    }

    static List<Slot> load(Context ctx) {
        List<Slot> out = new ArrayList<>();
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = p.getString("slots", "");
        if (raw == null || raw.isEmpty()) return out;
        for (String part : raw.split(";")) {
            int i = part.indexOf('=');
            if (i > 0) {
                try { out.add(new Slot(part.substring(0, i), Long.parseLong(part.substring(i + 1)))); }
                catch (NumberFormatException ignored) { }
            }
        }
        return out;
    }
}

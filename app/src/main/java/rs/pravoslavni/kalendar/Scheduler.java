package rs.pravoslavni.kalendar;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public class Scheduler {
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("podsecanja", Context.MODE_PRIVATE);
    }

    static void save(Context c, String json) {
        prefs(c).edit().putString("list", json).apply();
    }

    static JSONArray list(Context c) {
        try { return new JSONArray(prefs(c).getString("list", "[]")); } catch (Exception e) { return new JSONArray(); }
    }

    private static PendingIntent intent(Context c) {
        Intent i = new Intent(c, ReminderReceiver.class);
        return PendingIntent.getBroadcast(c, 7, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static void scheduleNext(Context c) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        am.cancel(intent(c));
        long now = System.currentTimeMillis(), next = Long.MAX_VALUE;
        JSONArray a = list(c);
        for (int i = 0; i < a.length(); i++) {
            long t = a.optJSONObject(i).optLong("t");
            if (t > now && t < next) next = t;
        }
        if (next != Long.MAX_VALUE) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, intent(c));
    }

    static void fireDue(Context c) {
        long now = System.currentTimeMillis();
        long last = prefs(c).getLong("last", now - 6L * 3600_000L);
        JSONArray a = list(c);
        int id = (int) (now / 1000 % 100000);
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            long t = o.optLong("t");
            if (t > last && t <= now + 60_000L && t > now - 12L * 3600_000L) {
                Notifier.show(c, id++, o.optString("title"), o.optString("body"));
            }
        }
        prefs(c).edit().putLong("last", now + 60_000L).apply();
        scheduleNext(c);
    }
}

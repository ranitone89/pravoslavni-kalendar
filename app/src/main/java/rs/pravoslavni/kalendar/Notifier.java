package rs.pravoslavni.kalendar;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

public class Notifier {
    static final String CH = "praznici";

    static void createChannel(Context c) {
        NotificationChannel ch = new NotificationChannel(CH, "Podsećanja na praznike", NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription("Podsećanja na crvena slova, praznike, postove i zadušnice");
        c.getSystemService(NotificationManager.class).createNotificationChannel(ch);
    }

    static boolean allowed(Context c) {
        return c.getSystemService(NotificationManager.class).areNotificationsEnabled();
    }

    static void show(Context c, int id, String title, String body) {
        createChannel(c);
        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(c, CH)
                .setSmallIcon(R.drawable.ic_notif)
                .setColor(0xFF8E0F17)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        try { c.getSystemService(NotificationManager.class).notify(id, n); } catch (SecurityException ignored) {}
    }
}

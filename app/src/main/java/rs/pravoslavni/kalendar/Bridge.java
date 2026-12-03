package rs.pravoslavni.kalendar;

import android.content.Context;
import android.webkit.JavascriptInterface;

public class Bridge {
    private final Context ctx;
    Bridge(Context c) { ctx = c.getApplicationContext(); }

    @JavascriptInterface
    public void setReminders(String json) {
        Scheduler.save(ctx, json);
        Scheduler.scheduleNext(ctx);
    }

    @JavascriptInterface
    public boolean notificationsAllowed() { return Notifier.allowed(ctx); }
}

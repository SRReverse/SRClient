package mobi.square.sr.android.statistics;

import com.google.android.gms.analytics.HitBuilders;
import com.google.android.gms.analytics.Tracker;
import mobi.sr.game.statistics.GoogleAnalitycsBase;

/* JADX INFO: loaded from: classes.dex */
public class GoogleAnalyticsAndroidImpl extends GoogleAnalitycsBase {
    private final Tracker tracker;

    public GoogleAnalyticsAndroidImpl(Tracker tracker) {
        this.tracker = tracker;
    }

    @Override // mobi.sr.game.statistics.GoogleAnalitycsBase
    public void submitEvent(String category, String action) {
        this.tracker.send(new HitBuilders.EventBuilder().setCategory(category).setAction(action).build());
    }

    @Override // mobi.sr.game.statistics.GoogleAnalitycsBase
    public void submitScreen(String screen) {
        this.tracker.setScreenName(screen);
        this.tracker.send(new HitBuilders.ScreenViewBuilder().build());
    }

    @Override // mobi.sr.game.statistics.GoogleAnalitycsBase
    public void submitException(String desc) {
        this.tracker.send(new HitBuilders.ExceptionBuilder().setDescription(desc).build());
    }
}

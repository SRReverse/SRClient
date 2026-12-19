package mobi.square.sr.android;

import android.app.Application;
import android.content.Context;
import androidx.multidex.MultiDex;
import com.facebook.appevents.AppEventsLogger;
import com.google.android.gms.analytics.GoogleAnalytics;
import com.google.android.gms.analytics.Tracker;
import com.vk.sdk.VKSdk;
import mobi.square.sr.android.statistics.FbAndroidImpl;
import mobi.square.sr.android.statistics.GoogleAnalyticsAndroidImpl;
import mobi.sr.game.statistics.Statistics;

/* JADX INFO: loaded from: classes.dex */
public class AndroidApplication extends Application {
    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        VKSdk.customInitialize(this, getResources().getInteger(R.integer.com_vk_sdk_AppId), getResources().getString(R.string.vk_api_version));
        AppEventsLogger.activateApp((Application) this);
        AppEventsLogger logger = AppEventsLogger.newLogger(this);
        FbAndroidImpl fbImpl = new FbAndroidImpl(logger);
        Statistics.setFbImplementation(fbImpl);
        GoogleAnalytics analytics = GoogleAnalytics.getInstance(this);
//        analytics.initialize();
        Tracker tracker = analytics.newTracker(0);
        tracker.enableAutoActivityTracking(true);
        GoogleAnalyticsAndroidImpl gaImpl = new GoogleAnalyticsAndroidImpl(tracker);
        Statistics.setGaImplementation(gaImpl);
        Statistics.setIsActive(true);
    }

    @Override // android.content.ContextWrapper
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }
}

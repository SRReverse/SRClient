package mobi.square.sr.android.platform.v2;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import mobi.square.android.IActivityResultHandler;
import mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl;
import mobi.square.sr.android.platform.v2.cdn.CdnAndroidImpl;
import mobi.square.sr.android.platform.v2.cdn.ExpansionAndroidImpl;
import mobi.square.sr.android.platform.v2.content.PlatformContentApiImpl;
import mobi.square.sr.android.platform.v2.social.FbPlatformSocialApi;
import mobi.square.sr.android.platform.v2.social.GpgsPlatformSocialApi;
import mobi.square.sr.android.platform.v2.social.OkPlatformSocialApi;
import mobi.square.sr.android.platform.v2.social.VkPlatformSocialApi;
import mobi.square.sr.android.platform.v2.system.PlatformSystemApiImpl;
import mobi.sr.game.platform.v2.PlatformApiBase;
import mobi.sr.game.platform.v2.bank.IPlatformBankApi;
import mobi.sr.game.platform.v2.cdn.ICdnPlatformImp;
import mobi.sr.game.platform.v2.cdn.IExpansionPlatformImpl;
import mobi.sr.game.platform.v2.content.PlatformContentApi;
import mobi.sr.game.platform.v2.system.IPlatformSystemApi;

/* JADX INFO: loaded from: classes2.dex */
public class PlatformApiImpl extends PlatformApiBase implements IActivityResultHandler, Disposable {
    private static final String TAG = "PlatformApiImpl";
    private Activity activity;
    private CdnAndroidImpl cdnAndroid;
    private ExpansionAndroidImpl expansionAndroid;
    private FbPlatformSocialApi fbPlatformSocialApi;
    private GpgsPlatformSocialApi gpgsPlatformSocialApi;
    private OkPlatformSocialApi okPlatformSocialApi;
    private PlatformBankApiImpl platformBankApi;
    private PlatformContentApiImpl platformContentApi;
    private PlatformSystemApiImpl platformSystemApi;
    private VkPlatformSocialApi vkPlatformSocialApi;

    public PlatformApiImpl(Activity activity, AndroidPlatformApiConfig config) {
        super(config);
        this.activity = activity;
        this.gpgsPlatformSocialApi = new GpgsPlatformSocialApi(activity, config);
        this.okPlatformSocialApi = new OkPlatformSocialApi(activity, config);
        this.vkPlatformSocialApi = new VkPlatformSocialApi(this, activity, config);
        this.fbPlatformSocialApi = new FbPlatformSocialApi(activity, config);
        addPlatformSocialApi(this.gpgsPlatformSocialApi);
        addPlatformSocialApi(this.okPlatformSocialApi);
        addPlatformSocialApi(this.vkPlatformSocialApi);
        addPlatformSocialApi(this.fbPlatformSocialApi);
        this.platformSystemApi = new PlatformSystemApiImpl(activity);
        this.platformBankApi = new PlatformBankApiImpl(activity, config);
        this.cdnAndroid = new CdnAndroidImpl(activity.getApplicationContext());
        this.expansionAndroid = new ExpansionAndroidImpl(activity.getApplicationContext());
        this.platformContentApi = new PlatformContentApiImpl(activity);
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public IPlatformBankApi getIPlatformBankApi() {
        return this.platformBankApi;
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public IPlatformSystemApi getPlatformSystemApi() {
        return this.platformSystemApi;
    }

    @Override // mobi.square.android.IActivityResultHandler
    public boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        return this.platformContentApi.handleActivityResult(requestCode, resultCode, data) || this.platformBankApi.handleActivityResult(requestCode, resultCode, data) || this.gpgsPlatformSocialApi.handleActivityResult(requestCode, resultCode, data) || this.okPlatformSocialApi.handleActivityResult(requestCode, resultCode, data) || this.vkPlatformSocialApi.handleActivityResult(requestCode, resultCode, data) || this.fbPlatformSocialApi.handleActivityResult(requestCode, resultCode, data);
    }

    public void processPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (this.platformContentApi.handleRequestPermissionsResult(requestCode, permissions, grantResults)) {
        }
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public void openUrl(String url) {
        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(url));
        this.activity.startActivity(intent);
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public ICdnPlatformImp getCdnImplementation() {
        return this.cdnAndroid;
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public IExpansionPlatformImpl getExpansionImplementation() {
        return this.expansionAndroid;
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public PlatformContentApi getContentApi() {
        return this.platformContentApi;
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public boolean isTelegramInstalled() {
        PackageManager mgr = this.activity.getPackageManager();
        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("tg://resolve"));
        List<ResolveInfo> list = mgr.queryIntentActivities(intent, 65536);
        return list.size() > 0;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.gpgsPlatformSocialApi.dispose();
        this.platformBankApi.dispose();
    }
}

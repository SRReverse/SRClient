package mobi.square.sr.android;

import android.content.Intent;
import android.os.Bundle;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.badlogic.gdx.backends.android.AndroidEventListener;
import mobi.square.sr.android.platform.v2.AndroidPlatformApiConfig;
import mobi.square.sr.android.platform.v2.PlatformApiImpl;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRParams;

/* JADX INFO: loaded from: classes2.dex */
public class AndroidLauncher extends com.badlogic.gdx.backends.android.AndroidApplication {
    private static final String TAG = "AndroidLauncher";
    private PlatformApiImpl platformApi;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String key = getIntent().getStringExtra("key");
        if (key != null && key.startsWith("INVITED_BY")) {
            SRParams.setInvitedBy(key);
        }
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.r = 5;
        config.g = 6;
        config.b = 5;
        config.a = 0;
        config.depth = 4;
        config.numSamples = 0;
        config.useImmersiveMode = true;
        config.useAccelerometer = true;
        config.useCompass = false;
        config.useGyroscope = true;
        config.maxSimultaneousSounds = 32;
        SRConfig.IOS = false;
        AndroidPlatformApiConfig platformApiConfig = new AndroidPlatformApiConfig();
        platformApiConfig.debug = false;
        platformApiConfig.vkGameCommunityId = SRConfig.VK_SUPER_RACING_COMMUNITY_ID;
        platformApiConfig.vkGameCommunityUrl = SRConfig.VK_SUPER_RACING_COMMUNITY_URL;
        platformApiConfig.vkSocialCommunityId = SRConfig.VK_GAMES_COMMUNITY_ID;
        platformApiConfig.vkSocialCommunityUrl = SRConfig.VK_GAMES_COMMUNITY_URL;
        this.platformApi = new PlatformApiImpl(this, platformApiConfig);
        SRGame game = new SRGame(this.platformApi);
        addAndroidEventListener(new AndroidEventListener() { // from class: mobi.square.sr.android.AndroidLauncher.1
            @Override // com.badlogic.gdx.backends.android.AndroidEventListener
            public void onActivityResult(int requestCode, int resultCode, Intent data) {
                if (AndroidLauncher.this.platformApi != null) {
                    AndroidLauncher.this.platformApi.handleActivityResult(requestCode, resultCode, data);
                }
            }
        });
        initialize(game, config);
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        this.platformApi.processPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override // com.badlogic.gdx.backends.android.AndroidApplication, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (this.platformApi != null) {
            this.platformApi.dispose();
            this.platformApi = null;
        }
    }
}

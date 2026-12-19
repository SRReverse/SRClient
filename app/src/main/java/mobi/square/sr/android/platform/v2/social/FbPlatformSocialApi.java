package mobi.square.sr.android.platform.v2.social;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.Profile;
import com.facebook.internal.Utility;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
import java.util.Arrays;
import mobi.square.android.IActivityResultHandler;
import mobi.square.common.social.SocialType;
import mobi.square.sr.android.platform.v2.AndroidPlatformApiConfig;
import mobi.sr.game.platform.v2.GdxLoginResultHandler;
import mobi.sr.game.platform.v2.PlatformApiErrorCode;
import mobi.sr.game.platform.v2.PlatformApiException;
import mobi.sr.game.platform.v2.social.PlatformSocialApiBase;
import mobi.sr.game.platform.v2.social.SocialData;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class FbPlatformSocialApi extends PlatformSocialApiBase implements IActivityResultHandler {
    private Activity activity;
    private CallbackManager callbackManager;
    private AndroidPlatformApiConfig config;

    public FbPlatformSocialApi(Activity activity, AndroidPlatformApiConfig config) {
        super(SocialType.FB, config);
        this.activity = activity;
        this.config = config;
        this.callbackManager = CallbackManager.Factory.create();
        LoginManager.getInstance().registerCallback(this.callbackManager, new FacebookCallback<LoginResult>() { // from class: mobi.square.sr.android.platform.v2.social.FbPlatformSocialApi.1
            @Override // com.facebook.FacebookCallback
            public void onSuccess(LoginResult loginResult) {
                FbPlatformSocialApi.this.onLogin(loginResult);
            }

            @Override // com.facebook.FacebookCallback
            public void onCancel() {
                FbPlatformSocialApi.this.notifyLoginCancel();
            }

            @Override // com.facebook.FacebookCallback
            public void onError(FacebookException error) {
                FbPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED));
                System.out.print("LOGIN ERROR: " + error.getMessage());
            }
        });
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void login(GdxLoginResultHandler handler) {
        if (startLoginAction(handler)) {
            login();
        }
    }

    private void login() {
        LoginManager.getInstance().logInWithReadPermissions(this.activity, Arrays.asList("public_profile"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onLogin(LoginResult loginResult) {
        AccessToken.setCurrentAccessToken(loginResult.getAccessToken());
        AccessToken accessToken = AccessToken.getCurrentAccessToken();
        Utility.getGraphMeRequestWithCacheAsync(accessToken.getToken(), new Utility.GraphMeRequestWithCacheCallback() { // from class: mobi.square.sr.android.platform.v2.social.FbPlatformSocialApi.2
            @Override // com.facebook.internal.Utility.GraphMeRequestWithCacheCallback
            public void onSuccess(JSONObject userInfo) {
                String id = userInfo.optString("id");
                if (id != null) {
                    String link = userInfo.optString("link");
                    Profile profile = new Profile(id, userInfo.optString("first_name"), userInfo.optString("middle_name"), userInfo.optString("last_name"), userInfo.optString("name"), link != null ? Uri.parse(link) : null);
                    Profile.setCurrentProfile(profile);
                    FbPlatformSocialApi.this.completeLogin();
                }
            }

            @Override // com.facebook.internal.Utility.GraphMeRequestWithCacheCallback
            public void onFailure(FacebookException error) {
                FbPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED));
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void completeLogin() {
        AccessToken accessToken = AccessToken.getCurrentAccessToken();
        SocialData socialData = new SocialData();
        Profile profile = Profile.getCurrentProfile();
        socialData.setSocialType(SocialType.FB);
        socialData.setToken(accessToken.getToken());
        socialData.setId(profile.getId());
        socialData.setName(profile.getFirstName() + StringUtils.SPACE + profile.getLastName());
        socialData.setAvatarUrl(profile.getProfilePictureUri(200, 200).toString());
        notifyLoginSuccess(socialData);
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void checkValidLoggedIn(SocialData socialData, GdxLoginResultHandler handler) {
        if (startLoginAction(handler)) {
            if (!checkSocialData(socialData) || AccessToken.getCurrentAccessToken() == null || AccessToken.getCurrentAccessToken().isExpired()) {
                login();
                return;
            }
            AccessToken token = AccessToken.getCurrentAccessToken();
            if (token != null && socialData.getToken().equals(token.getToken())) {
                notifyLoginSuccess(socialData);
            } else {
                login();
            }
        }
    }

    private static boolean checkSocialData(SocialData socialData) {
        return (socialData == null || socialData.getSocialType() != SocialType.FB || socialData.getToken() == null || socialData.getId() == null || socialData.getName() == null) ? false : true;
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isAvailableJoinToGameCommunity() {
        return true;
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void goToGameCommunity() throws PlatformApiException {
        try {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(getConfig().fbSocialCommunityUrl));
            this.activity.startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            if (getConfig().debug) {
                ex.printStackTrace();
            }
            throw new PlatformApiException(PlatformApiErrorCode.FAILED_PERFORM_ACTION, false, (Throwable) ex);
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isLoggedIn() {
        return (AccessToken.getCurrentAccessToken() == null || AccessToken.getCurrentAccessToken().isExpired()) ? false : true;
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void logout() {
        LoginManager.getInstance().logOut();
    }

    @Override // mobi.square.android.IActivityResultHandler
    public boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        return this.callbackManager.onActivityResult(requestCode, resultCode, data);
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase
    public AndroidPlatformApiConfig getConfig() {
        return this.config;
    }
}

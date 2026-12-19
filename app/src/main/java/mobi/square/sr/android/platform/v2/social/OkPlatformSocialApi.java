package mobi.square.sr.android.platform.v2.social;

import android.app.Activity;
import android.content.Intent;
import android.os.AsyncTask;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import mobi.square.android.IActivityResultHandler;
import mobi.square.common.social.SocialType;
import mobi.square.common.util.SquareUtils;
import mobi.square.sr.android.R;
import mobi.sr.game.platform.v2.GdxLoginResultHandler;
import mobi.sr.game.platform.v2.PlatformApiConfig;
import mobi.sr.game.platform.v2.PlatformApiErrorCode;
import mobi.sr.game.platform.v2.PlatformApiException;
import mobi.sr.game.platform.v2.social.PlatformSocialApiBase;
import mobi.sr.game.platform.v2.social.SocialData;
import org.json.JSONException;
import org.json.JSONObject;
import ru.ok.android.sdk.Odnoklassniki;
import ru.ok.android.sdk.OkListener;
import ru.ok.android.sdk.OkRequestMode;
import ru.ok.android.sdk.Shared;
import ru.ok.android.sdk.util.OkAuthType;
import ru.ok.android.sdk.util.OkScope;

/* JADX INFO: loaded from: classes2.dex */
public class OkPlatformSocialApi extends PlatformSocialApiBase implements IActivityResultHandler {
    private Activity activity;
    private volatile boolean isLoggedIn;
    private Odnoklassniki odnoklassniki;

    public OkPlatformSocialApi(Activity activity, PlatformApiConfig config) {
        super(SocialType.OK, config);
        this.activity = activity;
        this.isLoggedIn = false;
        this.odnoklassniki = Odnoklassniki.createInstance(activity, activity.getString(R.string.ok_app_id), activity.getString(R.string.ok_app_key));
        this.odnoklassniki.checkValidTokens(new OkListener() { // from class: mobi.square.sr.android.platform.v2.social.OkPlatformSocialApi.1
            @Override // ru.ok.android.sdk.OkListener
            public void onSuccess(JSONObject json) {
                OkPlatformSocialApi.this.isLoggedIn = true;
            }

            @Override // ru.ok.android.sdk.OkListener
            public void onError(String error) {
                OkPlatformSocialApi.this.isLoggedIn = false;
            }
        });
    }

    private static boolean checkOkSocialData(SocialData socialData) {
        return (socialData == null || socialData.getSocialType() != SocialType.OK || socialData.getToken() == null || socialData.getId() == null || socialData.getName() == null || socialData.getAvatarUrl() == null) ? false : true;
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void login(GdxLoginResultHandler handler) {
        if (startLoginAction(handler)) {
            okLogin();
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void checkValidLoggedIn(SocialData socialData, GdxLoginResultHandler handler) {
        if (startLoginAction(handler)) {
            okCheckValidLoggedIn(socialData);
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isLoggedIn() {
        return this.isLoggedIn;
    }

    private void okLogin() {
        this.odnoklassniki.requestAuthorization(this.activity, this.activity.getString(R.string.ok_redirect_url), OkAuthType.ANY, OkScope.VALUABLE_ACCESS);
    }

    private void okCheckValidLoggedIn(final SocialData socialData) {
        if (!checkOkSocialData(socialData)) {
            okLogin();
        } else {
            this.odnoklassniki.checkValidTokens(new OkListener() { // from class: mobi.square.sr.android.platform.v2.social.OkPlatformSocialApi.2
                @Override // ru.ok.android.sdk.OkListener
                public void onSuccess(JSONObject json) {
                    try {
                        OkPlatformSocialApi.this.isLoggedIn = true;
                        String accessToken = json.getString("access_token");
                        String loggedInUser = SquareUtils.unquote(json.getString(Shared.PARAM_LOGGED_IN_USER));
                        if (!socialData.getToken().equals(accessToken) || !socialData.getId().equals(loggedInUser)) {
                            OkPlatformSocialApi.this.odnoklassniki.requestAuthorization(OkPlatformSocialApi.this.activity, OkPlatformSocialApi.this.activity.getString(R.string.ok_redirect_url), OkAuthType.ANY, OkScope.VALUABLE_ACCESS);
                        } else {
                            OkPlatformSocialApi.this.loadOkUserInfo(accessToken);
                        }
                    } catch (JSONException ex) {
                        if (OkPlatformSocialApi.this.getConfig().debug) {
                            ex.printStackTrace();
                        }
                        OkPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED, false, (Throwable) ex));
                    }
                }

                @Override // ru.ok.android.sdk.OkListener
                public void onError(String error) {
                    OkPlatformSocialApi.this.isLoggedIn = false;
                    OkPlatformSocialApi.this.odnoklassniki.requestAuthorization(OkPlatformSocialApi.this.activity, OkPlatformSocialApi.this.activity.getString(R.string.ok_redirect_url), OkAuthType.ANY, OkScope.VALUABLE_ACCESS);
                }
            });
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void logout() {
        this.isLoggedIn = false;
        this.odnoklassniki.clearTokens();
    }

    @Override // mobi.square.android.IActivityResultHandler
    public boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (!Odnoklassniki.getInstance().isActivityRequestOAuth(requestCode)) {
            return false;
        }
        Odnoklassniki.getInstance().onAuthActivityResult(requestCode, resultCode, data, new OkListener() { // from class: mobi.square.sr.android.platform.v2.social.OkPlatformSocialApi.3
            @Override // ru.ok.android.sdk.OkListener
            public void onSuccess(JSONObject json) {
                OkPlatformSocialApi.this.isLoggedIn = true;
                try {
                    String accessToken = json.getString("access_token");
                    OkPlatformSocialApi.this.loadOkUserInfo(accessToken);
                } catch (JSONException ex) {
                    if (OkPlatformSocialApi.this.getConfig().debug) {
                        ex.printStackTrace();
                    }
                    OkPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED, false, (Throwable) ex));
                }
            }

            @Override // ru.ok.android.sdk.OkListener
            public void onError(String error) {
                OkPlatformSocialApi.this.isLoggedIn = false;
                OkPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED, false, error));
            }
        });
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r0v0, types: [mobi.square.sr.android.platform.v2.social.OkPlatformSocialApi$4] */
    public void loadOkUserInfo(final String accessToken) {
        new OkGetCurrentUserTask() { // from class: mobi.square.sr.android.platform.v2.social.OkPlatformSocialApi.4
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // mobi.square.sr.android.platform.v2.social.OkPlatformSocialApi.OkGetCurrentUserTask, android.os.AsyncTask
            public void onPostExecute(String result) {
                if (result == null) {
                    OkPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED));
                    return;
                }
                try {
                    JSONObject response = new JSONObject(result);
                    SocialData socialData = new SocialData();
                    socialData.setSocialType(SocialType.OK);
                    socialData.setToken(accessToken);
                    socialData.setId(response.getString("uid"));
                    socialData.setName(response.getString("name"));
                    socialData.setAvatarUrl(response.getString("pic190x190"));
                    OkPlatformSocialApi.this.notifyLoginSuccess(socialData);
                } catch (JSONException ex) {
                    if (OkPlatformSocialApi.this.getConfig().debug) {
                        ex.printStackTrace();
                    }
                    OkPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED, false, (Throwable) ex));
                }
            }
        }.execute(new Void[0]);
    }

    private abstract class OkGetCurrentUserTask extends AsyncTask<Void, Void, String> {
        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.AsyncTask
        public abstract void onPostExecute(String str);

        private OkGetCurrentUserTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(Void... args) {
            Map<String, String> params = new HashMap<>();
            params.put("fields", "uid, name, pic190x190");
            try {
                return OkPlatformSocialApi.this.odnoklassniki.request("users.getCurrentUser", params, OkRequestMode.DEFAULT);
            } catch (IOException e) {
                return null;
            }
        }
    }
}

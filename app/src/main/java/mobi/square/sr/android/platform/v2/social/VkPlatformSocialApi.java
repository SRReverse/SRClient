package mobi.square.sr.android.platform.v2.social;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import com.facebook.appevents.AppEventsConstants;
import com.vk.sdk.VKAccessToken;
import com.vk.sdk.VKCallback;
import com.vk.sdk.VKSdk;
import com.vk.sdk.api.VKApi;
import com.vk.sdk.api.VKApiConst;
import com.vk.sdk.api.VKError;
import com.vk.sdk.api.VKParameters;
import com.vk.sdk.api.VKRequest;
import com.vk.sdk.api.VKResponse;
import com.vk.sdk.api.model.VKApiUser;
import com.vk.sdk.api.model.VKApiUserFull;
import com.vk.sdk.api.model.VKList;
import com.vk.sdk.api.model.VKUsersArray;
import mobi.square.android.IActivityResultHandler;
import mobi.square.common.social.SocialType;
import mobi.square.common.social.SocialUtils;
import mobi.square.sr.android.platform.v2.AndroidPlatformApiConfig;
import mobi.sr.game.platform.v2.GdxLoginResultHandler;
import mobi.sr.game.platform.v2.GdxPlatformActionHandler;
import mobi.sr.game.platform.v2.IPlatformApi;
import mobi.sr.game.platform.v2.PlatformApiErrorCode;
import mobi.sr.game.platform.v2.PlatformApiException;
import mobi.sr.game.platform.v2.social.PlatformSocialApiBase;
import mobi.sr.game.platform.v2.social.SocialData;
import mobi.sr.game.platform.v2.social.SocialList;
import mobi.sr.game.platform.v2.social.SocialUser;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class VkPlatformSocialApi extends PlatformSocialApiBase implements IActivityResultHandler {
    private Activity activity;
    private AndroidPlatformApiConfig config;
    private IPlatformApi platformApi;

    public VkPlatformSocialApi(IPlatformApi platformApi, Activity activity, AndroidPlatformApiConfig config) {
        super(SocialType.VK, config);
        if (platformApi == null) {
            throw new IllegalArgumentException("platformApi cannot be null");
        }
        this.config = config;
        this.platformApi = platformApi;
        this.activity = activity;
    }

    private static boolean checkVkSocialData(SocialData socialData) {
        return (socialData == null || socialData.getSocialType() != SocialType.VK || socialData.getToken() == null || socialData.getId() == null || socialData.getName() == null || socialData.getAvatarUrl() == null) ? false : true;
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void login(GdxLoginResultHandler handler) {
        if (startLoginAction(handler)) {
            vkLogin();
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void checkValidLoggedIn(SocialData socialData, GdxLoginResultHandler handler) {
        if (startLoginAction(handler)) {
            vkCheckValidLogged(socialData);
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isLoggedIn() {
        return VKSdk.isLoggedIn();
    }

    private void vkLogin() {
        VKSdk.login(this.activity, "groups");
    }

    private void vkCheckValidLogged(SocialData socialData) {
        if (!checkVkSocialData(socialData) || !VKSdk.isLoggedIn()) {
            vkLogin();
            return;
        }
        VKAccessToken vkAccessToken = VKAccessToken.currentToken();
        if (vkAccessToken != null && socialData.getToken().equals(vkAccessToken.accessToken)) {
            notifyLoginSuccess(socialData);
        } else {
            vkLogin();
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void logout() {
        VKSdk.logout();
    }

    @Override // mobi.square.android.IActivityResultHandler
    public boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        boolean vkResult = VKSdk.onActivityResult(requestCode, resultCode, data, new VKCallback<VKAccessToken>() { // from class: mobi.square.sr.android.platform.v2.social.VkPlatformSocialApi.1
            @Override // com.vk.sdk.VKCallback
            public void onResult(VKAccessToken res) {
                VKRequest vkRequest = VKApi.users().get(VKParameters.from("fields", VKApiUser.FIELD_PHOTO_200));
                vkRequest.executeWithListener(new VKRequest.VKRequestListener() { // from class: mobi.square.sr.android.platform.v2.social.VkPlatformSocialApi.1.1
                    @Override // com.vk.sdk.api.VKRequest.VKRequestListener
                    public void onComplete(VKResponse response) {
                        VKAccessToken vkAccessToken = VKAccessToken.currentToken();
                        String token = vkAccessToken != null ? vkAccessToken.accessToken : null;
                        if (token == null) {
                            VkPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED));
                            return;
                        }
                        VKList<VKApiUserFull> vkUsersArray = (VKList) response.parsedModel;
                        if (vkUsersArray.size() != 1) {
                            VkPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED));
                            return;
                        }
                        VKApiUserFull vkApiUserFull = (VKApiUserFull) vkUsersArray.get(0);
                        SocialData socialData = new SocialData();
                        socialData.setSocialType(SocialType.VK);
                        socialData.setToken(token);
                        socialData.setId(String.valueOf(vkApiUserFull.id));
                        socialData.setName(vkApiUserFull.first_name + StringUtils.SPACE + vkApiUserFull.last_name);
                        socialData.setAvatarUrl(vkApiUserFull.photo_200);
                        VkPlatformSocialApi.this.notifyLoginSuccess(socialData);
                    }

                    @Override // com.vk.sdk.api.VKRequest.VKRequestListener
                    public void onError(VKError error) {
                        if (error.errorCode == -102) {
                            VkPlatformSocialApi.this.notifyLoginCancel();
                        } else {
                            VkPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED));
                        }
                    }
                });
            }

            @Override // com.vk.sdk.VKCallback
            public void onError(VKError error) {
                if (error.errorCode == -102) {
                    VkPlatformSocialApi.this.notifyLoginCancel();
                } else {
                    VkPlatformSocialApi.this.notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.LOGIN_FAILED));
                }
            }
        });
        return vkResult;
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isAvailableInviteFriend() {
        return true;
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void inviteFriend(SocialUser user, String text, final GdxPlatformActionHandler<String> handler) {
        if (user == null) {
            throw new IllegalArgumentException("user cannot be null");
        }
        if (text == null) {
            throw new IllegalArgumentException("text cannot be null");
        }
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        SocialData socialData = this.platformApi.getSocialData();
        if (socialData == null || socialData.getSocialType() != SocialType.VK) {
            handler.onFailure(new PlatformApiException(PlatformApiErrorCode.ILLEGAL_STATE));
        } else {
            VKRequest vkRequest = new VKRequest("apps.sendRequest", VKParameters.from("user_id", user.getId(), "text", text, "type", "invite", "name", getConfig().vkInviteName, "key", "INVITED_BY_VK_" + socialData.getId()));
            vkRequest.executeWithListener(new VKRequest.VKRequestListener() { // from class: mobi.square.sr.android.platform.v2.social.VkPlatformSocialApi.2
                @Override // com.vk.sdk.api.VKRequest.VKRequestListener
                public void onComplete(VKResponse response) {
                    try {
                        JSONObject json = response.json;
                        handler.onSuccess(json.toString());
                    } catch (Exception ex) {
                        if (VkPlatformSocialApi.this.getConfig().debug) {
                            ex.printStackTrace();
                        }
                        handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_PARSE_FAILURE));
                    }
                }

                @Override // com.vk.sdk.api.VKRequest.VKRequestListener
                public void onError(VKError error) {
                    if (error.errorCode == -102) {
                        handler.onCancel();
                    } else {
                        handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_REQUEST_FAILURE));
                    }
                }
            });
        }
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void getFriendList(final int offset, int count, final GdxPlatformActionHandler<SocialList<SocialUser>> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handle cannot be null");
        }
        VKRequest vkRequest = new VKRequest("apps.getFriendsList", VKParameters.from("extended", AppEventsConstants.EVENT_PARAM_VALUE_YES, VKApiConst.OFFSET, Integer.valueOf(offset), VKApiConst.COUNT, Integer.valueOf(count), "type", "invite", "fields", VKApiUser.FIELD_PHOTO_200));
        vkRequest.executeWithListener(new VKRequest.VKRequestListener() { // from class: mobi.square.sr.android.platform.v2.social.VkPlatformSocialApi.3
            @Override // com.vk.sdk.api.VKRequest.VKRequestListener
            public void onComplete(VKResponse response) {
                try {
                    JSONObject json = response.json.getJSONObject("response");
                    VKUsersArray vkUsersArray = new VKUsersArray();
                    vkUsersArray.parse(json);
                    SocialList<SocialUser> list = new SocialList<>(vkUsersArray.size());
                    list.setOffset(offset);
                    list.setCount(json.getInt(VKApiConst.COUNT));
                    for (VKApiUserFull vkApiUserFull : vkUsersArray) {
                        SocialUser socialUser = new SocialUser();
                        socialUser.setSocialType(SocialType.VK);
                        socialUser.setId(String.valueOf(vkApiUserFull.id));
                        socialUser.setName(SocialUtils.toFullName(vkApiUserFull.first_name, vkApiUserFull.last_name));
                        socialUser.setAvatarUrl(vkApiUserFull.photo_200);
                        list.add(socialUser);
                    }
                    handler.onSuccess(list);
                } catch (JSONException ex) {
                    if (VkPlatformSocialApi.this.getConfig().debug) {
                        ex.printStackTrace();
                    }
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_PARSE_FAILURE));
                } catch (Exception ex2) {
                    if (VkPlatformSocialApi.this.getConfig().debug) {
                        ex2.printStackTrace();
                    }
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_PARSE_FAILURE));
                }
            }

            @Override // com.vk.sdk.api.VKRequest.VKRequestListener
            public void onError(VKError error) {
                if (error.errorCode == -102) {
                    handler.onCancel();
                } else {
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_REQUEST_FAILURE));
                }
            }
        });
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isAvailableJoinToGameCommunity() {
        return true;
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void joinToGameCommunity(GdxPlatformActionHandler<Void> handler) {
        joinToCommunity(getConfig().vkGameCommunityId, handler);
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void isMemberGameCommunity(GdxPlatformActionHandler<Boolean> handler) {
        isMemberCommunity(getConfig().vkGameCommunityId, handler);
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void goToGameCommunity() throws PlatformApiException {
        try {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(getConfig().vkGameCommunityUrl));
            this.activity.startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            if (getConfig().debug) {
                ex.printStackTrace();
            }
            throw new PlatformApiException(PlatformApiErrorCode.FAILED_PERFORM_ACTION, false, (Throwable) ex);
        }
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isAvailableJoinToSocialCommunity() {
        return true;
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void joinToSocialCommunity(GdxPlatformActionHandler<Void> handler) {
        joinToCommunity(getConfig().vkSocialCommunityId, handler);
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void isMemberSocialCommunity(GdxPlatformActionHandler<Boolean> handler) {
        isMemberCommunity(getConfig().vkSocialCommunityId, handler);
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void goToSocialCommunity() throws PlatformApiException {
        try {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(getConfig().vkSocialCommunityUrl));
            this.activity.startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            if (getConfig().debug) {
                ex.printStackTrace();
            }
            throw new PlatformApiException(PlatformApiErrorCode.FAILED_PERFORM_ACTION, false, (Throwable) ex);
        }
    }

    private void joinToCommunity(int communityId, final GdxPlatformActionHandler<Void> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        VKRequest vkRequest = VKApi.groups().join(VKParameters.from("group_id", Integer.valueOf(communityId)));
        vkRequest.executeWithListener(new VKRequest.VKRequestListener() { // from class: mobi.square.sr.android.platform.v2.social.VkPlatformSocialApi.4
            @Override // com.vk.sdk.api.VKRequest.VKRequestListener
            public void onComplete(VKResponse response) {
                try {
                    int result = response.json.getInt("response");
                    if (result == 1) {
                        handler.onSuccess(null);
                    } else {
                        handler.onFailure(new PlatformApiException(PlatformApiErrorCode.UNKNOWN));
                    }
                } catch (JSONException ex) {
                    if (VkPlatformSocialApi.this.getConfig().debug) {
                        ex.printStackTrace();
                    }
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_PARSE_FAILURE));
                } catch (Exception ex2) {
                    if (VkPlatformSocialApi.this.getConfig().debug) {
                        ex2.printStackTrace();
                    }
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_PARSE_FAILURE));
                }
            }

            @Override // com.vk.sdk.api.VKRequest.VKRequestListener
            public void onError(VKError error) {
                if (error.errorCode == -102) {
                    handler.onCancel();
                } else {
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_REQUEST_FAILURE));
                }
            }
        });
    }

    private void isMemberCommunity(int communityId, final GdxPlatformActionHandler<Boolean> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        VKRequest vkRequest = VKApi.groups().isMember(VKParameters.from("group_id", Integer.valueOf(communityId), "extended", 1));
        vkRequest.executeWithListener(new VKRequest.VKRequestListener() { // from class: mobi.square.sr.android.platform.v2.social.VkPlatformSocialApi.5
            @Override // com.vk.sdk.api.VKRequest.VKRequestListener
            public void onComplete(VKResponse response) {
                try {
                    JSONObject json = response.json.getJSONObject("response");
                    int member = json.getInt("member");
                    handler.onSuccess(Boolean.valueOf(member == 1));
                } catch (JSONException ex) {
                    if (VkPlatformSocialApi.this.getConfig().debug) {
                        ex.printStackTrace();
                    }
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_PARSE_FAILURE));
                } catch (Exception ex2) {
                    if (VkPlatformSocialApi.this.getConfig().debug) {
                        ex2.printStackTrace();
                    }
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_PARSE_FAILURE));
                }
            }

            @Override // com.vk.sdk.api.VKRequest.VKRequestListener
            public void onError(VKError error) {
                if (error.errorCode == -102) {
                    handler.onCancel();
                } else {
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_REQUEST_FAILURE));
                }
            }
        });
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase
    public AndroidPlatformApiConfig getConfig() {
        return this.config;
    }
}

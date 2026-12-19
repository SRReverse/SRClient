package mobi.sr.game.platform.v2;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.util.HashMap;
import mobi.square.common.social.SocialType;
import mobi.sr.game.platform.v2.social.DebugPlatformSocialApi;
import mobi.sr.game.platform.v2.social.IPlatformSocialApi;
import mobi.sr.game.platform.v2.social.SocialData;
import mobi.sr.game.utils.IActionResultHandler;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public abstract class PlatformApiBase implements IPlatformApi {
    private static final String SOCIAL_DATA_FILE = "social_data.json";
    private PlatformApiConfig config;
    private IActionResultHandler<SocialData, PlatformApiException> handler;
    private boolean isLoadedSocialData;
    private IPlatformApiListener listener;
    private Object lock;
    private HashMap<SocialType, IPlatformSocialApi> socialApis;
    private SocialData socialData;

    protected PlatformApiBase(PlatformApiConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config cannot be null");
        }
        this.config = config;
        this.socialApis = new HashMap<>();
        this.socialData = null;
        this.isLoadedSocialData = false;
        this.lock = new Object();
        this.handler = null;
        if (config.debug) {
            addPlatformSocialApi(new DebugPlatformSocialApi(config));
        }
    }

    protected final void addPlatformSocialApi(IPlatformSocialApi socialApi) {
        if (socialApi == null) {
            throw new IllegalArgumentException("login cannot be null");
        }
        SocialType socialType = socialApi.getSocialType();
        if (socialType == null) {
            throw new IllegalArgumentException("socialType cannot be null");
        }
        this.socialApis.put(socialType, socialApi);
    }

    private boolean startLoginAction(IActionResultHandler<SocialData, PlatformApiException> handler) {
        boolean z;
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        synchronized (this.lock) {
            if (this.handler != null) {
                handler.onFailure(new PlatformApiException(PlatformApiErrorCode.ACTION_ALREADY_PERFORMING));
                z = false;
            } else {
                this.handler = handler;
                z = true;
            }
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyLoginSuccess(SocialData socialData) {
        synchronized (this.lock) {
            if (this.handler != null) {
                IActionResultHandler<SocialData, PlatformApiException> handler = this.handler;
                this.handler = null;
                handler.onSuccess(socialData);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyLoginFailure(PlatformApiException ex) {
        synchronized (this.lock) {
            if (this.handler != null) {
                IActionResultHandler<SocialData, PlatformApiException> handler = this.handler;
                this.handler = null;
                handler.onFailure(ex);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyLoginCancel() {
        synchronized (this.lock) {
            if (this.handler != null) {
                IActionResultHandler<SocialData, PlatformApiException> handler = this.handler;
                this.handler = null;
                handler.onCancel();
            }
        }
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public final void login(SocialType socialType, IActionResultHandler<SocialData, PlatformApiException> handler) {
        if (socialType == null) {
            throw new IllegalArgumentException("socialType cannot be null");
        }
        if (!isSupportedSocial(socialType)) {
            throw new IllegalArgumentException("Unsupported SocialType");
        }
        if (startLoginAction(handler)) {
            IPlatformSocialApi api = getPlatformSocialApi(socialType);
            if (api == null) {
                notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.UNKNOWN));
                return;
            }
            if (isLoggedIn()) {
                logout();
            }
            api.login(new GdxLoginResultHandler(new IActionResultHandler<SocialData, PlatformApiException>() { // from class: mobi.sr.game.platform.v2.PlatformApiBase.1
                @Override // mobi.sr.game.utils.IActionResultHandler
                public void onSuccess(SocialData result) {
                    PlatformApiBase.this.setSocialData(result);
                    PlatformApiBase.this.notifyLoginSuccess(result);
                }

                @Override // mobi.sr.game.utils.IActionResultHandler
                public void onFailure(PlatformApiException error) {
                    PlatformApiBase.this.notifyLoginFailure(error);
                }

                @Override // mobi.sr.game.utils.IActionResultHandler
                public void onCancel() {
                    PlatformApiBase.this.notifyLoginCancel();
                }
            }));
        }
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public final void checkValidLoggedIn(IActionResultHandler<SocialData, PlatformApiException> handler) {
        if (!isLoggedIn()) {
            throw new IllegalStateException("user did not logon");
        }
        startLoginAction(handler);
        SocialData socialData = getSocialData();
        SocialType socialType = socialData.getSocialType();
        if (!isSupportedSocial(socialType)) {
            notifyLoginCancel();
            return;
        }
        IPlatformSocialApi api = getPlatformSocialApi(socialData.getSocialType());
        if (api == null) {
            notifyLoginFailure(new PlatformApiException(PlatformApiErrorCode.UNKNOWN));
        } else {
            api.checkValidLoggedIn(socialData, new GdxLoginResultHandler(new IActionResultHandler<SocialData, PlatformApiException>() { // from class: mobi.sr.game.platform.v2.PlatformApiBase.2
                @Override // mobi.sr.game.utils.IActionResultHandler
                public void onSuccess(SocialData result) {
                    PlatformApiBase.this.setSocialData(result);
                    PlatformApiBase.this.notifyLoginSuccess(result);
                }

                @Override // mobi.sr.game.utils.IActionResultHandler
                public void onFailure(PlatformApiException error) {
                    PlatformApiBase.this.notifyLoginFailure(error);
                }

                @Override // mobi.sr.game.utils.IActionResultHandler
                public void onCancel() {
                    PlatformApiBase.this.notifyLoginCancel();
                }
            }));
        }
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public final boolean isLoggedIn() {
        return getSocialData() != null;
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public final void logout() {
        SocialData socialData = getSocialData();
        if (socialData != null) {
            IPlatformSocialApi api = getPlatformSocialApi(socialData.getSocialType());
            if (api != null) {
                try {
                    api.logout();
                } catch (Exception ex) {
                    if (this.config.debug) {
                        ex.printStackTrace();
                    }
                }
            }
            setSocialData(null);
        }
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public final void logoutAll() {
        for (IPlatformSocialApi api : this.socialApis.values()) {
            try {
                api.logout();
            } catch (Exception ex) {
                if (this.config.debug) {
                    ex.printStackTrace();
                }
            }
        }
        setSocialData(null);
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public final boolean isSupportedSocial(SocialType socialType) {
        return this.socialApis.containsKey(socialType);
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public final SocialData getSocialData() {
        if (!this.isLoadedSocialData) {
            this.isLoadedSocialData = true;
            this.socialData = loadSocialData();
        }
        return this.socialData;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSocialData(SocialData socialData) {
        saveSocialData(socialData);
        this.socialData = socialData;
    }

    private SocialData loadSocialData() {
        FileHandle handle = Gdx.files.local(SOCIAL_DATA_FILE);
        if (!handle.exists()) {
            return null;
        }
        String json = handle.readString();
        try {
            SocialData socialData = (SocialData) SRUtils.jsonToObj(SocialData.class, json);
            if (!socialData.checkData()) {
                handle.delete();
                return null;
            }
            return socialData;
        } catch (Exception e) {
            handle.delete();
            return null;
        }
    }

    private void saveSocialData(SocialData socialData) {
        FileHandle handle = Gdx.files.local(SOCIAL_DATA_FILE);
        String json = SRUtils.objToJson(socialData);
        handle.writeString(json, false);
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public final IPlatformSocialApi getPlatformSocialApi(SocialType socialType) {
        return this.socialApis.get(socialType);
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public final IPlatformApiListener getPlatformApiListener() {
        return this.listener;
    }

    @Override // mobi.sr.game.platform.v2.IPlatformApi
    public final void setPlatformApiListener(IPlatformApiListener listener) {
        this.listener = listener;
    }

    public final PlatformApiConfig getConfig() {
        return this.config;
    }
}

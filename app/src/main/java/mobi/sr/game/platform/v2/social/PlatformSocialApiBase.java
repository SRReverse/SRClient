package mobi.sr.game.platform.v2.social;

import mobi.square.common.social.SocialType;
import mobi.sr.game.platform.v2.GdxLoginResultHandler;
import mobi.sr.game.platform.v2.GdxPlatformActionHandler;
import mobi.sr.game.platform.v2.PlatformApiConfig;
import mobi.sr.game.platform.v2.PlatformApiErrorCode;
import mobi.sr.game.platform.v2.PlatformApiException;

/* JADX INFO: loaded from: classes3.dex */
public abstract class PlatformSocialApiBase implements IPlatformSocialApi {
    private PlatformApiConfig config;
    private volatile GdxLoginResultHandler handler;
    private Object lock;
    private SocialType socialType;

    protected PlatformSocialApiBase(SocialType socialType, PlatformApiConfig config) {
        if (socialType == null) {
            throw new IllegalArgumentException("socialType cannot be null");
        }
        if (config == null) {
            throw new IllegalArgumentException("config cannot be null");
        }
        this.socialType = socialType;
        this.config = config;
        this.lock = new Object();
        this.handler = null;
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public final SocialType getSocialType() {
        return this.socialType;
    }

    protected PlatformApiConfig getConfig() {
        return this.config;
    }

    protected boolean startLoginAction(GdxLoginResultHandler handler) {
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

    protected void notifyLoginSuccess(SocialData socialData) {
        synchronized (this.lock) {
            if (this.handler != null) {
                GdxLoginResultHandler handler = this.handler;
                this.handler = null;
                handler.onSuccess(socialData);
            }
        }
    }

    protected void notifyLoginFailure(PlatformApiException ex) {
        synchronized (this.lock) {
            if (this.handler != null) {
                GdxLoginResultHandler handler = this.handler;
                this.handler = null;
                handler.onFailure(ex);
            }
        }
    }

    protected void notifyLoginCancel() {
        synchronized (this.lock) {
            if (this.handler != null) {
                GdxLoginResultHandler handler = this.handler;
                this.handler = null;
                handler.onCancel();
            }
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isAvailableInviteFriend() {
        return false;
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void inviteFriend(SocialUser user, String text, GdxPlatformActionHandler<String> handler) {
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void getFriendList(int offset, int count, GdxPlatformActionHandler<SocialList<SocialUser>> handler) {
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isAvailableJoinToGameCommunity() {
        return false;
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void joinToGameCommunity(GdxPlatformActionHandler<Void> handler) {
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void isMemberGameCommunity(GdxPlatformActionHandler<Boolean> handler) {
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void goToGameCommunity() throws PlatformApiException {
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isAvailableJoinToSocialCommunity() {
        return false;
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void joinToSocialCommunity(GdxPlatformActionHandler<Void> handler) {
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void isMemberSocialCommunity(GdxPlatformActionHandler<Boolean> handler) {
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void goToSocialCommunity() throws PlatformApiException {
    }
}

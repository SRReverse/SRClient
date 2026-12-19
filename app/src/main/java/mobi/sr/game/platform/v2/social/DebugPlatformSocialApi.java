package mobi.sr.game.platform.v2.social;

import com.badlogic.gdx.math.MathUtils;
import mobi.square.common.social.SocialType;
import mobi.sr.game.platform.v2.GdxLoginResultHandler;
import mobi.sr.game.platform.v2.GdxPlatformActionHandler;
import mobi.sr.game.platform.v2.PlatformApiConfig;
import mobi.sr.game.platform.v2.PlatformApiErrorCode;
import mobi.sr.game.platform.v2.PlatformApiException;

/* JADX INFO: loaded from: classes3.dex */
public class DebugPlatformSocialApi extends PlatformSocialApiBase {
    private static final int FRIEND_COUNT = 30;
    private SocialList<SocialUser> friends;
    private boolean isLoggedIn;
    private boolean isMemberGameCommunity;
    private boolean isMemberSocialCommunity;

    public DebugPlatformSocialApi(PlatformApiConfig config) {
        super(SocialType.DEBUG, config);
        this.isLoggedIn = true;
        this.isMemberGameCommunity = false;
        this.isMemberSocialCommunity = false;
        this.friends = new SocialList<>(30);
        this.friends.setCount(30);
        for (int i = 0; i < 30; i++) {
            this.friends.add(SocialUserRandom.randomSocialUser(SocialType.DEBUG, String.valueOf(i + 1)));
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void login(GdxLoginResultHandler handler) {
        SocialData socialData = createSocialData();
        this.isLoggedIn = true;
        handler.onSuccess(socialData);
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void checkValidLoggedIn(SocialData socialData, GdxLoginResultHandler handler) {
        SocialData socialData1 = createSocialData();
        if (socialData == null || socialData.getId() == null || !socialData.getId().equals(socialData1.getId())) {
            login(handler);
        } else {
            this.isLoggedIn = true;
            handler.onSuccess(socialData);
        }
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isLoggedIn() {
        return this.isLoggedIn;
    }

    private SocialData createSocialData() {
        SocialData socialData = new SocialData();
        socialData.setSocialType(SocialType.DEBUG);
        socialData.setId(getConfig().debugUserId);
        socialData.setName(getConfig().debugUserName);
        socialData.setAvatarUrl("https://robohash.org/" + getConfig().debugUserName);
        return socialData;
    }

    @Override // mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void logout() {
        this.isLoggedIn = false;
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isAvailableInviteFriend() {
        return true;
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void inviteFriend(SocialUser user, String text, GdxPlatformActionHandler<String> handler) {
        if (user == null) {
            throw new IllegalArgumentException("user cannot be null");
        }
        if (text == null) {
            throw new IllegalArgumentException("text cannot be null");
        }
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        handler.onSuccess("OK");
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void getFriendList(int offset, int count, GdxPlatformActionHandler<SocialList<SocialUser>> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handle cannot be null");
        }
        try {
            SocialList<SocialUser> list = new SocialList<>();
            list.setOffset(offset);
            list.setCount(this.friends.getCount());
            if (this.friends.size() > 0) {
                int fromIndex = MathUtils.clamp(offset, 0, this.friends.size() - 1);
                int toIndex = MathUtils.clamp(this.friends.size() + offset, 0, this.friends.size());
                list.addAll(this.friends.subList(fromIndex, toIndex));
            }
            handler.onSuccess(list);
        } catch (Throwable ex) {
            handler.onFailure(new PlatformApiException(PlatformApiErrorCode.SOCIAL_REQUEST_FAILURE, false, ex));
        }
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isAvailableJoinToGameCommunity() {
        return true;
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void joinToGameCommunity(GdxPlatformActionHandler<Void> handler) {
        this.isMemberGameCommunity = true;
        handler.onSuccess(null);
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void isMemberGameCommunity(GdxPlatformActionHandler<Boolean> handler) {
        handler.onSuccess(Boolean.valueOf(this.isMemberGameCommunity));
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void goToGameCommunity() throws PlatformApiException {
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public boolean isAvailableJoinToSocialCommunity() {
        return true;
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void joinToSocialCommunity(GdxPlatformActionHandler<Void> handler) {
        this.isMemberSocialCommunity = true;
        handler.onSuccess(null);
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void isMemberSocialCommunity(GdxPlatformActionHandler<Boolean> handler) {
        handler.onSuccess(Boolean.valueOf(this.isMemberSocialCommunity));
    }

    @Override // mobi.sr.game.platform.v2.social.PlatformSocialApiBase, mobi.sr.game.platform.v2.social.IPlatformSocialApi
    public void goToSocialCommunity() throws PlatformApiException {
    }
}

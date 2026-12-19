package mobi.sr.game.platform.v2.social;

import mobi.square.common.social.SocialType;

/* JADX INFO: loaded from: classes3.dex */
public class SocialUser implements ISocialIdentifiable {
    private static final String[] firstNames = new String[0];
    private static final String[] lastNames = new String[0];
    private SocialType socialType = null;
    private String id = null;
    private String name = null;
    private String avatarUrl = null;

    public SocialType getSocialType() {
        return this.socialType;
    }

    public void setSocialType(SocialType socialType) {
        this.socialType = socialType;
    }

    @Override // mobi.sr.game.platform.v2.social.ISocialIdentifiable
    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAvatarUrl() {
        return this.avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
}

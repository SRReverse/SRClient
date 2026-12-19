package mobi.sr.game.platform.v2.social;

/* JADX INFO: loaded from: classes3.dex */
public class SocialData extends SocialUser {
    private static final int VERSION = 1;
    private String token = null;
    private int version = 1;

    public boolean checkData() {
        return (getSocialType() == null || getId() == null || this.version < 1) ? false : true;
    }

    public String getToken() {
        return this.token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}

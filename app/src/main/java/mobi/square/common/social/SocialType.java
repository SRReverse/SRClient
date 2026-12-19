package mobi.square.common.social;

/* JADX INFO: loaded from: classes2.dex */
public enum SocialType {
    GPGS("gpgs"),
    OK("ok"),
    VK("vk"),
    FB("fb"),
    DEBUG("debug");

    public final String name;

    SocialType(String name) {
        this.name = name;
    }

    public static SocialType getByName(String name) {
        for (SocialType type : values()) {
            if (type.name.equals(name)) {
                return type;
            }
        }
        return DEBUG;
    }
}

package mobi.sr.common.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum UserType {
    USER(0),
    ADMIN(1),
    CHAT_ADMIN(2),
    CHAT_MODERATOR(3),
    TESTER(4);

    private int id;

    UserType(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public static UserType getTypeById(int typeId) {
        for (UserType type : values()) {
            if (type.getId() == typeId) {
                return type;
            }
        }
        return USER;
    }

    public boolean isPrivileges() {
        switch (this) {
            case ADMIN:
            case CHAT_ADMIN:
            case CHAT_MODERATOR:
                return true;
            default:
                return false;
        }
    }
}

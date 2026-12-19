package mobi.sr.logic.user;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.Locale;
import mobi.square.common.locale.GameLocale;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.enums.UserType;

/* JADX INFO: loaded from: classes3.dex */
public class UserInfo implements ProtoConvertor<mobi.sr.common.proto.compiled.UserInfo.UserInfoProto> {
    private String avatar;
    private long id;
    private String lang;
    private String name;
    private long telegrammId;
    private UserType type;

    public UserInfo(long id) {
        this.id = -1L;
        this.name = null;
        this.avatar = null;
        this.lang = "ru";
        this.type = UserType.USER;
        this.telegrammId = -1L;
        this.id = id;
    }

    private UserInfo() {
        this.id = -1L;
        this.name = null;
        this.avatar = null;
        this.lang = "ru";
        this.type = UserType.USER;
        this.telegrammId = -1L;
    }

    public static UserInfo valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.UserInfo.UserInfoProto proto = mobi.sr.common.proto.compiled.UserInfo.UserInfoProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            return null;
        }
    }

    public static UserInfo newInstance(mobi.sr.common.proto.compiled.UserInfo.UserInfoProto proto) {
        UserInfo instance = new UserInfo();
        instance.fromProto(proto);
        return instance;
    }

    public void update(UserInfo info) {
        this.name = info.getName().replaceAll("[^A-Za-z0-9А-Яа-я\\s]", "").trim();
        this.avatar = info.getAvatar();
        this.lang = info.getLang();
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return (this.name == null || this.name.isEmpty()) ? "Player " + getId() : this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAvatar() {
        return this.avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getLang() {
        return this.lang;
    }

    public void setLang(String lang) {
        this.lang = lang.intern();
    }

    public Locale getLocale() {
        return GameLocale.get(this.lang);
    }

    public UserType getType() {
        return this.type;
    }

    public void setType(UserType type) {
        this.type = type;
    }

    public long getTelegrammId() {
        return this.telegrammId;
    }

    public void setTelegrammId(long telegrammId) {
        this.telegrammId = telegrammId;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.UserInfo.UserInfoProto proto) {
        reset();
        if (proto.hasName()) {
            this.name = proto.getName();
        }
        if (proto.hasAvatar()) {
            this.avatar = proto.getAvatar();
        }
        this.id = proto.getId();
        if (proto.hasLang()) {
            this.lang = proto.getLang().intern();
        }
        this.telegrammId = proto.getTelegrammId();
        this.type = UserType.valueOf(proto.getType().toString());
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.UserInfo.UserInfoProto toProto() {
        mobi.sr.common.proto.compiled.UserInfo.UserInfoProto.Builder builder = mobi.sr.common.proto.compiled.UserInfo.UserInfoProto.newBuilder();
        if (this.name != null) {
            builder.setName(this.name);
        }
        if (this.avatar != null) {
            builder.setAvatar(this.avatar);
        }
        builder.setId(this.id);
        builder.setLang(this.lang);
        builder.setType(mobi.sr.common.proto.compiled.UserInfo.UserInfoProto.UserType.valueOf(this.type.toString()));
        builder.setTelegrammId(this.telegrammId);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.name = null;
        this.avatar = null;
        this.telegrammId = -1L;
    }
}

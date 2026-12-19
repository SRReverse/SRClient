package mobi.sr.logic.chat;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.logic.user.User;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes3.dex */
public class ChatMessage implements ProtoConvertor<mobi.sr.common.proto.compiled.Chat.ChatMessageProto> {
    static final /* synthetic */ boolean $assertionsDisabled;
    private long fromUid;
    private UserInfo fromUserInfo;
    private long id;
    private String message;
    private boolean registered;
    private long time;
    private long toUid;
    private UserInfo toUserInfo;

    static {
        $assertionsDisabled = !ChatMessage.class.desiredAssertionStatus();
    }

    ChatMessage(User user, String message) {
        this.id = 0L;
        this.time = 0L;
        this.fromUid = 0L;
        this.fromUserInfo = null;
        this.toUid = -1L;
        this.toUserInfo = null;
        this.message = null;
        this.registered = false;
        this.message = message;
        this.fromUid = user.getId();
        this.fromUserInfo = user.getInfo();
        this.registered = true;
    }

    private ChatMessage() {
        this.id = 0L;
        this.time = 0L;
        this.fromUid = 0L;
        this.fromUserInfo = null;
        this.toUid = -1L;
        this.toUserInfo = null;
        this.message = null;
        this.registered = false;
        this.fromUserInfo = new UserInfo(-1L);
    }

    public static ChatMessage createUnregistered(UserInfo info, String message) {
        info.setId(-1L);
        ChatMessage instance = new ChatMessage();
        instance.message = message;
        instance.fromUid = info.getId();
        instance.fromUserInfo = info;
        instance.registered = false;
        return instance;
    }

    public static ChatMessage createRegistered(UserInfo info, String message) {
        if (!$assertionsDisabled && info.getId() <= 0) {
            throw new AssertionError();
        }
        ChatMessage instance = new ChatMessage();
        instance.message = message;
        instance.fromUid = info.getId();
        instance.fromUserInfo = info;
        instance.registered = true;
        return instance;
    }

    public static ChatMessage newInstance(mobi.sr.common.proto.compiled.Chat.ChatMessageProto proto) {
        ChatMessage instance = new ChatMessage();
        instance.fromProto(proto);
        return instance;
    }

    public static ChatMessage valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Chat.ChatMessageProto proto = mobi.sr.common.proto.compiled.Chat.ChatMessageProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            return null;
        }
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getFromUid() {
        return this.fromUid;
    }

    public void setFromUid(long fromUid) {
        this.fromUid = fromUid;
    }

    public UserInfo getFromUserInfo() {
        return this.fromUserInfo;
    }

    public void setFromUserInfo(UserInfo userInfo) {
        this.fromUserInfo = userInfo;
    }

    public void setToUid(long toUid) {
        this.toUid = toUid;
    }

    public long getToUid() {
        return this.toUid;
    }

    public void setToUserInfo(UserInfo toUserInfo) {
        this.toUserInfo = toUserInfo;
    }

    public UserInfo getToUserInfo() {
        return this.toUserInfo;
    }

    public String getMessage() {
        return this.message;
    }

    public void updateMessage(String message) {
        this.message = message;
    }

    public long getTime() {
        return this.time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public boolean isRegistered() {
        return this.registered;
    }

    public void setRegistered(boolean registered) {
        this.registered = registered;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Chat.ChatMessageProto proto) {
        reset();
        this.id = proto.getId();
        this.time = proto.getTime();
        this.fromUid = proto.getFromUid();
        this.fromUserInfo.fromProto(proto.getUserInfo());
        if (proto.hasToUid()) {
            this.toUid = proto.getToUid();
        }
        if (proto.hasToUserInfo()) {
            this.toUserInfo = new UserInfo(-1L);
            this.toUserInfo.fromProto(proto.getToUserInfo());
        }
        this.message = proto.getMessage();
        this.registered = proto.hasRegistered();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Chat.ChatMessageProto toProto() {
        mobi.sr.common.proto.compiled.Chat.ChatMessageProto.Builder builder = mobi.sr.common.proto.compiled.Chat.ChatMessageProto.newBuilder();
        builder.setId(this.id);
        builder.setTime(this.time);
        builder.setFromUid(this.fromUid);
        builder.setUserInfo(this.fromUserInfo.toProto());
        builder.setMessage(this.message);
        if (this.toUid != -1) {
            builder.setToUid(this.toUid);
        }
        if (this.toUserInfo != null) {
            builder.setToUserInfo(this.toUserInfo.toProto());
        }
        builder.setRegistered(this.registered);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.toUid = -1L;
        this.toUserInfo = null;
        this.registered = false;
    }
}

package mobi.sr.logic.lobby;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.LobbyEventContainer;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes3.dex */
public class LobbyMemberInfo implements ProtoConvertor<LobbyEventContainer.LobbyMemberInfoProto> {
    private UserCar car;
    private boolean host;
    private UserInfo info;
    private LobbyEventContainer.LobbyMemberInfoProto.LobbyMemberStatus status = LobbyEventContainer.LobbyMemberInfoProto.LobbyMemberStatus.NOT_READY;

    public static LobbyMemberInfo valueOf(byte[] data) throws InvalidProtocolBufferException {
        LobbyMemberInfo info = new LobbyMemberInfo();
        info.fromProto(LobbyEventContainer.LobbyMemberInfoProto.parseFrom(data));
        return info;
    }

    public static LobbyMemberInfo newInstance(LobbyEventContainer.LobbyMemberInfoProto proto) {
        LobbyMemberInfo instance = new LobbyMemberInfo();
        instance.fromProto(proto);
        return instance;
    }

    public UserInfo getInfo() {
        return this.info;
    }

    public LobbyMemberInfo setInfo(UserInfo info) {
        this.info = info;
        return this;
    }

    public UserCar getCar() {
        return this.car;
    }

    public LobbyMemberInfo setCar(UserCar car) {
        this.car = car;
        return this;
    }

    public LobbyEventContainer.LobbyMemberInfoProto.LobbyMemberStatus getStatus() {
        return this.status;
    }

    public LobbyMemberInfo setStatus(LobbyEventContainer.LobbyMemberInfoProto.LobbyMemberStatus status) {
        this.status = status;
        return this;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(LobbyEventContainer.LobbyMemberInfoProto proto) {
        this.info = UserInfo.newInstance(proto.getUserInfo());
        this.car = UserCar.newInstance(proto.getUserCar());
        this.status = proto.getStatus();
        this.host = proto.getHost();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public LobbyEventContainer.LobbyMemberInfoProto toProto() {
        return LobbyEventContainer.LobbyMemberInfoProto.newBuilder().setUserInfo(this.info.toProto()).setUserCar(this.car.toProto()).setStatus(this.status).setHost(this.host).build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.info = null;
        this.car = null;
        this.status = LobbyEventContainer.LobbyMemberInfoProto.LobbyMemberStatus.NOT_READY;
        this.host = false;
    }

    public String toString() {
        return "LobbyMemberInfo{info=" + this.info + ", car=" + this.car + ", status=" + this.status + '}';
    }
}

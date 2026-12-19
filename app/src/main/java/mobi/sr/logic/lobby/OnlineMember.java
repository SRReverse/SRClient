package mobi.sr.logic.lobby;

import io.netty.channel.Channel;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes3.dex */
public class OnlineMember implements ProtoConvertor<Online.OnlineMemberProto> {
    private UserCar car;
    private Channel channel;
    private long id;
    private UserInfo info;
    private Online.OnlineMemberProto.OnlineMemberType type = Online.OnlineMemberProto.OnlineMemberType.CLIENT;
    private Online.OnlineMemberProto.MemberLobbyStatus lobbyStatus = Online.OnlineMemberProto.MemberLobbyStatus.JOINING;
    private Online.OnlineMemberProto.MemberRaceStatus raceStatus = Online.OnlineMemberProto.MemberRaceStatus.LOADING;
    private float finishTime = -1.0f;

    private OnlineMember() {
    }

    public OnlineMember(UserInfo info, UserCar car, Channel channel) {
        this.id = info.getId();
        this.info = info;
        this.car = car;
        this.channel = channel;
    }

    public static OnlineMember valueOf(Online.OnlineMemberProto proto) {
        if (proto == null) {
            return null;
        }
        OnlineMember instance = new OnlineMember();
        instance.fromProto(proto);
        return instance;
    }

    public long getId() {
        return this.id;
    }

    public UserInfo getInfo() {
        return this.info;
    }

    public UserCar getCar() {
        return this.car;
    }

    public Online.OnlineMemberProto.OnlineMemberType getType() {
        return this.type;
    }

    public void setType(Online.OnlineMemberProto.OnlineMemberType type) {
        this.type = type;
    }

    public Online.OnlineMemberProto.MemberLobbyStatus getLobbyStatus() {
        return this.lobbyStatus;
    }

    public void setLobbyStatus(Online.OnlineMemberProto.MemberLobbyStatus lobbyStatus) {
        this.lobbyStatus = lobbyStatus;
    }

    public Online.OnlineMemberProto.MemberRaceStatus getRaceStatus() {
        return this.raceStatus;
    }

    public void setRaceStatus(Online.OnlineMemberProto.MemberRaceStatus raceStatus) {
        this.raceStatus = raceStatus;
    }

    public Channel getChannel() {
        return this.channel;
    }

    public float getFinishTime() {
        return this.finishTime;
    }

    public void setFinishTime(float finishTime) {
        this.finishTime = finishTime;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Online.OnlineMemberProto proto) {
        reset();
        this.id = proto.getId();
        this.type = proto.getType();
        this.lobbyStatus = proto.getLobbyStatus();
        this.raceStatus = proto.getRaceStatus();
        this.info = UserInfo.newInstance(proto.getUserInfo());
        this.car = UserCar.newInstance(proto.getUserCar());
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Online.OnlineMemberProto toProto() {
        Online.OnlineMemberProto.Builder builder = Online.OnlineMemberProto.newBuilder();
        builder.setId(this.id);
        builder.setType(this.type);
        builder.setLobbyStatus(this.lobbyStatus);
        builder.setRaceStatus(this.raceStatus);
        builder.setUserInfo(this.info.toProto());
        builder.setUserCar(this.car.toProto());
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    public String toString() {
        return "OnlineMember{id=" + this.id + ", type=" + this.type + ", lobbyStatus=" + this.lobbyStatus + ", raceStatus=" + this.raceStatus + ", info=" + this.info.getId() + '}';
    }
}

package mobi.sr.logic.lobby;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.LobbyEventContainer;
import mobi.sr.common.proto.compiled.Online;

/* JADX INFO: loaded from: classes3.dex */
public class LobbyEvent implements ProtoConvertor<LobbyEventContainer.LobbyEventProto> {
    private Lobby lobby;
    private LobbyEventContainer.LobbyEventProto.LobbyEventType type;
    private long userId;

    public LobbyEvent() {
    }

    public LobbyEvent(Lobby lobby, LobbyEventContainer.LobbyEventProto.LobbyEventType type) {
        this.lobby = lobby;
        this.type = type;
    }

    public static LobbyEvent valueOf(byte[] data) throws InvalidProtocolBufferException {
        LobbyEvent event = new LobbyEvent();
        event.fromProto(LobbyEventContainer.LobbyEventProto.parseFrom(data));
        return event;
    }

    public Lobby getLobby() {
        return this.lobby;
    }

    public LobbyEventContainer.LobbyEventProto.LobbyEventType getType() {
        return this.type;
    }

    public List<OnlineMember> getMembers() {
        return this.lobby.getMembers();
    }

    public long getUserId() {
        return this.userId;
    }

    public LobbyEvent setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(LobbyEventContainer.LobbyEventProto proto) {
        Online.LobbyProto lobbyProto = proto.getLobby();
        if (proto.hasLobby()) {
            this.lobby = Lobby.newInstance(lobbyProto);
        }
        this.type = proto.getType();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public LobbyEventContainer.LobbyEventProto toProto() {
        return LobbyEventContainer.LobbyEventProto.newBuilder().setType(this.type).setLobby(this.lobby.toProto()).build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.type = LobbyEventContainer.LobbyEventProto.LobbyEventType.CREATED;
    }

    public String toString() {
        return "LobbyEvent{lobby=" + this.lobby + ", type=" + this.type + '}';
    }
}

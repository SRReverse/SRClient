package mobi.sr.game.lobby;

import com.badlogic.gdx.Gdx;
import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.net.Pack;
import mobi.square.common.net.connector.Connector;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.game.SRGame;
import mobi.sr.game.world.WorldManager;
import mobi.sr.lobby.Endpoint;
import mobi.sr.logic.lobby.LobbyEvent;
import mobi.sr.logic.lobby.OnlineRaceEvent;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class OnlineController {
    private static final String TAG = "OnlineController";
    public static final long UNDEFINED_LOBBY_ID = -1;
    private Connector connector;
    private Endpoint endpoint;
    private User user;
    private WorldManager worldManager;

    public OnlineController(User user, Connector connector) {
        this.user = user;
        this.connector = connector;
        this.endpoint = new ConnectorEndpoint(connector);
    }

    public void createLobby() {
        Gdx.app.debug(TAG, "createLobby");
        Pack pack = Pack.newInstance(Methods.createLobby.getId());
        this.connector.sendPack(pack);
    }

    public void joinLobby() {
        joinLobby(-1L);
    }

    public void joinLobby(long lobbyId) {
        Gdx.app.debug(TAG, "joinLobby");
        Pack pack = Pack.newInstance(Methods.joinLobby.getId());
        pack.writeLong(lobbyId);
        this.connector.sendPack(pack);
    }

    public void exitLobby() {
        exitLobby(-1L);
    }

    public void exitLobby(long lobbyId) {
        Gdx.app.debug(TAG, "exitLobby");
        Pack pack = Pack.newInstance(Methods.exitLobby.getId());
        pack.writeLong(lobbyId);
        this.connector.sendPack(pack);
    }

    public void readyLobby(long lobbyId, boolean ready) {
        Gdx.app.debug(TAG, "readyLobby");
        Pack pack = Pack.newInstance(Methods.readyLobby.getId());
        pack.writeLong(lobbyId);
        pack.writeInt(ready ? 1 : 0);
        this.connector.sendPack(pack);
    }

    public Endpoint getEndpoint() {
        return this.endpoint;
    }

    public void updateMemberStatus(long raceId, Online.OnlineMemberProto.MemberRaceStatus status) {
        Gdx.app.debug(TAG, "updateMemberStatus");
        Pack pack = Pack.newInstance(Methods.updateMemberStatus.getId());
        pack.writeLong(raceId);
        pack.writeString(status.toString());
        this.connector.sendPack(pack);
    }

    public void handleLobbyEventPack(Pack pack) {
        try {
            if (pack.isOk()) {
                LobbyEvent event = LobbyEvent.valueOf(pack.readBytes());
                SRGame.getInstance().getGlobalBus().post(event).now();
            }
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
        }
    }

    public void handleRaceEventPack(Pack pack) {
        if (pack.isOk()) {
            OnlineRaceEvent event = OnlineRaceEvent.valueOf(pack.readBytes());
            SRGame.getInstance().getGlobalBus().post(event).now();
        }
    }
}

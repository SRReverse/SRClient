package mobi.sr.logic.lobby;

/* JADX INFO: loaded from: classes3.dex */
public class LobbyFactory {
    private static long sequence = 1;

    public static Lobby createLobby() {
        long j = sequence + 1;
        sequence = j;
        return createLobby(j, LobbyManager.getInstance(), LobbyConfig.createDefault());
    }

    public static Lobby createLobby(long id, LobbyManager manager, LobbyConfig config) {
        return new Lobby(id, manager, config);
    }
}

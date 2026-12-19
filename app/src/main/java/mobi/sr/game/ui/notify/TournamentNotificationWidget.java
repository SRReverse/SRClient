package mobi.sr.game.ui.notify;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.TournamentStatus;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentNotificationWidget extends InfoNotificationWidget {
    private Tournament tournament;

    private TournamentNotificationWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        setIcon(new TextureRegionDrawable(atlasCommon.findRegion("notify_icon_tournament")));
    }

    public static TournamentNotificationWidget newInstance() {
        TournamentNotificationWidget instance = new TournamentNotificationWidget();
        return instance;
    }

    public Tournament getTournament() {
        return this.tournament;
    }

    public void setTournament(Tournament tournament) {
        this.tournament = tournament;
        if (this.tournament != null) {
            if (this.tournament.getStatus() == TournamentStatus.FINISHED) {
                setTitle(SRGame.getInstance().getString("L_TOURNAMENT_NOTIFICATION_WIDGET_FINISHED", new Object[0]));
            } else if (this.tournament.getStatus() == TournamentStatus.IN_PROGRESS) {
                setTitle(SRGame.getInstance().getString("L_TOURNAMENT_NOTIFICATION_WIDGET_START", new Object[0]));
            }
            setMessage("");
            return;
        }
        setTitle("");
        setMessage("");
    }
}

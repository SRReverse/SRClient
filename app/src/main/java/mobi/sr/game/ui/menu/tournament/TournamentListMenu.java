package mobi.sr.game.ui.menu.tournament;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.notify.events.OnTournamentEvent;
import mobi.sr.game.ui.tournament.TournamentList;
import mobi.sr.game.ui.tournament.TournamentWidget;
import mobi.sr.logic.tournament.ITournamentListener;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.UserTournaments;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class TournamentListMenu extends MenuBase implements ITournamentListener {
    private Image background;
    private TournamentListMenuListener listener;
    private TournamentList tournamentList;

    /* JADX INFO: loaded from: classes3.dex */
    public interface TournamentListMenuListener extends MenuBase.MenuBaseListener {
        void continueClicked(TournamentWidget tournamentWidget);

        void moreInfoClicked(TournamentWidget tournamentWidget);
    }

    public TournamentListMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasCommon.findRegion("menu_bg_gray"));
        addActor(this.background);
        this.background.toBack();
        this.tournamentList = TournamentList.newInstance();
        addActor(this.tournamentList);
        addListeners();
        SRGame.getInstance().getGlobalBus().subscribe(this);
    }

    private void addListeners() {
        this.tournamentList.setListener(new TournamentList.TournamentListListener() { // from class: mobi.sr.game.ui.menu.tournament.TournamentListMenu.1
            @Override // mobi.sr.game.ui.tournament.TournamentList.TournamentListListener
            public void moreInfoClicked(TournamentWidget sender) {
                if (TournamentListMenu.this.listener != null) {
                    TournamentListMenu.this.listener.moreInfoClicked(sender);
                }
            }

            @Override // mobi.sr.game.ui.tournament.TournamentList.TournamentListListener
            public void continueClicked(TournamentWidget sender) {
                if (TournamentListMenu.this.listener != null) {
                    TournamentListMenu.this.listener.continueClicked(sender);
                }
            }
        });
    }

    public void setListener(TournamentListMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        setTournamets(SRGame.getInstance().getUser().getTournaments());
        this.background.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.tournamentList.setPosition(0.0f, 0.0f);
        this.tournamentList.setSize(width, getHeight());
        this.tournamentList.setAlpha(0.0f);
        this.background.addAction(transparent000Action());
        this.tournamentList.addAction(transparent000Action());
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.background.addAction(transparent100Action());
        this.tournamentList.addAction(transparent100Action());
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentStart(Tournament tournament) {
        setTournamets(SRGame.getInstance().getUser().getTournaments());
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentFinish(Tournament tournament) {
        setTournamets(SRGame.getInstance().getUser().getTournaments());
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentSchedule(Tournament tournament) {
        setTournamets(SRGame.getInstance().getUser().getTournaments());
    }

    public void setTournamets(UserTournaments tournaments) {
        this.tournamentList.setTournaments(tournaments);
    }

    public void dispose() {
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
    }

    @Handler
    public void onTournamentScheduleEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
        setTournamets(SRGame.getInstance().getUser().getTournaments());
    }

    @Handler
    public void onTournamentStartEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
        setTournamets(SRGame.getInstance().getUser().getTournaments());
    }

    @Handler
    public void onTournamentFinishEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
        setTournamets(SRGame.getInstance().getUser().getTournaments());
    }
}

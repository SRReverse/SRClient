package mobi.sr.game.ui.garage.main;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import java.util.List;
import mobi.square.utils.TimeConst;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.garage.HighlightButton;
import mobi.sr.game.ui.notify.events.OnTournamentEvent;
import mobi.sr.logic.tournament.ITournamentListener;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.TournamentStatus;
import mobi.sr.logic.tournament.UserTournament;
import mobi.sr.logic.tournament.UserTournaments;
import mobi.sr.logic.user.User;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class TournamentHighlightButton extends HighlightButton implements ITournamentListener {
    private boolean isTimerShown;
    private UserTournament target;
    private TournamentTimer timer;

    private TournamentHighlightButton() {
        super(HighlightButton.HighlightButtonColor.YELLOW, "icon_main_menu_tournament", SRGame.getInstance().getString("L_MAIN_MENU_TOURNAMENT", new Object[0]));
        this.timer = TournamentTimer.newInstance();
        this.timer.setVisible(false);
        this.timer.setAlpha(0.0f);
        addActor(this.timer);
        this.isTimerShown = false;
        this.target = null;
        invalidate();
        updateWidget();
        SRGame.getInstance().getGlobalBus().subscribe(this);
    }

    public static TournamentHighlightButton newInstance() {
        TournamentHighlightButton instance = new TournamentHighlightButton();
        return instance;
    }

    @Override // mobi.sr.game.ui.garage.HighlightButton, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
    }

    @Override // mobi.sr.game.ui.garage.HighlightButton, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        updateTarget();
    }

    @Override // mobi.sr.game.ui.garage.HighlightButton, mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
    }

    private void updateTarget() {
        if (this.target != null) {
            long time = this.target.getRemainTime();
            if (this.target.getStatus() != TournamentStatus.SCHEDULED) {
                this.timer.setRemaining(0L);
                updateWidget();
            } else {
                if (time <= TimeConst.FOURTH_DAY_MS) {
                    this.timer.setRemaining(time);
                    if (!this.isTimerShown) {
                        showTimer();
                        return;
                    }
                    return;
                }
                if (this.isTimerShown) {
                    hideTimer();
                }
            }
        }
    }

    private void updateWidget() {
        this.target = null;
        User user = SRGame.getInstance().getUser();
        if (user != null) {
            UserTournaments tournaments = user.getTournaments();
            if (tournaments != null) {
                setDisabled(false);
                if (!tournaments.getActiveTournaments().isEmpty()) {
                    setHighlighted(true);
                    this.timer.setInProc();
                    if (!this.isTimerShown) {
                        showTimer();
                        return;
                    }
                    return;
                }
                setHighlighted(false);
                if (!tournaments.getScheduledTournaments().isEmpty()) {
                    List<UserTournament> list = tournaments.getScheduledTournaments();
                    UserTournament target = list.get(0);
                    int size = list.size();
                    for (int i = 1; i < size; i++) {
                        UserTournament tournament = list.get(i);
                        if (tournament.getRemainTime() < target.getRemainTime()) {
                            target = tournament;
                        }
                    }
                    this.target = target;
                    updateTarget();
                    return;
                }
                if (this.isTimerShown) {
                    hideTimer();
                    return;
                }
                return;
            }
            setDisabled(true);
            setHighlighted(false);
            if (this.isTimerShown) {
                hideTimer();
                return;
            }
            return;
        }
        setDisabled(true);
        setHighlighted(false);
        if (this.isTimerShown) {
            hideTimer();
        }
    }

    private void showTimer() {
        if (!this.isTimerShown) {
            this.timer.clearActions();
            this.timer.setVisible(true);
            this.timer.addAction(Actions.alpha(1.0f, 0.35f, Interpolation.exp10In));
            this.isTimerShown = true;
        }
    }

    private void hideTimer() {
        if (this.isTimerShown) {
            this.timer.clearActions();
            this.timer.addAction(Actions.sequence(Actions.alpha(0.0f, 0.35f, Interpolation.exp10Out), Actions.visible(false)));
            this.isTimerShown = false;
        }
    }

    @Override // mobi.sr.game.ui.garage.HighlightButton, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        if (this.timer != null) {
            float width = getWidth();
            float height = getHeight();
            this.timer.setSize(width, this.timer.getPrefHeight());
            this.timer.setPosition(0.0f, 16.0f + height);
        }
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentStart(Tournament tournament) {
        updateWidget();
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentFinish(Tournament tournament) {
        updateWidget();
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentSchedule(Tournament tournament) {
        updateWidget();
    }

    @Handler
    public void onTournamentStart(OnTournamentEvent.OnTournamentStartEvent event) {
        updateWidget();
    }

    @Handler
    public void onTournamentFinish(OnTournamentEvent.OnTournamentFinishEvent event) {
        updateWidget();
    }

    @Handler
    public void onTournamentSchedule(OnTournamentEvent.OnTournamentScheduleEvent event) {
        updateWidget();
    }
}

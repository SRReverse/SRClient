package mobi.sr.game.ui.tournament;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.UserTournament;
import mobi.sr.logic.tournament.UserTournaments;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentList extends Container {
    private AdaptiveLabel labelActive;
    private AdaptiveLabel labelActiveEmpty;
    private AdaptiveLabel labelFinished;
    private AdaptiveLabel labelScheduled;
    private TournamentListListener listener;
    private SRScrollPane pane;
    private Table root;
    private final TournamentWidget.TournamentWidgetListener widgetListener = new TournamentWidget.TournamentWidgetListener() { // from class: mobi.sr.game.ui.tournament.TournamentList.1
        @Override // mobi.sr.game.ui.tournament.TournamentWidget.TournamentWidgetListener
        public void moreInfoClicked(TournamentWidget sender) {
            if (TournamentList.this.listener != null) {
                TournamentList.this.listener.moreInfoClicked(sender);
            }
        }

        @Override // mobi.sr.game.ui.tournament.TournamentWidget.TournamentWidgetListener
        public void continueClicked(TournamentWidget sender) {
            if (TournamentList.this.listener != null) {
                TournamentList.this.listener.continueClicked(sender);
            }
        }
    };

    public interface TournamentListListener {
        void continueClicked(TournamentWidget tournamentWidget);

        void moreInfoClicked(TournamentWidget tournamentWidget);
    }

    private TournamentList() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        TextureAtlas atlasTournament = SRGame.getInstance().getAtlas("atlas/Tournament.pack");
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        this.root = new Table();
        Table wrapper = new Table() { // from class: mobi.sr.game.ui.tournament.TournamentList.2
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                TournamentList.this.root.setCullingArea(cullingArea);
            }
        };
        wrapper.add(this.root).expand().growX().top();
        this.pane = new SRScrollPane(wrapper);
        this.pane.setFillParent(true);
        addActor(this.pane);
        AdaptiveLabel.AdaptiveLabelStyle styleActive = new AdaptiveLabel.AdaptiveLabelStyle();
        styleActive.font = fontNeuropol;
        styleActive.fontColor = new Color(-1042433);
        styleActive.fontSize = 24.0f;
        styleActive.background = new NinePatchDrawable(atlasCommon.createPatch("menu_title_bg_orange"));
        this.labelActive = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_LIST_ACTIVE", new Object[0]), styleActive);
        this.labelActive.setAlignment(1);
        AdaptiveLabel.AdaptiveLabelStyle styleScheduled = new AdaptiveLabel.AdaptiveLabelStyle();
        styleScheduled.font = fontNeuropol;
        styleScheduled.fontColor = Color.WHITE;
        styleScheduled.fontSize = 24.0f;
        styleScheduled.background = new NinePatchDrawable(atlasCommon.createPatch("menu_title_bg_blue"));
        this.labelScheduled = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_LIST_SCHEDULED", new Object[0]), styleScheduled);
        this.labelScheduled.setAlignment(1);
        AdaptiveLabel.AdaptiveLabelStyle styleFinished = new AdaptiveLabel.AdaptiveLabelStyle();
        styleFinished.font = fontNeuropol;
        styleFinished.fontColor = Color.WHITE;
        styleFinished.fontSize = 24.0f;
        styleFinished.background = new NinePatchDrawable(atlasCommon.createPatch("menu_title_bg_gray"));
        this.labelFinished = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_LIST_FINISHED", new Object[0]), styleFinished);
        this.labelFinished.setAlignment(1);
        AdaptiveLabel.AdaptiveLabelStyle styleActiveEmpty = new AdaptiveLabel.AdaptiveLabelStyle();
        styleActiveEmpty.font = fontTahoma;
        styleActiveEmpty.fontColor = new Color(-961936897);
        styleActiveEmpty.fontSize = 64.0f;
        styleActiveEmpty.background = new TextureRegionDrawable(atlasTournament.findRegion("hint_orange_bg"));
        this.labelActiveEmpty = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_LIST_ACTIVE_EMPTY", new Object[0]), styleActiveEmpty);
        this.labelActiveEmpty.setAlignment(1);
    }

    public static TournamentList newInstance() {
        TournamentList instance = new TournamentList();
        return instance;
    }

    public void setTournaments(UserTournaments tournaments) {
        this.root.clear();
        List<UserTournament> active = tournaments.getActiveTournaments();
        List<UserTournament> scheduled = tournaments.getScheduledTournaments();
        List<Tournament> finished = tournaments.getFinishedTournaments();
        Table t = this.root;
        if (!active.isEmpty()) {
            t.add(this.labelActive).growX().fill(0.5f, 1.0f).height(120.0f).colspan(4).row();
        }
        Cell<?> cell = null;
        if (!active.isEmpty()) {
            for (UserTournament userTournament : active) {
                TournamentWidget widget = TournamentWidget.newInstance(userTournament);
                widget.setListener(this.widgetListener);
                cell = t.add(widget).uniformX();
                if (cell.getColumn() == 3) {
                    cell.row();
                }
            }
            if (cell != null && cell.getColumn() == 0) {
                t.add().uniformX();
                t.add().uniformX();
                t.add().uniformX().row();
            } else if (cell != null && cell.getColumn() == 1) {
                t.add().uniformX();
                t.add().uniformX().row();
            } else if (cell != null && cell.getColumn() == 2) {
                t.add().uniformX().row();
            }
        }
        if (!scheduled.isEmpty()) {
            t.add(this.labelScheduled).expandX().fill(0.5f, 1.0f).height(120.0f).colspan(4).row();
            for (UserTournament userTournament2 : scheduled) {
                TournamentWidget widget2 = TournamentWidget.newInstance(userTournament2);
                widget2.setListener(this.widgetListener);
                cell = t.add(widget2).uniformX();
                if (cell.getColumn() == 3) {
                    cell.row();
                }
            }
            if (cell != null && cell.getColumn() == 0) {
                t.add().uniformX();
                t.add().uniformX();
                t.add().uniformX().row();
            } else if (cell != null && cell.getColumn() == 1) {
                t.add().uniformX();
                t.add().uniformX().row();
            } else if (cell != null && cell.getColumn() == 2) {
                t.add().uniformX().row();
            }
        }
        if (!finished.isEmpty()) {
            t.add(this.labelFinished).expandX().fill(0.5f, 1.0f).height(120.0f).colspan(4).row();
            for (Tournament tournament : finished) {
                TournamentWidget widget3 = TournamentWidget.newInstance(tournament);
                widget3.setListener(this.widgetListener);
                cell = t.add(widget3).uniformX();
                if (cell.getColumn() == 3) {
                    cell.row();
                }
            }
            if (cell != null && cell.getColumn() == 0) {
                t.add().uniformX();
                t.add().uniformX();
                t.add().uniformX().row();
            } else if (cell != null && cell.getColumn() == 1) {
                t.add().uniformX();
                t.add().uniformX().row();
            } else if (cell != null && cell.getColumn() == 2) {
                t.add().uniformX().row();
            }
        }
    }

    public void setListener(TournamentListListener listener) {
        this.listener = listener;
    }
}

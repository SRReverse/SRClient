package mobi.sr.game.ui.menu.tournament;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.TournamentStage;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveLabelBg;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.notify.events.OnTournamentEvent;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.tournament.ITournamentListener;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.UserTournament;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class TournamentEnemyMenu extends MenuBase implements ITournamentListener {
    private static final float TIME_AUTO_UPDATE = 10.0f;
    private static final float TIME_UPDATE_FREEZE = 10.0f;
    private SRTextButton buttonRules;
    private SRTextButton buttonUpdate;
    private LeaderWidget leaderWidget;
    private TournamentEnemyMenuListener listener;
    private float timeAutoUpdate;
    private float timeUpdateFreeze;
    private UserTournament userTournament;
    private WinCountWidget winCountWidget;
    private static final String TAG = TournamentEnemyMenu.class.getSimpleName();

    /* JADX INFO: loaded from: classes3.dex */
    public static abstract class TournamentEnemyMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void autoUpdateTick();

        public abstract void rulesClicked();

        public abstract void tournamentFinished(Tournament tournament);

        public abstract void updateClicked();
    }

    public TournamentEnemyMenu(TournamentStage stage) {
        super(stage, false);
        TextureAtlas atlasTournament = SRGame.getInstance().getAtlas("atlas/Tournament.pack");
        this.buttonRules = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TOURNAMENT_ENEMY_MENU_RULES", new Object[0]));
        addActor(this.buttonRules);
        this.buttonUpdate = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TOURNAMENT_ENEMY_MENU_UPDATE", new Object[0]));
        addActor(this.buttonUpdate);
        this.winCountWidget = WinCountWidget.newInstance(atlasTournament);
        addActor(this.winCountWidget);
        this.leaderWidget = LeaderWidget.newInstance(atlasTournament);
        this.leaderWidget.setVisible(false);
        addActor(this.leaderWidget);
        this.timeUpdateFreeze = 0.0f;
        this.timeAutoUpdate = 0.0f;
        addListeners();
        SRGame.getInstance().getGlobalBus().subscribe(this);
    }

    private void addListeners() {
        this.buttonRules.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.tournament.TournamentEnemyMenu.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && TournamentEnemyMenu.this.listener != null) {
                    TournamentEnemyMenu.this.listener.rulesClicked();
                }
            }
        });
        this.buttonUpdate.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.tournament.TournamentEnemyMenu.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && TournamentEnemyMenu.this.listener != null) {
                    TournamentEnemyMenu.this.timeAutoUpdate = 0.0f;
                    TournamentEnemyMenu.this.timeUpdateFreeze = 10.0f;
                    TournamentEnemyMenu.this.buttonUpdate.setDisabled(true);
                    TournamentEnemyMenu.this.listener.updateClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.timeUpdateFreeze > 0.0f) {
            this.timeUpdateFreeze -= delta;
            if (this.timeUpdateFreeze <= 0.0f) {
                this.timeUpdateFreeze = 0.0f;
                this.buttonUpdate.setDisabled(false);
            }
        }
        if (isVisible() && this.userTournament != null && this.userTournament.getEnemy() == null) {
            this.timeAutoUpdate += delta;
            if (this.timeAutoUpdate >= 10.0f) {
                this.timeAutoUpdate = 0.0f;
                Gdx.app.debug(TAG, "autoUpdateTick");
                if (this.listener != null) {
                    this.listener.autoUpdateTick();
                }
            }
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.buttonRules.setPosition(-this.buttonRules.getWidth(), height - 150.0f);
        this.buttonUpdate.setPosition(width, height - 150.0f);
        this.winCountWidget.setPosition((width - this.winCountWidget.getWidth()) * 0.5f, height);
        this.leaderWidget.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.leaderWidget.setPosition(width * 0.5f, (height * 0.5f) - 64.0f, 1);
        this.buttonRules.addAction(moveToAction(4.0f, height - 150.0f));
        this.buttonUpdate.addAction(moveToAction((width - this.buttonUpdate.getWidth()) - 4.0f, height - 150.0f));
        this.winCountWidget.addAction(moveToAction((width - this.winCountWidget.getWidth()) * 0.5f, (height - 150.0f) - this.winCountWidget.getHeight()));
        this.leaderWidget.addAction(transparent000Action());
        this.timeAutoUpdate = 0.0f;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.buttonRules.addAction(moveToAction(-this.buttonRules.getWidth(), height - 150.0f));
        this.buttonUpdate.addAction(moveToAction(width, height - 150.0f));
        this.winCountWidget.addAction(moveToAction((width - this.winCountWidget.getWidth()) * 0.5f, height));
        this.leaderWidget.addAction(transparent100Action());
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentStart(Tournament tournament) {
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentFinish(Tournament tournament) {
        if (tournament != null && this.userTournament != null && this.userTournament.getTournamentId() == tournament.getId() && this.listener != null) {
            this.listener.tournamentFinished(tournament);
        }
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentSchedule(Tournament tournament) {
    }

    public void updateMenu() {
        this.winCountWidget.setUserTournament(this.userTournament);
        if (this.userTournament != null && this.userTournament.getEnemy() != null) {
            this.leaderWidget.setVisible(false);
        } else {
            this.leaderWidget.setVisible(true);
        }
        this.timeAutoUpdate = 0.0f;
    }

    public UserTournament getUserTournament() {
        return this.userTournament;
    }

    public void setUserTournament(UserTournament userTournament) {
        this.userTournament = userTournament;
        updateMenu();
    }

    public void setListener(TournamentEnemyMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public void dispose() {
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
    }

    @Handler
    public void onTournamentScheduleEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
    }

    @Handler
    public void onTournamentStartEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
    }

    @Handler
    public void onTournamentFinishEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
        Tournament tournament = event.getTournament();
        if (tournament != null && this.userTournament != null && this.userTournament.getTournamentId() == tournament.getId() && this.listener != null) {
            this.listener.tournamentFinished(tournament);
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class LeaderWidget extends Container {
        private AdaptiveLabel labelLeader;
        private Table root;
        private SearchWidget searchWidget;

        private LeaderWidget(TextureAtlas atlas) {
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            AdaptiveLabel.AdaptiveLabelStyle styleYouLeader = new AdaptiveLabel.AdaptiveLabelStyle();
            styleYouLeader.font = fontNeuropol;
            styleYouLeader.fontColor = Color.WHITE;
            styleYouLeader.fontSize = 96.0f;
            this.labelLeader = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_ENEMY_MENU_YOU_LEADER", new Object[0]), styleYouLeader);
            this.searchWidget = SearchWidget.newInstance(atlas);
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            this.root.add(this.labelLeader).row();
            this.root.add(this.searchWidget);
        }

        public static LeaderWidget newInstance(TextureAtlas atlas) {
            LeaderWidget instance = new LeaderWidget(atlas);
            instance.pack();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class SearchWidget extends Container {
        private Image imageCircle;
        private Image imageCircleRotate1;
        private Image imageCircleRotate2;
        private Image imagePulseGlow;
        private AdaptiveLabelBg labelSearching;

        private SearchWidget(TextureAtlas atlas) {
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.imagePulseGlow = new Image();
            this.imagePulseGlow.setRegion(atlas.findRegion("search_circle_pulse_glow"));
            this.imagePulseGlow.pack();
            addActor(this.imagePulseGlow);
            this.imageCircle = new Image();
            this.imageCircle.setRegion(atlas.findRegion("search_circle"));
            this.imageCircle.pack();
            addActor(this.imageCircle);
            this.imageCircleRotate1 = new Image();
            this.imageCircleRotate1.setRegion(atlas.findRegion("search_circle_p1"));
            this.imageCircleRotate1.pack();
            this.imageCircleRotate1.setOrigin(1);
            addActor(this.imageCircleRotate1);
            this.imageCircleRotate2 = new Image();
            this.imageCircleRotate2.setRegion(atlas.findRegion("search_circle_p2"));
            this.imageCircleRotate2.pack();
            this.imageCircleRotate2.setOrigin(1);
            addActor(this.imageCircleRotate2);
            AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
            style.font = fontNeuropol;
            style.fontSize = 36.0f;
            style.fontColor = Color.WHITE;
            this.labelSearching = AdaptiveLabelBg.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_ENEMY_MENU_SEARCHING_ENEMY", new Object[0]), style, new TextureRegionDrawable(atlas.findRegion("search_title_bg")));
            this.labelSearching.pack();
            addActor(this.labelSearching);
            addActions();
        }

        private void addActions() {
            this.imagePulseGlow.addAction(Actions.forever(Actions.sequence(Actions.alpha(0.0f, 1.5f, Interpolation.exp5), Actions.alpha(1.0f, 1.5f, Interpolation.exp5))));
            this.imageCircleRotate1.addAction(Actions.forever(Actions.rotateBy(-45.0f, 1.0f)));
            this.imageCircleRotate2.addAction(Actions.forever(Actions.rotateBy(45.0f, 1.0f)));
        }

        public static SearchWidget newInstance(TextureAtlas atlas) {
            SearchWidget instance = new SearchWidget(atlas);
            instance.pack();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            float centerX = getWidth() * 0.5f;
            float centerY = getHeight() * 0.5f;
            this.imagePulseGlow.setPosition(centerX, centerY, 1);
            this.imageCircle.setPosition(centerX, centerY, 1);
            this.imageCircleRotate1.setPosition(centerX, centerY, 1);
            this.imageCircleRotate2.setPosition(centerX, centerY, 1);
            this.labelSearching.setPosition(centerX, centerY, 1);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return Math.max(this.imageCircle.getPrefWidth(), this.labelSearching.getPrefWidth());
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return Math.max(this.imageCircle.getPrefHeight(), this.labelSearching.getPrefHeight());
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class WinCountWidget extends Container {
        private Image background;
        private AdaptiveLabel labelTimer;
        private AdaptiveLabel labelTitle;
        private AdaptiveLabel labelValue;
        private Image line;
        private Table root;
        private UserTournament userTournament;

        private WinCountWidget(TextureAtlas atlas) {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setRegion(atlas.findRegion("win_count_bg"));
            addActor(this.background);
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
            styleTitle.font = fontNeuropol;
            styleTitle.fontColor = Color.WHITE;
            styleTitle.fontSize = 42.0f;
            this.labelTitle = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_ENEMY_MENU_WIN_COUNT", new Object[0]), styleTitle);
            AdaptiveLabel.AdaptiveLabelStyle styleValue = new AdaptiveLabel.AdaptiveLabelStyle();
            styleValue.font = fontNeuropol;
            styleValue.fontColor = new Color(-1359019265);
            styleValue.fontSize = 42.0f;
            this.labelValue = AdaptiveLabel.newInstance(styleValue);
            AdaptiveLabel.AdaptiveLabelStyle styleTimer = new AdaptiveLabel.AdaptiveLabelStyle();
            styleTimer.font = fontTahoma;
            styleTimer.fontColor = Color.WHITE;
            styleTimer.fontSize = 24.0f;
            this.labelTimer = AdaptiveLabel.newInstance(styleTimer);
            this.line = new Image();
            this.line.setRegion(atlas.findRegion("win_count_line"));
            Table t = this.root;
            t.add(this.labelTitle).height(85.0f).row();
            t.add(this.line).height(3.0f).row();
            t.add(this.labelValue).height(85.0f).padBottom(5.0f).row();
            t.add(this.labelTimer);
            this.userTournament = null;
            addListeners();
        }

        private void addListeners() {
        }

        public static WinCountWidget newInstance(TextureAtlas atlas) {
            WinCountWidget instance = new WinCountWidget(atlas);
            instance.pack();
            return instance;
        }

        @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void act(float delta) {
            super.act(delta);
            if (this.userTournament != null) {
                setRemainTime(this.userTournament.getRemainTime());
            }
        }

        public void setUserTournament(UserTournament userTournament) {
            this.userTournament = userTournament;
            if (userTournament != null) {
                this.labelValue.setValue(userTournament.getPoints());
                setRemainTime(userTournament.getRemainTime());
            } else {
                this.labelValue.setEmptyText();
                this.labelTimer.setEmptyText();
            }
        }

        private void setRemainTime(long time) {
            this.labelTimer.setFormatText("%s %s", SRGame.getInstance().getString("L_TOURNAMENT_ENEMY_MENU_TIMER_END", new Object[0]), SRUtils.formatRemainTime(time));
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.background.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.background.getPrefHeight();
        }
    }
}

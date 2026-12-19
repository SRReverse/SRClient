package mobi.sr.game.ui.menu.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.EffectImage;
import mobi.sr.game.ui.EffectImageType;
import mobi.sr.game.ui.SRActions;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.top.ITopListener;
import mobi.sr.logic.user.TimersAndCounters;
import mobi.sr.logic.user.User;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes3.dex */
public class TopSelectEnemyMenu extends MenuBase implements ITopListener {
    private SRTextButton buttonUpdate;
    private CooldownWidget cooldownWidget;
    private HasNoTryesWidget hasNoTryesWidget;
    private TopSelectEnemyMenuListener listener;
    private int place;
    private TopLeaderWidget topLeaderWidget;

    public static abstract class TopSelectEnemyMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void needsUpdate();

        public abstract void updateClicked();
    }

    public TopSelectEnemyMenu(GameStage stage) {
        super(stage, false);
        this.topLeaderWidget = TopLeaderWidget.newInstance();
        this.topLeaderWidget.setFillParent(true);
        this.topLeaderWidget.setVisible(false);
        this.topLeaderWidget.setTouchable(Touchable.disabled);
        addActor(this.topLeaderWidget);
        this.buttonUpdate = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_SELECT_ENEMY_MENU_UPDATE", new Object[0]), 18.0f);
        this.buttonUpdate.setVisible(false);
        addActor(this.buttonUpdate);
        this.hasNoTryesWidget = HasNoTryesWidget.newInstance();
        this.hasNoTryesWidget.setVisible(false);
        this.hasNoTryesWidget.pack();
        addActor(this.hasNoTryesWidget);
        this.cooldownWidget = CooldownWidget.newInstance();
        this.cooldownWidget.setVisible(false);
        this.cooldownWidget.pack();
        addActor(this.cooldownWidget);
        this.place = -1;
        addListeners();
    }

    private void addListeners() {
        this.buttonUpdate.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.enemy.TopSelectEnemyMenu.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... params) {
                if (event == 1 && TopSelectEnemyMenu.this.listener != null) {
                    TopSelectEnemyMenu.this.listener.updateClicked();
                }
            }
        });
        this.cooldownWidget.setListener(new CooldownWidget.CooldownWidgetListener() { // from class: mobi.sr.game.ui.menu.enemy.TopSelectEnemyMenu.2
            @Override // mobi.sr.game.ui.menu.enemy.TopSelectEnemyMenu.CooldownWidget.CooldownWidgetListener
            public void timeOut() {
                TopSelectEnemyMenu.this.showButtonUpdate();
                TopSelectEnemyMenu.this.hideCooldown(new CompleteHandler() { // from class: mobi.sr.game.ui.menu.enemy.TopSelectEnemyMenu.2.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        if (TopSelectEnemyMenu.this.listener != null) {
                            TopSelectEnemyMenu.this.listener.needsUpdate();
                        }
                    }
                });
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        User user = SRGame.getInstance().getUser();
        this.place = user.getPlace();
        if (this.place == 1) {
            showTopLeader();
            return;
        }
        TimersAndCounters timersAndCounters = user.getTimersAndCounters();
        int count = timersAndCounters.getCountRemain(TimersAndCounters.TimerType.RATING_RACE);
        if (count > 0) {
            long time = timersAndCounters.getNextTime(TimersAndCounters.TimerType.RATING_RACE);
            if (time > 0) {
                showCooldown(time);
                return;
            } else {
                showButtonUpdate();
                return;
            }
        }
        showHasNoTryes();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        hideButtonUpdate();
        hideTopLeader();
        hideHasNoTryes();
        hideCooldown(null);
    }

    @Override // mobi.sr.logic.top.ITopListener
    public void onPlaceChanged(int place) {
        int lastPlace = this.place;
        this.place = place;
        if (this.place == 1) {
            if (lastPlace != 1) {
                showTopLeader();
                hideButtonUpdate();
                hideHasNoTryes();
                hideCooldown(null);
                return;
            }
            return;
        }
        if (lastPlace == 1) {
            hideTopLeader();
            User user = SRGame.getInstance().getUser();
            TimersAndCounters timersAndCounters = user.getTimersAndCounters();
            int count = timersAndCounters.getCountRemain(TimersAndCounters.TimerType.RATING_RACE);
            if (count > 0) {
                long time = timersAndCounters.getNextTime(TimersAndCounters.TimerType.RATING_RACE);
                if (time > 0) {
                    showCooldown(time);
                    return;
                }
                showButtonUpdate();
                if (this.listener != null) {
                    this.listener.needsUpdate();
                    return;
                }
                return;
            }
            showTopLeader();
        }
    }

    @Override // mobi.sr.logic.top.ITopListener
    public void onRatingChanged(int rating) {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showButtonUpdate() {
        float width = getWidth();
        this.buttonUpdate.setPosition(width, getHeight() - 150.0f);
        this.buttonUpdate.setTouchable(Touchable.disabled);
        this.buttonUpdate.setVisible(true);
        this.buttonUpdate.addAction(Actions.sequence(moveToAction((width - this.buttonUpdate.getWidth()) - 4.0f, getHeight() - 150.0f), Actions.touchable(Touchable.enabled)));
    }

    private void hideButtonUpdate() {
        float width = getWidth();
        this.buttonUpdate.setTouchable(Touchable.disabled);
        this.buttonUpdate.addAction(Actions.sequence(moveToAction(width, getHeight() - 150.0f), Actions.visible(false)));
    }

    private void showTopLeader() {
        this.topLeaderWidget.setAlpha(0.0f);
        this.topLeaderWidget.setVisible(true);
        this.topLeaderWidget.clearActions();
        this.topLeaderWidget.addAction(Actions.sequence(transparent000Action()));
    }

    private void hideTopLeader() {
        this.topLeaderWidget.clearActions();
        this.topLeaderWidget.addAction(Actions.sequence(transparent100Action(), Actions.visible(false)));
    }

    private void showHasNoTryes() {
        float width = getWidth();
        float height = getHeight();
        this.hasNoTryesWidget.setVisible(true);
        this.hasNoTryesWidget.setPosition((width - this.hasNoTryesWidget.getWidth()) * 0.5f, -this.hasNoTryesWidget.getHeight());
        this.hasNoTryesWidget.addAction(Actions.sequence(moveToAction((width - this.hasNoTryesWidget.getWidth()) * 0.5f, (height - this.hasNoTryesWidget.getHeight()) * 0.5f)));
    }

    private void hideHasNoTryes() {
        float width = getWidth();
        this.hasNoTryesWidget.addAction(Actions.sequence(moveToAction((width - this.hasNoTryesWidget.getWidth()) * 0.5f, -this.hasNoTryesWidget.getHeight()), Actions.visible(false)));
    }

    private void showCooldown(long time) {
        float width = getWidth();
        float height = getHeight();
        this.cooldownWidget.setVisible(true);
        this.cooldownWidget.setPosition((width - this.cooldownWidget.getWidth()) * 0.5f, -this.cooldownWidget.getHeight());
        this.cooldownWidget.addAction(Actions.sequence(moveToAction((width - this.cooldownWidget.getWidth()) * 0.5f, (height - this.cooldownWidget.getHeight()) * 0.5f)));
        this.cooldownWidget.start(time);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideCooldown(CompleteHandler handler) {
        float width = getWidth();
        this.cooldownWidget.cancel();
        this.cooldownWidget.addAction(Actions.sequence(moveToAction((width - this.cooldownWidget.getWidth()) * 0.5f, -this.cooldownWidget.getHeight()), Actions.visible(false), SRActions.complete(handler)));
    }

    public void setListener(TopSelectEnemyMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public static class CooldownWidget extends BackgroundTable {
        private long duration;
        private SRUtils.FormattedTime formattedTime;
        private boolean isHandled;
        private AdaptiveLabel labelHour;
        private AdaptiveLabel labelMin;
        private AdaptiveLabel labelSec;
        private AdaptiveLabel labelSp1;
        private AdaptiveLabel labelSp2;
        private AdaptiveLabel labelTitle;
        private CooldownWidgetListener listener;
        private int secs;
        private Table table;
        private long timestamp;

        public interface CooldownWidgetListener {
            void timeOut();
        }

        private CooldownWidget() {
            TextureAtlas atlasEnemy = SRGame.getInstance().getAtlas("atlas/Enemy.pack");
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            setPatch(atlasEnemy.createPatch("frame_blue_bg"));
            AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
            styleTitle.font = fontNeuropol;
            styleTitle.fontColor = Color.WHITE;
            styleTitle.fontSize = 48.0f;
            this.labelTitle = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SELECT_ENEMY_MENU_COOLDOWN_TITLE", new Object[0]), styleTitle);
            this.labelTitle.setAlignment(1);
            this.labelTitle.setWrap(true);
            AdaptiveLabel.AdaptiveLabelStyle styleTimer = new AdaptiveLabel.AdaptiveLabelStyle();
            styleTimer.font = fontNeuropol;
            styleTimer.fontColor = new Color(1039466751);
            styleTimer.fontSize = 48.0f;
            this.labelHour = AdaptiveLabel.newInstance(styleTimer);
            this.labelSp1 = AdaptiveLabel.newInstance(":", styleTimer);
            this.labelMin = AdaptiveLabel.newInstance(styleTimer);
            this.labelSp2 = AdaptiveLabel.newInstance(":", styleTimer);
            this.labelSec = AdaptiveLabel.newInstance(styleTimer);
            Table root = getRoot();
            root.pad(24.0f);
            this.table = new Table();
            root.add(this.labelTitle).padBottom(16.0f).growX().row();
            root.add(this.table).row();
            this.formattedTime = new SRUtils.FormattedTime();
            this.secs = -1;
            setPrefWidth(960.0f);
            setPrefHeight(265.0f);
            this.isHandled = true;
        }

        public static CooldownWidget newInstance() {
            CooldownWidget instance = new CooldownWidget();
            return instance;
        }

        @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void act(float delta) {
            super.act(delta);
            if (!this.isHandled) {
                long past = DateTimeUtils.currentTimeMillis() - this.timestamp;
                long time = this.duration - past < 0 ? 0L : this.duration - past;
                setTime(time);
                if (time <= 0) {
                    if (this.listener != null) {
                        this.listener.timeOut();
                    }
                    this.isHandled = true;
                }
            }
        }

        public void setListener(CooldownWidgetListener listener) {
            this.listener = listener;
        }

        private void setTime(long time) {
            SRUtils.FormattedTime ft = this.formattedTime;
            SRUtils.formatTime(ft, time);
            if (this.secs != ft.timeSec) {
                this.table.clear();
                if (ft.timeHour > 0) {
                    this.labelHour.setValue(ft.timeHour);
                    this.labelHour.setAlignment(1);
                    this.table.add(this.labelHour);
                    this.table.add(this.labelSp1);
                }
                this.labelMin.setFormatText("%02d", Long.valueOf(ft.partMin));
                this.labelMin.setAlignment(1);
                this.table.add(this.labelMin).minWidth(130.0f);
                this.table.add(this.labelSp2);
                this.labelSec.setFormatText("%02d", Long.valueOf(ft.partSec));
                this.labelSec.setAlignment(1);
                this.table.add(this.labelSec).minWidth(130.0f);
            }
        }

        public void start(long time) {
            this.timestamp = DateTimeUtils.currentTimeMillis();
            this.duration = time;
            this.isHandled = false;
        }

        public void cancel() {
            this.isHandled = true;
        }
    }

    public static class HasNoTryesWidget extends BackgroundTable {
        private AdaptiveLabel labelText;

        private HasNoTryesWidget() {
            TextureAtlas atlasEnemy = SRGame.getInstance().getAtlas("atlas/Enemy.pack");
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            setPatch(atlasEnemy.createPatch("frame_blue_bg"));
            AdaptiveLabel.AdaptiveLabelStyle styleText = new AdaptiveLabel.AdaptiveLabelStyle();
            styleText.font = fontNeuropol;
            styleText.fontColor = Color.WHITE;
            styleText.fontSize = 48.0f;
            this.labelText = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SELECT_ENEMY_MENU_HAS_NO_TRYES", new Object[0]), styleText);
            this.labelText.setAlignment(1);
            this.labelText.setWrap(true);
            Table root = getRoot();
            root.pad(24.0f);
            root.add(this.labelText).growX();
            setPrefWidth(960.0f);
            setPrefHeight(265.0f);
        }

        public static HasNoTryesWidget newInstance() {
            HasNoTryesWidget instance = new HasNoTryesWidget();
            return instance;
        }
    }

    public static class TopLeaderWidget extends Container {
        private ArmWidget armWidget;
        private Image background;
        private AdaptiveLabel labelLeader;
        private EffectImage leaderFlashDown;
        private EffectImage leaderFlashUp;
        private LinesWidget linesWidget;

        private TopLeaderWidget() {
            TextureAtlas atlasEnemy = SRGame.getInstance().getAtlas("atlas/Enemy.pack");
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.linesWidget = LinesWidget.newInstance();
            addActor(this.linesWidget);
            this.background = new Image();
            this.background.setRegion(atlasEnemy.findRegion("leader_title_bg"));
            this.background.setMinPref(true);
            addActor(this.background);
            AdaptiveLabel.AdaptiveLabelStyle styleLeader = new AdaptiveLabel.AdaptiveLabelStyle();
            styleLeader.font = fontNeuropol;
            styleLeader.fontColor = Color.WHITE;
            styleLeader.fontSize = 72.0f;
            this.labelLeader = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_ENEMY_STAGE_YOU_TOP_LEADER", new Object[0]), styleLeader);
            this.labelLeader.setAlignment(1);
            addActor(this.labelLeader);
            this.leaderFlashUp = new EffectImage();
            this.leaderFlashUp.setEffectType(EffectImageType.SCREEN);
            this.leaderFlashUp.setRegion(atlasEnemy.findRegion("leader_flash"));
            this.leaderFlashUp.pack();
            this.leaderFlashUp.setOrigin(1);
            addActor(this.leaderFlashUp);
            this.leaderFlashDown = new EffectImage();
            this.leaderFlashDown.setEffectType(EffectImageType.SCREEN);
            this.leaderFlashDown.setRegion(atlasEnemy.findRegion("leader_flash"));
            this.leaderFlashDown.pack();
            this.leaderFlashDown.setOrigin(1);
            addActor(this.leaderFlashDown);
            this.armWidget = new ArmWidget();
            this.armWidget.pack();
            addActor(this.armWidget);
        }

        @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void act(float delta) {
            super.act(delta);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            float width = getWidth();
            float height = getHeight();
            this.background.setSize(width, this.background.getPrefHeight());
            this.background.setPosition(0.0f, ((height - this.background.getHeight()) * 0.5f) + 64.0f);
            this.labelLeader.setSize(this.background.getWidth(), this.background.getHeight());
            this.labelLeader.setPosition(this.background.getX(), this.background.getY());
            this.linesWidget.setSize(width, this.linesWidget.getPrefHeight());
            this.linesWidget.setPosition(0.0f, (this.background.getY() + (this.background.getHeight() * 0.5f)) - (this.linesWidget.getHeight() * 0.5f));
            this.armWidget.setPosition((width - this.armWidget.getWidth()) * 0.5f, (this.background.getY() - this.armWidget.getHeight()) - 36.0f);
            addFlashDown();
            addFlashUp();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addFlashDown() {
            float width = getWidth();
            this.leaderFlashDown.setScale(0.0f);
            this.leaderFlashDown.clearActions();
            this.leaderFlashDown.setPosition((-this.leaderFlashDown.getWidth()) * 0.5f, this.background.getY() - (this.leaderFlashDown.getHeight() * 0.5f));
            this.leaderFlashDown.addAction(Actions.sequence(Actions.delay(2.0f), Actions.parallel(Actions.scaleTo(1.0f, 1.0f, 0.5f, Interpolation.linear), Actions.moveTo(this.leaderFlashDown.getWidth() + width, this.background.getY() - (this.leaderFlashDown.getHeight() * 0.5f), 1.0f, Interpolation.linear)), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.menu.enemy.TopSelectEnemyMenu.TopLeaderWidget.1
                @Override // java.lang.Runnable
                public void run() {
                    TopLeaderWidget.this.addFlashDown();
                }
            })));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addFlashUp() {
            float width = getWidth();
            this.leaderFlashUp.setScale(0.0f);
            this.leaderFlashUp.clearActions();
            this.leaderFlashUp.setPosition(width - (this.leaderFlashUp.getWidth() * 0.5f), this.background.getTop() - (this.leaderFlashUp.getHeight() * 0.5f));
            this.leaderFlashUp.addAction(Actions.sequence(Actions.delay(2.5f), Actions.parallel(Actions.scaleTo(1.0f, 1.0f, 0.5f, Interpolation.linear), Actions.moveTo(-this.leaderFlashUp.getWidth(), this.background.getTop() - (this.leaderFlashUp.getHeight() * 0.5f), 1.0f, Interpolation.linear)), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.menu.enemy.TopSelectEnemyMenu.TopLeaderWidget.2
                @Override // java.lang.Runnable
                public void run() {
                    TopLeaderWidget.this.addFlashUp();
                }
            })));
        }

        public static TopLeaderWidget newInstance() {
            TopLeaderWidget instance = new TopLeaderWidget();
            return instance;
        }

        public static class LinesWidget extends Widget {
            private static final float SPEED = 250.0f;
            private float offset;
            private TextureRegion region;

            private LinesWidget() {
                TextureAtlas atlasEnemy = SRGame.getInstance().getAtlas("atlas/Enemy.pack");
                this.region = atlasEnemy.findRegion("leader_line");
                this.offset = 0.0f;
            }

            public static LinesWidget newInstance() {
                LinesWidget instance = new LinesWidget();
                return instance;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
            public void draw(Batch batch, float parentAlpha) {
                super.draw(batch, parentAlpha);
                Color color = getColor();
                batch.setColor(color.r, color.g, color.b, color.a * parentAlpha);
                getX();
                float y = getY();
                float width = getWidth();
                getHeight();
                float regionWidth = this.region.getRegionWidth();
                float regionHeight = this.region.getRegionHeight();
                float offset = this.offset;
                for (float lx = (-regionWidth) + offset; lx < width + regionWidth; lx += regionWidth) {
                    batch.draw(this.region, lx, y, regionWidth, regionHeight);
                }
            }

            @Override // com.badlogic.gdx.scenes.scene2d.Actor
            public void act(float delta) {
                super.act(delta);
                this.offset += 250.0f * delta;
                this.offset %= this.region.getRegionWidth();
            }

            @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
            public float getPrefWidth() {
                return this.region.getRegionWidth();
            }

            @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
            public float getPrefHeight() {
                return this.region.getRegionHeight();
            }
        }

        public static class ArmWidget extends Container {
            private Image imageArm;
            private Image imageRound1;
            private EffectImage imageRound2;

            private ArmWidget() {
                TextureAtlas atlasEnemy = SRGame.getInstance().getAtlas("atlas/Enemy.pack");
                this.imageRound1 = new Image();
                this.imageRound1.setMinPref(true);
                this.imageRound1.setRegion(atlasEnemy.findRegion("leader_round1"));
                addActor(this.imageRound1);
                this.imageRound2 = new EffectImage();
                this.imageRound2.setEffectType(EffectImageType.SCREEN);
                this.imageRound2.setMinPref(true);
                this.imageRound2.setRegion(atlasEnemy.findRegion("leader_round2"));
                addActor(this.imageRound2);
                this.imageArm = new Image();
                this.imageArm.setMinPref(true);
                this.imageArm.setRegion(atlasEnemy.findRegion("leader_arm"));
                addActor(this.imageArm);
                addActions();
            }

            private void addActions() {
                this.imageRound2.addAction(Actions.forever(Actions.sequence(Actions.alpha(0.0f, 1.25f, Interpolation.exp5), Actions.delay(0.75f), Actions.alpha(1.0f, 1.25f, Interpolation.exp5), Actions.delay(0.75f))));
                this.imageArm.addAction(Actions.forever(Actions.sequence(Actions.delay(2.5f), Actions.moveTo(0.0f, 15.0f, 0.15f, Interpolation.pow2), Actions.parallel(Actions.moveTo(0.0f, 0.0f, 0.4f, Interpolation.pow2), Actions.sequence(Actions.rotateTo(-10.0f, 0.1f, Interpolation.pow2), Actions.rotateTo(10.0f, 0.2f, Interpolation.pow2), Actions.rotateTo(0.0f, 0.1f, Interpolation.pow2))))));
            }

            public static ArmWidget newInstance() {
                ArmWidget instance = new ArmWidget();
                return instance;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
            public void layout() {
                super.layout();
                float width = getWidth();
                float height = getHeight();
                this.imageRound1.setSize(width, height);
                this.imageRound2.setSize(width, height);
                this.imageArm.setSize(width, height);
                this.imageArm.setOrigin(0.5f * width, 0.35f * height);
            }

            @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
            public float getPrefWidth() {
                return this.imageRound1.getPrefWidth();
            }

            @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
            public float getPrefHeight() {
                return this.imageRound1.getPrefHeight();
            }
        }
    }
}

package mobi.sr.game.ui.menu.challenge;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.challenge.ChallengeCooldownWidget;
import mobi.sr.game.ui.challenge.ChallengeTrackList;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.menu.MenuTitle;
import mobi.sr.game.ui.windows.OkWindow;
import mobi.sr.game.ui.windows.OkWindowBase;
import mobi.sr.logic.challenge.ChallengeItem;
import mobi.sr.logic.challenge.ChallengeTrack;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeTrackListMenu extends MenuBase {
    private Image background;
    private ChallengeCooldownFrameWidget challengeCooldownFrameWidget;
    private ChallengeItem challengeItem;
    private ChallengeItemStateWidget challengeItemStateWidget;
    private ChallengeTrackList challengeTrackList;
    private ChallengeTrackListMenuListener listener;
    private MenuTitle menuTitle;
    private OkWindow okWindowAttemptsHasEnded;
    private OkWindow okWindowRaceIsNotAvailable;

    public static abstract class ChallengeTrackListMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void challengeTackClicked(ChallengeTrack challengeTrack);

        public abstract void unactiveChallengeItem();
    }

    public ChallengeTrackListMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasCommon.findRegion("menu_bg_gray"));
        addActor(this.background);
        this.background.toBack();
        this.menuTitle = MenuTitle.newInstance(MenuTitle.MenuTitleColor.ORANGE, SRGame.getInstance().getString("L_CHALLENGE_TRACK_LIST_MENU_TITLE", new Object[0]));
        addActor(this.menuTitle);
        this.challengeItemStateWidget = ChallengeItemStateWidget.newInstance();
        addActor(this.challengeItemStateWidget);
        this.challengeTrackList = ChallengeTrackList.newInstance();
        addActor(this.challengeTrackList);
        this.challengeCooldownFrameWidget = ChallengeCooldownFrameWidget.newInstance();
        this.challengeCooldownFrameWidget.setVisible(false);
        addActor(this.challengeCooldownFrameWidget);
        this.okWindowRaceIsNotAvailable = new OkWindow(SRGame.getInstance().getString("L_CHALLENGE_TRACK_LIST_MENU_WINDOW_RACE_IS_NOT_AVAILABLE_TITLE", new Object[0]), SRGame.getInstance().getString("L_CHALLENGE_TRACK_LIST_MENU_WINDOW_RACE_IS_NOT_AVAILABLE_MESSAGE", new Object[0]));
        stage.addActor(this.okWindowRaceIsNotAvailable);
        this.okWindowAttemptsHasEnded = new OkWindow(SRGame.getInstance().getString("L_CHALLENGE_TRACK_LIST_MENU_WINDOW_ATTEMPTS_HAS_ENDED_TITLE", new Object[0]), SRGame.getInstance().getString("L_CHALLENGE_TRACK_LIST_MENU_WINDOW_ATTEMPTS_HAS_ENDED_MESSAGE", new Object[0]));
        stage.addActor(this.okWindowAttemptsHasEnded);
        this.challengeItem = null;
        addListeners();
    }

    private void addListeners() {
        this.challengeTrackList.setListener(new ChallengeTrackList.ChallengeTrackListListener() { // from class: mobi.sr.game.ui.menu.challenge.ChallengeTrackListMenu.1
            @Override // mobi.sr.game.ui.challenge.ChallengeTrackList.ChallengeTrackListListener
            public void challengeTrackClicked(ChallengeTrack challengeTrack) {
                if (ChallengeTrackListMenu.this.challengeItem.getTryes() <= 0) {
                    ChallengeTrackListMenu.this.okWindowAttemptsHasEnded.show();
                } else if (ChallengeTrackListMenu.this.challengeItem.getTimer() > 0) {
                    ChallengeTrackListMenu.this.okWindowRaceIsNotAvailable.show();
                } else if (ChallengeTrackListMenu.this.listener != null) {
                    ChallengeTrackListMenu.this.listener.challengeTackClicked(challengeTrack);
                }
            }
        });
        this.okWindowRaceIsNotAvailable.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.ui.menu.challenge.ChallengeTrackListMenu.2
            @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
            public void okClicked() {
                ChallengeTrackListMenu.this.okWindowRaceIsNotAvailable.hide();
            }

            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                ChallengeTrackListMenu.this.okWindowRaceIsNotAvailable.hide();
            }
        });
        this.okWindowAttemptsHasEnded.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.ui.menu.challenge.ChallengeTrackListMenu.3
            @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
            public void okClicked() {
                ChallengeTrackListMenu.this.okWindowAttemptsHasEnded.hide();
            }

            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                ChallengeTrackListMenu.this.okWindowAttemptsHasEnded.hide();
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        updateState();
    }

    private void updateState() {
        if (this.challengeItem != null) {
            if (this.challengeItem.isActive()) {
                if (this.challengeItem.getTryes() > 0) {
                    this.challengeItemStateWidget.setRemainAttempts(this.challengeItem.getTryes());
                    if (this.challengeItem.getTimer() > 0) {
                        this.challengeCooldownFrameWidget.setVisible(true);
                        this.challengeCooldownFrameWidget.setRemainTime(this.challengeItem.getTimer());
                        this.challengeItemStateWidget.setRemainTime(this.challengeItem.getTimer());
                        return;
                    } else {
                        this.challengeCooldownFrameWidget.setVisible(false);
                        this.challengeItemStateWidget.setTimerStart();
                        return;
                    }
                }
                this.challengeItemStateWidget.setTimerEmpty();
                this.challengeItemStateWidget.setRemainAttempts(0);
                return;
            }
            if (this.listener != null) {
                this.listener.unactiveChallengeItem();
            }
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        float posY = height - this.menuTitle.getPrefHeight();
        this.background.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.menuTitle.setSize(0.6f * width, this.menuTitle.getPrefHeight());
        this.menuTitle.setPosition((width - this.menuTitle.getWidth()) * 0.5f, height);
        this.challengeItemStateWidget.setSize(width, this.challengeItemStateWidget.getPrefHeight());
        this.challengeItemStateWidget.setPosition(-this.challengeItemStateWidget.getWidth(), posY - this.challengeItemStateWidget.getHeight());
        this.challengeTrackList.setSize(width, this.challengeItemStateWidget.getY());
        this.challengeTrackList.setPosition(width, 0.0f);
        this.challengeCooldownFrameWidget.setSize(width, height);
        this.challengeCooldownFrameWidget.setPosition(-width, 0.0f);
        this.background.addAction(transparent000Action());
        this.menuTitle.addAction(moveToAction((width - this.menuTitle.getWidth()) * 0.5f, posY));
        this.challengeItemStateWidget.addAction(moveToAction(0.0f, posY - this.challengeItemStateWidget.getHeight()));
        this.challengeTrackList.addAction(moveToAction(0.0f, 0.0f));
        this.challengeCooldownFrameWidget.addAction(moveToAction(0.0f, 0.0f));
        updateState();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        float posY = height - this.menuTitle.getPrefHeight();
        this.background.addAction(transparent100Action());
        this.menuTitle.addAction(moveToAction((width - this.menuTitle.getWidth()) * 0.5f, height));
        this.challengeItemStateWidget.addAction(moveToAction(-this.challengeItemStateWidget.getWidth(), posY - this.challengeItemStateWidget.getHeight()));
        this.challengeTrackList.addAction(moveToAction(width, 0.0f));
        this.challengeCooldownFrameWidget.addAction(moveToAction(-width, 0.0f));
    }

    public void setChallengeItem(ChallengeItem challengeItem) {
        this.challengeItem = challengeItem;
        this.challengeTrackList.setChallengeItem(challengeItem);
    }

    public ChallengeItem getChallengeItem() {
        return this.challengeItem;
    }

    public void setListener(ChallengeTrackListMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public static class ChallengeCooldownFrameWidget extends Container {
        private ChallengeCooldownWidget challengeCooldownWidget = ChallengeCooldownWidget.newInstance();

        private ChallengeCooldownFrameWidget() {
            addActor(this.challengeCooldownWidget);
        }

        public static ChallengeCooldownFrameWidget newInstance() {
            ChallengeCooldownFrameWidget instance = new ChallengeCooldownFrameWidget();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void draw(Batch batch, float parentAlpha) {
            boolean clip = clipBegin();
            super.draw(batch, parentAlpha);
            if (clip) {
                clipEnd();
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            float width = getWidth();
            float height = getHeight();
            this.challengeCooldownWidget.setSize(width, this.challengeCooldownWidget.getPrefHeight());
            this.challengeCooldownWidget.setPosition(0.0f, (height - this.challengeCooldownWidget.getHeight()) * 0.5f);
        }

        public void setRemainTime(long remainTime) {
            this.challengeCooldownWidget.setRemainTime(remainTime);
        }
    }

    public static class ChallengeItemStateWidget extends Container {
        private RemainAttemptsWidget remainAttemptsWidget;
        private Table root;
        private TimerWidget timerWidget;

        private ChallengeItemStateWidget() {
            TextureAtlas atlasChallenge = SRGame.getInstance().getAtlas("atlas/Challenge.pack");
            this.root = new Table();
            this.root.setBackground(new NinePatchDrawable(atlasChallenge.createPatch("challenge_state_bg")));
            this.root.setFillParent(true);
            addActor(this.root);
            this.timerWidget = TimerWidget.newInstance();
            this.remainAttemptsWidget = RemainAttemptsWidget.newInstance();
            this.root.add(this.timerWidget).expand().right();
            this.root.add().expand();
            this.root.add(this.remainAttemptsWidget).expand().left();
        }

        public static ChallengeItemStateWidget newInstance() {
            ChallengeItemStateWidget instance = new ChallengeItemStateWidget();
            return instance;
        }

        public void setTimerStart() {
            this.timerWidget.setTimerEmpty();
        }

        public void setTimerEmpty() {
            this.timerWidget.setTimerEmpty();
        }

        public void setRemainTime(long remainTime) {
            this.timerWidget.setRemainTime(remainTime);
        }

        public void setRemainAttempts(int value) {
            this.remainAttemptsWidget.setRemainAttempts(value);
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

    public static class RemainAttemptsWidget extends Container {
        private AdaptiveLabel labelText;
        private AdaptiveLabel labelValue;
        private Table root;

        private RemainAttemptsWidget() {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            AdaptiveLabel.AdaptiveLabelStyle styleTahoma = new AdaptiveLabel.AdaptiveLabelStyle();
            styleTahoma.font = fontTahoma;
            styleTahoma.fontColor = Color.WHITE;
            styleTahoma.fontSize = 32.0f;
            AdaptiveLabel.AdaptiveLabelStyle styleNeuropol = new AdaptiveLabel.AdaptiveLabelStyle();
            styleNeuropol.font = fontNeuropol;
            styleNeuropol.fontColor = Color.WHITE;
            styleNeuropol.fontSize = 42.0f;
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            this.labelText = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CHALLENGE_TRACK_LIST_MENU_REMAIN_ATTEMPTS", new Object[0]), styleTahoma);
            this.labelValue = AdaptiveLabel.newInstance(styleNeuropol);
            this.root.add(this.labelText);
            this.root.add(this.labelValue);
        }

        public static RemainAttemptsWidget newInstance() {
            RemainAttemptsWidget instance = new RemainAttemptsWidget();
            return instance;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setRemainAttempts(int value) {
            this.labelValue.setValue(value);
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

    public static class TimerWidget extends Container {
        private AdaptiveLabel labelMinUnit;
        private AdaptiveLabel labelMinValue;
        private AdaptiveLabel labelMsg;
        private AdaptiveLabel labelSecUnit;
        private AdaptiveLabel labelSecValue;
        private Table tableTimer;

        private TimerWidget() {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            AdaptiveLabel.AdaptiveLabelStyle styleTahoma = new AdaptiveLabel.AdaptiveLabelStyle();
            styleTahoma.font = fontTahoma;
            styleTahoma.fontColor = Color.WHITE;
            styleTahoma.fontSize = 32.0f;
            AdaptiveLabel.AdaptiveLabelStyle styleNeuropol = new AdaptiveLabel.AdaptiveLabelStyle();
            styleNeuropol.font = fontNeuropol;
            styleNeuropol.fontColor = Color.WHITE;
            styleNeuropol.fontSize = 42.0f;
            this.labelMinValue = AdaptiveLabel.newInstance(styleNeuropol);
            this.labelMinValue.setAlignment(16);
            this.labelMinUnit = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CHALLENGE_TRACK_LIST_MENU_MIN", new Object[0]), styleTahoma);
            this.labelSecValue = AdaptiveLabel.newInstance(styleNeuropol);
            this.labelSecValue.setAlignment(16);
            this.labelSecUnit = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CHALLENGE_TRACK_LIST_MENU_SEC", new Object[0]), styleTahoma);
            this.tableTimer = new Table();
            this.tableTimer.add(this.labelMinValue).minWidth(120.0f);
            this.tableTimer.add(this.labelMinUnit);
            this.tableTimer.add(this.labelSecValue).minWidth(120.0f);
            this.tableTimer.add(this.labelSecUnit);
            this.tableTimer.setFillParent(true);
            addActor(this.tableTimer);
            this.labelMsg = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CHALLENGE_TRACK_LIST_MENU_START", new Object[0]), styleTahoma);
            this.labelMsg.setAlignment(1);
            this.labelMsg.setFillParent(true);
            addActor(this.labelMsg);
            setTimerEmpty();
        }

        public static TimerWidget newInstance() {
            TimerWidget instance = new TimerWidget();
            return instance;
        }

        public void setRemainTime(long remainTime) {
            this.tableTimer.setVisible(true);
            this.labelMsg.setVisible(false);
            long remainTimeSec = remainTime / 1000;
            long sec = remainTimeSec % 60;
            long min = remainTimeSec / 60;
            if (min > 0) {
                this.labelMinValue.setVisible(true);
                this.labelMinUnit.setVisible(true);
                this.labelMinValue.setValue(min);
            } else {
                this.labelMinValue.setVisible(false);
                this.labelMinUnit.setVisible(false);
            }
            this.labelSecValue.setFormatText("%02d", Long.valueOf(sec));
        }

        public void setTimerStart() {
            this.tableTimer.setVisible(false);
            this.labelMsg.setVisible(true);
        }

        public void setTimerEmpty() {
            this.tableTimer.setVisible(false);
            this.labelMsg.setVisible(false);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return Math.max(this.tableTimer.getPrefWidth(), this.labelMsg.getPrefWidth());
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return Math.max(this.tableTimer.getPrefHeight(), this.labelMsg.getPrefHeight());
        }
    }
}

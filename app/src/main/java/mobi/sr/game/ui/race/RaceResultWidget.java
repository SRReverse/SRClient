package mobi.sr.game.ui.race;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.AnimationVisibleManager;
import mobi.sr.game.ui.BlueprintWidget;
import mobi.sr.game.ui.ToolsWidget;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.items.wrappers.Tools;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.award.RaceAward;

/* JADX INFO: loaded from: classes3.dex */
public class RaceResultWidget extends BackgroundTable {
    private static final float BONUS_WIDGET_SIZE = 150.0f;
    private static final float SHOW_ITEM_DELAY = 0.01f;
    private static final float SHOW_ITEM_TIME = 0.05f;
    private static final float SHOW_TIME = 0.25f;
    private AnimationVisibleManager animationVisibleManager;
    private Drawable backgroundBlue;
    private Drawable backgroundRed;
    private SRSound blopSound;
    private SRTextButton buttonContinue;
    private SRTextButton buttonRetry;
    private NinePatchDrawable drawableSectionBgBlue;
    private NinePatchDrawable drawableSectionBgRed;
    private Drawable iconBigDollar;
    private Drawable iconBigMoney;
    private Drawable lineBlue;
    private Drawable lineRed;
    private RaceResultWidgetListener listener;
    private RaceAward raceAward;
    private AdaptiveLabel.AdaptiveLabelStyle styleLabel;
    private AdaptiveLabel.AdaptiveLabelStyle styleLabelBigBlue;
    private AdaptiveLabel.AdaptiveLabelStyle styleLabelBigBlueBg;
    private AdaptiveLabel.AdaptiveLabelStyle styleLabelBigGreen;
    private AdaptiveLabel.AdaptiveLabelStyle styleLabelBigRed;
    private AdaptiveLabel.AdaptiveLabelStyle styleLabelBigRedBg;
    private Table tableButtons;

    public interface RaceResultWidgetListener {
        void continueClicked();

        void retryClicked();
    }

    public RaceResultWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        this.backgroundBlue = new TextureRegionDrawable(atlasCommon.findRegion("menu_bg_blue"));
        this.backgroundRed = new TextureRegionDrawable(atlasCommon.findRegion("menu_bg_red"));
        this.lineBlue = new TextureRegionDrawable(atlasRace.findRegion("race_result_line_blue"));
        this.lineRed = new TextureRegionDrawable(atlasRace.findRegion("race_result_line_red"));
        this.styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleLabel.font = fontNeuropol;
        this.styleLabel.fontColor = Color.WHITE;
        this.styleLabel.fontSize = 64.0f;
        AdaptiveLabel.AdaptiveLabelStyle styleLabelBigBase = new AdaptiveLabel.AdaptiveLabelStyle();
        styleLabelBigBase.font = fontNeuropol;
        styleLabelBigBase.fontSize = 64.0f;
        this.drawableSectionBgRed = new NinePatchDrawable(atlasCommon.createPatch("menu_title_bg_orange"));
        this.drawableSectionBgBlue = new NinePatchDrawable(atlasCommon.createPatch("menu_title_bg_blue"));
        this.styleLabelBigRed = new AdaptiveLabel.AdaptiveLabelStyle(styleLabelBigBase);
        this.styleLabelBigRed.fontColor = new Color(-4194049);
        this.styleLabelBigBlue = new AdaptiveLabel.AdaptiveLabelStyle(styleLabelBigBase);
        this.styleLabelBigBlue.fontColor = new Color(15794175);
        this.styleLabelBigGreen = new AdaptiveLabel.AdaptiveLabelStyle(styleLabelBigBase);
        this.styleLabelBigGreen.fontColor = new Color(12583167);
        this.styleLabelBigRedBg = new AdaptiveLabel.AdaptiveLabelStyle(styleLabelBigBase);
        this.styleLabelBigRedBg.fontColor = new Color(-4194049);
        this.styleLabelBigRedBg.background = this.drawableSectionBgRed;
        this.styleLabelBigBlueBg = new AdaptiveLabel.AdaptiveLabelStyle(styleLabelBigBase);
        this.styleLabelBigBlueBg.fontColor = new Color(15794175);
        this.styleLabelBigBlueBg.background = this.drawableSectionBgBlue;
        this.iconBigMoney = new TextureRegionDrawable(atlasCommon.findRegion("icon_big_money"));
        this.iconBigDollar = new TextureRegionDrawable(atlasCommon.findRegion("icon_big_dollar"));
        this.tableButtons = new Table();
        this.tableButtons.defaults().pad(8.0f);
        this.buttonRetry = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_RACE_RESULT_WIDGET_RETRY", new Object[0]), 22.0f);
        this.buttonRetry.setTransform(true);
        this.buttonContinue = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_RACE_RESULT_WIDGET_CONTINUE", new Object[0]), 22.0f);
        this.buttonContinue.setTransform(true);
        this.tableButtons.add(this.buttonContinue);
        this.tableButtons.add(this.buttonRetry);
        this.tableButtons.setTransform(true);
        this.tableButtons.pack();
        addActor(this.tableButtons);
        setVisible(false);
        this.animationVisibleManager = new AnimationVisibleManager(this);
        this.blopSound = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        addListeners();
    }

    private void addListeners() {
        this.buttonRetry.addObserver(new IObserver() { // from class: mobi.sr.game.ui.race.RaceResultWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && RaceResultWidget.this.listener != null) {
                    RaceResultWidget.this.listener.retryClicked();
                }
            }
        });
        this.buttonContinue.addObserver(new IObserver() { // from class: mobi.sr.game.ui.race.RaceResultWidget.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && RaceResultWidget.this.listener != null) {
                    RaceResultWidget.this.listener.continueClicked();
                }
            }
        });
        this.animationVisibleManager.setAnimator(new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.race.RaceResultWidget.3
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                return Actions.sequence(Actions.alpha(0.0f), Actions.alpha(1.0f, 0.25f, Interpolation.exp10));
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                return Actions.alpha(0.0f, 0.25f, Interpolation.exp10);
            }
        });
    }

    public static RaceResultWidget newInstance() {
        RaceResultWidget instance = new RaceResultWidget();
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible()) {
            super.act(delta);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        this.tableButtons.setPosition(width - this.tableButtons.getWidth(), 0.0f);
    }

    public RaceAward getRaceAward() {
        return this.raceAward;
    }

    public void showRaceResult(RaceAward raceAward, float finishTime) {
        setVisible(true);
        this.animationVisibleManager.show();
        this.raceAward = raceAward;
        if (raceAward != null) {
            int animOffset = 0;
            setBackground(raceAward);
            if (raceAward.getType() == RaceType.TOURNAMENT) {
                addResultLabel(raceAward);
            } else if (raceAward.getType() == RaceType.TIME || raceAward.getType() == RaceType.TEST804 || raceAward.getType() == RaceType.TEST402 || raceAward.getType() == RaceType.CHAT || raceAward.getType() == RaceType.SHADOW) {
                addResultTime(raceAward);
                if (!SRUtils.moneyIsZero(raceAward.getMoney())) {
                    addMoney(raceAward.getMoney());
                }
            } else if (raceAward.getType() != RaceType.ONLINE) {
                if (raceAward.getType() == RaceType.CHALLENGE) {
                    addResultTime(raceAward);
                }
                boolean isFirst = true;
                if (!SRUtils.moneyIsZero(raceAward.getMoney())) {
                    addMoney(raceAward.getMoney());
                    isFirst = false;
                }
                if (raceAward.getExp() > 0) {
                    addLabel("%s %d", SRGame.getInstance().getString("L_RACE_RESULT_WIDGET_EXP", new Object[0]), Integer.valueOf(raceAward.getExp()));
                    isFirst = false;
                }
                if (!SRUtils.moneyIsZero(raceAward.getBrakeBonus())) {
                    if (!isFirst) {
                        addSeparator(raceAward.getResult());
                    }
                    addLabel(SRGame.getInstance().getString("L_RACE_RESULT_WIDGET_BRAKE_BONUS", new Object[0]));
                    addMoney(raceAward.getBrakeBonus());
                    isFirst = false;
                }
                if (!raceAward.getUpgrades().isEmpty()) {
                    if (!isFirst) {
                        addSeparator(raceAward.getResult());
                    }
                    animOffset = addUpgrades(raceAward.getUpgrades(), 0);
                    isFirst = false;
                }
                if (!raceAward.getItems().isEmpty()) {
                    if (!isFirst) {
                        addSeparator(raceAward.getResult());
                    }
                    animOffset = addItems(raceAward.getItems(), animOffset);
                }
            } else if (raceAward.getUserTime() > 0.0f) {
                addResultTime(raceAward);
            }
            if (this.raceAward.isCanRepeat()) {
                this.buttonRetry.setVisible(false);
                this.buttonRetry.setOrigin(1);
                this.buttonRetry.setScale(0.0f);
                this.buttonRetry.addAction(Actions.delay(0.26f + (animOffset * 0.05f), Actions.sequence(Actions.visible(true), Actions.scaleTo(1.0f, 1.0f, 0.25f, Interpolation.swingOut))));
                animOffset++;
            } else {
                this.buttonRetry.setVisible(false);
                this.tableButtons.removeActor(this.buttonRetry);
                this.tableButtons.pack();
            }
            this.buttonContinue.setVisible(false);
            this.buttonContinue.setOrigin(1);
            this.buttonContinue.setScale(0.0f);
            this.buttonContinue.addAction(Actions.delay(0.26f + (animOffset * 0.05f), Actions.sequence(Actions.visible(true), Actions.scaleTo(1.0f, 1.0f, 0.25f, Interpolation.swingOut))));
            return;
        }
        setEmpty();
        getRoot().clear();
        this.buttonRetry.setVisible(false);
    }

    public void hideRaceResult() {
        this.animationVisibleManager.hide();
        setEmpty();
        getRoot().clear();
        this.buttonContinue.setVisible(false);
        this.buttonRetry.setVisible(false);
        setVisible(false);
    }

    private void setBackground(RaceAward raceAward) {
        Drawable bg = null;
        if (raceAward.getResult() == RaceResult.WIN || raceAward.getType() == RaceType.TIME) {
            bg = this.backgroundBlue;
        } else if (raceAward.getResult() == RaceResult.LOST || raceAward.getResult() == RaceResult.DRAW) {
            bg = this.backgroundRed;
        }
        setDrawable(bg);
    }

    private void addResultLabel(RaceAward raceAward) {
        AdaptiveLabel.AdaptiveLabelStyle styleText = null;
        String text = null;
        if (raceAward.getResult() == RaceResult.WIN) {
            styleText = this.styleLabelBigBlueBg;
            text = SRGame.getInstance().getString("L_RACE_RESULT_WIDGET_WIN", new Object[0]);
        } else if (raceAward.getResult() == RaceResult.LOST || raceAward.getResult() == RaceResult.DRAW) {
            styleText = this.styleLabelBigRedBg;
            text = SRGame.getInstance().getString("L_RACE_RESULT_WIDGET_LOST", new Object[0]);
        }
        AdaptiveLabel label = AdaptiveLabel.newInstance(text, styleText);
        label.setAlignment(1);
        getRoot().add(label).growX().colspan(2).row();
    }

    private void addMoney(Money money) {
        Table table = new Table();
        boolean isFirstLine = true;
        if (money.getMoney() > 0) {
            Image icon = new Image();
            icon.setDrawable(this.iconBigMoney);
            AdaptiveLabel label = AdaptiveLabel.newInstance(this.styleLabel);
            label.setValueFormat(money.getMoney());
            table.add(icon).padRight(32.0f);
            table.add(label).right().row();
            isFirstLine = false;
        }
        if (money.getGold() > 0) {
            Image icon2 = new Image();
            icon2.setDrawable(this.iconBigDollar);
            AdaptiveLabel label2 = AdaptiveLabel.newInstance(this.styleLabel);
            label2.setValueFormat(money.getGold());
            float padTop = isFirstLine ? 0.0f : 24.0f;
            table.add(icon2).padRight(32.0f).padTop(padTop);
            table.add(label2).right().padTop(padTop).row();
        }
        getRoot().add(table).colspan(2).row();
    }

    private void addLabel(String text) {
        AdaptiveLabel label = AdaptiveLabel.newInstance(text, this.styleLabel);
        getRoot().add(label).colspan(2).row();
    }

    private void addLabel(String format, Object... args) {
        AdaptiveLabel label = AdaptiveLabel.newInstance(String.format(format, args), this.styleLabel);
        getRoot().add(label).colspan(2).row();
    }

    private void addSeparator(RaceResult result) {
        Image image = new Image();
        if (result == RaceResult.LOST) {
            image.setDrawable(this.lineRed);
        } else if (result == RaceResult.WIN) {
            image.setDrawable(this.lineBlue);
        }
        getRoot().add(image).padBottom(32.0f).padTop(32.0f).colspan(2).row();
    }

    private int addUpgrades(List<CarUpgrade> upgrades, int animOffset) {
        Table t = null;
        int offset = animOffset;
        for (CarUpgrade carUpgrade : upgrades) {
            UpgradeWidget<Upgrade> widget = UpgradeWidget.newInstance(carUpgrade);
            widget.setOrigin(75.0f, 75.0f);
            widget.setScale(0.0f);
            widget.addAction(Actions.delay(0.26f + (offset * 0.05f), Actions.scaleTo(1.0f, 1.0f, 0.25f, Interpolation.swingOut)));
            widget.addAction(Actions.delay(0.26f + (offset * 0.05f), new Action() { // from class: mobi.sr.game.ui.race.RaceResultWidget.4
                @Override // com.badlogic.gdx.scenes.scene2d.Action
                public boolean act(float delta) {
                    RaceResultWidget.this.blopSound.stop();
                    RaceResultWidget.this.blopSound.play();
                    return true;
                }
            }));
            offset++;
            if (t == null) {
                t = new Table();
                t.defaults().pad(8.0f).size(150.0f);
            }
            Cell cell = t.add(widget);
            if (cell.getColumn() == 9) {
                getRoot().add(t).colspan(2).row();
                t = null;
            }
        }
        if (t != null) {
            getRoot().add(t).colspan(2).row();
        }
        return offset;
    }

    private int addItems(List<IItem> items, int animOffset) {
        Table t = null;
        int offset = animOffset;
        for (IItem item : items) {
            Actor widget = null;
            if (item.getType() == ItemType.BLUEPRINT) {
                BlueprintWidget blueprintWidget = BlueprintWidget.newInstance(Blueprint.wrapItem(item));
                blueprintWidget.setVisibleCount(true);
                widget = blueprintWidget;
            } else if (item.getType() == ItemType.TOOLS) {
                ToolsWidget toolsWidget = ToolsWidget.newInstance(Tools.wrapItem(item));
                toolsWidget.setVisibleCount(true);
                widget = toolsWidget;
            }
            if (widget != null) {
                widget.setOrigin(75.0f, 75.0f);
                widget.setScale(0.0f);
                widget.addAction(Actions.delay(0.26f + (offset * 0.05f), Actions.scaleTo(1.0f, 1.0f, 0.25f, Interpolation.swingOut)));
                widget.addAction(Actions.delay(0.26f + (offset * 0.05f), new Action() { // from class: mobi.sr.game.ui.race.RaceResultWidget.5
                    @Override // com.badlogic.gdx.scenes.scene2d.Action
                    public boolean act(float delta) {
                        RaceResultWidget.this.blopSound.stop();
                        RaceResultWidget.this.blopSound.play();
                        return true;
                    }
                }));
                offset++;
                if (t == null) {
                    t = new Table();
                    t.defaults().pad(8.0f).size(150.0f);
                }
                Cell cell = t.add(widget);
                if (cell.getColumn() == 9) {
                    getRoot().add(t).colspan(2).row();
                    t = null;
                }
            }
        }
        if (t != null) {
            getRoot().add(t).colspan(2).row();
        }
        return offset;
    }

    private void addResultTime(RaceAward raceAward) {
        AdaptiveLabel.AdaptiveLabelStyle styleUserTime;
        AdaptiveLabel.AdaptiveLabelStyle styleBestTime;
        Drawable drawableBg = raceAward.getResult() == RaceResult.WIN ? this.drawableSectionBgBlue : this.drawableSectionBgRed;
        Table table = new Table();
        table.setBackground(drawableBg);
        table.defaults().padTop(16.0f).padBottom(16.0f);
        table.defaults().expandX().uniformX();
        if (raceAward.getUserTime() < raceAward.getBestTime()) {
            styleUserTime = this.styleLabelBigGreen;
        } else if (raceAward.getResult() == RaceResult.WIN) {
            styleUserTime = this.styleLabelBigBlue;
        } else {
            styleUserTime = this.styleLabelBigRed;
        }
        if (raceAward.getResult() == RaceResult.WIN) {
            styleBestTime = this.styleLabelBigBlue;
        } else {
            styleBestTime = this.styleLabelBigRed;
        }
        AdaptiveLabel labelUserTime = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_RACE_RESULT_WIDGET_USER_TIME", new Object[0]), styleUserTime);
        labelUserTime.setAlignment(16);
        AdaptiveLabel labelUserTimeValue = AdaptiveLabel.newInstance(styleUserTime);
        labelUserTimeValue.setAlignment(8);
        labelUserTimeValue.setText(SRUtils.formatTimeMinSecMilsec(raceAward.getUserTime()));
        table.add(labelUserTime).padRight(24.0f).right();
        table.add(labelUserTimeValue).left().row();
        if (raceAward.getBestTime() > 0.0f) {
            AdaptiveLabel labelBestTime = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_RACE_RESULT_WIDGET_BEST_TIME", new Object[0]), styleBestTime);
            labelBestTime.setAlignment(16);
            AdaptiveLabel labelBestTimeValue = AdaptiveLabel.newInstance(styleBestTime);
            labelBestTimeValue.setAlignment(8);
            labelBestTimeValue.setText(SRUtils.formatTimeMinSecMilsec(raceAward.getBestTime()));
            table.add(labelBestTime).padRight(24.0f).right();
            table.add(labelBestTimeValue).left();
        }
        getRoot().add(table).growX().colspan(2).row();
        if (raceAward.getResult() == RaceResult.LOST && raceAward.getType() == RaceType.CHALLENGE) {
            Table tableLost = new Table();
            tableLost.setBackground(drawableBg);
            tableLost.defaults().padTop(16.0f).padBottom(16.0f);
            tableLost.defaults().expandX().uniformX();
            AdaptiveLabel labelTrackTime = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_RACE_RESULT_WIDGET_TRACK_TIME", new Object[0]), this.styleLabelBigRed);
            labelTrackTime.setAlignment(16);
            AdaptiveLabel labelTrackTimeValue = AdaptiveLabel.newInstance(this.styleLabelBigRed);
            labelTrackTimeValue.setAlignment(8);
            labelTrackTimeValue.setText(SRUtils.formatTimeMinSecMilsec(raceAward.getTrackTime()));
            tableLost.add(labelTrackTime).padRight(24.0f).right();
            tableLost.add(labelTrackTimeValue).left();
            getRoot().add(tableLost).growX().colspan(2).row();
        }
    }

    public void setListener(RaceResultWidgetListener listener) {
        this.listener = listener;
    }
}

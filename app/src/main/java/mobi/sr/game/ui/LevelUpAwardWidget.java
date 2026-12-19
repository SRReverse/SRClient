package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.common.utils.Utils;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.utils.IPlayable;
import mobi.sr.game.ui.utils.Playable;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.user.LevelUpAward;

/* JADX INFO: loaded from: classes3.dex */
public class LevelUpAwardWidget extends Container implements Disposable, IPlayable {
    private Image background;
    private Container container;
    private HorizontalGroup group;
    private boolean hiding;
    private Image line;
    private Playable playable;
    private Array<AwardItemWidget> queue;
    private Array<AwardItemWidget> widgets;

    private LevelUpAwardWidget() {
        TextureAtlas atlasCommonAnim = SRGame.getInstance().getAtlasCommonAnim();
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasCommonAnim.findRegion("level_up_bg"));
        addActor(this.background);
        this.line = new Image();
        this.line.setFillParent(true);
        this.line.setAlign(1);
        this.line.setScaling(Scaling.stretchX);
        this.line.setRegion(atlasCommonAnim.findRegion("level_up_award_bg"));
        addActor(this.line);
        this.container = new Container();
        this.container.setFillParent(true);
        addActor(this.container);
        this.group = new HorizontalGroup();
        this.group.align(1);
        addActor(this.group);
        this.queue = new Array<>();
        this.widgets = new Array<>();
        this.playable = new Playable();
        this.hiding = false;
        addListener(new ClickListener() { // from class: mobi.sr.game.ui.LevelUpAwardWidget.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (!LevelUpAwardWidget.this.hiding) {
                }
            }
        });
    }

    public static LevelUpAwardWidget newInstance() {
        LevelUpAwardWidget instance = new LevelUpAwardWidget();
        return instance;
    }

    @Override // mobi.sr.game.ui.utils.IPlayable
    public boolean isPlaying() {
        return this.playable.isPlaying();
    }

    @Override // mobi.sr.game.ui.utils.IPlayable
    public void play(CompleteHandler handler, Object... args) {
        this.playable.play(handler, args);
        this.hiding = false;
        clearWidgets();
        clearActions();
        setAlpha(0.0f);
        setVisible(true);
        this.container.addActor(this.group);
        this.group.setSize(0.0f, 345.0f);
        this.group.setPosition(this.container.getWidth() * 0.5f, (this.container.getHeight() - this.group.getHeight()) * 0.5f);
        LevelUpAward award = (LevelUpAward) args[0];
        if (award.getMoney().getMoney() > 0) {
            this.queue.add(MoneyAwardItemWidget.newInstance(award.getMoney().getMoney()));
        }
        if (award.getMoney().getGold() > 0) {
            this.queue.add(DollarAwardItemWidget.newInstance(award.getMoney().getGold()));
        }
        if (award.getFuel() > 0) {
            this.queue.add(FuelAwardItemWidget.newInstance(award.getFuel()));
        }
        for (CarUpgrade carUpgrade : award.getUpgrades()) {
            this.queue.add(UpgradeAwardItemWidget.newInstance(carUpgrade));
        }
        addAction(Actions.sequence(Actions.alpha(1.0f, 0.5f, Interpolation.exp5), Actions.delay(0.15f), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.LevelUpAwardWidget.2
            @Override // java.lang.Runnable
            public void run() {
                LevelUpAwardWidget.this.showNextAward();
            }
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showNextAward() {
        if (this.queue.size == 0) {
            hideAnimation();
            return;
        }
        final AwardItemWidget widget = this.queue.removeIndex(0);
        this.widgets.add(widget);
        this.container.addActor(widget);
        widget.setPosition(this.container.getWidth(), (this.container.getHeight() - widget.getHeight()) * 0.5f);
        this.container.addActor(widget);
        this.group.addAction(Actions.moveBy((-widget.getWidth()) * 0.5f, 0.0f, 0.5f, Interpolation.swingOut));
        widget.addAction(Actions.sequence(Actions.moveTo(this.group.getRight() - (widget.getWidth() * 0.5f), this.group.getY(), 0.5f, Interpolation.swingOut), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.LevelUpAwardWidget.3
            @Override // java.lang.Runnable
            public void run() {
                widget.play(new CompleteHandler() { // from class: mobi.sr.game.ui.LevelUpAwardWidget.3.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        widget.remove();
                        LevelUpAwardWidget.this.group.addActor(widget);
                        LevelUpAwardWidget.this.group.pack();
                        LevelUpAwardWidget.this.showNextAward();
                    }
                });
            }
        })));
    }

    private void skipAnimation() {
        clearActions();
        this.widgets.addAll(this.queue);
        this.queue.clear();
        this.group.clearActions();
        this.group.clearChildren();
        for (AwardItemWidget widget : this.widgets) {
            widget.skip();
            widget.clearActions();
            this.group.addActor(widget);
        }
        this.group.pack();
        float width = getWidth();
        float height = getHeight();
        this.group.setPosition((width - this.group.getWidth()) * 0.5f, (height - this.group.getHeight()) * 0.5f);
        hideAnimation();
    }

    private void hideAnimation() {
        this.hiding = true;
        addAction(Actions.sequence(Actions.delay(1.0f), Actions.alpha(0.0f, 0.5f, Interpolation.exp5), Actions.visible(false), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.LevelUpAwardWidget.4
            @Override // java.lang.Runnable
            public void run() {
                LevelUpAwardWidget.this.playable.notifyOnComplete();
            }
        })));
    }

    private void clearWidgets() {
        this.container.clear();
        this.group.clear();
        for (AwardItemWidget widget : this.queue) {
            widget.dispose();
        }
        this.queue.clear();
        for (AwardItemWidget widget2 : this.widgets) {
            widget2.dispose();
        }
        this.widgets.clear();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        clearWidgets();
    }

    public static abstract class AwardItemWidget extends Container implements Disposable {
        private Table root = new Table();

        public abstract void play(CompleteHandler completeHandler);

        public abstract void skip();

        protected AwardItemWidget() {
            this.root.setFillParent(true);
            addActor(this.root);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return 450.0f;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return 345.0f;
        }

        public Table getRoot() {
            return this.root;
        }

        @Override // com.badlogic.gdx.utils.Disposable
        public void dispose() {
        }
    }

    public static abstract class IconAwardItemWidget extends AwardItemWidget {
        private AdaptiveLabel award;
        private Image icon;
        protected float awardPrefWidth = 0.0f;

        protected abstract void updateAward(float f);

        protected IconAwardItemWidget() {
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.icon = new Image();
            this.icon.setScaling(Scaling.fit);
            AdaptiveLabel.AdaptiveLabelStyle styleAward = new AdaptiveLabel.AdaptiveLabelStyle();
            styleAward.font = fontNeuropol;
            styleAward.fontColor = Color.WHITE;
            styleAward.fontSize = 72.0f;
            this.award = AdaptiveLabel.newInstance(styleAward);
            Table root = getRoot();
            root.add(this.icon).size(250.0f).row();
            root.add(this.award).expandY().row();
            pack();
        }

        protected void updateAwardPrefWidth() {
            updateAward(1.0f);
            this.awardPrefWidth = getAwardWidget().getPrefWidth();
            updateAward(0.0f);
            this.award.setVisible(false);
        }

        public void setIcon(TextureRegion region) {
            this.icon.setRegion(region);
        }

        public Image getIconWidget() {
            return this.icon;
        }

        public void setAward(String str) {
            this.award.setText(str);
        }

        public AdaptiveLabel getAwardWidget() {
            return this.award;
        }

        @Override // mobi.sr.game.ui.LevelUpAwardWidget.AwardItemWidget, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return getWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Actor
        public float getWidth() {
            return Utils.max(Float.valueOf(this.icon.getPrefWidth()), Float.valueOf(this.awardPrefWidth + 50.0f), Float.valueOf(345.0f));
        }

        @Override // mobi.sr.game.ui.LevelUpAwardWidget.AwardItemWidget
        public void play(final CompleteHandler handler) {
            AdaptiveLabel awardWidget = getAwardWidget();
            awardWidget.setEmptyText();
            awardWidget.clearActions();
            awardWidget.setVisible(false);
            awardWidget.addAction(Actions.sequence(Actions.visible(true), Actions.delay(0.15f), new TemporalAction(1.5f, Interpolation.exp5In) { // from class: mobi.sr.game.ui.LevelUpAwardWidget.IconAwardItemWidget.1
                @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
                protected void begin() {
                    super.begin();
                    IconAwardItemWidget.this.updateAward(0.0f);
                }

                @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
                protected void update(float percent) {
                    IconAwardItemWidget.this.updateAward(percent);
                }

                @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
                protected void end() {
                    super.end();
                    IconAwardItemWidget.this.updateAward(1.0f);
                }
            }, Actions.delay(0.15f), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.LevelUpAwardWidget.IconAwardItemWidget.2
                @Override // java.lang.Runnable
                public void run() {
                    if (handler != null) {
                        handler.onComplete();
                    }
                }
            })));
        }

        @Override // mobi.sr.game.ui.LevelUpAwardWidget.AwardItemWidget
        public void skip() {
            AdaptiveLabel awardWidget = getAwardWidget();
            awardWidget.clearActions();
            awardWidget.setVisible(true);
            updateAward(1.0f);
        }
    }

    public static class UpgradeAwardItemWidget extends AwardItemWidget {
        private AdaptiveLabel name;
        private UpgradeWidget<?> upgrade;

        protected UpgradeAwardItemWidget() {
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.upgrade = UpgradeWidget.newInstance();
            AdaptiveLabel.AdaptiveLabelStyle styleAward = new AdaptiveLabel.AdaptiveLabelStyle();
            styleAward.font = fontNeuropol;
            styleAward.fontColor = Color.WHITE;
            styleAward.fontSize = 72.0f;
            this.name = AdaptiveLabel.newInstance(styleAward);
            Table root = getRoot();
            root.add(this.upgrade).size(250.0f).row();
            root.add(this.name).expandY().row();
        }

        public static UpgradeAwardItemWidget newInstance(CarUpgrade carUpgrade) {
            UpgradeAwardItemWidget instance = new UpgradeAwardItemWidget();
            instance.setUpgrade(carUpgrade);
            return instance;
        }

        public void setUpgrade(CarUpgrade carUpgrade) {
            this.upgrade.setCarUpgrade(carUpgrade);
            this.name.setText(SRGame.getInstance().getUpgradeName(carUpgrade));
        }

        @Override // mobi.sr.game.ui.LevelUpAwardWidget.AwardItemWidget
        public void play(CompleteHandler handler) {
        }

        @Override // mobi.sr.game.ui.LevelUpAwardWidget.AwardItemWidget
        public void skip() {
        }
    }

    public static class MoneyAwardItemWidget extends IconAwardItemWidget {
        private final int money;

        protected MoneyAwardItemWidget(int money) {
            TextureAtlas atlasCommonAnim = SRGame.getInstance().getAtlasCommonAnim();
            setIcon(atlasCommonAnim.findRegion("level_up_award_money"));
            getAwardWidget().setVisible(false);
            this.money = money;
            updateAwardPrefWidth();
        }

        public static MoneyAwardItemWidget newInstance(int money) {
            MoneyAwardItemWidget instance = new MoneyAwardItemWidget(money);
            return instance;
        }

        @Override // mobi.sr.game.ui.LevelUpAwardWidget.IconAwardItemWidget
        protected void updateAward(float percent) {
            int value = (int) (this.money * percent);
            setAward(String.format("+%d", Integer.valueOf(value)));
        }
    }

    public static class DollarAwardItemWidget extends IconAwardItemWidget {
        private final int dollar;

        protected DollarAwardItemWidget(int dollar) {
            TextureAtlas atlasCommonAnim = SRGame.getInstance().getAtlasCommonAnim();
            setIcon(atlasCommonAnim.findRegion("level_up_award_dollar"));
            this.dollar = dollar;
            updateAwardPrefWidth();
        }

        public static DollarAwardItemWidget newInstance(int dollar) {
            DollarAwardItemWidget instance = new DollarAwardItemWidget(dollar);
            return instance;
        }

        @Override // mobi.sr.game.ui.LevelUpAwardWidget.IconAwardItemWidget
        protected void updateAward(float percent) {
            int value = (int) (this.dollar * percent);
            setAward(String.format("+%d", Integer.valueOf(value)));
        }
    }

    public static class FuelAwardItemWidget extends IconAwardItemWidget {
        private final int fuel;

        protected FuelAwardItemWidget(int fuel) {
            TextureAtlas atlasCommonAnim = SRGame.getInstance().getAtlasCommonAnim();
            setIcon(atlasCommonAnim.findRegion("level_up_award_fuel"));
            this.fuel = fuel;
            updateAwardPrefWidth();
        }

        public static FuelAwardItemWidget newInstance(int fuel) {
            FuelAwardItemWidget instance = new FuelAwardItemWidget(fuel);
            return instance;
        }

        @Override // mobi.sr.game.ui.LevelUpAwardWidget.IconAwardItemWidget
        protected void updateAward(float percent) {
            int value = (int) (this.fuel * percent);
            setAward(String.format("+%d", Integer.valueOf(value)));
        }
    }
}

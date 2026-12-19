package mobi.sr.game.ui.bank;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import mobi.sr.bank.BankItem;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.car.render.CarDrawable;
import mobi.sr.game.ui.CarPreviewWidget;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveScaleContainer;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.NumberLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.database.CarDatabase;
import mobi.sr.logic.database.LootDatabase;
import mobi.sr.logic.loot.LootList;
import mobi.sr.logic.loot.base.BaseLoot;

/* JADX INFO: loaded from: classes3.dex */
public class BankHotSaleWidget extends Container implements Disposable {
    private Image background;
    private BankItem bankItem;
    private SRTextButton buttonBuy;
    private CarPreviewWidget carPreviewWidget;
    private Container container;
    private AdaptiveScaleContainer containerTimer;
    private Image iconAsGiftDollar;
    private Image iconDollar;
    private boolean isHandleTimeOver;
    private AdaptiveLabel labelAsGiftDollar;
    private AdaptiveLabel labelAsGiftPlus;
    private NumberLabel labelDollar;
    private BankHotSaleWidgetListener listener;
    private Table root;
    private AdaptiveLabel.AdaptiveLabelStyle styleAsGiftBase;
    private AdaptiveLabel.AdaptiveLabelStyle styleTimerBase;
    private Table table;
    private Table tableAsGift;
    private Table tableDollar;
    private Tag tag;
    private AdaptiveLabel timer;
    private TimerLine timerLine;

    public interface BankHotSaleWidgetListener {
        void buyClicked(BankHotSaleWidget bankHotSaleWidget);

        void timeOver(BankHotSaleWidget bankHotSaleWidget);
    }

    public enum BankHotSaleWidgetColor {
        BLUE("blue", "green", new Color(237526015), new Color(151208959)),
        PURPLE("purple", "yellow", new Color(1375759615), new Color(689111295)),
        YELLOW("yellow", "yellow", new Color(1546322175), new Color(689111295));

        public final Color asGiftFontColor;
        public final String background;
        public final String digit;
        public final Color timerFontColor;
        public final String timerLeft;
        public final String timerMiddle;
        public final String timerRight;

        BankHotSaleWidgetColor(String color, String digitColor, Color timerFontColor, Color asGiftFontColor) {
            this.background = "bank_hot_sale_bg_" + color;
            this.timerLeft = "bank_hot_sale_timer_" + color + "_left";
            this.timerMiddle = "bank_hot_sale_timer_" + color + "_middle";
            this.timerRight = "bank_hot_sale_timer_" + color + "_right";
            this.digit = "bank_digit_" + digitColor;
            this.timerFontColor = timerFontColor;
            this.asGiftFontColor = asGiftFontColor;
        }
    }

    private BankHotSaleWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.background = new Image();
        this.background.setFillParent(true);
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.timerLine = TimerLine.newInstance();
        addActor(this.timerLine);
        this.tag = Tag.newInstance();
        addActor(this.tag);
        this.styleTimerBase = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleTimerBase.font = fontTahoma;
        this.styleTimerBase.fontSize = 32.0f;
        this.styleTimerBase.fontColor = Color.WHITE;
        this.timer = AdaptiveLabel.newInstance(this.styleTimerBase);
        this.timer.setAlignment(1);
        this.containerTimer = new AdaptiveScaleContainer(this.timer);
        addActor(this.containerTimer);
        this.table = new Table();
        addActor(this.table);
        this.iconDollar = new Image();
        this.iconDollar.setRegion(atlasCommon.findRegion("bank_icon_dollar"));
        this.labelDollar = NumberLabel.newInstance(atlasCommon, BankHotSaleWidgetColor.BLUE.digit);
        this.tableDollar = new Table();
        this.tableDollar.add(this.iconDollar);
        this.tableDollar.add(this.labelDollar);
        this.styleAsGiftBase = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleAsGiftBase.font = fontTahoma;
        this.styleAsGiftBase.fontColor = Color.WHITE;
        this.styleAsGiftBase.fontSize = 48.0f;
        this.labelAsGiftPlus = AdaptiveLabel.newInstance(SRKeymap.Keystroke.DIVIDER, this.styleAsGiftBase);
        this.iconAsGiftDollar = new Image();
        this.iconAsGiftDollar.setRegion(atlasCommon.findRegion("bank_icon_dollar"));
        this.labelAsGiftDollar = AdaptiveLabel.newInstance(this.styleAsGiftBase);
        this.tableAsGift = new Table();
        this.tableAsGift.add(this.labelAsGiftPlus);
        this.tableAsGift.add(this.iconAsGiftDollar).size(48.0f).padLeft(12.0f).padRight(12.0f);
        this.tableAsGift.add(this.labelAsGiftDollar);
        this.container = new Container();
        this.table.add(this.tableDollar).padTop(18.0f).row();
        this.table.add(this.tableAsGift).padTop(18.0f).row();
        this.table.add(this.container).pad(18.0f).grow().row();
        this.buttonBuy = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, "", 32.0f);
        this.isHandleTimeOver = false;
        this.carPreviewWidget = null;
        addActor(this.buttonBuy);
        addListeners();
    }

    private void addListeners() {
        this.buttonBuy.addObserver(new IObserver() { // from class: mobi.sr.game.ui.bank.BankHotSaleWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && BankHotSaleWidget.this.listener != null) {
                    BankHotSaleWidget.this.listener.buyClicked(BankHotSaleWidget.this);
                }
            }
        });
    }

    public static BankHotSaleWidget newInstance() {
        BankHotSaleWidget instance = new BankHotSaleWidget();
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        updateWidget();
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        if (this.bankItem != null && !this.isHandleTimeOver) {
            long timeRemain = this.bankItem.getRemainTime();
            long timeStart = this.bankItem.getStartTime();
            long timeEnd = this.bankItem.getEndTime();
            long timeDuration = timeEnd - timeStart;
            float alpha = timeDuration == 0 ? 0.0f : timeRemain / timeDuration;
            this.timer.setText(SRUtils.formatRemainTime(timeRemain));
            this.timerLine.setPercent(alpha);
            if (timeRemain <= 0 && !this.isHandleTimeOver) {
                this.isHandleTimeOver = true;
                if (this.listener != null) {
                    this.listener.timeOver(this);
                }
            }
        }
    }

    private void setColors(BankHotSaleWidgetColor color) {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.background.setRegion(atlasCommon.findRegion(color.background));
        this.timerLine.setColor(color);
        AdaptiveLabel.AdaptiveLabelStyle styleTimer = new AdaptiveLabel.AdaptiveLabelStyle(this.styleTimerBase);
        styleTimer.fontColor = color.timerFontColor;
        this.timer.setStyle(styleTimer);
        NumberLabel.NumberLabelStyle styleDollar = new NumberLabel.NumberLabelStyle();
        styleDollar.setRegions(atlasCommon, color.digit);
        AdaptiveLabel.AdaptiveLabelStyle styleAsGift = new AdaptiveLabel.AdaptiveLabelStyle(this.styleAsGiftBase);
        styleAsGift.fontColor = color.asGiftFontColor;
        this.labelAsGiftPlus.setStyle(styleAsGift);
        this.labelAsGiftDollar.setStyle(styleAsGift);
    }

    public void setBankItem(BankItem bankItem) {
        if (this.bankItem != bankItem || bankItem == null) {
            if (this.carPreviewWidget != null) {
                this.carPreviewWidget.remove();
                this.carPreviewWidget.dispose();
                this.carPreviewWidget = null;
            }
            this.container.clear();
            if (bankItem != null) {
                if (!bankItem.isSpecial()) {
                    throw new IllegalArgumentException("bankItem.isSpecial must be a true");
                }
                this.bankItem = bankItem;
                setColors(BankHotSaleWidgetColor.BLUE);
                this.tag.setValue(bankItem.getBonus());
                this.timer.setText(SRUtils.formatRemainTime(bankItem.getRemainTime()));
                this.timerLine.setPercent(bankItem.getRemainTime() / (bankItem.getEndTime() - bankItem.getStartTime()));
                this.labelDollar.setValue(bankItem.getGold());
                this.labelAsGiftDollar.setFormatText(SRGame.getInstance().getString("L_BANK_HOT_SALE_WIDGET_AS_GIFT", new Object[0]), Integer.valueOf(bankItem.getTotalGold() - bankItem.getGold()));
                this.buttonBuy.setText(bankItem.getPrice());
                if (bankItem.isHasCar()) {
                    this.carPreviewWidget = CarPreviewWidget.newInstance(CarDrawable.CarDrawableDefinition.MEDIUM);
                    this.carPreviewWidget.setBaseCar(CarDatabase.get(bankItem.getCarId()));
                    this.carPreviewWidget.setFillParent(true);
                    this.container.addActor(this.carPreviewWidget);
                } else if (bankItem.isHasItems()) {
                    LootList lootList = LootDatabase.get(bankItem.getLootId());
                    List<BaseLoot> list = lootList.getList();
                    if (!list.isEmpty()) {
                        Table table = new Table();
                        for (BaseLoot baseLoot : list) {
                            UpgradeWidget widget = UpgradeWidget.newInstance(baseLoot.getUpgrade());
                            table.add(widget).size(100.0f, 106.0f).pad(4.0f);
                        }
                        table.setFillParent(true);
                        this.container.addActor(table);
                    }
                }
                this.isHandleTimeOver = false;
                return;
            }
            this.bankItem = null;
            setColors(BankHotSaleWidgetColor.YELLOW);
            this.tag.setValue(0);
            this.timer.setEmptyText();
            this.timerLine.setPercent(0.0f);
            this.labelDollar.setValue(0);
            this.labelAsGiftDollar.setEmptyText();
            this.buttonBuy.setText("null");
            this.isHandleTimeOver = false;
        }
    }

    public BankItem getBankItem() {
        return this.bankItem;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.tag.setPosition(-5.0f, (height - this.tag.getHeight()) + 1.0f);
        this.timerLine.setPosition(35.0f, 586.0f);
        this.timerLine.setSize(434.0f, this.timerLine.getPrefHeight());
        this.containerTimer.setPosition(182.0f, 535.0f);
        this.containerTimer.setSize(152.0f, 36.0f);
        this.table.setPosition(24.0f, 158.0f);
        this.table.setSize(456.0f, 364.0f);
        this.buttonBuy.setPosition((width - this.buttonBuy.getPrefWidth()) * 0.5f, 28.0f);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.background.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.background.getPrefHeight();
    }

    public void setListener(BankHotSaleWidgetListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.carPreviewWidget != null) {
            this.carPreviewWidget.remove();
            this.carPreviewWidget.dispose();
            this.carPreviewWidget = null;
        }
    }

    private static class TimerLine extends Container {
        private Image left;
        private Image middle;
        private float percent;
        private Image right;
        private Table root = new Table();

        private TimerLine() {
            this.root.setFillParent(true);
            this.left = new Image();
            this.middle = new Image();
            this.right = new Image();
            this.root.add(this.left);
            this.root.add(this.middle).growX();
            this.root.add(this.right);
            addActor(this.root);
        }

        public static TimerLine newInstance() {
            TimerLine instance = new TimerLine();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void draw(Batch batch, float parentAlpha) {
            float alpha = MathUtils.clamp(this.percent, 0.0f, 1.0f);
            float x = getX();
            float y = getY();
            float width = getWidth();
            float height = getHeight();
            batch.flush();
            boolean clip = clipBegin(((1.0f - alpha) * width) + x, y, width * alpha, height);
            if (clip) {
                super.draw(batch, parentAlpha);
                batch.flush();
                clipEnd();
                return;
            }
            super.draw(batch, parentAlpha);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public float getPercent() {
            return this.percent;
        }

        public void setPercent(float percent) {
            this.percent = percent;
        }

        public void setColor(BankHotSaleWidgetColor color) {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            this.left.setRegion(atlasCommon.findRegion(color.timerLeft));
            this.middle.setRegion(atlasCommon.findRegion(color.timerMiddle));
            this.right.setRegion(atlasCommon.findRegion(color.timerRight));
        }
    }

    private static class Tag extends Container {
        private Image background;
        private TagLabel tagLabel;

        private Tag() {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setRegion(atlasCommon.findRegion("bank_hot_sale_tag"));
            addActor(this.background);
            this.tagLabel = TagLabel.newInstance();
            addActor(this.tagLabel);
            pack();
        }

        public static Tag newInstance() {
            Tag instance = new Tag();
            return instance;
        }

        @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
        public void updateWidget() {
            this.tagLabel.pack();
            this.tagLabel.setPosition(45.0f, 110.0f, 1);
            this.tagLabel.setOrigin(1);
            this.tagLabel.setScale(0.75f);
            this.tagLabel.setRotation(45.0f);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            updateWidget();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.background.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.background.getPrefHeight();
        }

        public void setValue(int value) {
            this.tagLabel.setValue(value);
            updateWidget();
        }
    }

    private static class TagLabel extends Container {
        private NumberLabel label;
        private Image percent;
        private Image plus;
        private Table root;
        private int value;

        private TagLabel() {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            this.plus = new Image();
            this.plus.setRegion(atlasCommon.findRegion("bank_symbol_white_plus"));
            this.plus.setMinPref(true);
            this.label = NumberLabel.newInstance(atlasCommon, "bank_digit_white");
            this.percent = new Image();
            this.percent.setRegion(atlasCommon.findRegion("bank_symbol_white_percent"));
            this.percent.setMinPref(true);
            this.root.add(this.plus);
            this.root.add(this.label);
            this.root.add(this.percent);
            this.value = 0;
        }

        public static TagLabel newInstance() {
            TagLabel instance = new TagLabel();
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

        public int getValue() {
            return this.value;
        }

        public void setValue(int value) {
            this.value = value;
            this.label.setValue(value);
            this.root.invalidate();
        }
    }
}

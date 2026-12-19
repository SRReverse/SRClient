package mobi.sr.game.ui.garage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.BlueprintWidget;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.ToolsWidget;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.PatchFrame;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.items.wrappers.Tools;
import mobi.sr.logic.mail.MailMessage;

/* JADX INFO: loaded from: classes3.dex */
public class LetterWidget extends Container {
    private LetterBody body;
    private PatchFrame frame;
    private LetterHeader header;
    private LetterWidgetListener listener;
    private Table root;

    public interface LetterWidgetListener {
        void okClicked();
    }

    private LetterWidget() {
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        this.frame = new PatchFrame(atlas.findRegion("mail_frame_left_top"), atlas.findRegion("mail_frame_left_bottom"), atlas.findRegion("mail_frame_right_top"), atlas.findRegion("mail_frame_right_bottom"), atlas.findRegion("mail_frame_left"), atlas.findRegion("mail_frame_right"), atlas.findRegion("mail_frame_top"), atlas.findRegion("mail_frame_bottom"));
        this.frame.setFillParent(true);
        addActor(this.frame);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.header = LetterHeader.newInstance();
        this.header.setBackground(new NinePatchDrawable(atlas.createPatch("mail_item_bg")));
        this.header.setVisibleAttach(false);
        this.header.setVisibleUnread(false);
        this.body = LetterBody.newInstance();
        this.root.pad(2.0f);
        this.root.add(this.header).growX().row();
        this.root.add(this.body).grow().row();
        addListeners();
    }

    private void addListeners() {
        this.body.setListener(new LetterBody.LetterBodyListener() { // from class: mobi.sr.game.ui.garage.LetterWidget.1
            @Override // mobi.sr.game.ui.garage.LetterWidget.LetterBody.LetterBodyListener
            public void okClicked() {
                if (LetterWidget.this.listener != null) {
                    LetterWidget.this.listener.okClicked();
                }
            }
        });
    }

    public static LetterWidget newInstance() {
        LetterWidget instance = new LetterWidget();
        return instance;
    }

    public void setMailMessage(MailMessage mailMessage) {
        this.header.setMailMessage(mailMessage);
        this.body.setMailMessage(mailMessage);
    }

    public void setListener(LetterWidgetListener listener) {
        this.listener = listener;
    }

    public static class LetterBody extends Container {
        private AdaptiveLabel labelExp;
        private AdaptiveLabel labelFuel;
        private AdaptiveLabel labelMoney;
        private LetterBodyListener listener;
        private MoneyWidget money;
        private SRScrollPane pane;
        private Table root;
        private Table tableAwards;
        private Table tableUpgrades;
        private AdaptiveLabel text;

        public interface LetterBodyListener {
            void okClicked();
        }

        private LetterBody() {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            AdaptiveLabel.AdaptiveLabelStyle styleText = new AdaptiveLabel.AdaptiveLabelStyle();
            styleText.font = fontTahoma;
            styleText.fontColor = Color.WHITE;
            styleText.fontSize = 42.0f;
            this.text = AdaptiveLabel.newInstance(styleText);
            this.text.setAlignment(10);
            this.text.setWrap(true);
            Table t = new Table();
            t.add(this.text).fillX().expand().top();
            this.pane = new SRScrollPane(t);
            this.tableAwards = new Table();
            this.tableAwards.left();
            this.tableAwards.defaults().left();
            AdaptiveLabel.AdaptiveLabelStyle styleAward = new AdaptiveLabel.AdaptiveLabelStyle();
            styleAward.font = fontTahoma;
            styleAward.fontColor = Color.WHITE;
            styleAward.fontSize = 42.0f;
            this.labelExp = AdaptiveLabel.newInstance(styleAward);
            this.labelExp.setAlignment(8);
            this.labelFuel = AdaptiveLabel.newInstance(styleAward);
            this.labelFuel.setAlignment(8);
            this.labelMoney = AdaptiveLabel.newInstance(styleAward);
            this.labelMoney.setAlignment(8);
            this.labelMoney.setFormatText("%s:", SRGame.getInstance().getString("L_LETTER_WIDGET_MONEY", new Object[0]));
            MoneyWidget.MoneyWidgetStyle styleMoney = MoneyWidget.MoneyWidgetStyle.newFlatDefault();
            styleMoney.font = fontTahoma;
            styleMoney.fontColorDollar = ColorSchema.GOLD_COLOR;
            styleMoney.fontColorMoney = ColorSchema.MONEY_COLOR;
            styleMoney.fontSize = 32.0f;
            this.money = MoneyWidget.newInstance(styleMoney, true);
            this.tableUpgrades = new Table();
            this.tableUpgrades.left();
            this.tableUpgrades.padRight(15.0f);
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            this.root.add(this.pane).prefHeight(0.0f).pad(15.0f).grow().row();
            this.root.add(this.tableAwards).pad(15.0f).padTop(0.0f).growX().row();
            this.root.add(this.tableUpgrades).pad(15.0f).padTop(0.0f).growX();
        }

        public static LetterBody newInstance() {
            LetterBody instance = new LetterBody();
            return instance;
        }

        public void setListener(LetterBodyListener listener) {
            this.listener = listener;
        }

        public void setMailMessage(MailMessage mailMessage) {
            this.tableAwards.clear();
            this.tableUpgrades.clear();
            if (mailMessage != null) {
                this.text.setText(mailMessage.getMessage());
                if (mailMessage.getExp() > 0) {
                    this.labelExp.setFormatText("%s: %d", SRGame.getInstance().getString("L_LETTER_WIDGET_EXP", new Object[0]), Integer.valueOf(mailMessage.getExp()));
                    this.tableAwards.add(this.labelExp).colspan(2).row();
                }
                if (mailMessage.getFuel() > 0) {
                    this.labelFuel.setFormatText("%s: %d", SRGame.getInstance().getString("L_LETTER_WIDGET_FUEL", new Object[0]), Integer.valueOf(mailMessage.getFuel()));
                    this.tableAwards.add(this.labelFuel).colspan(2).row();
                }
                if (!SRUtils.moneyIsZero(mailMessage.getMoney())) {
                    this.money.setPrice(mailMessage.getMoney());
                    this.tableAwards.add(this.labelMoney).padRight(8.0f);
                    this.tableAwards.add(this.money).row();
                }
                if (!mailMessage.getUpgrades().isEmpty()) {
                    for (CarUpgrade carUpgrade : mailMessage.getUpgrades()) {
                        UpgradeWidget<Upgrade> widget = UpgradeWidget.newInstance(carUpgrade);
                        this.tableUpgrades.add(widget);
                    }
                    for (IItem item : mailMessage.getItems()) {
                        switch (item.getType()) {
                            case BLUEPRINT:
                                BlueprintWidget blueprintWidget = BlueprintWidget.newInstance(Blueprint.wrapItem(item));
                                this.tableUpgrades.add(blueprintWidget);
                                break;
                            case TOOLS:
                                ToolsWidget toolsWidget = ToolsWidget.newInstance(Tools.wrapItem(item));
                                this.tableUpgrades.add(toolsWidget);
                                break;
                        }
                    }
                    return;
                }
                return;
            }
            this.text.setEmptyText();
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
}

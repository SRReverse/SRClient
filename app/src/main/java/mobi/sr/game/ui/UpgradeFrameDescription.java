package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeFrameDescription<T extends Upgrade> extends Table {
    private SRTextButton buttonImprove;
    private UpgradeFrame<T> frame;
    private AdaptiveLabel helpHint;
    private UpgradeFrameDescriptionListener listener;
    private Table tableFrame = new Table();
    private UpgradeDescriptionWidget upgradeDescriptionWidget = UpgradeDescriptionWidget.newInstance();

    public interface UpgradeFrameDescriptionListener {
        void improveClicked(UpgradeFrameDescription upgradeFrameDescription);
    }

    public UpgradeFrameDescription(boolean flip) {
        if (flip) {
            add(this.upgradeDescriptionWidget).padRight(24.0f).grow();
            add(this.tableFrame);
        } else {
            add(this.tableFrame);
            add(this.upgradeDescriptionWidget).padLeft(24.0f).grow();
        }
        this.frame = UpgradeFrame.newInstance();
        this.buttonImprove = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_UPGRADE_FRAME_DESCRIPTION_IMPROVE", new Object[0]));
        this.tableFrame.add(this.frame).size(300.0f).padBottom(16.0f).row();
        addListeners();
        TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = SRGame.getInstance().getFontTahoma();
        style.fontColor = Color.LIGHT_GRAY;
        style.fontSize = 32.0f;
        style.background = new TextureRegionDrawable(atlas.findRegion("round_button_text_bg"));
        this.helpHint = AdaptiveLabel.newInstance(style);
        this.helpHint.setText(SRGame.getInstance().getString("L_INVENTORY_HELP_HINT", new Object[0]));
        row();
        add(this.helpHint).padTop(20.0f).colspan(2);
    }

    private void addListeners() {
        this.frame.addObserver(new IObserver() { // from class: mobi.sr.game.ui.UpgradeFrameDescription.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... params) {
                UpgradeFrameDescription.this.updateWidget();
            }
        });
        this.buttonImprove.addObserver(new IObserver() { // from class: mobi.sr.game.ui.UpgradeFrameDescription.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && UpgradeFrameDescription.this.listener != null) {
                    UpgradeFrameDescription.this.listener.improveClicked(UpgradeFrameDescription.this);
                }
            }
        });
    }

    public static <T extends Upgrade> UpgradeFrameDescription<T> newInstance() {
        return newInstance(false);
    }

    public static <T extends Upgrade> UpgradeFrameDescription<T> newInstance(boolean flip) {
        UpgradeFrameDescription<T> instance = new UpgradeFrameDescription<>(flip);
        instance.setWidth(780.0f);
        instance.setHeight(instance.getPrefHeight());
        return instance;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateWidget() {
        CarUpgrade carUpgrade = null;
        Upgrade upgrade = null;
        UpgradeWidget<T> upgradeWidget = this.frame.getUpgradeWidget();
        UpgradeWidget<T> baseUpgradeWidget = this.frame.getBaseUpgradeWidget();
        if (upgradeWidget != null) {
            carUpgrade = upgradeWidget.getCarUpgrade();
            upgrade = upgradeWidget.getUpgrade();
            if (carUpgrade.getGrade().isHasNext()) {
                this.buttonImprove.setVisible(true);
            } else {
                this.buttonImprove.setVisible(false);
            }
        } else if (this.frame.getBaseUpgradeWidget() != null) {
            carUpgrade = null;
            upgrade = baseUpgradeWidget.getUpgrade();
            this.buttonImprove.setVisible(false);
        } else {
            this.buttonImprove.setVisible(false);
        }
        this.upgradeDescriptionWidget.setCarUpgrade(carUpgrade);
        this.upgradeDescriptionWidget.setUpgrade(upgrade);
        this.upgradeDescriptionWidget.setAddPrice(false);
        this.upgradeDescriptionWidget.setSellPrice(true);
        this.upgradeDescriptionWidget.updateWidget();
        pack();
    }

    public void bind(UserCar car, UpgradeSlot<?> slot, UpgradeWidget.UpgradeWidgetCreator creator) {
        this.frame.bind(car, slot, creator);
    }

    public boolean isBinded() {
        return this.frame.isBinded();
    }

    public void sync(UpgradeWidget.UpgradeWidgetList list) {
        this.frame.sync(list);
    }

    public void unbind() {
        this.frame.unbind();
    }

    public UpgradeFrame<T> getFrame() {
        return this.frame;
    }

    public void setSlotType(UpgradeSlotType slotType) {
        this.frame.setSlotType(slotType);
    }

    public UpgradeSlotType getSlotType() {
        return this.frame.getSlotType();
    }

    public void setListener(UpgradeFrameDescriptionListener listener) {
        this.listener = listener;
    }
}

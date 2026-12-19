package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.FloatArray;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradePrice;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.frame.ShopUpgradeFrame;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.itemlist.sorter.RadiusSorter;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseDisk;
import mobi.sr.logic.car.base.BaseTires;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class DiskUpgradeShopMenu extends UpgradeShopMenu {
    private ShopUpgradeFrame<Upgrade> frameLeft;
    private AdaptiveLabel helpHint;
    private RadiusSorter radiusSorter;

    public DiskUpgradeShopMenu(GameStage stage) {
        super(stage);
        this.frameLeft = ShopUpgradeFrame.newInstance();
        this.frameLeft.setChecker(UpgradeFrame.SHOP_CHECKER);
        addFrame(this.frameLeft);
        this.radiusSorter = new RadiusSorter();
        this.radiusSorter.setFillParent(true);
        this.shopUpgradeList.setSorter(this.radiusSorter);
        TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = SRGame.getInstance().getFontTahoma();
        style.fontColor = Color.WHITE;
        style.fontSize = 32.0f;
        style.background = new TextureRegionDrawable(atlas.findRegion("round_button_text_bg"));
        this.helpHint = AdaptiveLabel.newInstance(style);
        this.helpHint.setText(SRGame.getInstance().getString("L_SHOP_HELP_HINT", new Object[0]));
        this.helpHint.pack();
        addActor(this.helpHint);
        addListeners();
    }

    private void addListeners() {
        this.radiusSorter.setListener(new RadiusSorter.RadiusSorterListener() { // from class: mobi.sr.game.ui.menu.garage.DiskUpgradeShopMenu.1
            @Override // mobi.sr.game.ui.itemlist.sorter.RadiusSorter.RadiusSorterListener
            public void showItemByRadius(float radius) {
                DiskUpgradeShopMenu.this.shopUpgradeList.clearUpgradeWidgets();
                for (UpgradePrice widget : DiskUpgradeShopMenu.this.shopUpgradeList.getUpgradeWidgets()) {
                    Upgrade upgrade = widget.getUpgrade();
                    if (upgrade.getType() == UpgradeType.TIRES) {
                        BaseTires tires = (BaseTires) upgrade;
                        if (tires.getRadius() == radius) {
                            DiskUpgradeShopMenu.this.shopUpgradeList.addUpgradeWidget(widget);
                        }
                    }
                    if (upgrade.getType() == UpgradeType.DISK) {
                        BaseDisk tires2 = (BaseDisk) upgrade;
                        if (tires2.getRadius() == radius) {
                            DiskUpgradeShopMenu.this.shopUpgradeList.addUpgradeWidget(widget);
                        }
                    }
                }
            }
        });
    }

    public void loadUpgradeList(int shopIndex, UpgradeSlotType slotType, float radius) {
        if (slotType == null) {
            throw new IllegalArgumentException("slotType cannot be null");
        }
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        UpgradeType type = SRUtils.getUpgradeType(slotType);
        List<? extends Upgrade> list = SRUtils.getUpgradeShopList(shopIndex, type, userCar.getBaseCar(), null);
        this.shopUpgradeList.setUpgrades(list, slotType);
        FloatArray radiuses = new FloatArray();
        for (Upgrade upgrade : list) {
            if (upgrade.getType() == UpgradeType.DISK) {
                BaseDisk base = (BaseDisk) upgrade;
                if (!radiuses.contains(base.getRadius())) {
                    radiuses.add(base.getRadius());
                }
            } else if (upgrade.getType() == UpgradeType.TIRES) {
                BaseTires base2 = (BaseTires) upgrade;
                if (!radiuses.contains(base2.getRadius())) {
                    radiuses.add(base2.getRadius());
                }
            }
        }
        radiuses.sort();
        this.radiusSorter.init(radiuses);
        this.radiusSorter.showRadius(radius);
        this.frameLeft.setSlotType(slotType);
        addDragAndDropAndComparatorSource();
        bind();
    }

    @Override // mobi.sr.game.ui.menu.garage.UpgradeShopMenu, mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        this.frameLeft.setPosition(-this.frameLeft.getWidth(), this.shopUpgradeList.getHeight() + 60.0f);
        this.frameLeft.addAction(moveToAction(16.0f, this.shopUpgradeList.getHeight() + 60.0f));
        this.helpHint.setPosition(width, this.shopUpgradeList.getHeight() + 10.0f);
        this.helpHint.addAction(moveToAction((width * 0.5f) - (this.helpHint.getWidth() * 0.5f), this.shopUpgradeList.getHeight() + 10.0f));
    }

    @Override // mobi.sr.game.ui.menu.garage.UpgradeShopMenu, mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        this.frameLeft.addAction(moveToAction(-this.frameLeft.getWidth(), this.shopUpgradeList.getHeight() + 60.0f));
        this.helpHint.addAction(moveToAction(width, this.shopUpgradeList.getHeight() + 10.0f));
    }
}

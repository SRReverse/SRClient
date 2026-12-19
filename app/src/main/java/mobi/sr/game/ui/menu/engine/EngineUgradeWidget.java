package mobi.sr.game.ui.menu.engine;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.ACar;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
class EngineUgradeWidget extends Table {
    private Image line;
    private Listener listener;
    private Price money;
    private AdaptiveLabel text;
    private ACar.EngineUpgradeType type;
    private EngineUpgradeItem upgrade;
    private boolean isMax = false;
    private boolean isEnoughMoney = false;
    private boolean isFlareEffect = false;
    private Sound sound = SRGame.getInstance().getSound(SRSounds.UPGRADE_ENGINE);

    public interface Listener {
        void clicked(EngineUgradeWidget engineUgradeWidget);

        void upgradeSlotClicked(EngineUpgradeSlot engineUpgradeSlot);
    }

    EngineUgradeWidget(ACar.EngineUpgradeType type, UpgradeSlot slot) {
        this.type = type;
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        AdaptiveLabel.AdaptiveLabelStyle textStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        textStyle.font = SRGame.getInstance().getFontTahoma();
        textStyle.fontSize = 34.0f;
        textStyle.fontColor = Color.WHITE;
        this.text = AdaptiveLabel.newInstance(textStyle);
        add(this.text).left().row();
        this.line = new Image(atlasGarage.findRegion("engine/title_line"));
        add(this.line).left().height(2.0f).row();
        this.upgrade = new EngineUpgradeItem(type, slot);
        add(this.upgrade).width(this.upgrade.getWidth()).height(this.upgrade.getHeight()).row();
        this.money = new Price();
        add(this.money).center();
        addListeners();
    }

    private void addListeners() {
        addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.EngineUgradeWidget.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (EngineUgradeWidget.this.isMax) {
                    EngineUgradeWidget.this.upgrade.riseSlotEvent();
                    return;
                }
                if (!EngineUgradeWidget.this.isEnoughMoney) {
                    EngineUgradeWidget.this.upgrade.playClickAnimation();
                    return;
                }
                if (EngineUgradeWidget.this.sound != null) {
                    EngineUgradeWidget.this.sound.play();
                }
                if (EngineUgradeWidget.this.listener != null) {
                    EngineUgradeWidget.this.listener.clicked(EngineUgradeWidget.this);
                }
                EngineUgradeWidget.this.upgrade.playClickAnimation();
            }
        });
        this.upgrade.setListener(new EngineUpgradeItem.Listener() { // from class: mobi.sr.game.ui.menu.engine.EngineUgradeWidget.2
            @Override // mobi.sr.game.ui.menu.engine.EngineUpgradeItem.Listener
            public void slotClicked(EngineUpgradeSlot sender) {
                if (EngineUgradeWidget.this.listener != null) {
                    EngineUgradeWidget.this.listener.upgradeSlotClicked(sender);
                }
            }
        });
    }

    public void update(UserCar car, boolean fast, UpgradeSlot slot) {
        ACar.EngineUpgrade upgrade = car.getEngineUpgrade(this.type);
        this.upgrade.updateSlot(slot);
        this.upgrade.update(upgrade, car, fast);
        if (upgrade.isMaxLevel()) {
            this.text.setText("MAX");
            this.money.setVisible(false);
            this.isMax = true;
            this.isEnoughMoney = true;
            this.isFlareEffect = false;
        } else {
            int torque = upgrade.getNextHp() - upgrade.getHP();
            this.text.setFormatText("+%d %s", Integer.valueOf(torque), SRGame.getInstance().getString("L_ENGINE_UPGRADE_TORQUE", new Object[0]));
            this.money.setVisible(true);
            this.money.setPrice(upgrade.getUpgradeCost());
            this.isMax = false;
            if (SRGame.getInstance().getUser().getMoney().checkMoney(upgrade.getUpgradeCost())) {
                this.isEnoughMoney = true;
            } else {
                this.isEnoughMoney = false;
            }
            if (upgrade.getMax() - upgrade.getLevel() == 1) {
                this.isFlareEffect = true;
            } else {
                this.isFlareEffect = false;
            }
        }
        pack();
    }

    public ACar.EngineUpgradeType getType() {
        return this.type;
    }

    public boolean isMax() {
        return this.isMax;
    }

    public boolean isFlareEffect() {
        return this.isFlareEffect;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    private static class Price extends Table {
        private MoneyWidget money;

        Price() {
            TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
            setBackground(new Image(atlasGarage.findRegion("engine/cost_back")).getDrawable());
            this.money = MoneyWidget.newInstance();
            this.money.setCheckMoney(true);
            add(this.money).center();
        }

        public void setPrice(Money money) {
            this.money.setPrice(money);
            pack();
        }
    }
}

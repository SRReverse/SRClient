package mobi.sr.game.ui.menu.engine;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.UpgradeGrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;

/* JADX INFO: loaded from: classes3.dex */
class EngineUpgradeSlot extends Container {
    private Image background;
    private Image icon;
    private Listener listener;
    private UpgradeSlot slot;
    private boolean isLocked = true;

    interface Listener {
        void slotClicked(EngineUpgradeSlot engineUpgradeSlot);
    }

    EngineUpgradeSlot(UpgradeSlot slot) {
        this.slot = slot;
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        this.background = new Image(atlasGarage.findRegion("engine/empty_white_off"));
        this.icon = new Image();
        addActor(this.background);
        addActor(this.icon);
        addListeners();
    }

    private void addListeners() {
    }

    public void update(UserCar car, EngineUpgradeItem parent) {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        if (this.slot.isLocked(car)) {
            this.background.setRegion(atlasGarage.findRegion("engine/empty_white_off"));
            this.icon.setVisible(false);
            parent.updateGrade(UpgradeGrade.WHITE);
            this.isLocked = true;
            return;
        }
        if (this.slot.isEmpty()) {
            this.background.setRegion(atlasGarage.findRegion("engine/empty_white"));
            this.icon.setVisible(false);
            parent.updateGrade(UpgradeGrade.WHITE);
            this.isLocked = false;
            return;
        }
        this.background.setRegion(atlasGarage.findRegion("engine/" + this.slot.getUpgrade().getGrade().toString().toLowerCase()));
        this.icon.setSize(getWidth(), getHeight());
        this.icon.setVisible(true);
        this.icon.setRegion(atlasGarage.findRegion("engine/icons/" + this.slot.getUpgrade().getType().toString().toLowerCase() + "_icon"));
        parent.updateGrade(this.slot.getUpgrade().getGrade());
        this.isLocked = false;
    }

    public void riseEvent() {
        if (this.listener == null || this.isLocked) {
            return;
        }
        this.listener.slotClicked(this);
    }

    public boolean isLocked() {
        return this.isLocked;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return this.background.getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return this.background.getHeight();
    }

    public UpgradeSlot getSlot() {
        return this.slot;
    }

    public void setSlot(UpgradeSlot slot) {
        this.slot = slot;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }
}

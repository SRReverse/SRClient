package mobi.sr.game.ui.carinfo;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class InfoPanel extends Table {
    private InfoPanelItem hpt = new InfoPanelItem(InfoPanelItemType.HPT);
    private InfoPanelItem volume = new InfoPanelItem(InfoPanelItemType.ENGINE_VOLUME);
    private InfoPanelItem drive = new InfoPanelItem(InfoPanelItemType.DRIVE);
    private InfoPanelItem air = new InfoPanelItem(InfoPanelItemType.AIR);
    private InfoPanelItem hp = new InfoPanelItem(InfoPanelItemType.HP);
    private InfoPanelItem maxRPM = new InfoPanelItem(InfoPanelItemType.MAX_RPM);
    private InfoPanelItem mass = new InfoPanelItem(InfoPanelItemType.MASS);
    private InfoPanelItem odo = new InfoPanelItem(InfoPanelItemType.ODOMETR);

    public InfoPanel() {
        add(this.hpt).growX();
        add(this.volume).growX();
        add(this.drive).growX();
        add(this.air).growX();
        row();
        add(this.hp).growX();
        add(this.maxRPM).growX();
        add(this.mass).growX();
        add(this.odo).growX();
    }

    public void blink() {
        this.hpt.blink(0.2f);
        this.volume.blink(0.2f);
        this.drive.blink(0.2f);
        this.air.blink(0.2f);
        this.hp.blink(0.3f);
        this.maxRPM.blink(0.3f);
        this.mass.blink(0.3f);
        this.odo.blink(0.3f);
    }

    public void hide() {
        this.hpt.hide();
        this.volume.hide();
        this.drive.hide();
        this.air.hide();
        this.hp.hide();
        this.maxRPM.hide();
        this.mass.hide();
        this.odo.hide();
    }

    public void show() {
        blink();
    }

    public void update(UserCar userCar) {
        if (userCar == null) {
            reset();
            return;
        }
        this.hpt.setValue(String.format("%s", SRUtils.formatNumber(Math.round(userCar.getHp() / (userCar.getCarMass() * 0.001f)))));
        this.volume.setValue(SRUtils.formatFloat1(userCar.getConfig().ENGINE_VOLUME));
        this.drive.setValue(SRUtils.formatFloat2(10.0f * (userCar.getConfig().TIRES_FRICTION + userCar.getConfig().FRONT_TIRES_FRICTION)));
        this.air.setValue(SRUtils.formatFloat2(userCar.getConfig().CX));
        this.hp.setValue(String.format("%s / %s", SRUtils.formatNumber(Math.round(userCar.getHp())), SRUtils.formatNumber(userCar.getConfig().MAX_HP_RPM)));
        this.maxRPM.setValue(SRUtils.formatNumber(Math.round(userCar.getMaxRpm())));
        this.mass.setValue(SRUtils.formatNumber(Math.round(userCar.getCarMass())));
        this.odo.setValue(SRUtils.formatNumber(Math.round(userCar.getOdometr() * 0.001f)));
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table
    public void reset() {
        this.hpt.setValue("--");
        this.volume.setValue("--");
        this.drive.setValue("--");
        this.air.setValue("--");
        this.hp.setValue("--");
        this.maxRPM.setValue("--");
        this.mass.setValue("--");
        this.odo.setValue("--");
    }
}

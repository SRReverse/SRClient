package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.square.common.exception.GameException;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseTransmission;
import mobi.sr.logic.car.base.GearSetManager;

/* JADX INFO: loaded from: classes3.dex */
class TransmissionConfigWidget extends Container implements Disposable {
    private Listener listener;
    private Image topLine;
    private final UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
    private Map<Integer, GearConfigWidget> widgets = new HashMap();
    private Table root = new Table();

    interface Listener {
        void onConfigChanged();

        void onReset(CarConfig carConfig);

        void onSave(CarConfig carConfig);
    }

    TransmissionConfigWidget() {
        this.root.setFillParent(true);
        addActor(this.root);
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        this.topLine = new Image(atlas.findRegion("position_line"));
        addActor(this.topLine);
        if (!this.userCar.isCanConfigTransmission()) {
            AdaptiveLabel.AdaptiveLabelStyle labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
            labelStyle.font = SRGame.getInstance().getFontTahoma();
            labelStyle.fontSize = 40.0f;
            labelStyle.fontColor = Color.WHITE;
            AdaptiveLabel congigInfo = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CANT_CONFIG_TRANSMISSION", new Object[0]), labelStyle);
            congigInfo.setAlignment(1);
            this.root.add(congigInfo).padBottom(20.0f).growX().row();
        }
        if (this.userCar != null) {
            List<BaseTransmission.GearPoint> gears = this.userCar.getConfig().GEARS_POINTS;
            Collections.sort(gears, new Comparator<BaseTransmission.GearPoint>() { // from class: mobi.sr.game.ui.menu.dyno.TransmissionConfigWidget.1
                @Override // java.util.Comparator
                public int compare(BaseTransmission.GearPoint o1, BaseTransmission.GearPoint o2) {
                    if (o1.gearNumber > o2.gearNumber) {
                        return 1;
                    }
                    return o1.gearNumber < o2.gearNumber ? -1 : 0;
                }
            });
            GearConfigWidget.GearConfigStyle gearStyle = new GearConfigWidget.GearConfigStyle();
            for (BaseTransmission.GearPoint gear : gears) {
                boolean isCanConfig = this.userCar.isCanConfigTransmission();
                float min = 0.5f;
                float max = 5.0f;
                if (isCanConfig) {
                    min = this.userCar.getTransmissionSlot().getUpgrade().getBaseUpgrade().getMin();
                    max = this.userCar.getTransmissionSlot().getUpgrade().getBaseUpgrade().getMax();
                }
                if (gear.gearNumber > 0) {
                    GearConfigWidget config = new GearConfigWidget(SRGame.getInstance().getString("L_GEAR_" + gear.gearNumber, new Object[0]), gear.gearNumber, isCanConfig, gear.gearValue, min, max, gearStyle);
                    config.setListener(new GearConfigWidget.Listener() { // from class: mobi.sr.game.ui.menu.dyno.TransmissionConfigWidget.2
                        @Override // mobi.sr.game.ui.menu.dyno.GearConfigWidget.Listener
                        public void onGearChanged(int gearNumber, float newValue) {
                            TransmissionConfigWidget.this.setupGear(gearNumber, newValue);
                        }
                    });
                    this.root.add(config).growX().row();
                    this.widgets.put(Integer.valueOf(gear.gearNumber), config);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupGear(int gearNumber, float newValue) {
        this.userCar.getSetting().configTransmissionGear(gearNumber, newValue);
        if (this.listener != null) {
            this.listener.onConfigChanged();
        }
    }

    public void applyConfig() throws GameException {
        this.userCar.updateConfig();
        SRGame.getInstance().getController().configTransmission(this.userCar.getId(), this.userCar.getSetting().getGearsSetManager().getCurrentSetNumber(), this.userCar.getSetting().getTransmissionSettings());
        if (this.listener != null) {
            this.listener.onSave(this.userCar.getConfig());
        }
    }

    public void resetGears() throws GameException {
        this.userCar.getSetting().resetTransmissionConfig(this.userCar.getBaseCar().getTransmissionBaseId());
        this.userCar.updateConfig();
        Collection<GearConfigWidget> values = this.widgets.values();
        List<BaseTransmission.GearPoint> gears = this.userCar.getConfig().GEARS_POINTS;
        for (BaseTransmission.GearPoint gear : gears) {
            if (gear.gearNumber > 0) {
                for (GearConfigWidget configWidget : values) {
                    if (configWidget.getGearNumber() == gear.gearNumber) {
                        configWidget.setCurent(gear.gearValue);
                        break;
                    }
                }
            }
        }
        SRGame.getInstance().getController().configTransmission(this.userCar.getId(), this.userCar.getSetting().getGearsSetManager().getCurrentSetNumber(), this.userCar.getSetting().getTransmissionSettings());
        if (this.listener != null) {
            this.listener.onReset(this.userCar.getConfig());
        }
    }

    public void applyGears(GearSetManager.GearSet gearSet) throws GameException {
        this.userCar.updateConfig();
        List<BaseTransmission.GearPoint> gears = this.userCar.getConfig().GEARS_POINTS;
        for (BaseTransmission.GearPoint gear : gears) {
            if (gear.gearNumber > 0 && gearSet.getSet().get(Integer.valueOf(gear.gearNumber)) != null) {
                GearConfigWidget widget = this.widgets.get(Integer.valueOf(gear.gearNumber));
                widget.setCurent(gearSet.getSet().get(Integer.valueOf(gear.gearNumber)).floatValue());
                this.widgets.remove(Integer.valueOf(gear.gearNumber));
                this.widgets.put(Integer.valueOf(gear.gearNumber), widget);
            }
        }
        SRGame.getInstance().getController().configTransmission(this.userCar.getId(), this.userCar.getSetting().getGearsSetManager().getCurrentSetNumber(), this.userCar.getSetting().getTransmissionSettings());
        if (this.listener != null) {
            this.listener.onSave(this.userCar.getConfig());
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.topLine.setSize(getWidth(), 2.0f);
        this.topLine.setPosition(0.0f, getHeight() - 2.0f);
        this.root.pack();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        Collection<GearConfigWidget> values = this.widgets.values();
        for (GearConfigWidget configWidget : values) {
            configWidget.setListener(null);
        }
        this.widgets.clear();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }
}

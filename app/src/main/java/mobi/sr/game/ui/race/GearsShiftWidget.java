package mobi.sr.game.ui.race;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.util.ArrayList;
import java.util.List;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.part.engine.OBD2;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class GearsShiftWidget extends Container {
    private static final int MIN_RPM_THRESHOLD = 100;
    private static final float OFFSET_FROM_PARENT_TOP = 100.0f;
    private static final float UPDATE_INDICATOR_FREQUENCY = 0.04f;
    private OBD2 obd2;
    private Table root;
    private float updateTime;
    private List<GearRPMLineWidget> gears = new ArrayList();
    private List<ConnectorWidget> connectors = new ArrayList();
    private int currentGear = 0;
    private boolean updating = true;

    public GearsShiftWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        Drawable bgDrawable = new TextureRegionDrawable(atlasCommon.findRegion("shading"));
        Image background = new Image();
        background.setFillParent(true);
        background.setDrawable(bgDrawable);
        addActor(background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
    }

    public void setUpdating(boolean updating) {
        this.updating = updating;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    protected void setParent(Group parent) {
        super.setParent(parent);
        if (parent == null) {
            this.updating = false;
            this.obd2 = null;
        }
    }

    @Override // mobi.sr.game.ui.base.Container
    protected void onSubscribeReady() {
        subscribe(this);
    }

    public void setObd2(OBD2 obd2) {
        this.obd2 = obd2;
        this.root.clearChildren();
        this.root.clear();
        this.gears.clear();
        this.currentGear = 0;
        int maxGear = obd2.getMaxGear() > 0 ? obd2.getMaxGear() : 6;
        for (int i = 1; i <= maxGear; i++) {
            GearRPMLineWidget widget = new GearRPMLineWidget(i);
            this.gears.add(widget);
            this.root.add(widget).height(48.0f).align(1).fill().expandX();
            this.root.row();
        }
        updateWidget();
    }

    @Handler
    public void onEngineEvent(final WorldCarEvent event) {
        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.ui.race.GearsShiftWidget.1
            @Override // java.lang.Runnable
            public void run() {
                if (GearsShiftWidget.this.updating && GearsShiftWidget.this.isVisible() && GearsShiftWidget.this.obd2 != null && GearsShiftWidget.this.obd2.isEngineStarted() && GearsShiftWidget.this.obd2.getCurrentGear() > 0 && event.getPid().equals(GearsShiftWidget.this.obd2.getPid())) {
                    if (GearsShiftWidget.this.currentGear <= 0) {
                        GearsShiftWidget.this.currentGear = GearsShiftWidget.this.obd2.getCurrentGear();
                    }
                    switch (AnonymousClass2.$SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[event.getEventType().ordinal()]) {
                        case 1:
                            GearsShiftWidget.this.currentGear = GearsShiftWidget.this.obd2.getCurrentGear();
                            GearsShiftWidget.this.updateConnectors(GearsShiftWidget.this.currentGear);
                            break;
                        case 2:
                            int maxRpm = MathUtils.clamp(GearsShiftWidget.this.obd2.getRpm(), GearsShiftWidget.this.obd2.getIdlingRpm(), GearsShiftWidget.this.obd2.getCuttOffRpm());
                            GearRPMLineWidget lineWidget = (GearRPMLineWidget) GearsShiftWidget.this.gears.get(GearsShiftWidget.this.currentGear - 1);
                            if (lineWidget != null) {
                                lineWidget.setOutcomeRPM(maxRpm);
                                GearsShiftWidget.this.layout();
                            }
                            break;
                        case 3:
                            int minRpm = MathUtils.clamp(GearsShiftWidget.this.obd2.getWheelToEngineRpm(), GearsShiftWidget.this.obd2.getIdlingRpm(), GearsShiftWidget.this.obd2.getCuttOffRpm());
                            GearsShiftWidget.this.currentGear = GearsShiftWidget.this.obd2.getCurrentGear();
                            GearsShiftWidget.this.updateConnectors(GearsShiftWidget.this.currentGear);
                            GearRPMLineWidget lineWidget2 = (GearRPMLineWidget) GearsShiftWidget.this.gears.get(GearsShiftWidget.this.currentGear - 1);
                            if (lineWidget2 != null) {
                                if (lineWidget2.getIncomeRPM() == 0) {
                                    if (GearsShiftWidget.this.currentGear == 1) {
                                        minRpm = 0;
                                    }
                                    lineWidget2.setIncomeRPM(minRpm);
                                }
                                lineWidget2.setOutcomeRPM(0);
                                GearsShiftWidget.this.layout();
                            }
                            break;
                    }
                    if (GearsShiftWidget.this.gears.size() >= GearsShiftWidget.this.currentGear) {
                        int i = 0;
                        while (i < GearsShiftWidget.this.gears.size()) {
                            ((GearRPMLineWidget) GearsShiftWidget.this.gears.get(i)).setEnabled(i < GearsShiftWidget.this.currentGear);
                            i++;
                        }
                    }
                }
            }
        });
    }

    /* JADX INFO: renamed from: mobi.sr.game.ui.race.GearsShiftWidget$2, reason: invalid class name */
    /* JADX INFO: loaded from: classes3.dex */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType = new int[CarDataContainer.WorldEventProto.WorldEventType.values().length];

        static {
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.SHIFT_DOWN.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.SHIFT_UP.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.SHIFT_FINISH.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        if (isVisible()) {
            int height = 0;
            for (GearRPMLineWidget widget : this.gears) {
                height = (int) (height + widget.getHeight());
            }
            setSize(getWidth(), height);
            setPosition(0.0f, (getParent().getHeight() - getHeight()) - 100.0f);
            for (int i = 0; i < this.connectors.size(); i++) {
                ConnectorWidget connector = this.connectors.get(i);
                int fromGear = i + 1;
                int toGear = i + 2;
                GearRPMLineWidget from = this.gears.get(fromGear - 1);
                GearRPMLineWidget to = this.gears.get(toGear - 1);
                if (to.getIncomeRPM() > 0) {
                    Vector2 diff = from.getOutcomeAnchorConnection().cpy().sub(to.getIncomeAnchorConnection());
                    if (Math.abs(diff.x) < ConnectorWidget.MIN_WIDTH_THRESHOLD) {
                        to.setIncomeRPM(from.getOutcomeRPM());
                    }
                    from.showConnection(fromGear != 1, true);
                    to.showConnection(true, false);
                    connector.connect(this.root.localToParentCoordinates(from.getOutcomeAnchorConnection()), this.root.localToParentCoordinates(to.getIncomeAnchorConnection()));
                } else {
                    from.showConnection(fromGear != 1, false);
                    to.showConnection(false, false);
                    connector.setVisible(false);
                }
            }
            updateWidget();
        }
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible()) {
            super.act(delta);
            this.updateTime += delta;
            if (this.updateTime > UPDATE_INDICATOR_FREQUENCY) {
                this.updateTime = 0.0f;
                updateCurrentIndicator();
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
        }
    }

    private void updateCurrentIndicator() {
        if (this.obd2 != null && this.currentGear > 0) {
            for (GearRPMLineWidget gearWidget : this.gears) {
                gearWidget.setCurrentRpm(gearWidget.getGear() == this.currentGear ? this.obd2.getRpm() : 0);
            }
        }
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        if (this.obd2 != null) {
            for (GearRPMLineWidget widget : this.gears) {
                widget.setWidth(getWidth());
                widget.config(this.obd2, widget.getGear());
            }
        }
    }

    public void stopUpdates() {
        this.updating = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateConnectors(int gear) {
        if (gear >= 1 && this.updating) {
            int addCount = (gear - this.connectors.size()) - 1;
            for (int i = addCount; i < 0; i++) {
                removeActor(this.connectors.remove(this.connectors.size() - 1));
                if (this.connectors.size() == 0) {
                    this.gears.get(0).showConnection(false, false);
                }
            }
            for (int i2 = 0; i2 < addCount; i2++) {
                ConnectorWidget connector = new ConnectorWidget();
                this.connectors.add(connector);
                if (!getChildren().contains(connector, true)) {
                    addActor(connector);
                }
            }
        }
    }
}

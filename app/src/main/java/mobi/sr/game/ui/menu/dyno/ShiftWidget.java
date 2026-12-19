package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.part.engine.OBD2;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.race.control.ShiftLamp;

/* JADX INFO: loaded from: classes3.dex */
public class ShiftWidget extends Container {
    public static final float HANDLE_OFFSET = 55.0f;
    public static final float HANDLE_SIZE = 80.0f;
    public static final float LABEL_HEIGHT = 32.0f;
    public static final float LINE_WIDTH = 4.0f;
    private Group graph;
    private AdaptiveLabel label;
    private Image labelBg;
    private Image lamp;
    private ShiftWidget leftBoundary;
    private Image line;
    private OBD2 obd2;
    private OnShiftChangeListener onShiftChangeListener;
    private ShiftWidget rightBoundary;
    private ShiftLamp.ShiftLampState type;
    private int rpm = 0;

    interface OnShiftChangeListener {
        void onShiftChanged(ShiftLamp.ShiftLampState shiftLampState, int i);
    }

    public ShiftWidget(ShiftLamp.ShiftLampState type) {
        TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        TextureAtlas atlasDyno = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.type = type;
        this.line = new Image();
        this.line.setPatch(getLinePatchByType(atlasDyno, type));
        this.line.setSize(getWidth(), getWidth());
        addActor(this.line);
        this.lamp = new Image();
        this.lamp.setDrawable(getDrawableByType(atlasRace, type));
        this.lamp.setSize(getWidth(), getWidth());
        addActor(this.lamp);
        this.labelBg = new Image();
        this.labelBg.setDrawable(new NinePatchDrawable(SRGame.getInstance().getAtlasCommon().createPatch("menu_title_bg_gray")));
        this.labelBg.setVisible(false);
        AdaptiveLabel.AdaptiveLabelStyle styleButton = new AdaptiveLabel.AdaptiveLabelStyle();
        styleButton.font = fontTahoma;
        styleButton.fontColor = Color.WHITE;
        styleButton.fontSize = 24.0f;
        this.label = AdaptiveLabel.newInstance(styleButton);
        this.label.setAlignment(1);
        addActor(this.label);
        addListeners();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        setSize(80.0f, getParent().getHeight() + 55.0f);
        setY(-55.0f);
        this.lamp.setSize(getWidth(), getWidth());
        this.line.setSize(4.0f, getHeight() - (this.lamp.getHeight() / 2.0f));
        this.line.setX((getWidth() - 4.0f) / 2.0f);
        this.line.setY(this.lamp.getHeight() / 2.0f);
        this.label.setSize(getWidth(), 32.0f);
        this.label.setPosition(0.0f, this.line.getY() + this.line.getHeight() + 4.0f);
        this.labelBg.setSize(getWidth(), 40.0f);
        this.labelBg.setPosition(0.0f, this.line.getY() + this.line.getHeight());
        updatePosition();
        super.layout();
    }

    public void connectToOBD2(OBD2 obd2) {
        this.obd2 = obd2;
        this.rpm = getOBD2Rpm();
        updatePosition();
    }

    public void setLeftBoundary(ShiftWidget left) {
        this.leftBoundary = left;
    }

    public void setRightBoundary(ShiftWidget right) {
        this.rightBoundary = right;
    }

    public void bindGrath(Group group) {
        this.graph = group;
    }

    public void setOnShiftChangeListener(OnShiftChangeListener onShiftChangeListener) {
        this.onShiftChangeListener = onShiftChangeListener;
    }

    private int getOBD2Rpm() {
        switch (this.type) {
            case GREEN:
                int rpm = (int) this.obd2.getGreenZone();
                return rpm;
            case YELLOW:
                int rpm2 = (int) this.obd2.getYellowZone();
                return rpm2;
            case RED:
                int rpm3 = (int) this.obd2.getRedZone();
                return rpm3;
            default:
                return 0;
        }
    }

    private void updatePosition() {
        if (this.obd2 != null && this.graph != null) {
            float max = this.graph.getWidth();
            float posX = (this.rpm / this.obd2.getMaxRpm()) * max;
            setX(posX - (getWidth() / 2.0f));
            this.label.setValue(this.rpm);
        }
    }

    private NinePatch getLinePatchByType(TextureAtlas atlas, ShiftLamp.ShiftLampState type) {
        String name;
        switch (type) {
            case GREEN:
                name = "green_line";
                break;
            case YELLOW:
                name = "yellow_line";
                break;
            case RED:
                name = "red_line";
                break;
            default:
                name = "";
                break;
        }
        return atlas.createPatch(name);
    }

    private Drawable getDrawableByType(TextureAtlas atlas, ShiftLamp.ShiftLampState type) {
        switch (type) {
            case GREEN:
                return new TextureRegionDrawable(atlas.findRegion("control_panel_shift_lamp_green2"));
            case YELLOW:
                return new TextureRegionDrawable(atlas.findRegion("control_panel_shift_lamp_yellow2"));
            case RED:
                return new TextureRegionDrawable(atlas.findRegion("control_panel_shift_lamp_red2"));
            case OFF:
                return new TextureRegionDrawable(atlas.findRegion("control_panel_shift_lamp_off2"));
            default:
                return null;
        }
    }

    private void addListeners() {
        this.lamp.addListener(new InputListener() { // from class: mobi.sr.game.ui.menu.dyno.ShiftWidget.1
            private Vector2 pos = new Vector2();
            private float deltaX = 0.0f;

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                this.deltaX = x;
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (ShiftWidget.this.onShiftChangeListener != null) {
                    this.pos.x = x;
                    ShiftWidget.this.localToParentCoordinates(this.pos);
                    float originPos = this.pos.x - this.deltaX;
                    if (originPos <= ShiftWidget.this.getLeftBoundary()) {
                        originPos = ShiftWidget.this.getLeftBoundary();
                    } else if (originPos >= ShiftWidget.this.getRightBoundary()) {
                        originPos = ShiftWidget.this.getRightBoundary();
                    }
                    int rpm = ShiftWidget.this.posToRpm((ShiftWidget.this.getWidth() / 2.0f) + originPos);
                    if (ShiftWidget.this.obd2 != null && rpm > 0 && rpm <= ShiftWidget.this.obd2.getCuttOffRpm()) {
                        ShiftWidget.this.onShiftChangeListener.onShiftChanged(ShiftWidget.this.type, rpm);
                        ShiftWidget.this.rpm = rpm;
                        ShiftWidget.this.setX(originPos);
                    }
                }
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                this.pos.x = x;
                ShiftWidget.this.localToParentCoordinates(this.pos);
                float originPos = this.pos.x - this.deltaX;
                if (originPos <= ShiftWidget.this.getLeftBoundary()) {
                    originPos = ShiftWidget.this.getLeftBoundary();
                } else if (originPos >= ShiftWidget.this.getRightBoundary()) {
                    originPos = ShiftWidget.this.getRightBoundary();
                }
                int rpm = ShiftWidget.this.posToRpm((ShiftWidget.this.getWidth() / 2.0f) + originPos);
                if (ShiftWidget.this.obd2 != null && rpm > 0 && rpm <= ShiftWidget.this.obd2.getCuttOffRpm()) {
                    ShiftWidget.this.rpm = rpm;
                    ShiftWidget.this.setX(originPos);
                    ShiftWidget.this.label.setValue(rpm);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int posToRpm(float pos) {
        float max = this.graph.getWidth();
        int maxRpm = this.obd2.getMaxRpm();
        return (int) ((maxRpm / max) * pos);
    }

    private boolean inBoundaries(float originPos) {
        return (this.leftBoundary == null || originPos > this.leftBoundary.getX() + this.leftBoundary.getWidth()) && (this.rightBoundary == null || originPos < this.rightBoundary.getX() - this.rightBoundary.getWidth()) && originPos > 0.0f && originPos < this.graph.getWidth();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float getLeftBoundary() {
        if (this.leftBoundary != null) {
            return this.leftBoundary.getX() + this.leftBoundary.getWidth();
        }
        return 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float getRightBoundary() {
        float max = this.graph.getWidth();
        float maxRight = ((this.obd2.getCuttOffRpm() / this.obd2.getMaxRpm()) * max) - (getWidth() * 0.5f);
        if (this.rightBoundary == null) {
            return maxRight;
        }
        float maxRight2 = this.rightBoundary.getX() - this.rightBoundary.getWidth();
        return maxRight2;
    }
}

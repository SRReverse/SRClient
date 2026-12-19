package mobi.sr.game.ui.race;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.part.engine.OBD2;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class GearRPMLineWidget extends Container implements Disposable {
    public static final float END_SPACE = 10.0f;
    public static final float FOREGROUND_ANIMATION_SPEED = 0.15f;
    public static final float LABEL_FONT_SIZE = 24.0f;
    public static final float LABEL_WIDTH = 45.0f;
    public static final float LINES_HEIGHT = 8.0f;
    public static final float MAX_LINES_HEIGHT = 13.0f;
    public static final float SMALL_LINES_HEIGHT = 2.0f;
    public static final float SMALL_LINES_WIDTH = 10.0f;
    private boolean active;
    private Drawable activeBackground;
    private TextureRegion activeLine;
    private int animationFrame;
    private float animationTime;
    private Image backLine;
    private Image background;
    private FrameBuffer buffer;
    private boolean enabled;
    private Image foreground;
    private Drawable[] frames;
    private Image frontLine;
    private int gear;
    private AdaptiveLabel gearLabel;
    private SegmentLineStyle greenStyle;
    private SegmentLineStyle greyStyle;
    private Drawable inactiveBackground;
    private TextureRegion inactiveLine;
    private Image incomeAnchor;
    private AnchorStyle incomeAnchorStyle;
    private int incomeRPM;
    private Image indicator;
    private OBD2 obd2;
    private TextureRegion onLine;
    private Image outcomeAnchor;
    private AnchorStyle outcomeAnchorStyle;
    private int outcomeRPM;
    private float pxPerRPM;
    private SegmentLineStyle redStyle;
    private Table root;
    private int rpm;
    private float totalRPMLineWidth;
    private com.badlogic.gdx.scenes.scene2d.ui.Container<Container> wrapper;
    private SegmentLineStyle yellowStyle;

    public GearRPMLineWidget(int gear) {
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        this.gear = gear;
        this.background = new Image(atlasRace.createPatch("gsw_line_bg"));
        this.background.setFillParent(true);
        addActor(this.background);
        Array<TextureAtlas.AtlasRegion> regions = atlasRace.findRegions("gsw_animation_arrow");
        this.frames = new Drawable[regions.size];
        for (int i = 0; i < regions.size; i++) {
            this.frames[i] = new TextureRegionDrawable(regions.get(i));
        }
        this.foreground = new Image(this.frames[0]);
        this.foreground.setFillParent(true);
        this.foreground.setVisible(false);
        addActor(this.foreground);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle styleLabelSmall = new AdaptiveLabel.AdaptiveLabelStyle();
        styleLabelSmall.font = fontNeuropol;
        styleLabelSmall.fontColor = Color.WHITE;
        styleLabelSmall.fontSize = 24.0f;
        this.gearLabel = AdaptiveLabel.newInstance(gear + "", styleLabelSmall);
        this.gearLabel.setAlignment(1);
        this.root.add(this.gearLabel).width(45.0f).align(1);
        initLineStyles(atlasRace);
        initAnchorStyles(atlasRace);
        this.backLine = new Image((Drawable) null);
        this.frontLine = new Image((Drawable) null);
        Container lineContainer = new Container();
        this.backLine.setSize(0.0f, 8.0f);
        this.frontLine.setSize(0.0f, 13.0f);
        lineContainer.addActor(this.backLine);
        lineContainer.addActor(this.frontLine);
        this.wrapper = new com.badlogic.gdx.scenes.scene2d.ui.Container(lineContainer).size(0.0f, 13.0f);
        this.backLine.setY(2.5f);
        this.root.add(this.wrapper).expand().fillX().center();
        this.root.add().width(10.0f);
        this.incomeAnchor = new Image(this.incomeAnchorStyle.grey);
        this.incomeAnchor.setVisible(false);
        this.outcomeAnchor = new Image(this.outcomeAnchorStyle.grey);
        this.outcomeAnchor.setVisible(false);
        addActor(this.incomeAnchor);
        addActor(this.outcomeAnchor);
        this.indicator = new Image(atlasRace.findRegion("gsw_pointer_current"));
        this.indicator.setVisible(false);
        addActor(this.indicator);
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.rpm > 0) {
            this.animationTime += delta;
            if (this.animationTime > 0.15f) {
                this.animationTime = 0.0f;
                this.foreground.setDrawable(this.frames[this.animationFrame]);
                int i = this.animationFrame + 1;
                this.animationFrame = i;
                if (i >= this.frames.length) {
                    this.animationFrame = 0;
                }
            }
        }
    }

    public void config(OBD2 obd2, int gear) {
        this.obd2 = obd2;
        float total = ((getWidth() - this.root.getCell(this.gearLabel).getMaxWidth()) - 10.0f) - 30.0f;
        if (total != this.totalRPMLineWidth) {
            this.totalRPMLineWidth = total;
            this.pxPerRPM = this.totalRPMLineWidth / obd2.getCuttOffRpm();
            this.gearLabel.setValue(gear);
            if (this.totalRPMLineWidth > 0.0f) {
                float totalWidth = getTotalLineWidth();
                buildLines((int) totalWidth);
                this.backLine.setDrawable(new TextureRegionDrawable(this.enabled ? this.activeLine : this.inactiveLine));
                this.backLine.setWidth(totalWidth);
                this.frontLine.setDrawable(new TextureRegionDrawable(this.onLine));
                this.frontLine.setWidth(0.0f);
                ((com.badlogic.gdx.scenes.scene2d.ui.Container) this.root.getCell(this.wrapper).getActor()).width(totalWidth);
            }
        }
    }

    public float getTotalLineWidth() {
        return this.totalRPMLineWidth + 30.0f;
    }

    private void cutLineBySize(int from, int to) {
        int width = to - from;
        if (this.onLine != null) {
            this.onLine.setRegionX(from);
            this.onLine.setRegionWidth(width);
            this.frontLine.setWidth(width);
            this.frontLine.setX(from);
        }
    }

    public void cutLineByRPM(int from, int to, boolean direction) {
        int offsetTo = zoneNumber(to) * 10;
        int offsetFrom = zoneNumber(from) * 10;
        int fromPos = ((int) (this.pxPerRPM * from)) + offsetFrom;
        int toPos = ((int) (this.pxPerRPM * to)) + offsetTo;
        cutLineBySize(fromPos, toPos);
        if (this.rpm > 0) {
            float posY = (getHeight() - this.indicator.getHeight()) / 2.0f;
            Vector2 vector = new Vector2(direction ? toPos : fromPos, 0.0f);
            this.backLine.localToAscendantCoordinates(this, vector);
            float posX = vector.x - (this.indicator.getWidth() / 2.0f);
            this.indicator.setPosition(posX, posY);
        }
    }

    public void showConnection(boolean showIncome, boolean showOutcome) {
        this.incomeAnchor.setVisible(showIncome);
        this.outcomeAnchor.setVisible(showOutcome);
    }

    private void layoutAnchors() {
        if (this.incomeRPM != 0 || this.outcomeRPM != 0) {
            detectAnchorsColors();
            float posY = (getHeight() - this.incomeAnchor.getHeight()) / 2.0f;
            float posX = getIncomeAnchor();
            this.incomeAnchor.setPosition(posX - (this.incomeAnchor.getWidth() / 2.0f), posY);
            float posX2 = getOutcomeAnchor();
            this.outcomeAnchor.setPosition(posX2 - (this.outcomeAnchor.getWidth() / 2.0f), posY);
        }
    }

    private void detectAnchorsColors() {
        Drawable incomeDrawable = null;
        switch (zoneNumber(this.incomeRPM)) {
            case 0:
                incomeDrawable = this.incomeAnchorStyle.grey;
                break;
            case 1:
                incomeDrawable = this.incomeAnchorStyle.yellow;
                break;
            case 2:
                incomeDrawable = this.incomeAnchorStyle.green;
                break;
            case 3:
                incomeDrawable = this.incomeAnchorStyle.red;
                break;
        }
        this.incomeAnchor.setDrawable(incomeDrawable);
        Drawable outcomeDrawable = null;
        switch (zoneNumber(this.outcomeRPM)) {
            case 0:
                outcomeDrawable = this.outcomeAnchorStyle.grey;
                break;
            case 1:
                outcomeDrawable = this.outcomeAnchorStyle.yellow;
                break;
            case 2:
                outcomeDrawable = this.outcomeAnchorStyle.green;
                break;
            case 3:
                outcomeDrawable = this.outcomeAnchorStyle.red;
                break;
        }
        this.outcomeAnchor.setDrawable(outcomeDrawable);
    }

    private int zoneNumber(int rpm) {
        if (rpm < this.obd2.getYellowZone()) {
            return 0;
        }
        if (rpm < this.obd2.getGreenZone()) {
            return 1;
        }
        if (rpm < this.obd2.getRedZone()) {
            return 2;
        }
        return rpm < this.obd2.getCuttOffRpm() ? 3 : 0;
    }

    private void buildLines(int width) {
        if (getStage() != null && (getStage() instanceof SRStageBase)) {
            dispose();
            float greyWidth = this.obd2.getYellowZone() * this.pxPerRPM;
            float yellowWidth = (this.obd2.getGreenZone() - this.obd2.getYellowZone()) * this.pxPerRPM;
            float greenWidth = (this.obd2.getRedZone() - this.obd2.getGreenZone()) * this.pxPerRPM;
            float redWidth = (this.obd2.getCuttOffRpm() - this.obd2.getRedZone()) * this.pxPerRPM;
            OrthographicCamera camera = new OrthographicCamera(width, 29);
            camera.position.set(width * 0.5f, 29 * 0.5f, 0.0f);
            camera.update();
            SpriteBatch batch = new SpriteBatch();
            batch.setProjectionMatrix(camera.projection);
            batch.setTransformMatrix(camera.view);
            this.buffer = ((SRStageBase) getStage()).newFrameBuffer(Pixmap.Format.RGBA8888, width, 29);
            this.buffer.begin();
            batch.begin();
            GLUtils.glClear();
            batch.setBlendFunction(-1, -1);
            Gdx.gl20.glBlendFuncSeparate(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 1, 1);
            float offsetX = drawSegment(batch, this.greyStyle.inactive, this.greyStyle.endInactive, 0.0f, 0.0f, greyWidth, 8);
            drawSegment(batch, this.redStyle.inactive, null, drawSegment(batch, this.greenStyle.inactive, this.greenStyle.endInactive, drawSegment(batch, this.yellowStyle.inactive, this.yellowStyle.endInactive, offsetX, 0.0f, yellowWidth, 8), 0.0f, greenWidth, 8), 0.0f, redWidth, 8);
            float offsetX2 = drawSegment(batch, this.greyStyle.off, this.greyStyle.endOff, 0.0f, 8.0f, greyWidth, 8);
            drawSegment(batch, this.redStyle.off, null, drawSegment(batch, this.greenStyle.off, this.greenStyle.endOff, drawSegment(batch, this.yellowStyle.off, this.yellowStyle.endOff, offsetX2, 8.0f, yellowWidth, 8), 8.0f, greenWidth, 8), 8.0f, redWidth, 8);
            float offsetX3 = drawSegment(batch, this.greyStyle.on, this.greyStyle.endOn, 0.0f, 16.0f, greyWidth, 13);
            drawSegment(batch, this.redStyle.on, null, drawSegment(batch, this.greenStyle.on, this.greenStyle.endOn, drawSegment(batch, this.yellowStyle.on, this.yellowStyle.endOn, offsetX3, 16.0f, yellowWidth, 13), 16.0f, greenWidth, 13), 16.0f, redWidth, 13);
            batch.end();
            this.buffer.end();
            this.inactiveLine = new TextureRegion(this.buffer.getColorBufferTexture(), 0, 0, width, 8);
            this.inactiveLine.flip(false, true);
            this.activeLine = new TextureRegion(this.buffer.getColorBufferTexture(), 0, 8, width, 8);
            this.activeLine.flip(false, true);
            this.onLine = new TextureRegion(this.buffer.getColorBufferTexture(), 0, 16, width, 13);
            this.onLine.flip(false, true);
        }
    }

    private float drawSegment(Batch batch, Drawable start, Drawable end, float offsetX, float offsetY, float width, float height) {
        start.draw(batch, offsetX, offsetY, width, height);
        float offsetX2 = offsetX + width;
        if (end != null) {
            end.draw(batch, offsetX2, offsetY + ((height - 2.0f) / 2.0f), 10.0f, 2.0f);
            return offsetX2 + 10.0f;
        }
        return offsetX2;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    protected void setParent(Group parent) {
        super.setParent(parent);
        if (parent == null) {
            dispose();
        }
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    protected void setStage(Stage stage) {
        super.setStage(stage);
        if (stage == null) {
            dispose();
        }
    }

    public void setIncomeRPM(int incomeRPM) {
        this.incomeRPM = incomeRPM;
        layoutAnchors();
    }

    public int getIncomeRPM() {
        return this.incomeRPM;
    }

    public float getIncomeAnchor() {
        return getAnchor(this.incomeRPM);
    }

    public float getOutcomeAnchor() {
        return getAnchor(this.outcomeRPM);
    }

    public void setOutcomeRPM(int outcomeRPM) {
        this.outcomeRPM = outcomeRPM;
        layoutAnchors();
        if (outcomeRPM > this.incomeRPM) {
            cutLineByRPM(this.incomeRPM, outcomeRPM, true);
        } else {
            cutLineByRPM(outcomeRPM, this.incomeRPM, false);
        }
    }

    public int getOutcomeRPM() {
        return this.outcomeRPM;
    }

    public void setCurrentRpm(int rpm) {
        this.rpm = rpm;
        boolean current = rpm > 0 && this.outcomeRPM == 0;
        this.frontLine.setVisible(this.frontLine.isVisible() || current);
        this.indicator.setVisible(current);
        this.foreground.setVisible(current);
        if (current) {
            if (rpm > this.incomeRPM) {
                cutLineByRPM(this.incomeRPM, rpm, true);
            } else {
                cutLineByRPM(rpm, this.incomeRPM, false);
            }
        }
    }

    public int getGear() {
        return this.gear;
    }

    private float getAnchor(int rpm) {
        if (this.obd2 == null || rpm == 0) {
            return 0.0f;
        }
        int extra = zoneNumber(rpm);
        return this.root.getCell(this.gearLabel).getMaxWidth() + (rpm * this.pxPerRPM) + ((int) (extra * 10.0f));
    }

    public Vector2 getIncomeAnchorConnection() {
        Vector2 pos = new Vector2(this.incomeAnchor.getX() + (this.incomeAnchor.getWidth() / 2.0f), this.incomeAnchor.getY() + this.incomeAnchor.getHeight());
        localToParentCoordinates(pos);
        return pos;
    }

    public Vector2 getOutcomeAnchorConnection() {
        Vector2 pos = new Vector2(this.outcomeAnchor.getX() + (this.outcomeAnchor.getWidth() / 2.0f), this.outcomeAnchor.getY());
        localToParentCoordinates(pos);
        return pos;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            updateEnabledState(enabled);
        }
        this.enabled = enabled;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.buffer != null) {
            if (getStage() instanceof SRStageBase) {
                ((SRStageBase) getStage()).disposeFrameBuffer(this.buffer);
            } else {
                this.buffer.dispose();
            }
        }
        this.buffer = null;
    }

    private void updateEnabledState(boolean enabled) {
        this.frontLine.setVisible(enabled);
        if (!enabled) {
            showConnection(false, false);
            this.frontLine.setWidth(0.0f);
            this.frontLine.setX(0.0f);
            this.outcomeRPM = 0;
            this.incomeRPM = 0;
        }
        if (this.activeLine != null && this.inactiveLine != null) {
            this.backLine.setDrawable(new TextureRegionDrawable(enabled ? this.activeLine : this.inactiveLine));
        }
    }

    private void initLineStyles(TextureAtlas atlas) {
        this.greyStyle = new SegmentLineStyle();
        this.greyStyle.on = new NinePatchDrawable(atlas.createPatch("gsw_blue_sector_on"));
        this.greyStyle.off = new NinePatchDrawable(atlas.createPatch("gsw_blue_sector_off"));
        this.greyStyle.inactive = new NinePatchDrawable(atlas.createPatch("gsw_blue_sector_inactive"));
        this.greyStyle.endOn = new TextureRegionDrawable(atlas.findRegion("gsw_sector_line_blue_on"));
        this.greyStyle.endOff = new TextureRegionDrawable(atlas.findRegion("gsw_sector_line_blue_off"));
        this.greyStyle.endInactive = new TextureRegionDrawable(atlas.findRegion("gsw_sector_line_blue_inactive"));
        this.yellowStyle = new SegmentLineStyle();
        this.yellowStyle.on = new NinePatchDrawable(atlas.createPatch("gsw_yellow_sector_on"));
        this.yellowStyle.off = new NinePatchDrawable(atlas.createPatch("gsw_yellow_sector_off"));
        this.yellowStyle.inactive = new NinePatchDrawable(atlas.createPatch("gsw_yellow_sector_inactive"));
        this.yellowStyle.endOn = new TextureRegionDrawable(atlas.findRegion("gsw_sector_line_yellow_on"));
        this.yellowStyle.endOff = new TextureRegionDrawable(atlas.findRegion("gsw_sector_line_yellow_off"));
        this.yellowStyle.endInactive = new TextureRegionDrawable(atlas.findRegion("gsw_sector_line_yellow_inactive"));
        this.greenStyle = new SegmentLineStyle();
        this.greenStyle.on = new NinePatchDrawable(atlas.createPatch("gsw_green_sector_on"));
        this.greenStyle.off = new NinePatchDrawable(atlas.createPatch("gsw_green_sector_off"));
        this.greenStyle.inactive = new NinePatchDrawable(atlas.createPatch("gsw_green_sector_inactive"));
        this.greenStyle.endOn = new TextureRegionDrawable(atlas.findRegion("gsw_sector_line_green_on"));
        this.greenStyle.endOff = new TextureRegionDrawable(atlas.findRegion("gsw_sector_line_green_off"));
        this.greenStyle.endInactive = new TextureRegionDrawable(atlas.findRegion("gsw_sector_line_green_inactive"));
        this.redStyle = new SegmentLineStyle();
        this.redStyle.on = new NinePatchDrawable(atlas.createPatch("gsw_red_sector_on"));
        this.redStyle.off = new NinePatchDrawable(atlas.createPatch("gsw_red_sector_off"));
        this.redStyle.inactive = new NinePatchDrawable(atlas.createPatch("gsw_red_sector_inactive"));
    }

    private void initAnchorStyles(TextureAtlas atlas) {
        this.incomeAnchorStyle = new AnchorStyle();
        this.incomeAnchorStyle.grey = new TextureRegionDrawable(atlas.findRegion("gsw_point_dot_blue"));
        this.incomeAnchorStyle.yellow = new TextureRegionDrawable(atlas.findRegion("gsw_point_dot_orange"));
        this.incomeAnchorStyle.green = new TextureRegionDrawable(atlas.findRegion("gsw_point_dot_green"));
        this.incomeAnchorStyle.red = new TextureRegionDrawable(atlas.findRegion("gsw_point_dot_red"));
        this.outcomeAnchorStyle = new AnchorStyle();
        this.outcomeAnchorStyle.grey = new TextureRegionDrawable(atlas.findRegion("gsw_point_square_blue"));
        this.outcomeAnchorStyle.yellow = new TextureRegionDrawable(atlas.findRegion("gsw_point_square_orange"));
        this.outcomeAnchorStyle.green = new TextureRegionDrawable(atlas.findRegion("gsw_point_square_green"));
        this.outcomeAnchorStyle.red = new TextureRegionDrawable(atlas.findRegion("gsw_point_square_red"));
    }

    private static class SegmentLineStyle {
        Drawable endInactive;
        Drawable endOff;
        Drawable endOn;
        Drawable inactive;
        Drawable off;
        Drawable on;

        private SegmentLineStyle() {
        }
    }

    private static class AnchorStyle {
        Drawable green;
        Drawable grey;
        Drawable red;
        Drawable yellow;

        private AnchorStyle() {
        }
    }
}

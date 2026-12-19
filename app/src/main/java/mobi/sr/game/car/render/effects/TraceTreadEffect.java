package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.SRGame;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.ground.physics.PointFloatArray;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.Ground;
import mobi.sr.game.ui.viewer.base.OnLineVerticies;
import mobi.sr.game.ui.viewer.base.WorldViewer;

/* JADX INFO: loaded from: classes3.dex */
public class TraceTreadEffect extends EffectRenderBase {
    private static final float PPM = 350.0f;
    private static final int STATE_END = 2;
    private static final int STATE_IN_PROC = 1;
    private CarEntity entity;
    private final boolean front;
    private boolean generated;
    private static float leftHeight;
    private static float leftWidth;
    private static float middleHeight;
    private static TextureRegion regionLeft;
    private static TextureRegion regionMiddle;
    private static TextureRegion regionRight;
    private static float rightHeight;
    private static float rightWidth;
    private OnLineVerticies verticiesLeft1;
    private OnLineVerticies verticiesLeft2;
    private OnLineVerticies verticiesMiddle1;
    private OnLineVerticies verticiesMiddle2;
    private OnLineVerticies verticiesRight1;
    private OnLineVerticies verticiesRight2;
    private WorldViewer viewer;
    private static boolean inited = false;
    private int state = 1;
    private float startX = computeWheelX();
    private float endX = this.startX;

    public TraceTreadEffect(CarEntity parent, boolean front) {
        this.front = front;
        this.entity = parent;
        if (!inited) {
            inited = true;
            TextureAtlas atlas = SRGame.getInstance().getAtlasEffects();
            regionLeft = atlas.findRegion("trace_tread_left");
            regionMiddle = atlas.findRegion("trace_tread_middle");
            regionRight = atlas.findRegion("trace_tread_right");
            leftWidth = regionLeft.getRegionWidth() / PPM;
            leftHeight = regionLeft.getRegionHeight() / PPM;
            middleHeight = regionMiddle.getRegionHeight() / PPM;
            rightWidth = regionRight.getRegionWidth() / PPM;
            rightHeight = regionRight.getRegionHeight() / PPM;
        }
        this.generated = false;
        this.verticiesLeft1 = null;
        this.verticiesLeft2 = null;
        this.verticiesMiddle1 = null;
        this.verticiesMiddle2 = null;
        this.verticiesRight1 = null;
        this.verticiesRight2 = null;
    }

    public static void clearSprite() {
        inited = false;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean update(float delta) {
        if (this.state == 1) {
            this.endX = computeWheelX();
            return true;
        }
        float mx = Math.max(this.startX, this.endX);
        return !(mx <= this.viewer.getWorldCamera().getWorldX() - this.viewer.getWorldCamera().getWorldWidth());
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void draw(PolygonBatch batch) {
        if (this.startX != this.endX) {
            float cl = this.viewer.getWorldCamera().getWorldX() - (this.viewer.getWorldCamera().getWorldWidth() * 0.5f);
            float cr = this.viewer.getWorldCamera().getWorldRight();
            float sx = this.startX;
            float ex = this.endX;
            float x1 = Math.min(sx, ex);
            float x2 = Math.max(sx, ex);
            if (!(x2 <= cl) && !(x1 >= cr)) {
                float direction = Math.signum(ex - sx);
                float py = this.entity.getZ();
                float pscale = 1.0f / this.entity.getScale();
                PointFloatArray polyline = this.entity.getViewer().getGround().getPolyline();
                float lw = leftWidth * pscale;
                float lh = leftHeight * pscale;
                float mh = middleHeight * pscale;
                float rw = rightWidth * pscale;
                float rh = rightHeight * pscale;
                if (direction > 0.0f) {
                    if (sx < cl - 0.2f) {
                        sx = cl - 0.2f;
                    }
                    if (ex > 0.2f + cr) {
                        ex = cr + 0.2f;
                    }
                } else {
                    if (sx > 0.2f + cr) {
                        sx = cr + 0.2f;
                    }
                    if (ex < cl - 0.2f) {
                        ex = cl - 0.2f;
                    }
                }
                float len = Math.abs(ex - sx);
                float offsetX = (this.front ? -0.1f : 0.18f) * pscale;
                float offsetY = 0.15f * pscale;
                float scale = 0.85f * pscale;
                if (this.state == 1) {
                    if (direction > 0.0f) {
                        Ground.drawOnLine(batch, polyline, regionLeft, sx, py, lw, lh);
                        Ground.drawOnLine(batch, polyline, regionLeft, sx + offsetX, py + offsetY, lw * scale, lh * scale);
                        if (len > lw) {
                            Ground.drawOnLine(batch, polyline, regionMiddle, sx + lw, py, len - lw, mh);
                            Ground.drawOnLine(batch, polyline, regionMiddle, (lw * scale) + sx + offsetX, py + offsetY, len - (lw * scale), mh * scale);
                            return;
                        }
                        return;
                    }
                    Ground.drawOnLine(batch, polyline, regionRight, sx - rw, py, rw, rh);
                    Ground.drawOnLine(batch, polyline, regionRight, (sx - (rw * scale)) + offsetX, py + offsetY, rw * scale, rh * scale);
                    if (len > rw) {
                        Ground.drawOnLine(batch, polyline, regionMiddle, sx - len, py, len - rw, mh);
                        Ground.drawOnLine(batch, polyline, regionMiddle, (sx - len) + offsetX, py + offsetY, len - (rw * scale), mh * scale);
                        return;
                    }
                    return;
                }
                if (!this.generated) {
                    this.generated = true;
                    if (direction > 0.0f) {
                        this.verticiesLeft1 = OnLineVerticies.generateOnLine(polyline, regionLeft, sx, py, lw, lh);
                        this.verticiesLeft2 = OnLineVerticies.generateOnLine(polyline, regionLeft, sx + offsetX, py + offsetY, lw * scale, lh * scale);
                        if (len > lw + rw) {
                            this.verticiesMiddle1 = OnLineVerticies.generateOnLine(polyline, regionMiddle, sx + lw, py, (len - lw) - rw, mh);
                            this.verticiesMiddle2 = OnLineVerticies.generateOnLine(polyline, regionMiddle, (lw * scale) + sx + offsetX, py + offsetY, (len - (lw * scale)) - (rw * scale), mh * scale);
                            this.verticiesRight1 = OnLineVerticies.generateOnLine(polyline, regionRight, (sx + len) - rw, py, rw, rh);
                            this.verticiesRight2 = OnLineVerticies.generateOnLine(polyline, regionRight, ((sx + len) - (rw * scale)) + offsetX, py + offsetY, rw * scale, rh * scale);
                        } else {
                            this.verticiesRight1 = OnLineVerticies.generateOnLine(polyline, regionRight, sx + lw, py, rw, rh);
                            this.verticiesRight2 = OnLineVerticies.generateOnLine(polyline, regionRight, (lw * scale) + sx + offsetX, py + offsetY, rw * scale, rh * scale);
                        }
                    } else {
                        this.verticiesRight1 = OnLineVerticies.generateOnLine(polyline, regionRight, sx - rw, py, rw, rh);
                        this.verticiesRight2 = OnLineVerticies.generateOnLine(polyline, regionRight, (sx - (rw * scale)) + offsetX, py + offsetY, rw * scale, rh * scale);
                        if (len > rw + lw) {
                            this.verticiesMiddle1 = OnLineVerticies.generateOnLine(polyline, regionMiddle, (sx - len) + lw, py, (len - rw) - lw, mh);
                            this.verticiesMiddle2 = OnLineVerticies.generateOnLine(polyline, regionMiddle, (sx - len) + (lw * scale) + offsetX, py + offsetY, (len - (rw * scale)) - (lw * scale), mh * scale);
                            this.verticiesLeft1 = OnLineVerticies.generateOnLine(polyline, regionLeft, sx - len, py, lw, lh);
                            this.verticiesLeft2 = OnLineVerticies.generateOnLine(polyline, regionLeft, (sx - len) + offsetX, py + offsetY, lw * scale, lh * scale);
                        } else {
                            this.verticiesLeft1 = OnLineVerticies.generateOnLine(polyline, regionLeft, (sx - rw) - lw, py, lw, lh);
                            this.verticiesLeft2 = OnLineVerticies.generateOnLine(polyline, regionLeft, ((sx - (rw * scale)) - (lw * scale)) + offsetX, py + offsetY, lw * scale, lh * scale);
                        }
                    }
                }
                if (this.verticiesLeft1 != null) {
                    this.verticiesLeft1.draw(batch);
                }
                if (this.verticiesLeft2 != null) {
                    this.verticiesLeft2.draw(batch);
                }
                if (this.verticiesMiddle1 != null) {
                    this.verticiesMiddle1.draw(batch);
                }
                if (this.verticiesMiddle2 != null) {
                    this.verticiesMiddle2.draw(batch);
                }
                if (this.verticiesRight1 != null) {
                    this.verticiesRight1.draw(batch);
                }
                if (this.verticiesRight2 != null) {
                    this.verticiesRight2.draw(batch);
                }
            }
        }
    }

    private float computeWheelX() {
        float wheelX = this.front ? this.entity.getCarData().getFrontWheelBodyPosition().x : this.entity.getCarData().getRearWheelBodyPosition().x;
        Vector2 origin = this.entity.getScaleOrigin();
        float scale = 1.0f / this.entity.getScale();
        return origin.x + ((wheelX - origin.x) * scale);
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void handleCarEvent(WorldCarEvent event) {
        if (this.state != 2 && event.getEventType() == CarDataContainer.WorldEventProto.WorldEventType.TRACE_TREAD_END) {
            if ((event.getValue() > 0.0f) == this.front) {
                this.state = 2;
            }
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void setViewer(WorldViewer viewer) {
        this.viewer = viewer;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase, com.badlogic.gdx.utils.Pool.Poolable
    public void reset() {
        super.reset();
        this.generated = false;
        this.verticiesLeft1 = null;
        this.verticiesLeft2 = null;
        this.verticiesMiddle1 = null;
        this.verticiesMiddle2 = null;
        this.verticiesRight1 = null;
        this.verticiesRight2 = null;
    }
}

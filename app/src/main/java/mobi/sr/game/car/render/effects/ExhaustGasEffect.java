package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.render.CarRender;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.graphics.SpriteAnimation;

/* JADX INFO: loaded from: classes3.dex */
public class ExhaustGasEffect extends EffectRenderBase {
    public static final int ANIM_CUTOFF = 4;
    public static final int ANIM_CUTOFF_WAIT = 5;
    public static final int ANIM_END = 3;
    public static final int ANIM_MIDDLE = 2;
    public static final int ANIM_NONE = 0;
    public static final int ANIM_START = 1;
    public static final float HEIGHT = 1.0f;
    public static final int STATE_TURN_OFF = 0;
    public static final int STATE_TURN_ON = 1;
    public static final float WIDTH = 1.0f;
    private int anim;
    private SpriteAnimation animEnd;
    private SpriteAnimation animMiddle;
    private SpriteAnimation animStart;
    private final SpriteAnimation[][] animsCutoff;
    private Sprite frame;
    private boolean nextCutOff;
    private CarRender parent;
    private int phase;
    private int state;
    private float time;
    private int type;
    private final Vector2 tmp = new Vector2();

    public ExhaustGasEffect() {
        TextureAtlas atlas = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Effects.pack");
        this.animStart = new SpriteAnimation(0.05f, atlas.createSprites("exhaust_gas_start"));
        this.animMiddle = new SpriteAnimation(0.05f, atlas.createSprites("exhaust_gas_middle"));
        this.animEnd = new SpriteAnimation(0.05f, atlas.createSprites("exhaust_gas_end"));
        this.time = 0.0f;
        this.state = 0;
        this.anim = 0;
        this.frame = null;
        this.animsCutoff = new SpriteAnimation[][]{new SpriteAnimation[]{createCutoffAnim(atlas, 1, 1), createCutoffAnim(atlas, 1, 2), createCutoffAnim(atlas, 1, 3)}, new SpriteAnimation[]{createCutoffAnim(atlas, 2, 1), createCutoffAnim(atlas, 2, 2), createCutoffAnim(atlas, 2, 3), createCutoffAnim(atlas, 2, 4)}};
        this.type = 1;
        this.phase = 0;
        this.nextCutOff = false;
    }

    private static SpriteAnimation createCutoffAnim(TextureAtlas atlas, int type, int phase) {
        return new SpriteAnimation(0.05f, atlas.createSprites(String.format("cutoff_type_%d_phase_%d", Integer.valueOf(type), Integer.valueOf(phase))));
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean update(float delta) {
        Sprite sprite = null;
        if (this.state == 0) {
            if (this.anim != 0) {
                if (this.anim == 1) {
                    this.time += delta;
                    sprite = this.animStart.getKeyFrame(this.time);
                    if (this.animStart.isAnimationFinished(this.time)) {
                        this.time = 0.0f;
                        this.anim = 3;
                    }
                } else if (this.anim == 2) {
                    this.time = 0.0f;
                    this.anim = 3;
                } else if (this.anim == 3) {
                    this.time += delta;
                    sprite = this.animEnd.getKeyFrame(this.time);
                    if (this.animEnd.isAnimationFinished(this.time)) {
                        this.time = 0.0f;
                        this.anim = 0;
                    }
                } else if (this.anim == 4) {
                    this.time += delta;
                    SpriteAnimation animation = this.animsCutoff[this.type][this.phase];
                    sprite = animation.getKeyFrame(this.time);
                    if (animation.isAnimationFinished(this.time)) {
                        this.time = 0.0f;
                        this.anim = 0;
                    }
                } else if (this.anim == 5) {
                    this.time = 0.0f;
                    this.anim = 0;
                }
            }
        } else if (this.state == 1) {
            if (this.anim == 0 || this.anim == 1) {
                this.anim = 1;
                this.time += delta;
                sprite = this.animStart.getKeyFrame(this.time);
                if (this.animStart.isAnimationFinished(this.time)) {
                    this.time = 0.0f;
                    this.anim = 2;
                }
            } else if (this.anim == 2) {
                this.time += MathUtils.lerp(1.0f, 4.0f, 0.0f) * delta;
                sprite = this.animMiddle.getKeyFrame(this.time, true);
            } else if (this.anim == 3) {
                this.time = 0.0f;
                this.anim = 2;
            } else if (this.anim == 4) {
                this.time += delta;
                SpriteAnimation animation2 = this.animsCutoff[this.type][this.phase];
                sprite = animation2.getKeyFrame(this.time);
                if (animation2.isAnimationFinished(this.time)) {
                    this.time = 0.0f;
                    this.anim = 5;
                }
            } else if (this.anim == 5) {
                this.time += delta;
                if (this.time >= 0.05f) {
                    if (this.nextCutOff) {
                        this.nextCutOff = false;
                        this.time = 0.0f;
                        this.phase = MathUtils.random(this.animsCutoff[this.type].length - 1);
                        this.anim = 4;
                    } else {
                        this.time = 0.0f;
                        this.anim = 1;
                    }
                }
            }
        }
        this.frame = sprite;
        return true;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void draw(PolygonBatch batch) {
        if (this.frame != null && this.anim == 4) {
            float rotation = this.parent.getRotation();
            this.tmp.x = this.parent.getMufflerX();
            this.tmp.y = this.parent.getMufflerY();
            this.tmp.rotate(rotation);
            float x = this.parent.getX() + this.tmp.x;
            float y = this.parent.getY() + this.tmp.y;
            this.frame.setPosition(x - 1.0f, y - 0.5f);
            this.frame.setSize(1.0f, 1.0f);
            this.frame.setOrigin(1.0f, 0.5f);
            this.frame.setRotation(rotation);
            this.frame.draw(batch);
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void handleCarEvent(WorldCarEvent event) {
        if (event.getPid() != null && !event.getPid().isEmpty() && this.parent.getEntity() != null && this.parent.getEntity().isCreated()) {
            boolean forCar = event.getPid().equals(this.parent.getEntity().getPid()) || event.getCarId() == this.parent.getEntity().getUserCar().getId();
            if (forCar) {
                switch (event.getEventType()) {
                    case ENGINE_START:
                        this.state = 1;
                        break;
                    case ENGINE_STOP:
                        this.state = 0;
                        break;
                    case ANTILAG:
                        if (this.anim == 4 || this.anim == 5) {
                            this.nextCutOff = true;
                        } else {
                            this.time = 0.0f;
                            this.anim = 4;
                            this.phase = MathUtils.random(this.animsCutoff[this.type].length - 1);
                            this.nextCutOff = false;
                        }
                        break;
                }
            }
        }
    }

    public void setCarRender(CarRender parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void setOver() {
        super.setOver();
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
    }
}

package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.effects.IEffect;

/* JADX INFO: loaded from: classes3.dex */
public class PointSmokeEffect extends EffectRenderBase {
    private IEffect pointSmoke;
    private float size;
    private static Sprite SPRITE = null;

    public PointSmokeEffect() {
        if (SPRITE == null) {
            TextureAtlas atlas = SRGame.getInstance().getAtlasEffects();
            SPRITE = atlas.createSprite("wheel_smoke_gray1");
        }
        this.pointSmoke = null;
        this.size = 0.0f;
    }

    public static void clearSprite() {
        SPRITE = null;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean update(float delta) {
        this.size = this.pointSmoke.getSize();
        if (getPhysics().getPosition().x + (this.size * 0.5f) < this.viewer.getWorldCamera().getWorldX()) {
            this.pointSmoke.setOver();
            return true;
        }
        return true;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void draw(PolygonBatch batch) {
        if (!isOver()) {
            float x1 = this.viewer.getWorldCamera().getWorldX();
            float ex1 = getPhysics().getPosition().x + (this.size * 0.5f);
            if (!(ex1 < x1)) {
                float x2 = this.viewer.getWorldCamera().getWorldRight();
                float ex2 = getPhysics().getPosition().x - (this.size * 0.5f);
                if (!(ex2 > x2)) {
                    SPRITE.setOrigin(this.size * 0.5f, this.size * 0.5f);
                    SPRITE.setSize(this.size, this.size);
                    SPRITE.setPosition(getPhysics().getPosition().x - (this.size * 0.5f), getPhysics().getPosition().y - (this.size * 0.5f));
                    SPRITE.setRotation(57.295776f * this.pointSmoke.getRotation());
                    SPRITE.setColor(GLUtils.getAlphaColor(this.pointSmoke.getDensity()));
                    SPRITE.draw(batch);
                }
            }
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void setPhysics(IEffect physics) {
        super.setPhysics(physics);
        if (physics != null) {
            this.pointSmoke = physics;
        } else {
            this.pointSmoke = null;
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean isOver() {
        return getPhysics() == null || getPhysics().isOver();
    }
}

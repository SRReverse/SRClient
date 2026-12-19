package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class WheelDustEffect extends EffectRenderBase {
    private static Sprite SPRITE;
    private float size;

    public WheelDustEffect() {
        if (SPRITE == null) {
            TextureAtlas atlas = SRGame.getInstance().getAtlasEffects();
            SPRITE = atlas.createSprite("wheel_smoke_brown1");
        }
        this.size = 0.0f;
    }

    public static void clearSprite() {
        SPRITE = null;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean update(float delta) {
        if (isOver()) {
            return false;
        }
        this.size = getPhysics().getSize();
        if (getPhysics().getPosition().x + 10.0f < this.viewer.getWorldCamera().getWorldX()) {
            getPhysics().setOver();
        }
        return true;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void draw(PolygonBatch batch) {
        if (!isOver()) {
            float x2 = this.viewer.getWorldCamera().getWorldRight();
            float ex2 = getPhysics().getPosition().x + this.size;
            if (!(ex2 > x2)) {
                SPRITE.setOrigin(this.size * 0.5f, this.size * 0.5f);
                SPRITE.setSize(this.size, this.size);
                SPRITE.setPosition(getPhysics().getPosition().x - (this.size * 0.5f), getPhysics().getPosition().y - (this.size * 0.5f));
                SPRITE.setRotation(57.295776f * getPhysics().getRotation());
                SPRITE.setColor(GLUtils.getAlphaColor(getPhysics().getDensity()));
                SPRITE.draw(batch);
            }
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean isOver() {
        return getPhysics() == null || getPhysics().isOver();
    }
}

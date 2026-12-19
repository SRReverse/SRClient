package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.effects.IEffect;

/* JADX INFO: loaded from: classes3.dex */
public class WheelDirtEffect extends EffectRenderBase {
    private static Sprite SPRITE;
    private static Sprite SPRITE2;
    private IEffect wheelDirt;

    public WheelDirtEffect() {
        if (SPRITE == null) {
            TextureAtlas atlas = SRGame.getInstance().getAtlasEffects();
            SPRITE = atlas.createSprite("dirt");
        }
        if (SPRITE2 == null) {
            TextureAtlas atlas2 = SRGame.getInstance().getAtlasEffects();
            SPRITE2 = atlas2.createSprite("dirt");
        }
    }

    public static void clearSprite() {
        SPRITE = null;
        SPRITE2 = null;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean update(float delta) {
        return !this.wheelDirt.isOver();
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void draw(PolygonBatch batch) {
        if (!isOver()) {
            Vector2 position = this.wheelDirt.getPosition();
            float alpha = MathUtils.clamp(1.0f - (this.wheelDirt.getTime() / this.wheelDirt.getTimeLife()), 0.0f, 1.0f);
            SPRITE.setOrigin(this.wheelDirt.getSize(), this.wheelDirt.getSize());
            SPRITE.setSize(this.wheelDirt.getSize() * 2.0f, this.wheelDirt.getSize() * 2.0f);
            SPRITE.setPosition(position.x - SPRITE.getOriginX(), position.y - SPRITE.getOriginY());
            SPRITE.rotate(this.wheelDirt.getRotation());
            SPRITE.setColor(GLUtils.getAlphaColor(alpha));
            SPRITE.draw(batch);
            SPRITE2.setOrigin(this.wheelDirt.getSize(), this.wheelDirt.getSize());
            SPRITE2.setSize(this.wheelDirt.getSize() * 2.0f, this.wheelDirt.getSize() * 2.0f);
            SPRITE2.setPosition(position.x - SPRITE2.getOriginX(), position.y - SPRITE2.getOriginY());
            SPRITE2.rotate(this.wheelDirt.getRotation() * 0.1f);
            SPRITE2.setColor(GLUtils.getAlphaColor(alpha));
            SPRITE2.draw(batch);
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void setPhysics(IEffect physics) {
        super.setPhysics(physics);
        if (physics != null) {
            this.wheelDirt = physics;
        } else {
            this.wheelDirt = null;
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean isOver() {
        return getPhysics() == null || getPhysics().isOver();
    }
}

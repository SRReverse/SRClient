package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class WheelSmokeEffect extends EffectRenderBase {
    private static Sprite SPRITE;
    private Color color;
    private float size;

    public WheelSmokeEffect() {
        if (SPRITE == null) {
            TextureAtlas atlas = SRGame.getInstance().getAtlasEffects();
            SPRITE = atlas.createSprite("wheel_smoke2");
        }
        this.size = 0.0f;
        this.color = new Color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void clearSprite() {
        SPRITE = null;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean update(float delta) {
        if (isOver()) {
            return false;
        }
        this.color = new Color(getPhysics().getSmokeColor());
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
                if (getPhysics().getTemperature() > 0.7f) {
                    float temperature = 1.0f - getPhysics().getTemperature();
                    this.color.set(temperature, temperature, temperature, getPhysics().getDensity());
                    SPRITE.setColor(this.color);
                } else {
                    this.color.a = getPhysics().getDensity();
                    SPRITE.setColor(this.color);
                }
                SPRITE.setOrigin(this.size * 0.5f, this.size * 0.5f);
                SPRITE.setSize(this.size, this.size);
                SPRITE.setPosition(getPhysics().getPosition().x - (this.size * 0.5f), getPhysics().getPosition().y - (this.size * 0.5f));
                SPRITE.setRotation(57.295776f * getPhysics().getRotation());
                SPRITE.draw(batch);
            }
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean isOver() {
        return getPhysics() == null || getPhysics().isOver();
    }
}

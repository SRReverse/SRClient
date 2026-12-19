package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class EngineSmokeEffect extends EffectRenderBase {
    private float size;
    private static Sprite SPRITE = null;
    private boolean isTop = false;

    public EngineSmokeEffect() {
        if (SPRITE == null) {
            TextureAtlas atlas = SRGame.getInstance().getAtlasEffects();
            SPRITE = atlas.createSprite("wheel_smoke_gray1");
            SPRITE.setColor(Color.BLACK);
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
        this.isTop = getPhysics().isTop();
        this.size = getPhysics().getSize();
        if (getPhysics().getPosition().x + (this.size * 0.5f) < this.viewer.getWorldCamera().getWorldX()) {
            getPhysics().setOver();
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
                    SPRITE.setRotation(57.295776f * getPhysics().getRotation());
                    SPRITE.setColor(GLUtils.getAlphaColor(getPhysics().getDensity()));
                    SPRITE.draw(batch);
                }
            }
        }
    }

    public boolean isTop() {
        return this.isTop;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean isOver() {
        return getPhysics() == null || getPhysics().isOver();
    }
}

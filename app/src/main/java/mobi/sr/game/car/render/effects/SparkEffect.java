package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.effects.IEffect;

/* JADX INFO: loaded from: classes3.dex */
public class SparkEffect extends EffectRenderBase {
    private static Array<Sprite> SPRITES;
    private Vector2 position;
    private IEffect spark;
    private float height = 0.3f;
    private float width = this.height * 3.56f;

    public SparkEffect() {
        if (SPRITES == null) {
            TextureAtlas atlas = SRGame.getInstance().getAtlasEffects();
            SPRITES = atlas.createSprites("sparks");
            for (Sprite sprite : SPRITES) {
                sprite.setSize(this.width, this.height);
            }
        }
        this.spark = null;
        this.position = null;
    }

    public static void clearSprite() {
        if (SPRITES != null) {
            SPRITES.clear();
            SPRITES = null;
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean update(float delta) {
        if (this.position.x < this.viewer.getWorldCamera().getWorldX()) {
            this.spark.setOver();
            return true;
        }
        return true;
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void draw(PolygonBatch batch) {
        if (!isOver()) {
            int index = (int) (Math.random() * ((double) SPRITES.size));
            Sprite sprite = SPRITES.get(index);
            sprite.setRotation(this.spark.getRotation());
            sprite.setAlpha((float) Math.random());
            sprite.setPosition(this.position.x - sprite.getWidth(), this.position.y);
            sprite.draw(batch);
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public void setPhysics(IEffect physics) {
        super.setPhysics(physics);
        if (physics != null) {
            this.spark = physics;
            this.position = physics.getPosition();
        } else {
            this.spark = null;
            this.position = null;
        }
    }

    @Override // mobi.sr.game.car.render.effects.EffectRenderBase
    public boolean isOver() {
        return getPhysics() == null || getPhysics().isOver();
    }
}

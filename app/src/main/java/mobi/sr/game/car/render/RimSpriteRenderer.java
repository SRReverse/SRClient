package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.car.physics.CarData;
import mobi.sr.game.car.physics.CarStaticData;

/* JADX INFO: loaded from: classes3.dex */
public class RimSpriteRenderer implements CarPart, Disposable {
    private CarStaticData.WheelStaticData wheel;
    private RimRendererData rendererData = new RimRendererData();
    private RimSpriteFactory spriteFactory = new RimSpriteFactory();

    public RimSpriteRenderer(PolygonBatch batch, CarStaticData.WheelStaticData wheel, boolean rimInstalled, boolean front, boolean painted, Color color) {
        this.wheel = wheel;
        if (rimInstalled) {
            this.spriteFactory.createSprites(batch, wheel, front, painted, color);
        }
    }

    @Override // mobi.sr.game.car.render.CarPart
    public void draw(PolygonBatch batch) {
        Sprite rimSprite;
        Vector2 position = this.rendererData.position;
        if (this.rendererData.isTiresDestroyed) {
            rimSprite = this.spriteFactory.getCompiledRimNoTires();
        } else {
            rimSprite = this.spriteFactory.getCompiledRim();
        }
        if (rimSprite != null) {
            float radius = this.wheel.totalWheelRadius;
            rimSprite.setPosition(position.x - radius, position.y - radius);
            rimSprite.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            rimSprite.draw(batch);
        }
    }

    public void fillRendererData(CarData data, boolean front) {
        if (front) {
            this.rendererData.position = data.getFrontWheelBodyPosition();
            this.rendererData.isTiresDestroyed = data.isFrontWheelTiresDestroyed();
            return;
        }
        this.rendererData.position = data.getRearWheelBodyPosition();
        this.rendererData.isTiresDestroyed = data.isRearWheelTiresDestroyed();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.spriteFactory != null) {
            this.spriteFactory.dispose();
            this.spriteFactory = null;
        }
    }

    public static class RimRendererData {
        public Vector2 position = new Vector2();
        public boolean isTiresDestroyed = false;
    }
}

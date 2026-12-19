package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.car.physics.CarData;
import mobi.sr.game.car.physics.CarStaticData;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class WheelSpriteRenderer implements CarPart, Disposable {
    private CarStaticData.WheelStaticData wheelStatic;
    private WheelRendererData rendererData = new WheelRendererData();
    private WheelSpriteFactory spriteFactory = new WheelSpriteFactory();

    public WheelSpriteRenderer(PolygonBatch batch, CarStaticData.WheelStaticData wheel, String diskImage, String tiresImage, boolean painted, Color color) {
        this.wheelStatic = wheel;
        this.spriteFactory.createSprites(batch, wheel, diskImage, tiresImage, painted, color);
    }

    @Override // mobi.sr.game.car.render.CarPart
    public void draw(PolygonBatch batch) {
        Vector2 position = this.rendererData.position;
        float rotation = 57.295776f * this.rendererData.rotation;
        float radius = this.wheelStatic.totalWheelRadius;
        if (this.rendererData.isTiresDestroyed) {
            Sprite wheelSprite = this.spriteFactory.getCompiledNoTiresWheel();
            if (wheelSprite != null) {
                float diskRadius = this.wheelStatic.diskSize;
                wheelSprite.setPosition(position.x - diskRadius, position.y - diskRadius);
                wheelSprite.setRotation(rotation);
                wheelSprite.setColor(1.0f, 1.0f, 1.0f, 1.0f);
                wheelSprite.draw(batch);
                return;
            }
            return;
        }
        Sprite wheelSprite2 = this.spriteFactory.getCompiledWheel();
        Sprite wheelSpriteBlur = this.spriteFactory.getCompiledBlurWheel();
        Sprite smokeSprite = this.spriteFactory.getSpriteTiresSmoke();
        if (this.rendererData.diskAlpha > 0.0f && wheelSprite2 != null) {
            wheelSprite2.setPosition(position.x - radius, position.y - radius);
            wheelSprite2.setRotation(rotation);
            wheelSprite2.setColor(1.0f, 1.0f, 1.0f, this.rendererData.diskAlpha);
            wheelSprite2.draw(batch);
        }
        if (this.rendererData.blurAlpha > 0.0f && wheelSpriteBlur != null) {
            wheelSpriteBlur.setPosition(position.x - radius, position.y - radius);
            wheelSpriteBlur.setRotation(rotation);
            wheelSpriteBlur.setColor(1.0f, 1.0f, 1.0f, this.rendererData.blurAlpha);
            wheelSpriteBlur.draw(batch);
        }
        boolean isSmoke = this.rendererData.smokeAlpha > 0.0f;
        if (smokeSprite != null && isSmoke) {
            smokeSprite.setPosition(position.x - radius, position.y - radius);
            smokeSprite.rotate(this.rendererData.angularVelocity * 57.295776f);
            smokeSprite.setColor(1.0f, 1.0f, 1.0f, this.rendererData.smokeAlpha);
            smokeSprite.draw(batch);
        }
    }

    public void drawBack(Batch batch, float offsetX, float offsetY, float carRotation) {
        if (!this.rendererData.isTiresDestroyed) {
            float rotation = 57.295776f * this.rendererData.rotation;
            Vector2 position = this.rendererData.position;
            float radius = this.wheelStatic.totalWheelRadius;
            Sprite wheelSprite = this.spriteFactory.getCompiledWheel();
            if (wheelSprite != null) {
                Vector2 vec = new Vector2();
                vec.x = offsetX;
                vec.y = offsetY;
                SRUtils.rotate(vec, carRotation, 0.0f, 0.0f);
                wheelSprite.setPosition((position.x - radius) + vec.x, (position.y - radius) + vec.y);
                wheelSprite.setRotation(rotation);
                wheelSprite.setColor(1.0f, 1.0f, 1.0f, this.rendererData.diskAlpha);
                wheelSprite.setColor(0.15f, 0.15f, 0.15f, 1.0f);
                wheelSprite.draw(batch);
            }
        }
    }

    public void fillRendererData(CarData data, boolean front) {
        if (front) {
            this.rendererData.position = data.getFrontWheelBodyPosition();
            this.rendererData.rotation = data.getFrontWheelBodyRotation();
            this.rendererData.isTiresDestroyed = data.isFrontWheelTiresDestroyed();
            this.rendererData.diskAlpha = data.getFrontWheelDiskAlpha();
            this.rendererData.blurAlpha = data.getFrontWheelBlurAlpha();
            this.rendererData.smokeAlpha = data.getFrontWheelSmokeAlpha();
            this.rendererData.angularVelocity = data.getFrontWheelAngularVelocity();
            return;
        }
        this.rendererData.position = data.getRearWheelBodyPosition();
        this.rendererData.rotation = data.getRearWheelBodyRotation();
        this.rendererData.isTiresDestroyed = data.isRearWheelTiresDestroyed();
        this.rendererData.diskAlpha = data.getRearWheelDiskAlpha();
        this.rendererData.blurAlpha = data.getRearWheelBlurAlpha();
        this.rendererData.smokeAlpha = data.getRearWheelSmokeAlpha();
        this.rendererData.angularVelocity = data.getRearWheelAngularVelocity();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.spriteFactory != null) {
            this.spriteFactory.dispose();
            this.spriteFactory = null;
        }
    }

    public static class WheelRendererData {
        public Vector2 position = new Vector2();
        public float rotation = 0.0f;
        public boolean isTiresDestroyed = false;
        public float diskAlpha = 0.0f;
        public float blurAlpha = 0.0f;
        public float smokeAlpha = 0.0f;
        public float angularVelocity = 0.0f;
    }
}

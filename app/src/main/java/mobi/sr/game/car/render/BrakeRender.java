package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import mobi.sr.common.enums.BrakeType;
import mobi.sr.common.enums.SupportAlign;
import mobi.sr.game.car.physics.CarData;
import mobi.sr.game.car.physics.CarStaticData;

/* JADX INFO: loaded from: classes3.dex */
public class BrakeRender implements CarPart {
    private CarStaticData.BrakeStaticData brake;
    private Color heatColor;
    private Sprite spriteBrake;
    private Sprite spriteSupport;
    private BrakeRendererData rendererData = new BrakeRendererData();

    public BrakeRender(CarStaticData.BrakeStaticData brake, Sprite spriteBrake, Sprite spriteSupport) {
        this.brake = brake;
        this.spriteBrake = spriteBrake;
        if (this.spriteBrake != null) {
            float brakeRadius = brake.brakeRadius;
            this.spriteBrake.setSize(brakeRadius * 2.0f, brakeRadius * 2.0f);
            this.spriteBrake.setOrigin(brakeRadius, brakeRadius);
        } else {
            this.spriteBrake = null;
        }
        if (spriteSupport != null && brake.brakeType == BrakeType.DISK) {
            this.spriteSupport = spriteSupport;
            float scale = (brake.supportWidth * 2.0f) / this.spriteSupport.getWidth();
            this.spriteSupport.setSize(this.spriteSupport.getWidth() * scale, this.spriteSupport.getHeight() * scale);
            this.spriteSupport.setOrigin(this.spriteSupport.getWidth() * 0.5f, this.spriteSupport.getHeight() * 0.5f);
            this.spriteSupport.flip(brake.supportAlign != SupportAlign.LEFT, false);
        } else {
            this.spriteSupport = null;
        }
        this.heatColor = new Color(-7733248);
    }

    @Override // mobi.sr.game.car.render.CarPart
    public void draw(PolygonBatch batch) {
        if (this.spriteBrake != null) {
            Vector2 position = this.rendererData.position;
            float brakeRadius = this.brake.brakeRadius;
            this.spriteBrake.setPosition(position.x - brakeRadius, position.y - brakeRadius);
            this.spriteBrake.setRotation(this.rendererData.rotation * 57.295776f);
            this.spriteBrake.setColor(Color.WHITE);
            this.spriteBrake.draw(batch);
            float temperature = this.rendererData.temperature;
            if (temperature > 0.0f) {
                this.heatColor.a = temperature;
                this.spriteBrake.setColor(this.heatColor);
                this.spriteBrake.draw(batch);
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, 1);
                this.spriteBrake.setColor(this.heatColor);
                this.spriteBrake.draw(batch);
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            }
        }
        if (this.spriteSupport != null) {
            Vector2 position2 = this.rendererData.supportPosition;
            float x = position2.x - (this.spriteSupport.getWidth() * 0.5f);
            float y = position2.y - (this.spriteSupport.getHeight() * 0.5f);
            this.spriteSupport.setPosition(x, y);
            this.spriteSupport.setRotation(this.rendererData.supportRotation * 57.295776f);
            this.spriteSupport.draw(batch);
        }
    }

    public void fillRendererData(CarData data, boolean front) {
        if (front) {
            this.rendererData.position.set(data.getFrontBrakeBodyPosition());
            this.rendererData.rotation = data.getFrontBrakeBodyRotation();
            this.rendererData.temperature = data.getFrontBrakeTemperature();
            this.rendererData.supportPosition = data.getFrontBrakeSupportBodyPosition();
            this.rendererData.supportRotation = data.getFrontBrakeSupportBodyRotation();
            return;
        }
        this.rendererData.position.set(data.getRearBrakeBodyPosition());
        this.rendererData.rotation = data.getRearBrakeBodyRotation();
        this.rendererData.temperature = data.getRearBrakeTemperature();
        this.rendererData.supportPosition = data.getRearBrakeSupportBodyPosition();
        this.rendererData.supportRotation = data.getRearBrakeSupportBodyRotation();
    }

    public static class BrakeRendererData {
        public Vector2 position = new Vector2();
        public float rotation = 0.0f;
        public float temperature = 0.0f;
        public Vector2 supportPosition = new Vector2();
        public float supportRotation = 0.0f;
    }
}

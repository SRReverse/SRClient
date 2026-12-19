package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import mobi.sr.game.car.physics.CarData;
import mobi.sr.game.car.physics.CarStaticData;

/* JADX INFO: loaded from: classes3.dex */
public class SuspensionRender implements CarPart {
    private Sprite spriteHub;
    private Sprite spritePiston;
    private Sprite spriteSpring;
    private Sprite spriteSusp;
    CarStaticData.SuspensionStaticData suspension;
    private SuspensionRendererData rendererData = new SuspensionRendererData();

    public SuspensionRender(CarStaticData.SuspensionStaticData suspension, Sprite spriteSuspensionHub, Sprite spriteSuspension, Sprite spriteSuspensionPiston, Sprite spriteSuspensionSpring) {
        this.suspension = suspension;
        this.spritePiston = spriteSuspensionPiston;
        if (this.spritePiston != null) {
            this.spritePiston.setSize(suspension.pistonWidth * 2.0f, suspension.pistonHeight * 4.0f);
            this.spritePiston.setOrigin(suspension.pistonWidth, suspension.pistonHeight);
        }
        this.spriteSusp = spriteSuspension;
        if (this.spriteSusp != null) {
            this.spriteSusp.setSize(suspension.cylinderWidth * 2.0f, suspension.cylinderHeight * 4.0f);
            this.spriteSusp.setOrigin(suspension.cylinderWidth, suspension.cylinderHeight);
        }
        this.spriteSpring = spriteSuspensionSpring;
        if (this.spriteSpring != null) {
            this.spriteSpring.setSize(suspension.cylinderWidth * 2.2f, suspension.pistonHeight * 2.0f);
            this.spriteSpring.setOrigin(this.spriteSpring.getWidth() * 0.5f, this.spriteSpring.getHeight());
        }
        this.spriteHub = spriteSuspensionHub;
        if (this.spriteHub != null) {
            this.spriteHub.setSize(suspension.hubRadius * 2.0f, suspension.hubRadius * 2.0f);
            this.spriteHub.setOrigin(suspension.hubRadius, suspension.hubRadius);
        }
    }

    @Override // mobi.sr.game.car.render.CarPart
    public void draw(PolygonBatch batch) {
        if (this.rendererData.isBroken) {
            if (this.spritePiston != null) {
                this.spritePiston.setPosition(this.rendererData.pistonPosition.x - this.spritePiston.getOriginX(), this.rendererData.pistonPosition.y - this.spritePiston.getOriginY());
                this.spritePiston.setRotation(this.rendererData.pistonRotation * 57.295776f);
                this.spritePiston.draw(batch);
            }
            if (this.spriteSusp != null) {
                this.spriteSusp.setPosition(this.rendererData.cylinderPosition.x - this.spriteSusp.getOriginX(), this.rendererData.cylinderPosition.y - this.spriteSusp.getOriginY());
                this.spriteSusp.setRotation(this.rendererData.cylinderRotation * 57.295776f);
                this.spriteSusp.draw(batch);
            }
            if (this.spriteHub != null) {
                this.spriteHub.setPosition(this.rendererData.hubPosition.x - this.spriteHub.getOriginX(), this.rendererData.hubPosition.y - this.spriteHub.getOriginY());
                this.spriteHub.setRotation(this.rendererData.hubRotation * 57.295776f);
                this.spriteHub.draw(batch);
            }
        }
        if (this.spriteSpring != null) {
            this.spriteSpring.setOrigin(this.spriteSpring.getWidth() * 0.5f, this.spriteSpring.getHeight() * 0.5f);
            this.spriteSpring.setPosition(this.rendererData.pistonPosition.x - this.spriteSpring.getOriginX(), (this.rendererData.pistonPosition.y + this.suspension.pistonHeight) - this.spriteSpring.getHeight());
            this.spriteSpring.setRotation(this.rendererData.pistonRotation * 57.295776f);
            this.spriteSpring.draw(batch);
        }
    }

    public void fillRendererData(CarData data, boolean front) {
        if (front) {
            this.rendererData.pistonPosition.set(data.getFrontSuspensionPistonPosition());
            this.rendererData.pistonRotation = data.getFrontSuspensionPistonRotation();
            this.rendererData.cylinderPosition.set(data.getFrontSuspensionCylinderPosition());
            this.rendererData.cylinderRotation = data.getFrontSuspensionCylinderRotation();
            this.rendererData.hubPosition.set(data.getFrontSuspensionHubPosition());
            this.rendererData.hubRotation = data.getFrontSuspensionHubRotation();
            this.rendererData.isBroken = data.isFrontWheelBroken();
            return;
        }
        this.rendererData.pistonPosition.set(data.getRearSuspensionPistonPosition());
        this.rendererData.pistonRotation = data.getRearSuspensionPistonRotation();
        this.rendererData.cylinderPosition.set(data.getRearSuspensionCylinderPosition());
        this.rendererData.cylinderRotation = data.getRearSuspensionCylinderRotation();
        this.rendererData.hubPosition.set(data.getRearSuspensionHubPosition());
        this.rendererData.hubRotation = data.getRearSuspensionHubRotation();
        this.rendererData.isBroken = data.isRearWheelBroken();
    }

    public static class SuspensionRendererData {
        public Vector2 pistonPosition = new Vector2();
        public float pistonRotation = 0.0f;
        public Vector2 cylinderPosition = new Vector2();
        public float cylinderRotation = 0.0f;
        public Vector2 hubPosition = new Vector2();
        public float hubRotation = 0.0f;
        public boolean isBroken = false;
    }
}

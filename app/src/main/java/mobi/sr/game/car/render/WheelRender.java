package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Vector2;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.part.IWheel;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class WheelRender implements CarPart {
    public static final float FRONT_OFFSET_X = -0.1f;
    public static final float FRONT_OFFSET_Y = 0.1f;
    public static final float REAR_OFFSET_X = 0.18f;
    public static final float REAR_OFFSET_Y = 0.15f;
    public static final float SCALE = 0.85f;
    private final Color circle;
    private Color color;
    private boolean painted;
    private ShaderProgram shaderCar;
    private ShaderProgram shaderTires;
    private Sprite spriteDisk;
    private Sprite spriteDiskBlur;
    private Sprite spriteDiskDetails;
    private Sprite spriteDiskDetailsBlur;
    private Sprite spriteTires;
    private Sprite spriteTiresSmoke;
    private final Vector2 tmp;
    private IWheel wheel;

    public WheelRender(IWheel wheel, Sprite spriteDisk, Sprite spriteDiskDetails, Sprite spriteDiskBlur, Sprite spriteDiskDetailsBlur, Sprite spriteTires, Sprite spriteTiresSmoke, boolean painted, int rgba) {
        this.wheel = wheel;
        float radiusDisk = wheel.getDiskSize();
        this.tmp = new Vector2();
        this.color = new Color(rgba);
        this.painted = painted;
        this.shaderCar = SRGame.getInstance().getShaderCar();
        this.spriteDisk = spriteDisk;
        this.spriteDisk.setSize(2.0f * radiusDisk, 2.0f * radiusDisk);
        this.spriteDisk.setOrigin(radiusDisk, radiusDisk);
        this.spriteDiskDetails = spriteDiskDetails;
        if (this.spriteDiskDetails != null) {
            this.spriteDiskDetails.setSize(2.0f * radiusDisk, 2.0f * radiusDisk);
            this.spriteDiskDetails.setOrigin(radiusDisk, radiusDisk);
        }
        this.spriteDiskBlur = spriteDiskBlur;
        this.spriteDiskBlur.setSize(2.0f * radiusDisk, 2.0f * radiusDisk);
        this.spriteDiskBlur.setOrigin(radiusDisk, radiusDisk);
        this.spriteDiskDetailsBlur = spriteDiskDetailsBlur;
        if (this.spriteDiskDetailsBlur != null) {
            this.spriteDiskDetailsBlur.setSize(2.0f * radiusDisk, 2.0f * radiusDisk);
            this.spriteDiskDetailsBlur.setOrigin(radiusDisk, radiusDisk);
        }
        if (this.wheel.isTires() && spriteTires != null) {
            float radiusTires = radiusDisk + wheel.getTiresHeight();
            this.spriteTires = spriteTires;
            this.spriteTires.setSize(2.0f * radiusTires, 2.0f * radiusTires);
            this.spriteTires.setOrigin(radiusTires, radiusTires);
            this.shaderTires = SRGame.getInstance().getShaderTires();
            this.circle = new Color();
            this.spriteTiresSmoke = spriteTiresSmoke;
            this.spriteTiresSmoke.setSize(2.0f * radiusTires, 2.0f * radiusTires);
            this.spriteTiresSmoke.setOrigin(radiusTires, radiusTires);
            return;
        }
        this.spriteTires = null;
        this.circle = null;
    }

    @Override // mobi.sr.game.car.render.CarPart
    public void draw(PolygonBatch batch) {
        Vector2 position = this.wheel.getPosition();
        float radiusDisk = this.wheel.getDiskSize();
        float radiusTires = radiusDisk + this.wheel.getTiresHeight();
        float rotation = 57.295776f * this.wheel.getRotation();
        if (this.spriteTires != null) {
            this.spriteTires.setPosition(position.x - radiusTires, position.y - radiusTires);
            this.spriteTires.setRotation(rotation);
            this.spriteTires.setSize(2.0f * radiusTires, 2.0f * radiusTires);
            this.spriteTires.setOrigin(radiusTires, radiusTires);
            this.spriteTires.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            ShaderProgram lastShader = batch.getShader();
            float df = radiusDisk / radiusTires;
            this.circle.r = (this.spriteTires.getU() + this.spriteTires.getU2()) * 0.5f;
            this.circle.g = (this.spriteTires.getV() + this.spriteTires.getV2()) * 0.5f;
            this.circle.b = Math.abs(this.spriteTires.getU() - this.spriteTires.getU2()) * 0.5f * df;
            this.circle.a = Math.abs(this.spriteTires.getV() - this.spriteTires.getV2()) * 0.5f * df;
            batch.setShader(this.shaderTires);
            this.shaderTires.setUniformf("u_circle".intern(), this.circle);
            this.spriteTires.draw(batch);
            batch.setShader(lastShader);
            boolean isSmoke = this.wheel.getSmokeAlpha() > 0.0f;
            if (isSmoke) {
                float size = radiusTires * 2.2f;
                float radius = size * 0.5f;
                this.spriteTiresSmoke.setPosition(position.x - radius, position.y - radius);
                this.spriteTiresSmoke.rotate(57.295776f * this.wheel.getAngularVelocity());
                this.spriteTiresSmoke.setSize(size, size);
                this.spriteTiresSmoke.setOrigin(radius, radius);
                this.spriteTiresSmoke.setColor(1.0f, 1.0f, 1.0f, this.wheel.getSmokeAlpha());
                this.spriteTiresSmoke.draw(batch);
            }
        }
        this.spriteDisk.setPosition(position.x - radiusDisk, position.y - radiusDisk);
        this.spriteDisk.setRotation(rotation);
        this.spriteDisk.setSize(2.0f * radiusDisk, 2.0f * radiusDisk);
        this.spriteDisk.setOrigin(radiusDisk, radiusDisk);
        this.spriteDisk.setColor(1.0f, 1.0f, 1.0f, this.wheel.getDiskAlpha());
        this.spriteDiskBlur.setPosition(position.x - radiusDisk, position.y - radiusDisk);
        this.spriteDiskBlur.setRotation(rotation);
        this.spriteDiskBlur.setSize(2.0f * radiusDisk, 2.0f * radiusDisk);
        this.spriteDiskBlur.setOrigin(radiusDisk, radiusDisk);
        this.spriteDiskBlur.setColor(1.0f, 1.0f, 1.0f, this.wheel.getBlurAlpha());
        if (this.painted) {
            ShaderProgram lastShader2 = batch.getShader();
            batch.setShader(this.shaderCar);
            this.shaderCar.setUniformf("u_car_color".intern(), this.color);
            if (this.wheel.getDiskAlpha() > 0.0f) {
                this.spriteDisk.draw(batch);
            }
            if (this.wheel.getBlurAlpha() > 0.0f) {
                this.spriteDiskBlur.draw(batch);
            }
            batch.setShader(lastShader2);
        } else {
            if (this.wheel.getDiskAlpha() > 0.0f) {
                this.spriteDisk.draw(batch);
            }
            if (this.wheel.getBlurAlpha() > 0.0f) {
                this.spriteDiskBlur.draw(batch);
            }
        }
        if (this.spriteDiskDetails != null && this.wheel.getDiskAlpha() > 0.0f) {
            this.spriteDiskDetails.setPosition(position.x - radiusDisk, position.y - radiusDisk);
            this.spriteDiskDetails.setRotation(rotation);
            this.spriteDiskDetails.setSize(2.0f * radiusDisk, 2.0f * radiusDisk);
            this.spriteDiskDetails.setOrigin(radiusDisk, radiusDisk);
            this.spriteDiskDetails.setColor(1.0f, 1.0f, 1.0f, this.wheel.getDiskAlpha());
            this.spriteDiskDetails.draw(batch);
        }
        if (this.spriteDiskDetailsBlur != null && this.wheel.getBlurAlpha() > 0.0f) {
            this.spriteDiskDetailsBlur.setPosition(position.x - radiusDisk, position.y - radiusDisk);
            this.spriteDiskDetailsBlur.setRotation(rotation);
            this.spriteDiskDetailsBlur.setSize(2.0f * radiusDisk, 2.0f * radiusDisk);
            this.spriteDiskDetailsBlur.setOrigin(radiusDisk, radiusDisk);
            this.spriteDiskDetailsBlur.setColor(1.0f, 1.0f, 1.0f, this.wheel.getBlurAlpha());
            this.spriteDiskDetailsBlur.draw(batch);
        }
    }

    public void drawBack(Batch batch, float offesetX, float offsetY) {
        if (!this.wheel.isBroken()) {
            Vector2 position = this.wheel.getPosition();
            float radiusDisk = this.wheel.getDiskSize();
            float radiusTires = radiusDisk + this.wheel.getTiresHeight();
            float rotation = 57.295776f * this.wheel.getRotation();
            this.tmp.x = position.x + offesetX;
            this.tmp.y = position.y + offsetY;
            float radiusTires2 = radiusTires * 0.85f;
            if (this.spriteTires != null) {
                this.spriteTires.setPosition(this.tmp.x - radiusTires2, this.tmp.y - radiusTires2);
                this.spriteTires.setRotation(rotation);
                this.spriteTires.setSize(radiusTires2 * 2.0f, radiusTires2 * 2.0f);
                this.spriteTires.setOrigin(radiusTires2, radiusTires2);
                this.spriteTires.setColor(0.15f, 0.15f, 0.15f, 1.0f);
                this.spriteTires.draw(batch);
            }
        }
    }

    public Color getColor() {
        return this.color;
    }

    public void setColor(int rgba) {
        this.color.set(rgba);
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public boolean isPainted() {
        return this.painted;
    }

    public void setPainted(boolean painted) {
        this.painted = painted;
    }
}

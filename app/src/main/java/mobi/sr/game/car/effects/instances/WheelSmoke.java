package mobi.sr.game.car.effects.instances;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.car.effects.EffectBase;
import mobi.sr.game.car.physics.part.IWheel;

/* JADX INFO: loaded from: classes3.dex */
public class WheelSmoke extends EffectBase {
    public float TTL;
    private float angularVelocity;
    private float density;
    private float initialSize;
    private boolean isSkipUpdate;
    private boolean over;
    private Vector2 position;
    private float rotation;
    private float size;
    private float sizeFactor;
    private int smokeColor;
    private float speedX;
    private float speedY;
    private float temperature;
    private float time;

    public WheelSmoke() {
        super(CarDataContainer.CarEffectDataProto.CarEffectType.WHEEL_SMOKE);
        this.TTL = 1.0f;
        this.position = null;
        this.rotation = 0.0f;
        this.time = 0.0f;
        this.smokeColor = 0;
        this.isSkipUpdate = false;
        this.position = new Vector2();
        this.over = false;
    }

    public void init(IWheel wheel, float initialAlpha) {
        this.TTL = MathUtils.random(1.5f, 3.5f);
        this.position.set(wheel.getPosition());
        this.position.y += MathUtils.random(-0.05f, 0.0f);
        this.angularVelocity = MathUtils.random(-5.0f, 1.0f);
        this.temperature = Math.min(initialAlpha, MathUtils.random(wheel.getTemperature() * 0.6f, wheel.getTemperature() * 0.8f));
        this.initialSize = MathUtils.random(0.3f, 0.8f);
        float speedFactor = wheel.getParent().getSpeed() / 250.0f;
        float sizeMin = MathUtils.clamp(speedFactor, 0.0f, 1.0f);
        float min = MathUtils.clamp(speedFactor, 0.4f, 0.75f);
        float max = MathUtils.clamp(speedFactor, 0.6f, 0.95f);
        this.sizeFactor = MathUtils.random(0.1f + sizeMin, 2.5f + sizeMin);
        this.speedX = (-MathUtils.random(0.5f, 1.8f)) + MathUtils.random(wheel.getLinearVelocity().x * min, wheel.getLinearVelocity().x * max);
        this.speedY = MathUtils.random(wheel.getLinearVelocity().y * 0.5f, wheel.getLinearVelocity().y * 0.8f) + 0.5f;
        this.isSkipUpdate = true;
        this.smokeColor = wheel.getSmokeColor();
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public void update(float delta) {
        this.time += delta;
        float f = MathUtils.clamp(1.0f - (this.time / this.TTL), 0.0f, 1.0f);
        this.rotation += this.angularVelocity * f * delta;
        this.density = this.temperature * f;
        this.size = this.initialSize + (this.sizeFactor * (1.0f - f));
        if (!this.isSkipUpdate) {
            this.position.x += this.speedX * delta * f;
        } else {
            this.isSkipUpdate = false;
        }
        this.position.y += this.speedY * delta * f;
    }

    @Override // mobi.sr.game.car.effects.EffectBase, mobi.sr.game.car.effects.IEffect
    public Vector2 getPosition() {
        return this.position;
    }

    @Override // mobi.sr.game.car.effects.EffectBase, mobi.sr.game.car.effects.IEffect
    public float getRotation() {
        return this.rotation;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public boolean isOver() {
        return this.over || this.time >= this.TTL;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public void setOver() {
        this.over = true;
    }

    @Override // mobi.sr.game.car.effects.EffectBase, mobi.sr.game.car.effects.IEffect
    public float getDensity() {
        return this.density;
    }

    @Override // mobi.sr.game.car.effects.EffectBase, mobi.sr.game.car.effects.IEffect
    public float getSize() {
        return this.size;
    }

    @Override // mobi.sr.game.car.effects.EffectBase, mobi.sr.game.car.effects.IEffect
    public float getTemperature() {
        return this.temperature;
    }

    @Override // mobi.sr.game.car.effects.EffectBase, mobi.sr.game.car.effects.IEffect
    public int getSmokeColor() {
        return this.smokeColor;
    }

    @Override // mobi.sr.game.car.effects.EffectBase, mobi.sr.game.car.effects.IEffect
    public boolean isTop() {
        return true;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public void destroy(World world) {
    }
}

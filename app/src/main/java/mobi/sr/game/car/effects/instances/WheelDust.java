package mobi.sr.game.car.effects.instances;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.car.effects.EffectBase;
import mobi.sr.game.car.physics.part.IWheel;

/* JADX INFO: loaded from: classes3.dex */
public class WheelDust extends EffectBase {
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
    private float speedX;
    private float speedY;
    private float temperature;
    private float time;

    public WheelDust() {
        super(CarDataContainer.CarEffectDataProto.CarEffectType.WHEEL_DUST);
        this.TTL = 1.0f;
        this.position = null;
        this.rotation = 0.0f;
        this.time = 0.0f;
        this.isSkipUpdate = false;
        this.position = new Vector2();
        this.over = false;
    }

    public void init(IWheel wheel) {
        this.TTL = MathUtils.random(3.7f, 5.5f);
        this.position.set(wheel.getPosition());
        this.position.y += MathUtils.random(-0.05f, 0.0f);
        this.angularVelocity = MathUtils.random(-5.0f, 1.0f);
        this.temperature = MathUtils.random(0.1f, 0.4f);
        this.sizeFactor = MathUtils.random(0.1f, 2.5f);
        if (wheel.isBurnOut()) {
            this.initialSize = MathUtils.random(0.3f, 0.5f);
            this.speedX = MathUtils.randomSign() * MathUtils.random(0.6f);
            this.speedY = 0.0f;
        } else {
            this.initialSize = MathUtils.random(0.6f, 0.8f);
            this.speedX = MathUtils.random(wheel.getLinearVelocity().x * 0.15f, wheel.getLinearVelocity().x * 0.45f);
            this.speedY = MathUtils.random(wheel.getLinearVelocity().y * 0.5f, wheel.getLinearVelocity().y * 0.8f);
        }
        this.isSkipUpdate = true;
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
    public void setOver() {
        this.over = true;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public boolean isOver() {
        return this.over || this.time >= this.TTL;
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
    public boolean isTop() {
        return true;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public void destroy(World world) {
    }
}

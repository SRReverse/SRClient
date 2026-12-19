package mobi.sr.game.car.effects;

import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.car.physics.part.IWheel;
import mobi.sr.game.event.WorldCarEvent;

/* JADX INFO: loaded from: classes.dex */
public class WheelEffects {
    private static final float UPDATE_DELAY = 0.1f;
    private ICarEffects effects;

    @Deprecated
    private boolean silentMode;
    private IWheel wheel;
    private boolean isWheelLock = false;
    private float deltaTime = 0.0f;

    public WheelEffects(IWheel wheel, ICarEffects effects) {
        this.wheel = wheel;
        this.effects = effects;
    }

    public void update(float delta) {
        this.deltaTime += delta;
        if (this.deltaTime >= 0.1f) {
            update();
            this.deltaTime = 0.0f;
        }
    }

    private void update() {
        ICar parent = this.wheel.getParent();
        if (this.effects == null) {
            this.effects = parent.getEffects();
        }
        if (this.wheel.isReady()) {
            if (!this.wheel.isOnGround()) {
                if (this.isWheelLock) {
                    this.isWheelLock = false;
                    this.wheel.getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.TRACE_TREAD_END, parent.getPid(), parent.getFrontWheel().equals(this.wheel))).asynchronously();
                    return;
                }
                return;
            }
            if (this.wheel.isTires()) {
                boolean isBurnOut = this.wheel.isBurnOut();
                boolean isSliping = this.wheel.isSliping();
                float alpha = 1.0f - (this.wheel.getParent().getSpeed() / 120.0f);
                boolean isSpeedEffect = alpha >= 0.05f;
                if (isSliping) {
                    if (isBurnOut) {
                        this.effects.createWheelDust(this.wheel);
                    }
                    if (isSpeedEffect && this.wheel.isEsp()) {
                        switch (this.wheel.getTrackType()) {
                            case DIRT:
                                this.effects.createWheelDirt(this.wheel);
                                this.effects.createWheelDust(this.wheel);
                                break;
                            case SNOW:
                                this.effects.createWheelSnow(this.wheel);
                                this.effects.createWheelDust(this.wheel);
                                break;
                            default:
                                this.effects.createWheelSmoke(this.wheel, alpha);
                                break;
                        }
                    }
                    if (!this.isWheelLock) {
                        this.isWheelLock = true;
                        this.wheel.getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.TRACE_TREAD_START, parent.getPid(), parent.getFrontWheel().equals(this.wheel))).asynchronously();
                    }
                } else if (this.isWheelLock) {
                    this.isWheelLock = false;
                    this.wheel.getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.TRACE_TREAD_END, parent.getPid(), parent.getFrontWheel().equals(this.wheel))).asynchronously();
                }
                boolean fastAcc = this.wheel.getParent().getAcceleration() < -4.0f;
                if (fastAcc) {
                    this.effects.createWheelDust(this.wheel);
                }
            }
        }
    }
}

package mobi.sr.game.car.physics.part;

/* JADX INFO: loaded from: classes3.dex */
public class Tachometr {
    private float speed;
    private float speedDown;
    private float current = 0.0f;
    private float target = 0.0f;

    public Tachometr(float speed) {
        this.speed = speed;
        this.speedDown = speed;
    }

    public void update(float delta) {
        float deltaRpm = this.target - this.current;
        float deltaRpm2 = deltaRpm < 0.0f ? deltaRpm * (1.0f / this.speedDown) * delta : deltaRpm * (1.0f / this.speed) * delta;
        if (this.current != this.target) {
            this.current += deltaRpm2;
        }
    }

    public int getCurrent() {
        return (int) this.current;
    }

    public void setCurrent(float current) {
        this.current = current;
    }

    public float getTarget() {
        return this.target;
    }

    public void setTarget(float target) {
        this.target = target;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public void setSpeedDown(float speedDown) {
        this.speedDown = speedDown;
    }
}

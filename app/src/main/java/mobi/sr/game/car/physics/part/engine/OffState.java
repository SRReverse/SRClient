package mobi.sr.game.car.physics.part.engine;

import mobi.sr.game.car.physics.part.IEngine;

/* JADX INFO: loaded from: classes3.dex */
public class OffState implements IEngineState {
    private final IEngine engine;

    public OffState(IEngine engine) {
        this.engine = engine;
    }

    @Override // mobi.sr.game.car.physics.part.engine.IEngineState
    public void update(float delta) {
        if (!this.engine.isNeutral()) {
            this.engine.setNeutral();
        }
    }

    @Override // mobi.sr.game.car.physics.part.engine.IEngineState
    public boolean isStarted() {
        return false;
    }

    @Override // mobi.sr.game.car.physics.part.engine.IEngineState
    public void setAccelerationForce(float acceleration) {
    }
}

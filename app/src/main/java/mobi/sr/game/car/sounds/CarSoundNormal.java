package mobi.sr.game.car.sounds;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Interpolation;
import mobi.sr.common.enums.TrackType;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.ui.viewer.base.CarEntity;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class CarSoundNormal extends CarSoundBase {
    private float _pitchUp;
    private float _volUp;
    private long accUpId;
    private boolean playing;
    private SRSound soundAccUp;
    private SRSound soundStart;

    CarSoundNormal(CarEntity entity) {
        super(entity.getUserCar().getId(), entity.getPid(), entity.getCarData());
        this.accUpId = -1L;
        this.playing = false;
        this._volUp = 0.0f;
        this._pitchUp = 0.0f;
        SRGame.getInstance().getGlobalBus().subscribe(this);
    }

    @Override // mobi.sr.game.car.sounds.CarSoundBase, mobi.sr.game.car.sounds.ICarSound
    public void initializeSounds(TrackType trackType) {
        super.initializeSounds(trackType);
        this.soundStart = SRGame.getInstance().getSound("sounds/car/engine_start0" + (SRConfig.IOS ? ".mp3" : ".ogg"));
        this.soundAccUp = SRGame.getInstance().getSound("sounds/car/engine/normal" + (SRConfig.IOS ? ".wav" : ".ogg"));
    }

    @Override // mobi.sr.game.car.sounds.CarSoundBase, mobi.sr.game.car.sounds.ICarSound
    public void update(float delta) {
        super.update(delta);
        update(this.alpha, getCarData().isAccelerate(), getCarData().isCutOff(), getVolumeMod());
    }

    private void update(float alpha, boolean accelerate, boolean cutOff, float volumeMod) {
        this._volUp = Interpolation.linear.apply(0.1f, 1.0f, alpha) * volumeMod;
        this._pitchUp = Interpolation.pow2In.apply(0.55f, 1.9f, alpha);
        if (this.slowMotion) {
            this._volUp = 0.0f;
        }
        if (cutOff) {
            this.soundAccUp.setVolume(this.accUpId, 0.2f);
        } else if (accelerate) {
            this.soundAccUp.setVolume(this.accUpId, this._volUp);
            this.soundAccUp.setPitch(this.accUpId, this._pitchUp);
        } else {
            this.soundAccUp.setVolume(this.accUpId, this._volUp * 0.5f);
            this.soundAccUp.setPitch(this.accUpId, this._pitchUp);
        }
    }

    @Override // mobi.sr.game.car.sounds.CarSoundBase
    public void play() {
        super.play();
        if (!this.playing) {
            this.playing = true;
            if (this.soundAccUp != null) {
                this.accUpId = this.soundAccUp.loop(0.0f);
            }
        }
    }

    @Override // mobi.sr.game.car.sounds.CarSoundBase
    public void stop() {
        super.stop();
        this.playing = false;
        if (this.soundAccUp != null) {
            this.soundAccUp.stop();
        }
    }

    @Override // mobi.sr.game.car.sounds.CarSoundBase, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
        if (this.soundStart != null) {
            this.soundStart.stop();
        }
        if (this.soundAccUp != null) {
            this.soundAccUp.stop();
        }
    }

    @Override // mobi.sr.game.car.sounds.CarSoundBase
    @Handler
    public void handleCarEvent(final WorldCarEvent event) {
        if (event.getCarId() <= 0 || event.getCarId() == getCarId()) {
            if (event.getCarId() != 0 || event.getPid().equals(getPid())) {
                Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.car.sounds.CarSoundNormal.1
                    @Override // java.lang.Runnable
                    public void run() {
                        CarSoundNormal.super.handleCarEvent(event);
                        switch (AnonymousClass2.$SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[event.getEventType().ordinal()]) {
                            case 1:
                                CarSoundNormal.this.soundStart.play();
                                break;
                        }
                    }
                });
            }
        }
    }

    /* JADX INFO: renamed from: mobi.sr.game.car.sounds.CarSoundNormal$2, reason: invalid class name */
    /* JADX INFO: loaded from: classes3.dex */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType = new int[CarDataContainer.WorldEventProto.WorldEventType.values().length];

        static {
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.ENGINE_START.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.ENGINE_STARTED.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.ENGINE_STOP.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
        }
    }
}

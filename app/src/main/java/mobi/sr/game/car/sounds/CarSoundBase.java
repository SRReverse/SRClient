package mobi.sr.game.car.sounds;

import com.badlogic.gdx.math.MathUtils;
import java.util.ArrayList;
import java.util.List;
import mobi.sr.common.enums.TrackType;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.car.physics.CarData;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.event.WorldRaceEvent;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public abstract class CarSoundBase implements ICarSound {
    private CarData carData;
    private long carId;
    private String pid;
    protected float alpha = 0.0f;
    protected boolean slowMotion = false;
    private SRSound soundGear = null;
    private SRSound soundBov = null;
    private boolean turbo = false;
    private List<SRSound> cutoffList = null;
    private int tiresCounter = 0;
    private int cutoffCounter = 0;
    private float psiAlpha = 0.0f;
    private SoundTires soundTires = null;
    private SoundTurbo soundTurbo = null;
    private boolean initialized = false;

    CarSoundBase(long carId, String pid, CarData carData) {
        this.carId = carId;
        this.pid = pid;
        this.carData = carData;
        SRGame.getInstance().getGlobalBus().subscribe(this);
    }

    long getCarId() {
        return this.carId;
    }

    public void handleCarEvent(WorldCarEvent event) {
        if (event.getCarId() <= 0 || event.getCarId() == this.carId) {
            if (event.getCarId() != 0 || event.getPid().equals(this.pid)) {
                switch (event.getEventType()) {
                    case ANTILAG:
                        this.cutoffCounter = MathUtils.random(0, this.cutoffList.size() - 1);
                        this.cutoffList.get(this.cutoffCounter).play();
                        break;
                    case SHIFT:
                    case SHIFT_UP:
                    case SHIFT_DOWN:
                        this.soundGear.play();
                        break;
                    case BLOW_OFF:
                        if (this.turbo) {
                            this.soundBov.play();
                        }
                        break;
                    case TRACE_TREAD_START:
                    case WHEEL_SMOKE_BEGIN:
                        this.tiresCounter++;
                        break;
                    case TRACE_TREAD_END:
                    case WHEEL_SMOKE_END:
                        this.tiresCounter--;
                        break;
                    case ENGINE_STARTED:
                        play();
                        break;
                    case ENGINE_STOP:
                        stop();
                        break;
                }
            }
        }
    }

    @Handler
    public void onHandleSlowMotionEvent(WorldRaceEvent event) {
        switch (event.getEventType()) {
            case SLOW_MOTION_START:
                this.slowMotion = true;
                break;
            case SLOW_MOTION_END:
                this.slowMotion = false;
                break;
        }
    }

    @Override // mobi.sr.game.car.sounds.ICarSound
    public void initializeSounds(TrackType trackType) {
        if (!this.initialized) {
            this.initialized = true;
            this.soundGear = SRGame.getInstance().getSound("sounds/car/gear_change" + (SRConfig.IOS ? ".mp3" : ".ogg"));
            boolean turbo1 = this.carData.getStaticData().getEngine().turboActive_1;
            boolean turbo2 = this.carData.getStaticData().getEngine().turboActive_2;
            this.turbo = turbo1 || turbo2;
            if (turbo1 && turbo2) {
                this.soundBov = SRGame.getInstance().getSound("sounds/car/bov2" + (SRConfig.IOS ? ".mp3" : ".ogg"));
            } else if (turbo1 || turbo2) {
                this.soundBov = SRGame.getInstance().getSound("sounds/car/bov1" + (SRConfig.IOS ? ".mp3" : ".ogg"));
            } else {
                this.soundBov = null;
            }
            this.cutoffList = new ArrayList();
            SRSound cut1 = SRGame.getInstance().getSound("sounds/car/exhaust_shot1" + (SRConfig.IOS ? ".mp3" : ".ogg"));
            SRSound cut2 = SRGame.getInstance().getSound("sounds/car/exhaust_shot2" + (SRConfig.IOS ? ".mp3" : ".ogg"));
            SRSound cut3 = SRGame.getInstance().getSound("sounds/car/exhaust_shot3" + (SRConfig.IOS ? ".mp3" : ".ogg"));
            this.cutoffList.add(cut1);
            this.cutoffList.add(cut2);
            this.cutoffList.add(cut3);
            if (this.soundTires == null && SRGame.getInstance().isTiresSound() && trackType == TrackType.ASPHALT) {
                this.soundTires = new SoundTires();
                this.soundTires.initialize();
            }
            if (this.turbo && this.soundTurbo == null) {
                this.soundTurbo = new SoundTurbo();
                this.soundTurbo.initialize();
            }
        }
    }

    @Override // mobi.sr.game.car.sounds.ICarSound
    public boolean isInitialized() {
        return this.initialized;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
        this.tiresCounter = 0;
        if (this.soundGear != null) {
            this.soundGear.stop();
        }
        if (this.soundBov != null) {
            this.soundBov.stop();
        }
        if (this.cutoffList != null) {
            for (SRSound srSound : this.cutoffList) {
                srSound.stop();
            }
            this.cutoffList.clear();
        }
        if (this.soundTires != null) {
            this.soundTires.dispose();
        }
        if (this.soundTurbo != null) {
            this.soundTurbo.dispose();
        }
    }

    @Override // mobi.sr.game.car.sounds.ICarSound
    public void update(float delta) {
        this.alpha = this.carData.getRpm() / this.carData.getStaticData().getEngine().cutOffDownRpm;
        this.alpha = MathUtils.clamp(this.alpha, 0.0f, 1.0f);
        if (this.soundTires != null) {
            this.soundTires.update(getTiresCounter(), delta, getVolumeMod(), this.carData.isBurnOut(), this.slowMotion);
        }
        if (this.soundTurbo != null) {
            float maxPsi = this.carData.getStaticData().getEngine().maxPsi_1 + this.carData.getStaticData().getEngine().maxPsi_2;
            float psi = this.carData.getTurboPsi1() + this.carData.getTurboPsi2();
            this.psiAlpha = psi / maxPsi;
            this.soundTurbo.update(this.alpha, this.psiAlpha, getVolumeMod(), this.carData.isAccelerate(), this.slowMotion);
        }
    }

    protected void play() {
        if (this.soundTires != null) {
            this.soundTires.play();
        }
        if (this.soundTurbo != null) {
            this.soundTurbo.play();
        }
    }

    protected void stop() {
        if (this.soundTires != null) {
            this.soundTires.stop();
        }
        if (this.soundTurbo != null) {
            this.soundTurbo.stop();
        }
    }

    protected float getVolumeMod() {
        int gearNumber = this.carData.getCurrentGear();
        switch (gearNumber) {
            case -1:
            case 0:
            case 1:
                return 1.0f;
            case 2:
                return 0.8f;
            case 3:
                return 0.7f;
            case 4:
                return 0.6f;
            case 5:
                return 0.5f;
            case 6:
                return 0.5f;
            case 7:
                return 0.4f;
            case 8:
                return 0.4f;
            default:
                return 0.4f;
        }
    }

    protected CarData getCarData() {
        return this.carData;
    }

    protected String getPid() {
        return this.pid;
    }

    protected int getTiresCounter() {
        return this.tiresCounter;
    }
}

package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.car.effects.EffectLifecycleListener;
import mobi.sr.game.car.effects.IEffect;
import mobi.sr.game.car.physics.CarControl;
import mobi.sr.game.car.physics.CarData;
import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.car.physics.CarParams;
import mobi.sr.game.car.physics.part.engine.OBD2;
import mobi.sr.game.car.render.CarRender;
import mobi.sr.game.car.sounds.CarSoundFactory;
import mobi.sr.game.car.sounds.ICarSound;
import mobi.sr.game.ui.ITimesOfDay;
import mobi.sr.game.utils.observer.IObservable;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.game.utils.observer.Observable;
import mobi.sr.game.world.WorldManager;
import mobi.sr.game.world.WorldObjectType;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class CarEntity implements Disposable, IObservable, ITimesOfDay, EffectLifecycleListener {
    public static final int EVENT_REMOVED = 13;
    public static final int EVENT_UPDATE_GRAPHICS = 11;
    public static final int EVENT_UPDATE_PAINT = 10;
    public static final int EVENT_UPDATE_PHYSICS = 12;
    protected BaseCar baseCar;
    private CarObject carObject;
    private CarRender carRender;
    private ICarSound carSound;
    private boolean disposed;
    private boolean flip;
    private OBD2 obd2;
    private Observable observable;
    protected WorldViewer parent;
    private Vector2 scaleOrigin;
    private TimesOfDay timesOfDay;
    private int updateCounter;
    protected UserCar userCar;
    private boolean visible;
    private float z;

    protected CarEntity() {
    }

    protected CarEntity(WorldViewer parent, UserCar userCar, Vector2 position, TimesOfDay timesOfDay, float z, boolean enableHeadlight) {
        this(parent, userCar, position, timesOfDay, z, enableHeadlight, true);
    }

    protected CarEntity(WorldViewer parent, UserCar userCar, Vector2 position, TimesOfDay timesOfDay, float z, boolean enableHeadlight, boolean useCamera) {
        if (parent == null) {
            throw new IllegalArgumentException("patent cannot be null");
        }
        this.parent = parent;
        this.userCar = userCar;
        this.baseCar = null;
        initialize(new CarParams().setCarId(userCar.getId()).setConfig(userCar.getConfig()).setBaseId(userCar.getBaseId()).setSig(userCar.getSig()).setUseCamera(useCamera).setPosition(position), timesOfDay, z, enableHeadlight);
    }

    protected CarEntity(WorldViewer parent, UserCar userCar, WorldObjectType type, CarParams carParams, float z, boolean enableHeadlight, TimesOfDay timesOfDay) {
        if (parent == null) {
            throw new IllegalArgumentException("patent cannot be null");
        }
        this.parent = parent;
        this.userCar = userCar;
        this.baseCar = null;
        this.carObject = WorldManager.getInstance().createCar(type, carParams);
        this.carObject.getData().getStaticData().getEngine().gearsCount = userCar.getConfig().GEARS;
        this.obd2 = new OBD2(this.carObject.getPid(), this.carObject.getData(), this.carObject);
        this.carRender = new CarRender(this, getCarVisual(), getPaint(), enableHeadlight, parent.getConfig().enableBackWheel);
        this.carSound = CarSoundFactory.createDymmy();
        this.z = z;
        this.visible = false;
        this.disposed = false;
        this.observable = new Observable();
        this.scaleOrigin = new Vector2();
        setTimesOfDay(timesOfDay);
    }

    protected CarEntity(WorldViewer parent, BaseCar baseCar, Vector2 position, TimesOfDay timesOfDay, float z, boolean enableHeadlight) {
        if (parent == null) {
            throw new IllegalArgumentException("patent cannot be null");
        }
        this.parent = parent;
        this.userCar = null;
        this.baseCar = baseCar;
        initialize(new CarParams().setConfig(baseCar.getConfig()).setBaseId(baseCar.getBaseId()).setSig(baseCar.getConfig().getSig()).setUseCamera(false).setPosition(position), timesOfDay, z, enableHeadlight);
    }

    protected void initialize(CarParams carParams, TimesOfDay timesOfDay, float z, boolean enableHeadlight) {
        this.carObject = WorldManager.getInstance().createCar(WorldObjectType.LOCAL, carParams);
        this.obd2 = new OBD2(this.carObject.getPid(), this.carObject.getData(), this.carObject);
        this.carRender = new CarRender(this, getCarVisual(), getPaint(), enableHeadlight, this.parent.getConfig().enableBackWheel);
        this.carSound = CarSoundFactory.createDymmy();
        this.z = z;
        this.visible = false;
        this.disposed = false;
        this.observable = new Observable();
        this.scaleOrigin = new Vector2();
        setTimesOfDay(timesOfDay);
    }

    public void updatePaint(CarVisual visual, Paint paint) {
        this.carRender.updatePaint(visual, paint);
    }

    public void updatePaint(Paint paint) {
        this.carRender.updatePaint(paint);
        notifyEvent(this, 10, new Object[0]);
    }

    public void updateConfig(CarConfig carConfig) {
        this.carObject.getControl().updateConfig(carConfig, null);
        this.carObject.getControl().setHandBraking(true);
        notifyEvent(this, 12, new Object[0]);
    }

    public void updateConfig(CarConfig carConfig, Vector2 position) {
        this.carObject.getControl().updateConfig(carConfig, position);
        this.carObject.getControl().setHandBraking(true);
        notifyEvent(this, 12, new Object[0]);
    }

    public void updateMuffler(CarVisual visual) {
        this.carRender.updateMuffler(visual);
    }

    public void update(float delta) {
        this.carObject.update(delta);
        this.carRender.update(delta);
        this.carSound.update(delta);
        if (!isVisible() && this.updateCounter >= 2) {
            setVisible(true);
            this.updateCounter = 0;
        }
        if (!isVisible()) {
            this.updateCounter++;
        }
    }

    public WorldViewer getViewer() {
        return this.parent;
    }

    public CarVisual getCarVisual() {
        return isBase() ? this.baseCar.getVisual() : this.userCar.getVisual();
    }

    public Paint getPaint() {
        return isBase() ? this.baseCar.getPaint() : this.userCar.getPaint();
    }

    public boolean isBase() {
        return this.baseCar != null;
    }

    public UserCar getUserCar() {
        return this.userCar;
    }

    public BaseCar getBaseCar() {
        return this.baseCar;
    }

    public Vector2 getPosition() {
        return this.carObject.getData().getChassisBodyPosition();
    }

    public float getRotation() {
        return this.carObject.getData().getChassisBodyRotation();
    }

    public CarData getCarData() {
        return this.carObject.getData();
    }

    public CarControl getCarControl() {
        return this.carObject.getControl();
    }

    public boolean isCreated() {
        return this.carObject != null && this.carObject.isCreated();
    }

    public OBD2 getObd2() {
        return this.obd2;
    }

    public CarRender getCarRender() {
        return this.carRender;
    }

    public ICarSound getCarSound() {
        return this.carSound;
    }

    public void setCarSound(ICarSound carSound) {
        this.carSound.dispose();
        this.carSound = carSound;
    }

    public String getPid() {
        return this.carObject.getPid();
    }

    public float getZ() {
        return this.z;
    }

    public void setZ(float z) {
        this.z = z;
    }

    public boolean isVisible() {
        return this.visible && isCreated();
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isDisposed() {
        return this.disposed;
    }

    public boolean isFlip() {
        return this.flip;
    }

    public void setFlip(boolean flip) {
        this.flip = flip;
    }

    public float getScale() {
        return this.parent.getWorldCamera().computeScaleFactor(this.z);
    }

    public Vector2 getScaleOrigin() {
        this.scaleOrigin.x = this.carObject.getData().getFrontWheelBodyPosition().x;
        this.scaleOrigin.y = this.carObject.getData().getFrontWheelBodyPosition().y - this.carObject.getData().getStaticData().getFrontWheel().totalWheelRadius;
        return this.scaleOrigin;
    }

    @Override // mobi.sr.game.car.effects.EffectLifecycleListener
    public void onCreate(IEffect effect) {
    }

    @Override // mobi.sr.game.car.effects.EffectLifecycleListener
    public void onRemove(IEffect effect) {
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.disposed) {
            throw new IllegalStateException("entity was disposed!");
        }
        this.carObject.dispose();
        this.carObject = null;
        this.carSound.dispose();
        this.carSound = null;
        this.carRender.dispose();
        this.carRender = null;
        this.disposed = true;
        this.parent.onDisposed(this);
        notifyEvent(this, 13, new Object[0]);
        this.observable.removeAllObservers();
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void addObserver(IObserver observer) {
        this.observable.addObserver(observer);
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void removeObserver(IObserver observer) {
        this.observable.removeObserver(observer);
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void notifyEvent(Object sender, int event, Object... args) {
        this.observable.notifyEvent(sender, event);
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public TimesOfDay getTimesOfDay() {
        return this.timesOfDay;
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public void setTimesOfDay(TimesOfDay timesOfDay) {
        if (this.timesOfDay != timesOfDay) {
            this.timesOfDay = timesOfDay;
            this.carRender.setTimesOfDay(timesOfDay);
        }
    }
}

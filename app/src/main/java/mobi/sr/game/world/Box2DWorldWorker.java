package mobi.sr.game.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.IntMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import mobi.sr.game.car.physics.Car;
import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.car.physics.CarParams;
import mobi.sr.game.car.physics.WorldCarObject;
import mobi.sr.game.car.physics.part.Camera;
import mobi.sr.game.ground.physics.IGround;
import mobi.sr.game.ground.physics.WorldGroundFactory;
import mobi.sr.game.objects.ObjectsContactListener;
import mobi.sr.game.objects.overpass.physics.IOverpass;
import mobi.sr.game.objects.overpass.physics.Overpass;
import mobi.sr.game.objects.overpass.physics.OverpassFacade;
import net.engio.mbassy.bus.MBassador;
import net.engio.mbassy.bus.config.BusConfiguration;
import net.engio.mbassy.bus.config.Feature;
import net.engio.mbassy.bus.error.IPublicationErrorHandler;
import net.engio.mbassy.bus.error.PublicationError;
import org.apache.commons.configuration2.tree.DefaultExpressionEngineSymbols;

/* JADX INFO: loaded from: classes3.dex */
public class Box2DWorldWorker implements WorldWorker {
    private static final String TAG = "Box2DWorldWorker";
    public static final float WORLD_GRAVITY = -9.8f;
    private boolean alwaysContinuousRendering;
    private volatile boolean created;
    private volatile int fps;
    private float fpsTimer;
    private long frameStart;
    private int frames;
    private IGround ground;
    private int id;
    private boolean inited;
    private long lastStepTime;
    private Overpass overpass;
    private boolean requestRemoveAllHandlers;
    private volatile boolean started;
    private volatile float worldTime;
    private boolean hasScreen = true;
    private World world = new World(new Vector2(0.0f, -9.8f), true);
    private ObjectsContactListener contactListener = new ObjectsContactListener();
    private float timeScale = 1.0f;
    private float renderFps = 60.0f;
    private int carIndexCounter = 0;
    private List<CarObject> cars = new ArrayList();
    private ReentrantLock lock = new ReentrantLock();
    private WorldGroundFactory groundFactory = WorldGroundFactory.newInstance();
    private IntMap<WorldHandler> handlers = new IntMap<>();
    private AtomicInteger handleIndexCounter = new AtomicInteger(1);
    private Queue<WorldWorker.Pair<Integer, WorldHandler>> creationQueue = new ConcurrentLinkedQueue();
    private Queue<Integer> destructionQueue = new ConcurrentLinkedQueue();
    private Queue<WorldWorker.Pair<Integer, Object>> dataQueue = new ConcurrentLinkedQueue();
    private Queue<WorldWorker.Pair<WorldObject, Object>> createObjectQueue = new ConcurrentLinkedQueue();
    private Queue<WorldObject> destroyObjectQueue = new ConcurrentLinkedQueue();
    private MBassador<WorldEvent> bus = new MBassador<>(new BusConfiguration().addFeature(Feature.SyncPubSub.Default()).addFeature(Feature.AsynchronousHandlerInvocation.Default()).addFeature(Feature.AsynchronousMessageDispatch.Default()).addPublicationErrorHandler(new IPublicationErrorHandler() { // from class: mobi.sr.game.world.Box2DWorldWorker.1
        @Override // net.engio.mbassy.bus.error.IPublicationErrorHandler
        public void handleError(PublicationError error) {
            error.getCause().printStackTrace();
        }
    }));

    public Box2DWorldWorker(int id) {
        this.id = id;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public int getId() {
        return this.id;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            if (!this.inited && WorldManager.id() == 0) {
                WorldManager.setId(this.id);
                this.inited = true;
            }
            while (this.started) {
                long start = System.nanoTime();
                step();
                long delta = System.nanoTime() - start;
                long sleep = WorldWorker.WORLD_STEP - delta;
                this.frames++;
                long t = System.nanoTime();
                if (t - this.frameStart >= 1000000000) {
                    this.fps = this.frames;
                    this.frames = 0;
                    this.frameStart = t;
                }
                if (sleep > 0) {
                    long mills = sleep / 1000000;
                    int nanos = (int) (sleep % 1000000);
                    if (mills > 0) {
                        Thread.sleep(mills, nanos);
                    }
                } else {
                    Thread.yield();
                }
                if (!this.started) {
                    return;
                }
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
            this.started = false;
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void start() {
        if (!this.started) {
            this.started = true;
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public MBassador<WorldEvent> getBus() {
        return this.bus;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public int getFps() {
        return this.fps;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public float getWorldTime() {
        return this.worldTime;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void setWorldTime(float worldTime) {
        this.worldTime = worldTime;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public List<CarObject> getCars() {
        return this.cars;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public World getWorld() {
        return this.world;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public IGround getGround() {
        return this.ground;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public Overpass getOverpass() {
        return this.overpass;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void stop() {
        if (this.started) {
            this.started = false;
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void step() {
        int handle;
        this.lock.lock();
        try {
            float step = 0.003125f * Math.min(this.timeScale, 1.0f);
            if (!this.alwaysContinuousRendering) {
                renderStep(step);
            }
            if (this.world != null) {
                if (this.lastStepTime == 0) {
                    this.lastStepTime = System.currentTimeMillis();
                }
                if (this.created) {
                    processObjectCreation();
                    processObjectDestroying();
                }
                this.world.step(step, 2, 1);
                this.worldTime += step;
                for (CarObject carObject : this.cars) {
                    carObject.update(step);
                }
            }
            while (true) {
                WorldWorker.Pair<Integer, WorldHandler> element = this.creationQueue.poll();
                if (element == null) {
                    break;
                }
                this.handlers.put(element.first.intValue(), element.second);
                element.second.create(this);
            }
            while (true) {
                Integer handleToRemove = this.destructionQueue.poll();
                if (handleToRemove == null) {
                    break;
                }
                WorldHandler handler = this.handlers.remove(handleToRemove.intValue());
                if (handler != null) {
                    handler.destroy();
                }
            }
            if (this.requestRemoveAllHandlers) {
                this.requestRemoveAllHandlers = false;
                Iterator<WorldHandler> it = this.handlers.values().iterator();
                while (it.hasNext()) {
                    it.next().destroy();
                }
                this.handlers.clear();
            }
            if (this.world != null) {
                while (true) {
                    WorldWorker.Pair<Integer, Object> dataElement = this.dataQueue.poll();
                    if (dataElement == null) {
                        break;
                    }
                    System.out.println("dataQueue.peek() = " + this.dataQueue.peek());
                    WorldHandler handler2 = this.handlers.get(dataElement.first.intValue());
                    if (handler2 != null) {
                        handler2.onDataReceived(dataElement.second);
                    }
                }
                for (WorldHandler worldHandler : this.handlers.values()) {
                    if (!worldHandler.update(step) && (handle = this.handlers.findKey(worldHandler, true, 0)) > 0) {
                        this.destructionQueue.add(Integer.valueOf(handle));
                    }
                }
            }
        } finally {
            this.lock.unlock();
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public float getTimeScale() {
        return this.timeScale;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void setTimeScale(float timeScale) {
        this.lock.lock();
        try {
            this.timeScale = timeScale;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public float getRenderFps() {
        return this.renderFps;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void setRenderFps(float renderFps) {
        this.renderFps = !(renderFps < 0.0f) ? Math.min(renderFps, 60.0f) : 60.0f;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public ReentrantLock getLock() {
        return this.lock;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void setAlwaysContinuousRendering(boolean alwaysContinuousRendering) {
        this.alwaysContinuousRendering = alwaysContinuousRendering;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void createWorld() {
        this.lock.lock();
        try {
            destroyWorld();
            this.world = new World(new Vector2(0.0f, -9.8f), true);
            this.world.setContactListener(this.contactListener);
            this.world.setAutoClearForces(true);
            this.world.setContinuousPhysics(false);
            this.timeScale = 1.0f;
            this.worldTime = 0.0f;
            this.created = true;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void destroyWorld() {
        this.lock.lock();
        try {
            if (this.world != null) {
                this.destroyObjectQueue.clear();
                this.world.setContactListener(null);
                this.world.dispose();
                this.world = null;
                this.created = false;
            }
        } finally {
            this.lock.unlock();
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public boolean isWorldCreated() {
        return this.created;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public <T> IGround createGround(IGround.GroundType type, T params) {
        this.lock.lock();
        try {
            if (this.ground != null) {
                destroyGround();
            }
            this.ground = this.groundFactory.createGround(this.world, type, params);
            return this.ground;
        } finally {
            this.lock.unlock();
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void destroyGround() {
        this.lock.lock();
        try {
            if (this.ground != null) {
                this.ground.destroy(this.world);
                this.ground = null;
            }
        } finally {
            this.lock.unlock();
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public IOverpass createOverpass(Vector2 position, float distance) {
        this.lock.lock();
        try {
            if (this.overpass != null) {
                destroyOverpass();
            }
            this.overpass = new Overpass(this.world, position, distance);
            return new OverpassFacade(this.overpass);
        } finally {
            this.lock.unlock();
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void destroyOverpass() {
        this.lock.lock();
        try {
            if (this.overpass != null) {
                this.overpass.destroy(this.world);
                this.overpass = null;
            }
        } finally {
            this.lock.unlock();
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public CarObject createCar(CarParams params) {
        WorldCarObject object = new WorldCarObject(this);
        object.setPid(generatePID(params));
        this.createObjectQueue.offer(new WorldWorker.Pair<>(object, params));
        return object;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void destroyCar(WorldCarObject carObject) {
        this.destroyObjectQueue.offer(carObject);
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void registerCar(CarObject carObject) {
        this.lock.lock();
        try {
            this.cars.add(carObject);
        } finally {
            this.lock.unlock();
        }
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void unregisterCar(CarObject carObject) {
        this.cars.remove(carObject);
    }

    @Override // mobi.sr.game.world.WorldWorker
    public int addHandler(WorldHandler worldHandler) {
        int handler = generateHandle();
        this.creationQueue.add(new WorldWorker.Pair<>(Integer.valueOf(handler), worldHandler));
        return handler;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public boolean removeHandler(int handle) {
        this.destructionQueue.add(Integer.valueOf(handle));
        return true;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void removeAllHandlers() {
        this.requestRemoveAllHandlers = true;
    }

    @Override // mobi.sr.game.world.WorldWorker
    public void postData(int handle, Object data) {
        System.out.println("Box2DWorldWorker.postData");
        System.out.println("handle = [" + handle + "], data = [" + data + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
        this.dataQueue.add(new WorldWorker.Pair<>(Integer.valueOf(handle), data));
    }

    @Override // mobi.sr.game.world.WorldWorker
    public CarObject findCarObject(String pid) {
        for (CarObject carObject : this.cars) {
            if (carObject.getPid().equals(pid)) {
                return carObject;
            }
        }
        return null;
    }

    private String generatePID(Car car) {
        String pid = car.getCarId() + "_" + car.getBaseId() + "_" + this.carIndexCounter;
        this.carIndexCounter++;
        return pid;
    }

    private String generatePID(CarParams carParams) {
        String pid = carParams.getCarId() + "_" + carParams.getBaseId() + "_" + this.carIndexCounter;
        this.carIndexCounter++;
        return pid;
    }

    private int generateHandle() {
        return this.handleIndexCounter.incrementAndGet();
    }

    private void renderStep(float step) {
        if (Gdx.graphics == null) {
            this.hasScreen = false;
        }
        if (this.hasScreen && !Gdx.graphics.isContinuousRendering()) {
            this.fpsTimer = (this.renderFps != 0.0f ? step / Math.min(this.timeScale, 1.0f) : 0.0f) + this.fpsTimer;
            if (this.renderFps != 0.0f && this.fpsTimer > 1.0f / this.renderFps) {
                Gdx.graphics.requestRendering();
                this.fpsTimer = 0.0f;
            }
        }
    }

    private void processObjectCreation() {
        while (true) {
            WorldWorker.Pair<WorldObject, Object> element = this.createObjectQueue.poll();
            if (element != null) {
                if ((element.first instanceof WorldCarObject) && (element.second instanceof CarParams)) {
                    internalCreateCar((WorldCarObject) element.first, (CarParams) element.second);
                }
            } else {
                return;
            }
        }
    }

    private void processObjectDestroying() {
        while (true) {
            WorldObject element = this.destroyObjectQueue.poll();
            if (element != null) {
                if (element instanceof WorldCarObject) {
                    internalDestroyCar((WorldCarObject) element);
                }
            } else {
                return;
            }
        }
    }

    private void internalCreateCar(WorldCarObject carObject, CarParams params) {
        if (isWorldCreated()) {
            Car car = new Car(this.world, this.bus, params.getSig());
            car.setBaseId(params.getBaseId()).setCarId(params.getCarId()).build(car);
            car.updateConfig(params.getConfig(), params.getPosition());
            if (!params.isUseCamera()) {
                Camera camera = (Camera) car.getCamera();
                camera.destroy(this.world);
            }
            String pid = (carObject.getPid() == null || carObject.getPid().isEmpty()) ? generatePID(car) : carObject.getPid();
            car.setPid(pid);
            carObject.create(car);
        }
    }

    private void internalDestroyCar(WorldCarObject carObject) {
        unregisterCar(carObject);
        carObject.destroy();
    }
}

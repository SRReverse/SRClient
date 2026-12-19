package mobi.sr.game.world;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.LongMap;
import com.google.protobuf.InvalidProtocolBufferException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import mobi.square.common.net.IDataListener;
import mobi.square.common.net.Pack;
import mobi.square.common.net.connector.Connector;
import mobi.square.common.net.connector.DataListener;
import mobi.square.common.net.connector.IConnectorListener;
import mobi.square.common.net.connector.PackListener;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.car.physics.CarParams;
import mobi.sr.game.car.physics.ClientCarObject;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.car.physics.LocalCarObject;
import mobi.sr.game.car.physics.ServerCarObject;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.ground.physics.IGround;
import mobi.sr.game.objects.overpass.physics.IOverpass;
import mobi.sr.game.world.handler.SendCarDataHandler;
import mobi.sr.lobby.Endpoint;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.race.net.CarNetEvent;
import net.engio.mbassy.bus.MBassador;
import net.engio.mbassy.listener.Handler;
import org.apache.commons.configuration2.tree.DefaultExpressionEngineSymbols;

/* JADX INFO: loaded from: classes.dex */
public class WorldManager implements Disposable {
    public static final int WORKERS_POOL_LIMIT = 20;
    private MBassador<WorldEvent> bus;
    private Connector connector;
    private static WorldManager instance;
    private boolean singleMode;
    private static ThreadLocal<Integer> workerIdHolder = new ThreadLocal<>();
    private boolean started = false;
    private WorldDataListener worldDataListener = new WorldDataListener();
    private LongMap<List<Endpoint.CarNetEventListener>> carNetEventListeners = new LongMap<>();
    private ConcurrentMap<Integer, WorldWorker> workers = new ConcurrentHashMap();
    private ConcurrentMap<Integer, MBassador<WorldEvent>> buses = new ConcurrentHashMap();
    private ConcurrentMap<Integer, Integer> sendDataHandlers = new ConcurrentHashMap();
    private int lastWorkerId = 1;
    private AtomicInteger workerIdCounter = new AtomicInteger(0);

    private WorldManager(boolean singleMode) {
        this.singleMode = singleMode;
        initWorkerPool();
    }

    public static int id() {
        Object id = workerIdHolder.get();
        if (id == null) {
            id = 0;
        }
        return ((Integer) id).intValue();
    }

    static void setId(int id) {
        workerIdHolder.set(Integer.valueOf(id));
    }

    public static WorldManager getInstance() {
        if (instance == null) {
            instance = new WorldManager(false);
        }
        return instance;
    }

    public static WorldManager getInstance(boolean singleMode) {
        if (instance == null) {
            instance = new WorldManager(singleMode);
        }
        return instance;
    }

    public MBassador getBus() {
        return this.bus;
    }

    public WorldManager setBus(MBassador<WorldEvent> bus) {
        this.bus = bus;
        return this;
    }

    public WorldManager registerBus(int workerId, MBassador<WorldEvent> bus) {
        this.buses.put(Integer.valueOf(workerId), bus);
        return this;
    }

    public WorldManager unregisterBus(int workerId, MBassador<WorldEvent> bus) {
        this.buses.remove(Integer.valueOf(workerId), bus);
        return this;
    }

    public Connector getConnector() {
        return this.connector;
    }

    public WorldManager setConnector(Connector connector) {
        this.connector = connector;
        initListeners();
        return this;
    }

    public void start() {
        if (!this.started) {
            this.started = true;
            startWorkers();
        }
    }

    public boolean isStarted() {
        return this.started;
    }

    public void stop() {
        if (this.started) {
            this.started = false;
            stopWorkers();
        }
    }

    public ReentrantLock getLock() {
        return getLock(this.lastWorkerId);
    }

    public ReentrantLock getLock(int workerId) {
        return getWorldWorker(workerId).getLock();
    }

    public int getFps() {
        return getWorldWorker(this.lastWorkerId).getFps();
    }

    public float getWorldTime() {
        return getWorldTime(this.lastWorkerId);
    }

    public float getWorldTime(int workerId) {
        return getWorldWorker(workerId).getWorldTime();
    }

    public World getWorld() {
        return getWorld(this.lastWorkerId);
    }

    public World getWorld(int workerId) {
        return getWorldWorker(workerId).getWorld();
    }

    public float getTimeScale() {
        return getTimeScale(this.lastWorkerId);
    }

    public void setTimeScale(float timeScale) {
        setTimeScale(this.lastWorkerId, timeScale);
    }

    public float getTimeScale(int workerId) {
        return getWorldWorker(workerId).getTimeScale();
    }

    public void setTimeScale(int workerId, float timeScale) {
        getWorldWorker(workerId).setTimeScale(timeScale);
    }

    public float getRenderFps() {
        return getRenderFps(this.lastWorkerId);
    }

    public void setRenderFps(float renderFps) {
        setRenderFps(this.lastWorkerId, renderFps);
    }

    public float getRenderFps(int workerId) {
        return getWorldWorker(workerId).getRenderFps();
    }

    public void setRenderFps(int workerId, float renderFps) {
        getWorldWorker(workerId).setRenderFps(renderFps);
    }

    public void setAlwaysContinuousRendering(boolean alwaysContinuousRendering) {
        setAlwaysContinuousRendering(this.lastWorkerId, alwaysContinuousRendering);
    }

    public void setAlwaysContinuousRendering(int workerId, boolean alwaysContinuousRendering) {
        getWorldWorker(workerId).setAlwaysContinuousRendering(alwaysContinuousRendering);
    }

    public int createWorld() {
        WorldWorker worldWorker = obtainAvailable();
        createWorld(worldWorker.getId());
        this.lastWorkerId = worldWorker.getId();
        return this.lastWorkerId;
    }

    public void createWorld(int workerId) {
        getWorldWorker(workerId).createWorld();
    }

    public void destroyWorld() {
        destroyWorld(this.lastWorkerId);
    }

    public void destroyWorld(int workerId) {
        getWorldWorker(workerId).destroyWorld();
    }

    public <T> IGround createGround(IGround.GroundType type, T params) {
        return createGround(this.lastWorkerId, type, params);
    }

    public <T> IGround createGround(int workerId, IGround.GroundType type, T params) {
        return getWorldWorker(workerId).createGround(type, params);
    }

    public void destroyGround() {
        destroyGround(this.lastWorkerId);
    }

    public void destroyGround(int workerId) {
        getWorldWorker(workerId).destroyGround();
    }

    public IOverpass createOverpass(Vector2 position, float distance) {
        return createOverpass(this.lastWorkerId, position, distance);
    }

    public IOverpass createOverpass(int workerId, Vector2 position, float distance) {
        return getWorldWorker(workerId).createOverpass(position, distance);
    }

    public void destroyOverpass() {
        destroyOverpass(this.lastWorkerId);
    }

    public void destroyOverpass(int workerId) {
        getWorldWorker(workerId).destroyOverpass();
    }

    @Handler
    public void handleWorldEvent(WorldEvent event) {
        if (!(event instanceof WorldCarEvent)) {
            MBassador<WorldEvent> bus = this.buses.get(Integer.valueOf(event.getWorkerId()));
            if (bus == null) {
                bus = this.bus;
            }
            bus.post(event).asynchronously();
        }
    }

    public CarObject createCar(WorldObjectType type, CarParams params) {
        return createCar(this.lastWorkerId, type, params);
    }

    public CarObject createCar(int workerId, WorldObjectType type, CarParams params) {
        WorldWorker worldWorker = getWorldWorker(workerId);
        switch (type) {
            case LOCAL:
                CarObject carObject = worldWorker.createCar(params).init(this);
                worldWorker.registerCar(carObject);
                CarObject resultObject = new LocalCarObject(worldWorker.getBus(), this.bus, carObject).init(this);
                resultObject.update(0.0f);
                return resultObject;
            case CLIENT:
                CarObject clientCarObject = new ClientCarObject(params.getCarId(), params.getEndpoint(), null);
                worldWorker.registerCar(clientCarObject);
                CarObject resultClient = new LocalCarObject(null, this.bus, clientCarObject).init(this);
                resultClient.update(0.0f);
                clientCarObject.getControl().refillStaticData();
                return resultClient;
            case HOST:
                if (!this.sendDataHandlers.containsKey(Integer.valueOf(workerId))) {
                    this.sendDataHandlers.put(Integer.valueOf(workerId), Integer.valueOf(addHandler(workerId, new SendCarDataHandler(params.getEndpoint()))));
                }
                CarObject hostCarObject = worldWorker.createCar(params);
                CarObject serverHostObject = new ServerCarObject(params.getCarId(), params.getEndpoint(), hostCarObject);
                CarObject clientHostObject = new ClientCarObject(params.getCarId(), params.getEndpoint(), serverHostObject);
                worldWorker.registerCar(clientHostObject);
                postData(workerId, this.sendDataHandlers.get(Integer.valueOf(workerId)).intValue(), hostCarObject.getPid());
                CarObject resultHost = new LocalCarObject(null, this.bus, clientHostObject).init(this);
                resultHost.update(0.0f);
                return resultHost;
            case SERVER:
                CarObject serverCarObject = worldWorker.createCar(params);
                CarObject serverObject = new ServerCarObject(params.getCarId(), params.getEndpoint(), serverCarObject);
                worldWorker.registerCar(serverObject);
                return serverObject;
            default:
                return null;
        }
    }

    public void destroyCar(CarObject carObject) {
        destroyCar(this.lastWorkerId, carObject);
    }

    public void destroyCar(int workerId, CarObject carObject) {
        ReentrantLock lock = getLock(workerId);
        lock.lock();
        try {
            if (this.sendDataHandlers.containsKey(Integer.valueOf(workerId))) {
                removeHandler(this.sendDataHandlers.get(Integer.valueOf(workerId)).intValue());
                this.sendDataHandlers.remove(Integer.valueOf(workerId));
            }
            getWorldWorker(workerId).unregisterCar(carObject);
            carObject.dispose();
        } finally {
            lock.unlock();
        }
    }

    @Deprecated
    public ICar createNetCar(UserCar userCar, Vector2 position, boolean useCamera, long lobbyId, boolean remote, boolean host) {
        return null;
    }

    public int addHandler(WorldHandler worldHandler) {
        return addHandler(this.lastWorkerId, worldHandler);
    }

    public int addHandler(int workerId, WorldHandler worldHandler) {
        return getWorldWorker(workerId).addHandler(worldHandler);
    }

    public boolean removeHandler(int handle) {
        return removeHandler(this.lastWorkerId, handle);
    }

    public boolean removeHandler(int workerId, int handle) {
        System.out.println("WorldManager.removeHandler");
        System.out.println("workerId = [" + workerId + "], handle = [" + handle + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
        return getWorldWorker(workerId).removeHandler(handle);
    }

    public void removeAllHandlers(int workerId) {
        getWorldWorker(workerId).removeAllHandlers();
    }

    public void postData(int handle, Object data) {
        postData(this.lastWorkerId, handle, data);
    }

    public void postData(int workerId, int handle, Object data) {
        getWorldWorker(workerId).postData(handle, data);
    }

    public void sendPack(Pack pack) {
        this.connector.sendPackWithFlush(pack);
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.connector.removeListener((IDataListener) this.worldDataListener);
        this.connector.removeListener((IConnectorListener) this.worldDataListener);
    }

    public void sendCarData(long lobbyId, List<CarDataContainer.CarDataProto> carData, float time) {
        sendCarEvent(lobbyId, 0L, CarEvent.CarEventProto.CarEventType.DATA, 0.0f, carData, time);
    }

    public void sendCarEvent(long lobbyId, long carId, CarEvent.CarEventProto.CarEventType type, float value) {
        sendCarEvent(lobbyId, carId, type, value, null, 0.0f);
    }

    public void addCarEventListener(long carId, Endpoint.CarNetEventListener listener) {
        synchronized (this.carNetEventListeners) {
            if (!this.carNetEventListeners.containsKey(carId)) {
                this.carNetEventListeners.put(carId, new LinkedList());
            }
            this.carNetEventListeners.get(carId).add(listener);
        }
    }

    public void removeCarEventListener(long carId) {
        synchronized (this.carNetEventListeners) {
            List<Endpoint.CarNetEventListener> listeners = this.carNetEventListeners.get(carId);
            if (listeners != null) {
                listeners.clear();
            }
        }
    }

    public void removeCarEventListener(long carId, Endpoint.CarNetEventListener listener) {
        synchronized (this.carNetEventListeners) {
            List<Endpoint.CarNetEventListener> listeners = this.carNetEventListeners.get(carId);
            if (listeners != null) {
                listeners.remove(listener);
            }
        }
    }

    private void initListeners() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNetworkData(Pack pack) {
        int method = pack.getMethod();
        try {
            if (method == Methods.onCarEvent.getId()) {
                handleCarEvents(pack);
            }
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
        }
    }

    private void handleCarEvents(Pack pack) throws InvalidProtocolBufferException {
        if (pack != null && !pack.isError()) {
            CarNetEvent event = CarNetEvent.valueOf(pack.readBytes());
            synchronized (this.carNetEventListeners) {
                if (event.getType().equals(CarEvent.CarEventProto.CarEventType.DATA)) {
                    ReentrantLock lock = getLock();
                    lock.lock();
                    try {
                        for (List<Endpoint.CarNetEventListener> eventListeners : this.carNetEventListeners.values()) {
                            for (Endpoint.CarNetEventListener listener : eventListeners) {
                                listener.onCarNetEvent(event);
                            }
                        }
                        lock.unlock();
                    } catch (Throwable th) {
                        lock.unlock();
                        throw th;
                    }
                }
            }
        }
    }

    private void sendCarEvent(long lobbyId, long carId, CarEvent.CarEventProto.CarEventType type, float value, List<CarDataContainer.CarDataProto> carData, float time) {
        Pack pack = Pack.newInstance(Methods.sendCarEvent.getId());
        CarNetEvent event = new CarNetEvent().setType(type).setTimestamp(System.currentTimeMillis()).setData(carData);
        pack.writeBytes(event.toProto().toByteArray());
        this.connector.sendPackWithFlush(pack, new PackListener() { // from class: mobi.sr.game.world.WorldManager.1
            @Override // mobi.square.common.net.connector.PackListener, mobi.square.common.net.IDataListener
            public void onData(Pack pack2) {
            }
        });
    }

    private void initWorkerPool() {
        int threads = this.singleMode ? 1 : Runtime.getRuntime().availableProcessors() + 1;
        for (int i = 0; i < threads; i++) {
            int id = this.workerIdCounter.incrementAndGet();
            this.workers.put(Integer.valueOf(id), new Box2DWorldWorker(id));
        }
    }

    private void startWorkers() {
        Iterator<Integer> it = this.workers.keySet().iterator();
        while (it.hasNext()) {
            int id = it.next().intValue();
            WorldWorker worldWorker = this.workers.get(Integer.valueOf(id));
            worldWorker.start();
            Thread thread = new Thread(worldWorker, "world-worker-" + id);
            thread.setPriority(10);
            thread.start();
            worldWorker.getBus().subscribe(this);
        }
    }

    private void stopWorkers() {
        Iterator<Integer> it = this.workers.keySet().iterator();
        while (it.hasNext()) {
            int id = it.next().intValue();
            WorldWorker worldWorker = this.workers.get(Integer.valueOf(id));
            worldWorker.stop();
        }
    }

    public synchronized WorldWorker obtainAvailable() {
        WorldWorker worldWorker;
        Iterator<WorldWorker> it = this.workers.values().iterator();
        while (it.hasNext()) {
            worldWorker = it.next();
            if (!worldWorker.isWorldCreated()) {
            }
        }
        worldWorker = addWorker();
        return worldWorker;
    }

    private WorldWorker addWorker() {
        if (this.workers.size() >= 20) {
            return null;
        }
        int id = this.workerIdCounter.incrementAndGet();
        WorldWorker worldWorker = new Box2DWorldWorker(id);
        this.workers.put(Integer.valueOf(id), worldWorker);
        worldWorker.start();
        Thread thread = new Thread(worldWorker, "world-worker-" + id);
        thread.setPriority(10);
        thread.start();
        worldWorker.getBus().subscribe(this);
        return worldWorker;
    }

    private WorldWorker getWorldWorker(int id) {
        WorldWorker worldWorker = this.workers.get(Integer.valueOf(id));
        if (worldWorker == null) {
            throw new IllegalArgumentException("no worker found for ID=" + id);
        }
        return worldWorker;
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class WorldDataListener extends DataListener implements IConnectorListener {
        private WorldDataListener() {
        }

        @Override // mobi.square.common.net.IDataListener
        public void onData(Pack pack) {
            WorldManager.this.handleNetworkData(pack);
        }

        @Override // mobi.square.common.net.connector.IConnectorListener
        public void handleState(boolean isConnected) {
        }

        @Override // mobi.square.common.net.connector.IConnectorListener
        public void onConnecting() {
        }

        @Override // mobi.square.common.net.connector.IConnectorListener
        public void onConnected() {
        }

        @Override // mobi.square.common.net.connector.IConnectorListener
        public void onDisconnected() {
        }

        @Override // mobi.square.common.net.connector.IConnectorListener
        public void onError(Exception e) {
        }
    }
}

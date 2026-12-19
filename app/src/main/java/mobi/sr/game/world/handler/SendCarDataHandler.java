package mobi.sr.game.world.handler;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.car.physics.data.WorldCarData;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.game.world.WorldHandler;
import mobi.sr.game.world.WorldWorker;
import mobi.sr.lobby.Endpoint;
import mobi.sr.logic.race.net.CarNetEvent;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class SendCarDataHandler implements WorldHandler {
    public static final float SEND_DATA_TIME = 0.022222223f;
    private Endpoint endpoint;
    private float updateTime;
    private WorldWorker worker;
    private ConcurrentMap<String, Queue<WorldEvent>> eventQueues = new ConcurrentHashMap();
    private List<String> cars = new ArrayList();

    public SendCarDataHandler(Endpoint endpoint) {
        this.endpoint = endpoint;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void create(WorldWorker worker) {
        System.out.println("SendCarDataHandler.create");
        this.worker = worker;
        worker.getBus().subscribe(this);
    }

    @Override // mobi.sr.game.world.WorldHandler
    public boolean update(float step) {
        if (this.updateTime >= 0.022222223f * this.worker.getTimeScale()) {
            this.updateTime = 0.0f;
            List<CarDataContainer.CarDataProto> data = new ArrayList<>(this.cars.size());
            for (String pid : this.cars) {
                CarObject carObject = this.worker.findCarObject(pid);
                if (carObject == null) {
                    return false;
                }
                WorldCarData carData = (WorldCarData) carObject.getLast().getData();
                Queue<WorldEvent> queue = this.eventQueues.get(pid);
                if (queue != null) {
                    while (queue.peek() != null) {
                        carData.events.add(queue.poll().setCarId(carData.getCarId()));
                    }
                }
                data.add(carData.toProto());
                carData.effects.clear();
                carData.events.clear();
                carData.carStaticData = null;
            }
            sendCarData(data, this.worker.getWorldTime());
        } else {
            this.updateTime += step;
        }
        return true;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void onDataReceived(Object data) {
        System.out.println("SendCarDataHandler.onDataReceived");
        System.out.println("data = " + data);
        if (data instanceof String) {
            this.cars.add((String) data);
        }
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void destroy() {
        System.out.println("SendCarDataHandler.destroy");
        this.worker.getBus().unsubscribe(this);
        this.endpoint = null;
        this.worker = null;
        this.cars = null;
    }

    @Handler
    public void handleWorldEvent(WorldCarEvent event) {
        if (!this.eventQueues.containsKey(event.getPid())) {
            this.eventQueues.put(event.getPid(), new ConcurrentLinkedQueue());
        }
        this.eventQueues.get(event.getPid()).offer(event);
    }

    private void sendCarData(List<CarDataContainer.CarDataProto> data, float time) {
        CarNetEvent event = new CarNetEvent().setType(CarEvent.CarEventProto.CarEventTypeProto.DATA).setTime(time).setTimestamp(System.currentTimeMillis()).setData(data);
        this.endpoint.send(event);
    }
}

package mobi.sr.logic.top;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes3.dex */
public class TopItem implements ProtoConvertor<mobi.sr.common.proto.compiled.Top.TopItemProto> {
    private UserCar car;
    private long id;
    private UserInfo info;
    private int place;
    private int points;
    private float time804;

    public static TopItem valueOf(byte[] data) throws GameException {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Top.TopItemProto proto = mobi.sr.common.proto.compiled.Top.TopItemProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static TopItem newInstance(mobi.sr.common.proto.compiled.Top.TopItemProto proto) {
        TopItem instance = new TopItem();
        instance.fromProto(proto);
        return instance;
    }

    public TopItem(long id) {
        this.id = -1L;
        this.info = null;
        this.car = null;
        this.points = -1;
        this.place = -1;
        this.time804 = -1.0f;
        this.id = id;
    }

    private TopItem() {
        this.id = -1L;
        this.info = null;
        this.car = null;
        this.points = -1;
        this.place = -1;
        this.time804 = -1.0f;
    }

    public long getId() {
        return this.id;
    }

    public UserInfo getInfo() {
        return this.info;
    }

    public void setInfo(UserInfo info) {
        this.info = info;
    }

    public UserCar getCar() {
        return this.car;
    }

    public void setCar(UserCar car) {
        this.car = car;
    }

    public int getPoints() {
        return this.points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getPlace() {
        return this.place;
    }

    public void setPlace(int place) {
        this.place = place;
    }

    public float getTime804() {
        return this.time804;
    }

    public void setTime804(float time804) {
        this.time804 = time804;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Top.TopItemProto proto) {
        reset();
        this.id = proto.getId();
        this.info = UserInfo.newInstance(proto.getInfo());
        this.car = UserCar.newInstance(proto.getCar());
        this.points = proto.getPoints();
        this.place = proto.getPlace();
        this.time804 = proto.getTime804();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Top.TopItemProto toProto() {
        mobi.sr.common.proto.compiled.Top.TopItemProto.Builder builder = mobi.sr.common.proto.compiled.Top.TopItemProto.newBuilder();
        builder.setId(this.id);
        builder.setInfo(this.info.toProto());
        builder.setCar(this.car.toProto());
        builder.setPoints(this.points);
        builder.setPlace(this.place);
        builder.setTime804(this.time804);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.points = -1;
        this.place = -1;
        this.time804 = -1.0f;
    }
}

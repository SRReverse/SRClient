package mobi.sr.logic.police;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class CarNumber implements ProtoConvertor<UserCar.CarNumberProto> {
    private long carId;
    private int region = 0;
    private int number = 0;
    private boolean isTransit = true;

    public CarNumber(long carId) {
        this.carId = 0L;
        this.carId = carId;
    }

    public boolean isTransit() {
        return this.isTransit;
    }

    public long getCarId() {
        return this.carId;
    }

    public void register(int number, int region) {
        this.isTransit = false;
        this.number = number;
        this.region = region;
    }

    public void unregister() {
        this.number = 0;
        this.region = 0;
        this.isTransit = true;
    }

    public char[] getRegion() {
        return isTransit() ? String.format("%02d", Integer.valueOf(Police.getRegion((int) this.carId) + 1)).toCharArray() : String.format("%02d", Integer.valueOf(Police.getRegion(this.number, this.region))).toCharArray();
    }

    public char[] getNumber() {
        return isTransit() ? String.format("%03d", Integer.valueOf(Police.getNumber((int) this.carId))).toCharArray() : String.format("%03d", Integer.valueOf(Police.getNumber(this.number))).toCharArray();
    }

    public char[] getSeria() {
        int ser;
        if (isTransit()) {
            ser = (int) this.carId;
        } else {
            ser = this.number;
        }
        List<Integer> list = Police.translateSeria(Police.getSeria(ser), 3);
        char[] result = new char[list.size()];
        int i = 0;
        for (Integer integer : list) {
            result[i] = Police.getSymbols()[integer.intValue()];
            i++;
        }
        return result;
    }

    public int getNumberValue() {
        return this.number;
    }

    public int getRegionValue() {
        return this.region;
    }

    public static CarNumber valueOf(int number, int region) {
        CarNumber instance = new CarNumber(-1L);
        instance.register(number, region);
        return instance;
    }

    public static CarNumber valueOf(byte[] data) throws InvalidProtocolBufferException, GameException {
        UserCar.CarNumberProto builder = UserCar.CarNumberProto.parseFrom(data);
        CarNumber instance = new CarNumber(0L);
        instance.fromProto(builder);
        return instance;
    }

    public String toString() {
        return "" + getSeria()[0] + getNumber()[0] + getNumber()[1] + getNumber()[2] + getSeria()[1] + getSeria()[2] + getRegion()[0] + getRegion()[1];
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(UserCar.CarNumberProto proto) {
        reset();
        this.carId = proto.getCarId();
        this.region = proto.getRegion();
        this.number = proto.getNumber();
        this.isTransit = proto.getIsTransit();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public UserCar.CarNumberProto toProto() {
        UserCar.CarNumberProto.Builder builder = UserCar.CarNumberProto.newBuilder();
        builder.setCarId(this.carId);
        builder.setRegion(this.region);
        builder.setNumber(this.number);
        builder.setIsTransit(this.isTransit);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }
}

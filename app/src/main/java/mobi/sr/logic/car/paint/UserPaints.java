package mobi.sr.logic.car.paint;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class UserPaints implements ProtoConvertor<mobi.sr.common.proto.compiled.Paint.UserPaintsProto> {
    private List<PaintItem> items = new ArrayList();

    public static UserPaints valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Paint.UserPaintsProto proto = mobi.sr.common.proto.compiled.Paint.UserPaintsProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            return null;
        }
    }

    public static UserPaints newInstance(mobi.sr.common.proto.compiled.Paint.UserPaintsProto proto) {
        UserPaints instance = new UserPaints();
        instance.fromProto(proto);
        return instance;
    }

    public List<PaintItem> getItems() {
        return this.items;
    }

    public List<PaintItem> getItems(int baseCarId) {
        ArrayList<PaintItem> result = new ArrayList<>();
        for (PaintItem paintItem : this.items) {
            if (paintItem.getBaseCarId() == baseCarId) {
                result.add(paintItem);
            }
        }
        return result;
    }

    public PaintItem getItem(long itemId) {
        for (PaintItem item : this.items) {
            if (item.getId() == itemId) {
                return item;
            }
        }
        return null;
    }

    public void addItem(PaintItem item) {
        this.items.add(item);
    }

    public void removeItem(long id) {
        Iterator<PaintItem> iterator = this.items.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == id) {
                iterator.remove();
            }
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Paint.UserPaintsProto proto) {
        reset();
        List<mobi.sr.common.proto.compiled.Paint.PaintItemProto> list = proto.getItemsList();
        for (mobi.sr.common.proto.compiled.Paint.PaintItemProto paintItemProto : list) {
            this.items.add(PaintItem.newInstance(paintItemProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Paint.UserPaintsProto toProto() {
        mobi.sr.common.proto.compiled.Paint.UserPaintsProto.Builder builder = mobi.sr.common.proto.compiled.Paint.UserPaintsProto.newBuilder();
        for (PaintItem item : this.items) {
            builder.addItems(item.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.items.clear();
    }
}

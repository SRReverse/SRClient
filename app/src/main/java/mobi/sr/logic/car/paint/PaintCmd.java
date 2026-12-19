package mobi.sr.logic.car.paint;

import java.util.Iterator;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public abstract class PaintCmd implements ProtoConvertor<mobi.sr.common.proto.compiled.Paint.CommandProto> {
    private PaintCmdType type;
    private Money price = Money.newInstance();
    private PaintWrapper wrapper = null;

    protected abstract boolean apply(Paint paint);

    protected abstract boolean isRepeated();

    public abstract boolean isVisible();

    void setWrapper(PaintWrapper wrapper) {
        this.wrapper = wrapper;
    }

    protected PaintCmd(PaintCmdType type) {
        this.type = PaintCmdType.NONE;
        this.type = type;
    }

    protected void setPrice(Money price) {
        this.price = price;
    }

    protected void check(Iterator<PaintCmd> iterator, PaintCmd newCommand) {
        if (!isRepeated() && getType() == newCommand.getType()) {
            iterator.remove();
        }
    }

    protected void addSelfToList() throws GameException {
        this.wrapper.getCommands().add(this);
    }

    protected PaintWrapper getWrapper() {
        return this.wrapper;
    }

    public void remove() throws GameException {
        if (this.wrapper == null) {
            throw new IllegalStateException("PaintWrapper не установлен");
        }
        this.wrapper.removeCommand(this);
    }

    public Money getPrice() {
        return this.price;
    }

    public boolean isFree() {
        return this.price.isFree();
    }

    public PaintCmdType getType() {
        return this.type;
    }

    public String getIcon() {
        return getType().toString().toLowerCase() + "_ico";
    }

    public boolean isCanBeApplyed(Paint paint) throws GameException {
        return true;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Paint.CommandProto proto) {
        throw new UnsupportedOperationException("Для парсинга комманд покраски и восстановления последовательности необходимо использовать CmdProtoParser");
    }

    protected mobi.sr.common.proto.compiled.Paint.CommandProto.Builder getProtoBuilder() {
        mobi.sr.common.proto.compiled.Paint.CommandProto.Builder builder = mobi.sr.common.proto.compiled.Paint.CommandProto.newBuilder();
        builder.setType(mobi.sr.common.proto.compiled.Paint.CommandProto.PaintCmdType.valueOf(this.type.toString()));
        return builder;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    public String toString() {
        return String.valueOf(this.type);
    }
}

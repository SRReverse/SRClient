package mobi.sr.logic.car.paint.commands;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.PaintCmdType;
import mobi.sr.logic.database.ColorDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class CmdPaintDisksFront extends PaintCmd {
    private Integer baseId;

    public CmdPaintDisksFront(Integer baseId) throws GameException {
        super(PaintCmdType.PAINT_DISK_FRONT);
        this.baseId = null;
        this.baseId = baseId;
        if (baseId != null) {
            BaseColor baseColor = ColorDatabase.get(baseId.intValue());
            if (baseColor == null) {
                throw new GameException(Error.COLOR_NOT_FOUND);
            }
            if (baseColor.getType() != BaseColor.ColorType.COLOR) {
                throw new GameException(Error.INVALID_COLOT_TYPE);
            }
            setPrice(baseColor.getPrice());
        }
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean apply(Paint paint) {
        if (this.baseId != null) {
            paint.setDiskColorIdFront(this.baseId.intValue());
            paint.setDiskPaintedFront(true);
        } else {
            paint.setDiskColorIdFront(-1);
            paint.setDiskPaintedFront(false);
        }
        return true;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isRepeated() {
        return false;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isVisible() {
        return true;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Paint.CommandProto toProto() {
        mobi.sr.common.proto.compiled.Paint.CommandProto.Builder builder = super.getProtoBuilder();
        if (this.baseId != null) {
            builder.addIntArgs(this.baseId.intValue());
        }
        return builder.build();
    }
}

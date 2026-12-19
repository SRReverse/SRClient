package mobi.sr.logic.car.paint.commands;

import java.util.Iterator;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.PaintCmdType;
import mobi.sr.logic.database.ColorDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class CmdPaintDecal extends PaintCmd implements IDecalCmd {
    private int baseId;
    private int decalId;

    public CmdPaintDecal(int decalId, int colorBaseId) throws GameException {
        super(PaintCmdType.PAINT_DECAL);
        this.decalId = 0;
        this.baseId = 0;
        this.decalId = decalId;
        this.baseId = colorBaseId;
        BaseColor baseColor = ColorDatabase.get(colorBaseId);
        if (baseColor == null) {
            throw new GameException(Error.COLOR_NOT_FOUND);
        }
        if (baseColor.getType() != BaseColor.ColorType.COLOR) {
            throw new GameException(Error.INVALID_COLOT_TYPE);
        }
    }

    @Override // mobi.sr.logic.car.paint.commands.IDecalCmd
    public int getDecalId() {
        return this.decalId;
    }

    @Override // mobi.sr.logic.car.paint.commands.IDecalCmd
    public Decal getDecal() {
        return null;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    protected void addSelfToList() throws GameException {
        Iterator<PaintCmd> iterator = getWrapper().getCommands().iterator();
        while (iterator.hasNext()) {
            PaintCmd paintCmd = iterator.next();
            if (paintCmd instanceof IDecalCmd) {
                int commandDecalId = ((IDecalCmd) IDecalCmd.class.cast(paintCmd)).getDecalId();
                if (commandDecalId == getDecalId() && paintCmd.getType() == getType()) {
                    iterator.remove();
                }
            }
        }
        super.addSelfToList();
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean apply(Paint paint) {
        Decal decal = paint.getDecalById(this.decalId);
        if (decal != null && decal.getBase() != null && decal.getBase().isPainted()) {
            paint.getDecalById(this.decalId).setColorId(this.baseId);
            return true;
        }
        System.err.println("Decal not found! : " + this.decalId);
        return false;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isRepeated() {
        return true;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isVisible() {
        return true;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Paint.CommandProto toProto() {
        mobi.sr.common.proto.compiled.Paint.CommandProto.Builder builder = super.getProtoBuilder();
        builder.addIntArgs(this.decalId);
        builder.addIntArgs(this.baseId);
        return builder.build();
    }
}

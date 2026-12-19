package mobi.sr.logic.car.paint.commands;

import java.util.Iterator;
import mobi.square.common.exception.GameException;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.PaintCmdType;

/* JADX INFO: loaded from: classes3.dex */
public class CmdRemoveDecal extends PaintCmd implements IDecalCmd {
    private int decalId;

    public CmdRemoveDecal(int decalId) throws GameException {
        super(PaintCmdType.REMOVE_DECAL);
        this.decalId = 0;
        this.decalId = decalId;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean apply(Paint paint) {
        if (paint.getDecalById(this.decalId) == null) {
            return false;
        }
        paint.removeDecal(this.decalId);
        return true;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    protected void addSelfToList() throws GameException {
        Iterator<PaintCmd> iterator = getWrapper().getCommands().iterator();
        while (iterator.hasNext()) {
            PaintCmd paintCmd = iterator.next();
            if (paintCmd instanceof IDecalCmd) {
                int commandDecalId = ((IDecalCmd) IDecalCmd.class.cast(paintCmd)).getDecalId();
                if (commandDecalId == getDecalId()) {
                    iterator.remove();
                }
            }
        }
        super.addSelfToList();
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isRepeated() {
        return true;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isVisible() {
        return false;
    }

    @Override // mobi.sr.logic.car.paint.commands.IDecalCmd
    public int getDecalId() {
        return this.decalId;
    }

    @Override // mobi.sr.logic.car.paint.commands.IDecalCmd
    public Decal getDecal() {
        return null;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Paint.CommandProto toProto() {
        mobi.sr.common.proto.compiled.Paint.CommandProto.Builder builder = super.getProtoBuilder();
        builder.addIntArgs(this.decalId);
        return builder.build();
    }
}

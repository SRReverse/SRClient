package mobi.sr.logic.car.paint.commands;

import java.util.Iterator;
import mobi.square.common.exception.GameException;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.PaintCmdType;

/* JADX INFO: loaded from: classes3.dex */
public class CmdUpdateDecal extends PaintCmd implements IDecalCmd {
    private int decalId;
    private float rotation;
    private float scale;
    private float x;
    private float y;

    public CmdUpdateDecal(int decalId, float x, float y, float scale, float rotation) throws GameException {
        super(PaintCmdType.UPDATE_DECAL);
        this.decalId = 0;
        this.decalId = decalId;
        this.x = x;
        this.y = y;
        this.scale = scale;
        this.rotation = rotation;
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

    @Override // mobi.sr.logic.car.paint.commands.IDecalCmd
    public int getDecalId() {
        return this.decalId;
    }

    @Override // mobi.sr.logic.car.paint.commands.IDecalCmd
    public Decal getDecal() {
        return null;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean apply(Paint paint) {
        Decal decal = paint.getDecalById(this.decalId);
        if (decal == null) {
            return false;
        }
        decal.setX(this.x);
        decal.setY(this.y);
        decal.setScale(this.scale);
        decal.setRotation(this.rotation);
        return true;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isRepeated() {
        return true;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isVisible() {
        return false;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Paint.CommandProto toProto() {
        mobi.sr.common.proto.compiled.Paint.CommandProto.Builder builder = super.getProtoBuilder();
        builder.addIntArgs(this.decalId);
        builder.addFloatArgs(this.x);
        builder.addFloatArgs(this.y);
        builder.addFloatArgs(this.scale);
        builder.addFloatArgs(this.rotation);
        return builder.build();
    }
}

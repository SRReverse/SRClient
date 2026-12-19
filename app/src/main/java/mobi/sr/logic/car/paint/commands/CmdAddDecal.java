package mobi.sr.logic.car.paint.commands;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.PaintCmdType;
import mobi.sr.logic.database.DecalDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class CmdAddDecal extends PaintCmd implements IDecalCmd {
    private int baseId;
    private Decal decal;
    private int decalId;

    public CmdAddDecal(int decalId, int baseId) throws GameException {
        super(PaintCmdType.ADD_DECAL);
        this.decal = null;
        this.decalId = -1;
        this.baseId = -1;
        this.decalId = decalId;
        this.baseId = baseId;
        this.decal = new Decal(decalId, baseId);
        BaseDecal baseDecal = DecalDatabase.get(baseId);
        if (baseDecal == null) {
            throw new GameException(Error.DECAL_NOT_FOUND);
        }
        setPrice(baseDecal.getPrice());
    }

    @Override // mobi.sr.logic.car.paint.commands.IDecalCmd
    public Decal getDecal() {
        return this.decal;
    }

    @Override // mobi.sr.logic.car.paint.commands.IDecalCmd
    public int getDecalId() {
        return this.decalId;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isCanBeApplyed(Paint paint) throws GameException {
        if (paint.getTotalDecalCount() >= 600) {
            throw new GameException("ERR_MAX_DECALS_LIMIT");
        }
        return true;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean apply(Paint paint) {
        paint.addDecal(this.decal);
        return true;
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

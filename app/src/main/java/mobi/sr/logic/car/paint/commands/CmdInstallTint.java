package mobi.sr.logic.car.paint.commands;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.PaintCmdType;
import mobi.sr.logic.database.ColorDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class CmdInstallTint extends PaintCmd {
    private int baseId;

    public CmdInstallTint(int baseId) throws GameException {
        super(PaintCmdType.INSTALL_TINT);
        this.baseId = 0;
        this.baseId = baseId;
        BaseColor baseColor = ColorDatabase.get(baseId);
        if (baseColor == null) {
            throw new GameException(Error.COLOR_NOT_FOUND);
        }
        setPrice(baseColor.getPrice());
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    protected void addSelfToList() throws GameException {
        if (!getWrapper().getParent().compareTintingColor(this.baseId)) {
            super.addSelfToList();
        }
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean apply(Paint paint) {
        paint.setTintingColorId(this.baseId);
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
        builder.addIntArgs(this.baseId);
        return builder.build();
    }
}

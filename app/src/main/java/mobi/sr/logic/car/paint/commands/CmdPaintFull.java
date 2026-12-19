package mobi.sr.logic.car.paint.commands;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.PaintCmdType;
import mobi.sr.logic.database.ColorDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class CmdPaintFull extends PaintCmd {
    private final boolean centerBumperPainting;
    private BaseColor color;
    private final boolean frontBumperPainting;
    private final boolean rearBumperPainting;

    public CmdPaintFull(int colorId, boolean rearBumperPainting, boolean centerBumperPainting, boolean frontBumperPainting) throws GameException {
        super(PaintCmdType.FULL);
        this.color = null;
        this.rearBumperPainting = rearBumperPainting;
        this.centerBumperPainting = centerBumperPainting;
        this.frontBumperPainting = frontBumperPainting;
        this.color = ColorDatabase.get(colorId);
        if (this.color == null) {
            throw new GameException(Error.COLOR_NOT_FOUND);
        }
        if (this.color.getType() != BaseColor.ColorType.COLOR) {
            throw new GameException(Error.INVALID_COLOT_TYPE);
        }
        setPrice(this.color.getPrice());
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    protected void addSelfToList() throws GameException {
        getWrapper().addCommand(new CmdPaintChassis(this.color.getBaseId()));
        if (this.frontBumperPainting) {
            getWrapper().addCommand(new CmdPaintFrontBumper(this.color.getBaseId()));
        }
        if (this.centerBumperPainting) {
            getWrapper().addCommand(new CmdPaintCenterBumper(this.color.getBaseId()));
        }
        if (this.rearBumperPainting) {
            getWrapper().addCommand(new CmdPaintRearBumper(this.color.getBaseId()));
        }
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean apply(Paint paint) {
        return false;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isRepeated() {
        return false;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isVisible() {
        return false;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Paint.CommandProto toProto() {
        throw new UnsupportedOperationException("Команда является только тригером для добавления новых команд, этот метод не должен вызываться никогда");
    }
}

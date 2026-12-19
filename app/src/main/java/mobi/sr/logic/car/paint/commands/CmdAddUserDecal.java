package mobi.sr.logic.car.paint.commands;

import com.google.protobuf.ByteString;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.PaintCmdType;
import mobi.sr.logic.database.DecalDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class CmdAddUserDecal extends PaintCmd implements IDecalCmd {
    private static final int BASE_ID = 10000;
    private byte[] data;
    private Decal decal;
    private int decalId;
    private String fileName;

    public CmdAddUserDecal(int decalId, byte[] data, String fileName) throws GameException {
        super(PaintCmdType.ADD_USER_DECAL);
        this.decal = null;
        this.decalId = -1;
        this.data = null;
        this.fileName = null;
        this.decalId = decalId;
        this.data = data;
        this.fileName = null;
        this.decal = new Decal(decalId, 10000);
        this.decal.setUserDecal(true);
        this.decal.setFileName(fileName);
        BaseDecal baseDecal = DecalDatabase.get(10000);
        if (baseDecal == null) {
            throw new GameException(Error.DECAL_NOT_FOUND);
        }
        setPrice(baseDecal.getPrice());
    }

    public CmdAddUserDecal(int decalId, String fileName) throws GameException {
        super(PaintCmdType.ADD_USER_DECAL);
        this.decal = null;
        this.decalId = -1;
        this.data = null;
        this.fileName = null;
        this.decalId = decalId;
        this.fileName = fileName;
        this.decal = new Decal(decalId, 10000);
        this.decal.setUserDecal(true);
        this.decal.setFileName(fileName);
        BaseDecal baseDecal = DecalDatabase.get(10000);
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
    public boolean apply(Paint paint) {
        paint.addDecal(this.decal);
        return true;
    }

    @Override // mobi.sr.logic.car.paint.PaintCmd
    public boolean isCanBeApplyed(Paint paint) throws GameException {
        if (paint.getUserDecalsCount() >= 2) {
            throw new GameException("ERR_MAX_USER_DECALS_LIMIT");
        }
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

    public byte[] getData() {
        return this.data;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Paint.CommandProto toProto() {
        mobi.sr.common.proto.compiled.Paint.CommandProto.Builder builder = super.getProtoBuilder();
        builder.addIntArgs(this.decalId);
        if (this.fileName != null) {
            builder.addStrArgs(this.fileName);
        }
        if (this.data != null) {
            builder.setData(ByteString.copyFrom(this.data));
        }
        return builder.build();
    }
}

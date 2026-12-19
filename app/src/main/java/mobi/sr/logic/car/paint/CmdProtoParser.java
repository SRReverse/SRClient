package mobi.sr.logic.car.paint;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.logic.car.paint.commands.CmdAddDecal;
import mobi.sr.logic.car.paint.commands.CmdAddUserDecal;
import mobi.sr.logic.car.paint.commands.CmdInstallTint;
import mobi.sr.logic.car.paint.commands.CmdPaintCenterBumper;
import mobi.sr.logic.car.paint.commands.CmdPaintChassis;
import mobi.sr.logic.car.paint.commands.CmdPaintDecal;
import mobi.sr.logic.car.paint.commands.CmdPaintDisks;
import mobi.sr.logic.car.paint.commands.CmdPaintDisksFront;
import mobi.sr.logic.car.paint.commands.CmdPaintFrontBumper;
import mobi.sr.logic.car.paint.commands.CmdPaintRearBumper;
import mobi.sr.logic.car.paint.commands.CmdPaintRims;
import mobi.sr.logic.car.paint.commands.CmdPaintRimsFront;
import mobi.sr.logic.car.paint.commands.CmdRemoveDecal;
import mobi.sr.logic.car.paint.commands.CmdUpdateDecal;

/* JADX INFO: loaded from: classes3.dex */
public class CmdProtoParser {
    public static void applyCommandsFromProto(mobi.sr.common.proto.compiled.Paint.PaintCommandsProto commands, Paint paint) throws GameException {
        paint.setDecalCounter(commands.getDecalCounter());
        paint.createWrapper();
        List<mobi.sr.common.proto.compiled.Paint.CommandProto> commandsList = commands.getCommandsList();
        for (mobi.sr.common.proto.compiled.Paint.CommandProto commandProto : commandsList) {
            PaintCmd command = parseCommand(commandProto);
            paint.addCommand(command);
        }
    }

    private static PaintCmd parseCommand(mobi.sr.common.proto.compiled.Paint.CommandProto proto) throws GameException {
        PaintCmdType type = PaintCmdType.valueOf(proto.getType().toString());
        switch (type) {
            case PAINT_FRONT_BUMPER:
                return new CmdPaintFrontBumper(proto.getIntArgs(0));
            case PAINT_CENTER_BUMPER:
                return new CmdPaintCenterBumper(proto.getIntArgs(0));
            case PAINT_REAR_BUMPER:
                return new CmdPaintRearBumper(proto.getIntArgs(0));
            case PAINT_CHASSIS:
                return new CmdPaintChassis(proto.getIntArgs(0));
            case INSTALL_TINT:
                return new CmdInstallTint(proto.getIntArgs(0));
            case PAINT_DISK:
                if (proto.getIntArgsCount() > 0) {
                    return new CmdPaintDisks(Integer.valueOf(proto.getIntArgs(0)));
                }
                return new CmdPaintDisks(null);
            case PAINT_RIM:
                if (proto.getIntArgsCount() > 0) {
                    return new CmdPaintRims(Integer.valueOf(proto.getIntArgs(0)));
                }
                return new CmdPaintRims(null);
            case PAINT_DISK_FRONT:
                if (proto.getIntArgsCount() > 0) {
                    return new CmdPaintDisksFront(Integer.valueOf(proto.getIntArgs(0)));
                }
                return new CmdPaintDisksFront(null);
            case PAINT_RIM_FRONT:
                if (proto.getIntArgsCount() > 0) {
                    return new CmdPaintRimsFront(Integer.valueOf(proto.getIntArgs(0)));
                }
                return new CmdPaintRimsFront(null);
            case ADD_DECAL:
                return new CmdAddDecal(proto.getIntArgs(0), proto.getIntArgs(1));
            case ADD_USER_DECAL:
                if (proto.getStrArgsCount() > 0) {
                    return new CmdAddUserDecal(proto.getIntArgs(0), proto.getStrArgs(0));
                }
                return null;
            case REMOVE_DECAL:
                return new CmdRemoveDecal(proto.getIntArgs(0));
            case PAINT_DECAL:
                return new CmdPaintDecal(proto.getIntArgs(0), proto.getIntArgs(1));
            case UPDATE_DECAL:
                return new CmdUpdateDecal(proto.getIntArgs(0), proto.getFloatArgs(0), proto.getFloatArgs(1), proto.getFloatArgs(2), proto.getFloatArgs(3));
            default:
                return null;
        }
    }
}

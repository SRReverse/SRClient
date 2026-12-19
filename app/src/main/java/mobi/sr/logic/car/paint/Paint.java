package mobi.sr.logic.car.paint;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.database.ColorDatabase;

/* JADX INFO: loaded from: classes.dex */
public class Paint implements ProtoConvertor<mobi.sr.common.proto.compiled.Paint.PaintProto> {
    private List<Decal> decals;
    private int carColorId = -1;
    private int frontBumperColorId = -1;
    private int centerBumperColorId = -1;
    private int rearBumperColorId = -1;
    private int diskColorId = 0;
    private int diskColorIdFront = 0;
    private int rimColorId = 0;
    private int rimColorIdFront = 0;
    private int tintingColorId = 0;
    private boolean isDiskPainted = false;
    private boolean isRimPainted = false;
    private boolean isDiskPaintedFront = false;
    private boolean isRimPaintedFront = false;
    private PaintWrapper wrapper = null;
    private boolean buyed = false;
    private int decalCounter = 0;

    public Paint() {
        this.decals = null;
        this.decals = new ArrayList();
    }

    public static Paint getCopy(Paint object) throws GameException {
        Paint instance = new Paint();
        instance.fromProto(object.toProto());
        return instance;
    }

    public static Paint newInstance(mobi.sr.common.proto.compiled.Paint.PaintProto proto) {
        Paint instance = new Paint();
        instance.fromProto(proto);
        return instance;
    }

    public int getCarColorId() {
        return isWrapped() ? this.wrapper.getCarColorId() : this.carColorId;
    }

    public void setCarColorId(int carColorId) {
        this.carColorId = carColorId;
    }

    public int getFrontBumperColorId() {
        return isWrapped() ? this.wrapper.getFrontBumperColorId() : this.frontBumperColorId;
    }

    public void setFrontBumperColorId(int frontBumperColorId) {
        this.frontBumperColorId = frontBumperColorId;
    }

    public int getRearBumperColorId() {
        return isWrapped() ? this.wrapper.getRearBumperColorId() : this.rearBumperColorId;
    }

    public void setRearBumperColorId(int rearBumperColorId) {
        this.rearBumperColorId = rearBumperColorId;
    }

    public int getCenterBumperColorId() {
        return isWrapped() ? this.wrapper.getCenterBumperColorId() : this.centerBumperColorId;
    }

    public void setCenterBumperColorId(int centerBumperColorId) {
        this.centerBumperColorId = centerBumperColorId;
    }

    public int getDiskColorId() {
        return isWrapped() ? this.wrapper.getDiskColorId() : this.diskColorId;
    }

    public void setDiskColorId(int diskColorId) {
        this.diskColorId = diskColorId;
    }

    public int getDiskColorIdFront() {
        return isWrapped() ? this.wrapper.getDiskColorIdFront() : this.diskColorIdFront;
    }

    public void setDiskColorIdFront(int diskColorId) {
        this.diskColorIdFront = diskColorId;
    }

    public int getRimColorId() {
        return isWrapped() ? this.wrapper.getRimColorId() : this.rimColorId;
    }

    public void setRimColorId(int rimColorId) {
        this.rimColorId = rimColorId;
    }

    public int getRimColorIdFront() {
        return isWrapped() ? this.wrapper.getRimColorIdFront() : this.rimColorIdFront;
    }

    public void setRimColorIdFront(int rimColorId) {
        this.rimColorIdFront = rimColorId;
    }

    public int getTintingColorId() {
        return isWrapped() ? this.wrapper.getTintingColorId() : this.tintingColorId;
    }

    public void setTintingColorId(int tintingColorId) {
        this.tintingColorId = tintingColorId;
    }

    public boolean compareCarColor(int colorId) {
        return this.carColorId == colorId;
    }

    public boolean compareFrontBumperColor(int colorId) {
        return this.frontBumperColorId == colorId;
    }

    public boolean compareRearBumperColor(int colorId) {
        return this.rearBumperColorId == colorId;
    }

    public boolean compareCenterBumperColor(int colorId) {
        return this.centerBumperColorId == colorId;
    }

    @Deprecated
    public boolean compareDiskColor(int colorId) {
        return this.diskColorId == colorId;
    }

    public boolean compareTintingColor(int colorId) {
        return this.tintingColorId == colorId;
    }

    @Deprecated
    public boolean compareRimColor(int colorId) {
        return this.rimColorId == colorId;
    }

    public BaseColor getCarColor() {
        return ColorDatabase.get(getCarColorId());
    }

    public BaseColor getFrontBumperColor() {
        return ColorDatabase.get(getFrontBumperColorId());
    }

    public BaseColor getRearBumperColor() {
        return ColorDatabase.get(getRearBumperColorId());
    }

    public BaseColor getCenterBumperColor() {
        return ColorDatabase.get(getCenterBumperColorId());
    }

    public BaseColor getDiskColor() {
        BaseColor result = ColorDatabase.get(getDiskColorId());
        if (result == null) {
            return ColorDatabase.get(-1);
        }
        return result;
    }

    public BaseColor getDiskColorFront() {
        BaseColor result = ColorDatabase.get(getDiskColorIdFront());
        if (result == null) {
            return ColorDatabase.get(-1);
        }
        return result;
    }

    public BaseColor getTintingColor() {
        BaseColor result = ColorDatabase.get(getTintingColorId());
        if (result == null) {
            return ColorDatabase.get(-2);
        }
        return result;
    }

    public BaseColor getRimColor() {
        BaseColor result = ColorDatabase.get(getRimColorId());
        if (result == null) {
            return ColorDatabase.get(-1);
        }
        return result;
    }

    public BaseColor getRimColorFront() {
        BaseColor result = ColorDatabase.get(getRimColorIdFront());
        if (result == null) {
            return ColorDatabase.get(-1);
        }
        return result;
    }

    public boolean isDiskPainted() {
        return isWrapped() ? this.wrapper.isDiskPainted() : this.isDiskPainted;
    }

    public void setDiskPainted(boolean isDiskPainted) {
        this.isDiskPainted = isDiskPainted;
    }

    public boolean isRimPainted() {
        return isWrapped() ? this.wrapper.isRimPainted() : this.isRimPainted;
    }

    public void setRimPainted(boolean rimPainted) {
        this.isRimPainted = rimPainted;
    }

    public boolean isDiskPaintedFront() {
        return isWrapped() ? this.wrapper.isDiskPaintedFront() : this.isDiskPaintedFront;
    }

    public void setDiskPaintedFront(boolean isDiskPaintedFront) {
        this.isDiskPaintedFront = isDiskPaintedFront;
    }

    public boolean isRimPaintedFront() {
        return isWrapped() ? this.wrapper.isRimPaintedFront() : this.isRimPaintedFront;
    }

    public void setRimPaintedFront(boolean rimPaintedFront) {
        this.isRimPaintedFront = rimPaintedFront;
    }

    public List<Decal> getDecals() {
        return isWrapped() ? this.wrapper.getDecals() : this.decals;
    }

    public void clearDecals() {
        this.decals.clear();
    }

    public int getUserDecalsCount() {
        int counter = 0;
        List<Decal> list = getDecals();
        for (Decal decal : list) {
            if (decal.isUserDecal()) {
                counter++;
            }
        }
        return counter;
    }

    public int getTotalDecalCount() {
        int counter = 0;
        List<Decal> list = getDecals();
        for (Decal decal : list) {
            if (!decal.isUserDecal()) {
                counter++;
            }
        }
        return counter;
    }

    public Decal getDecalById(int decalId) {
        for (Decal decal : getDecals()) {
            if (decal.getId() == decalId) {
                return decal;
            }
        }
        return null;
    }

    public int getDecalLayer(int decalId) {
        List<Decal> list = getDecals();
        int size = list.size();
        for (int i = 0; i < size; i++) {
            if (list.get(i).getId() == decalId) {
                return i;
            }
        }
        return -1;
    }

    public void addDecal(Decal decal) {
        getDecals().add(decal);
    }

    public void removeDecal(int decalId) {
        Iterator<Decal> iterator = getDecals().iterator();
        while (iterator.hasNext()) {
            Decal decal = iterator.next();
            if (decal.getId() == decalId) {
                iterator.remove();
            }
        }
    }

    public int generateDecalId() {
        if (isWrapped()) {
            return this.wrapper.generateDecalId();
        }
        int i = this.decalCounter;
        this.decalCounter = i + 1;
        return i;
    }

    public int getDecalCounter() {
        return isWrapped() ? this.wrapper.getDecalCounter() : this.decalCounter;
    }

    public void setDecalCounter(int decalCounter) {
        this.decalCounter = decalCounter;
    }

    public PaintWrapper createWrapper() throws GameException {
        if (isWrapped()) {
            removeWrapper();
        }
        this.wrapper = new PaintWrapper(this);
        return this.wrapper;
    }

    public void removeWrapper() {
        if (isWrapped()) {
            this.wrapper.clearListeners();
            this.wrapper.clearCommands();
            this.wrapper = null;
        }
    }

    public boolean isWrapped() {
        return this.wrapper != null;
    }

    public PaintWrapper getWrapper() {
        return this.wrapper;
    }

    public void applyWrapperChanges() throws GameException {
        if (isWrapped()) {
            fromProto(this.wrapper.getCopy().toProto());
        }
    }

    public void addCommand(PaintCmd command) throws GameException {
        if (command != null) {
            if (isWrapped()) {
                this.wrapper.addCommand(command);
                return;
            }
            throw new GameException(Error.WRAPPER_NOT_CREATED);
        }
    }

    public void clearCommands() throws GameException {
        if (isWrapped()) {
            this.wrapper.clearCommands();
            return;
        }
        throw new GameException(Error.WRAPPER_NOT_CREATED);
    }

    public boolean isBuyed() {
        return this.buyed;
    }

    public void setBuyed(boolean buyed) {
        this.buyed = buyed;
    }

    public String getSig() {
        StringBuilder sb = new StringBuilder();
        sb.append(this.carColorId);
        sb.append(this.frontBumperColorId);
        sb.append(this.centerBumperColorId);
        sb.append(this.rearBumperColorId);
        sb.append(this.decalCounter);
        for (Decal decal : this.decals) {
            sb.append(decal.getBaseId());
            sb.append(decal.getColorId());
            sb.append(decal.getRotation());
            sb.append(decal.getScale());
            sb.append(decal.getX());
            sb.append(decal.getY());
        }
        return sb.toString();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Paint.PaintProto proto) {
        reset();
        this.carColorId = proto.getCarColor();
        this.frontBumperColorId = proto.getFrontBumperColor();
        this.centerBumperColorId = proto.getCenterBumperColor();
        this.rearBumperColorId = proto.getRearBumperColor();
        this.diskColorId = proto.getDiskColor();
        this.isDiskPainted = proto.getIsDiskPainted();
        this.rimColorId = proto.getRimColor();
        this.isRimPainted = proto.getIsRimPainted();
        this.diskColorIdFront = proto.getDiskColorFront();
        this.isDiskPaintedFront = proto.getIsDiskPaintedFront();
        this.rimColorIdFront = proto.getRimColorFront();
        this.isRimPaintedFront = proto.getIsRimPaintedFront();
        this.tintingColorId = proto.getTintingColor();
        this.decalCounter = proto.getDecalCounter();
        List<mobi.sr.common.proto.compiled.Paint.DecalProto> decalsList = proto.getDecalsList();
        for (mobi.sr.common.proto.compiled.Paint.DecalProto decalProto : decalsList) {
            this.decals.add(Decal.newInstance(decalProto));
        }
        this.buyed = proto.getBuyed();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Paint.PaintProto toProto() {
        mobi.sr.common.proto.compiled.Paint.PaintProto.Builder builder = mobi.sr.common.proto.compiled.Paint.PaintProto.newBuilder();
        builder.setCarColor(this.carColorId);
        builder.setFrontBumperColor(this.frontBumperColorId);
        builder.setCenterBumperColor(this.centerBumperColorId);
        builder.setRearBumperColor(this.rearBumperColorId);
        builder.setDiskColor(this.diskColorId);
        builder.setIsDiskPainted(this.isDiskPainted);
        builder.setRimColor(this.rimColorId);
        builder.setIsRimPainted(this.isRimPainted);
        builder.setDiskColorFront(this.diskColorIdFront);
        builder.setIsDiskPaintedFront(this.isDiskPaintedFront);
        builder.setRimColorFront(this.rimColorIdFront);
        builder.setIsRimPaintedFront(this.isRimPaintedFront);
        builder.setTintingColor(this.tintingColorId);
        builder.setDecalCounter(this.decalCounter);
        for (Decal decal : this.decals) {
            builder.addDecals(decal.toProto());
        }
        builder.setBuyed(this.buyed);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.decals.clear();
        this.decalCounter = 0;
    }
}

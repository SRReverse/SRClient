package mobi.sr.logic.car.paint;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class PaintWrapper {
    private List<PaintCmd> commands;
    private Paint copy;
    private List<IPaintListener> listeners;
    private Paint parent;

    public PaintWrapper(Paint parent) throws GameException {
        this.copy = null;
        this.parent = null;
        this.commands = null;
        this.listeners = null;
        this.parent = parent;
        this.copy = Paint.getCopy(parent);
        this.commands = new ArrayList();
        this.listeners = new LinkedList();
    }

    public List<PaintCmd> getCommands() {
        return this.commands;
    }

    public boolean hasVisibleChanges() {
        for (PaintCmd paintCmd : this.commands) {
            if (paintCmd.isVisible()) {
                return true;
            }
        }
        return false;
    }

    public Money getTotalCost() {
        Money result = Money.newInstance();
        for (PaintCmd paintCmd : this.commands) {
            result.deposit(paintCmd.getPrice());
        }
        return result;
    }

    public boolean isEmpty() {
        return this.commands.isEmpty();
    }

    public boolean isContainsVisual() {
        for (PaintCmd cmd : this.commands) {
            if (cmd.isVisible()) {
                return true;
            }
        }
        return false;
    }

    public boolean isFree() {
        return getTotalCost().isFree();
    }

    public void addPaintListener(IPaintListener listener) {
        this.listeners.add(listener);
    }

    public void removePaintListener(IPaintListener listener) {
        this.listeners.remove(listener);
    }

    public mobi.sr.common.proto.compiled.Paint.PaintCommandsProto commandsToProto() {
        mobi.sr.common.proto.compiled.Paint.PaintCommandsProto.Builder builder = mobi.sr.common.proto.compiled.Paint.PaintCommandsProto.newBuilder();
        for (PaintCmd paintCmd : this.commands) {
            builder.addCommands(paintCmd.toProto());
        }
        builder.setDecalCounter(this.copy.getDecalCounter());
        return builder.build();
    }

    public void clearCommands() {
        this.commands.clear();
        try {
            apply();
        } catch (GameException e) {
            e.printStackTrace();
        }
        notifyListenersChange();
    }

    public void addCommand(PaintCmd command) throws GameException {
        command.setWrapper(this);
        if (!checkCommand(command)) {
            throw new GameException("E_PAINT_CMD_CANT_BE_APPLYED");
        }
        Iterator<PaintCmd> iterator = this.commands.listIterator();
        while (iterator.hasNext()) {
            PaintCmd paintCmd = iterator.next();
            paintCmd.check(iterator, command);
        }
        command.addSelfToList();
        apply();
        notifyListenersCommandAdded(command);
        notifyListenersChange();
    }

    void removeCommand(PaintCmd command) throws GameException {
        if (this.commands.remove(command)) {
            apply();
            notifyListenersCommandRemoved(command);
            notifyListenersChange();
        }
    }

    void clearListeners() {
        this.listeners.clear();
    }

    Paint getCopy() {
        return this.copy;
    }

    int getCarColorId() {
        return this.copy.getCarColorId();
    }

    int getFrontBumperColorId() {
        return this.copy.getFrontBumperColorId();
    }

    int getRearBumperColorId() {
        return this.copy.getRearBumperColorId();
    }

    int getCenterBumperColorId() {
        return this.copy.getCenterBumperColorId();
    }

    int getDiskColorId() {
        return this.copy.getDiskColorId();
    }

    int getRimColorId() {
        return this.copy.getRimColorId();
    }

    int getDiskColorIdFront() {
        return this.copy.getDiskColorIdFront();
    }

    int getRimColorIdFront() {
        return this.copy.getRimColorIdFront();
    }

    int getTintingColorId() {
        return this.copy.getTintingColorId();
    }

    boolean isDiskPainted() {
        return this.copy.isDiskPainted();
    }

    boolean isRimPainted() {
        return this.copy.isRimPainted();
    }

    boolean isDiskPaintedFront() {
        return this.copy.isDiskPaintedFront();
    }

    boolean isRimPaintedFront() {
        return this.copy.isRimPaintedFront();
    }

    List<Decal> getDecals() {
        return this.copy.getDecals();
    }

    int getUserDecalsCount() {
        return this.copy.getUserDecalsCount();
    }

    Decal getDecalById(int decalId) {
        return this.copy.getDecalById(decalId);
    }

    public int generateDecalId() {
        return this.copy.generateDecalId();
    }

    public int getDecalCounter() {
        return this.copy.getDecalCounter();
    }

    public void setDecalCounter(int decalCounter) {
        this.copy.setDecalCounter(decalCounter);
    }

    public Paint getParent() {
        return this.parent;
    }

    private boolean checkCommand(PaintCmd command) throws GameException {
        return command.isCanBeApplyed(this.copy);
    }

    private void apply() throws GameException {
        int dc = this.copy.getDecalCounter();
        this.copy = Paint.getCopy(this.parent);
        this.copy.setDecalCounter(dc);
        Iterator<PaintCmd> iterator = this.commands.listIterator();
        while (iterator.hasNext()) {
            PaintCmd paintCmd = iterator.next();
            boolean result = paintCmd.apply(this.copy);
            if (!result) {
                iterator.remove();
            }
        }
    }

    private void notifyListenersChange() {
        for (IPaintListener listener : this.listeners) {
            listener.onPaintChanged(this.parent, this);
        }
    }

    private void notifyListenersCommandAdded(PaintCmd command) {
        for (IPaintListener listener : this.listeners) {
            listener.onCommandAdded(command, this);
        }
    }

    private void notifyListenersCommandRemoved(PaintCmd command) {
        for (IPaintListener listener : this.listeners) {
            listener.onCommandAdded(command, this);
        }
    }
}

package mobi.sr.logic.car.paint;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class PaintController implements IPaintController {
    private final User parent;

    public PaintController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.car.paint.IPaintController
    public void saveCurrentPaint(long carId, PaintItem paintItem) throws GameException {
        if (this.parent.getGarage().getCurrentCarId() != carId) {
            throw new GameException(Error.INVALID_CAR);
        }
        String paintSig = paintItem.getPaint().getSig();
        List<PaintItem> list = this.parent.getUserPaints().getItems(this.parent.getGarage().getCurrentCar().getBaseId());
        for (PaintItem item : list) {
            if (item.getId() > 0 && item.getPaint().getSig().equals(paintSig)) {
                throw new GameException(Error.PAINT_ALRADY_EXIST);
            }
        }
        if (paintItem.getPaint().getDecals().isEmpty()) {
            paintItem.getPaint().setBuyed(false);
        }
        this.parent.getUserPaints().addItem(paintItem);
    }

    @Override // mobi.sr.logic.car.paint.IPaintController
    public void renamePaintItem(long itemId, String name) throws GameException {
        if (name == null) {
            throw new GameException(Error.NAME_CANNOT_BE_NULL);
        }
        PaintItem item = this.parent.getUserPaints().getItem(itemId);
        if (item == null) {
            throw new GameException(Error.PAINT_NOT_FOUND);
        }
        if (name.length() > 300) {
            name = name.substring(0, 299);
        }
        item.setName(name);
    }

    @Override // mobi.sr.logic.car.paint.IPaintController
    public void applyPaint(long itemId, long carId) throws GameException {
        if (this.parent.getGarage().getCurrentCarId() != carId) {
            throw new GameException(Error.CANT_PAINT_INACTIVE_CAR);
        }
        PaintItem item = this.parent.getUserPaints().getItem(itemId);
        if (item == null) {
            throw new GameException(Error.PAINT_NOT_FOUND);
        }
        if (item.getBaseCarId() != this.parent.getGarage().getCurrentCar().getBaseId()) {
            throw new GameException(Error.PAINT_ITEM_WRONG_CAR_ID);
        }
        this.parent.getGarage().getCurrentCar().applyPaint(item.getPaint());
    }

    @Override // mobi.sr.logic.car.paint.IPaintController
    public void deletePaint(long itemId) {
        this.parent.getUserPaints().removeItem(itemId);
    }

    @Override // mobi.sr.logic.car.paint.IPaintController
    public void saveDefaultPaint(long carId) throws GameException {
        if (this.parent.getGarage().getCurrentCarId() != carId) {
            throw new GameException(Error.CANT_PAINT_INACTIVE_CAR);
        }
        PaintItem item = new PaintItem(-1L, this.parent.getGarage().getCurrentCar().getBaseId(), this.parent.getGarage().getCurrentCar().getPaint());
        item.setName("Default");
        this.parent.getUserPaints().removeItem(-1L);
        this.parent.getUserPaints().addItem(item);
    }

    @Override // mobi.sr.logic.car.paint.IPaintController
    public PaintItem sharePaint(long itemId) throws GameException {
        PaintItem item = this.parent.getUserPaints().getItem(itemId);
        if (item == null) {
            throw new GameException(Error.PAINT_NOT_FOUND);
        }
        if (item.getPaint().isBuyed()) {
            throw new GameException(Error.CANT_SHARE_BYED_PAINT);
        }
        item.setShared(true);
        return item;
    }

    @Override // mobi.sr.logic.car.paint.IPaintController
    public void addSharedPaintItem(PaintItem paintItem) throws GameException {
        if (paintItem.getBaseCarId() != this.parent.getGarage().getCurrentCar().getBaseId()) {
            throw new GameException(Error.PAINT_ITEM_WRONG_CAR_ID);
        }
        String paintSig = paintItem.getPaint().getSig();
        List<PaintItem> list = this.parent.getUserPaints().getItems(this.parent.getGarage().getCurrentCar().getBaseId());
        for (PaintItem item : list) {
            if (item.getId() > 0 && (item.getPaint().getSig().equals(paintSig) || item.getId() == paintItem.getId())) {
                throw new GameException(Error.PAINT_ALRADY_EXIST);
            }
        }
        paintItem.getPaint().setBuyed(true);
        paintItem.setShared(false);
        this.parent.getUserPaints().addItem(paintItem);
    }

    @Override // mobi.sr.logic.car.paint.IPaintController
    public PaintItem unSharePaint(long itemId) throws GameException {
        PaintItem item = this.parent.getUserPaints().getItem(itemId);
        if (item == null) {
            throw new GameException(Error.PAINT_NOT_FOUND);
        }
        if (item.getPaint().isBuyed()) {
            throw new GameException(Error.CANT_MODIFY_BYED_PAINT);
        }
        item.setShared(false);
        return item;
    }
}

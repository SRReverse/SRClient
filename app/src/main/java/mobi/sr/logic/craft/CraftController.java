package mobi.sr.logic.craft;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeGrade;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.database.BlueprintDatabase;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.InventoryItem;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.base.BaseBlueprint;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.items.wrappers.Tools;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class CraftController implements ICraftController {
    private final User parent;

    public CraftController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.craft.ICraftController
    public Blueprint getBlueprint(long carId, long upgradeId) throws GameException {
        UserCar car = this.parent.getGarage().getCar(carId);
        if (car == null) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        CarUpgrade upgrade = car.getInstalledUpgradeById(upgradeId);
        if (upgrade == null) {
            throw new GameException(Error.UPGRADE_NOT_FOUND);
        }
        if (upgrade.getGrade().isHasNext()) {
            return getBlueprint(upgrade.getType(), upgrade.getGrade());
        }
        return null;
    }

    @Override // mobi.sr.logic.craft.ICraftController
    public Blueprint getBlueprint(CarUpgrade upgrade) throws GameException {
        if (upgrade == null) {
            throw new GameException(Error.UPGRADE_NOT_FOUND);
        }
        if (upgrade.getGrade().isHasNext()) {
            return getBlueprint(upgrade.getType(), upgrade.getGrade());
        }
        return null;
    }

    private Blueprint getBlueprint(UpgradeType upgradeType, UpgradeGrade grade) {
        List<IItem> inventoryItems = this.parent.getInventory().getItems(ItemType.BLUEPRINT);
        for (IItem inventoryItem : inventoryItems) {
            if (inventoryItem.getBaseItem() instanceof BaseBlueprint) {
                BaseBlueprint casted = (BaseBlueprint) BaseBlueprint.class.cast(inventoryItem.getBaseItem());
                if (casted.getUpgradeType() == upgradeType && casted.getGrade() == grade) {
                    return Blueprint.wrapItem(inventoryItem);
                }
            }
        }
        Collection<BaseBlueprint> collection = BlueprintDatabase.getCollection();
        for (BaseBlueprint baseBlueprint : collection) {
            if (baseBlueprint.getUpgradeType() == upgradeType && baseBlueprint.getGrade() == grade) {
                return Blueprint.wrapItem(new InventoryItem(-1L, baseBlueprint.getBaseId(), baseBlueprint.getType()));
            }
        }
        return null;
    }

    @Override // mobi.sr.logic.craft.ICraftController
    public List<Tools> getToolsList() {
        List<IItem> tools = this.parent.getInventory().getItems(ItemType.TOOLS);
        List<Tools> result = new LinkedList<>();
        for (IItem item : tools) {
            result.add(Tools.wrapItem(item));
        }
        return result;
    }

    @Override // mobi.sr.logic.craft.ICraftController
    public CraftResult craftUpgrade(long carId, long upgradeId, long blueprintId, long toolsId) throws GameException {
        checkParams(carId, upgradeId, blueprintId);
        UserCar car = this.parent.getGarage().getCar(carId);
        CarUpgrade upgrade = car.getInstalledUpgradeById(upgradeId);
        IItem blueprintItem = this.parent.getInventory().getItem(blueprintId, ItemType.BLUEPRINT);
        Blueprint blueprint = Blueprint.wrapItem(blueprintItem);
        this.parent.getInventory().removeItem(blueprintId, blueprint.getTotalCount());
        float successChance = blueprint.getChance();
        IItem toolsItem = this.parent.getInventory().getItem(toolsId, ItemType.TOOLS);
        if (toolsItem != null && toolsItem.getCount() > 0) {
            successChance += Tools.wrapItem(toolsItem).getBonus();
            this.parent.getInventory().removeItem(toolsId, 1);
        }
        CraftResult result = new CraftResult();
        result.setCarId(carId);
        result.setUpgradeId(upgradeId);
        result.setBlueprintId(blueprintId);
        result.setToolsId(toolsId);
        float targetGaus = 1.0f - successChance;
        Random random = new Random();
        double gaussian = random.nextGaussian();
        boolean success = false;
        if (Math.abs(gaussian) > targetGaus) {
            success = true;
        }
        if (success) {
            upgrade.updateGrade(upgrade.getGrade().getNextGrade());
            result.setUpgrade(upgrade);
            result.setSuccess(true);
            this.parent.getQuests().notifyQuests(this.parent, Methods.craftUpgrade.getId(), new Object[0]);
        } else {
            result.setSuccess(false);
        }
        return result;
    }

    @Override // mobi.sr.logic.craft.ICraftController
    public CarUpgrade applyCraftResult(CraftResult result) throws GameException {
        checkParams(result.getCarId(), result.getUpgradeId(), result.getBlueprintId());
        UserCar car = this.parent.getGarage().getCar(result.getCarId());
        CarUpgrade upgrade = car.getInstalledUpgradeById(result.getUpgradeId());
        IItem blueprintItem = this.parent.getInventory().getItem(result.getBlueprintId(), ItemType.BLUEPRINT);
        Blueprint blueprint = Blueprint.wrapItem(blueprintItem);
        this.parent.getInventory().removeItem(result.getBlueprintId(), blueprint.getTotalCount());
        IItem toolsItem = this.parent.getInventory().getItem(result.getToolsId(), ItemType.TOOLS);
        if (toolsItem != null && toolsItem.getCount() > 0) {
            this.parent.getInventory().removeItem(result.getToolsId(), 1);
        }
        if (result.isSuccess()) {
            upgrade.updateGrade(upgrade.getGrade().getNextGrade());
            car.updateConfig();
            this.parent.getQuests().notifyQuests(this.parent, Methods.craftUpgrade.getId(), new Object[0]);
        }
        return result.getUpgrade();
    }

    private void checkParams(long carId, long upgradeId, long blueprintId) throws GameException {
        UserCar car = this.parent.getGarage().getCar(carId);
        if (car == null) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        CarUpgrade upgrade = car.getInstalledUpgradeById(upgradeId);
        if (upgrade == null) {
            throw new GameException(Error.UPGRADE_NOT_FOUND);
        }
        if (!upgrade.getGrade().isHasNext()) {
            throw new GameException(Error.ITEM_CANT_BE_UPGRADED);
        }
        IItem blueprintItem = this.parent.getInventory().getItem(blueprintId, ItemType.BLUEPRINT);
        if (blueprintItem == null) {
            throw new GameException(Error.NOT_ENOUGHT_BLUEPRINTS);
        }
        Blueprint blueprint = Blueprint.wrapItem(blueprintItem);
        if (blueprint.getBaseItem().getGrade() != upgrade.getGrade()) {
            throw new GameException(Error.INVALID_BLUEPRINT_GRADE);
        }
        if (blueprint.getCount() < blueprint.getTotalCount()) {
            throw new GameException(Error.NOT_ENOUGHT_BLUEPRINTS);
        }
    }
}

package mobi.sr.logic.items;

import mobi.sr.logic.database.BlueprintDatabase;
import mobi.sr.logic.database.ToolsDatabase;
import mobi.sr.logic.items.base.BaseItem;

/* JADX INFO: loaded from: classes3.dex */
public class ItemFactory {
    public static BaseItem createItem(int baseId, ItemType type) {
        switch (type) {
            case BLUEPRINT:
                return BlueprintDatabase.get(baseId);
            case TOOLS:
                return ToolsDatabase.get(baseId);
            default:
                throw new IllegalArgumentException("Предмет с типом " + type + " не определена в фабрике!");
        }
    }

    public static boolean isItemExist(int baseId, ItemType type) {
        if (type == ItemType.NONE) {
            return false;
        }
        BaseItem upgrade = createItem(baseId, type);
        return upgrade != null;
    }
}

package mobi.sr.logic.items.wrappers;

import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.base.BaseBlueprint;

/* JADX INFO: loaded from: classes3.dex */
public class Blueprint extends ItemWrapper<BaseBlueprint> {
    private Blueprint(IItem item) {
        super(item);
    }

    public static Blueprint wrapItem(IItem inventoryItem) {
        Blueprint instance = new Blueprint(inventoryItem);
        return instance;
    }

    public int getTotalCount() {
        return getBaseItem().getGrade().getBlueprintsNeed();
    }

    public float getSuccessChance() {
        return getBaseItem().getGrade().getChance() * 100.0f;
    }

    public float getChance() {
        return getBaseItem().getGrade().getChance();
    }
}

package mobi.sr.logic.items.wrappers;

import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.base.BaseTools;

/* JADX INFO: loaded from: classes3.dex */
public class Tools extends ItemWrapper<BaseTools> {
    private Tools(IItem item) {
        super(item);
    }

    public static Tools wrapItem(IItem inventoryItem) {
        Tools instance = new Tools(inventoryItem);
        return instance;
    }

    public float getBonus() {
        return getBaseItem().getBonus() * 0.01f;
    }
}

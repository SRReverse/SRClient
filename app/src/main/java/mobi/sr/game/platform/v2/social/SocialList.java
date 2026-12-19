package mobi.sr.game.platform.v2.social;

import java.util.ArrayList;
import java.util.Collection;
import mobi.sr.game.platform.v2.social.ISocialIdentifiable;

/* JADX INFO: loaded from: classes3.dex */
public class SocialList<T extends ISocialIdentifiable> extends ArrayList<T> {
    private int count;
    private int offset;

    public SocialList() {
    }

    public SocialList(int initialCapacity) {
        super(initialCapacity);
    }

    public SocialList(Collection<? extends T> c) {
        super(c);
    }

    public int getCount() {
        return this.count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getOffset() {
        return this.offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public T findById(String id) {
        if (id == null) {
            return null;
        }
        for (T object : this) {
            if (id.equals(object.getId())) {
                return object;
            }
        }
        return null;
    }
}

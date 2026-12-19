package mobi.sr.game.utils;

/* JADX INFO: loaded from: classes3.dex */
public class ObjectStore<T> {
    private boolean stored = false;
    private T object = null;

    public void push(T object) {
        this.stored = true;
        this.object = object;
    }

    public boolean isStored() {
        return this.stored;
    }

    public T getStoredObject() {
        if (!this.stored) {
            throw new IllegalStateException("object store is empty!");
        }
        return this.object;
    }

    public T pop() {
        if (!this.stored) {
            throw new IllegalStateException("object store is empty!");
        }
        this.stored = false;
        T obj = this.object;
        this.object = null;
        return obj;
    }

    public void clear() {
        this.stored = false;
        this.object = null;
    }
}

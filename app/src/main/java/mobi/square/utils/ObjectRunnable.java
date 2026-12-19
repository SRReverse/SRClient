package mobi.square.utils;

/* JADX INFO: loaded from: classes2.dex */
public abstract class ObjectRunnable<T> implements Runnable {
    public final T object;

    public ObjectRunnable(T object) {
        this.object = object;
    }
}

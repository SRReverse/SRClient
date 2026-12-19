package mobi.square.common.net;

/* JADX INFO: loaded from: classes2.dex */
public interface IDataListener {
    int getMethod();

    int getSequence();

    void onData(Pack pack);
}

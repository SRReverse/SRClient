package mobi.square.common.net.connector;

import mobi.square.common.net.IDataListener;
import mobi.square.common.net.Pack;

/* JADX INFO: loaded from: classes2.dex */
public abstract class PackListener implements IDataListener {
    private int sequence = 0;
    private int method = 0;

    @Override // mobi.square.common.net.IDataListener
    public abstract void onData(Pack pack);

    void setSequence(int sequence) {
        this.sequence = sequence;
    }

    void setMethod(int method) {
        this.method = method;
    }

    @Override // mobi.square.common.net.IDataListener
    public int getSequence() {
        return this.sequence;
    }

    @Override // mobi.square.common.net.IDataListener
    public int getMethod() {
        return this.method;
    }
}

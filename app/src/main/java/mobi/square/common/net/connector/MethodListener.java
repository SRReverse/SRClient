package mobi.square.common.net.connector;

import mobi.square.common.methos.IMethod;
import mobi.square.common.net.IDataListener;

/* JADX INFO: loaded from: classes2.dex */
public abstract class MethodListener implements IDataListener {
    private int method;

    public MethodListener(IMethod method) {
        this(method.getId());
    }

    public MethodListener(int method) {
        this.method = 0;
        this.method = method;
    }

    @Override // mobi.square.common.net.IDataListener
    public int getMethod() {
        return this.method;
    }

    @Override // mobi.square.common.net.IDataListener
    public int getSequence() {
        return -1;
    }
}

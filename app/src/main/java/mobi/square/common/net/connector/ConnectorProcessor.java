package mobi.square.common.net.connector;

import io.netty.channel.Channel;
import java.util.Collection;
import java.util.Iterator;
import java.util.concurrent.LinkedBlockingQueue;
import mobi.square.common.net.IDataListener;
import mobi.square.common.net.IDecoderProcessor;
import mobi.square.common.net.Pack;

/* JADX INFO: loaded from: classes2.dex */
public class ConnectorProcessor implements IDecoderProcessor {
    private Collection<IDataListener> dataListeners = new LinkedBlockingQueue();

    @Override // mobi.square.common.net.IDecoderProcessor
    public void process(Pack pack, Channel channel) {
        handleData(pack);
    }

    public void addListener(IDataListener listener) {
        this.dataListeners.add(listener);
    }

    public void removeListener(IDataListener listener) {
        this.dataListeners.remove(listener);
    }

    public void removeListener(int sequence) {
        Iterator<IDataListener> iterator = this.dataListeners.iterator();
        while (iterator.hasNext()) {
            IDataListener listener = iterator.next();
            if ((listener instanceof PackListener) && listener.getSequence() == sequence) {
                iterator.remove();
            }
        }
    }

    public void clearListeners() {
        this.dataListeners.clear();
    }

    protected void handleData(Pack pack) {
        Iterator<IDataListener> iterator = this.dataListeners.iterator();
        while (iterator.hasNext()) {
            IDataListener listener = iterator.next();
            int method = pack.getMethod();
            int sequence = pack.getSequence();
            if (listener instanceof PackListener) {
                if (listener.getSequence() == sequence && listener.getMethod() == method) {
                    pack.retain();
                    listener.onData(pack);
                    iterator.remove();
                }
            } else if (listener instanceof MethodListener) {
                if (listener.getMethod() == method) {
                    pack.retain();
                    listener.onData(pack);
                }
            } else {
                pack.retain();
                listener.onData(pack);
            }
        }
    }

    @Override // mobi.square.common.net.IDecoderProcessor
    public void release() {
    }

    @Override // mobi.square.common.net.IDecoderProcessor
    public void registerChannel(Channel channel) {
    }
}

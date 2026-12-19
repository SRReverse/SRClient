package mobi.square.common.net.connector;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import mobi.square.common.net.Decoder;
import mobi.square.common.net.Encoder;
import mobi.square.common.net.IDataListener;
import mobi.square.common.net.Pack;
import mobi.sr.logic.config.Config;

/* JADX INFO: loaded from: classes2.dex */
public class Connector {
    private ConnectorProcessor connectorProcessor;
    private List<IConnectorListener> listeners;
    private final int port;
    private final String server;
    private Channel channel = null;
    private boolean isConnected = false;
    private int sequence = 0;
    private int timeOut = Config.USER_DECALS_BASE_ID;

    public Connector(String server, int port) {
        this.connectorProcessor = null;
        this.listeners = null;
        this.server = server;
        this.port = port;
        this.connectorProcessor = new ConnectorProcessor();
        this.listeners = new CopyOnWriteArrayList();
    }

    public void connect() {
        connect(this.server);
    }

    public void connect(final String serverIp) {
        if (isConnected()) {
            throw new IllegalStateException("Client already connected");
        }
        Runnable clientThread = new Runnable() { // from class: mobi.square.common.net.connector.Connector.1
            /* JADX WARN: Type inference failed for: r2v0, types: [io.netty.channel.ChannelFuture] */
            @Override // java.lang.Runnable
            public void run() {
                EventLoopGroup workerGroup = new NioEventLoopGroup();
                try {
                    Bootstrap boot = new Bootstrap();
                    boot.group(workerGroup);
                    boot.channel(NioSocketChannel.class);
                    boot.option(ChannelOption.SO_KEEPALIVE, true);
                    boot.option(ChannelOption.MAX_MESSAGES_PER_READ, 2048);
                    boot.option(ChannelOption.CONNECT_TIMEOUT_MILLIS, Integer.valueOf(Connector.this.timeOut));
                    boot.handler(new ChannelInitializer<SocketChannel>() { // from class: mobi.square.common.net.connector.Connector.1.1
                        /* JADX INFO: Access modifiers changed from: protected */
                        @Override // io.netty.channel.ChannelInitializer
                        public void initChannel(SocketChannel ch) throws Exception {
                            ch.pipeline().addLast("encoder", new Encoder());
                            ch.pipeline().addLast("decoder", new Decoder(Connector.this.connectorProcessor));
                        }
                    });
                    Connector.this.handleConnecting();
//                    ?? Sync = boot.connect(serverIp, Connector.this.port).sync();
                    ChannelFuture sync =
                            boot.connect(serverIp, Connector.this.port).sync();

                    Connector.this.setChannel(sync.channel());
                    Connector.this.setConnected(true);
                    sync.channel().closeFuture().sync();

                    Connector.this.setChannel(Sync.channel());
                    Connector.this.setConnected(true);
                    Sync.channel().closeFuture().sync();
                } catch (Exception e) {
                    Exception newExc = new Exception("Обновление игры. Игра будет доступна в ближайшее время");
                    Connector.this.handleError(newExc);
                } finally {
                    workerGroup.shutdownGracefully();
                    Connector.this.setConnected(false);
                }
            }
        };
        new Thread(clientThread).start();
    }

    public void disconnect() {
        if (isConnected()) {
            getChannel().disconnect();
        }
    }

    public boolean isConnected() {
        return this.isConnected;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setConnected(boolean isConnected) {
        if (this.isConnected != isConnected) {
            this.isConnected = isConnected;
            handleState(isConnected);
            if (isConnected) {
                handleConnected();
            } else {
                handleDisconnected();
            }
        }
    }

    public void setClientProcessor(ConnectorProcessor connectorProcessor) {
        this.connectorProcessor = connectorProcessor;
    }

    public void sendPack(Pack pack) {
        if (isConnected()) {
            pack.setSequence(getSequence());
            getChannel().write(pack.toByteBuff());
        }
    }

    public void sendPackWithFlush(Pack pack) {
        if (isConnected()) {
            pack.setSequence(getSequence());
            getChannel().write(pack.toByteBuff());
            getChannel().flush();
        }
    }

    public int sendPackWithFlush(Pack pack, PackListener packListener) {
        if (!isConnected()) {
            return -1;
        }
        int sequence = getSequence();
        pack.setSequence(sequence);
        packListener.setSequence(sequence);
        packListener.setMethod(pack.getMethod());
        this.connectorProcessor.addListener(packListener);
        getChannel().write(pack.toByteBuff());
        getChannel().flush();
        return sequence;
    }

    public int sendPack(Pack pack, PackListener packListener) {
        if (!isConnected()) {
            return -1;
        }
        int sequence = getSequence();
        pack.setSequence(sequence);
        packListener.setSequence(sequence);
        packListener.setMethod(pack.getMethod());
        this.connectorProcessor.addListener(packListener);
        getChannel().write(pack.toByteBuff());
        return sequence;
    }

    public void addListener(IDataListener listener) {
        this.connectorProcessor.addListener(listener);
    }

    public void addListener(MethodListener listener) {
        this.connectorProcessor.addListener(listener);
    }

    public void addListener(DataListener listener) {
        this.connectorProcessor.addListener(listener);
    }

    public synchronized void removeListener(IDataListener listener) {
        this.connectorProcessor.removeListener(listener);
    }

    public synchronized void removeListener(int sequence) {
        this.connectorProcessor.removeListener(sequence);
    }

    public void addListener(IConnectorListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(IConnectorListener listener) {
        this.listeners.remove(listener);
    }

    public void clearListeners() {
        this.listeners.clear();
        this.connectorProcessor.clearListeners();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleConnecting() {
        for (IConnectorListener listener : this.listeners) {
            listener.onConnecting();
        }
    }

    private void handleConnected() {
        this.sequence = 0;
        for (IConnectorListener listener : this.listeners) {
            listener.onConnected();
        }
    }

    private void handleDisconnected() {
        for (IConnectorListener listener : this.listeners) {
            listener.onDisconnected();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleError(Exception e) {
        for (IConnectorListener listener : this.listeners) {
            listener.onError(e);
        }
    }

    private void handleState(boolean state) {
        for (IConnectorListener listener : this.listeners) {
            listener.handleState(state);
        }
    }

    private Channel getChannel() {
        return this.channel;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setChannel(Channel channel) {
        this.channel = channel;
    }

    private int getSequence() {
        this.sequence++;
        if (this.sequence <= 0) {
            this.sequence = 1;
        }
        return this.sequence;
    }

    public long getTimeOutMillis() {
        return this.timeOut;
    }

    public void setTimeOutMillis(int timeOut) {
        this.timeOut = timeOut;
    }
}

package mobi.square.common.net;

import io.netty.channel.Channel;

/* JADX INFO: loaded from: classes2.dex */
public interface IDecoderProcessor {
    void process(Pack pack, Channel channel);

    void registerChannel(Channel channel);

    void release();
}

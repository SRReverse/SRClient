package mobi.square.common.net;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

/* JADX INFO: loaded from: classes2.dex */
public class Decoder extends ChannelInboundHandlerAdapter {
    private IDecoderProcessor processor;
    private ByteBuf buffer = null;

    public Decoder(IDecoderProcessor processor) {
        this.processor = null;
        this.processor = processor;
    }

    @Override // io.netty.channel.ChannelHandlerAdapter, io.netty.channel.ChannelHandler
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        this.buffer = Unpooled.buffer();
    }

    @Override // io.netty.channel.ChannelHandlerAdapter, io.netty.channel.ChannelHandler
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        this.buffer.release();
    }

    @Override // io.netty.channel.ChannelInboundHandlerAdapter, io.netty.channel.ChannelInboundHandler
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof ByteBuf) {
            ByteBuf message = (ByteBuf) msg;
            this.buffer.writeBytes(message);
            message.release();
            return;
        }
        super.channelRead(ctx, msg);
    }

    @Override // io.netty.channel.ChannelInboundHandlerAdapter, io.netty.channel.ChannelInboundHandler
    public void channelReadComplete(ChannelHandlerContext ctx) throws Exception {
        if (this.buffer.isReadable()) {
            boolean result = parseData(ctx);
            if (result) {
                this.buffer.clear();
            }
        }
    }

    @Override // io.netty.channel.ChannelInboundHandlerAdapter, io.netty.channel.ChannelInboundHandler
    public void channelRegistered(ChannelHandlerContext ctx) throws Exception {
        this.processor.registerChannel(ctx.channel());
    }

    @Override // io.netty.channel.ChannelInboundHandlerAdapter, io.netty.channel.ChannelInboundHandler
    public void channelUnregistered(ChannelHandlerContext ctx) throws Exception {
        this.processor.release();
    }

    private boolean parseData(ChannelHandlerContext ctx) {
        while (this.buffer.isReadable()) {
            if (this.buffer.readableBytes() < 4) {
                return false;
            }
            int size = this.buffer.readInt();
            if (this.buffer.readableBytes() < size) {
                this.buffer.resetReaderIndex();
                return false;
            }
            ByteBuf message = Unpooled.buffer(size);
            message.writeBytes(this.buffer, size);
            Pack pack = Pack.newInstance(message);
            this.processor.process(pack, ctx.channel());
            pack.release();
            message.release();
        }
        return true;
    }

    @Override // io.netty.channel.ChannelInboundHandlerAdapter, io.netty.channel.ChannelHandlerAdapter, io.netty.channel.ChannelHandler, io.netty.channel.ChannelInboundHandler
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        ctx.close();
        this.processor.release();
    }
}

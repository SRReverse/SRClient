package mobi.square.common.net;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.internal.StringUtil;
import java.nio.charset.Charset;
import mobi.square.common.methos.IMethod;

/* JADX INFO: loaded from: classes2.dex */
public class Pack {
    private static final Charset CHARSET = Charset.forName("UTF-8");
    private int method = 0;
    private int error = 0;
    private int sequence = 0;
    private ByteBuf data = null;
    private boolean released = false;

    private Pack() {
    }

    public static Pack newInstance(ByteBuf byteBuffer) {
        ByteBuf buffer = Unpooled.copiedBuffer(byteBuffer);
        Pack instance = new Pack();
        instance.setMethod(buffer.readInt());
        instance.setError(buffer.readInt());
        instance.setSequence(buffer.readInt());
        ByteBuf dest = Unpooled.copiedBuffer(buffer);
        instance.setData(dest);
        buffer.release();
        return instance;
    }

    public static Pack newInstance(int method, int sequence) {
        Pack instance = new Pack();
        instance.setMethod(method);
        instance.setError(0);
        instance.setSequence(sequence);
        instance.setData(Unpooled.buffer());
        return instance;
    }

    public static Pack newInstance(int method) {
        return newInstance(method, 0);
    }

    public static Pack newInstance(IMethod method) {
        return newInstance(method.getId(), 0);
    }

    public static Pack newInstance(int method, int error, int sequence) {
        Pack instance = new Pack();
        instance.setMethod(method);
        instance.setError(error);
        instance.setSequence(sequence);
        instance.setData(Unpooled.buffer());
        return instance;
    }

    public static Pack newInstance(int method, int error, int sequence, ByteBuf data) {
        Pack instance = new Pack();
        instance.setMethod(method);
        instance.setError(error);
        instance.setSequence(sequence);
        instance.setData(Unpooled.copiedBuffer(data));
        data.release();
        return instance;
    }

    public static Pack newInstance(Pack pack) {
        return newInstance(pack.getMethod(), pack.getSequence());
    }

    public int getMethod() {
        return this.method;
    }

    public void setMethod(int method) {
        this.method = method;
    }

    public int getError() {
        return this.error;
    }

    public void setError(int error) {
        this.error = error;
    }

    public int getSequence() {
        return this.sequence;
    }

    public void setSequence(int sequence) {
        this.sequence = sequence;
    }

    public ByteBuf getData() {
        return this.data;
    }

    public void setData(ByteBuf data) {
        this.data = data;
    }

    public ByteBuf toByteBuff() {
        ByteBuf buffer = Unpooled.buffer();
        int size = getData().readableBytes() + 12;
        buffer.writeInt(size);
        buffer.writeInt(getMethod());
        buffer.writeInt(getError());
        buffer.writeInt(getSequence());
        buffer.writeBytes(getData());
        release();
        return buffer;
    }

    public void retain() {
        this.data.retain();
    }

    public void release() {
        this.released = this.data.release();
    }

    public boolean isReleased() {
        return this.released;
    }

    public void reset() {
        this.data.resetReaderIndex();
    }

    public void print() {
        System.out.println("----->");
        System.out.println("Method: " + getMethod());
        System.out.println("Error: " + getError());
        System.out.println("Sequence: " + getSequence());
        System.out.println(formatByteBuf("Data", getData()));
    }

    public boolean isOk() {
        return getError() == 0;
    }

    public boolean isError() {
        return getError() != 0;
    }

    private String formatByteBuf(String eventName, ByteBuf msg) {
        int length = msg.readableBytes();
        if (length == 0) {
            StringBuilder buf = new StringBuilder(eventName.length() + 4);
            buf.append(eventName).append(": 0B");
            return buf.toString();
        }
        int rows = (length % 15 == 0 ? 0 : 1) + (length / 16) + 4;
        StringBuilder buf2 = new StringBuilder(eventName.length() + 2 + 10 + 1 + 2 + (rows * 80));
        buf2.append(eventName).append(": ").append(length).append('B').append(StringUtil.NEWLINE);
        ByteBufUtil.appendPrettyHexDump(buf2, msg);
        return buf2.toString();
    }

    public int readInt() {
        return this.data.readInt();
    }

    public boolean isHasInt() {
        return this.data.isReadable(4);
    }

    public float readFloat() {
        return this.data.readFloat();
    }

    public boolean isHasFloat() {
        return this.data.isReadable(4);
    }

    public long readLong() {
        return this.data.readLong();
    }

    public boolean isHasLong() {
        return this.data.isReadable(8);
    }

    public byte[] readBytes() {
        int length = this.data.readInt();
        byte[] result = new byte[length];
        this.data.readBytes(result, 0, length);
        return result;
    }

    public boolean isHasBytes() {
        return this.data.isReadable(4);
    }

    public String readString() {
        String result = new String(readBytes(), Charset.forName("UTF-8"));
        return result;
    }

    public boolean isReadable() {
        return this.data.isReadable();
    }

    public void writeInt(int value) {
        this.data.writeInt(value);
    }

    public void writeFloat(float value) {
        this.data.writeFloat(value);
    }

    public void writeLong(long value) {
        this.data.writeLong(value);
    }

    public void writeBytes(byte[] bytes) {
        this.data.writeInt(bytes.length);
        this.data.writeBytes(bytes);
    }

    public void writeString(String string) {
        writeBytes(string.getBytes(CHARSET));
    }
}

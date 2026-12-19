package mobi.square.common.net.patch;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Patch;
import mobi.square.common.util.SquareUtils;

/* JADX INFO: loaded from: classes2.dex */
public class PatchFile implements ProtoConvertor<Patch.PatchFileProto> {
    private long hash;
    private String path;
    private long size;

    public PatchFile(String path, long hash, long size) {
        this.path = null;
        this.hash = 0L;
        this.size = 0L;
        if (path == null) {
            throw new IllegalArgumentException("path cannot be null");
        }
        if (path.isEmpty()) {
            throw new IllegalArgumentException("path is empty");
        }
        this.path = path.replace('\\', '/');
        this.hash = hash;
        this.size = size;
    }

    public PatchFile(Patch.PatchFileProto proto) {
        this.path = null;
        this.hash = 0L;
        this.size = 0L;
        fromProto(proto);
    }

    public String getPath() {
        return this.path;
    }

    public long getHash() {
        return this.hash;
    }

    public long getSize() {
        return this.size;
    }

    public String toString() {
        Object[] objArr = new Object[3];
        objArr[0] = this.path != null ? "\"" + this.path + "\"" : "null";
        objArr[1] = SquareUtils.humanReadableByteCount(this.size, true);
        objArr[2] = Long.valueOf(this.hash);
        return String.format("path: %s, size: %s, hash: %016x", objArr);
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Patch.PatchFileProto proto) {
        reset();
        this.path = proto.getPath();
        this.hash = proto.getHash();
        this.size = proto.getSize();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Patch.PatchFileProto toProto() {
        Patch.PatchFileProto.Builder builder = Patch.PatchFileProto.newBuilder();
        builder.setPath(this.path);
        builder.setHash(this.hash);
        builder.setSize(this.size);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.path = null;
        this.hash = 0L;
        this.size = 0L;
    }
}

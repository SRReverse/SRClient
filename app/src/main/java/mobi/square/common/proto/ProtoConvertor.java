package mobi.square.common.proto;

/* JADX INFO: loaded from: classes2.dex */
public interface ProtoConvertor<C> {
    void fromProto(C c);

    void reset();

    C toProto();
}

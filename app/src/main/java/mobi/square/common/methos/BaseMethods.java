package mobi.square.common.methos;

/* JADX INFO: loaded from: classes2.dex */
public enum BaseMethods implements IMethod {
    getContentVersion(1),
    getContentPart(2),
    getPatchContainer(3),
    getPatchFile(4),
    checkVersion(5),
    reserved(100);

    private int id;

    BaseMethods(int id) {
        this.id = id;
    }

    @Override // mobi.square.common.methos.IMethod
    public int getId() {
        return this.id;
    }
}

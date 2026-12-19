package mobi.sr.logic.lobby;

import java.util.Date;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.net.SessionContext;
import mobi.sr.common.proto.compiled.LobbyEventContainer;
import org.apache.commons.configuration2.tree.DefaultExpressionEngineSymbols;

/* JADX INFO: loaded from: classes3.dex */
public class LobbyLog implements ProtoConvertor<LobbyEventContainer.LobbyLogProto> {
    private Date date;
    private String message;
    private LobbyEventContainer.LobbyLogProto.LobbyLogLevel level = LobbyEventContainer.LobbyLogProto.LobbyLogLevel.DETAIL;
    private LobbyEventContainer.LobbyLogProto.LobbyLogType type = LobbyEventContainer.LobbyLogProto.LobbyLogType.COMMON;

    public static LobbyLog newInstance(LobbyEventContainer.LobbyLogProto proto) {
        LobbyLog instance = new LobbyLog();
        instance.fromProto(proto);
        return instance;
    }

    public Date getDate() {
        return this.date;
    }

    public LobbyLog setDate(Date date) {
        this.date = date;
        return this;
    }

    public LobbyEventContainer.LobbyLogProto.LobbyLogLevel getLevel() {
        return this.level;
    }

    public LobbyLog setLevel(LobbyEventContainer.LobbyLogProto.LobbyLogLevel level) {
        this.level = level;
        return this;
    }

    public LobbyEventContainer.LobbyLogProto.LobbyLogType getType() {
        return this.type;
    }

    public LobbyLog setType(LobbyEventContainer.LobbyLogProto.LobbyLogType type) {
        this.type = type;
        return this;
    }

    public String getMessage() {
        return SessionContext.hasContext() ? this.message + "[" + SessionContext.get().getLocale() + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END : this.message;
    }

    public LobbyLog setMessage(String message) {
        this.message = message;
        return this;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(LobbyEventContainer.LobbyLogProto proto) {
        this.date = new Date(proto.getTimestamp());
        this.level = proto.getLevel();
        this.type = proto.getType();
        this.message = proto.getMessage();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public LobbyEventContainer.LobbyLogProto toProto() {
        return LobbyEventContainer.LobbyLogProto.newBuilder().setTimestamp(this.date.getTime()).setLevel(this.level).setType(this.type).setMessage(this.message).build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }
}

package mobi.square.common.exception;

import mobi.square.common.error.Error;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.GException;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes2.dex */
public class GameException extends Exception implements ProtoConvertor<GException.GameExceptionProto> {
    private static final String defaultMessage = "ERR_INVALID_OPERATION";
    private static final long serialVersionUID = 1;
    private int error;
    private String errorDescription;
    private ErrorLevel errorLevel;
    private String errorMessage;

    public GameException() {
        this.errorLevel = ErrorLevel.INFO;
        this.errorMessage = null;
        this.errorDescription = null;
        this.error = Error.INFO.getNum();
        this.errorMessage = defaultMessage;
    }

    public GameException(ErrorLevel errorLevel, Error error) {
        this();
        this.errorLevel = errorLevel;
        this.error = error.getNum();
    }

    public GameException(ErrorLevel errorLevel, Error error, Object... params) {
        this(errorLevel);
        this.errorMessage = convertParamsToString(params);
    }

    public GameException(Object... params) {
        this.errorLevel = ErrorLevel.INFO;
        this.errorMessage = null;
        this.errorDescription = null;
        this.error = Error.INFO.getNum();
        this.errorMessage = convertParamsToString(params);
    }

    public ErrorLevel getErrorLevel() {
        return this.errorLevel;
    }

    public void setErrorLevel(ErrorLevel errorLevel) {
        this.errorLevel = errorLevel;
    }

    public boolean isCritical() {
        return this.errorLevel == ErrorLevel.CRITICAL;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    public int getError() {
        return this.error;
    }

    public void setError(int error) {
        this.error = error;
    }

    public void setErrorDescription(String errorDescription) {
        this.errorDescription = errorDescription;
    }

    public String getErrorDescription() {
        return this.errorDescription;
    }

    private static String convertParamsToString(Object... errorParams) {
        if (errorParams.length == 0) {
            return "";
        }
        if (errorParams.length == 1) {
            return errorParams[0].toString();
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < errorParams.length; i++) {
            result.append(errorParams[i]);
            if (i != errorParams.length - 1) {
                result.append(StringUtils.SPACE);
            }
        }
        return result.toString();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(GException.GameExceptionProto proto) {
        reset();
        if (proto.hasError()) {
            this.error = proto.getError();
        }
        if (proto.hasErrorLevel()) {
            this.errorLevel = ErrorLevel.valueOf(proto.getErrorLevel().toString());
        }
        if (proto.hasErrorMessage()) {
            this.errorMessage = proto.getErrorMessage();
        }
        if (proto.hasErrorDescription()) {
            this.errorDescription = proto.getErrorDescription();
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public GException.GameExceptionProto toProto() {
        GException.GameExceptionProto.Builder builder = GException.GameExceptionProto.newBuilder();
        builder.setError(this.error);
        builder.setErrorLevel(GException.GameExceptionProto.ErrorLevel.valueOf(this.errorLevel.toString()));
        if (this.errorMessage != null) {
            builder.setErrorMessage(this.errorMessage);
        }
        if (this.errorDescription != null) {
            builder.setErrorDescription(this.errorDescription);
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.errorLevel = ErrorLevel.INFO;
        this.errorMessage = null;
        this.errorDescription = null;
        this.error = Error.INFO.getNum();
    }
}

package mobi.sr.game.platform.v2;

/* JADX INFO: loaded from: classes3.dex */
public class PlatformApiException extends Exception {
    private PlatformApiErrorCode errorCode;
    private boolean isServerError;

    public PlatformApiException() {
        init(PlatformApiErrorCode.UNKNOWN, false);
    }

    public PlatformApiException(PlatformApiErrorCode errorCode) {
        init(errorCode, false);
    }

    public PlatformApiException(PlatformApiErrorCode errorCode, boolean isServerError) {
        init(errorCode, isServerError);
    }

    public PlatformApiException(PlatformApiErrorCode errorCode, boolean isServerError, Throwable cause) {
        super(cause);
        init(errorCode, isServerError);
    }

    public PlatformApiException(PlatformApiErrorCode errorCode, boolean isServerError, String message) {
        super(message);
        init(errorCode, isServerError);
    }

    public PlatformApiException(String message, Throwable cause) {
        super(message, cause);
        init(PlatformApiErrorCode.UNKNOWN, false);
    }

    public PlatformApiException(Throwable cause) {
        super(cause);
        init(PlatformApiErrorCode.UNKNOWN, false);
    }

    public PlatformApiException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
        init(PlatformApiErrorCode.UNKNOWN, false);
    }

    private void init(PlatformApiErrorCode errorCode, boolean isServerError) {
        this.errorCode = errorCode;
        this.isServerError = isServerError;
    }

    public boolean isServerError() {
        return this.isServerError;
    }

    public void setServerError(boolean isServerError) {
        this.isServerError = isServerError;
    }

    public PlatformApiErrorCode getErrorCode() {
        return this.errorCode;
    }

    public void setErrorCode(PlatformApiErrorCode errorCode) {
        this.errorCode = errorCode;
    }
}

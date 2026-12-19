package mobi.sr.game;

/* JADX INFO: loaded from: classes3.dex */
public final class SRParams {
    private static boolean isShowFps = true;
    private static boolean isEnableFunction = false;
    private static float mainMusicPosition = 0.0f;
    private static float raceMusicPosition = 0.0f;
    private static String invitedBy = null;

    private SRParams() {
    }

    public static boolean isShowFps() {
        return isShowFps;
    }

    public static void setShowFps(boolean isShowFps2) {
        isShowFps = isShowFps2;
    }

    public static float getMainMusicPosition() {
        return mainMusicPosition;
    }

    public static void setMainMusicPosition(float mainMusicPosition2) {
        mainMusicPosition = mainMusicPosition2;
    }

    public static float getRaceMusicPosition() {
        return raceMusicPosition;
    }

    public static void setRaceMusicPosition(float raceMusicPosition2) {
        raceMusicPosition = raceMusicPosition2;
    }

    public static boolean isEnableFunction() {
        return isEnableFunction;
    }

    public static void setEnableFunction(boolean isEnableFunction2) {
        isEnableFunction = isEnableFunction2;
    }

    public static String getInvitedBy() {
        return invitedBy;
    }

    public static void setInvitedBy(String invitedBy2) {
        invitedBy = invitedBy2;
    }
}

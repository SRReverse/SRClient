package mobi.sr.game.audio.music.action;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.utils.Pools;

/* JADX INFO: loaded from: classes3.dex */
public final class SRMusicActions {
    private SRMusicActions() {
    }

    public static <T extends SRMusicAction> T action(Class<T> type) {
        Pool<T> pool = Pools.get(type);
        T action = pool.obtain();
        action.setPool(pool);
        return action;
    }

    public static SRMusicVolumeToAction volumeTo(float volume) {
        return volumeTo(volume, 0.0f, null);
    }

    public static SRMusicVolumeToAction volumeTo(float volume, float duration) {
        return volumeTo(volume, duration, null);
    }

    public static SRMusicVolumeToAction volumeTo(float volume, float duration, Interpolation interpolation) {
        SRMusicVolumeToAction action = (SRMusicVolumeToAction) action(SRMusicVolumeToAction.class);
        action.setVolume(volume);
        action.setDuration(duration);
        action.setInterpolation(interpolation);
        return action;
    }

    public static SRMusicSequenceAction sequence(SRMusicAction... actions) {
        SRMusicSequenceAction action = (SRMusicSequenceAction) action(SRMusicSequenceAction.class);
        action.addActions(actions);
        return action;
    }

    public static SRMusicRunnableAction run(Runnable runnable) {
        SRMusicRunnableAction action = (SRMusicRunnableAction) action(SRMusicRunnableAction.class);
        action.setRunnable(runnable);
        return action;
    }

    public static SRMusicPlayAction play() {
        SRMusicPlayAction action = (SRMusicPlayAction) action(SRMusicPlayAction.class);
        return action;
    }

    public static SRMusicPauseAction pause() {
        SRMusicPauseAction action = (SRMusicPauseAction) action(SRMusicPauseAction.class);
        return action;
    }

    public static SRMusicStopAction stop() {
        SRMusicStopAction action = (SRMusicStopAction) action(SRMusicStopAction.class);
        return action;
    }

    public static SRMusicSetPositionAction setPosition(float position) {
        SRMusicSetPositionAction action = (SRMusicSetPositionAction) action(SRMusicSetPositionAction.class);
        action.setPosition(position);
        return action;
    }

    public static SRMusicSetVolumeAction setVolume(float volume) {
        SRMusicSetVolumeAction action = (SRMusicSetVolumeAction) action(SRMusicSetVolumeAction.class);
        action.setVolume(volume);
        return action;
    }
}

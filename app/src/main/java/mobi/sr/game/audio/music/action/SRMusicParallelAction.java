package mobi.sr.game.audio.music.action;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import mobi.sr.game.audio.music.SRMusic;

/* JADX INFO: loaded from: classes3.dex */
public class SRMusicParallelAction extends SRMusicAction {
    Array<SRMusicAction> actions = new Array<>(4);
    private boolean complete = false;

    @Override // mobi.sr.game.audio.music.action.SRMusicAction
    public boolean act(float delta) {
        boolean z = true;
        if (!this.complete) {
            this.complete = true;
            Pool pool = getPool();
            setPool(null);
            try {
                Array<SRMusicAction> actions = this.actions;
                int n = actions.size;
                for (int i = 0; i < n && getMusic() != null; i++) {
                    SRMusicAction currentAction = actions.get(i);
                    if (currentAction.getMusic() != null && !currentAction.act(delta)) {
                        this.complete = false;
                    }
                    if (getMusic() != null) {
                    }
                }
                z = this.complete;
            } finally {
                setPool(pool);
            }
        }
        return z;
    }

    @Override // mobi.sr.game.audio.music.action.SRMusicAction
    public void restart() {
        this.complete = false;
        Array<SRMusicAction> actions = this.actions;
        int n = actions.size;
        for (int i = 0; i < n; i++) {
            actions.get(i).restart();
        }
    }

    @Override // mobi.sr.game.audio.music.action.SRMusicAction, com.badlogic.gdx.utils.Pool.Poolable
    public void reset() {
        super.reset();
        this.actions.clear();
    }

    public void addAction(SRMusicAction action) {
        this.actions.add(action);
        SRMusic music = getMusic();
        if (music != null) {
            action.setMusic(music);
        }
    }

    public void addActions(SRMusicAction... actions) {
        this.actions.addAll(actions);
        SRMusic music = getMusic();
        if (music != null) {
            for (SRMusicAction action : actions) {
                action.setMusic(music);
            }
        }
    }

    @Override // mobi.sr.game.audio.music.action.SRMusicAction
    public void setMusic(SRMusic music) {
        Array<SRMusicAction> actions = this.actions;
        int n = actions.size;
        for (int i = 0; i < n; i++) {
            actions.get(i).setMusic(music);
        }
        super.setMusic(music);
    }

    public Array<SRMusicAction> getActions() {
        return this.actions;
    }
}

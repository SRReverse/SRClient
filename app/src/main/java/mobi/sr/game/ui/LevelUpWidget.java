package mobi.sr.game.ui;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.utils.IPlayable;
import mobi.sr.game.ui.utils.Playable;
import mobi.sr.logic.user.LevelUpAward;

/* JADX INFO: loaded from: classes3.dex */
public class LevelUpWidget extends Container implements Disposable, IPlayable {
    private LevelUpAwardWidget levelUpAwardWidget;
    private Playable playable;
    private LevelUpAnimationWidget levelUpAnimationWidget = LevelUpAnimationWidget.newInstance();

    private LevelUpWidget() {
        this.levelUpAnimationWidget.setFillParent(true);
        this.levelUpAnimationWidget.setVisible(false);
        addActor(this.levelUpAnimationWidget);
        this.levelUpAwardWidget = LevelUpAwardWidget.newInstance();
        this.levelUpAwardWidget.setFillParent(true);
        this.levelUpAwardWidget.setVisible(false);
        addActor(this.levelUpAwardWidget);
        setTouchable(Touchable.childrenOnly);
        this.playable = new Playable();
    }

    public static LevelUpWidget newInstance() {
        LevelUpWidget instance = new LevelUpWidget();
        return instance;
    }

    @Override // mobi.sr.game.ui.utils.IPlayable
    public void play(CompleteHandler handler, final Object... args) {
        this.playable.play(handler, args);
        this.levelUpAnimationWidget.play(new CompleteHandler() { // from class: mobi.sr.game.ui.LevelUpWidget.1
            @Override // mobi.sr.game.ui.base.CompleteHandler
            public void onComplete() {
                LevelUpAward award = (LevelUpAward) args[0];
                if (award == null || award.isEmpty()) {
                    LevelUpWidget.this.playable.notifyOnComplete();
                } else {
                    Statistics.levelUp(award.getLevel());
                    LevelUpWidget.this.levelUpAwardWidget.play(new CompleteHandler() { // from class: mobi.sr.game.ui.LevelUpWidget.1.1
                        @Override // mobi.sr.game.ui.base.CompleteHandler
                        public void onComplete() {
                            LevelUpWidget.this.playable.notifyOnComplete();
                        }
                    }, args);
                }
            }
        }, new Object[0]);
    }

    @Override // mobi.sr.game.ui.utils.IPlayable
    public boolean isPlaying() {
        return this.playable.isPlaying();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.levelUpAwardWidget.dispose();
    }
}

package mobi.sr.game.ui.race.animation;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.ScaleContainer;
import mobi.sr.logic.race.award.RaceAward;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class EngineAnimationContainer extends ScaleContainer<EngineAnimation> implements UIUtils.Playable {
    private CompleteHandler handler;
    private boolean isCanHide;
    private RaceAward raceAward;

    public EngineAnimationContainer(EngineAnimation widget) {
        super(widget);
        this.isCanHide = false;
        this.handler = null;
        addListeners();
    }

    private void addListeners() {
        addListener(new ClickListener() { // from class: mobi.sr.game.ui.race.animation.EngineAnimationContainer.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                if (EngineAnimationContainer.this.isCanHide) {
                    EngineAnimationContainer.this.hideAnimation();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.UIUtils.Playable
    public void play() {
        getWidget().play();
    }

    public RaceAward getRaceAward() {
        return this.raceAward;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideAnimation() {
        if (this.isCanHide) {
            this.isCanHide = false;
            clearActions();
            addAction(Actions.sequence(Actions.alpha(0.0f, 0.25f, Interpolation.exp5Out), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.race.animation.EngineAnimationContainer.2
                @Override // java.lang.Runnable
                public void run() {
                    if (EngineAnimationContainer.this.handler != null) {
                        EngineAnimationContainer.this.handler.onComplete();
                    }
                }
            })));
        }
    }

    public void showAnimation(RaceAward raceAward, final CompleteHandler handler) {
        this.handler = handler;
        this.raceAward = raceAward;
        setWidth(getParent().getWidth());
        setHeight(getParent().getHeight());
        float y = ((getParent().getHeight() - getHeight()) * 0.5f) + 50.0f;
        float height = getHeight();
        setAlpha(0.0f);
        setVisible(true);
        setPosition(0.0f, y);
        clearActions();
        addAction(Actions.sequence(Actions.alpha(1.0f, 0.35f, Interpolation.exp5In), UIUtils.PlayAction.newAction(), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.race.animation.EngineAnimationContainer.3
            @Override // java.lang.Runnable
            public void run() {
                EngineAnimationContainer.this.isCanHide = true;
            }
        }), Actions.delay(getWidget().getAnimationDuration()), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.race.animation.EngineAnimationContainer.4
            @Override // java.lang.Runnable
            public void run() {
                EngineAnimationContainer.this.isCanHide = false;
            }
        }), Actions.moveTo(0.0f, -height, 0.5f, Interpolation.swingIn), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.race.animation.EngineAnimationContainer.5
            @Override // java.lang.Runnable
            public void run() {
                if (handler != null) {
                    handler.onComplete();
                }
            }
        })));
    }
}

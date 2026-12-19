package mobi.sr.game.ui.base;

import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.world.WorldManager;

/* JADX INFO: loaded from: classes3.dex */
public class Container extends WidgetGroup implements IUpdatableWidget {
    private boolean needsUpdate = false;

    public void toCenter() {
        Group parent = getParent();
        if (parent != null) {
            setPosition((parent.getWidth() - getWidth()) * 0.5f, (parent.getHeight() - getHeight()) * 0.5f);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (this.needsUpdate) {
            this.needsUpdate = false;
            updateWidget();
        }
        try {
            super.act(delta);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void validateChildren() {
        UIUtils.validateChildren(this);
    }

    public float getAlpha() {
        return getColor().a;
    }

    public void setAlpha(float alpha) {
        getColor().a = alpha;
    }

    public void setTouchable(boolean touchable) {
        setTouchable(touchable ? Touchable.enabled : Touchable.disabled);
    }

    protected final void resetNeedsUpdate() {
        this.needsUpdate = false;
    }

    @Override // mobi.sr.game.ui.base.IUpdatableWidget
    public final void needsUpdate() {
        this.needsUpdate = true;
    }

    public void updateWidget() {
        this.needsUpdate = false;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    protected void setStage(Stage stage) {
        super.setStage(stage);
        if (stage != null) {
            onSubscribeReady();
        }
    }

    public void post(Object event) {
        if (getStage() != null && (getStage() instanceof SRStageBase)) {
            ((SRStageBase) getStage()).post(event);
        }
    }

    public void postAsync(Object event) {
        if (getStage() != null && (getStage() instanceof SRStageBase)) {
            ((SRStageBase) getStage()).postAsync(event);
        }
    }

    public void subscribe(Object listener) {
        if (getStage() != null && (getStage() instanceof SRStageBase)) {
            ((SRStageBase) getStage()).subscribe(listener);
        }
    }

    public void unsubscribe(Object listener) {
        if (getStage() != null && (getStage() instanceof SRStageBase)) {
            ((SRStageBase) getStage()).unsubscribe(listener);
        }
    }

    protected void onSubscribeReady() {
    }

    protected WorldManager getWorldManager() {
        return WorldManager.getInstance();
    }
}

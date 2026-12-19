package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class SRScrollPane extends ScrollPaneFix {
    private Array<EventListener> captures;
    private boolean enabled;
    private SRScrollPaneListener listener;
    private Array<EventListener> listeners;

    public interface SRScrollPaneListener {
        void scrolled(float f, float f2);
    }

    public SRScrollPane(Actor widget) {
        super(widget);
        this.enabled = true;
        this.captures = new Array<>();
        this.listeners = new Array<>();
        init();
    }

    private void init() {
        TextureAtlas atlasBase = SRGame.getInstance().getAtlasBase();
        ScrollPane.ScrollPaneStyle style = new ScrollPane.ScrollPaneStyle();
        style.vScrollKnob = new TextureRegionDrawable(atlasBase.findRegion("knob"));
        style.hScrollKnob = new TextureRegionDrawable(atlasBase.findRegion("knob"));
        setStyle(style);
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            if (this.enabled) {
                for (int i = 0; i < this.captures.size; i++) {
                    addCaptureListener(this.captures.get(i));
                }
                for (int i2 = 0; i2 < this.listeners.size; i2++) {
                    addListener(this.listeners.get(i2));
                }
                return;
            }
            this.captures = new Array<>(getCaptureListeners());
            this.listeners = new Array<>(getListeners());
            clearListeners();
        }
    }

    public void setSRScrollPaneListener(SRScrollPaneListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
    protected void scrollX(float pixelsX) {
        super.scrollX(pixelsX);
        if (this.listener != null) {
            this.listener.scrolled(getScrollPercentX(), getScrollPercentY());
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
    protected void scrollY(float pixelsY) {
        super.scrollY(pixelsY);
        if (this.listener != null) {
            this.listener.scrolled(getScrollPercentX(), getScrollPercentY());
        }
    }
}

package mobi.sr.game.ui.base;

import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/* JADX INFO: loaded from: classes3.dex */
public class AdaptiveLabelBg extends Container {
    private AdaptiveLabel label;
    private Image background = new Image();

    protected AdaptiveLabelBg(String text, AdaptiveLabel.AdaptiveLabelStyle style, Drawable background) {
        this.background.setDrawable(background);
        this.background.setFillParent(true);
        addActor(this.background);
        this.label = AdaptiveLabel.newInstance(text, style);
        this.label.setAlignment(1);
        this.label.setFillParent(true);
        addActor(this.label);
    }

    public static AdaptiveLabelBg newInstance(String text, AdaptiveLabel.AdaptiveLabelStyle style, Drawable background) {
        AdaptiveLabelBg instance = new AdaptiveLabelBg(text, style, background);
        return instance;
    }

    public Image getBackground() {
        return this.background;
    }

    public AdaptiveLabel getLabel() {
        return this.label;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return Math.max(this.background.getPrefWidth(), this.label.getPrefWidth());
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return Math.max(this.background.getPrefHeight(), this.label.getPrefHeight());
    }
}

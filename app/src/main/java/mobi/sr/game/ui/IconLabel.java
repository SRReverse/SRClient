package mobi.sr.game.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class IconLabel extends Container {
    private Cell<Image> cellIcon;
    private Cell<AdaptiveLabel> cellLabel;
    private AdaptiveLabel label;
    private Table root;
    private IconLabelStyle style;
    private Image icon = new Image();

    public static class IconLabelStyle extends AdaptiveLabel.AdaptiveLabelStyle {
        public Drawable icon;
        public float iconSize;
    }

    private IconLabel(IconLabelStyle style) {
        this.icon.setDrawable(style.icon);
        this.label = AdaptiveLabel.newInstance(style);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.root.add(this.icon).size(style.iconSize);
        this.root.add(this.label).padLeft(8.0f);
    }

    public static IconLabel newInstance(IconLabelStyle style) {
        IconLabel instance = new IconLabel(style);
        return instance;
    }

    public Cell<Image> getCellIcon() {
        return this.cellIcon;
    }

    public Cell<AdaptiveLabel> getCellLabel() {
        return this.cellLabel;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }

    public void setValue(int value) {
        this.label.setValue(value);
    }

    public void setValue(long value) {
        this.label.setValue(value);
    }

    public void setValueFormat(int value) {
        this.label.setValueFormat(value);
    }

    public void setValue(char value) {
        this.label.setValue(value);
    }

    public void setEmptyText() {
        this.label.setEmptyText();
    }

    public void setText(CharSequence newText) {
        this.label.setText(newText);
    }

    public void setFormatText(String format, Object... args) {
        this.label.setFormatText(format, args);
    }

    public IconLabelStyle getStyle() {
        return this.style;
    }

    public void setStyle(IconLabelStyle style) {
        this.style = style;
        this.icon.setDrawable(style.icon);
        this.cellIcon.size(style.iconSize);
        this.label.setStyle(style);
    }
}

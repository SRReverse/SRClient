package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Scaling;
import java.util.List;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class PaintColorSection extends Container {
    private PriceWidget colorPrice;
    private ColorList list;
    private ColorSectionListener listener;
    private Table table;
    private Image background = new Image();

    public interface ColorSectionListener {
        void colorClicked(BaseColor baseColor);
    }

    protected PaintColorSection(TextureAtlas atlas) {
        this.background.setScaling(Scaling.stretch);
        this.background.setFillParent(true);
        this.background.setRegion(atlas.findRegion("paint_color_panel_bg"));
        addActor(this.background);
        this.colorPrice = PriceWidget.newInstance(atlas);
        this.colorPrice.setCheckMoney(true);
        this.table = new Table();
        this.table.setFillParent(true);
        this.list = ColorList.newInstance(atlas);
        this.table.add(this.colorPrice).growX().pad(32.0f).row();
        this.table.add(this.list).padBottom(16.0f).grow().row();
        addActor(this.table);
        addListeners();
    }

    public static PaintColorSection newInstance(TextureAtlas atlas) {
        PaintColorSection instance = new PaintColorSection(atlas);
        return instance;
    }

    private void addListeners() {
        this.list.setListener(new ColorList.ColorListListener() { // from class: mobi.sr.game.ui.paint.PaintColorSection.1
            @Override // mobi.sr.game.ui.paint.ColorList.ColorListListener
            public void colorClicked(ColorItem sender) {
                if (PaintColorSection.this.listener != null) {
                    PaintColorSection.this.listener.colorClicked(sender != null ? sender.getBaseColor() : null);
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.background.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 0.0f;
    }

    public void setColorSelected(BaseColor baseColor) {
        this.list.setColorSelected(baseColor);
    }

    public void setColorPrice(Money price) {
        this.colorPrice.setPrice(price);
    }

    public BaseColor getColorSelected() {
        if (this.list.getChecked() != null) {
            return this.list.getChecked().getBaseColor();
        }
        return null;
    }

    public void setColors(List<BaseColor> colors) {
        this.list.setColors(colors, false);
    }

    public void setColorsWithEmpty(List<BaseColor> colors) {
        this.list.setColors(colors, true);
    }

    public void setListener(ColorSectionListener listener) {
        this.listener = listener;
    }
}

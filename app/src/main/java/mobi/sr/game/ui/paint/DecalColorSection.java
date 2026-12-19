package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Scaling;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.base.BaseColor;

/* JADX INFO: loaded from: classes3.dex */
public class DecalColorSection extends Container {
    private Image background;
    private AdaptiveLabel labelMessage;
    private ColorList list;
    private ColorSectionListener listener;
    private Table table;

    public interface ColorSectionListener {
        void colorClicked(BaseColor baseColor);
    }

    protected DecalColorSection(TextureAtlas atlas) {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.background = new Image();
        this.background.setScaling(Scaling.stretch);
        this.background.setFillParent(true);
        this.background.setPatch(atlas.createPatch("decal_color_panel_bg"));
        addActor(this.background);
        this.table = new Table();
        this.table.setFillParent(true);
        this.list = ColorList.newInstance(atlas);
        this.table.add(this.list).pad(16.0f).grow().row();
        addActor(this.table);
        AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMessage.font = fontTahoma;
        styleMessage.fontSize = 28.0f;
        styleMessage.fontColor = new Color(-20249857);
        this.labelMessage = AdaptiveLabel.newInstance(styleMessage);
        this.labelMessage.setWrap(true);
        this.labelMessage.setAlignment(1);
        this.labelMessage.setFillParent(true);
        this.labelMessage.setVisible(false);
        addActor(this.labelMessage);
        addListeners();
    }

    public static DecalColorSection newInstance(TextureAtlas atlas) {
        DecalColorSection instance = new DecalColorSection(atlas);
        return instance;
    }

    private void addListeners() {
        this.list.setListener(new ColorList.ColorListListener() { // from class: mobi.sr.game.ui.paint.DecalColorSection.1
            @Override // mobi.sr.game.ui.paint.ColorList.ColorListListener
            public void colorClicked(ColorItem sender) {
                if (DecalColorSection.this.listener != null) {
                    DecalColorSection.this.listener.colorClicked(sender != null ? sender.getBaseColor() : null);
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

    public BaseColor getColorSelected() {
        if (this.list.getChecked() != null) {
            return this.list.getChecked().getBaseColor();
        }
        return null;
    }

    public void setColors(List<BaseColor> colors) {
        this.list.setColors(colors, false);
    }

    public void setListener(ColorSectionListener listener) {
        this.listener = listener;
    }

    private void hideAll() {
        this.table.setVisible(false);
        this.labelMessage.setVisible(false);
    }

    public void showColors(List<BaseColor> colors) {
        hideAll();
        this.table.setVisible(true);
        this.list.setColors(colors, false);
    }

    public void showMessage(String message) {
        hideAll();
        this.labelMessage.setVisible(true);
        this.labelMessage.setText(message);
    }
}

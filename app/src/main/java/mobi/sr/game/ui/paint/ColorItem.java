package mobi.sr.game.ui.paint;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.AbstractButton;
import mobi.sr.game.ui.IAbstractButton;
import mobi.sr.game.ui.IAbstractGroupButton;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.base.BaseColor;

/* JADX INFO: loaded from: classes3.dex */
public class ColorItem extends Container implements IAbstractButton {
    private ColorItemBase base;
    private BaseColor baseColor;
    private AbstractButton checker;
    private final Color color;
    private Image light;
    private Image shadow;
    private Sound soundClick = SRGame.getInstance().getSound(SRSounds.PAINT);
    private ShaderProgram shaderCar = SRGame.getInstance().getShaderCar();
    private Image empty = new Image();

    protected ColorItem(TextureAtlas atlas) {
        this.empty.setScaling(Scaling.stretch);
        this.empty.setFillParent(true);
        this.empty.setRegion(atlas.findRegion("color_item_empty"));
        addActor(this.empty);
        this.base = ColorItemBase.newInstance(atlas);
        this.base.setScaling(Scaling.stretch);
        this.base.setFillParent(true);
        this.base.setVisible(false);
        addActor(this.base);
        this.shadow = new Image();
        this.shadow.setScaling(Scaling.stretch);
        this.shadow.setRegion(atlas.findRegion("color_item_shadow"));
        this.shadow.setFillParent(true);
        addActor(this.shadow);
        this.light = new Image();
        this.light.setScaling(Scaling.stretch);
        this.light.setRegion(atlas.findRegion("color_item_light"));
        this.light.setFillParent(true);
        addActor(this.light);
        this.color = new Color();
        this.color.set(Color.BLACK);
        this.baseColor = null;
        this.checker = new AbstractButton();
        addListener(new ClickListener() { // from class: mobi.sr.game.ui.paint.ColorItem.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                if (!ColorItem.this.isChecked()) {
                    if (ColorItem.this.soundClick != null) {
                        ColorItem.this.soundClick.play();
                    }
                    ColorItem.this.setChecked(true);
                }
            }
        });
        this.checker.setListener(new UIUtils.ChangeListener<IAbstractButton>() { // from class: mobi.sr.game.ui.paint.ColorItem.2
            @Override // mobi.sr.game.ui.UIUtils.ChangeListener
            public void onChanged(IAbstractButton sender) {
            }
        });
    }

    public static ColorItem newInstance(TextureAtlas atlas, BaseColor color) {
        ColorItem instance = new ColorItem(atlas);
        instance.setBaseColor(color);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.empty.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.empty.getPrefHeight();
    }

    public void setBaseColor(BaseColor baseColor) {
        this.baseColor = baseColor;
        this.empty.setVisible(baseColor == null);
        this.base.setVisible(baseColor != null);
        this.base.setBaseColor(baseColor);
    }

    public BaseColor getBaseColor() {
        return this.baseColor;
    }

    public boolean isEmpty() {
        return this.baseColor == null;
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public void setChecked(boolean checked) {
        setChecked(checked, true);
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public void setChecked(boolean checked, boolean notify) {
        this.checker.setChecked(checked, notify);
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public boolean isChecked() {
        return this.checker.isChecked();
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public void setGroup(IAbstractGroupButton<?> group) {
        this.checker.setGroup(group);
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public IAbstractGroupButton<?> getGroup() {
        return this.checker.getGroup();
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public void setListener(UIUtils.ChangeListener<IAbstractButton> listener) {
        this.checker.setListener(listener);
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public UIUtils.ChangeListener<IAbstractButton> getListener() {
        return this.checker.getListener();
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public int getBId() {
        return this.checker.getBId();
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public void setBId(int bId) {
        this.checker.setBId(bId);
    }

    @Override // mobi.sr.game.ui.IAbstractButton
    public boolean buttonEquals(IAbstractButton obj) {
        return this.checker.buttonEquals(obj);
    }
}

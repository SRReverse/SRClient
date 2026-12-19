package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Scaling;
import java.util.List;
import mobi.sr.game.ui.AbstractGroupButton;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.car.base.BaseColor;

/* JADX INFO: loaded from: classes3.dex */
public class ColorList extends Container {
    private final TextureAtlas atlas;
    private AbstractGroupButton<ColorItem> group;
    private ColorItem itemLast;
    private ColorItem itemSelected;
    private Array<ColorItem> items;
    private ColorListListener listener;
    private SRScrollPane pane;
    private Image selection;
    private Table table = new Table();

    public interface ColorListListener {
        void colorClicked(ColorItem colorItem);
    }

    private ColorList(TextureAtlas atlas) {
        this.atlas = atlas;
        Table cap = new Table() { // from class: mobi.sr.game.ui.paint.ColorList.1
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                ColorList.this.table.setCullingArea(cullingArea);
            }
        };
        cap.padTop(12.0f).padBottom(12.0f);
        cap.add(this.table).expand().top();
        this.pane = new SRScrollPane(cap);
        this.pane.setFillParent(true);
        addActor(this.pane);
        this.items = new Array<>();
        this.group = new AbstractGroupButton<>(true);
        this.group.setListener(new UIUtils.ChangeListener<ColorItem>() { // from class: mobi.sr.game.ui.paint.ColorList.2
            @Override // mobi.sr.game.ui.UIUtils.ChangeListener
            public void onChanged(ColorItem sender) {
                ColorList.this.itemLast = ColorList.this.itemSelected;
                ColorList.this.itemSelected = sender;
                if (ColorList.this.itemLast != null) {
                    ColorList.this.selection.setVisible(true);
                    ColorList.this.selection.addAction(Actions.sequence(Actions.moveBy((-ColorList.this.itemLast.getX()) + sender.getX(), (-ColorList.this.itemLast.getY()) + sender.getY(), 0.15f, Interpolation.exp10)));
                } else {
                    ColorList.this.selection.setVisible(true);
                    ColorList.this.selection.setPosition(sender.getX(1), sender.getY(1), 1);
                }
                if (ColorList.this.listener != null) {
                    ColorList.this.listener.colorClicked(sender);
                }
            }
        });
        this.selection = new Image();
        this.selection.setScaling(Scaling.stretch);
        this.selection.setRegion(atlas.findRegion("color_item_selected"));
        this.selection.setVisible(false);
        this.selection.pack();
        this.table.addActor(this.selection);
    }

    public static ColorList newInstance(TextureAtlas atlas) {
        ColorList instance = new ColorList(atlas);
        return instance;
    }

    public void setColors(List<BaseColor> colors, boolean withEmpty) {
        this.table.clear();
        this.items.clear();
        this.group.clear();
        this.itemLast = null;
        this.itemSelected = null;
        if (colors != null) {
            int offset = 0;
            if (withEmpty) {
                ColorItem item = ColorItem.newInstance(this.atlas, null);
                this.items.add(item);
                this.group.addButton(item);
                this.selection.setSize(item.getPrefWidth(), item.getPrefHeight());
                this.table.add(item);
                offset = 1;
            }
            int size = colors.size();
            for (int i = 0; i < size; i++) {
                ColorItem item2 = ColorItem.newInstance(this.atlas, colors.get(i));
                this.items.add(item2);
                this.group.addButton(item2);
                Cell<?> cell = this.table.add(item2);
                if (((i + offset) + 1) % 3 == 0) {
                    cell.row();
                }
            }
            this.selection.setVisible(false);
            this.table.addActor(this.selection);
        }
    }

    public void addButton(ColorItem button) {
        this.group.addButton(button);
    }

    public void removeButton(ColorItem button) {
        this.group.removeButton(button);
    }

    public ColorItem getChecked() {
        return (ColorItem) this.group.getChecked();
    }

    public void setChecked(ColorItem button) {
        this.group.setChecked(button);
    }

    public void setChecked(ColorItem button, boolean notify) {
        this.group.setChecked(button, notify);
    }

    public void setListener(ColorListListener listener) {
        this.listener = listener;
    }

    public ColorItem getLastColorItem() {
        return this.itemLast;
    }

    public void setColorSelected(BaseColor baseColor) {
        if (getChecked() == null || getChecked().getBaseColor().getBaseId() != baseColor.getBaseId()) {
            for (int i = 0; i < this.items.size; i++) {
                ColorItem colorItem = this.items.get(i);
                if (colorItem.getBaseColor().getBaseId() == baseColor.getBaseId() && !colorItem.isChecked()) {
                    this.itemLast = getChecked();
                    colorItem.setChecked(true, false);
                    this.itemSelected = getChecked();
                    this.selection.setVisible(true);
                    this.selection.setPosition(this.itemSelected.getX(), this.itemSelected.getY());
                    return;
                }
            }
        }
    }
}

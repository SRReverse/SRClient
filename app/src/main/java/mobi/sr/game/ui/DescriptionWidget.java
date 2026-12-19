package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;

/* JADX INFO: loaded from: classes3.dex */
public class DescriptionWidget extends BackgroundTable {
    private Cell<AdaptiveLabel> cellDesc;
    private Cell<AdaptiveLabel> cellTitle;
    private AdaptiveLabel desc;
    private Table table;
    private AdaptiveLabel title;

    protected DescriptionWidget() {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        Table root = getRoot();
        root.top();
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = fontTahoma;
        styleTitle.fontColor = new Color(-2918657);
        styleTitle.fontSize = 42.0f;
        this.title = AdaptiveLabel.newInstance("", styleTitle);
        this.title.setAlignment(8);
        this.cellTitle = root.add(this.title);
        this.cellTitle.growX().padTop(0.0f).padBottom(5.0f).row();
        AdaptiveLabel.AdaptiveLabelStyle styleDesc = new AdaptiveLabel.AdaptiveLabelStyle();
        styleDesc.font = fontTahoma;
        styleDesc.fontColor = Color.WHITE;
        styleDesc.fontSize = 32.0f;
        this.desc = AdaptiveLabel.newInstance("", styleDesc);
        this.desc.setAlignment(8);
        this.cellDesc = root.add(this.desc);
        this.cellDesc.growX().padTop(0.0f).padBottom(30.0f).row();
        this.table = new Table();
        root.add(this.table).grow();
        this.table.top();
    }

    public static DescriptionWidget newInstance() {
        DescriptionWidget instance = new DescriptionWidget();
        return instance;
    }

    public Cell<AdaptiveLabel> getCellDesc() {
        return this.cellDesc;
    }

    public Cell<AdaptiveLabel> getCellTitle() {
        return this.cellTitle;
    }

    public boolean isVisibleTitle() {
        return this.cellTitle.getActor() == this.title;
    }

    public void setVisibleTitle(boolean visible) {
        this.cellTitle.setActor(visible ? this.title : null);
    }

    public AdaptiveLabel getTitleLabel() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title.setText(title);
    }

    public boolean isVisibleDesc() {
        return this.cellDesc.getActor() == this.desc;
    }

    public void setVisibleDesc(boolean visible) {
        this.cellDesc.setActor(visible ? this.desc : null);
    }

    public AdaptiveLabel getDescLabel() {
        return this.desc;
    }

    public void setDesc(String desc) {
        this.desc.setText(desc);
    }

    public Table getTable() {
        return this.table;
    }
}

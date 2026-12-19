package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.top.TopItem;

/* JADX INFO: loaded from: classes3.dex */
public class TopList extends Container implements Disposable {
    private SRScrollPane pane;
    private Table table;
    private Array<Disposable> widgets;
    private TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
    private ListFrameBg frame = ListFrameBg.newInstance();

    private TopList() {
        this.frame.setFillParent(true);
        addActor(this.frame);
        this.table = new Table();
        Table t = new Table() { // from class: mobi.sr.game.ui.TopList.1
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                TopList.this.table.setCullingArea(cullingArea);
            }
        };
        t.add(this.table).expand().fillX().top().row();
        this.pane = new SRScrollPane(t);
        addActor(this.pane);
        this.widgets = new Array<>();
    }

    public static TopList newInstance() {
        TopList instance = new TopList();
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.pane.setPosition(6.0f, 12.0f);
        this.pane.setSize(width - 12.0f, height - 24.0f);
    }

    public void setTop(List<TopItem> list, boolean isVisibleRating, boolean isVisibleTime) {
        clearList();
        if (list != null && list.size() > 0) {
            int size = list.size();
            for (int i = 0; i < size; i++) {
                TopItem topItem = list.get(i);
                TopWidget widget = TopWidget.newInstance();
                widget.setTopItem(topItem);
                widget.setVisibleRating(isVisibleRating);
                widget.setVisibleTime(isVisibleTime);
                this.widgets.add(widget);
                if (topItem.getId() == SRGame.getInstance().getUser().getId() && i > 0 && topItem.getPlace() - list.get(i - 1).getPlace() > 1) {
                    Image line = new Image();
                    line.setRegion(this.atlasCommon.findRegion("top_devider"));
                    this.table.add(line).padTop(6.0f).padBottom(6.0f).growX().row();
                }
                this.table.add(widget).padTop(6.0f).padBottom(6.0f).growX().row();
            }
        }
    }

    private void clearAll() {
        this.table.clear();
        for (Disposable widget : this.widgets) {
            widget.dispose();
        }
        this.widgets.clear();
        this.table.validate();
        this.pane.validate();
    }

    public void clearList() {
        clearAll();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        clearAll();
    }
}

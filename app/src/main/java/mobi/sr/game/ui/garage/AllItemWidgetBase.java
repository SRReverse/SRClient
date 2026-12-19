package mobi.sr.game.ui.garage;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.IUpdatableWidget;

/* JADX INFO: loaded from: classes3.dex */
public class AllItemWidgetBase extends Button implements IUpdatableWidget {
    private boolean needsUpdate;

    protected AllItemWidgetBase() {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        NinePatchDrawable up = new NinePatchDrawable(atlasGarage.createPatch("all_sale_item_widget_up"));
        up.setLeftWidth(0.0f);
        up.setRightWidth(0.0f);
        up.setTopHeight(0.0f);
        up.setBottomHeight(0.0f);
        NinePatchDrawable checked = new NinePatchDrawable(atlasGarage.createPatch("all_sale_item_widget_checked"));
        checked.setLeftWidth(0.0f);
        checked.setRightWidth(0.0f);
        checked.setTopHeight(0.0f);
        checked.setBottomHeight(0.0f);
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = up;
        style.checked = checked;
        setStyle(style);
        pad(8.0f);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (this.needsUpdate) {
            this.needsUpdate = false;
            updateWidget();
        }
        super.act(delta);
    }

    @Override // mobi.sr.game.ui.base.IUpdatableWidget
    public void needsUpdate() {
        this.needsUpdate = true;
    }

    @Override // mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        this.needsUpdate = false;
    }
}

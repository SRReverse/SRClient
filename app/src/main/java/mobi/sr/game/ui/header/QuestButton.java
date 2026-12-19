package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class QuestButton extends HeaderButton {
    private Image attention;

    private QuestButton(TextureAtlas atlas, Button.ButtonStyle style) {
        super(style);
        Image icon = new Image(atlas.findRegion("icon_quest_active"));
        addActor(icon);
        icon.setFillParent(true);
        this.attention = new Image(atlas.findRegion("attention"));
        addActor(this.attention);
        this.attention.setVisible(false);
        showCorner(false);
    }

    public static QuestButton newInstance(TextureAtlas atlas) {
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("header_left_panel_button_active"));
        style.down = new TextureRegionDrawable(atlas.findRegion("header_left_panel_button_down"));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("header_left_panel_button_active"));
        QuestButton instance = new QuestButton(atlas, style);
        return instance;
    }

    public void showAttention(boolean visible) {
        this.attention.setVisible(visible);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.attention.setPosition(getWidth() - this.attention.getWidth(), getHeight() - this.attention.getHeight());
    }
}

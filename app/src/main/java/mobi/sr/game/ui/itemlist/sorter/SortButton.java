package mobi.sr.game.ui.itemlist.sorter;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;

/* JADX INFO: loaded from: classes3.dex */
public class SortButton extends SRButton {
    private int id;
    private AdaptiveLabel label;
    private Cell<AdaptiveLabel> labelCell;
    private final SortButtonListener listener;

    public interface SortButtonListener {
        void checked(SortButton sortButton);
    }

    protected SortButton(String text, SortButtonListener listener) {
        this(text, 0, listener);
    }

    protected SortButton(String text, int id, SortButtonListener listener) {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new NinePatchDrawable(atlasGarage.createPatch("item_list_sort_up"));
        style.checked = new NinePatchDrawable(atlasGarage.createPatch("item_list_sort_checked"));
        setStyle(style);
        this.listener = listener;
        AdaptiveLabel.AdaptiveLabelStyle labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        labelStyle.font = fontTahoma;
        labelStyle.fontColor = Color.WHITE;
        labelStyle.fontSize = 32.0f;
        this.label = AdaptiveLabel.newInstance(text, labelStyle);
        this.label.setAlignment(1);
        this.labelCell = add(this.label).pad(8.0f);
        addListener(new ChangeListener() { // from class: mobi.sr.game.ui.itemlist.sorter.SortButton.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
            public void changed(ChangeListener.ChangeEvent event, Actor actor) {
                if (SortButton.this.isChecked() && SortButton.this.listener != null) {
                    SortButton.this.listener.checked(SortButton.this);
                }
            }
        });
        this.id = id;
    }

    protected SortButton(String text, int id, SortButtonListener listener, Drawable up, Drawable checked) {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = up;
        style.checked = checked;
        setStyle(style);
        this.listener = listener;
        AdaptiveLabel.AdaptiveLabelStyle labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        labelStyle.font = fontTahoma;
        labelStyle.fontColor = Color.WHITE;
        labelStyle.fontSize = 32.0f;
        this.label = AdaptiveLabel.newInstance(text, labelStyle);
        this.label.setAlignment(1);
        this.labelCell = add(this.label).pad(8.0f);
        addListener(new ChangeListener() { // from class: mobi.sr.game.ui.itemlist.sorter.SortButton.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
            public void changed(ChangeListener.ChangeEvent event, Actor actor) {
                if (SortButton.this.isChecked() && SortButton.this.listener != null) {
                    SortButton.this.listener.checked(SortButton.this);
                }
            }
        });
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public AdaptiveLabel getLabel() {
        return this.label;
    }

    public Cell<AdaptiveLabel> getLabelCell() {
        return this.labelCell;
    }

    public SortButtonListener getListener() {
        return this.listener;
    }

    public static SortButton newInstance(String text, int id, SortButtonListener listener) {
        SortButton instance = new SortButton(text, id, listener);
        return instance;
    }

    public static SortButton newInstance(String text, SortButtonListener listener) {
        return newInstance(text, 0, listener);
    }
}

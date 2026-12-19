package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.ImageButton;
import mobi.sr.game.utils.observer.IObserver;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class PaintItem extends Table {
    private ImageButton applyButton;
    private ImageButton deleteButton;
    private PaintItemListener listener;
    private AdaptiveLabel name;
    private long paintId;
    private String paintName;
    private ImageButton renameButton;
    private ImageButton shareButton;
    private boolean shared;

    public interface PaintItemListener {
        void deletePaint(long j);

        void paintClicked(long j);

        void renameClicked(long j, String str);

        void sharePaint(long j, boolean z);
    }

    protected PaintItem(mobi.sr.logic.car.paint.PaintItem paintItem) {
        this.shared = false;
        this.paintId = paintItem.getId();
        this.shared = paintItem.isShared();
        TextureAtlas atlas = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Paint.pack");
        DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = font;
        style.fontColor = paintItem.getId() < 0 ? Color.GREEN : Color.WHITE;
        style.fontSize = 24.0f;
        String labelName = paintItem.getName();
        this.paintName = paintItem.getName();
        if (paintItem.getName() == null || paintItem.getName().isEmpty()) {
            this.paintName = SRGame.getInstance().getString("L_EMPTY_PAINT_NAME", new Object[0]) + paintItem.getId();
            labelName = SRGame.getInstance().getString("L_EMPTY_PAINT_NAME", new Object[0]) + paintItem.getId();
        } else if (paintItem.getId() < 0) {
            this.paintName = SRGame.getInstance().getString("L_DEFAULT_PAINT_NAME", new Object[0]);
            labelName = SRGame.getInstance().getString("L_DEFAULT_PAINT_NAME", new Object[0]);
        }
        this.name = AdaptiveLabel.newInstance(paintItem.isShared() ? SRGame.getInstance().getString("L_SHARED_PAINT_ID", new Object[0]) + paintItem.getId() + StringUtils.LF + labelName : labelName, style);
        this.name.setWrap(true);
        ImageButton.ImageButtonStyle paintStyle = new ImageButton.ImageButtonStyle();
        paintStyle.up = new TextureRegionDrawable(atlas.findRegion("button_paint_up"));
        paintStyle.down = new TextureRegionDrawable(atlas.findRegion("button_paint_down"));
        paintStyle.disabled = new TextureRegionDrawable(atlas.findRegion("button_paint_disabled"));
        this.applyButton = new ImageButton(paintStyle);
        ImageButton.ImageButtonStyle renameStyle = new ImageButton.ImageButtonStyle();
        renameStyle.up = new TextureRegionDrawable(atlas.findRegion("button_rename_up"));
        renameStyle.down = new TextureRegionDrawable(atlas.findRegion("button_rename_down"));
        renameStyle.disabled = new TextureRegionDrawable(atlas.findRegion("button_rename_disabled"));
        this.renameButton = new ImageButton(renameStyle);
        if (paintItem.getId() < 0) {
            this.renameButton.setDisabled(true);
            this.renameButton.setVisible(false);
        }
        ImageButton.ImageButtonStyle deleteStyle = new ImageButton.ImageButtonStyle();
        deleteStyle.up = new TextureRegionDrawable(atlas.findRegion("button_delete_up"));
        deleteStyle.down = new TextureRegionDrawable(atlas.findRegion("button_delete_down"));
        deleteStyle.disabled = new TextureRegionDrawable(atlas.findRegion("button_delete_disabled"));
        this.deleteButton = new ImageButton(deleteStyle);
        if (paintItem.getId() < 0) {
            this.deleteButton.setDisabled(true);
        }
        ImageButton.ImageButtonStyle shareStyle = new ImageButton.ImageButtonStyle();
        shareStyle.up = new TextureRegionDrawable(atlas.findRegion("button_share_up"));
        shareStyle.down = new TextureRegionDrawable(atlas.findRegion("button_share_down"));
        shareStyle.disabled = new TextureRegionDrawable(atlas.findRegion("button_share_disabled"));
        ImageButton.ImageButtonStyle unshareStyle = new ImageButton.ImageButtonStyle();
        unshareStyle.up = new TextureRegionDrawable(atlas.findRegion("button_unshare_up"));
        unshareStyle.down = new TextureRegionDrawable(atlas.findRegion("button_unshare_down"));
        unshareStyle.disabled = new TextureRegionDrawable(atlas.findRegion("button_unshare_disabled"));
        this.shareButton = new ImageButton(paintItem.isShared() ? unshareStyle : shareStyle);
        if (paintItem.getId() < 0 || paintItem.getPaint().isBuyed()) {
            this.shareButton.setDisabled(true);
            this.shareButton.setVisible(false);
        }
        add(this.name).growX().colspan(5).padBottom(5.0f).row();
        add(this.applyButton).top();
        add(this.renameButton).padLeft(10.0f).top();
        add(this.shareButton).padLeft(10.0f).top();
        add().growX();
        add(this.deleteButton).padLeft(10.0f).top().row();
        Image divider = new Image(atlas.findRegion("list_divider"));
        add(divider).growX().colspan(5);
        addListeners();
        pack();
    }

    private void addListeners() {
        this.applyButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.PaintItem.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (PaintItem.this.listener != null && event == 1) {
                    PaintItem.this.listener.paintClicked(PaintItem.this.paintId);
                }
            }
        });
        this.renameButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.PaintItem.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (PaintItem.this.listener != null && event == 1) {
                    PaintItem.this.listener.renameClicked(PaintItem.this.paintId, PaintItem.this.paintName);
                }
            }
        });
        this.deleteButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.PaintItem.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (PaintItem.this.listener != null && event == 1) {
                    PaintItem.this.listener.deletePaint(PaintItem.this.paintId);
                }
            }
        });
        this.shareButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.PaintItem.4
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (PaintItem.this.listener != null && event == 1) {
                    PaintItem.this.listener.sharePaint(PaintItem.this.paintId, PaintItem.this.shared);
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 350.0f;
    }

    public void setListener(PaintItemListener listener) {
        this.listener = listener;
    }
}

package mobi.sr.game.ui.race;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.menu.ProfileMenu;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class TransmissionSelector extends Table {
    private Image bg;
    private Listener listener;
    private ProfileMenu.SwitchOption transmissionSelector;

    /* JADX INFO: loaded from: classes3.dex */
    public interface Listener extends ProfileMenu.SwitchOption.SwitchOptionListener {
    }

    public TransmissionSelector() {
        TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
        this.bg = new Image(atlas.findRegion("shading"));
        addActor(this.bg);
        this.transmissionSelector = ProfileMenu.SwitchOption.newInstance(SRGame.getInstance().getString("L_IS_MANUAL_TRANMISSION", new Object[0]));
        add(this.transmissionSelector).pad(20.0f);
        this.transmissionSelector.setListener(new ProfileMenu.SwitchOption.SwitchOptionListener() { // from class: mobi.sr.game.ui.race.TransmissionSelector.1
            @Override // mobi.sr.game.ui.menu.ProfileMenu.SwitchOption.SwitchOptionListener
            public void changed(ProfileMenu.SwitchOption sender) {
                if (TransmissionSelector.this.listener != null) {
                    TransmissionSelector.this.listener.changed(sender);
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.bg.setPosition((-getPrefWidth()) * 0.5f, (-getPrefHeight()) * 0.5f);
        this.bg.setWidth(getPrefWidth());
        this.bg.setHeight(getPrefHeight());
    }

    public void show() {
        clearActions();
        addAction(Actions.alpha(1.0f));
        setVisible(true);
    }

    public void hide() {
        clearActions();
        addAction(Actions.sequence(Actions.alpha(0.0f, 0.2f), Actions.hide()));
    }

    public void setSwitched(boolean switched) {
        this.transmissionSelector.setSwitched(switched);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }
}

package mobi.sr.game.stages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.lifecycle.ScreenBase;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveTextField;

/* JADX INFO: loaded from: classes3.dex */
public class DebugStage extends SRStageBase {
    private Table root;

    public DebugStage(ScreenBase parent) {
        super(parent);
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
        styleLabel.font = font;
        styleLabel.fontColor = Color.WHITE;
        styleLabel.fontSize = 256.0f;
        AdaptiveLabel label = AdaptiveLabel.newInstance("TEST test! 123456", styleLabel);
        AdaptiveTextField.AdaptiveTextFieldStyle styleTextField = new AdaptiveTextField.AdaptiveTextFieldStyle();
        styleTextField.font = font;
        styleTextField.fontColor = Color.WHITE;
        styleTextField.fontSize = 256.0f;
        styleTextField.selection = new TextureRegionDrawable(atlas.findRegion("chat_selection"));
        styleTextField.cursor = new TextureRegionDrawable(atlas.findRegion("chat_cursor"));
        AdaptiveTextField textField = new AdaptiveTextField("TEST test! 123456", styleTextField);
        this.root.add(label).growX().row();
        this.root.add(textField).growX().row();
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostError(Exception ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostError(GameException ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(Exception ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(GameException ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.net.IGdxConnectionListener
    public void onConnected() {
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.net.IGdxConnectionListener
    public void onReceive(Pack pack) {
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.net.IGdxConnectionListener
    public void onDisconnected() {
    }
}

package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.StringBuilder;
import mobi.square.common.exception.GameException;
import mobi.square.lifecycle.ScreenBase;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRScrollPane;

/* JADX INFO: loaded from: classes3.dex */
public class DeadStage extends SRStageBase {
    private Exception exception;
    private AdaptiveLabel labelExit;
    private AdaptiveLabel labelText;
    private AdaptiveLabel labelTitle;
    private SRScrollPane pane;
    private Table root;

    public DeadStage(ScreenBase parent, Exception exception) {
        super(parent);
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.exception = exception;
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = fontTahoma;
        styleTitle.fontSize = 48.0f;
        styleTitle.fontColor = Color.RED;
        this.labelTitle = AdaptiveLabel.newInstance("Unhandled exception!", styleTitle);
        this.labelTitle.setAlignment(1);
        AdaptiveLabel.AdaptiveLabelStyle styleText = new AdaptiveLabel.AdaptiveLabelStyle();
        styleText.font = fontTahoma;
        styleText.fontSize = 36.0f;
        styleText.fontColor = Color.WHITE;
        this.labelText = AdaptiveLabel.newInstance(toText(exception), styleText);
        this.labelText.setWrap(true);
        this.labelText.setAlignment(8);
        Table t = new Table();
        t.add(this.labelText).expand().fillX().top();
        this.pane = new SRScrollPane(t);
        AdaptiveLabel.AdaptiveLabelStyle styleButton = new AdaptiveLabel.AdaptiveLabelStyle();
        styleButton.font = fontTahoma;
        styleButton.fontColor = Color.GREEN;
        styleButton.fontSize = 48.0f;
        this.labelExit = AdaptiveLabel.newInstance("Exit", styleButton);
        this.labelExit.setAlignment(1);
        this.root.pad(36.0f);
        this.root.add(this.labelTitle).expandX().row();
        this.root.add(this.pane).expand().left().top().padTop(24.0f).padBottom(24.0f).row();
        this.root.add(this.labelExit).expandX().right();
        addListeners();
    }

    private void addListeners() {
        this.labelExit.addListener(new ClickListener() { // from class: mobi.sr.game.stages.DeadStage.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                Gdx.app.exit();
            }
        });
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public String getName() {
        return "dead";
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

    private static String toText(Exception ex) {
        if (ex == null) {
            return "null";
        }
        StringBuilder builder = new StringBuilder();
        builder.append(ex.toString());
        return builder.toString();
    }
}

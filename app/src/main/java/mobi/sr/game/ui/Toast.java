package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;

/* JADX INFO: loaded from: classes3.dex */
public final class Toast extends AdaptiveLabel {
    protected Toast(CharSequence text, AdaptiveLabel.AdaptiveLabelStyle style) {
        super(text, style);
    }

    public static Toast newInstance(String text) {
        TextureAtlas atlas = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Common.pack");
        DistanceFieldFont font = (DistanceFieldFont) SRGame.getInstance().getResource().get("fonts/tahoma.fnt");
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = font;
        style.fontSize = 32.0f;
        style.fontColor = Color.WHITE;
        style.background = new NinePatchDrawable(atlas.createPatch("upgrade_list_sort_checked"));
        Toast instance = new Toast(text, style);
        instance.pack();
        return instance;
    }

    public static void showToast(Stage stage, String text) {
        showToast(stage, text, null);
    }

    public static void showToast(Stage stage, String text, final Runnable post) {
        Toast toast = newInstance(text);
        toast.setPosition((stage.getWidth() - toast.getWidth()) * 0.5f, -toast.getHeight());
        toast.addAction(Actions.sequence(Actions.moveBy(0.0f, toast.getHeight() * 4.0f, 0.5f, Interpolation.swingOut), Actions.delay(1.0f), Actions.alpha(0.0f, 0.5f, Interpolation.exp10), Actions.removeActor(), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.Toast.1
            @Override // java.lang.Runnable
            public void run() {
                if (post != null) {
                    post.run();
                }
            }
        })));
        stage.addActor(toast);
    }
}

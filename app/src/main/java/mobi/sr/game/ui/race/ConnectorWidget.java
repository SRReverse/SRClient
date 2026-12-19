package mobi.sr.game.ui.race;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class ConnectorWidget extends Image {
    private Drawable center;
    private Drawable left;
    private float minWidth;
    private Drawable right;
    static float MIN_WIDTH_THRESHOLD = 20.0f;

    ConnectorWidget() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        this.left = new NinePatchDrawable(atlas.createPatch("gsw_connector_left"));
        this.right = new NinePatchDrawable(atlas.createPatch("gsw_connector_right"));
        this.center = new NinePatchDrawable(atlas.createPatch("gsw_connector"));
        this.minWidth = Math.max(this.center.getMinWidth(), 3.0f);
        setVisible(false);
    }

    public void connect(Vector2 fromAnchor, Vector2 toAnchor) {
        Drawable drawable;
        Vector2 diff = fromAnchor.cpy().sub(toAnchor);
        if (Math.abs(diff.x) < MIN_WIDTH_THRESHOLD) {
            drawable = this.center;
        } else if (diff.x > 0.0f) {
            drawable = this.right;
        } else {
            drawable = this.left;
        }
        setSize(Math.max(Math.abs(diff.x), this.minWidth), Math.abs(diff.y));
        setPosition(Math.min(fromAnchor.x, toAnchor.x), Math.min(fromAnchor.y, toAnchor.y));
        setDrawable(drawable);
        setVisible(true);
    }
}

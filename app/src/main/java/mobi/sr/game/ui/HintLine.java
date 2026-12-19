package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.ui.base.AdaptiveLabel;

/* JADX INFO: loaded from: classes3.dex */
public class HintLine extends Table {
    private Image left;
    private Image right;
    private AdaptiveLabel text;

    public enum HintOrientation {
        VERTICAL,
        HORIZONTAL
    }

    public enum HintColor {
        BLUE(new Color(1541339903), "blue"),
        WHITE(Color.WHITE, "white");

        public final Color color;
        public final String name;

        HintColor(Color color, String name) {
            this.color = color;
            this.name = name;
        }
    }

    public HintLine(TextureAtlas atlas, HintOrientation orientation, HintColor color, DistanceFieldFont font, String text) {
        setBackground(new TextureRegionDrawable(atlas.findRegion("hint_line_bg")));
        this.left = new Image();
        this.left.setScaling(Scaling.fit);
        this.right = new Image();
        this.right.setScaling(Scaling.fit);
        if (orientation == HintOrientation.HORIZONTAL) {
            this.left.setDrawable(new TextureRegionDrawable(atlas.findRegion("hint_line_arrow_hl_".concat(color.name))));
            this.right.setDrawable(new TextureRegionDrawable(atlas.findRegion("hint_line_arrow_hr_".concat(color.name))));
        } else {
            this.left.setDrawable(new TextureRegionDrawable(atlas.findRegion("hint_line_arrow_v_".concat(color.name))));
            this.right.setDrawable(new TextureRegionDrawable(atlas.findRegion("hint_line_arrow_v_".concat(color.name))));
        }
        this.text = AdaptiveLabel.newInstance(text, font, color.color, 24.0f);
        this.text.setAlignment(1);
        add(this.left).padRight(6.0f);
        add(this.text).expandX().fillX();
        add(this.right).padLeft(6.0f);
    }

    public static HintLine newInstance(TextureAtlas atlas, HintOrientation orientation, HintColor color, DistanceFieldFont font, String text) {
        HintLine instance = new HintLine(atlas, orientation, color, font, text);
        return instance;
    }
}

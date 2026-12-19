package mobi.sr.game.ui.help;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.DescriptionWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;

/* JADX INFO: loaded from: classes3.dex */
public class HelpWidget extends DescriptionWidget {
    public static final float DEFAULT_HELP_WIDTH = 450.0f;

    public HelpWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        getRoot().pad(10.0f).padLeft(20.0f);
        setPatch(atlasCommon.createPatch("popup_info_bg"));
        setPrefWidth(450.0f);
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = fontTahoma;
        styleTitle.fontColor = Color.WHITE;
        styleTitle.fontSize = 40.0f;
        getTitleLabel().setStyle(styleTitle);
        AdaptiveLabel.AdaptiveLabelStyle styleDesc = new AdaptiveLabel.AdaptiveLabelStyle();
        styleDesc.font = fontTahoma;
        styleDesc.fontColor = Color.valueOf("b8ffc2");
        styleDesc.fontSize = 28.0f;
        getDescLabel().setStyle(styleDesc);
        getDescLabel().setWrap(true);
        getDescLabel().setWidth(getPrefWidth());
    }
}

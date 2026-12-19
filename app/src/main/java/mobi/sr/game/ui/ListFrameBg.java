package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.PatchFrame;

/* JADX INFO: loaded from: classes3.dex */
public class ListFrameBg extends PatchFrame {
    protected ListFrameBg() {
        this(SRGame.getInstance().getAtlasCommon());
    }

    private ListFrameBg(TextureAtlas atlas) {
        super(atlas.findRegion("list_frame_left_top"), atlas.findRegion("list_frame_left_bottom"), atlas.findRegion("list_frame_right_top"), atlas.findRegion("list_frame_right_bottom"), atlas.findRegion("list_frame_left"), atlas.findRegion("list_frame_right"), atlas.findRegion("list_frame_top"), atlas.findRegion("list_frame_bottom"));
    }

    public static ListFrameBg newInstance() {
        ListFrameBg instance = new ListFrameBg();
        return instance;
    }
}

package mobi.sr.game.ui.map;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class MapViewer extends Table {
    public MapViewer(TextureAtlas atlasMap, float scale) {
        for (int j = 1; j < 3; j++) {
            Cell<?> cell = null;
            for (int i = 0; i < 2; i++) {
                Image image = new Image();
                image.setRegion(atlasMap.findRegion("map", (j * 4) + i));
                image.setScaling(Scaling.stretch);
                image.pack();
                cell = add(image).size(image.getPrefWidth() * scale, image.getPrefHeight() * scale);
            }
            cell.row();
        }
        pack();
    }

    public static MapViewer newInstance(TextureAtlas atlasMap, float scale) {
        MapViewer instance = new MapViewer(atlasMap, scale);
        return instance;
    }
}

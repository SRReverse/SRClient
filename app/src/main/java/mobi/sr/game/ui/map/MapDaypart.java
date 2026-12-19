package mobi.sr.game.ui.map;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.IDaypartStyle;
import mobi.sr.game.ui.ITimesOfDay;
import mobi.sr.game.ui.base.Container;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class MapDaypart extends Container implements IDaypartStyle, ITimesOfDay {
    private MapIcon.MapIconListener listener;
    private MapViewer mapDay;
    private MapIcons mapIcons;
    private MapViewer mapNight;
    private TimesOfDay timesOfDay;

    public MapDaypart() {
        TextureAtlas atlasMapDay = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/MapDay.pack");
        TextureAtlas atlasMapNight = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/MapNight.pack");
        TextureAtlas atlas = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Map.pack");
        this.mapDay = MapViewer.newInstance(atlasMapDay, 1.4f);
        this.mapNight = MapViewer.newInstance(atlasMapNight, 1.4f);
        this.mapNight.setVisible(false);
        this.mapIcons = new MapIcons(atlas);
        this.mapIcons.setSize(getPrefWidth(), getPrefHeight());
        addActor(this.mapDay);
        addActor(this.mapNight);
        addActor(this.mapIcons);
        pack();
        this.mapIcons.setListener(new MapIcon.MapIconListener() { // from class: mobi.sr.game.ui.map.MapDaypart.1
            @Override // mobi.sr.game.ui.map.MapIcon.MapIconListener
            public void clicked(MapIcon sender) {
                if (MapDaypart.this.listener != null) {
                    MapDaypart.this.listener.clicked(sender);
                }
            }
        });
        setTimesOfDay(TimesOfDay.DAY);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.mapDay.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.mapDay.getPrefHeight();
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setDayStyle() {
        this.mapDay.setVisible(true);
        this.mapNight.setVisible(false);
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setNightStyle() {
        this.mapDay.setVisible(false);
        this.mapNight.setVisible(true);
    }

    public void setListener(MapIcon.MapIconListener listener) {
        this.listener = listener;
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public TimesOfDay getTimesOfDay() {
        return this.timesOfDay;
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public void setTimesOfDay(TimesOfDay timesOfDay) {
        if (timesOfDay == TimesOfDay.DAY || timesOfDay == TimesOfDay.MORNING) {
            setDayStyle();
        } else {
            setNightStyle();
        }
    }
}

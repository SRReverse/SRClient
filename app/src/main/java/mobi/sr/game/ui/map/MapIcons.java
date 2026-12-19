package mobi.sr.game.ui.map;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.logic.user.TimersAndCounters;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class MapIcons extends Container {
    private MapIcon iconCarsale;
    private MapIcon iconCarwash;
    private MapIcon iconChallenge;
    private MapIcon iconGai;
    private MapIcon iconPaint;
    private MapIcon iconRaceTime;
    private MapIcon iconRaceTop;
    private MapIcon iconShop;
    private MapIcon iconTournamentShop;
    private MapIcon.MapIconListener listener;
    private final MapIcon.MapIconListener commonListener = new MapIcon.MapIconListener() { // from class: mobi.sr.game.ui.map.MapIcons.1
        @Override // mobi.sr.game.ui.map.MapIcon.MapIconListener
        public void clicked(MapIcon sender) {
            if (MapIcons.this.listener != null) {
                MapIcons.this.listener.clicked(sender);
            }
        }
    };
    private Array<MapIcon> icons = new Array<>();

    public MapIcons(TextureAtlas atlas) {
        this.iconCarsale = MapIcon.newInstance(atlas, MapIconType.CARSALE, 0);
        this.iconCarwash = MapIcon.newInstance(atlas, MapIconType.CARWASH, 0);
        this.iconPaint = MapIcon.newInstance(atlas, MapIconType.PAINT, 0);
        this.iconShop = MapIcon.newInstance(atlas, MapIconType.SHOP, 0);
        this.iconGai = MapIcon.newInstance(atlas, MapIconType.GAI, 0);
        this.iconChallenge = MapIcon.newInstance(atlas, MapIconType.CHALLENGE, 0);
        this.iconRaceTime = MapIcon.newInstance(atlas, MapIconType.RACE_TIME, 0);
        this.iconRaceTop = MapIcon.newInstance(atlas, MapIconType.RACE_TOP, 0);
        this.iconTournamentShop = MapIcon.newInstance(atlas, MapIconType.TOURNAMENT_SHOP, 0);
        add(this.iconCarsale, 80.0f, 300.0f);
        add(this.iconPaint, 1500.0f, 450.0f);
        add(this.iconShop, 750.0f, 650.0f);
        add(this.iconGai, 400.0f, 900.0f);
        add(this.iconTournamentShop, 900.0f, 160.0f);
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        User user = SRGame.getInstance().getUser();
        if (user != null && user.getTimersAndCounters().isCounterAvailable(TimersAndCounters.TimerType.TIME_RACE) && !user.getGarage().isEmpty() && user.getFuel().isFuelEnought(0)) {
            this.iconRaceTime.setLocked(false);
        } else {
            this.iconRaceTime.setLocked(true);
        }
    }

    public Array<MapIcon> getIcons() {
        return this.icons;
    }

    private void add(MapIcon icon, float x, float y) {
        this.icons.add(icon);
        icon.setPosition(x, y);
        icon.setListener(this.commonListener);
        addActor(icon);
    }

    public void setListener(MapIcon.MapIconListener listener) {
        this.listener = listener;
    }
}

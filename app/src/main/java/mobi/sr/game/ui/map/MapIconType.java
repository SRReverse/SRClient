package mobi.sr.game.ui.map;

/* JADX INFO: loaded from: classes3.dex */
public enum MapIconType {
    CARSALE("icon_carsale", "L_MAP_ICON_TYPE_CARSALE"),
    CARWASH("icon_carwash", "L_MAP_ICON_TYPE_CARWASH"),
    GAI("icon_gai", "L_MAP_ICON_TYPE_GAI"),
    PAINT("icon_paint", "L_MAP_ICON_TYPE_PAINT"),
    SHADOW("icon_shadow", "L_MAP_ICON_TYPE_SHADOW"),
    SHOP("icon_shop", "L_MAP_ICON_TYPE_SHOP"),
    CHALLENGE("icon_challenge", "L_MAP_ICON_TYPE_CHALLENGE"),
    RACE_TIME("icon_race_time", "L_MAP_ICON_TYPE_RACE_TIME"),
    RACE_TOP("icon_race_top", "L_MAP_ICON_TYPE_RACE_TOP"),
    TOURNAMENT_SHOP("icon_tournament_shop", "L_MAP_ICON_TYPE_TOURNAMENT_SHOP");

    public final String name;
    public final String region;

    MapIconType(String region, String name) {
        this.region = region;
        this.name = name;
    }
}

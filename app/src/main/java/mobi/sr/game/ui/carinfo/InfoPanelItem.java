package mobi.sr.game.ui.carinfo;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class InfoPanelItem extends Table {
    private Image bg;
    private Image blinkImage;
    private Image icon;
    private Title title;
    private AdaptiveLabel valueLabel;
    private float FONT_SIZE = 16.0f;

    public InfoPanelItem(InfoPanelItemType type) {
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        this.bg = new Image(common.findRegion("car_info_items_bg"));
        this.bg.setFillParent(true);
        addActor(this.bg);
        this.blinkImage = new Image(common.findRegion("blink_image"));
        this.blinkImage.setTouchable(Touchable.disabled);
        this.blinkImage.setFillParent(true);
        this.title = new Title();
        this.valueLabel = AdaptiveLabel.newInstance(new TextureRegionDrawable(common.findRegion("car_stat_value_bg_dark")), "--", SRGame.getInstance().getFontSairaExtraCondencedSemiBold(), ColorSchema.HEADER_WHITE_COLOR, 42.0f);
        this.valueLabel.setAlignment(8);
        setIcon(type);
        Table table = new Table();
        table.add(this.title).growX().width(233.0f).padTop(10.0f).row();
        table.add(this.valueLabel).growX();
        add(table).grow();
        addActor(this.blinkImage);
    }

    private void setIcon(InfoPanelItemType type) {
        TextureRegion region;
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        switch (type) {
            case HP:
                region = common.findRegion("icon_hp");
                setTitle(SRGame.getInstance().getString("L_GARAGE_CAR_INFO_HP", new Object[0]).toUpperCase(), SRGame.getInstance().getString("L_GARAGE_CAR_INFO_UNIT_HP", new Object[0]).toUpperCase());
                break;
            case AIR:
                region = common.findRegion("icon_air");
                setTitle(SRGame.getInstance().getString("L_GARAGE_CAR_INFO_AIR", new Object[0]).toUpperCase(), SRGame.getInstance().getString("L_GARAGE_CAR_INFO_UNIT_AIR", new Object[0]).toUpperCase());
                break;
            case MASS:
                region = common.findRegion("icon_mass");
                setTitle(SRGame.getInstance().getString("L_GARAGE_CAR_INFO_MASS", new Object[0]).toUpperCase(), SRGame.getInstance().getString("L_GARAGE_CAR_INFO_UNIT_KG", new Object[0]).toUpperCase());
                break;
            case MAX_RPM:
                region = common.findRegion("icon_rpm");
                setTitle(SRGame.getInstance().getString("L_GARAGE_CAR_INFO_RPM", new Object[0]).toUpperCase(), "");
                break;
            case DRIVE:
                region = common.findRegion("icon_drive");
                setTitle(SRGame.getInstance().getString("L_GARAGE_CAR_INFO_DRIVE", new Object[0]).toUpperCase(), "");
                break;
            case ENGINE_VOLUME:
                region = common.findRegion("icon_volume");
                setTitle(SRGame.getInstance().getString("L_GARAGE_CAR_INFO_VOLUME", new Object[0]).toUpperCase(), SRGame.getInstance().getString("L_GARAGE_CAR_INFO_UNIT_VOLUME", new Object[0]).toUpperCase());
                break;
            case HPT:
                region = common.findRegion("icon_hpt");
                setTitle(SRGame.getInstance().getString("L_GARAGE_CAR_INFO_HP_MASS", new Object[0]).toUpperCase(), "");
                this.valueLabel.getStyle().background = new TextureRegionDrawable(common.findRegion("car_stat_value_bg_light"));
                break;
            case ODOMETR:
                region = common.findRegion("icon_odo");
                setTitle(SRGame.getInstance().getString("L_GARAGE_CAR_INFO_ODOMETR", new Object[0]).toUpperCase(), SRGame.getInstance().getString("L_GARAGE_CAR_INFO_UNIT_KM", new Object[0]).toUpperCase());
                break;
            default:
                region = common.findRegion("icon_hp");
                break;
        }
        this.icon = new Image(region);
        add(this.icon).width(83.0f);
    }

    private void setTitle(String title, String units) {
        this.title.setTitle(title, units);
    }

    public void setValue(String value) {
        this.valueLabel.setText(value);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        pack();
    }

    public void blink(float duration) {
        this.blinkImage.getColor().a = 0.9f;
        getColor().a = 0.0f;
        addAction(Actions.alpha(1.0f, duration));
        this.blinkImage.addAction(Actions.alpha(0.0f, duration));
    }

    public void hide() {
        getColor().a = 0.0f;
    }

    public void show() {
        getColor().a = 1.0f;
    }

    private static class Title extends Table {
        private AdaptiveLabel title = AdaptiveLabel.newInstance("--", SRGame.getInstance().getFontCenturyGothicRegular(), ColorSchema.HEADER_BLUE_COLOR, 16.0f);
        private AdaptiveLabel units = AdaptiveLabel.newInstance("--", SRGame.getInstance().getFontCenturyGothicRegular(), ColorSchema.HEADER_BLUE_COLOR, 13.0f);

        public Title() {
            this.units.setAlignment(8);
            add(this.title).left();
            add(this.units).padLeft(5.0f).growX();
        }

        public void setTitle(String title, String units) {
            this.title.setText(title);
            this.units.setText(units);
        }
    }
}

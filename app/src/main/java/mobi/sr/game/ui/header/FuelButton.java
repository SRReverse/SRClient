package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.fuel.Fuel;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes3.dex */
public class FuelButton extends HeaderButton {
    private Fuel fuel;
    private int fuelValue;
    private Image icon;
    private AdaptiveLabel label;
    private TextureRegion redIcon;
    private float time;
    private TextureRegion whiteIcon;

    private FuelButton(TextureAtlas atlas, Button.ButtonStyle style) {
        super(style);
        this.fuelValue = 0;
        this.time = 0.0f;
        this.whiteIcon = atlas.findRegion("icon_fuel_active");
        this.redIcon = atlas.findRegion("icon_fuel_red");
        this.icon = new Image(this.whiteIcon);
        add(this.icon).padLeft(15.0f).padRight(15.0f).width(62.0f);
        this.label = AdaptiveLabel.newInstance("--/--", SRGame.getInstance().getFontSairaExtraCondencedSemiBold(), ColorSchema.HEADER_WHITE_COLOR, 54.0f);
        this.label.setAlignment(16);
        add(this.label).growX().padRight(20.0f);
    }

    public static FuelButton newInstance(TextureAtlas atlas) {
        Button.ButtonStyle style = new Button.ButtonStyle(new TextureRegionDrawable(atlas.findRegion("header_right_panel_button_active")), new TextureRegionDrawable(atlas.findRegion("header_right_panel_button_down")), new TextureRegionDrawable(atlas.findRegion("header_right_panel_button_active")));
        FuelButton instance = new FuelButton(atlas, style);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table
    public void reset() {
        this.fuelValue = -1;
        this.label.setText("--/--");
    }

    public void setFuel(Fuel fuel) {
        this.fuel = fuel;
        if (this.fuelValue != fuel.getFuel()) {
            this.fuelValue = fuel.getFuel();
            updateLabel();
        }
    }

    @Override // mobi.sr.game.ui.header.HeaderButton, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        this.time += delta;
        if (this.time > 1.0f) {
            this.time = 0.0f;
            updateLabel();
        }
    }

    @Override // mobi.sr.game.ui.header.HeaderButton
    protected void updateLabel() {
        if (isVisible() && this.fuel != null) {
            if (this.fuel.getFuel() <= 5) {
                this.icon.setRegion(this.redIcon);
                this.label.getStyle().fontColor = ColorSchema.HEADER_RED_COLOR;
            } else {
                this.icon.setRegion(this.whiteIcon);
                this.label.getStyle().fontColor = ColorSchema.HEADER_WHITE_COLOR;
            }
            if (this.fuel.getFuel() <= 5) {
                this.label.setAlignment(8);
                int currentTime = this.fuel.getFuelTime();
                int timesec = (int) (DateTimeUtils.currentTimeMillis() / 1000);
                int timeRemains = 180 - (timesec - currentTime);
                setTimer(this.fuel.getFuel(), timeRemains);
                return;
            }
            this.label.setAlignment(16);
            this.label.setText(String.format("%d / %d", Integer.valueOf(this.fuel.getFuel()), Integer.valueOf(this.fuel.getMaxFuel())));
        }
    }

    private void setTimer(int fuel, int seconds) {
        int mins = (int) (seconds / 60.0f);
        int secs = (int) (seconds - (mins * 60.0f));
        this.label.setText(String.format("%d / %d:%02d", Integer.valueOf(fuel), Integer.valueOf(mins), Integer.valueOf(secs)));
    }

    public Image getIcon() {
        return this.icon;
    }
}

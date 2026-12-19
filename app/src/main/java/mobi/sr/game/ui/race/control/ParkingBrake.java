package mobi.sr.game.ui.race.control;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.BackgroundTable;

/* JADX INFO: loaded from: classes3.dex */
public class ParkingBrake extends BackgroundTable {
    private Drawable drawableActive;
    private Drawable drawableInactive;
    private boolean isActive;
    private ParkingBrakeListener listener;

    public interface ParkingBrakeListener {
        void parkingBrakeChanged(boolean z);
    }

    private ParkingBrake() {
        TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        this.drawableActive = new TextureRegionDrawable(atlasRace.findRegion("control_parking_brake_active"));
        this.drawableInactive = new TextureRegionDrawable(atlasRace.findRegion("control_parking_brake_inactive"));
        setDrawable(this.drawableInactive);
        this.isActive = false;
        pack();
        addListeners();
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible()) {
            super.act(delta);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
        }
    }

    private void addListeners() {
        addListener(new ClickListener() { // from class: mobi.sr.game.ui.race.control.ParkingBrake.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                boolean newState = !ParkingBrake.this.isActive();
                ParkingBrake.this.setActive(newState);
                if (ParkingBrake.this.listener != null) {
                    ParkingBrake.this.listener.parkingBrakeChanged(newState);
                }
            }
        });
    }

    public static ParkingBrake newInstance() {
        ParkingBrake instance = new ParkingBrake();
        return instance;
    }

    public boolean isActive() {
        return this.isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
        setDrawable(isActive ? this.drawableActive : this.drawableInactive);
    }

    public void setListener(ParkingBrakeListener listener) {
        this.listener = listener;
    }
}

package mobi.sr.game.ui.viewer;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.ground.TrackGround;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.race.RaceControl;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.GroundBuilder;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.ui.viewer.base.WorldViewerConfig;
import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class TestRaceViewer extends WorldViewer implements RaceControl.RaceControlListener {
    private float finishTimeEnemy;
    private float finishTimePlayer;
    private final DistanceFieldFont font;
    private TrackGround ground;
    private AdaptiveLabel labelCountdown;
    private CarEntity player;

    public static class TestRaceViewerConfig extends WorldViewerConfig {
    }

    public TestRaceViewer(GroundBuilder builder, TestRaceViewerConfig config) {
        super(builder, config);
        this.font = (DistanceFieldFont) SRGame.getInstance().getResource().get("fonts/tahoma.fnt");
        this.ground = (TrackGround) getGround();
        AdaptiveLabel.AdaptiveLabelStyle styleCountdown = new AdaptiveLabel.AdaptiveLabelStyle();
        styleCountdown.font = this.font;
        styleCountdown.fontSize = 96.0f;
        styleCountdown.fontColor = Color.WHITE;
        this.labelCountdown = AdaptiveLabel.newInstance(styleCountdown);
        this.labelCountdown.setFillParent(true);
        this.labelCountdown.setAlignment(1);
        this.labelCountdown.setVisible(false);
        addActor(this.labelCountdown);
        this.finishTimePlayer = 0.0f;
        this.finishTimeEnemy = 0.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        Vector2 position = getPlayer().getPosition();
        getWorldCamera().setWorldX(position.x - (getWorldCamera().getWorldWidth() * 0.5f));
        if (getWorldCamera().getWorldX() < getGround().getMinCameraX()) {
            getWorldCamera().setWorldX(getGround().getMinCameraX());
        }
        if (getWorldCamera().getWorldRight() > getGround().getMaxCameraX()) {
            getWorldCamera().setWorldX(getGround().getMaxCameraX() - getWorldCamera().getWorldWidth());
        }
        getWorldCamera().setWorldY(position.y - (getWorldCamera().getWorldHeight() * 0.5f));
    }

    public void createPlayer() {
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        this.player = createCar(userCar, 2.0f, 1.0f, 0.0f);
        this.player.getCarControl().startEngine();
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void gasDown() {
        this.player.getCarControl().accelerate(1.0f);
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void gasUp() {
        this.player.getCarControl().accelerate(0.0f);
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void brakeDown() {
        this.player.getCarControl().brake(1.0f);
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void brakeUp() {
        this.player.getCarControl().brake(0.0f);
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void shiftDown() {
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void shiftUp() {
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void clutchDown() {
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void clutchUp() {
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void handBrakeDown() {
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void handBrakeUp() {
    }

    public CarEntity getPlayer() {
        return this.player;
    }

    public ICar getCarPlayer() {
        return null;
    }

    public float getPlayerSpeed() {
        ICar car = getCarPlayer();
        if (car != null) {
            return car.getSpeed();
        }
        return 0.0f;
    }

    public int getPlayerRpm() {
        ICar car = getCarPlayer();
        if (car != null) {
            return car.getEngine().getRpm();
        }
        return 0;
    }

    private float getProgress(CarEntity carEntity) {
        if (carEntity == null) {
            return 0.0f;
        }
        Vector2 position = carEntity.getPosition();
        float start = this.ground.getStart();
        float distance = this.ground.getDistance();
        float progress = MathUtils.clamp(position.x, start, start + distance) - start;
        return progress / distance;
    }

    public float getProgressPlayer() {
        return getProgress(this.player);
    }

    public float getFinishTimePlayer() {
        return this.finishTimePlayer;
    }

    public float getFinishTimeEnemy() {
        return this.finishTimeEnemy;
    }

    private float getBrakingDistance(ICar car) {
        float carX = car.getPosition().x;
        if (carX < this.ground.getFinishLine()) {
            return 0.0f;
        }
        return carX - this.ground.getFinishLine();
    }

    public float getBrakingDistancePlayer() {
        return getBrakingDistance(getCarPlayer());
    }
}

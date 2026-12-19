package mobi.sr.game.ui.race;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import java.util.Collection;
import java.util.HashMap;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.part.engine.OBD2;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;

/* JADX INFO: loaded from: classes3.dex */
public class EngineDyno extends Container {
    private AdaptiveLabel labelHp;
    private AdaptiveLabel labelTemp;
    private AdaptiveLabel labelTq;
    private float maxRpm;
    private ShapeRenderer renderer;
    private float scaleX;
    private float scaleY;
    private HashMap<Integer, Vector2> torquePoints = new HashMap<>();
    private HashMap<Integer, Vector2> hpPoints = new HashMap<>();
    private HashMap<Integer, Vector2> psiPoints = new HashMap<>();
    private Vector2 current = new Vector2();

    public EngineDyno(float maxRpm, float width, float height) {
        this.maxRpm = 0.0f;
        this.scaleX = 0.0f;
        this.scaleY = 0.0f;
        this.renderer = null;
        this.renderer = new ShapeRenderer();
        this.renderer.setAutoShapeType(true);
        this.maxRpm = maxRpm;
        setWidth(width);
        setHeight(height);
        this.scaleX = width / this.maxRpm;
        this.scaleY = height / 500.0f;
        DistanceFieldFont font = SRGame.getInstance().getFontTickingTimeBombbb();
        AdaptiveLabel.AdaptiveLabelStyle styleTq = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTq.font = font;
        styleTq.fontColor = Color.RED;
        styleTq.fontSize = 24.0f;
        this.labelTq = AdaptiveLabel.newInstance(styleTq);
        AdaptiveLabel.AdaptiveLabelStyle styleHp = new AdaptiveLabel.AdaptiveLabelStyle();
        styleHp.font = font;
        styleHp.fontSize = 24.0f;
        styleHp.fontColor = Color.GREEN;
        this.labelHp = AdaptiveLabel.newInstance(styleHp);
        AdaptiveLabel.AdaptiveLabelStyle styleG = new AdaptiveLabel.AdaptiveLabelStyle();
        styleG.font = font;
        styleG.fontSize = 24.0f;
        styleG.fontColor = Color.YELLOW;
        this.labelTemp = AdaptiveLabel.newInstance(styleG);
        addActor(this.labelTq);
        addActor(this.labelHp);
        addActor(this.labelTemp);
        this.labelTq.setPosition(-100.0f, 0.0f);
        this.labelHp.setPosition(-100.0f, 30.0f);
        this.labelTemp.setPosition(-100.0f, 60.0f);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        batch.end();
        this.renderer.setProjectionMatrix(batch.getProjectionMatrix());
        this.renderer.begin();
        this.renderer.set(ShapeRenderer.ShapeType.Filled);
        this.renderer.setColor(Color.BLACK);
        this.renderer.rect(getX(), getY(), getWidth(), getHeight());
        this.renderer.set(ShapeRenderer.ShapeType.Line);
        this.renderer.setColor(Color.RED);
        Collection<Vector2> tpv = this.torquePoints.values();
        for (Vector2 vector2 : tpv) {
            this.renderer.point((vector2.x * this.scaleX) + getX(), (vector2.y * this.scaleY) + getY(), 0.0f);
        }
        this.renderer.setColor(Color.GREEN);
        Collection<Vector2> tph = this.hpPoints.values();
        for (Vector2 vector3 : tph) {
            this.renderer.point((vector3.x * this.scaleX) + getX(), (vector3.y * this.scaleY) + getY(), 0.0f);
        }
        this.renderer.setColor(Color.YELLOW);
        Collection<Vector2> tps = this.psiPoints.values();
        for (Vector2 vector4 : tps) {
            this.renderer.point((vector4.x * this.scaleX) + getX(), vector4.y + getY(), 0.0f);
        }
        this.renderer.circle((this.current.x * this.scaleX) + getX(), (this.current.y * this.scaleY) + getY(), 4.0f);
        this.renderer.end();
        batch.begin();
    }

    public void update(OBD2 obd2) {
        if (obd2 != null && obd2.getRpm() >= 1000) {
            int rpm = obd2.getRpm();
            float torque = obd2.getTorque();
            this.torquePoints.put(Integer.valueOf(rpm), new Vector2(rpm, torque));
            float hp = obd2.getHp();
            this.hpPoints.put(Integer.valueOf(rpm), new Vector2(rpm, hp));
            float psi = obd2.getCylindersPsi();
            this.psiPoints.put(Integer.valueOf(rpm), new Vector2(rpm, psi));
            this.current = new Vector2(rpm, torque);
            this.labelTq.setText(((int) torque) + "");
            this.labelHp.setText(((int) hp) + "");
            this.labelTemp.setText(((int) obd2.getTemperature()) + "");
        }
    }
}

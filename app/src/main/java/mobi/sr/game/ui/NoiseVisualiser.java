package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.facebook.appevents.AppEventsConstants;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.ImprovedNoise;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class NoiseVisualiser extends Container implements Disposable {
    private SRTextButton buttonCompute;
    private Label labelFrequency;
    private Label labelLacunarity;
    private Label labelOvateCount;
    private Label labelPersistence;
    private ImprovedNoise noise;
    private ShapeRenderer renderer;
    private Table root;
    private Table table;
    private TextField textFieldFrequency;
    private TextField textFieldLacunarity;
    private TextField textFieldOctaveCount;
    private TextField textFieldPersistence;
    private Array<Vector2> verticies;

    private NoiseVisualiser() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        BitmapFont fontDejavu = SRGame.getInstance().getFontDejavu();
        Label.LabelStyle styleLabel = new Label.LabelStyle();
        styleLabel.font = fontDejavu;
        styleLabel.fontColor = Color.BLACK;
        this.labelFrequency = new Label("Frequency: ", styleLabel);
        this.labelFrequency.setAlignment(8);
        this.labelLacunarity = new Label("Lacunarity: ", styleLabel);
        this.labelLacunarity.setAlignment(8);
        this.labelPersistence = new Label("Persistence: ", styleLabel);
        this.labelPersistence.setAlignment(8);
        this.labelOvateCount = new Label("OctaveCount: ", styleLabel);
        this.labelOvateCount.setAlignment(8);
        TextField.TextFieldStyle styleTextField = new TextField.TextFieldStyle();
        styleTextField.font = fontDejavu;
        styleTextField.fontColor = Color.BLACK;
        styleTextField.background = new NinePatchDrawable(atlasCommon.createPatch("console_bg"));
        styleTextField.cursor = new TextureRegionDrawable(atlasCommon.findRegion("console_cursor"));
        styleTextField.selection = new TextureRegionDrawable(atlasCommon.findRegion("console_selection"));
        this.textFieldFrequency = new TextField("1.0", styleTextField);
        this.textFieldLacunarity = new TextField("1.0", styleTextField);
        this.textFieldPersistence = new TextField("1.0", styleTextField);
        this.textFieldOctaveCount = new TextField(AppEventsConstants.EVENT_PARAM_VALUE_YES, styleTextField);
        this.buttonCompute = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, "COMPUTE");
        this.table = new Table();
        this.table.columnDefaults(0).fillX();
        this.table.columnDefaults(1).width(300.0f);
        this.table.add(this.labelFrequency);
        this.table.add(this.textFieldFrequency).row();
        this.table.add(this.labelLacunarity);
        this.table.add(this.textFieldLacunarity).row();
        this.table.add(this.labelPersistence);
        this.table.add(this.textFieldPersistence).row();
        this.table.add(this.labelOvateCount);
        this.table.add(this.textFieldOctaveCount).row();
        this.root = new Table();
        this.root.add(this.table).row();
        this.root.add(this.buttonCompute).row();
        this.root.pack();
        addActor(this.root);
        this.renderer = new ShapeRenderer();
        this.noise = new ImprovedNoise();
        this.verticies = new Array<>();
        addListeners();
    }

    private void addListeners() {
        this.buttonCompute.addObserver(new IObserver() { // from class: mobi.sr.game.ui.NoiseVisualiser.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    try {
                        NoiseVisualiser.this.compute();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });
    }

    public static NoiseVisualiser newInstance() {
        NoiseVisualiser instance = new NoiseVisualiser();
        return instance;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void compute() {
        float frequency = Float.parseFloat(this.textFieldFrequency.getText());
        float lacunarity = Float.parseFloat(this.textFieldLacunarity.getText());
        float persistence = Float.parseFloat(this.textFieldPersistence.getText());
        int octaveCount = Integer.parseInt(this.textFieldOctaveCount.getText());
        this.noise.setFrequency(frequency);
        this.noise.setLacunarity(lacunarity);
        this.noise.setPersistence(persistence);
        this.noise.setOctaveCount(octaveCount);
        this.noise.setSeed(0);
        this.verticies.clear();
        for (int i = 0; i < 1000; i++) {
            float x = i * 0.05f;
            float y = (float) this.noise.getValue(x, 0.0d, 0.0d);
            Vector2 vec = new Vector2();
            vec.set(x, y);
            this.verticies.add(vec);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.root.setPosition(getWidth(), getHeight(), 18);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        batch.end();
        this.renderer.setProjectionMatrix(batch.getProjectionMatrix());
        this.renderer.setTransformMatrix(batch.getTransformMatrix());
        this.renderer.begin(ShapeRenderer.ShapeType.Line);
        Array<Vector2> vs = this.verticies;
        Vector2 vr1 = new Vector2();
        Vector2 vr2 = new Vector2();
        float offsetX = getX() + 80.0f;
        float offsetY = getY() + (getHeight() * 0.5f);
        this.renderer.setColor(Color.BLUE);
        vr1.set(1.0f, -1.0f);
        vr2.set(1.0f, 1.0f);
        vr1.scl(80.0f);
        vr2.scl(80.0f);
        vr1.add(offsetX, offsetY);
        vr2.add(offsetX, offsetY);
        this.renderer.line(vr1, vr2);
        vr1.set(0.0f, -1.0f);
        vr2.set(0.0f, 1.0f);
        vr1.scl(80.0f);
        vr2.scl(80.0f);
        vr1.add(offsetX, offsetY);
        vr2.add(offsetX, offsetY);
        this.renderer.line(vr1, vr2);
        vr1.set(0.0f, -1.0f);
        vr2.set(1.0f, -1.0f);
        vr1.scl(80.0f);
        vr2.scl(80.0f);
        vr1.add(offsetX, offsetY);
        vr2.add(offsetX, offsetY);
        this.renderer.line(vr1, vr2);
        vr1.set(0.0f, 1.0f);
        vr2.set(1.0f, 1.0f);
        vr1.scl(80.0f);
        vr2.scl(80.0f);
        vr1.add(offsetX, offsetY);
        vr2.add(offsetX, offsetY);
        this.renderer.line(vr1, vr2);
        vr1.set(0.0f, 0.0f);
        vr2.set(1.0f, 0.0f);
        vr1.scl(80.0f);
        vr2.scl(80.0f);
        vr1.add(offsetX, offsetY);
        vr2.add(offsetX, offsetY);
        this.renderer.line(vr1, vr2);
        this.renderer.setColor(Color.RED);
        int count = vs.size - 1;
        for (int i = 0; i < count; i++) {
            vr1.set(vs.get(i));
            vr2.set(vs.get(i + 1));
            vr1.scl(80.0f);
            vr2.scl(80.0f);
            vr1.add(offsetX, offsetY);
            vr2.add(offsetX, offsetY);
            this.renderer.line(vr1, vr2);
        }
        this.renderer.end();
        batch.begin();
        super.draw(batch, parentAlpha);
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.renderer != null) {
            this.renderer.dispose();
        }
    }
}

package mobi.sr.game.ui.help;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class TutorialEditorOverlayView extends Actor implements Disposable {
    private String actionTarget;
    private String currentTargets;
    private String highlighted;
    private Array<Actor> targets = new Array<>();
    private Set<String> screenTargets = new HashSet();
    private ShapeRenderer shapeRenderer = new ShapeRenderer();

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public Actor hit(float x, float y, boolean touchable) {
        return null;
    }

    public void loadTargets(Collection<Actor> targets) {
        this.targets.clear();
        for (Actor target : targets) {
            this.targets.add(target);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (batch.isDrawing()) {
            batch.end();
        }
        batch.begin();
        this.shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        this.shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        for (int i = 0; i < this.targets.size; i++) {
            Actor target = this.targets.get(i);
            Vector2 coord = new Vector2();
            target.localToStageCoordinates(coord);
            if (!SRUtils.isEmpty(this.currentTargets) && this.currentTargets.equals(target.getName())) {
                this.shapeRenderer.setColor(Color.BLUE);
            } else if (this.screenTargets.contains(target.getName())) {
                this.shapeRenderer.setColor(Color.GREEN);
            } else if (target.getName().equals(this.highlighted)) {
                this.shapeRenderer.setColor(Color.RED.cpy().add(0.0f, 0.4f, 0.4f, 0.0f));
            } else {
                this.shapeRenderer.setColor(Color.RED);
            }
            this.shapeRenderer.rect(coord.x, coord.y, target.getWidth(), target.getHeight());
            if (!SRUtils.isEmpty(this.actionTarget) && this.actionTarget.equals(target.getName())) {
                this.shapeRenderer.setColor(Color.YELLOW);
                this.shapeRenderer.rect(coord.x - 2.0f, coord.y - 2.0f, target.getWidth() + 4.0f, target.getHeight() + 4.0f);
            }
        }
        this.shapeRenderer.end();
        batch.end();
        batch.begin();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.shapeRenderer != null) {
            this.shapeRenderer.dispose();
            this.shapeRenderer = null;
        }
    }

    public void setHighlighted(String highlighted) {
        this.highlighted = highlighted;
    }

    public void setScreenTargets(String... targets) {
        this.screenTargets.clear();
        this.screenTargets.addAll(Arrays.asList(targets));
    }

    public void setCurrentTarget(String target) {
        this.currentTargets = target;
    }

    public void setActionTarget(String actionTarget) {
        this.actionTarget = actionTarget;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    protected void setParent(Group parent) {
        super.setParent(parent);
        if (parent == null) {
            dispose();
        }
    }
}

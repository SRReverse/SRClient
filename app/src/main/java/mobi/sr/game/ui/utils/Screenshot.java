package mobi.sr.game.ui.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.StageBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.platform.v2.content.PlatformContentApi;
import mobi.sr.game.stages.SRStageBase;

/* JADX INFO: loaded from: classes3.dex */
public class Screenshot implements Disposable {
    public static final String SCREENSHOT_FILE = "photo.png";
    private Actor actor;
    private Color background;
    private FrameBuffer buffer;
    private Pixmap pixmap;
    private float parentAlpha = 1.0f;

    private Screenshot(Actor actor) {
        this.actor = actor;
    }

    public static Screenshot from(Actor actor) {
        return new Screenshot(actor);
    }

    public Screenshot withParentAlpha(float alpha) {
        this.parentAlpha = alpha;
        return this;
    }

    public Screenshot background(Color bg) {
        this.background = bg;
        return this;
    }

    public Screenshot take() {
        if (this.actor == null) {
            throw new IllegalStateException("The actor can't be null");
        }
        if (this.actor.getStage() == null || !(this.actor.getStage() instanceof SRStageBase)) {
            throw new IllegalStateException("The actor must be on the stage and the stage must be descendant of SRStageBase");
        }
        SRStageBase stage = (SRStageBase) this.actor.getStage();
        float width = stage.getWidth();
        float height = stage.getHeight();
        StageBatch batch = (StageBatch) stage.getBatch();
        int lastSRC = batch.getBlendSrcFunc();
        int lastDST = batch.getBlendDstFunc();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, 1);
        boolean isDrawing = batch.isDrawing();
        if (isDrawing) {
            batch.end();
        }
        this.buffer = stage.newFrameBuffer(Pixmap.Format.RGBA8888, (int) width, (int) height);
        FrameBufferManager fboManager = SRGame.getInstance().getFboManager();
        fboManager.begin(this.buffer);
        batch.begin();
        this.actor.draw(batch, this.parentAlpha);
        batch.end();
        if (this.pixmap != null) {
            this.pixmap.dispose();
        }
        Vector2 origin = new Vector2();
        this.actor.localToStageCoordinates(origin);
        Pixmap source = ScreenUtils.getFrameBufferPixmap((int) origin.x, (int) origin.y, (int) this.actor.getWidth(), (int) this.actor.getHeight());
        if (this.background == null) {
            this.pixmap = source;
        } else {
            this.pixmap = new Pixmap(source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888);
            this.pixmap.setColor(this.background);
            this.pixmap.fillRectangle(0, 0, this.pixmap.getWidth(), this.pixmap.getWidth());
            this.pixmap.drawPixmap(source, 0, 0);
            source.dispose();
        }
        fboManager.end();
        stage.disposeFrameBuffer(this.buffer);
        this.buffer = null;
        if (isDrawing) {
            batch.begin();
        }
        batch.setBlendFunction(lastSRC, lastDST);
        return this;
    }

    public Screenshot send(FileHandle target) throws Throwable {
        validatePixmap();
        GLUtils.writePNG(target, this.pixmap);
        return this;
    }

    public Screenshot send(PlatformContentApi contentApi) throws Throwable {
        validatePixmap();
        FileHandle dir = Gdx.files.local("images");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        FileHandle screenshot = dir.child(SCREENSHOT_FILE);
        GLUtils.writePNG(screenshot, this.pixmap);
        contentApi.sendImage(screenshot);
        return this;
    }

    private void validatePixmap() throws IllegalStateException {
        if (this.pixmap == null) {
            throw new IllegalStateException("Has no data for the screenshot to send. Probably, should be invoked take() before usage.");
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.actor = null;
        if (this.buffer != null) {
            this.buffer.dispose();
            this.buffer = null;
        }
        if (this.pixmap != null) {
            this.pixmap.dispose();
            this.pixmap = null;
        }
    }

    public static void setBlendingModeAdd(Batch batch) {
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, 1);
    }

    public static void resetBlendingEffect(Batch batch) {
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }
}

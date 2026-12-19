package mobi.square.lifecycle;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.Viewport;

/* JADX INFO: loaded from: classes2.dex */
public class UIViewport extends Viewport {
    public static final float MIN_ASPECT = 1.7777778f;
    public static final float VIEWPORT_H = 1080.0f;
    public static final float VIEWPORT_W = 1920.0f;

    public UIViewport() {
        setCamera(new OrthographicCamera());
        setWorldWidth(1920.0f);
        setWorldHeight(1080.0f);
    }

    @Override // com.badlogic.gdx.utils.viewport.Viewport
    public void update(int screenWidth, int screenHeight, boolean centerCamera) {
        float screenAspect1 = screenWidth / screenHeight;
        float screenAspect2 = screenHeight / screenWidth;
        if (screenAspect1 > 1.7777778f) {
            setWorldWidth(1080.0f * screenAspect1);
            setWorldHeight(1080.0f);
        } else if (screenAspect1 <= 1.7777778f) {
            setWorldWidth(1920.0f);
            setWorldHeight(1920.0f * screenAspect2);
        }
        setScreenBounds(0, 0, screenWidth, screenHeight);
        apply(centerCamera);
    }
}

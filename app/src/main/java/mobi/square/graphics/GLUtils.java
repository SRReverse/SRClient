package mobi.square.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.ScreenUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

/* JADX INFO: loaded from: classes2.dex */
public final class GLUtils {
    private static final float[] ALPHA_COLORS = new float[256];

    private GLUtils() {
    }

    static {
        Color color = new Color();
        color.r = 1.0f;
        color.g = 1.0f;
        color.b = 1.0f;
        for (int i = 0; i < 256; i++) {
            color.a = i / 255.0f;
            ALPHA_COLORS[i] = color.toFloatBits();
        }
    }

    public static float getAlphaColor(float alpha) {
        if (alpha < 0.0f) {
            alpha = 0.0f;
        } else if (alpha > 1.0f) {
            alpha = 1.0f;
        }
        return ALPHA_COLORS[(int) (255.0f * alpha)];
    }

    public static void glClear() {
        Gdx.gl.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        Gdx.gl.glClear(16384);
    }

    public static void glClear(float r, float g, float b, float a) {
        Gdx.gl.glClearColor(r, g, b, a);
        Gdx.gl.glClear(16384);
    }

    public static void setupGlScissors() {
        Gdx.gl.glScissor(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    public static void glScissorsOn() {
        Gdx.gl.glEnable(GL20.GL_SCISSOR_TEST);
    }

    public static void glScissorsOff() {
        Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
    }

    public static void drawFrameToFile(String fileName, boolean silent) throws Throwable {
        if (fileName == null) {
            throw new IllegalArgumentException("fileName cannot be null");
        }
        if (!fileName.endsWith(".png")) {
            fileName = fileName + ".png";
        }
        FileHandle fileHandle = Gdx.files.absolute(fileName);
        IntBuffer intbuf = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asIntBuffer();
        Gdx.gl.glGetIntegerv(GL20.GL_VIEWPORT, intbuf);
        int x = intbuf.get(0);
        int y = intbuf.get(1);
        int width = intbuf.get(2);
        int height = intbuf.get(3);
        Pixmap pixmap = ScreenUtils.getFrameBufferPixmap(x, y, width, height);
        writePNG(fileHandle, pixmap);
        pixmap.dispose();
        if (!silent) {
            System.out.println(String.format("FrameBuffer (%d, %d, %d, %d) saved to \"%s\"", Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(width), Integer.valueOf(height), fileName));
        }
    }

    public static void drawFrameToFile(String fileName, int x, int y, int width, int height, boolean silent) throws Throwable {
        if (fileName == null) {
            throw new IllegalArgumentException("fileName cannot be null");
        }
        if (!fileName.endsWith(".png")) {
            fileName = fileName + ".png";
        }
        FileHandle fileHandle = Gdx.files.absolute(fileName);
        IntBuffer intbuf = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asIntBuffer();
        Gdx.gl.glGetIntegerv(GL20.GL_VIEWPORT, intbuf);
        Pixmap pixmap = ScreenUtils.getFrameBufferPixmap(x, y, width, height);
        writePNG(fileHandle, pixmap);
        pixmap.dispose();
        if (!silent) {
            System.out.println(String.format("FrameBuffer (%d, %d, %d, %d) had saved to \"%s\"", Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(width), Integer.valueOf(height), fileName));
        }
    }

    public static void writePNG(FileHandle file, Pixmap pixmap) throws Throwable {
        PixmapIO.PNG writer = null;
        try {
            PixmapIO.PNG writer2 = new PixmapIO.PNG((int) (pixmap.getWidth() * pixmap.getHeight() * 1.5f));
            try {
                writer2.setFlipY(true);
                writer2.write(file, pixmap);
                if (writer2 != null) {
                    try {
                        writer2.dispose();
                    } catch (IOException e) {
                        ex = e;
                        throw new GdxRuntimeException("Error writing PNG: " + file, ex);
                    }
                }
            } catch (Throwable th) {
                th = th;
                writer = writer2;
                try {
                    if (writer != null) {
                        writer.dispose();
                    }
                    throw th;
                } catch (IOException e2) {
                    ex = e2;
                    throw new GdxRuntimeException("Error writing PNG: " + file, ex);
                }
            }
        } catch (Throwable th2) {
            th = th2;
        }
    }

    public static void lerp(Color out, Color a, Color b, float progress) {
        out.r = MathUtils.lerp(a.r, b.r, progress);
        out.g = MathUtils.lerp(a.g, b.g, progress);
        out.b = MathUtils.lerp(a.b, b.b, progress);
        out.a = MathUtils.lerp(a.a, b.a, progress);
    }
}

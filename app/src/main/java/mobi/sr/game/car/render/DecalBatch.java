package mobi.sr.game.car.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.EarClippingTriangulator;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.utils.NumberUtils;
import com.badlogic.gdx.utils.ShortArray;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.utils.SquareMathUtils;

/* JADX INFO: loaded from: classes3.dex */
public class DecalBatch {
    static final int VERTEX_SIZE = 7;
    private int blendDstFunc;
    private int blendDstFuncAlpha;
    private int blendSrcFunc;
    private int blendSrcFuncAlpha;
    private boolean blendingDisabled;
    float color;
    private final Matrix4 combinedMatrix;
    boolean drawing;
    int idx;
    private Texture lastCarTexture;
    private Texture lastDecalTexture;
    public int maxSpritesInBatch;
    private Mesh mesh;
    private final Polygon overlap;
    private boolean ownsShader;
    private final Polygon polygon1;
    private final Polygon polygon2;
    private final Matrix4 projectionMatrix;
    private final ShaderProgram shader;
    private final Color tempColor;
    private final Color tempColorA;
    private final Color tempColorB;
    private final Matrix4 transformMatrix;
    private final EarClippingTriangulator triangulator;
    private final float[] v1;
    private final float[] v2;
    final float[] vertices;

    public DecalBatch() {
        this(1000);
    }

    public DecalBatch(int size) {
        this.idx = 0;
        this.drawing = false;
        this.transformMatrix = new Matrix4();
        this.projectionMatrix = new Matrix4();
        this.combinedMatrix = new Matrix4();
        this.blendingDisabled = false;
        this.blendSrcFunc = GL20.GL_SRC_ALPHA;
        this.blendDstFunc = GL20.GL_ONE_MINUS_SRC_ALPHA;
        this.blendSrcFuncAlpha = GL20.GL_SRC_ALPHA;
        this.blendDstFuncAlpha = GL20.GL_ONE_MINUS_SRC_ALPHA;
        this.color = Color.WHITE.toFloatBits();
        this.maxSpritesInBatch = 0;
        if (size > 5460) {
            throw new IllegalArgumentException("Can't have more than 5460 tringles per batch: " + size);
        }
        Mesh.VertexDataType vertexDataType = Mesh.VertexDataType.VertexArray;
        this.mesh = new Mesh(Gdx.gl30 != null ? Mesh.VertexDataType.VertexBufferObjectWithVAO : vertexDataType, false, size * 3, size * 3, new VertexAttribute(1, 2, ShaderProgram.POSITION_ATTRIBUTE), new VertexAttribute(4, 4, ShaderProgram.COLOR_ATTRIBUTE), new VertexAttribute(16, 2, "a_texCoord0"), new VertexAttribute(16, 2, "a_texCoord1"));
        this.projectionMatrix.setToOrtho2D(0.0f, 0.0f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        this.vertices = new float[size * 7 * 3];
        int len = size * 3;
        short[] indices = new short[len];
        for (int i = 0; i < len; i++) {
            indices[i] = (short) i;
        }
        this.mesh.setIndices(indices);
        this.shader = SRGame.getInstance().getShaderDecal();
        this.v1 = new float[8];
        this.v2 = new float[8];
        this.polygon1 = new Polygon();
        this.polygon2 = new Polygon();
        this.overlap = new Polygon();
        this.triangulator = new EarClippingTriangulator();
        this.tempColor = new Color();
        this.tempColorA = new Color();
        this.tempColorB = new Color();
    }

    public void begin() {
        if (this.drawing) {
            throw new IllegalStateException("SpriteBatch.end must be called before begin.");
        }
        Gdx.gl.glDepthMask(false);
        this.shader.begin();
        setupMatrices();
        this.drawing = true;
    }

    public void end() {
        if (!this.drawing) {
            throw new IllegalStateException("begin must be called before end.");
        }
        if (this.idx > 0) {
            flush();
        }
        this.lastCarTexture = null;
        this.lastDecalTexture = null;
        Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
        this.drawing = false;
        GL20 gl = Gdx.gl;
        gl.glDepthMask(true);
        if (isBlendingEnabled()) {
            gl.glDisable(GL20.GL_BLEND);
        }
        this.shader.end();
    }

    public void setColor(Color tint) {
        this.color = tint.toFloatBits();
    }

    public void setColor(float r, float g, float b, float a) {
        int intBits = (((int) (255.0f * a)) << 24) | (((int) (255.0f * b)) << 16) | (((int) (255.0f * g)) << 8) | ((int) (255.0f * r));
        this.color = NumberUtils.intToFloatColor(intBits);
    }

    public void setColor(float color) {
        this.color = color;
    }

    public Color getColor() {
        int intBits = NumberUtils.floatToIntColor(this.color);
        Color color = this.tempColor;
        color.r = (intBits & 255) / 255.0f;
        color.g = ((intBits >>> 8) & 255) / 255.0f;
        color.b = ((intBits >>> 16) & 255) / 255.0f;
        color.a = ((intBits >>> 24) & 255) / 255.0f;
        return color;
    }

    public float getPackedColor() {
        return this.color;
    }

    public void draw(TextureRegion car, TextureRegion decal, float carW, float carH, float decalX, float decalY, float decalW, float decalH, float decalScale, float decalRotation) {
        if (!this.drawing) {
            throw new IllegalStateException("begin must be called before draw.");
        }
        if (car.getTexture() != this.lastCarTexture || decal.getTexture() != this.lastDecalTexture) {
            switchTexture(car.getTexture(), decal.getTexture());
        } else if (this.idx == this.vertices.length) {
            flush();
        }
        this.v1[0] = 0.0f;
        this.v1[1] = 0.0f;
        this.v1[2] = 0.0f;
        this.v1[3] = carH;
        this.v1[4] = carW;
        this.v1[5] = carH;
        this.v1[6] = carW;
        this.v1[7] = 0.0f;
        this.polygon1.setVertices(this.v1);
        float ddx = (decalW * decalScale) - decalW;
        float ddy = (decalH * decalScale) - decalH;
        float dx = decalX - (0.5f * ddx);
        float dy = decalY - (0.5f * ddy);
        float dw = decalW + ddx;
        float dh = decalH + ddy;
        float dcx = dx + (0.5f * dw);
        float dcy = dy + (0.5f * dh);
        float cos = (float) Math.cos(0.017453292f * decalRotation);
        float sin = (float) Math.sin(0.017453292f * decalRotation);
        this.v2[0] = (((dx - dcx) * cos) + dcx) - ((dy - dcy) * sin);
        this.v2[1] = ((dx - dcx) * sin) + dcy + ((dy - dcy) * cos);
        this.v2[2] = (((dx - dcx) * cos) + dcx) - (((dy + dh) - dcy) * sin);
        this.v2[3] = ((dx - dcx) * sin) + dcy + (((dy + dh) - dcy) * cos);
        this.v2[4] = ((((dx + dw) - dcx) * cos) + dcx) - (((dy + dh) - dcy) * sin);
        this.v2[5] = (((dx + dw) - dcx) * sin) + dcy + (((dy + dh) - dcy) * cos);
        this.v2[6] = ((((dx + dw) - dcx) * cos) + dcx) - ((dy - dcy) * sin);
        this.v2[7] = (((dx + dw) - dcx) * sin) + dcy + ((dy - dcy) * cos);
        this.polygon2.setVertices(this.v2);
        float carU1 = car.getU();
        float carU2 = car.getU2();
        float carV1 = car.getV2();
        float carV2 = car.getV();
        float carUW = carU2 - carU1;
        float carVH = carV2 - carV1;
        float decalU1 = decal.getU();
        float decalU2 = decal.getU2();
        float decalV1 = decal.getV2();
        float decalV2 = decal.getV();
        float decalUW = decalU2 - decalU1;
        float decalVH = decalV2 - decalV1;
        if (SquareMathUtils.intersectPolygons(this.polygon1, this.polygon2, this.overlap)) {
            float[] vertices = this.overlap.getTransformedVertices();
            ShortArray triangles = this.triangulator.computeTriangles(vertices);
            float color = this.color;
            int idx = this.idx;
            float lcos = (float) Math.cos(0.017453292f * (-decalRotation));
            float lsin = (float) Math.sin(0.017453292f * (-decalRotation));
            float[] out = this.vertices;
            int i = 0;
            int size = triangles.size;
            while (true) {
                int idx2 = idx;
                if (i < size) {
                    int triangle = triangles.get(i);
                    float vx = vertices[triangle * 2];
                    float vy = vertices[(triangle * 2) + 1];
                    int idx3 = idx2 + 1;
                    out[idx2] = vx;
                    int idx4 = idx3 + 1;
                    out[idx3] = vy;
                    int idx5 = idx4 + 1;
                    out[idx4] = color;
                    int idx6 = idx5 + 1;
                    out[idx5] = ((vx / carW) * carUW) + carU1;
                    int idx7 = idx6 + 1;
                    out[idx6] = ((vy / carH) * carVH) + carV1;
                    float lcdx = (((vx - dcx) * lcos) - ((vy - dcy) * lsin)) + (0.5f * dw);
                    float lcdy = ((vx - dcx) * lsin) + ((vy - dcy) * lcos) + (0.5f * dh);
                    float dtcu = decalU1 + ((lcdx / dw) * decalUW);
                    float dtcv = decalV1 + ((lcdy / dh) * decalVH);
                    if (dtcu < 0.0f) {
                        dtcu = 0.0f;
                    }
                    if (dtcv < 0.0f) {
                        dtcv = 0.0f;
                    }
                    int idx8 = idx7 + 1;
                    out[idx7] = dtcu;
                    idx = idx8 + 1;
                    out[idx8] = dtcv;
                    i++;
                } else {
                    this.idx = idx2;
                    return;
                }
            }
        }
    }

    public void draw(TextureRegion car, TextureRegion decal, float carW, float carH, float decalX, float decalY, float decalW, float decalH, float decalScale, float decalRotation, Color colorA, Color colorB) {
        if (!this.drawing) {
            throw new IllegalStateException("begin must be called before draw.");
        }
        if (car.getTexture() != this.lastCarTexture || decal.getTexture() != this.lastDecalTexture) {
            switchTexture(car.getTexture(), decal.getTexture());
        } else if (this.idx == this.vertices.length) {
            flush();
        }
        float[] v1 = this.v1;
        float[] v2 = this.v2;
        Polygon polygon1 = this.polygon1;
        Polygon polygon2 = this.polygon2;
        Polygon polygon = this.overlap;
        Color color = this.tempColorA;
        Color color2 = this.tempColorB;
        Color tempColor = this.tempColor;
        v1[0] = 0.0f;
        v1[1] = 0.0f;
        v1[2] = 0.0f;
        v1[3] = carH;
        v1[4] = carW;
        v1[5] = carH;
        v1[6] = carW;
        v1[7] = 0.0f;
        polygon1.setVertices(v1);
        float ddx = (decalW * decalScale) - decalW;
        float ddy = (decalH * decalScale) - decalH;
        float dx = decalX - (0.5f * ddx);
        float dy = decalY - (0.5f * ddy);
        float dw = decalW + ddx;
        float dh = decalH + ddy;
        float dcx = dx + (0.5f * dw);
        float dcy = dy + (0.5f * dh);
        float cos = (float) Math.cos(0.017453292f * decalRotation);
        float sin = (float) Math.sin(0.017453292f * decalRotation);
        v2[0] = (((dx - dcx) * cos) + dcx) - ((dy - dcy) * sin);
        v2[1] = ((dx - dcx) * sin) + dcy + ((dy - dcy) * cos);
        v2[2] = (((dx - dcx) * cos) + dcx) - (((dy + dh) - dcy) * sin);
        v2[3] = ((dx - dcx) * sin) + dcy + (((dy + dh) - dcy) * cos);
        v2[4] = ((((dx + dw) - dcx) * cos) + dcx) - (((dy + dh) - dcy) * sin);
        v2[5] = (((dx + dw) - dcx) * sin) + dcy + (((dy + dh) - dcy) * cos);
        v2[6] = ((((dx + dw) - dcx) * cos) + dcx) - ((dy - dcy) * sin);
        v2[7] = (((dx + dw) - dcx) * sin) + dcy + ((dy - dcy) * cos);
        polygon2.setVertices(v2);
        float carU1 = car.getU();
        float carU2 = car.getU2();
        float carV1 = car.getV2();
        float carV2 = car.getV();
        float carUW = carU2 - carU1;
        float carVH = carV2 - carV1;
        float decalU1 = decal.getU();
        float decalU2 = decal.getU2();
        float decalV1 = decal.getV2();
        float decalV2 = decal.getV();
        float decalUW = decalU2 - decalU1;
        float decalVH = decalV2 - decalV1;
        if (SquareMathUtils.intersectPolygons(this.polygon1, this.polygon2, this.overlap)) {
            float[] vertices = this.overlap.getTransformedVertices();
            ShortArray triangles = this.triangulator.computeTriangles(vertices);
            int idx = this.idx;
            float lcos = (float) Math.cos(0.017453292f * (-decalRotation));
            float lsin = (float) Math.sin(0.017453292f * (-decalRotation));
            float[] out = this.vertices;
            int i = 0;
            int size = triangles.size;
            while (true) {
                int idx2 = idx;
                if (i < size) {
                    int triangle = triangles.get(i);
                    float vx = vertices[triangle * 2];
                    float vy = vertices[(triangle * 2) + 1];
                    float lcdx = (((vx - dcx) * lcos) - ((vy - dcy) * lsin)) + (0.5f * dw);
                    float lcdy = ((vx - dcx) * lsin) + ((vy - dcy) * lcos) + (0.5f * dh);
                    float dtcu = decalU1 + ((lcdx / dw) * decalUW);
                    float dtcv = decalV1 + ((lcdy / dh) * decalVH);
                    if (dtcu < 0.0f) {
                        dtcu = 0.0f;
                    }
                    if (dtcv < 0.0f) {
                        dtcv = 0.0f;
                    }
                    GLUtils.lerp(tempColor, colorA, colorB, (dtcv - decalV1) / decalVH);
                    float color3 = tempColor.toFloatBits();
                    int idx3 = idx2 + 1;
                    out[idx2] = vx;
                    int idx4 = idx3 + 1;
                    out[idx3] = vy;
                    int idx5 = idx4 + 1;
                    out[idx4] = color3;
                    int idx6 = idx5 + 1;
                    out[idx5] = ((vx / carW) * carUW) + carU1;
                    int idx7 = idx6 + 1;
                    out[idx6] = ((vy / carH) * carVH) + carV1;
                    int idx8 = idx7 + 1;
                    out[idx7] = dtcu;
                    idx = idx8 + 1;
                    out[idx8] = dtcv;
                    i++;
                } else {
                    this.idx = idx2;
                    return;
                }
            }
        }
    }

    public void flush() {
        if (this.idx != 0) {
            int spritesInBatch = this.idx / 21;
            if (spritesInBatch > this.maxSpritesInBatch) {
                this.maxSpritesInBatch = spritesInBatch;
            }
            int count = spritesInBatch * 3;
            this.lastCarTexture.bind(0);
            this.lastDecalTexture.bind(1);
            Mesh mesh = this.mesh;
            mesh.setVertices(this.vertices, 0, this.idx);
            mesh.getIndicesBuffer().position(0);
            mesh.getIndicesBuffer().limit(count);
            if (this.blendingDisabled) {
                Gdx.gl.glDisable(GL20.GL_BLEND);
            } else {
                Gdx.gl.glEnable(GL20.GL_BLEND);
                Gdx.gl.glBlendFuncSeparate(this.blendSrcFunc, this.blendDstFunc, this.blendSrcFuncAlpha, this.blendDstFuncAlpha);
            }
            mesh.render(this.shader, 4, 0, count);
            this.idx = 0;
        }
    }

    public void disableBlending() {
        if (!this.blendingDisabled) {
            flush();
            this.blendingDisabled = true;
        }
    }

    public void enableBlending() {
        if (this.blendingDisabled) {
            flush();
            this.blendingDisabled = false;
        }
    }

    public void setBlendFunction(int srcFunc, int dstFunc, int srcFuncAlpha, int dstFuncAlpha) {
        if (this.blendSrcFunc != srcFunc || this.blendDstFunc != dstFunc || this.blendDstFuncAlpha != srcFuncAlpha || this.blendDstFuncAlpha != dstFuncAlpha) {
            flush();
            this.blendSrcFunc = srcFunc;
            this.blendDstFunc = dstFunc;
            this.blendSrcFuncAlpha = srcFuncAlpha;
            this.blendDstFuncAlpha = dstFuncAlpha;
        }
    }

    public int getBlendSrcFunc() {
        return this.blendSrcFunc;
    }

    public int getBlendDstFunc() {
        return this.blendDstFunc;
    }

    public int getBlendSrcFuncAlpha() {
        return this.blendSrcFuncAlpha;
    }

    public int getBlendDstFuncAlpha() {
        return this.blendDstFuncAlpha;
    }

    public void dispose() {
        this.mesh.dispose();
        if (this.ownsShader && this.shader != null) {
            this.shader.dispose();
        }
    }

    public Matrix4 getProjectionMatrix() {
        return this.projectionMatrix;
    }

    public Matrix4 getTransformMatrix() {
        return this.transformMatrix;
    }

    public void setProjectionMatrix(Matrix4 projection) {
        if (this.drawing) {
            flush();
        }
        this.projectionMatrix.set(projection);
        if (this.drawing) {
            setupMatrices();
        }
    }

    public void setTransformMatrix(Matrix4 transform) {
        if (this.drawing) {
            flush();
        }
        this.transformMatrix.set(transform);
        if (this.drawing) {
            setupMatrices();
        }
    }

    private void setupMatrices() {
        this.combinedMatrix.set(this.projectionMatrix).mul(this.transformMatrix);
        this.shader.setUniformMatrix("u_projTrans".intern(), this.combinedMatrix);
        this.shader.setUniformi("u_texture0".intern(), 0);
        this.shader.setUniformi("u_texture1".intern(), 1);
    }

    protected void switchTexture(Texture carTexture, Texture decalTexture) {
        flush();
        this.lastCarTexture = carTexture;
        this.lastDecalTexture = decalTexture;
    }

    public ShaderProgram getShader() {
        return this.shader;
    }

    public boolean isBlendingEnabled() {
        return !this.blendingDisabled;
    }

    public boolean isDrawing() {
        return this.drawing;
    }
}

package mobi.sr.game.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.g2d.BlendFunc;
import com.badlogic.gdx.graphics.g2d.IBlendFunc;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.NumberUtils;
import com.badlogic.gdx.utils.Pools;

/* JADX INFO: loaded from: classes3.dex */
public class MultiTextureBatch implements IBlendFunc {
    static final int VERTEX_SIZE = 7;
    private int blendDstFunc;
    private int blendDstFuncAlpha;
    private Array<BlendFunc> blendFuncStack;
    private int blendSrcFunc;
    private int blendSrcFuncAlpha;
    private boolean blendingDisabled;
    float color;
    private final Matrix4 combinedMatrix;
    boolean drawing;
    int idx;
    private Texture lastTexture0;
    private Texture lastTexture1;
    public int maxSpritesInBatch;
    private Mesh mesh;
    private final Matrix4 projectionMatrix;
    private ShaderProgram shader;
    private Color tempColor;
    private final Matrix4 transformMatrix;
    final float[] vertices;

    public MultiTextureBatch() {
        this(1000);
    }

    public MultiTextureBatch(int size) {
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
        this.tempColor = new Color(1.0f, 1.0f, 1.0f, 1.0f);
        this.maxSpritesInBatch = 0;
        if (size > 5460) {
            throw new IllegalArgumentException("Can't have more than 5460 tringles per batch: " + size);
        }
        Mesh.VertexDataType vertexDataType = Mesh.VertexDataType.VertexArray;
        this.mesh = new Mesh(Gdx.gl30 != null ? Mesh.VertexDataType.VertexBufferObjectWithVAO : vertexDataType, false, size * 4, size * 6, new VertexAttribute(1, 2, ShaderProgram.POSITION_ATTRIBUTE), new VertexAttribute(4, 4, ShaderProgram.COLOR_ATTRIBUTE), new VertexAttribute(16, 2, "a_texCoord0"), new VertexAttribute(16, 2, "a_texCoord1"));
        this.projectionMatrix.setToOrtho2D(0.0f, 0.0f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        this.vertices = new float[size * 7 * 4];
        int len = size * 6;
        short[] indices = new short[len];
        short j = 0;
        int i = 0;
        while (i < len) {
            indices[i] = j;
            indices[i + 1] = (short) (j + 1);
            indices[i + 2] = (short) (j + 2);
            indices[i + 3] = (short) (j + 2);
            indices[i + 4] = (short) (j + 3);
            indices[i + 5] = j;
            i += 6;
            j = (short) (j + 4);
        }
        this.mesh.setIndices(indices);
        this.mesh.setIndices(indices);
        this.shader = null;
        this.blendFuncStack = new Array<>();
    }

    public void begin() {
        if (this.drawing) {
            throw new IllegalStateException("SpriteBatch.end must be called before begin.");
        }
        if (this.shader == null) {
            throw new IllegalStateException("shader is not set");
        }
        Gdx.gl.glDepthMask(false);
        this.shader.begin();
        setupMatrices();
        this.drawing = true;
    }

    public void draw(TextureRegion region0, TextureRegion region1, float x, float y, float width, float height) {
        if (!this.drawing) {
            throw new IllegalStateException("begin must be called before draw.");
        }
        float[] vertices = this.vertices;
        Texture texture0 = region0.getTexture();
        Texture texture1 = region1.getTexture();
        if (texture0 != this.lastTexture0 || texture1 != this.lastTexture1) {
            switchTexture(texture0, texture1);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float fx2 = x + width;
        float fy2 = y + height;
        float r0u = region0.getU();
        float r0v = region0.getV2();
        float r0u2 = region0.getU2();
        float r0v2 = region0.getV();
        float r1u = region1.getU();
        float r1v = region1.getV2();
        float r1u2 = region1.getU2();
        float r1v2 = region1.getV();
        float color = this.color;
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x;
        int idx3 = idx2 + 1;
        vertices[idx2] = y;
        int idx4 = idx3 + 1;
        vertices[idx3] = color;
        int idx5 = idx4 + 1;
        vertices[idx4] = r0u;
        int idx6 = idx5 + 1;
        vertices[idx5] = r0v;
        int idx7 = idx6 + 1;
        vertices[idx6] = r1u;
        int idx8 = idx7 + 1;
        vertices[idx7] = r1v;
        int idx9 = idx8 + 1;
        vertices[idx8] = x;
        int idx10 = idx9 + 1;
        vertices[idx9] = fy2;
        int idx11 = idx10 + 1;
        vertices[idx10] = color;
        int idx12 = idx11 + 1;
        vertices[idx11] = r0u;
        int idx13 = idx12 + 1;
        vertices[idx12] = r0v2;
        int idx14 = idx13 + 1;
        vertices[idx13] = r1u;
        int idx15 = idx14 + 1;
        vertices[idx14] = r1v2;
        int idx16 = idx15 + 1;
        vertices[idx15] = fx2;
        int idx17 = idx16 + 1;
        vertices[idx16] = fy2;
        int idx18 = idx17 + 1;
        vertices[idx17] = color;
        int idx19 = idx18 + 1;
        vertices[idx18] = r0u2;
        int idx20 = idx19 + 1;
        vertices[idx19] = r0v2;
        int idx21 = idx20 + 1;
        vertices[idx20] = r1u2;
        int idx22 = idx21 + 1;
        vertices[idx21] = r1v2;
        int idx23 = idx22 + 1;
        vertices[idx22] = fx2;
        int idx24 = idx23 + 1;
        vertices[idx23] = y;
        int idx25 = idx24 + 1;
        vertices[idx24] = color;
        int idx26 = idx25 + 1;
        vertices[idx25] = r0u2;
        int idx27 = idx26 + 1;
        vertices[idx26] = r0v;
        int idx28 = idx27 + 1;
        vertices[idx27] = r1u2;
        vertices[idx28] = r1v;
        this.idx = idx28 + 1;
    }

    public void end() {
        if (!this.drawing) {
            throw new IllegalStateException("begin must be called before end.");
        }
        if (this.idx > 0) {
            flush();
        }
        this.lastTexture0 = null;
        this.lastTexture1 = null;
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

    public void flush() {
        if (this.idx != 0) {
            int spritesInBatch = this.idx / 28;
            if (spritesInBatch > this.maxSpritesInBatch) {
                this.maxSpritesInBatch = spritesInBatch;
            }
            int count = spritesInBatch * 6;
            this.lastTexture0.bind(0);
            this.lastTexture1.bind(1);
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

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public void disableBlending() {
        if (!this.blendingDisabled) {
            flush();
            this.blendingDisabled = true;
        }
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public void enableBlending() {
        if (this.blendingDisabled) {
            flush();
            this.blendingDisabled = false;
        }
    }

    private boolean checkAlphaFunc(int srcFunc, int srcFuncAlpha, int dstFunc, int dstFuncAlpha) {
        return this.blendSrcFunc == srcFunc && this.blendSrcFuncAlpha == srcFuncAlpha && this.blendDstFunc == dstFunc && this.blendDstFuncAlpha == dstFuncAlpha;
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public void setBlendFunction(int srcFunc, int srcFuncAlpha, int dstFunc, int dstFuncAlpha) {
        if (!checkAlphaFunc(srcFunc, srcFuncAlpha, dstFunc, dstFuncAlpha)) {
            flush();
            this.blendSrcFunc = srcFunc;
            this.blendSrcFuncAlpha = srcFuncAlpha;
            this.blendDstFunc = dstFunc;
            this.blendDstFuncAlpha = dstFuncAlpha;
        }
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public int getBlendSrcFunc() {
        return this.blendSrcFunc;
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public int getBlendDstFunc() {
        return this.blendDstFunc;
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public int getBlendSrcFuncAlpha() {
        return this.blendSrcFuncAlpha;
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public int getBlendDstFuncAlpha() {
        return this.blendDstFuncAlpha;
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public void setBlendFunction(BlendFunc blendFunc) {
        setBlendFunction(blendFunc.srcFunc, blendFunc.srcFuncAlpha, blendFunc.dstFunc, blendFunc.dstFuncAlpha);
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public void pushBlendFunc() {
        BlendFunc blendFunc = (BlendFunc) Pools.obtain(BlendFunc.class);
        blendFunc.srcFunc = this.blendSrcFunc;
        blendFunc.srcFuncAlpha = this.blendSrcFuncAlpha;
        blendFunc.dstFunc = this.blendDstFunc;
        blendFunc.dstFuncAlpha = this.blendDstFuncAlpha;
        this.blendFuncStack.add(blendFunc);
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public void popBlendFunc() {
        BlendFunc blendFunc = this.blendFuncStack.pop();
        setBlendFunction(blendFunc.srcFunc, blendFunc.srcFuncAlpha, blendFunc.dstFunc, blendFunc.dstFuncAlpha);
        Pools.free(blendFunc);
    }

    public void dispose() {
        this.mesh.dispose();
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
        this.shader.setUniformMatrix("u_projTrans", this.combinedMatrix);
        this.shader.setUniformi("u_texture0", 0);
        this.shader.setUniformi("u_texture1", 1);
    }

    protected void switchTexture(Texture texture0, Texture texture1) {
        flush();
        this.lastTexture0 = texture0;
        this.lastTexture1 = texture1;
    }

    public ShaderProgram getShader() {
        return this.shader;
    }

    public void setShader(ShaderProgram shader) {
        if (this.drawing) {
            flush();
            if (this.shader != null) {
                this.shader.end();
            }
        }
        this.shader = shader;
        if (this.drawing) {
            if (shader == null) {
                throw new IllegalArgumentException("shader cannot be null in drawing time");
            }
            this.shader.begin();
            setupMatrices();
        }
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public boolean isBlendingEnabled() {
        return !this.blendingDisabled;
    }

    public boolean isDrawing() {
        return this.drawing;
    }
}

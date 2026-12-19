package com.badlogic.gdx.graphics.g2d;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Affine2;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.NumberUtils;
import com.badlogic.gdx.utils.Pools;

/* JADX INFO: loaded from: classes.dex */
public class StageBatch implements ExtendedBatch {
    private int blendDstFunc;
    private int blendDstFuncAlpha;
    private Array<BlendFunc> blendFuncStack;
    private int blendSrcFunc;
    private int blendSrcFuncAlpha;
    private boolean blendingDisabled;
    float color;
    private final Matrix4 combinedMatrix;
    private ShaderProgram customShader;
    private ShaderProgram distanceFieldShader;
    boolean drawing;
    int idx;
    float invTexHeight;
    float invTexWidth;
    Texture lastTexture;
    public int maxSpritesInBatch;
    private Mesh mesh;
    private boolean ownsShader;
    private final Matrix4 projectionMatrix;
    public int renderCalls;
    private final ShaderProgram shader;
    private Color tempColor;
    public int totalRenderCalls;
    private final Matrix4 transformMatrix;
    final float[] vertices;

    @Deprecated
    public static Mesh.VertexDataType defaultVertexDataType = Mesh.VertexDataType.VertexArray;

    public StageBatch() {
        this(1000, null);
    }

    public StageBatch(int size) {
        this(size, null);
    }

    public StageBatch(int size, ShaderProgram defaultShader) {
        this.idx = 0;
        this.lastTexture = null;
        this.invTexWidth = 0.0f;
        this.invTexHeight = 0.0f;
        this.drawing = false;
        this.transformMatrix = new Matrix4();
        this.projectionMatrix = new Matrix4();
        this.combinedMatrix = new Matrix4();
        this.blendingDisabled = false;
        this.blendSrcFunc = GL20.GL_SRC_ALPHA;
        this.blendSrcFuncAlpha = GL20.GL_SRC_ALPHA;
        this.blendDstFunc = GL20.GL_ONE_MINUS_SRC_ALPHA;
        this.blendDstFuncAlpha = GL20.GL_ONE_MINUS_SRC_ALPHA;
        this.customShader = null;
        this.color = Color.WHITE.toFloatBits();
        this.tempColor = new Color(1.0f, 1.0f, 1.0f, 1.0f);
        this.renderCalls = 0;
        this.totalRenderCalls = 0;
        this.maxSpritesInBatch = 0;
        if (size > 5460) {
            throw new IllegalArgumentException("Can't have more than 5460 sprites per batch: " + size);
        }
        Mesh.VertexDataType vertexDataType = Gdx.gl30 != null ? Mesh.VertexDataType.VertexBufferObjectWithVAO : defaultVertexDataType;
        this.mesh = new Mesh(vertexDataType, false, size * 4, size * 6, new VertexAttribute(1, 2, ShaderProgram.POSITION_ATTRIBUTE), new VertexAttribute(4, 4, ShaderProgram.COLOR_ATTRIBUTE), new VertexAttribute(16, 2, "a_texCoord0"));
        this.projectionMatrix.setToOrtho2D(0.0f, 0.0f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        this.vertices = new float[size * 20];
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
        if (defaultShader == null) {
            this.shader = createDefaultShader();
            this.ownsShader = true;
        } else {
            this.shader = defaultShader;
        }
        this.distanceFieldShader = DistanceFieldFont.createDistanceFieldShader();
        this.blendFuncStack = new Array<>();
    }

    public static ShaderProgram createDefaultShader() {
        ShaderProgram shader = new ShaderProgram("attribute vec4 a_position;\nattribute vec4 a_color;\nattribute vec2 a_texCoord0;\nuniform mat4 u_projTrans;\nvarying vec4 v_color;\nvarying vec2 v_texCoords;\n\nvoid main()\n{\n   v_color = a_color;\n   v_color.a = v_color.a * (255.0/254.0);\n   v_texCoords = a_texCoord0;\n   gl_Position =  u_projTrans * a_position;\n}\n", "#ifdef GL_ES\n#define LOWP lowp\nprecision mediump float;\n#else\n#define LOWP \n#endif\nvarying LOWP vec4 v_color;\nvarying vec2 v_texCoords;\nuniform sampler2D u_texture;\nvoid main()\n{\n  gl_FragColor = v_color * texture2D(u_texture, v_texCoords);\n}");
        if (shader.isCompiled()) {
            return shader;
        }
        throw new IllegalArgumentException("Error compiling shader: " + shader.getLog());
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void begin() {
        if (this.drawing) {
            throw new IllegalStateException("SpriteBatch.end must be called before begin.");
        }
        this.renderCalls = 0;
        Gdx.gl.glDepthMask(false);
        if (this.customShader != null) {
            this.customShader.begin();
        } else {
            this.shader.begin();
        }
        setupMatrices();
        this.drawing = true;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void end() {
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before end.");
        }
        if (this.idx > 0) {
            flush();
        }
        this.lastTexture = null;
        this.drawing = false;
        GL20 gl = Gdx.gl;
        gl.glDepthMask(true);
        if (isBlendingEnabled()) {
            gl.glDisable(GL20.GL_BLEND);
        }
        if (this.customShader != null) {
            this.customShader.end();
        } else {
            this.shader.end();
        }
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void setColor(Color tint) {
        this.color = tint.toFloatBits();
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void setColor(float r, float g, float b, float a) {
        int intBits = (((int) (255.0f * a)) << 24) | (((int) (255.0f * b)) << 16) | (((int) (255.0f * g)) << 8) | ((int) (255.0f * r));
        this.color = NumberUtils.intToFloatColor(intBits);
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void setColor(float color) {
        this.color = color;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public Color getColor() {
        int intBits = NumberUtils.floatToIntColor(this.color);
        Color color = this.tempColor;
        color.r = (intBits & 255) / 255.0f;
        color.g = ((intBits >>> 8) & 255) / 255.0f;
        color.b = ((intBits >>> 16) & 255) / 255.0f;
        color.a = ((intBits >>> 24) & 255) / 255.0f;
        return color;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public float getPackedColor() {
        return this.color;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(Texture texture, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation, int srcX, int srcY, int srcWidth, int srcHeight, boolean flipX, boolean flipY) {
        float x1;
        float y1;
        float x2;
        float y2;
        float x3;
        float y3;
        float x4;
        float y4;
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        float[] vertices = this.vertices;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float worldOriginX = x + originX;
        float worldOriginY = y + originY;
        float fx = -originX;
        float fy = -originY;
        float fx2 = width - originX;
        float fy2 = height - originY;
        if (scaleX != 1.0f || scaleY != 1.0f) {
            fx *= scaleX;
            fy *= scaleY;
            fx2 *= scaleX;
            fy2 *= scaleY;
        }
        float p1x = fx;
        float p1y = fy;
        float p2x = fx;
        float p2y = fy2;
        float p3x = fx2;
        float p3y = fy2;
        float p4x = fx2;
        float p4y = fy;
        if (rotation != 0.0f) {
            float cos = MathUtils.cosDeg(rotation);
            float sin = MathUtils.sinDeg(rotation);
            x1 = (cos * p1x) - (sin * p1y);
            y1 = (sin * p1x) + (cos * p1y);
            x2 = (cos * p2x) - (sin * p2y);
            y2 = (sin * p2x) + (cos * p2y);
            x3 = (cos * p3x) - (sin * p3y);
            y3 = (sin * p3x) + (cos * p3y);
            x4 = x1 + (x3 - x2);
            y4 = y3 - (y2 - y1);
        } else {
            x1 = p1x;
            y1 = p1y;
            x2 = p2x;
            y2 = p2y;
            x3 = p3x;
            y3 = p3y;
            x4 = p4x;
            y4 = p4y;
        }
        float x5 = x1 + worldOriginX;
        float y5 = y1 + worldOriginY;
        float x6 = x2 + worldOriginX;
        float y6 = y2 + worldOriginY;
        float x7 = x3 + worldOriginX;
        float y7 = y3 + worldOriginY;
        float x8 = x4 + worldOriginX;
        float y8 = y4 + worldOriginY;
        float u = srcX * this.invTexWidth;
        float v = (srcY + srcHeight) * this.invTexHeight;
        float u2 = (srcX + srcWidth) * this.invTexWidth;
        float v2 = srcY * this.invTexHeight;
        if (flipX) {
            u = u2;
            u2 = u;
        }
        if (flipY) {
            v = v2;
            v2 = v;
        }
        float color = this.color;
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x5;
        int idx3 = idx2 + 1;
        vertices[idx2] = y5;
        int idx4 = idx3 + 1;
        vertices[idx3] = color;
        int idx5 = idx4 + 1;
        vertices[idx4] = u;
        int idx6 = idx5 + 1;
        vertices[idx5] = v;
        int idx7 = idx6 + 1;
        vertices[idx6] = x6;
        int idx8 = idx7 + 1;
        vertices[idx7] = y6;
        int idx9 = idx8 + 1;
        vertices[idx8] = color;
        int idx10 = idx9 + 1;
        vertices[idx9] = u;
        int idx11 = idx10 + 1;
        vertices[idx10] = v2;
        int idx12 = idx11 + 1;
        vertices[idx11] = x7;
        int idx13 = idx12 + 1;
        vertices[idx12] = y7;
        int idx14 = idx13 + 1;
        vertices[idx13] = color;
        int idx15 = idx14 + 1;
        vertices[idx14] = u2;
        int idx16 = idx15 + 1;
        vertices[idx15] = v2;
        int idx17 = idx16 + 1;
        vertices[idx16] = x8;
        int idx18 = idx17 + 1;
        vertices[idx17] = y8;
        int idx19 = idx18 + 1;
        vertices[idx18] = color;
        int idx20 = idx19 + 1;
        vertices[idx19] = u2;
        vertices[idx20] = v;
        this.idx = idx20 + 1;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(Texture texture, float x, float y, float width, float height, int srcX, int srcY, int srcWidth, int srcHeight, boolean flipX, boolean flipY) {
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        float[] vertices = this.vertices;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float u = srcX * this.invTexWidth;
        float v = (srcY + srcHeight) * this.invTexHeight;
        float u2 = (srcX + srcWidth) * this.invTexWidth;
        float v2 = srcY * this.invTexHeight;
        float fx2 = x + width;
        float fy2 = y + height;
        if (flipX) {
            u = u2;
            u2 = u;
        }
        if (flipY) {
            v = v2;
            v2 = v;
        }
        float color = this.color;
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x;
        int idx3 = idx2 + 1;
        vertices[idx2] = y;
        int idx4 = idx3 + 1;
        vertices[idx3] = color;
        int idx5 = idx4 + 1;
        vertices[idx4] = u;
        int idx6 = idx5 + 1;
        vertices[idx5] = v;
        int idx7 = idx6 + 1;
        vertices[idx6] = x;
        int idx8 = idx7 + 1;
        vertices[idx7] = fy2;
        int idx9 = idx8 + 1;
        vertices[idx8] = color;
        int idx10 = idx9 + 1;
        vertices[idx9] = u;
        int idx11 = idx10 + 1;
        vertices[idx10] = v2;
        int idx12 = idx11 + 1;
        vertices[idx11] = fx2;
        int idx13 = idx12 + 1;
        vertices[idx12] = fy2;
        int idx14 = idx13 + 1;
        vertices[idx13] = color;
        int idx15 = idx14 + 1;
        vertices[idx14] = u2;
        int idx16 = idx15 + 1;
        vertices[idx15] = v2;
        int idx17 = idx16 + 1;
        vertices[idx16] = fx2;
        int idx18 = idx17 + 1;
        vertices[idx17] = y;
        int idx19 = idx18 + 1;
        vertices[idx18] = color;
        int idx20 = idx19 + 1;
        vertices[idx19] = u2;
        vertices[idx20] = v;
        this.idx = idx20 + 1;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(Texture texture, float x, float y, int srcX, int srcY, int srcWidth, int srcHeight) {
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        float[] vertices = this.vertices;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float u = srcX * this.invTexWidth;
        float v = (srcY + srcHeight) * this.invTexHeight;
        float u2 = (srcX + srcWidth) * this.invTexWidth;
        float v2 = srcY * this.invTexHeight;
        float fx2 = x + srcWidth;
        float fy2 = y + srcHeight;
        float color = this.color;
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x;
        int idx3 = idx2 + 1;
        vertices[idx2] = y;
        int idx4 = idx3 + 1;
        vertices[idx3] = color;
        int idx5 = idx4 + 1;
        vertices[idx4] = u;
        int idx6 = idx5 + 1;
        vertices[idx5] = v;
        int idx7 = idx6 + 1;
        vertices[idx6] = x;
        int idx8 = idx7 + 1;
        vertices[idx7] = fy2;
        int idx9 = idx8 + 1;
        vertices[idx8] = color;
        int idx10 = idx9 + 1;
        vertices[idx9] = u;
        int idx11 = idx10 + 1;
        vertices[idx10] = v2;
        int idx12 = idx11 + 1;
        vertices[idx11] = fx2;
        int idx13 = idx12 + 1;
        vertices[idx12] = fy2;
        int idx14 = idx13 + 1;
        vertices[idx13] = color;
        int idx15 = idx14 + 1;
        vertices[idx14] = u2;
        int idx16 = idx15 + 1;
        vertices[idx15] = v2;
        int idx17 = idx16 + 1;
        vertices[idx16] = fx2;
        int idx18 = idx17 + 1;
        vertices[idx17] = y;
        int idx19 = idx18 + 1;
        vertices[idx18] = color;
        int idx20 = idx19 + 1;
        vertices[idx19] = u2;
        vertices[idx20] = v;
        this.idx = idx20 + 1;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(Texture texture, float x, float y, float width, float height, float u, float v, float u2, float v2) {
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        float[] vertices = this.vertices;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float fx2 = x + width;
        float fy2 = y + height;
        float color = this.color;
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x;
        int idx3 = idx2 + 1;
        vertices[idx2] = y;
        int idx4 = idx3 + 1;
        vertices[idx3] = color;
        int idx5 = idx4 + 1;
        vertices[idx4] = u;
        int idx6 = idx5 + 1;
        vertices[idx5] = v;
        int idx7 = idx6 + 1;
        vertices[idx6] = x;
        int idx8 = idx7 + 1;
        vertices[idx7] = fy2;
        int idx9 = idx8 + 1;
        vertices[idx8] = color;
        int idx10 = idx9 + 1;
        vertices[idx9] = u;
        int idx11 = idx10 + 1;
        vertices[idx10] = v2;
        int idx12 = idx11 + 1;
        vertices[idx11] = fx2;
        int idx13 = idx12 + 1;
        vertices[idx12] = fy2;
        int idx14 = idx13 + 1;
        vertices[idx13] = color;
        int idx15 = idx14 + 1;
        vertices[idx14] = u2;
        int idx16 = idx15 + 1;
        vertices[idx15] = v2;
        int idx17 = idx16 + 1;
        vertices[idx16] = fx2;
        int idx18 = idx17 + 1;
        vertices[idx17] = y;
        int idx19 = idx18 + 1;
        vertices[idx18] = color;
        int idx20 = idx19 + 1;
        vertices[idx19] = u2;
        vertices[idx20] = v;
        this.idx = idx20 + 1;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(Texture texture, float x, float y) {
        draw(texture, x, y, texture.getWidth(), texture.getHeight());
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(Texture texture, float x, float y, float width, float height) {
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        float[] vertices = this.vertices;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float fx2 = x + width;
        float fy2 = y + height;
        float color = this.color;
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x;
        int idx3 = idx2 + 1;
        vertices[idx2] = y;
        int idx4 = idx3 + 1;
        vertices[idx3] = color;
        int idx5 = idx4 + 1;
        vertices[idx4] = 0.0f;
        int idx6 = idx5 + 1;
        vertices[idx5] = 1.0f;
        int idx7 = idx6 + 1;
        vertices[idx6] = x;
        int idx8 = idx7 + 1;
        vertices[idx7] = fy2;
        int idx9 = idx8 + 1;
        vertices[idx8] = color;
        int idx10 = idx9 + 1;
        vertices[idx9] = 0.0f;
        int idx11 = idx10 + 1;
        vertices[idx10] = 0.0f;
        int idx12 = idx11 + 1;
        vertices[idx11] = fx2;
        int idx13 = idx12 + 1;
        vertices[idx12] = fy2;
        int idx14 = idx13 + 1;
        vertices[idx13] = color;
        int idx15 = idx14 + 1;
        vertices[idx14] = 1.0f;
        int idx16 = idx15 + 1;
        vertices[idx15] = 0.0f;
        int idx17 = idx16 + 1;
        vertices[idx16] = fx2;
        int idx18 = idx17 + 1;
        vertices[idx17] = y;
        int idx19 = idx18 + 1;
        vertices[idx18] = color;
        int idx20 = idx19 + 1;
        vertices[idx19] = 1.0f;
        vertices[idx20] = 1.0f;
        this.idx = idx20 + 1;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(Texture texture, float[] spriteVertices, int offset, int count) {
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        int verticesLength = this.vertices.length;
        int remainingVertices = verticesLength;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else {
            remainingVertices -= this.idx;
            if (remainingVertices == 0) {
                flush();
                remainingVertices = verticesLength;
            }
        }
        int copyCount = Math.min(remainingVertices, count);
        System.arraycopy(spriteVertices, offset, this.vertices, this.idx, copyCount);
        this.idx += copyCount;
        int count2 = count - copyCount;
        while (count2 > 0) {
            offset += copyCount;
            flush();
            copyCount = Math.min(verticesLength, count2);
            System.arraycopy(spriteVertices, offset, this.vertices, 0, copyCount);
            this.idx += copyCount;
            count2 -= copyCount;
        }
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(TextureRegion region, float x, float y) {
        draw(region, x, y, region.getRegionWidth(), region.getRegionHeight());
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(TextureRegion region, float x, float y, float width, float height) {
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        float[] vertices = this.vertices;
        Texture texture = region.texture;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float fx2 = x + width;
        float fy2 = y + height;
        float u = region.u;
        float v = region.v2;
        float u2 = region.u2;
        float v2 = region.v;
        float color = this.color;
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x;
        int idx3 = idx2 + 1;
        vertices[idx2] = y;
        int idx4 = idx3 + 1;
        vertices[idx3] = color;
        int idx5 = idx4 + 1;
        vertices[idx4] = u;
        int idx6 = idx5 + 1;
        vertices[idx5] = v;
        int idx7 = idx6 + 1;
        vertices[idx6] = x;
        int idx8 = idx7 + 1;
        vertices[idx7] = fy2;
        int idx9 = idx8 + 1;
        vertices[idx8] = color;
        int idx10 = idx9 + 1;
        vertices[idx9] = u;
        int idx11 = idx10 + 1;
        vertices[idx10] = v2;
        int idx12 = idx11 + 1;
        vertices[idx11] = fx2;
        int idx13 = idx12 + 1;
        vertices[idx12] = fy2;
        int idx14 = idx13 + 1;
        vertices[idx13] = color;
        int idx15 = idx14 + 1;
        vertices[idx14] = u2;
        int idx16 = idx15 + 1;
        vertices[idx15] = v2;
        int idx17 = idx16 + 1;
        vertices[idx16] = fx2;
        int idx18 = idx17 + 1;
        vertices[idx17] = y;
        int idx19 = idx18 + 1;
        vertices[idx18] = color;
        int idx20 = idx19 + 1;
        vertices[idx19] = u2;
        vertices[idx20] = v;
        this.idx = idx20 + 1;
    }

    @Override // com.badlogic.gdx.graphics.g2d.ExtendedBatch
    public void draw(TextureRegion region, float x, float y, float width, float height, Color colorA, Color colorB, boolean horizontal) {
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        if (colorA == null) {
            throw new IllegalArgumentException("colorA cannot be null");
        }
        if (colorB == null) {
            throw new IllegalArgumentException("colorB cannot be null");
        }
        float[] vertices = this.vertices;
        Texture texture = region.texture;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float fx2 = x + width;
        float fy2 = y + height;
        float u = region.u;
        float v = region.v2;
        float u2 = region.u2;
        float v2 = region.v;
        float ca = colorA.toFloatBits();
        float cb = colorB.toFloatBits();
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x;
        int idx3 = idx2 + 1;
        vertices[idx2] = y;
        int idx4 = idx3 + 1;
        vertices[idx3] = ca;
        int idx5 = idx4 + 1;
        vertices[idx4] = u;
        int idx6 = idx5 + 1;
        vertices[idx5] = v;
        int idx7 = idx6 + 1;
        vertices[idx6] = x;
        int idx8 = idx7 + 1;
        vertices[idx7] = fy2;
        int idx9 = idx8 + 1;
        vertices[idx8] = horizontal ? ca : cb;
        int idx10 = idx9 + 1;
        vertices[idx9] = u;
        int idx11 = idx10 + 1;
        vertices[idx10] = v2;
        int idx12 = idx11 + 1;
        vertices[idx11] = fx2;
        int idx13 = idx12 + 1;
        vertices[idx12] = fy2;
        int idx14 = idx13 + 1;
        vertices[idx13] = cb;
        int idx15 = idx14 + 1;
        vertices[idx14] = u2;
        int idx16 = idx15 + 1;
        vertices[idx15] = v2;
        int idx17 = idx16 + 1;
        vertices[idx16] = fx2;
        int idx18 = idx17 + 1;
        vertices[idx17] = y;
        int idx19 = idx18 + 1;
        if (!horizontal) {
            cb = ca;
        }
        vertices[idx18] = cb;
        int idx20 = idx19 + 1;
        vertices[idx19] = u2;
        vertices[idx20] = v;
        this.idx = idx20 + 1;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(TextureRegion region, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation) {
        float x1;
        float y1;
        float x2;
        float y2;
        float x3;
        float y3;
        float x4;
        float y4;
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        float[] vertices = this.vertices;
        Texture texture = region.texture;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float worldOriginX = x + originX;
        float worldOriginY = y + originY;
        float fx = -originX;
        float fy = -originY;
        float fx2 = width - originX;
        float fy2 = height - originY;
        if (scaleX != 1.0f || scaleY != 1.0f) {
            fx *= scaleX;
            fy *= scaleY;
            fx2 *= scaleX;
            fy2 *= scaleY;
        }
        float p1x = fx;
        float p1y = fy;
        float p2x = fx;
        float p2y = fy2;
        float p3x = fx2;
        float p3y = fy2;
        float p4x = fx2;
        float p4y = fy;
        if (rotation != 0.0f) {
            float cos = MathUtils.cosDeg(rotation);
            float sin = MathUtils.sinDeg(rotation);
            x1 = (cos * p1x) - (sin * p1y);
            y1 = (sin * p1x) + (cos * p1y);
            x2 = (cos * p2x) - (sin * p2y);
            y2 = (sin * p2x) + (cos * p2y);
            x3 = (cos * p3x) - (sin * p3y);
            y3 = (sin * p3x) + (cos * p3y);
            x4 = x1 + (x3 - x2);
            y4 = y3 - (y2 - y1);
        } else {
            x1 = p1x;
            y1 = p1y;
            x2 = p2x;
            y2 = p2y;
            x3 = p3x;
            y3 = p3y;
            x4 = p4x;
            y4 = p4y;
        }
        float u = region.u;
        float v = region.v2;
        float u2 = region.u2;
        float v2 = region.v;
        float color = this.color;
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x1 + worldOriginX;
        int idx3 = idx2 + 1;
        vertices[idx2] = y1 + worldOriginY;
        int idx4 = idx3 + 1;
        vertices[idx3] = color;
        int idx5 = idx4 + 1;
        vertices[idx4] = u;
        int idx6 = idx5 + 1;
        vertices[idx5] = v;
        int idx7 = idx6 + 1;
        vertices[idx6] = x2 + worldOriginX;
        int idx8 = idx7 + 1;
        vertices[idx7] = y2 + worldOriginY;
        int idx9 = idx8 + 1;
        vertices[idx8] = color;
        int idx10 = idx9 + 1;
        vertices[idx9] = u;
        int idx11 = idx10 + 1;
        vertices[idx10] = v2;
        int idx12 = idx11 + 1;
        vertices[idx11] = x3 + worldOriginX;
        int idx13 = idx12 + 1;
        vertices[idx12] = y3 + worldOriginY;
        int idx14 = idx13 + 1;
        vertices[idx13] = color;
        int idx15 = idx14 + 1;
        vertices[idx14] = u2;
        int idx16 = idx15 + 1;
        vertices[idx15] = v2;
        int idx17 = idx16 + 1;
        vertices[idx16] = x4 + worldOriginX;
        int idx18 = idx17 + 1;
        vertices[idx17] = y4 + worldOriginY;
        int idx19 = idx18 + 1;
        vertices[idx18] = color;
        int idx20 = idx19 + 1;
        vertices[idx19] = u2;
        vertices[idx20] = v;
        this.idx = idx20 + 1;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(TextureRegion region, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation, boolean clockwise) {
        float x1;
        float y1;
        float x2;
        float y2;
        float x3;
        float y3;
        float x4;
        float y4;
        float u1;
        float v1;
        float u2;
        float v2;
        float u3;
        float v3;
        float u4;
        float v4;
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        float[] vertices = this.vertices;
        Texture texture = region.texture;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float worldOriginX = x + originX;
        float worldOriginY = y + originY;
        float fx = -originX;
        float fy = -originY;
        float fx2 = width - originX;
        float fy2 = height - originY;
        if (scaleX != 1.0f || scaleY != 1.0f) {
            fx *= scaleX;
            fy *= scaleY;
            fx2 *= scaleX;
            fy2 *= scaleY;
        }
        float p1x = fx;
        float p1y = fy;
        float p2x = fx;
        float p2y = fy2;
        float p3x = fx2;
        float p3y = fy2;
        float p4x = fx2;
        float p4y = fy;
        if (rotation != 0.0f) {
            float cos = MathUtils.cosDeg(rotation);
            float sin = MathUtils.sinDeg(rotation);
            x1 = (cos * p1x) - (sin * p1y);
            y1 = (sin * p1x) + (cos * p1y);
            x2 = (cos * p2x) - (sin * p2y);
            y2 = (sin * p2x) + (cos * p2y);
            x3 = (cos * p3x) - (sin * p3y);
            y3 = (sin * p3x) + (cos * p3y);
            x4 = x1 + (x3 - x2);
            y4 = y3 - (y2 - y1);
        } else {
            x1 = p1x;
            y1 = p1y;
            x2 = p2x;
            y2 = p2y;
            x3 = p3x;
            y3 = p3y;
            x4 = p4x;
            y4 = p4y;
        }
        float x5 = x1 + worldOriginX;
        float y5 = y1 + worldOriginY;
        float x6 = x2 + worldOriginX;
        float y6 = y2 + worldOriginY;
        float x7 = x3 + worldOriginX;
        float y7 = y3 + worldOriginY;
        float x8 = x4 + worldOriginX;
        float y8 = y4 + worldOriginY;
        if (clockwise) {
            u1 = region.u2;
            v1 = region.v2;
            u2 = region.u;
            v2 = region.v2;
            u3 = region.u;
            v3 = region.v;
            u4 = region.u2;
            v4 = region.v;
        } else {
            u1 = region.u;
            v1 = region.v;
            u2 = region.u2;
            v2 = region.v;
            u3 = region.u2;
            v3 = region.v2;
            u4 = region.u;
            v4 = region.v2;
        }
        float color = this.color;
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x5;
        int idx3 = idx2 + 1;
        vertices[idx2] = y5;
        int idx4 = idx3 + 1;
        vertices[idx3] = color;
        int idx5 = idx4 + 1;
        vertices[idx4] = u1;
        int idx6 = idx5 + 1;
        vertices[idx5] = v1;
        int idx7 = idx6 + 1;
        vertices[idx6] = x6;
        int idx8 = idx7 + 1;
        vertices[idx7] = y6;
        int idx9 = idx8 + 1;
        vertices[idx8] = color;
        int idx10 = idx9 + 1;
        vertices[idx9] = u2;
        int idx11 = idx10 + 1;
        vertices[idx10] = v2;
        int idx12 = idx11 + 1;
        vertices[idx11] = x7;
        int idx13 = idx12 + 1;
        vertices[idx12] = y7;
        int idx14 = idx13 + 1;
        vertices[idx13] = color;
        int idx15 = idx14 + 1;
        vertices[idx14] = u3;
        int idx16 = idx15 + 1;
        vertices[idx15] = v3;
        int idx17 = idx16 + 1;
        vertices[idx16] = x8;
        int idx18 = idx17 + 1;
        vertices[idx17] = y8;
        int idx19 = idx18 + 1;
        vertices[idx18] = color;
        int idx20 = idx19 + 1;
        vertices[idx19] = u4;
        vertices[idx20] = v4;
        this.idx = idx20 + 1;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void draw(TextureRegion region, float width, float height, Affine2 transform) {
        if (!this.drawing) {
            throw new IllegalStateException("SpriteBatch.begin must be called before draw.");
        }
        float[] vertices = this.vertices;
        Texture texture = region.texture;
        if (texture != this.lastTexture) {
            switchTexture(texture);
        } else if (this.idx == vertices.length) {
            flush();
        }
        float x1 = transform.m02;
        float y1 = transform.m12;
        float x2 = (transform.m01 * height) + transform.m02;
        float y2 = (transform.m11 * height) + transform.m12;
        float x3 = (transform.m00 * width) + (transform.m01 * height) + transform.m02;
        float y3 = (transform.m10 * width) + (transform.m11 * height) + transform.m12;
        float x4 = (transform.m00 * width) + transform.m02;
        float y4 = (transform.m10 * width) + transform.m12;
        float u = region.u;
        float v = region.v2;
        float u2 = region.u2;
        float v2 = region.v;
        float color = this.color;
        int idx = this.idx;
        int idx2 = idx + 1;
        vertices[idx] = x1;
        int idx3 = idx2 + 1;
        vertices[idx2] = y1;
        int idx4 = idx3 + 1;
        vertices[idx3] = color;
        int idx5 = idx4 + 1;
        vertices[idx4] = u;
        int idx6 = idx5 + 1;
        vertices[idx5] = v;
        int idx7 = idx6 + 1;
        vertices[idx6] = x2;
        int idx8 = idx7 + 1;
        vertices[idx7] = y2;
        int idx9 = idx8 + 1;
        vertices[idx8] = color;
        int idx10 = idx9 + 1;
        vertices[idx9] = u;
        int idx11 = idx10 + 1;
        vertices[idx10] = v2;
        int idx12 = idx11 + 1;
        vertices[idx11] = x3;
        int idx13 = idx12 + 1;
        vertices[idx12] = y3;
        int idx14 = idx13 + 1;
        vertices[idx13] = color;
        int idx15 = idx14 + 1;
        vertices[idx14] = u2;
        int idx16 = idx15 + 1;
        vertices[idx15] = v2;
        int idx17 = idx16 + 1;
        vertices[idx16] = x4;
        int idx18 = idx17 + 1;
        vertices[idx17] = y4;
        int idx19 = idx18 + 1;
        vertices[idx18] = color;
        int idx20 = idx19 + 1;
        vertices[idx19] = u2;
        vertices[idx20] = v;
        this.idx = idx20 + 1;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void flush() {
        if (this.idx != 0) {
            this.renderCalls++;
            this.totalRenderCalls++;
            int spritesInBatch = this.idx / 20;
            if (spritesInBatch > this.maxSpritesInBatch) {
                this.maxSpritesInBatch = spritesInBatch;
            }
            int count = spritesInBatch * 6;
            this.lastTexture.bind();
            Mesh mesh = this.mesh;
            mesh.setVertices(this.vertices, 0, this.idx);
            mesh.getIndicesBuffer().position(0);
            mesh.getIndicesBuffer().limit(count);
            if (this.blendingDisabled) {
                Gdx.gl.glDisable(GL20.GL_BLEND);
            } else {
                Gdx.gl.glEnable(GL20.GL_BLEND);
                if (this.blendSrcFunc != -1) {
                    Gdx.gl.glBlendFuncSeparate(this.blendSrcFunc, this.blendDstFunc, this.blendSrcFuncAlpha, this.blendDstFuncAlpha);
                }
            }
            mesh.render(this.customShader != null ? this.customShader : this.shader, 4, 0, count);
            this.idx = 0;
        }
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch, com.badlogic.gdx.graphics.g2d.IBlendFunc
    public void disableBlending() {
        if (!this.blendingDisabled) {
            flush();
            this.blendingDisabled = true;
        }
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch, com.badlogic.gdx.graphics.g2d.IBlendFunc
    public void enableBlending() {
        if (this.blendingDisabled) {
            flush();
            this.blendingDisabled = false;
        }
    }

    private boolean checkAlphaFunc(int srcFunc, int srcFuncAlpha, int dstFunc, int dstFuncAlpha) {
        return this.blendSrcFunc == srcFunc && this.blendSrcFuncAlpha == srcFuncAlpha && this.blendDstFunc == dstFunc && this.blendDstFuncAlpha == dstFuncAlpha;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void setBlendFunction(int srcFunc, int dstFunc) {
        if (!checkAlphaFunc(srcFunc, srcFunc, dstFunc, dstFunc)) {
            flush();
            this.blendSrcFunc = srcFunc;
            this.blendSrcFuncAlpha = srcFunc;
            this.blendDstFunc = dstFunc;
            this.blendDstFuncAlpha = dstFunc;
        }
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

    @Override // com.badlogic.gdx.graphics.g2d.Batch, com.badlogic.gdx.graphics.g2d.IBlendFunc
    public int getBlendSrcFunc() {
        return this.blendSrcFunc;
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public int getBlendSrcFuncAlpha() {
        return this.blendSrcFuncAlpha;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch, com.badlogic.gdx.graphics.g2d.IBlendFunc
    public int getBlendDstFunc() {
        return this.blendDstFunc;
    }

    @Override // com.badlogic.gdx.graphics.g2d.IBlendFunc
    public int getBlendDstFuncAlpha() {
        return this.blendDstFuncAlpha;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.mesh.dispose();
        if (!this.ownsShader || this.shader == null) {
            return;
        }
        this.shader.dispose();
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public Matrix4 getProjectionMatrix() {
        return this.projectionMatrix;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public Matrix4 getTransformMatrix() {
        return this.transformMatrix;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void setProjectionMatrix(Matrix4 projection) {
        if (this.drawing) {
            flush();
        }
        this.projectionMatrix.set(projection);
        if (this.drawing) {
            setupMatrices();
        }
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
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
        if (this.customShader != null) {
            this.customShader.setUniformMatrix("u_projTrans", this.combinedMatrix);
            this.customShader.setUniformi("u_texture", 0);
        } else {
            this.shader.setUniformMatrix("u_projTrans", this.combinedMatrix);
            this.shader.setUniformi("u_texture", 0);
        }
    }

    protected void switchTexture(Texture texture) {
        flush();
        this.lastTexture = texture;
        this.invTexWidth = 1.0f / texture.getWidth();
        this.invTexHeight = 1.0f / texture.getHeight();
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public void setShader(ShaderProgram shader) {
        if (this.drawing) {
            flush();
            if (this.customShader != null) {
                this.customShader.end();
            } else {
                this.shader.end();
            }
        }
        this.customShader = shader;
        if (this.drawing) {
            if (this.customShader != null) {
                this.customShader.begin();
            } else {
                this.shader.begin();
            }
            setupMatrices();
        }
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public ShaderProgram getShader() {
        return this.customShader == null ? this.shader : this.customShader;
    }

    public void setDistanceFieldShader() {
        setShader(this.distanceFieldShader);
    }

    public void setDefaultShader() {
        setShader(null);
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch, com.badlogic.gdx.graphics.g2d.IBlendFunc
    public boolean isBlendingEnabled() {
        return !this.blendingDisabled;
    }

    @Override // com.badlogic.gdx.graphics.g2d.Batch
    public boolean isDrawing() {
        return this.drawing;
    }
}

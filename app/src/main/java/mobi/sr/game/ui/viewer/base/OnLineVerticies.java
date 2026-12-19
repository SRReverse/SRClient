package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.ShortArray;
import mobi.sr.game.ground.physics.PointFloatArray;

/* JADX INFO: loaded from: classes3.dex */
public class OnLineVerticies {
    private Texture texture;
    private FloatArray verticies = new FloatArray();
    private ShortArray indexes = new ShortArray();
    private float[] tmp = new float[20];
    private short lastIndex = 0;

    public OnLineVerticies(Texture texture) {
        this.texture = texture;
    }

    public void add(float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4, float u1, float v1, float u2, float v2) {
        float color = Color.WHITE.toFloatBits();
        float[] vertices = this.tmp;
        vertices[0] = x1;
        vertices[1] = y1;
        vertices[2] = color;
        vertices[3] = u1;
        vertices[4] = v1;
        vertices[5] = x2;
        vertices[6] = y2;
        vertices[7] = color;
        vertices[8] = u1;
        vertices[9] = v2;
        vertices[10] = x3;
        vertices[11] = y3;
        vertices[12] = color;
        vertices[13] = u2;
        vertices[14] = v2;
        vertices[15] = x4;
        vertices[16] = y4;
        vertices[17] = color;
        vertices[18] = u2;
        vertices[19] = v1;
        this.verticies.addAll(vertices, 0, 20);
        this.indexes.add(this.lastIndex + 0);
        this.indexes.add(this.lastIndex + 1);
        this.indexes.add(this.lastIndex + 2);
        this.indexes.add(this.lastIndex + 2);
        this.indexes.add(this.lastIndex + 3);
        this.indexes.add(this.lastIndex + 0);
        this.lastIndex = (short) (this.lastIndex + 4);
    }

    public void draw(PolygonBatch batch) {
        batch.draw(this.texture, this.verticies.items, 0, this.verticies.size, this.indexes.items, 0, this.indexes.size);
    }

    public static OnLineVerticies generateOnLine(PointFloatArray polyline, Texture texture, float x, float y, float width, float height, float u1, float u2, float v1, float v2) {
        int count;
        float cy;
        float nx;
        float ny;
        if (polyline == null || (count = polyline.getPointCount()) < 2) {
            return null;
        }
        float[] line = polyline.items;
        float lineY = 0.0f;
        int index = -1;
        float x0 = line[0];
        float y0 = line[1];
        float xl = line[(count * 2) - 2];
        float yl = line[(count * 2) - 1];
        if (x <= x0) {
            lineY = y0;
            index = -1;
        } else if (x >= xl) {
            lineY = yl;
            index = count - 2;
        } else {
            for (int i = 0; i < count - 1; i++) {
                float x1 = line[i * 2];
                float x2 = line[(i * 2) + 2];
                if (x >= x1 && x <= x2) {
                    float y1 = line[(i * 2) + 1];
                    float y2 = line[(i * 2) + 3];
                    lineY = y1 + (((y2 - y1) * (x - x1)) / (x2 - x1));
                    index = i;
                    break;
                }
            }
        }
        float cx = x;
        if (index == -1) {
            cy = y0;
        } else if (index == count - 1) {
            cy = yl;
        } else {
            float sx1 = line[index * 2];
            float sy1 = line[(index * 2) + 1];
            float sx2 = line[(index * 2) + 2];
            float sy2 = line[(index * 2) + 3];
            float progress = (cx - sx1) / (sx2 - sx1);
            if (progress < 0.0f) {
                progress = 0.0f;
            } else if (progress > 1.0f) {
                progress = 1.0f;
            }
            cy = sy1 + ((sy2 - sy1) * progress);
        }
        OnLineVerticies verticies = new OnLineVerticies(texture);
        do {
            if (index == count - 1) {
                nx = x + width;
                ny = yl;
            } else {
                float xi1 = line[(index + 1) * 2];
                float yi1 = line[((index + 1) * 2) + 1];
                if (x + width <= xi1) {
                    nx = x + width;
                    ny = cy + (((yi1 - cy) * (nx - cx)) / (xi1 - cx));
                } else {
                    nx = xi1;
                    ny = yi1;
                }
                index++;
            }
            float pu1 = u1 + ((u2 - u1) * ((cx - x) / width));
            float pu2 = u1 + ((u2 - u1) * ((nx - x) / width));
            verticies.add(cx, cy + y, cx, cy + y + height, nx, ny + y + height, nx, ny + y, pu1, v1, pu2, v2);
            cx = nx;
            cy = ny;
        } while (cx < x + width);
        return verticies;
    }

    public static OnLineVerticies generateOnLine(PointFloatArray polyline, Texture texture, float x, float y, float width, float height) {
        return generateOnLine(polyline, texture, x, y, width, height, 0.0f, 1.0f, 1.0f, 0.0f);
    }

    public static OnLineVerticies generateOnLine(PointFloatArray polyline, TextureRegion region, float x, float y, float width, float height) {
        return generateOnLine(polyline, region.getTexture(), x, y, width, height, region.getU(), region.getU2(), region.getV2(), region.getV());
    }
}

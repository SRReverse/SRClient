package mobi.sr.game.utils;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.FloatArray;

/* JADX INFO: loaded from: classes.dex */
public final class SquareMathUtils {
    private static final float PI = 3.1415927f;
    private static final float TWO_PI = 6.2831855f;
    private static final FloatArray floatArray = new FloatArray();
    private static final FloatArray floatArray2 = new FloatArray();
    private static final Vector2 ip = new Vector2();
    private static final Vector2 ep1 = new Vector2();
    private static final Vector2 ep2 = new Vector2();
    private static final Vector2 s = new Vector2();
    private static final Vector2 e = new Vector2();

    private SquareMathUtils() {
    }

    public static float normalAbsoluteAngle(float angle) {
        float angle2 = angle % 6.2831855f;
        return angle2 >= 0.0f ? angle2 : angle2 + 6.2831855f;
    }

    public static float normalAbsoluteAngleDegrees(float angle) {
        float angle2 = angle % 360.0f;
        return angle2 >= 0.0f ? angle2 : angle2 + 360.0f;
    }

    public static float normalRelativeAngle(float angle) {
        float angle2 = angle % 6.2831855f;
        if (angle2 >= 0.0f) {
            return angle2 < 3.1415927f ? angle2 : angle2 - 6.2831855f;
        }
        return !(angle2 >= -3.1415927f) ? angle2 + 6.2831855f : angle2;
    }

    public static float normalRelativeAngleDegrees(float angle) {
        float angle2 = angle % 360.0f;
        if (angle2 >= 0.0f) {
            return angle2 < 180.0f ? angle2 : angle2 - 360.0f;
        }
        return !(angle2 >= -180.0f) ? angle2 + 360.0f : angle2;
    }

    public static boolean between(float v, float x1, float x2) {
        return v >= x1 && v <= x2;
    }

    @Deprecated
    public static boolean intersectPolygons(Polygon p1, Polygon p2, Polygon overlap) {
        floatArray2.clear();
        floatArray.clear();
        floatArray2.addAll(p1.getTransformedVertices());
        if (p1.getVertices().length == 0 || p2.getVertices().length == 0) {
            return false;
        }
        for (int i = 0; i < p2.getTransformedVertices().length; i += 2) {
            ep1.set(p2.getTransformedVertices()[i], p2.getTransformedVertices()[i + 1]);
            if (i < p2.getTransformedVertices().length - 2) {
                ep2.set(p2.getTransformedVertices()[i + 2], p2.getTransformedVertices()[i + 3]);
            } else {
                ep2.set(p2.getTransformedVertices()[0], p2.getTransformedVertices()[1]);
            }
            if (floatArray2.size == 0) {
                return false;
            }
            s.set(floatArray2.get(floatArray2.size - 2), floatArray2.get(floatArray2.size - 1));
            for (int j = 0; j < floatArray2.size; j += 2) {
                e.set(floatArray2.get(j), floatArray2.get(j + 1));
                if (Intersector.pointLineSide(ep2, ep1, e) > 0) {
                    if (Intersector.pointLineSide(ep2, ep1, s) <= 0) {
                        Intersector.intersectLines(s, e, ep1, ep2, ip);
                        if (floatArray.size < 2 || floatArray.get(floatArray.size - 2) != ip.x || floatArray.get(floatArray.size - 1) != ip.y) {
                            floatArray.add(ip.x);
                            floatArray.add(ip.y);
                        }
                    }
                    floatArray.add(e.x);
                    floatArray.add(e.y);
                } else if (Intersector.pointLineSide(ep2, ep1, s) > 0) {
                    Intersector.intersectLines(s, e, ep1, ep2, ip);
                    floatArray.add(ip.x);
                    floatArray.add(ip.y);
                }
                s.set(e.x, e.y);
            }
            floatArray2.clear();
            floatArray2.addAll(floatArray);
            floatArray.clear();
        }
        if (floatArray2.size == 0) {
            return false;
        }
        overlap.setVertices(floatArray2.toArray());
        return true;
    }

    public static int signum(int value) {
        if (value > 0) {
            return 1;
        }
        if (value < 0) {
            return -1;
        }
        return 0;
    }
}

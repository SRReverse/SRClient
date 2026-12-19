package mobi.sr.game.ui.utils;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/* JADX INFO: loaded from: classes3.dex */
public class PolygonDecomposer {
    public static final float Epsilon = 1.1920929E-7f;
    public static int MaxPolygonVertices = 8;

    public static Vector2 Cross(Vector2 a, float s) {
        return new Vector2(a.y * s, (-s) * a.x);
    }

    private static Vector2 At(int i, Array<Vector2> vertices) {
        int s = vertices.size;
        return vertices.get(i < 0 ? s - ((-i) % s) : i % s);
    }

    private static Array<Vector2> Copy(int i, int j, Array<Vector2> vertices) {
        Array<Vector2> p = new Array<>();
        while (j < i) {
            j += vertices.size;
        }
        while (i <= j) {
            p.add(At(i, vertices));
            i++;
        }
        return p;
    }

    public static float GetSignedArea(Array<Vector2> vect) {
        float area = 0.0f;
        for (int i = 0; i < vect.size; i++) {
            int j = (i + 1) % vect.size;
            area = (area + (vect.get(j).y * vect.get(i).x)) - (vect.get(j).x * vect.get(i).y);
        }
        return area / 2.0f;
    }

    public static float GetSignedArea(Vector2[] vect) {
        float area = 0.0f;
        for (int i = 0; i < vect.length; i++) {
            int j = (i + 1) % vect.length;
            area = (area + (vect[i].x * vect[j].y)) - (vect[i].y * vect[j].x);
        }
        return area / 2.0f;
    }

    public static Boolean IsCounterClockWise(Array<Vector2> vect) {
        if (vect.size < 3) {
            return true;
        }
        return Boolean.valueOf(GetSignedArea(vect) > 0.0f);
    }

    public static Boolean IsCounterClockWise(Vector2[] vect) {
        if (vect.length < 3) {
            return true;
        }
        return Boolean.valueOf(GetSignedArea(vect) > 0.0f);
    }

    public static Array<Array<Vector2>> ConvexPartition(Array<Vector2> vertices) {
        Array<Vector2> lowerPoly;
        Array<Vector2> upperPoly;
        double score;
        if (!IsCounterClockWise(vertices).booleanValue()) {
            vertices.reverse();
        }
        Array<Array<Vector2>> list = new Array<>();
        Vector2 lowerInt = new Vector2();
        Vector2 upperInt = new Vector2();
        int lowerIndex = 0;
        int upperIndex = 0;
        for (int i = 0; i < vertices.size; i++) {
            if (Reflex(i, vertices).booleanValue()) {
                float upperDist = Float.MAX_VALUE;
                float lowerDist = Float.MAX_VALUE;
                for (int j = 0; j < vertices.size; j++) {
                    if (Left(At(i - 1, vertices), At(i, vertices), At(j, vertices)).booleanValue() && RightOn(At(i - 1, vertices), At(i, vertices), At(j - 1, vertices)).booleanValue()) {
                        Vector2 p = LineIntersect(At(i - 1, vertices), At(i, vertices), At(j, vertices), At(j - 1, vertices));
                        if (Right(At(i + 1, vertices), At(i, vertices), p).booleanValue()) {
                            float d = SquareDist(At(i, vertices), p);
                            if (d < lowerDist) {
                                lowerDist = d;
                                lowerInt = p;
                                lowerIndex = j;
                            }
                        }
                    }
                    if (Left(At(i + 1, vertices), At(i, vertices), At(j + 1, vertices)).booleanValue() && RightOn(At(i + 1, vertices), At(i, vertices), At(j, vertices)).booleanValue()) {
                        Vector2 p2 = LineIntersect(At(i + 1, vertices), At(i, vertices), At(j, vertices), At(j + 1, vertices));
                        if (Left(At(i - 1, vertices), At(i, vertices), p2).booleanValue()) {
                            float d2 = SquareDist(At(i, vertices), p2);
                            if (d2 < upperDist) {
                                upperDist = d2;
                                upperIndex = j;
                                upperInt = p2;
                            }
                        }
                    }
                }
                if (lowerIndex == (upperIndex + 1) % vertices.size) {
                    Vector2 sp = new Vector2((lowerInt.x + upperInt.x) / 2.0f, (lowerInt.y + upperInt.y) / 2.0f);
                    lowerPoly = Copy(i, upperIndex, vertices);
                    lowerPoly.add(sp);
                    upperPoly = Copy(lowerIndex, i, vertices);
                    upperPoly.add(sp);
                } else {
                    double highestScore = 0.0d;
                    double bestIndex = lowerIndex;
                    while (upperIndex < lowerIndex) {
                        upperIndex += vertices.size;
                    }
                    for (int j2 = lowerIndex; j2 <= upperIndex; j2++) {
                        if (CanSee(i, j2, vertices).booleanValue()) {
                            double score2 = 1.0f / (SquareDist(At(i, vertices), At(j2, vertices)) + 1.0f);
                            if (Reflex(j2, vertices).booleanValue()) {
                                if (RightOn(At(j2 - 1, vertices), At(j2, vertices), At(i, vertices)).booleanValue() && LeftOn(At(j2 + 1, vertices), At(j2, vertices), At(i, vertices)).booleanValue()) {
                                    score = score2 + 3.0d;
                                } else {
                                    score = score2 + 2.0d;
                                }
                            } else {
                                score = score2 + 1.0d;
                            }
                            if (score > highestScore) {
                                bestIndex = j2;
                                highestScore = score;
                            }
                        }
                    }
                    lowerPoly = Copy(i, (int) bestIndex, vertices);
                    upperPoly = Copy((int) bestIndex, i, vertices);
                }
                list.addAll(ConvexPartition(lowerPoly));
                list.addAll(ConvexPartition(upperPoly));
                return list;
            }
        }
        if (vertices.size > MaxPolygonVertices) {
            Array<Vector2> lowerPoly2 = Copy(0, vertices.size / 2, vertices);
            Array<Vector2> upperPoly2 = Copy(vertices.size / 2, 0, vertices);
            list.addAll(ConvexPartition(lowerPoly2));
            list.addAll(ConvexPartition(upperPoly2));
        } else {
            list.add(vertices);
        }
        for (int i2 = 0; i2 < list.size; i2++) {
            list.set(i2, SimplifyTools.CollinearSimplify(list.get(i2), 0.0f));
        }
        for (int i3 = list.size - 1; i3 >= 0; i3--) {
            if (list.get(i3).size == 0) {
                list.removeIndex(i3);
            }
        }
        return list;
    }

    private static Boolean CanSee(int i, int j, Array<Vector2> vertices) {
        if (Reflex(i, vertices).booleanValue()) {
            if (LeftOn(At(i, vertices), At(i - 1, vertices), At(j, vertices)).booleanValue() && RightOn(At(i, vertices), At(i + 1, vertices), At(j, vertices)).booleanValue()) {
                return false;
            }
        } else if (RightOn(At(i, vertices), At(i + 1, vertices), At(j, vertices)).booleanValue() || LeftOn(At(i, vertices), At(i - 1, vertices), At(j, vertices)).booleanValue()) {
            return false;
        }
        if (Reflex(j, vertices).booleanValue()) {
            if (LeftOn(At(j, vertices), At(j - 1, vertices), At(i, vertices)).booleanValue() && RightOn(At(j, vertices), At(j + 1, vertices), At(i, vertices)).booleanValue()) {
                return false;
            }
        } else if (RightOn(At(j, vertices), At(j + 1, vertices), At(i, vertices)).booleanValue() || LeftOn(At(j, vertices), At(j - 1, vertices), At(i, vertices)).booleanValue()) {
            return false;
        }
        for (int k = 0; k < vertices.size; k++) {
            if ((k + 1) % vertices.size != i && k != i && (k + 1) % vertices.size != j && k != j) {
                Vector2 intersectionPoint = new Vector2();
                if (LineIntersect(At(i, vertices), At(j, vertices), At(k, vertices), At(k + 1, vertices), true, true, intersectionPoint).booleanValue()) {
                    return false;
                }
            }
        }
        return true;
    }

    public static Vector2 LineIntersect(Vector2 p1, Vector2 p2, Vector2 q1, Vector2 q2) {
        Vector2 i = new Vector2();
        float a1 = p2.y - p1.y;
        float b1 = p1.x - p2.x;
        float c1 = (p1.x * a1) + (p1.y * b1);
        float a2 = q2.y - q1.y;
        float b2 = q1.x - q2.x;
        float c2 = (q1.x * a2) + (q1.y * b2);
        float det = (a1 * b2) - (a2 * b1);
        if (!FloatEquals(det, 0.0f).booleanValue()) {
            i.x = ((b2 * c1) - (b1 * c2)) / det;
            i.y = ((a1 * c2) - (a2 * c1)) / det;
        }
        return i;
    }

    public static Boolean FloatEquals(float value1, float value2) {
        return Boolean.valueOf(Math.abs(value1 - value2) <= 1.1920929E-7f);
    }

    public static Boolean LineIntersect(Vector2 point1, Vector2 point2, Vector2 point3, Vector2 point4, Boolean firstIsSegment, Boolean secondIsSegment, Vector2 point) {
        Vector2 point5 = new Vector2();
        float a = point4.y - point3.y;
        float b = point2.x - point1.x;
        float c = point4.x - point3.x;
        float d = point2.y - point1.y;
        float denom = (a * b) - (c * d);
        if (!(denom >= -1.1920929E-7f) || !(denom <= 1.1920929E-7f)) {
            float e = point1.y - point3.y;
            float f = point1.x - point3.x;
            float oneOverDenom = 1.0f / denom;
            float ua = ((c * e) - (a * f)) * oneOverDenom;
            if (!firstIsSegment.booleanValue() || (ua >= 0.0f && ua <= 1.0f)) {
                float ub = ((b * e) - (d * f)) * oneOverDenom;
                if ((!secondIsSegment.booleanValue() || (ub >= 0.0f && ub <= 1.0f)) && (ua != 0.0f || ub != 0.0f)) {
                    point5.x = point1.x + (ua * b);
                    point5.y = point1.y + (ua * d);
                    return true;
                }
            }
        }
        return false;
    }

    private static Boolean Reflex(int i, Array<Vector2> vertices) {
        return Right(i, vertices);
    }

    private static Boolean Right(int i, Array<Vector2> vertices) {
        return Right(At(i - 1, vertices), At(i, vertices), At(i + 1, vertices));
    }

    private static Boolean Left(Vector2 a, Vector2 b, Vector2 c) {
        return Boolean.valueOf(Area(a, b, c) > 0.0f);
    }

    private static Boolean LeftOn(Vector2 a, Vector2 b, Vector2 c) {
        return Boolean.valueOf(Area(a, b, c) >= 0.0f);
    }

    private static Boolean Right(Vector2 a, Vector2 b, Vector2 c) {
        return Boolean.valueOf(Area(a, b, c) < 0.0f);
    }

    private static Boolean RightOn(Vector2 a, Vector2 b, Vector2 c) {
        return Boolean.valueOf(Area(a, b, c) <= 0.0f);
    }

    public static float Area(Vector2 a, Vector2 b, Vector2 c) {
        return (a.x * (b.y - c.y)) + (b.x * (c.y - a.y)) + (c.x * (a.y - b.y));
    }

    private static float SquareDist(Vector2 a, Vector2 b) {
        float dx = b.x - a.x;
        float dy = b.y - a.y;
        return (dx * dx) + (dy * dy);
    }
}

package mobi.sr.game.ui.utils;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import java.security.InvalidParameterException;

/* JADX INFO: compiled from: PolygonDecomposer.java */
/* JADX INFO: loaded from: classes3.dex */
class SimplifyTools {
    private static double _distanceTolerance;
    private static Boolean[] _usePt;

    SimplifyTools() {
    }

    public static Array<Vector2> CollinearSimplify(Array<Vector2> vertices, float collinearityTolerance) {
        if (vertices.size >= 3) {
            Array<Vector2> simplified = new Array<>();
            for (int i = 0; i < vertices.size; i++) {
                int prevId = i - 1;
                if (prevId < 0) {
                    prevId = vertices.size - 1;
                }
                int nextId = i + 1;
                if (nextId >= vertices.size) {
                    nextId = 0;
                }
                Vector2 prev = vertices.get(prevId);
                Vector2 current = vertices.get(i);
                Vector2 next = vertices.get(nextId);
                if (!Collinear(prev, current, next, collinearityTolerance).booleanValue()) {
                    simplified.add(current);
                }
            }
            return simplified;
        }
        return vertices;
    }

    public static Boolean Collinear(Vector2 a, Vector2 b, Vector2 c, float tolerance) {
        return FloatInRange(PolygonDecomposer.Area(a, b, c), -tolerance, tolerance);
    }

    public static Boolean FloatInRange(float value, float min, float max) {
        return Boolean.valueOf(value >= min && value <= max);
    }

    public static Array<Vector2> CollinearSimplify(Array<Vector2> vertices) {
        return CollinearSimplify(vertices, 0.0f);
    }

    public static Array<Vector2> DouglasPeuckerSimplify(Array<Vector2> vertices, float distanceTolerance) {
        _distanceTolerance = distanceTolerance;
        _usePt = new Boolean[vertices.size];
        for (int i = 0; i < vertices.size; i++) {
            _usePt[i] = true;
        }
        SimplifySection(vertices, 0, vertices.size - 1);
        Array<Vector2> result = new Array<>();
        for (int i2 = 0; i2 < vertices.size; i2++) {
            if (_usePt[i2].booleanValue()) {
                result.add(vertices.get(i2));
            }
        }
        return result;
    }

    private static void SimplifySection(Array<Vector2> vertices, int i, int j) {
        if (i + 1 != j) {
            Vector2 A = vertices.get(i);
            Vector2 B = vertices.get(j);
            double maxDistance = -1.0d;
            int maxIndex = i;
            for (int k = i + 1; k < j; k++) {
                double distance = DistancePointLine(vertices.get(k), A, B);
                if (distance > maxDistance) {
                    maxDistance = distance;
                    maxIndex = k;
                }
            }
            if (maxDistance <= _distanceTolerance) {
                for (int k2 = i + 1; k2 < j; k2++) {
                    _usePt[k2] = false;
                }
                return;
            }
            SimplifySection(vertices, i, maxIndex);
            SimplifySection(vertices, maxIndex, j);
        }
    }

    private static double DistancePointPoint(Vector2 p, Vector2 p2) {
        double dx = p.x - p2.x;
        double dy = p.y - p2.x;
        return Math.sqrt((dx * dx) + (dy * dy));
    }

    private static double DistancePointLine(Vector2 p, Vector2 A, Vector2 B) {
        if (A.x == B.x && A.y == B.y) {
            return DistancePointPoint(p, A);
        }
        double r = (((p.x - A.x) * (B.x - A.x)) + ((p.y - A.y) * (B.y - A.y))) / (((B.x - A.x) * (B.x - A.x)) + ((B.y - A.y) * (B.y - A.y)));
        if (r <= 0.0d) {
            return DistancePointPoint(p, A);
        }
        if (r >= 1.0d) {
            return DistancePointPoint(p, B);
        }
        double s = (((A.y - p.y) * (B.x - A.x)) - ((A.x - p.x) * (B.y - A.y))) / (((B.x - A.x) * (B.x - A.x)) + ((B.y - A.y) * (B.y - A.y)));
        return Math.abs(s) * Math.sqrt(((B.x - A.x) * (B.x - A.x)) + ((B.y - A.y) * (B.y - A.y)));
    }

    public static Array<Vector2> ReduceByArea(Array<Vector2> vertices, float areaTolerance) {
        Vector2 v3;
        if (vertices.size <= 3) {
            return vertices;
        }
        if (areaTolerance < 0.0f) {
            throw new InvalidParameterException("areaTolerance: must be equal to or greater then zero.");
        }
        Array<Vector2> result = new Array<>();
        Vector2 v1 = vertices.get(vertices.size - 2);
        Vector2 v2 = vertices.get(vertices.size - 1);
        float areaTolerance2 = areaTolerance * 2.0f;
        int index = 0;
        while (index < vertices.size) {
            if (index == vertices.size - 1) {
                if (result.size == 0) {
                    throw new InvalidParameterException("areaTolerance: The tolerance is too high!");
                }
                v3 = result.get(0);
            } else {
                Vector2 v4 = vertices.get(index);
                v3 = v4;
            }
            float old1 = Cross(v1, v2).floatValue();
            float old2 = Cross(v2, v3).floatValue();
            float new1 = Cross(v1, v3).floatValue();
            if (Math.abs(new1 - (old1 + old2)) > areaTolerance2) {
                result.add(v2);
                v1 = v2;
            }
            index++;
            v2 = v3;
        }
        return result;
    }

    public static Float Cross(Vector2 a, Vector2 b) {
        return Float.valueOf((a.x * b.y) - (a.y * b.x));
    }

    public static void MergeParallelEdges(Array<Vector2> array, float tolerance) {
        if (array.size > 3) {
            Boolean[] mergeMe = new Boolean[array.size];
            int newNVertices = array.size;
            int i = 0;
            while (i < array.size) {
                int lower = i == 0 ? array.size - 1 : i - 1;
                int middle = i;
                int upper = i == array.size + (-1) ? 0 : i + 1;
                float dx0 = array.get(middle).x - array.get(lower).x;
                float dy0 = array.get(middle).y - array.get(lower).y;
                float dx1 = array.get(upper).y - array.get(middle).x;
                float dy1 = array.get(upper).y - array.get(middle).y;
                float norm0 = (float) Math.sqrt((dx0 * dx0) + (dy0 * dy0));
                float norm1 = (float) Math.sqrt((dx1 * dx1) + (dy1 * dy1));
                if ((!(norm0 > 0.0f) || !(norm1 > 0.0f)) && newNVertices > 3) {
                    mergeMe[i] = true;
                    newNVertices--;
                }
                float dx2 = dx0 / norm0;
                float dy2 = dy0 / norm0;
                float dx3 = dx1 / norm1;
                float dy3 = dy1 / norm1;
                float cross = (dx2 * dy3) - (dx3 * dy2);
                float dot = (dx2 * dx3) + (dy2 * dy3);
                if (Math.abs(cross) < tolerance && dot > 0.0f && newNVertices > 3) {
                    mergeMe[i] = true;
                    newNVertices--;
                } else {
                    mergeMe[i] = false;
                }
                i++;
            }
            if (newNVertices != array.size && newNVertices != 0) {
                int currIndex = 0;
                Array<Vector2> oldVertices = new Array<>(array);
                array.clear();
                for (int i2 = 0; i2 < oldVertices.size; i2++) {
                    if (!mergeMe[i2].booleanValue() && newNVertices != 0 && currIndex != newNVertices) {
                        array.add(oldVertices.get(i2));
                        currIndex++;
                    }
                }
            }
        }
    }

    public static Array<Vector2> MergeIdenticalPoints(Array<Vector2> vertices) {
        Array<Vector2> results = new Array<>();
        for (int i = 0; i < vertices.size; i++) {
            Vector2 vOriginal = vertices.get(i);
            boolean alreadyExists = false;
            for (int j = 0; j < results.size; j++) {
                Vector2 v = results.get(j);
                if (vOriginal.equals(v)) {
                    alreadyExists = true;
                    break;
                }
            }
            if (!alreadyExists) {
                results.add(vertices.get(i));
            }
        }
        return results;
    }

    public static Array<Vector2> ReduceByDistance(Array<Vector2> vertices, float distance) {
        if (vertices.size >= 3) {
            Array<Vector2> simplified = new Array<>();
            for (int i = 0; i < vertices.size; i++) {
                Vector2 current = vertices.get(i);
                int ii = i + 1;
                if (ii >= vertices.size) {
                    ii = 0;
                }
                Vector2 next = vertices.get(ii);
                Vector2 diff = new Vector2(next.x - current.x, next.y - current.y);
                if (!(diff.len2() <= distance)) {
                    simplified.add(current);
                }
            }
            return simplified;
        }
        return vertices;
    }

    public static Array<Vector2> ReduceByNth(Array<Vector2> vertices, int nth) {
        if (vertices.size >= 3 && nth != 0) {
            Array<Vector2> result = new Array<>(vertices.size);
            for (int i = 0; i < vertices.size; i++) {
                if (i % nth != 0) {
                    result.add(vertices.get(i));
                }
            }
            return result;
        }
        return vertices;
    }
}

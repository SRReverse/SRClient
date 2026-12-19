package mobi.sr.game.car.physics;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Matrix3;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.google.firebase.analytics.FirebaseAnalytics;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes3.dex */
public class BodyEditorLoader {
    private final Model model;
    private final List<Vector2> vectorPool = new ArrayList();
    private final PolygonShape polygonShape = new PolygonShape();
    private final CircleShape circleShape = new CircleShape();
    private final Vector2 vec = new Vector2();

    public BodyEditorLoader(FileHandle file) {
        if (file == null) {
            throw new NullPointerException("file is null");
        }
        this.model = readJson(file.readString());
    }

    public BodyEditorLoader(String str) {
        if (str == null) {
            throw new NullPointerException("str is null");
        }
        this.model = readJson(str);
    }

    public void attachFixture(Body body, String name, FixtureDef fd, float scale, Vector2 point) {
        RigidBodyModel rbModel = this.model.rigidBodies.get(name);
        if (rbModel == null) {
            throw new RuntimeException("Name '" + name + "' was not found.");
        }
        Vector2 origin = this.vec.set(rbModel.origin).mul(new Matrix3().scale(scale, scale));
        int n = rbModel.polygons.size();
        for (int i = 0; i < n; i++) {
            PolygonModel polygon = rbModel.polygons.get(i);
            Vector2[] vertices = polygon.buffer;
            int nn = vertices.length;
            for (int ii = 0; ii < nn; ii++) {
                vertices[ii] = newVec().set(polygon.vertices.get(ii)).mul(new Matrix3().scale(scale, scale));
                vertices[ii].sub(origin);
                vertices[ii].add(point);
            }
            this.polygonShape.set(vertices);
            fd.shape = this.polygonShape;
            body.createFixture(fd);
            for (Vector2 vector2 : vertices) {
                free(vector2);
            }
        }
        int n2 = rbModel.circles.size();
        for (int i2 = 0; i2 < n2; i2++) {
            CircleModel circle = rbModel.circles.get(i2);
            Vector2 center = newVec().set(circle.center).mul(new Matrix3().scale(scale, scale));
            float radius = circle.radius * scale;
            this.circleShape.setPosition(center);
            this.circleShape.setRadius(radius);
            fd.shape = this.circleShape;
            body.createFixture(fd);
            free(center);
        }
    }

    public String getImagePath(String name) {
        RigidBodyModel rbModel = this.model.rigidBodies.get(name);
        if (rbModel == null) {
            throw new RuntimeException("Name '" + name + "' was not found.");
        }
        return rbModel.imagePath;
    }

    public Vector2 getOrigin(String name, float scale) {
        RigidBodyModel rbModel = this.model.rigidBodies.get(name);
        if (rbModel == null) {
            throw new RuntimeException("Name '" + name + "' was not found.");
        }
        return this.vec.set(rbModel.origin).mul(new Matrix3().scale(scale, scale));
    }

    public Model getInternalModel() {
        return this.model;
    }

    public static class Model {
        public final Map<String, RigidBodyModel> rigidBodies = new HashMap();
    }

    public static class RigidBodyModel {
        public String imagePath;
        public String name;
        public final Vector2 origin = new Vector2();
        public final List<PolygonModel> polygons = new ArrayList();
        public final List<CircleModel> circles = new ArrayList();
    }

    public static class PolygonModel {
        private Vector2[] buffer;
        public final List<Vector2> vertices = new ArrayList();
    }

    public static class CircleModel {
        public float radius;
        public final Vector2 center = new Vector2();
    }

    private Model readJson(String str) {
        Model m = new Model();
        JsonValue rootElem = new JsonReader().parse(str);
        JsonValue bodiesElems = rootElem.get("rigidBodies");
        for (int i = 0; i < bodiesElems.size; i++) {
            JsonValue bodyElem = bodiesElems.get(i);
            RigidBodyModel rbModel = readRigidBody(bodyElem);
            m.rigidBodies.put(rbModel.name, rbModel);
        }
        return m;
    }

    private RigidBodyModel readRigidBody(JsonValue bodyElem) {
        RigidBodyModel rbModel = new RigidBodyModel();
        rbModel.name = bodyElem.getString("name");
        rbModel.imagePath = bodyElem.getString("imagePath");
        JsonValue originElem = bodyElem.get(FirebaseAnalytics.Param.ORIGIN);
        rbModel.origin.x = originElem.getFloat("x");
        rbModel.origin.y = originElem.getFloat("y");
        JsonValue polygonsElem = bodyElem.get("polygons");
        for (int i = 0; i < polygonsElem.size; i++) {
            PolygonModel polygon = new PolygonModel();
            rbModel.polygons.add(polygon);
            JsonValue verticesElem = polygonsElem.get(i);
            for (int ii = 0; ii < verticesElem.size; ii++) {
                JsonValue vertexElem = verticesElem.get(ii);
                float x = vertexElem.getFloat("x");
                float y = vertexElem.getFloat("y");
                polygon.vertices.add(new Vector2(x, y));
            }
            polygon.buffer = new Vector2[polygon.vertices.size()];
        }
        JsonValue circlesElem = bodyElem.get("circles");
        for (int i2 = 0; i2 < circlesElem.size; i2++) {
            CircleModel circle = new CircleModel();
            rbModel.circles.add(circle);
            JsonValue circleElem = circlesElem.get(i2);
            circle.center.x = circleElem.getFloat("cx");
            circle.center.y = circleElem.getFloat("cy");
            circle.radius = circleElem.getFloat("r");
        }
        return rbModel;
    }

    private Vector2 newVec() {
        return this.vectorPool.isEmpty() ? new Vector2() : this.vectorPool.remove(0);
    }

    private void free(Vector2 v) {
        this.vectorPool.add(v);
    }
}

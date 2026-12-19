package mobi.sr.game.ui.help;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import java.io.IOException;
import java.io.StringWriter;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class TutorialConfig {
    public static final String DEFAULT_NEXT_TITLE_KEY = "L_NEXT_BUTTON";
    public static final String DEFAULT_SKIP_TITLE_KEY = "L_SKIP_BUTTON";
    public static final int DEFAULT_STICKER_INDEX = -1;
    public static final float DEFAULT_STICKER_WIDTH = 450.0f;
    private static final String KEY_NAME = "name";
    private static final String KEY_POSITION = "position";
    private static final String KEY_SCREENS = "screens";
    private static final String KEY_SKIP = "skip";
    private static final String KEY_TITLE = "title";
    private String name;
    private Vector2 skipPosition;
    private String skipTitle = DEFAULT_SKIP_TITLE_KEY;
    private Array<TutorialScreenConfig> screens = new Array<>();

    public TutorialConfig() {
    }

    public TutorialConfig(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSkipTitle() {
        return this.skipTitle;
    }

    public void setSkipTitle(String skipTitle) {
        this.skipTitle = skipTitle;
    }

    public Vector2 getSkipPosition() {
        return this.skipPosition;
    }

    public void setSkipPosition(Vector2 skipPosition) {
        this.skipPosition = skipPosition;
    }

    public Array<TutorialScreenConfig> getScreens() {
        return this.screens;
    }

    public void setScreens(Array<TutorialScreenConfig> screens) {
        this.screens = screens;
    }

    public static TutorialConfig from(JsonValue config) {
        TutorialConfig tutorial = new TutorialConfig();
        for (JsonValue element = config.child; element != null; element = element.next) {
            switch (element.name) {
                case "screens":
                    for (JsonValue screen = element.child; screen != null; screen = screen.next) {
                        tutorial.screens.add(TutorialScreenConfig.from(screen));
                    }
                    break;
                case "name":
                    tutorial.name = element.asString();
                    break;
                case "skip":
                    tutorial.skipTitle = element.getString("title", DEFAULT_SKIP_TITLE_KEY);
                    JsonValue pos = element.get("position");
                    if (pos != null) {
                        float[] coords = pos.asFloatArray();
                        tutorial.skipPosition = new Vector2(coords[0], coords[1]);
                        break;
                    } else {
                        break;
                    }
                    break;
            }
        }
        return tutorial;
    }

    public TutorialConfig copy() {
        return from(new JsonReader().parse(toJson()));
    }

    public String toJson() {
        StringWriter sw = new StringWriter(512);
        JsonWriter writer = new JsonWriter(sw);
        try {
            writer.object();
            if (!SRUtils.isEmpty(this.name)) {
                writer.set("name", this.name);
            }
            if (this.screens != null) {
                writer.array(KEY_SCREENS);
                for (int i = 0; i < this.screens.size; i++) {
                    writer.json(this.screens.get(i).toJson());
                }
                writer.pop();
            }
            if (!SRUtils.isEmpty(this.skipTitle) || this.skipPosition != null) {
                writer.object(KEY_SKIP);
                if (!SRUtils.isEmpty(this.skipTitle)) {
                    writer.set("title", this.skipTitle);
                }
                if (this.skipPosition != null) {
                    writer.array("position").value(Float.valueOf(this.skipPosition.x)).value(Float.valueOf(this.skipPosition.y)).pop();
                }
                writer.pop();
            }
            writer.pop();
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return sw.toString();
    }

    public static class TutorialScreenConfig {
        static final String KEY_ACTION = "action";
        static final String KEY_NEXT = "next";
        static final String KEY_POSITION = "position";
        static final String KEY_SKIP = "skip";
        static final String KEY_STICKER = "sticker";
        static final String KEY_STICKERS = "stickers";
        static final String KEY_TARGET = "target";
        static final String KEY_TITLE = "title";
        static final String KEY_TYPE = "type";
        private String actionTarget;
        private Vector2 nextPosition;
        private Array<TutorialStickerConfig> stickers = new Array<>();
        private String nextTitle = TutorialConfig.DEFAULT_NEXT_TITLE_KEY;
        private int nextStickerIndex = -1;
        private ActionType actionType = ActionType.CLICK;
        private boolean skip = true;

        public Array<TutorialStickerConfig> getStickers() {
            return this.stickers;
        }

        public void setStickers(Array<TutorialStickerConfig> stickers) {
            this.stickers = stickers;
        }

        public Vector2 getNextPosition() {
            return this.nextPosition;
        }

        public void setNextPosition(Vector2 nextPosition) {
            this.nextPosition = nextPosition;
        }

        public String getNextTitle() {
            return this.nextTitle;
        }

        public void setNextTitle(String nextTitle) {
            this.nextTitle = nextTitle;
        }

        public int getNextStickerIndex() {
            return this.nextStickerIndex;
        }

        public void setNextStickerIndex(int nextStickerIndex) {
            this.nextStickerIndex = nextStickerIndex;
        }

        public String getActionTarget() {
            return this.actionTarget;
        }

        public void setActionTarget(String actionTarget) {
            this.actionTarget = actionTarget;
        }

        public ActionType getActionType() {
            return this.actionType;
        }

        public void setActionType(ActionType actionType) {
            this.actionType = actionType;
        }

        public boolean isSkip() {
            return this.skip;
        }

        public void setSkip(boolean skip) {
            this.skip = skip;
        }

        public static TutorialScreenConfig from(JsonValue config) {
            TutorialScreenConfig screen = new TutorialScreenConfig();
            for (JsonValue element = config.child; element != null; element = element.next) {
                switch (element.name) {
                    case "stickers":
                        for (JsonValue sticker = element.child; sticker != null; sticker = sticker.next) {
                            screen.stickers.add(TutorialStickerConfig.from(sticker));
                        }
                        break;
                    case "next":
                        JsonValue pos = element.get("position");
                        if (pos != null) {
                            float[] coords = pos.asFloatArray();
                            screen.nextPosition = new Vector2(coords[0], coords[1]);
                        }
                        screen.nextTitle = element.getString("title", TutorialConfig.DEFAULT_NEXT_TITLE_KEY);
                        screen.nextStickerIndex = element.getInt(KEY_STICKER, -1);
                        JsonValue action = element.get("action");
                        if (action != null) {
                            screen.actionTarget = action.getString(KEY_TARGET, null);
                            screen.actionType = ActionType.byName(action.getString("type", null));
                            break;
                        } else {
                            break;
                        }
                        break;
                    case "skip":
                        screen.skip = element.asBoolean();
                        break;
                }
            }
            return screen;
        }

        public String toJson() {
            StringWriter sw = new StringWriter(512);
            JsonWriter writer = new JsonWriter(sw);
            try {
                writer.object();
                if (this.stickers != null) {
                    writer.array(KEY_STICKERS);
                    for (int i = 0; i < this.stickers.size; i++) {
                        writer.json(this.stickers.get(i).toJson());
                    }
                    writer.pop();
                }
                writer.object(KEY_NEXT);
                if (this.nextPosition != null) {
                    writer.array("position").value(Float.valueOf(this.nextPosition.x)).value(Float.valueOf(this.nextPosition.y)).pop();
                }
                if (!SRUtils.isEmpty(this.nextTitle)) {
                    writer.set("title", this.nextTitle);
                }
                if (this.nextStickerIndex > -1) {
                    writer.set(KEY_STICKER, Integer.valueOf(this.nextStickerIndex));
                }
                if (!SRUtils.isEmpty(this.actionTarget)) {
                    writer.object("action").set(KEY_TARGET, this.actionTarget).set("type", this.actionType).pop();
                }
                writer.pop();
                if (this.skip) {
                    writer.set(KEY_SKIP, true);
                }
                writer.pop();
                writer.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return sw.toString();
        }
    }

    public static class TutorialStickerConfig {
        static final String KEY_GRAVITY = "gravity";
        static final String KEY_POSITION = "position";
        static final String KEY_SKIP = "skip";
        static final String KEY_TARGET = "target";
        static final String KEY_TARGET_SHAPE = "targetShape";
        static final String KEY_TOPIC = "topic";
        static final String KEY_WIDTH = "width";
        private Vector2 position;
        private boolean skip;
        private String target;
        private String topic;
        private float width = 450.0f;
        private TargetShape targetShape = TargetShape.SQUARE;
        private Gravity gravity = Gravity.LEFT;

        public String getTopic() {
            return this.topic;
        }

        public void setTopic(String topic) {
            this.topic = topic;
        }

        public Vector2 getPosition() {
            return this.position;
        }

        public void setPosition(Vector2 position) {
            this.position = position;
        }

        public float getWidth() {
            return this.width;
        }

        public void setWidth(float width) {
            this.width = width;
        }

        public String getTarget() {
            return this.target;
        }

        public void setTarget(String target) {
            this.target = target;
        }

        public boolean isSkip() {
            return this.skip;
        }

        public TargetShape getTargetShape() {
            return this.targetShape;
        }

        public void setTargetShape(TargetShape targetShape) {
            this.targetShape = targetShape;
        }

        public Gravity getGravity() {
            return this.gravity;
        }

        public void setGravity(Gravity gravity) {
            this.gravity = gravity;
        }

        public static TutorialStickerConfig from(JsonValue config) {
            TutorialStickerConfig sticker = new TutorialStickerConfig();
            for (JsonValue element = config.child; element != null; element = element.next) {
                switch (element.name) {
                    case "topic":
                        sticker.topic = element.asString();
                        break;
                    case "position":
                        float[] coords = element.asFloatArray();
                        sticker.position = new Vector2(coords[0], coords[1]);
                        break;
                    case "width":
                        sticker.width = element.asFloat();
                        break;
                    case "target":
                        sticker.target = element.asString();
                        break;
                    case "targetShape":
                        sticker.targetShape = TargetShape.byName(element.asString());
                        break;
                    case "gravity":
                        sticker.gravity = Gravity.byName(element.asString());
                        break;
                    case "skip":
                        sticker.skip = element.asBoolean();
                        break;
                }
            }
            return sticker;
        }

        public String toJson() {
            StringWriter sw = new StringWriter(512);
            JsonWriter writer = new JsonWriter(sw);
            try {
                writer.object();
                if (this.position != null) {
                    writer.array("position").value(Float.valueOf(this.position.x)).value(Float.valueOf(this.position.y)).pop();
                }
                if (!SRUtils.isEmpty(this.topic)) {
                    writer.set(KEY_TOPIC, this.topic);
                }
                if (this.width > 0.0f) {
                    writer.set(KEY_WIDTH, Float.valueOf(this.width));
                }
                if (!SRUtils.isEmpty(this.topic)) {
                    writer.set(KEY_TARGET, this.target);
                }
                writer.set(KEY_TARGET_SHAPE, this.targetShape.getShape());
                if (this.skip) {
                    writer.set(KEY_SKIP, true);
                }
                writer.set(KEY_GRAVITY, this.gravity.toString());
                writer.pop();
                writer.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return sw.toString();
        }
    }

    public enum ActionType {
        CLICK("click"),
        DD("dd");

        private String name;

        ActionType(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        public static ActionType byName(String type) {
            for (ActionType actionType : values()) {
                if (actionType.getName().equalsIgnoreCase(type)) {
                    return actionType;
                }
            }
            return CLICK;
        }

        @Override // java.lang.Enum
        public String toString() {
            return name().toLowerCase();
        }
    }

    public enum TargetShape {
        SQUARE("square"),
        CIRCLE("circle");

        private String shape;

        TargetShape(String shape) {
            this.shape = shape;
        }

        public String getShape() {
            return this.shape;
        }

        public static TargetShape byName(String type) {
            for (TargetShape targetShape : values()) {
                if (targetShape.getShape().equalsIgnoreCase(type)) {
                    return targetShape;
                }
            }
            return SQUARE;
        }

        @Override // java.lang.Enum
        public String toString() {
            return name().toLowerCase();
        }
    }

    public enum Gravity {
        LEFT,
        TOP,
        RIGHT,
        BOTTOM;

        public static Gravity byName(String name) {
            return !SRUtils.isEmpty(name) ? valueOf(name.toUpperCase()) : LEFT;
        }

        @Override // java.lang.Enum
        public String toString() {
            return name().toLowerCase();
        }
    }
}

package mobi.sr.game.ui.help;

import com.badlogic.gdx.scenes.scene2d.Actor;
import java.util.Arrays;

/* JADX INFO: loaded from: classes3.dex */
public class HelpConfig {
    Actor actor;
    Object[] formatText;
    Object[] formatTitle;
    String topicId;
    float delay = 0.5f;
    String name = "";

    private HelpConfig(Actor actor, String topicId) {
        this.actor = actor;
        this.topicId = topicId;
    }

    public static HelpConfig from(Actor actor, String topicId) {
        if (actor == null || topicId == null) {
            throw new IllegalArgumentException("Neither actor or topicId can't be null");
        }
        return new HelpConfig(actor, topicId);
    }

    public HelpConfig delay(float delay) {
        this.delay = delay;
        return this;
    }

    public HelpConfig formatTitle(Object... args) {
        this.formatTitle = args;
        return this;
    }

    public HelpConfig formatText(Object... args) {
        this.formatText = args;
        return this;
    }

    public HelpConfig name(String name) {
        this.name = name;
        return this;
    }

    public String getName() {
        return this.name;
    }

    public String toString() {
        return "HelpConfig{actor=" + this.actor + ", topicId='" + this.topicId + "', delay=" + this.delay + ", formatTitle=" + Arrays.toString(this.formatTitle) + ", formatText=" + Arrays.toString(this.formatText) + '}';
    }
}

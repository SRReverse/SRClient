package mobi.sr.game.ui;

import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import mobi.sr.game.ui.base.CompleteHandler;

/* JADX INFO: loaded from: classes3.dex */
public final class SRActions {
    private SRActions() {
    }

    public static CompleteAction complete(CompleteHandler handler) {
        CompleteAction action = (CompleteAction) Actions.action(CompleteAction.class);
        action.setHandler(handler);
        return action;
    }

    public static EmptyAction empty() {
        EmptyAction action = (EmptyAction) Actions.action(EmptyAction.class);
        return action;
    }
}

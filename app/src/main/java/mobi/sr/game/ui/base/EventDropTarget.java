package mobi.sr.game.ui.base;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import mobi.sr.game.SRGame;
import mobi.sr.game.event.DropEvent;

/* JADX INFO: loaded from: classes3.dex */
public abstract class EventDropTarget extends DragAndDrop.Target {
    public EventDropTarget(Actor actor) {
        super(actor);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
    public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
        SRGame.getInstance().getGlobalBus().post(new DropEvent(x, y, pointer, source, payload)).now();
    }
}

package mobi.sr.game.ui.utils;

import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import java.util.Stack;

/* JADX INFO: loaded from: classes3.dex */
public class FrameBufferManager {
    private Stack<FrameBuffer> stack = new Stack<>();

    public void begin(FrameBuffer buffer) {
        if (!this.stack.isEmpty()) {
            this.stack.peek().end();
        }
        this.stack.push(buffer).begin();
    }

    public void end() {
        this.stack.pop().end();
        if (!this.stack.isEmpty()) {
            this.stack.peek().begin();
        }
    }
}

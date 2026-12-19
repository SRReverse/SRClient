package mobi.sr.game.ui.paint;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.car.paint.PaintCmd;

/* JADX INFO: loaded from: classes3.dex */
public class CommandList extends Container implements Disposable {
    private Array<CommandItem> items;
    private CommandListListener listener;
    private SRScrollPane pane;
    private static final String TAG = CommandList.class.getSimpleName();
    private final CommandItem.CommandItemListener itemListener = new CommandItem.CommandItemListener() { // from class: mobi.sr.game.ui.paint.CommandList.1
        @Override // mobi.sr.game.ui.paint.CommandItem.CommandItemListener
        public void removeClicked(CommandItem sender) {
            CommandList.this.removeCommand(sender);
            if (CommandList.this.listener != null) {
                CommandList.this.listener.removeCommand(sender);
            }
        }
    };
    private VerticalGroup group = new VerticalGroup();

    public interface CommandListListener {
        void removeCommand(CommandItem commandItem);
    }

    private CommandList() {
        this.group.fill();
        this.pane = new SRScrollPane(this.group);
        this.pane.setFillParent(true);
        addActor(this.pane);
        this.items = new Array<>();
    }

    public static CommandList newInstance() {
        CommandList instance = new CommandList();
        return instance;
    }

    public void addCommand(CommandItem commandItem) {
        this.group.addActor(commandItem);
        this.items.add(commandItem);
        commandItem.setListener(this.itemListener);
    }

    public void removeCommand(CommandItem commandItem) {
        this.group.removeActor(commandItem);
        this.items.removeValue(commandItem, true);
        commandItem.dispose();
    }

    public CommandItem findCommand(PaintCmd cmd) {
        for (CommandItem item : this.items) {
            if (item.getCommand() == cmd) {
                return item;
            }
        }
        return null;
    }

    public void removeCommand(PaintCmd cmd) {
        CommandItem item = findCommand(cmd);
        if (item != null) {
            removeCommand(item);
        } else {
            Gdx.app.debug(TAG, "command not found in CommandList");
        }
    }

    public void removeAllCommands() {
        for (CommandItem item : this.items) {
            this.group.removeActor(item);
            item.dispose();
        }
        this.items.clear();
    }

    public boolean isEmpty() {
        return this.items.size == 0;
    }

    public void setListener(CommandListListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        int size = this.items.size;
        for (int i = 0; i < size; i++) {
            CommandItem item = this.items.get(i);
            item.dispose();
        }
        this.items.clear();
    }
}

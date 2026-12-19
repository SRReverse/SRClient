package mobi.sr.game.console.commands;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;
import mobi.sr.logic.chat.ChatMessage;
import mobi.sr.logic.chat.ChatRoomType;

/* JADX INFO: loaded from: classes3.dex */
public class SendMessage extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "send";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        if (args.size() < 3) {
            System.out.println("Missing args!");
            return;
        }
        String type = args.get(1);
        String message = args.get(2);
        ChatRoomType t = ChatRoomType.PUBLIC;
        try {
            t = ChatRoomType.valueOf(type.toUpperCase());
        } catch (Exception e) {
            System.out.println("Available chat room types:");
            System.out.println(ChatRoomType.LOCKED);
            System.out.println(ChatRoomType.PUBLIC);
            System.out.println(ChatRoomType.PRIVATE);
            System.out.println(ChatRoomType.TAXI);
        }
        try {
            ChatMessage chatMessage = SRGame.getInstance().getController().createMessage(message);
            SRGame.getInstance().getController().sendChatMessage(t, chatMessage);
        } catch (GameException ge) {
            ge.printStackTrace();
        }
    }
}

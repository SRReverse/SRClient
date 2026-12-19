package mobi.sr.game.console.commands;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;
import mobi.sr.logic.mail.MailMessage;

/* JADX INFO: loaded from: classes3.dex */
public class SendMail extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "sendMail";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        if (args.size() == 3) {
            String title = args.get(1);
            String msg = args.get(2);
            MailMessage mailMessage = MailMessage.create(SRGame.getInstance().getUser().getId(), title, msg);
            try {
                SRGame.getInstance().getController().sendMail(mailMessage);
                return;
            } catch (GameException ex) {
                ex.printStackTrace();
                return;
            }
        }
        System.out.println("Missing args!");
    }

    @Override // mobi.square.console.Command
    public String getHelp() {
        return null;
    }
}

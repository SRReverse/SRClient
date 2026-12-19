package mobi.sr.game.console.commands;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class SetMoney extends Command {
    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        if (args.size() <= 1) {
            System.out.println("Missing args!");
            return;
        }
        User user = SRGame.getInstance().getUser();
        Money.MoneyBuilder builder = Money.newBuilder();
        builder.setMoney(user.getMoney());
        if (args.size() > 1 && !args.get(1).equals("-")) {
            builder.setMoney(Integer.parseInt(args.get(1)));
        }
        if (args.size() > 2 && !args.get(2).equals("-")) {
            builder.setGold(Integer.parseInt(args.get(2)));
        }
        if (args.size() > 3 && !args.get(3).equals("-")) {
            builder.setTournamentPoints(Integer.parseInt(args.get(3)));
        }
        if (args.size() > 4 && !args.get(4).equals("-")) {
            builder.setTopPoints(Integer.parseInt(args.get(4)));
        }
        if (args.size() > 5 && !args.get(5).equals("-")) {
            builder.setUpgradePoints(Integer.parseInt(args.get(5)));
        }
        try {
            SRGame.getInstance().getController().setMoney(builder.build());
        } catch (GameException ex) {
            ex.printStackTrace();
        }
    }
}

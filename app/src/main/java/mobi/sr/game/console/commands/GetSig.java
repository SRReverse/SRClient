package mobi.sr.game.console.commands;

import java.util.Arrays;
import java.util.List;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;
import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class GetSig extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "getSig";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        System.out.println(String.format("carId: %d, sig: %s", Long.valueOf(userCar.getId()), Arrays.toString(userCar.getSig())));
    }

    @Override // mobi.square.console.Command
    public String getHelp() {
        return null;
    }
}

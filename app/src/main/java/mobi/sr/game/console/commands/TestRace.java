package mobi.sr.game.console.commands;

import java.util.List;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;
import mobi.sr.game.screens.RaceScreen;
import mobi.sr.logic.database.TrackDatabase;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.track.BaseTrack;
import mobi.sr.logic.race.track.Track;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class TestRace extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "testRace";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        int baseTrackId = Integer.parseInt(args.get(1));
        BaseTrack baseTrack = TrackDatabase.get(baseTrackId);
        Track track = Track.newInstance(baseTrack, TimesOfDay.NIGHT);
        track.setDistance(2000.0f);
        track.setGroundStep(0.2f);
        track.setBrakeDistance(100.0f);
        track.setFrequency(0.25f);
        track.setLacunarity(0.5f);
        track.setPersistence(0.7f);
        track.setOctaveCount(4);
        if (args.size() >= 3) {
            track.setFinishLineY1(Float.parseFloat(args.get(2)));
        }
        if (args.size() >= 4) {
            track.setFinishLineY2(Float.parseFloat(args.get(3)));
        }
        SRGame game = SRGame.getInstance();
        RaceScreen screen = new RaceScreen(game, RaceType.NONE, track, game.getUser().getGarage().getCurrentCar(), null, null);
        game.loadScreen(screen);
    }

    @Override // mobi.square.console.Command
    public String getHelp() {
        return null;
    }
}

package mobi.sr.game.logic;

import mobi.sr.logic.race.StartParams;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.race.track.Track;

/* JADX INFO: loaded from: classes3.dex */
public class CreateRaceResult {
    private Enemy enemy;
    private StartParams params;
    private Track track;

    public CreateRaceResult(StartParams params, Track track, Enemy enemy) {
        this.params = params;
        this.track = track;
        this.enemy = enemy;
    }

    public StartParams getParams() {
        return this.params;
    }

    public Track getTrack() {
        return this.track;
    }

    public Enemy getEnemy() {
        return this.enemy;
    }
}

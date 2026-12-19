package mobi.sr.logic.race;

import mobi.square.common.exception.GameException;
import mobi.sr.logic.race.award.RaceAward;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.race.strategy.IRaceStrategy;
import mobi.sr.logic.race.strategy.RaceStrategyFactory;
import mobi.sr.logic.race.track.Track;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class Race {
    private IRaceStrategy strategy;
    private Track track;
    private RaceType type;

    public Race(User parent, Enemy enemy, Track track, StartParams params) {
        this.track = null;
        this.type = RaceType.NONE;
        this.strategy = null;
        this.track = track;
        this.type = params.getType();
        this.strategy = RaceStrategyFactory.createStrategy(parent, enemy, params);
    }

    public void startRace(StartParams params) throws GameException {
        this.strategy.preRaceCheck(params);
        this.strategy.withdrawFuel();
    }

    public RaceAward generateAward(FinishParams params) throws GameException {
        RaceAward award = this.strategy.generateAward(params);
        return award;
    }

    public void endRace(RaceAward award, FinishParams params) throws GameException {
        this.strategy.postRaceCheck(params);
        this.strategy.update(params, award);
    }

    public void brake() throws GameException {
        this.strategy.brakeRace();
    }

    public IRaceStrategy getStrategy() {
        return this.strategy;
    }

    public RaceType getType() {
        return this.type;
    }

    public Track getTrack() {
        return this.track;
    }

    public Enemy getEnemy() {
        return this.strategy.getEnemy();
    }
}

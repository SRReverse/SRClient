package mobi.sr.logic.race;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.race.award.RaceAward;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.race.enemies.PointsEnemies;
import mobi.sr.logic.race.track.Track;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class RaceController implements IRaceController {
    private final User parent;
    private Race race = null;
    private boolean isFinished = true;

    public RaceController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.race.IRaceController
    public void updateEnemies() throws GameException {
        this.parent.getQuests().notifyQuests(this.parent, Methods.updateEnemies.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.race.IRaceController
    public void updatePointsEnemies() throws GameException {
        this.parent.getQuests().notifyQuests(this.parent, Methods.updatePointsEnemies.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.race.IRaceController
    public void updatePointsEnemies(PointsEnemies enemies) throws GameException {
        this.parent.setPointsEnemies(enemies);
        this.parent.getPointsEnemies().setNeedUpdate(false);
    }

    @Override // mobi.sr.logic.race.IRaceController
    public void createRace(StartParams params) throws GameException {
        if (!isFinished()) {
            brakeRace();
        }
    }

    @Override // mobi.sr.logic.race.IRaceController
    public void getRaceAward(FinishParams params) throws GameException {
    }

    @Override // mobi.sr.logic.race.IRaceController
    public boolean brakeRace() throws GameException {
        if (this.race == null || isFinished()) {
            return false;
        }
        this.race.brake();
        setFinished(true);
        this.parent.getQuests().notifyQuests(this.parent, Methods.brakeRace.getId(), new Object[0]);
        return true;
    }

    @Override // mobi.sr.logic.race.IRaceController
    public void startRace(Enemy enemy, Track track, StartParams params) throws GameException {
        if (!isFinished()) {
            throw new GameException(Error.RACE_NOT_FINISHED);
        }
        this.race = new Race(this.parent, enemy, track, params);
        this.race.startRace(params);
        setFinished(false);
        this.parent.getQuests().notifyQuests(this.parent, Methods.createRace.getId(), params);
    }

    @Override // mobi.sr.logic.race.IRaceController
    public void endRace(RaceAward award, FinishParams params) throws GameException {
        if (this.race == null || this.race.getType() != params.getType()) {
            throw new GameException(Error.RACE_NOT_STARTED_OR_TYPE_IS_DIFFERENT);
        }
        if (isFinished()) {
            throw new GameException(Error.RACE_ALRADY_FINISHED);
        }
        setFinished(true);
        this.race.endRace(award, params);
        this.parent.getQuests().notifyQuests(this.parent, Methods.getRaceAward.getId(), params, award);
    }

    public Race getRace() {
        return this.race;
    }

    public boolean isFinished() {
        return this.isFinished;
    }

    public void setFinished(boolean isFinished) {
        this.isFinished = isFinished;
    }
}

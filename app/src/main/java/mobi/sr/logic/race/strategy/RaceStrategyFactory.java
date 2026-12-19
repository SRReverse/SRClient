package mobi.sr.logic.race.strategy;

import mobi.sr.logic.race.StartParams;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class RaceStrategyFactory {
    public static IRaceStrategy createStrategy(User user, Enemy enemy, StartParams params) {
        switch (params.getType()) {
            case RACE:
                return new RaceStrategy(user, enemy);
            case TIME:
                return new TimeRaceStrategy(user);
            case TOURNAMENT:
                return new TournamentRaceStrategy(user, enemy, params);
            case POINTS:
                return new PointsRaceStrategy(user, enemy);
            case CHALLENGE:
                return new ChallengeRaceStrategy(user, params);
            case TEST804:
                return new TestRaceStrategy804(user);
            case TEST402:
                return new TestRaceStrategy402(user);
            case CHAT:
                return new ChatRaceStrategy(user, enemy);
            case SHADOW:
                return new ShadowRaceStrategy(user);
            case ONLINE:
                return new OnlineRaceStrategy(user);
            default:
                throw new IllegalArgumentException();
        }
    }
}

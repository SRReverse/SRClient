package mobi.sr.logic.challenge;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeController {
    private final User parent;

    public ChallengeController(User parent) {
        this.parent = parent;
    }

    public void selectCar(int challengeId, int challengeTrackId, long carId) throws GameException {
        ChallengeItem challenge = this.parent.getChallenges(true).getChallengeById(challengeId);
        if (challenge == null) {
            throw new GameException(Error.CHALLEGE_NOT_FOUND);
        }
        ChallengeTrack track = challenge.getTrackById(challengeTrackId);
        if (track == null) {
            throw new GameException(Error.CHALLEGE_TRACK_NOT_FOUND);
        }
        if (this.parent.getGarage().getCar(carId) == null) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        UserCar car = track.getCars().get(Long.valueOf(carId));
        if (car == null) {
            throw new GameException(Error.INVALID_CAR_TO_CHALLENGE);
        }
        track.setCarId(carId);
    }
}

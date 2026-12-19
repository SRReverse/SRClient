package mobi.sr.logic.top;

import mobi.square.common.exception.GameException;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class TopController implements ITopController {
    private final User parent;

    public TopController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.top.ITopController
    public void onTopPlaceChanged(int place) throws GameException {
        this.parent.getTop().changePlace(place);
        this.parent.getPointsEnemies().updateList(place);
    }

    @Override // mobi.sr.logic.top.ITopController
    public void onTopRatingChanged(int rating) throws GameException {
        this.parent.getTop().changeRating(rating);
    }

    @Override // mobi.sr.logic.top.ITopController
    public void updateTop() throws GameException {
    }

    @Override // mobi.sr.logic.top.ITopController
    public void updateTop(Top top) {
        this.parent.getTop().update(top);
    }
}

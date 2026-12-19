package mobi.sr.logic.dyno;

import mobi.square.common.exception.GameException;

/* JADX INFO: loaded from: classes3.dex */
public interface IDynoController {
    void loadDynoTest(long j) throws GameException;

    void saveDynoTest(DynoTest dynoTest) throws GameException;

    void startDynoTest(long j) throws GameException;

    void updateDyno(Dyno dyno) throws GameException;
}

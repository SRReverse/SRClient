package mobi.sr.logic.tournament;

/* JADX INFO: loaded from: classes3.dex */
public interface ITournamentListener {
    void onTournamentFinish(Tournament tournament);

    void onTournamentSchedule(Tournament tournament);

    void onTournamentStart(Tournament tournament);
}

package mobi.sr.game.ui.notify.events;

import mobi.sr.logic.tournament.Tournament;

/* JADX INFO: loaded from: classes3.dex */
public class OnTournamentEvent {
    private Tournament tournament;

    public OnTournamentEvent(Tournament tournament) {
        this.tournament = tournament;
    }

    public Tournament getTournament() {
        return this.tournament;
    }

    public static class OnTournamentStartEvent extends OnTournamentEvent {
        public OnTournamentStartEvent(Tournament tournament) {
            super(tournament);
        }
    }

    public static class OnTournamentFinishEvent extends OnTournamentEvent {
        public OnTournamentFinishEvent(Tournament tournament) {
            super(tournament);
        }
    }

    public static class OnTournamentScheduleEvent extends OnTournamentEvent {
        public OnTournamentScheduleEvent(Tournament tournament) {
            super(tournament);
        }
    }
}

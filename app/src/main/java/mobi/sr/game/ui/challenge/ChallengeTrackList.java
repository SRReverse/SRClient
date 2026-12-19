package mobi.sr.game.ui.challenge;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.challenge.ChallengeItem;
import mobi.sr.logic.challenge.ChallengeTrack;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeTrackList extends Container {
    private ChallengeItem challengeItem;
    private ChallengeTrackListListener listener;
    private SRScrollPane pane;
    private final ChallengeTrackWidget.ChallengeTrackWidgetListener challengeTrackWidgetListener = new ChallengeTrackWidget.ChallengeTrackWidgetListener() { // from class: mobi.sr.game.ui.challenge.ChallengeTrackList.1
        @Override // mobi.sr.game.ui.challenge.ChallengeTrackWidget.ChallengeTrackWidgetListener
        public void clicked(ChallengeTrackWidget sender) {
            if (ChallengeTrackList.this.listener != null) {
                ChallengeTrackList.this.listener.challengeTrackClicked(sender.getChallengeTrack());
            }
        }
    };
    private Table root = new Table();

    public interface ChallengeTrackListListener {
        void challengeTrackClicked(ChallengeTrack challengeTrack);
    }

    private ChallengeTrackList() {
        this.root.defaults().pad(16.0f);
        Table t = new Table() { // from class: mobi.sr.game.ui.challenge.ChallengeTrackList.2
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                ChallengeTrackList.this.root.setCullingArea(cullingArea);
            }
        };
        t.add(this.root).expand().top().fillX();
        this.pane = new SRScrollPane(t);
        this.pane.setFillParent(true);
        addActor(this.pane);
    }

    public static ChallengeTrackList newInstance() {
        ChallengeTrackList instance = new ChallengeTrackList();
        return instance;
    }

    public ChallengeItem getChallengeItem() {
        return this.challengeItem;
    }

    public void setChallengeItem(ChallengeItem challengeItem) {
        this.challengeItem = challengeItem;
        this.root.clear();
        if (challengeItem != null) {
            for (ChallengeTrack challengeTrack : challengeItem.getTrackList()) {
                ChallengeTrackWidget widget = ChallengeTrackWidget.newInstance();
                widget.setChallengeTrack(challengeTrack);
                widget.setListener(this.challengeTrackWidgetListener);
                Cell<?> cell = this.root.add(widget);
                if (cell.getColumn() == 2) {
                    cell.row();
                }
            }
        }
    }

    public void setListener(ChallengeTrackListListener listener) {
        this.listener = listener;
    }
}

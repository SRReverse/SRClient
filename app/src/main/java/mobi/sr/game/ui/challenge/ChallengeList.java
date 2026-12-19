package mobi.sr.game.ui.challenge;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.challenge.ChallengeItem;
import mobi.sr.logic.challenge.Challenges;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeList extends Container {
    private Challenges challenges;
    private ChallengeListListener listener;
    private SRScrollPane pane;
    private Array<ChallengeWidget> widgets;
    private final ChallengeWidget.ChallengeWidgetListener challengeWidgetListener = new ChallengeWidget.ChallengeWidgetListener() { // from class: mobi.sr.game.ui.challenge.ChallengeList.1
        @Override // mobi.sr.game.ui.challenge.ChallengeWidget.ChallengeWidgetListener
        public void clicked(ChallengeWidget sender) {
            if (ChallengeList.this.listener != null) {
                ChallengeList.this.listener.challengeClicked(sender.getChallengeItem());
            }
        }
    };
    private Table root = new Table();

    public interface ChallengeListListener {
        void challengeClicked(ChallengeItem challengeItem);
    }

    private ChallengeList() {
        this.root.defaults().pad(16.0f).expandX();
        addActor(this.root);
        Table t = new Table() { // from class: mobi.sr.game.ui.challenge.ChallengeList.2
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                ChallengeList.this.root.setCullingArea(cullingArea);
            }
        };
        t.add(this.root).grow();
        this.pane = new SRScrollPane(t);
        this.pane.setFillParent(true);
        addActor(this.pane);
        this.challenges = null;
        this.widgets = new Array<>();
    }

    public static ChallengeList newInstance() {
        ChallengeList instance = new ChallengeList();
        return instance;
    }

    public Challenges getChallenges() {
        return this.challenges;
    }

    public void setChallenges(Challenges challenges) {
        this.challenges = challenges;
        this.root.clear();
        this.widgets.clear();
        if (challenges != null) {
            for (ChallengeItem challengeItem : challenges.getChallengeList()) {
                ChallengeWidget widget = ChallengeWidget.newInstance(challengeItem);
                widget.setListener(this.challengeWidgetListener);
                this.root.add(widget);
                this.widgets.add(widget);
            }
        }
        ChallengeWidget active = null;
        for (ChallengeWidget widget2 : this.widgets) {
            if (widget2.getChallengeItem().isActive()) {
                active = widget2;
                break;
            }
        }
        this.root.validate();
        this.pane.validate();
        if (active != null) {
            this.pane.scrollTo(active.getX(1) - (this.pane.getScrollWidth() * 0.5f), active.getY(1) - (this.pane.getScrollHeight() * 0.5f), this.pane.getScrollWidth(), this.pane.getScrollHeight());
            this.pane.updateVisualScroll();
        }
    }

    public void setListener(ChallengeListListener listener) {
        this.listener = listener;
    }
}

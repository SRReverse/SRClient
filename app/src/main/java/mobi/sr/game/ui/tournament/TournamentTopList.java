package mobi.sr.game.ui.tournament;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.TournamentTopItem;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentTopList extends Container implements Disposable {
    private final TextureAtlas atlasTournament;
    private SRScrollPane pane;
    private Table root;
    private Tournament tournament;
    private Array<TournamentTopWidget> widgets;
    private Image background = new Image();

    private TournamentTopList(TextureAtlas atlas) {
        this.atlasTournament = atlas;
        this.background.setFillParent(true);
        this.background.setPatch(atlas.createPatch("top_list_bg"));
        addActor(this.background);
        this.root = new Table();
        Table t = new Table();
        t.padTop(12.0f);
        t.padBottom(12.0f);
        t.padLeft(12.0f);
        t.padRight(12.0f);
        t.add(this.root).expand().fillX().top();
        this.pane = new SRScrollPane(t);
        this.pane.setFillParent(true);
        addActor(this.pane);
        this.widgets = new Array<>();
    }

    public static TournamentTopList newInstance(TextureAtlas atlas) {
        TournamentTopList instance = new TournamentTopList(atlas);
        return instance;
    }

    public Tournament getTournament() {
        return this.tournament;
    }

    public void setTouranament(Tournament tournament) {
        this.tournament = tournament;
        clearAll();
        if (tournament != null) {
            List<TournamentTopItem> list = tournament.getTop();
            int size = list.size();
            for (int i = 0; i < size; i++) {
                TournamentTopItem item = list.get(i);
                TournamentTopWidget widget = TournamentTopWidget.newInstance(this.atlasTournament);
                widget.setTournamentTopItem(item);
                this.widgets.add(widget);
                if (item.getId() == SRGame.getInstance().getUser().getId() && i > 0 && item.getPlace() - list.get(i - 1).getPlace() > 1) {
                    Image line = new Image();
                    line.setRegion(this.atlasTournament.findRegion("top_devider"));
                    this.root.add(line).padTop(6.0f).padBottom(6.0f).growX().row();
                }
                this.root.add(widget).padTop(6.0f).padBottom(6.0f).growX().row();
            }
        }
    }

    private void clearAll() {
        this.root.clear();
        for (TournamentTopWidget widget : this.widgets) {
            widget.dispose();
        }
        this.widgets.clear();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        clearAll();
    }
}

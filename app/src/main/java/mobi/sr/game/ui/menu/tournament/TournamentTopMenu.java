package mobi.sr.game.ui.menu.tournament;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.TournamentStage;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.menu.MenuTitle;
import mobi.sr.game.ui.tournament.TournamentTopList;
import mobi.sr.logic.tournament.Tournament;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentTopMenu extends MenuBase implements Disposable {
    private Image background;
    private TournamentTopMenuListener listener;
    private MenuTitle menuTitle;
    private Tournament tournament;
    private TournamentTopList tournamentTopList;

    public static class TournamentTopMenuListener extends MenuBase.AbstractMenuBaseListener {
    }

    public TournamentTopMenu(TournamentStage stage) {
        super(stage, false);
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        TextureAtlas atlasTournament = SRGame.getInstance().getAtlas("atlas/Tournament.pack");
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasCommon.findRegion("menu_bg_gray"));
        addActor(this.background);
        this.background.toBack();
        this.menuTitle = MenuTitle.newInstance(MenuTitle.MenuTitleColor.ORANGE, SRGame.getInstance().getString("L_TOURNAMENT_TOP_MENU_TITLE", new Object[0]));
        addActor(this.menuTitle);
        this.tournamentTopList = TournamentTopList.newInstance(atlasTournament);
        addActor(this.tournamentTopList);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.tournamentTopList.setSize(width - 64.0f, getHeight() - this.menuTitle.getPrefHeight());
        this.tournamentTopList.setPosition(32.0f, -this.tournamentTopList.getHeight());
        this.menuTitle.setSize(width * 0.5f, this.menuTitle.getPrefHeight());
        this.menuTitle.setPosition((width - this.menuTitle.getWidth()) * 0.5f, height);
        this.background.addAction(transparent000Action());
        this.menuTitle.addAction(moveToAction((width - this.menuTitle.getWidth()) * 0.5f, getHeight() - this.menuTitle.getPrefHeight()));
        this.tournamentTopList.addAction(moveToAction(32.0f, 32.0f));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.menuTitle.addAction(moveToAction((width - this.menuTitle.getWidth()) * 0.5f, height));
        this.tournamentTopList.addAction(moveToAction(32.0f, -this.tournamentTopList.getHeight()));
        this.background.addAction(transparent100Action());
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.tournamentTopList.dispose();
    }

    public Tournament getTournament() {
        return this.tournament;
    }

    public void setTournament(Tournament tournament) {
        this.tournament = tournament;
        this.tournamentTopList.setTouranament(tournament);
    }

    public void setListener(TournamentTopMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}

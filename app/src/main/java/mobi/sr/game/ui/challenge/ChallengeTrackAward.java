package mobi.sr.game.ui.challenge;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.menu.MenuTitle;
import mobi.sr.game.ui.tournament.LootWidget;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.challenge.BaseChallengeTrack;
import mobi.sr.logic.challenge.ChallengeTrack;
import mobi.sr.logic.database.LootDatabase;
import mobi.sr.logic.loot.LootList;
import mobi.sr.logic.loot.base.BaseLoot;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeTrackAward extends Container {
    private static final int MAX_ITEMS_PER_ROW = 8;
    private AwardWidget awardWidget;
    private MenuTitle title;
    private Table root = new Table();

    private ChallengeTrackAward() {
        this.root.setFillParent(true);
        addActor(this.root);
        this.title = MenuTitle.newInstance(MenuTitle.MenuTitleColor.ORANGE, SRGame.getInstance().getString("L_CHALLENGE_TRACK_AWARD_TITLE", new Object[0]));
        this.awardWidget = AwardWidget.newInstance();
        this.root.add(this.title).expandX().fill(0.6f, 1.0f).padTop(30.0f).row();
        this.root.add(this.awardWidget).expand().top().fillX().row();
    }

    public static ChallengeTrackAward newInstance() {
        ChallengeTrackAward instance = new ChallengeTrackAward();
        return instance;
    }

    public void setChallengeTrack(ChallengeTrack challengeTrack) {
        this.awardWidget.setChallengeTrack(challengeTrack);
    }

    public static class AwardWidget extends Container {
        private MoneyWidget award;
        private Table loots;
        private Table root = new Table();

        private AwardWidget() {
            this.root.setFillParent(true);
            addActor(this.root);
            MoneyWidget.MoneyWidgetStyle styleAward = MoneyWidget.MoneyWidgetStyle.newColoredDefault();
            styleAward.fontSize = 48.0f;
            this.award = MoneyWidget.newInstance(styleAward, true);
            this.root.add(this.award).expandX().padBottom(12.0f).row();
            this.loots = new Table();
            this.loots.defaults().expandX();
            this.root.add(this.loots).fillX();
        }

        public static AwardWidget newInstance() {
            AwardWidget instance = new AwardWidget();
            return instance;
        }

        void setChallengeTrack(ChallengeTrack challengeTrack) {
            this.loots.clear();
            if (challengeTrack != null) {
                BaseChallengeTrack base = challengeTrack.getBase();
                if (!SRUtils.moneyIsZero(base.getAward())) {
                    this.award.setPrice(base.getAward());
                }
                LootList list = LootDatabase.get(base.getLootId());
                if (list != null) {
                    Table table = new Table();
                    table.defaults().pad(16.0f);
                    this.loots.add(table).row();
                    for (BaseLoot loot : list.getList()) {
                        LootWidget widget = LootWidget.newInstance(loot, 150.0f);
                        if ((table.add(widget).getColumn() + 1) / 8 == 1) {
                            table = new Table();
                            table.defaults().pad(16.0f);
                            this.loots.add(table).row();
                        }
                    }
                }
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }
    }
}

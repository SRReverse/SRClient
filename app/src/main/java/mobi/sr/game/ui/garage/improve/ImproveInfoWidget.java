package mobi.sr.game.ui.garage.improve;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.UpgradeDescriptionWidget;
import mobi.sr.game.ui.UpgradeProperty;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.upgrades.CarUpgrade;

/* JADX INFO: loaded from: classes3.dex */
public class ImproveInfoWidget extends BackgroundTable {
    private Image arrowLeft;
    private Image arrowRight;
    private ImprovedUpgradeFrameWidget improvedUpgradeFrameWidget;
    private Table root;
    private Table table;
    private UpgradeFrameWidget upgradeFrameWidget;

    private ImproveInfoWidget() {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        this.root = getRoot();
        this.root.setFillParent(true);
        addActor(this.root);
        this.arrowLeft = new Image();
        this.arrowLeft.setRegion(atlasGarage.findRegion("improve_arrow_left"));
        this.arrowLeft.setMinPref(true);
        this.table = new Table();
        this.upgradeFrameWidget = UpgradeFrameWidget.newInstance();
        this.improvedUpgradeFrameWidget = ImprovedUpgradeFrameWidget.newInstance();
        this.table.add(this.upgradeFrameWidget).padBottom(24.0f).row();
        this.table.add(this.improvedUpgradeFrameWidget).row();
        this.arrowRight = new Image();
        this.arrowRight.setRegion(atlasGarage.findRegion("improve_arrow_right"));
        this.arrowRight.setMinPref(true);
        this.root.add(this.arrowLeft);
        this.root.add(this.table);
        this.root.add(this.arrowRight);
        pack();
        this.improvedUpgradeFrameWidget.setComparatorSource(new UpgradeWidget.UpgradeComparatorSource() { // from class: mobi.sr.game.ui.garage.improve.ImproveInfoWidget.1
            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeComparatorSource
            public UpgradeWidget<?> getCompareSource(UpgradeWidget<?> asked) {
                return ImproveInfoWidget.this.upgradeFrameWidget.getUpgradeWidget();
            }
        });
    }

    public static ImproveInfoWidget newInstance() {
        ImproveInfoWidget instance = new ImproveInfoWidget();
        return instance;
    }

    public void showEmpty() {
        this.upgradeFrameWidget.showEmpty();
        this.improvedUpgradeFrameWidget.showEmpty();
    }

    public void showCarUpgrade(CarUpgrade carUpgrade, CarUpgrade nextCarUpgrade, float chance) {
        this.upgradeFrameWidget.showCarUpgrade(carUpgrade);
        this.improvedUpgradeFrameWidget.showNextCarUpgrade(carUpgrade, nextCarUpgrade, chance);
        UpgradeDescriptionWidget desc1 = this.upgradeFrameWidget.getUpgradeDescriptionWidget();
        UpgradeDescriptionWidget desc2 = this.improvedUpgradeFrameWidget.getUpgradeDescriptionWidget();
        float maxWidth1 = 0.0f;
        float maxWidth2 = 0.0f;
        for (UpgradeProperty property : desc1.getProperties()) {
            maxWidth1 = Math.max(maxWidth1, property.getTableValue().getPrefWidth());
            maxWidth2 = Math.max(maxWidth2, property.getTableDifference().getPrefWidth());
        }
        for (UpgradeProperty property2 : desc2.getProperties()) {
            maxWidth1 = Math.max(maxWidth1, property2.getTableValue().getPrefWidth());
            maxWidth2 = Math.max(maxWidth2, property2.getTableDifference().getPrefWidth());
        }
        for (UpgradeProperty property3 : desc1.getProperties()) {
            property3.getCellTableValue().width(maxWidth1);
            property3.getCellTableDifference().width(maxWidth2);
        }
        for (UpgradeProperty property4 : desc2.getProperties()) {
            property4.getCellTableValue().width(maxWidth1);
            property4.getCellTableDifference().width(maxWidth2);
        }
    }

    public void showNoBlueprints(CarUpgrade carUpgrade) {
        this.upgradeFrameWidget.showCarUpgrade(carUpgrade);
        this.improvedUpgradeFrameWidget.showNoBlueprints();
    }

    public void showMax(CarUpgrade carUpgrade) {
        this.upgradeFrameWidget.showCarUpgrade(carUpgrade);
        this.improvedUpgradeFrameWidget.showMax();
    }
}

package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.frame.ShopUpgradeFrame;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.itemlist.sorter.AllSorter;
import mobi.sr.game.ui.menu.dyno.GraphRenderer;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.dyno.DynoTest;

/* JADX INFO: loaded from: classes3.dex */
public class EngineUpgradeShopMenu extends UpgradeShopMenu implements Disposable {
    private AllSorter allSorter;
    private DynoTest currentTest;
    private ShopUpgradeFrame<Upgrade> frameLeft;
    private GraphInfoWidget graphInfoWidget;
    private GraphRenderer graphRenderer;
    private Table graphWidget;
    private AdaptiveLabel helpHint;
    private static float GRAPH_WIDTH = 1000.0f;
    private static float GRAPH_HEIGHT = 400.0f;

    public EngineUpgradeShopMenu(GameStage stage) {
        super(stage);
        this.frameLeft = ShopUpgradeFrame.newInstance();
        this.frameLeft.setChecker(UpgradeFrame.SHOP_CHECKER);
        addFrame(this.frameLeft);
        this.allSorter = new AllSorter();
        this.allSorter.setFillParent(true);
        this.shopUpgradeList.setSorter(this.allSorter);
        TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = SRGame.getInstance().getFontTahoma();
        style.fontColor = Color.WHITE;
        style.fontSize = 32.0f;
        style.background = new TextureRegionDrawable(atlas.findRegion("round_button_text_bg"));
        this.helpHint = AdaptiveLabel.newInstance(style);
        this.helpHint.setText(SRGame.getInstance().getString("L_SHOP_ENGINE_HELP_HINT", new Object[0]));
        this.helpHint.pack();
        addActor(this.helpHint);
        this.graphWidget = new Table();
        this.graphRenderer = GraphRenderer.newInstance(GRAPH_WIDTH / 4.0f, GRAPH_HEIGHT / 4.0f);
        Image background = new Image(atlas.findRegion("info_bg"));
        this.graphRenderer.setBackground(background);
        this.graphWidget.add(this.graphRenderer);
        this.graphInfoWidget = new GraphInfoWidget();
        this.graphWidget.add(this.graphInfoWidget).fill().top();
        addActor(this.graphWidget);
        addListeners();
    }

    private void addListeners() {
    }

    public void loadUpgradeList(int shopIndex, UpgradeSlotType slotType) {
        if (slotType == null) {
            throw new IllegalArgumentException("slotType cannot be null");
        }
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        UpgradeType type = SRUtils.getUpgradeType(slotType);
        List<? extends Upgrade> list = SRUtils.getUpgradeShopList(shopIndex, type, userCar.getBaseCar(), null);
        this.shopUpgradeList.setUpgrades(list, slotType);
        this.frameLeft.setSlotType(slotType);
        addDragAndDropAndComparatorSource();
        bind();
    }

    @Override // mobi.sr.game.ui.menu.garage.UpgradeShopMenu, mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        this.frameLeft.setPosition(-this.frameLeft.getWidth(), this.shopUpgradeList.getHeight() + 60.0f);
        this.frameLeft.addAction(moveToAction(16.0f, this.shopUpgradeList.getHeight() + 60.0f));
        this.graphWidget.setPosition(width, this.shopUpgradeList.getHeight() + 60.0f);
        this.graphWidget.addAction(moveToAction((width - this.graphWidget.getWidth()) - 64.0f, this.shopUpgradeList.getHeight() + 60.0f));
        this.helpHint.setPosition(width, this.graphWidget.getY() + this.graphWidget.getHeight() + 20.0f);
        this.helpHint.addAction(moveToAction((width * 0.5f) - (this.helpHint.getWidth() * 0.5f), this.graphWidget.getY() + this.graphWidget.getHeight() + 20.0f));
    }

    @Override // mobi.sr.game.ui.menu.garage.UpgradeShopMenu, mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        this.frameLeft.addAction(moveToAction(-this.frameLeft.getWidth(), this.shopUpgradeList.getHeight() + 60.0f));
        this.helpHint.addAction(moveToAction(width, this.graphWidget.getY() + this.graphWidget.getHeight() + 20.0f));
        this.graphWidget.addAction(moveToAction(width, this.shopUpgradeList.getHeight() + 60.0f));
        disposeGraph();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.graphRenderer != null) {
            this.graphRenderer.dispose();
        }
        this.graphRenderer = null;
    }

    @Override // mobi.sr.game.ui.menu.garage.UpgradeShopMenu, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.graphRenderer.setSize(GRAPH_WIDTH, GRAPH_HEIGHT);
        this.graphWidget.pack();
    }

    public void setupGraph(UserCar car) {
        if (this.graphRenderer != null && car != null) {
            int maxRpm = ((int) car.getConfig().CUT_OFF_RPM) + 100;
            float maxHp = car.getConfig().getMaxHp();
            float maxTorque = car.getConfig().getMaxTorque();
            this.graphRenderer.setup(maxRpm, maxHp, maxTorque, 420.0f);
            this.graphRenderer.drawCoordinates(1);
            this.currentTest = car.getConfig().generateDynoTest();
            this.graphRenderer.drawTest(this.currentTest, Color.CYAN, false, Color.CYAN, true);
            this.graphInfoWidget.showCurrent(this.currentTest);
        }
    }

    public void updateGraph(UserCar car) {
        if (this.graphRenderer != null && car != null) {
            int maxRpm = ((int) car.getConfig().CUT_OFF_RPM) + 100;
            float maxHp = Math.max(car.getConfig().getMaxHp(), this.currentTest.getMaxHp());
            float maxTorque = Math.max(car.getConfig().getMaxTorque(), this.currentTest.getMaxTorque());
            this.graphRenderer.setup(maxRpm, maxHp, maxTorque, 420.0f);
            this.graphRenderer.drawCoordinates(1);
            Color c = new Color(Color.CYAN);
            c.a = 0.5f;
            this.graphRenderer.drawTest(this.currentTest, c, false, c, true);
            this.graphRenderer.drawTest(car.getConfig().generateDynoTest(), Color.GREEN, false, Color.GREEN, true);
            this.graphInfoWidget.showNew(car.getConfig().generateDynoTest());
        }
    }

    public void resetGraph(UserCar car) {
        if (this.graphRenderer != null && car != null) {
            int maxRpm = ((int) car.getConfig().CUT_OFF_RPM) + 100;
            float maxHp = car.getConfig().getMaxHp();
            float maxTorque = car.getConfig().getMaxTorque();
            this.graphRenderer.setup(maxRpm, maxHp, maxTorque, 420.0f);
            this.graphRenderer.drawCoordinates(1);
            this.currentTest = car.getConfig().generateDynoTest();
            this.graphRenderer.drawTest(this.currentTest, Color.CYAN, false, Color.CYAN, true);
            this.graphInfoWidget.showCurrent(this.currentTest);
            this.graphInfoWidget.hideNew();
        }
    }

    public void disposeGraph() {
        if (this.graphRenderer != null) {
            this.graphRenderer.dispose();
        }
    }

    public static class GraphInfoWidget extends BackgroundTable {
        private AdaptiveLabel currentHp;
        private AdaptiveLabel currentHpVal;
        private AdaptiveLabel currentRpm;
        private AdaptiveLabel currentRpmVal;
        private AdaptiveLabel currentTq;
        private AdaptiveLabel currentTqVal;
        private AdaptiveLabel headerCurrent;
        private AdaptiveLabel headerNew;
        private AdaptiveLabel newHp;
        private AdaptiveLabel newHpVal;
        private AdaptiveLabel newRpm;
        private AdaptiveLabel newRpmVal;
        private AdaptiveLabel newTq;
        private AdaptiveLabel newTqVal;

        GraphInfoWidget() {
            TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
            setRegion(atlas.findRegion("info_bg"));
            AdaptiveLabel.AdaptiveLabelStyle styleCurrentHeader = new AdaptiveLabel.AdaptiveLabelStyle();
            styleCurrentHeader.font = SRGame.getInstance().getFontTahoma();
            styleCurrentHeader.fontColor = Color.CYAN;
            styleCurrentHeader.fontSize = 32.0f;
            AdaptiveLabel.AdaptiveLabelStyle styleCurrent = new AdaptiveLabel.AdaptiveLabelStyle();
            styleCurrent.font = SRGame.getInstance().getFontTahoma();
            styleCurrent.fontColor = Color.WHITE;
            styleCurrent.fontSize = 32.0f;
            this.headerCurrent = AdaptiveLabel.newInstance(styleCurrentHeader);
            this.currentTq = AdaptiveLabel.newInstance(styleCurrent);
            this.currentHp = AdaptiveLabel.newInstance(styleCurrent);
            this.currentRpm = AdaptiveLabel.newInstance(styleCurrent);
            this.currentTqVal = AdaptiveLabel.newInstance(styleCurrentHeader);
            this.currentHpVal = AdaptiveLabel.newInstance(styleCurrent);
            this.currentRpmVal = AdaptiveLabel.newInstance(styleCurrent);
            this.headerCurrent.setText(SRGame.getInstance().getString("L_SHOP_ENGINE_GRAPH_CURRENT_HEADER", new Object[0]));
            this.currentTq.setText(SRGame.getInstance().getString("L_SHOP_ENGINE_GRAPH_CURRENT_TQ", new Object[0]));
            this.currentHp.setText(SRGame.getInstance().getString("L_SHOP_ENGINE_GRAPH_CURRENT_HP", new Object[0]));
            this.currentRpm.setText(SRGame.getInstance().getString("L_SHOP_ENGINE_GRAPH_CURRENT_RPM", new Object[0]));
            AdaptiveLabel.AdaptiveLabelStyle styleNewHeader = new AdaptiveLabel.AdaptiveLabelStyle();
            styleNewHeader.font = SRGame.getInstance().getFontTahoma();
            styleNewHeader.fontColor = Color.GREEN;
            styleNewHeader.fontSize = 32.0f;
            AdaptiveLabel.AdaptiveLabelStyle styleNew = new AdaptiveLabel.AdaptiveLabelStyle();
            styleNew.font = SRGame.getInstance().getFontTahoma();
            styleNew.fontColor = Color.WHITE;
            styleNew.fontSize = 32.0f;
            this.headerNew = AdaptiveLabel.newInstance(styleNewHeader);
            this.newTq = AdaptiveLabel.newInstance(styleNew);
            this.newHp = AdaptiveLabel.newInstance(styleNew);
            this.newRpm = AdaptiveLabel.newInstance(styleNew);
            this.newTqVal = AdaptiveLabel.newInstance(styleNewHeader);
            this.newHpVal = AdaptiveLabel.newInstance(styleNew);
            this.newRpmVal = AdaptiveLabel.newInstance(styleNew);
            this.headerNew.setText(SRGame.getInstance().getString("L_SHOP_ENGINE_GRAPH_NEW_HEADER", new Object[0]));
            this.newTq.setText(SRGame.getInstance().getString("L_SHOP_ENGINE_GRAPH_NEW_TQ", new Object[0]));
            this.newHp.setText(SRGame.getInstance().getString("L_SHOP_ENGINE_GRAPH_NEW_HP", new Object[0]));
            this.newRpm.setText(SRGame.getInstance().getString("L_SHOP_ENGINE_GRAPH_NEW_RPM", new Object[0]));
            getRoot().add(this.headerCurrent).padLeft(20.0f).padRight(20.0f).padTop(20.0f).left().colspan(2).row();
            getRoot().add(this.currentTq).padLeft(20.0f).padRight(20.0f).left();
            getRoot().add(this.currentTqVal).padLeft(20.0f).padRight(20.0f).left().row();
            getRoot().add(this.currentHp).padLeft(20.0f).padRight(20.0f).left();
            getRoot().add(this.currentHpVal).padLeft(20.0f).padRight(20.0f).left().row();
            getRoot().add(this.currentRpm).padLeft(20.0f).padRight(20.0f).left();
            getRoot().add(this.currentRpmVal).padLeft(20.0f).padRight(20.0f).left().row();
            getRoot().add(this.headerNew).padLeft(20.0f).padTop(20.0f).padRight(20.0f).left().colspan(2).row();
            getRoot().add(this.newTq).padLeft(20.0f).padRight(20.0f).left();
            getRoot().add(this.newTqVal).padLeft(20.0f).padRight(20.0f).left().row();
            getRoot().add(this.newHp).padLeft(20.0f).padRight(20.0f).left();
            getRoot().add(this.newHpVal).padLeft(20.0f).padRight(20.0f).left().row();
            getRoot().add(this.newRpm).padLeft(20.0f).padRight(20.0f).left();
            getRoot().add(this.newRpmVal).padLeft(20.0f).padRight(20.0f).left().row();
            getRoot().add().colspan(2).grow();
            pack();
            hideNew();
        }

        public void hideNew() {
            this.headerNew.setVisible(false);
            this.newTq.setVisible(false);
            this.newTqVal.setVisible(false);
            this.newHp.setVisible(false);
            this.newHpVal.setVisible(false);
            this.newRpm.setVisible(false);
            this.newRpmVal.setVisible(false);
        }

        public void showNew(DynoTest test) {
            this.headerNew.setVisible(true);
            this.newTq.setVisible(true);
            this.newTqVal.setVisible(true);
            this.newHp.setVisible(true);
            this.newHpVal.setVisible(true);
            this.newRpm.setVisible(true);
            this.newRpmVal.setVisible(true);
            this.newTqVal.setText(SRUtils.formatFloat1(test.getMaxTorque()) + " Н.м.");
            this.newHpVal.setText(SRUtils.formatFloat1(test.getMaxHp()));
            this.newRpmVal.setText(SRUtils.formatFloat1(test.getMaxRpm()));
        }

        public void showCurrent(DynoTest test) {
            this.currentTqVal.setText(SRUtils.formatFloat1(test.getMaxTorque()) + " Н.м.");
            this.currentHpVal.setText(SRUtils.formatFloat1(test.getMaxHp()));
            this.currentRpmVal.setText(SRUtils.formatFloat1(test.getMaxRpm()));
        }
    }
}

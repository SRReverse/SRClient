package mobi.sr.game.ui.windows.upgrades;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.Array;
import java.util.Comparator;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.HExpandableContainer;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.craft.CraftController;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeListWidget extends Container {
    private Listener listener;
    private SRScrollPane scroll;
    private final Array<HExpandableContainer<UpgradeWidget>> widgets;
    private static final String TAG = UpgradeListWidget.class.getSimpleName();
    private static final Comparator<Actor> COMPARATOR = new Comparator<Actor>() { // from class: mobi.sr.game.ui.windows.upgrades.UpgradeListWidget.1
        @Override // java.util.Comparator
        public int compare(Actor o1, Actor o2) {
            HExpandableContainer<UpgradeWidget> container1 = (HExpandableContainer) o1;
            HExpandableContainer<UpgradeWidget> container2 = (HExpandableContainer) o2;
            UpgradeWidget widget1 = container1.getWidget();
            UpgradeWidget widget2 = container2.getWidget();
            if (widget1.isCanUpgrade() && !widget2.isCanUpgrade()) {
                return -1;
            }
            if (!widget1.isCanUpgrade() && widget2.isCanUpgrade()) {
                return 1;
            }
            return 0;
        }
    };
    private VerticalGroup root = new VerticalGroup();

    interface Listener extends UpgradeWidget.Listener {
    }

    UpgradeListWidget() {
        this.root.space(16.0f);
        Table t = new Table() { // from class: mobi.sr.game.ui.windows.upgrades.UpgradeListWidget.2
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                UpgradeListWidget.this.root.setCullingArea(cullingArea);
            }
        };
        t.add(this.root).expand().top().padTop(16.0f).padBottom(16.0f);
        this.scroll = new SRScrollPane(t);
        this.scroll.setFillParent(true);
        addActor(this.scroll);
        this.widgets = new Array<>();
    }

    public void updateCar(User user) {
        this.root.clear();
        this.widgets.clear();
        UserCar car = user.getGarage().getCurrentCar();
        if (car != null) {
            CraftController craftController = new CraftController(user);
            List<UpgradeSlot<?>> slotList = car.getSlotsList();
            for (UpgradeSlot<?> upgradeSlot : slotList) {
                if (!upgradeSlot.isEmpty()) {
                    CarUpgrade upgrade = upgradeSlot.getUpgrade();
                    if (upgrade.getGrade().isHasNext()) {
                        try {
                            Blueprint blueprint = craftController.getBlueprint(upgrade);
                            if (blueprint != null) {
                                addUpgrade(upgradeSlot.getUpgrade(), blueprint);
                            }
                        } catch (GameException e) {
                            Gdx.app.debug(TAG, e.getMessage());
                        }
                    }
                }
            }
            this.root.getChildren().sort(COMPARATOR);
            invalidate();
        }
    }

    private void addUpgrade(CarUpgrade upgrade, Blueprint blueprint) {
        UpgradeWidget widget = new UpgradeWidget(upgrade, blueprint);
        HExpandableContainer<UpgradeWidget> container = new HExpandableContainer<>(widget);
        this.root.addActor(container);
        this.widgets.add(container);
        widget.setListener(this.listener);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 1450.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 820.0f;
    }

    public void setListener(Listener listener) {
        for (HExpandableContainer<UpgradeWidget> widget : this.widgets) {
            widget.getWidget().setListener(listener);
        }
        this.listener = listener;
    }
}

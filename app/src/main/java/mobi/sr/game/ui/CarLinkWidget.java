package mobi.sr.game.ui;

import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.WorldViewer;

/* JADX INFO: loaded from: classes3.dex */
public class CarLinkWidget extends CarLinkWidgetBase {
    protected CarLinkWidget(WorldViewer parent, CarEntity carEntity) {
        super(parent, carEntity);
    }

    public static CarLinkWidget newInstance(WorldViewer parent, CarEntity carEntity) {
        CarLinkWidget instance = new CarLinkWidget(parent, carEntity);
        return instance;
    }
}

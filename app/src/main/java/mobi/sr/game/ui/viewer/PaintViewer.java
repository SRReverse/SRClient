package mobi.sr.game.ui.viewer;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.paint.CarLinkWidget;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.logic.car.base.BaseDecal;

/* JADX INFO: loaded from: classes3.dex */
public class PaintViewer extends GarageViewerBase {
    private final TextureAtlas atlasPaint;
    private PaintViewerListener listener;

    public static class PaintViewerConfig extends GarageViewerBase.GarageViewerBaseConfig {
    }

    public interface PaintViewerListener {
        void addDecal(BaseDecal baseDecal, float f, float f2, float f3);

        void selectDecal(int i);

        void updateCameraPoition(int i, float f, float f2);

        void updatePosition(int i, float f, float f2);

        void updateRotation(int i, float f);

        void updateScale(int i, float f);
    }

    public PaintViewer(PaintViewerConfig config) {
        super(config);
        this.atlasPaint = SRGame.getInstance().getAtlas("atlas/Paint.pack");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // mobi.sr.game.ui.viewer.GarageViewerBase
    public CarLinkWidget newCarLinkWidget(GarageViewerBase viewer, CarEntity carEntity) {
        CarLinkWidget link = new CarLinkWidget(this.atlasPaint, this, getCarEntity());
        link.invalidate();
        link.updateDecals();
        link.setListener(new CarLinkWidget.CarLinkListener() { // from class: mobi.sr.game.ui.viewer.PaintViewer.1
            @Override // mobi.sr.game.ui.paint.CarLinkWidget.CarLinkListener
            public void addDecal(BaseDecal baseDecal, float x, float y, float scale) {
                if (PaintViewer.this.listener != null) {
                    PaintViewer.this.listener.addDecal(baseDecal, x, y, scale);
                }
            }

            @Override // mobi.sr.game.ui.paint.CarLinkWidget.CarLinkListener
            public void updatePosition(int decalId, float newX, float newY) {
                if (PaintViewer.this.listener != null) {
                    PaintViewer.this.listener.updatePosition(decalId, newX, newY);
                }
            }

            @Override // mobi.sr.game.ui.paint.CarLinkWidget.CarLinkListener
            public void updateScale(int decalId, float newScale) {
                if (PaintViewer.this.listener != null) {
                    PaintViewer.this.listener.updateScale(decalId, newScale);
                }
            }

            @Override // mobi.sr.game.ui.paint.CarLinkWidget.CarLinkListener
            public void selectDecal(int decalId) {
                if (PaintViewer.this.listener != null) {
                    PaintViewer.this.listener.selectDecal(decalId);
                }
            }

            @Override // mobi.sr.game.ui.paint.CarLinkWidget.CarLinkListener
            public void updateRotation(int decalId, float newRotation) {
                if (PaintViewer.this.listener != null) {
                    PaintViewer.this.listener.updateRotation(decalId, newRotation);
                }
            }

            @Override // mobi.sr.game.ui.paint.CarLinkWidget.CarLinkListener
            public void updateCameraPosition(int decalId, float newX, float newY) {
                if (PaintViewer.this.listener != null) {
                    PaintViewer.this.listener.updateCameraPoition(decalId, newX, newY);
                }
            }
        });
        return link;
    }

    public void showLink() {
        getCarLinkWidget().setVisible(true);
    }

    public void hideLink() {
        getCarLinkWidget().setVisible(false);
    }

    @Override // mobi.sr.game.ui.viewer.GarageViewerBase
    public CarLinkWidget getCarLinkWidget() {
        return (CarLinkWidget) super.getCarLinkWidget();
    }

    public int getSelectedDecalId() {
        return getCarLinkWidget().getSelectedDecalId();
    }

    public void setSelectedDecalId(int decalId) {
        getCarLinkWidget().setSelectedDecalId(decalId);
    }

    public void setListener(PaintViewerListener listener) {
        this.listener = listener;
    }
}

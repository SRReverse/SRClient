package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Scaling;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class PaintsListSection extends Container {
    private SRTextButton buttonLoad;
    private SRTextButton buttonSave;
    private PaintsList list;
    private PaintsListSectionListener listener;
    private Table table;
    private Image background = new Image();

    public interface PaintsListSectionListener {
        void deletePaint(long j);

        void loadClicked();

        void paintClicked(long j);

        void renamePaint(long j, String str);

        void saveClicked();

        void sharePaint(long j);

        void unSharePaint(long j);
    }

    protected PaintsListSection(TextureAtlas atlas) {
        this.background.setScaling(Scaling.stretch);
        this.background.setFillParent(true);
        this.background.setRegion(atlas.findRegion("paint_color_panel_bg"));
        addActor(this.background);
        this.buttonSave = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_SAVE_CURRENT_PAINT", new Object[0]), 24.0f);
        this.buttonSave.setDisabled(true);
        this.buttonLoad = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_LOAD_PAINT", new Object[0]), 24.0f);
        this.buttonLoad.setDisabled(false);
        this.table = new Table();
        this.table.setFillParent(true);
        this.list = PaintsList.newInstance(atlas);
        this.table.add(this.buttonSave).pad(16.0f).row();
        this.table.add(this.list).padBottom(16.0f).grow().row();
        this.table.add(this.buttonLoad).pad(16.0f);
        addActor(this.table);
        addListeners();
    }

    public static PaintsListSection newInstance(TextureAtlas atlas) {
        PaintsListSection instance = new PaintsListSection(atlas);
        return instance;
    }

    public void setPaintsList(List<mobi.sr.logic.car.paint.PaintItem> paintsList) {
        Collections.sort(paintsList, new Comparator<mobi.sr.logic.car.paint.PaintItem>() { // from class: mobi.sr.game.ui.paint.PaintsListSection.1
            @Override // java.util.Comparator
            public int compare(mobi.sr.logic.car.paint.PaintItem o1, mobi.sr.logic.car.paint.PaintItem o2) {
                if (o1.getId() > o2.getId()) {
                    return -1;
                }
                return o1.getId() < o2.getId() ? 1 : 0;
            }
        });
        this.list.setPaints(paintsList);
    }

    private void addListeners() {
        this.list.setListener(new PaintsList.PaintsListListener() { // from class: mobi.sr.game.ui.paint.PaintsListSection.2
            @Override // mobi.sr.game.ui.paint.PaintsList.PaintsListListener
            public void paintClicked(long paintId) {
                if (PaintsListSection.this.listener != null) {
                    PaintsListSection.this.listener.paintClicked(paintId);
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintsList.PaintsListListener
            public void deletePaint(long paintId) {
                if (PaintsListSection.this.listener != null) {
                    PaintsListSection.this.listener.deletePaint(paintId);
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintsList.PaintsListListener
            public void renamePaint(long paintId, String name) {
                if (PaintsListSection.this.listener != null) {
                    PaintsListSection.this.listener.renamePaint(paintId, name);
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintsList.PaintsListListener
            public void sharePaint(long paintId) {
                if (PaintsListSection.this.listener != null) {
                    PaintsListSection.this.listener.sharePaint(paintId);
                }
            }

            @Override // mobi.sr.game.ui.paint.PaintsList.PaintsListListener
            public void unSharePaint(long paintId) {
                if (PaintsListSection.this.listener != null) {
                    PaintsListSection.this.listener.unSharePaint(paintId);
                }
            }
        });
        this.buttonSave.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.PaintsListSection.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && PaintsListSection.this.listener != null) {
                    PaintsListSection.this.listener.saveClicked();
                }
            }
        });
        this.buttonLoad.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.PaintsListSection.4
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && PaintsListSection.this.listener != null) {
                    PaintsListSection.this.listener.loadClicked();
                }
            }
        });
    }

    public SRTextButton getButtonSave() {
        return this.buttonSave;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.background.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 0.0f;
    }

    public void setListener(PaintsListSectionListener listener) {
        this.listener = listener;
    }
}

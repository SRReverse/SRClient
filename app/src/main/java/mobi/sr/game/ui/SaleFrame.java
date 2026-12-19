package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import java.util.ArrayList;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.EventDropTarget;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class SaleFrame extends Container {
    private Cell<AdaptiveLabel> cellTitle;
    private List<UpgradePrice> list;
    private SaleFrameListener listener;
    private Table root;
    private AdaptiveLabel title;
    private Image background = new Image();

    public interface SaleFrameListener {
        void onChanged(SaleFrame saleFrame);
    }

    protected SaleFrame(TextureAtlas atlas, DistanceFieldFont font) {
        this.background.setFillParent(true);
        this.background.setPatch(atlas.createPatch("sale_frame_bg"));
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = font;
        styleTitle.fontSize = 24.0f;
        styleTitle.fontColor = new Color(1923527167);
        this.title = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SALE_FRAME_TITLE", new Object[0]), styleTitle);
        this.title.setAlignment(1);
        this.title.setWrap(true);
        this.cellTitle = this.root.add(this.title).grow();
        this.list = new ArrayList();
    }

    public void clearUpgrades() {
        for (UpgradePrice widget : this.list) {
            if (widget.getContainer() != null) {
                widget.getContainer().remove();
            }
        }
        this.list.clear();
        if (this.listener != null) {
            this.listener.onChanged(this);
        }
    }

    public static SaleFrame newInstance(TextureAtlas atlas, DistanceFieldFont font) {
        SaleFrame instance = new SaleFrame(atlas, font);
        return instance;
    }

    public void addUpgrade(UpgradePrice widget) {
        this.list.add(widget);
        if (this.listener != null) {
            this.listener.onChanged(this);
        }
    }

    public long[] getUpgradeIds() {
        List<UpgradePrice> list = this.list;
        long[] upgradeIds = new long[list.size()];
        int size = list.size();
        for (int i = 0; i < size; i++) {
            upgradeIds[i] = list.get(i).getCarUpgrade().getId();
        }
        return upgradeIds;
    }

    public List<UpgradePrice> getList() {
        return this.list;
    }

    public AdaptiveLabel getTitle() {
        return this.title;
    }

    public Cell<AdaptiveLabel> getCellTitle() {
        return this.cellTitle;
    }

    public Money computeTotalPrice() {
        Money money = Money.newInstance();
        for (UpgradePrice widget : this.list) {
            money.deposit(widget.getUpgrade().getSellPrice());
        }
        return money;
    }

    public void setListener(SaleFrameListener listener) {
        this.listener = listener;
    }

    public static class SaleFrameDADTarget extends EventDropTarget {
        private final SaleFrame frame;
        private final DragAndDrop parent;

        public SaleFrameDADTarget(DragAndDrop parent, SaleFrame frame) {
            super(frame);
            if (parent == null) {
                throw new IllegalArgumentException("parent cannot be null");
            }
            if (frame == null) {
                throw new IllegalArgumentException("sale cannot be null");
            }
            this.parent = parent;
            this.frame = frame;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void reset(DragAndDrop.Source source, DragAndDrop.Payload payload) {
            super.reset(source, payload);
        }

        @Override // mobi.sr.game.ui.base.EventDropTarget, com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            super.drop(source, payload, x, y, pointer);
            UpgradePrice widget = (UpgradePrice) payload.getDragActor();
            this.frame.addUpgrade(widget);
        }
    }
}

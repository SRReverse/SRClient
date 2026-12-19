package mobi.sr.game.ui.menu.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.stages.PaintStage;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.buttons.SRRoundButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.paint.DecalList;
import mobi.sr.game.ui.paint.DecalPanel;
import mobi.sr.game.ui.paint.PriceDecalItem;
import mobi.sr.game.ui.utils.ChangeValueListener;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.shop.Shop;

/* JADX INFO: loaded from: classes3.dex */
public class DecalMenu extends MenuBase implements Disposable {
    private boolean accuracyMode;
    private final TextureAtlas atlasPaint;
    private int decalColorShopIndex;
    private DecalList decalList;
    private DecalPanel decalPanel;
    private int decalShopIndex;
    private DragAndDrop dragAndDrop;
    private boolean inited;
    private DecalMenuListener listener;
    private MovePanel movePanel;
    private PaintSwitchButton paintSwitchButton;
    private SizeRotatePanel sizeRotatePanel;
    private PaintStage stage;

    public interface DecalMenuListener extends MenuBase.MenuBaseListener {
        void decalSelected(int i, float f);

        void moveDecal(int i, float f, float f2);

        void paintDecal(int i, BaseColor baseColor);

        void removeDecal(int i);

        void rotateDecal(int i, float f);

        void scaleDecal(int i, float f);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public DecalMenu(PaintStage stage, int decalShopIndex, int decalColorShopIndex) {
        super(stage, false);
        this.accuracyMode = false;
        this.stage = stage;
        this.atlasPaint = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Paint.pack");
        this.decalList = DecalList.newInstance(this.atlasPaint);
        addActor(this.decalList);
        this.decalPanel = DecalPanel.newInstance(this.atlasPaint);
        this.decalPanel.setColors(Shop.getInstance().getColors(decalColorShopIndex));
        this.decalPanel.pack();
        addActor(this.decalPanel);
        this.movePanel = new MovePanel();
        addActor(this.movePanel);
        this.sizeRotatePanel = new SizeRotatePanel();
        addActor(this.sizeRotatePanel);
        this.paintSwitchButton = PaintSwitchButton.newInstance();
        addActor(this.paintSwitchButton);
        this.decalShopIndex = decalShopIndex;
        this.decalColorShopIndex = decalColorShopIndex;
        this.inited = false;
        this.dragAndDrop = new DragAndDrop();
        this.dragAndDrop.setKeepWithinStage(false);
        this.dragAndDrop.setCancelTouchFocus(false);
        this.dragAndDrop.setTapSquareSize(18.0f);
        this.dragAndDrop.setDragTime(80);
        addListeners();
    }

    private void addListeners() {
        this.decalPanel.setListener(new DecalPanel.DecalPanelListener() { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.1
            @Override // mobi.sr.game.ui.paint.DecalPanel.DecalPanelListener
            public void removeDecal(int decalId) {
                if (DecalMenu.this.listener != null) {
                    DecalMenu.this.listener.removeDecal(decalId);
                }
            }

            @Override // mobi.sr.game.ui.paint.DecalPanel.DecalPanelListener
            public void decalSelected(int decalId) {
                Decal decal = DecalMenu.this.stage.getPaintWrapper().getParent().getDecalById(decalId);
                if (decal != null) {
                    DecalMenu.this.decalPanel.showColors();
                    if (DecalMenu.this.accuracyMode || !decal.getBase().isPainted()) {
                        DecalMenu.this.hideColors();
                    } else {
                        DecalMenu.this.showColors();
                    }
                    DecalMenu.this.decalList.setDecalSelected(decal.getBaseId());
                    if (decal.getBase().isScaling()) {
                        DecalMenu.this.sizeRotatePanel.setDisabledPlus(decal.getScale() == decal.getBase().getMaxScale());
                        DecalMenu.this.sizeRotatePanel.setDisabledMinus(decal.getScale() == decal.getBase().getMinScale());
                    }
                } else {
                    DecalMenu.this.decalList.setDecalSelected(-1);
                    DecalMenu.this.decalPanel.showMessageEmpty();
                    DecalMenu.this.paintSwitchButton.setChecked(false);
                }
                if (DecalMenu.this.listener != null) {
                    DecalMenu.this.listener.decalSelected(decalId, 0.0f);
                }
            }

            @Override // mobi.sr.game.ui.paint.DecalPanel.DecalPanelListener
            public void paintDecal(int decalId, BaseColor baseColor) {
                if (DecalMenu.this.listener != null) {
                    DecalMenu.this.listener.paintDecal(decalId, baseColor);
                }
            }
        });
        this.sizeRotatePanel.setListener(new SizeRotatePanel.SizeRotatePanelListener() { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.2
            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.SizeRotatePanel.SizeRotatePanelListener
            public void scaleUp(float dv) {
                DecalMenu.this.changeScale(dv);
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.SizeRotatePanel.SizeRotatePanelListener
            public void scaleDown(float dv) {
                DecalMenu.this.changeScale(dv);
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.SizeRotatePanel.SizeRotatePanelListener
            public void rotateLeft(float dv) {
                DecalMenu.this.rotateDecal(dv);
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.SizeRotatePanel.SizeRotatePanelListener
            public void rotateRight(float dv) {
                DecalMenu.this.rotateDecal(dv);
            }
        });
        this.decalList.setListener(new DecalList.Listener() { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.3
            @Override // mobi.sr.game.ui.itemlist.sorter.DecalSorter.DecalSorterListener
            public void showDecals(int type) {
                DecalMenu.this.showDecals(type);
            }
        });
        this.movePanel.setListener(new MovePanel.MovePanelListener() { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.4
            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.MovePanel.MovePanelListener
            public void moveUp(float dv) {
                DecalMenu.this.moveDecal(0.0f, dv);
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.MovePanel.MovePanelListener
            public void moveDown(float dv) {
                DecalMenu.this.moveDecal(0.0f, dv);
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.MovePanel.MovePanelListener
            public void moveLeft(float dv) {
                DecalMenu.this.moveDecal(dv, 0.0f);
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.MovePanel.MovePanelListener
            public void moveRight(float dv) {
                DecalMenu.this.moveDecal(dv, 0.0f);
            }
        });
        this.paintSwitchButton.setListener(new SRRoundButton.RoundButtonListener() { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.5
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                DecalMenu.this.paintSwitchButton.toggle();
                DecalMenu.this.onSwitchView(DecalMenu.this.paintSwitchButton.isChecked());
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        if (!this.inited) {
            loadDecals();
        }
        this.decalList.setSize(width, this.decalList.getPrefHeight());
        this.decalList.setPosition(0.0f, -this.decalList.getHeight());
        this.decalPanel.setSize(this.decalPanel.getPrefWidth(), (height - this.decalList.getHeight()) - 32.0f);
        this.decalPanel.setPosition(width, height - this.decalPanel.getHeight());
        this.decalPanel.showColors();
        this.sizeRotatePanel.layout(width, height);
        this.sizeRotatePanel.hide();
        this.movePanel.layout(25.0f, 0.0f);
        this.movePanel.hide();
        this.paintSwitchButton.setChecked(false);
        this.paintSwitchButton.setPosition(25.0f, getHeight() * 0.5f);
        this.accuracyMode = false;
        showSwitchButton();
        showDecalList();
        if (!this.decalPanel.isTabGroupEmpty()) {
            showDecalPanel();
        }
        int decalId = this.decalPanel.getSelectedDecalId();
        selectDecal(decalId);
    }

    public Decal selectDecal(int decalId) {
        this.decalPanel.selectDecal(decalId);
        Decal decal = this.stage.getPaintWrapper().getParent().getDecalById(decalId);
        if (decal != null) {
            if (this.accuracyMode || !decal.getBase().isPainted()) {
                hideColors();
            } else {
                showColors();
            }
            this.sizeRotatePanel.setDisabledPlus(decal.getScale() == decal.getBase().getMaxScale());
            this.sizeRotatePanel.setDisabledMinus(decal.getScale() == decal.getBase().getMinScale());
            if (this.listener != null) {
                this.listener.decalSelected(decalId, 0.0f);
            }
        }
        return decal;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        hideDecalList();
        hideDecalPanel();
        hideSizeRotatePanel();
        hideSwitchButton();
        hideMovePanel();
    }

    private void showDecalList() {
        this.decalList.addAction(moveToAction(0.0f, 0.0f));
    }

    private void hideDecalList() {
        this.decalList.addAction(moveToAction(0.0f, -this.decalList.getHeight()));
    }

    private void showDecalPanel() {
        float width = getWidth();
        float height = getHeight();
        this.decalPanel.clearActions();
        this.decalPanel.addAction(moveToAction(width - this.decalPanel.getWidth(), height - this.decalPanel.getHeight()));
    }

    private void hideDecalPanel() {
        float width = getWidth();
        float height = getHeight();
        this.decalPanel.clearActions();
        this.decalPanel.addAction(moveToAction(width, height - this.decalPanel.getHeight()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showColors() {
        this.decalPanel.clearActions();
        this.decalPanel.addAction(moveToAction(getWidth() - this.decalPanel.getWidth(), this.decalPanel.getY()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideColors() {
        this.decalPanel.clearActions();
        this.decalPanel.addAction(moveToAction(getWidth() - this.decalPanel.getTabWidth(), this.decalPanel.getY()));
    }

    private void showSizeRotatePanel() {
        this.sizeRotatePanel.show();
    }

    private void hideSizeRotatePanel() {
        this.sizeRotatePanel.hide();
    }

    private void showSwitchButton() {
        this.paintSwitchButton.show();
    }

    private void hideSwitchButton() {
        this.paintSwitchButton.hide();
    }

    private void showMovePanel() {
        this.movePanel.show();
    }

    private void hideMovePanel() {
        this.movePanel.hide();
    }

    private void loadDecals() {
        this.inited = true;
        this.decalPanel.clearDecals();
        Paint paint = this.stage.getPaintWrapper().getParent();
        List<Decal> list = paint.getDecals();
        int size = list.size();
        for (int i = 0; i < size; i++) {
            addDecal(paint, list.get(i).getId());
        }
        this.decalList.setDecals(Shop.getInstance().getDecals(this.decalShopIndex));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDecals(int type) {
        this.decalList.showDecals(type);
        addDragAndDrop();
    }

    public void updateDecals() {
        this.decalPanel.clearDecals();
        Paint paint = this.stage.getPaintWrapper().getParent();
        List<Decal> list = paint.getDecals();
        int size = list.size();
        for (int i = 0; i < size; i++) {
            addDecal(paint, list.get(i).getId());
        }
    }

    public void cameraSet() {
        if (needsLayout()) {
            validate();
        }
        WorldViewer viewer = this.stage.getViewer();
        float offsetX = (getBorderCenterX() / getWidth()) * viewer.getWorldCamera().getWorldWidth();
        this.stage.cameraAnimMoveTo(GarageGround.SHOW_CAR_POSITION.x - offsetX, viewer.getWorldCamera().getWorldY());
    }

    private void addDragAndDrop() {
        this.dragAndDrop.clear();
        Array<PriceDecalItem> widgets = this.decalList.getDecalWidgets();
        int size = widgets.size;
        for (int i = 0; i < size; i++) {
            PriceDecalItem widget = widgets.get(i);
            this.dragAndDrop.addSource(widget.createSource(this.dragAndDrop, this.stage.getViewer()));
        }
        this.dragAndDrop.addTarget(this.stage.getViewer().getCarLinkWidget().createTarget(this.dragAndDrop));
    }

    public void addDecal(Paint paint, int decalId) {
        boolean empty = this.decalPanel.isTabGroupEmpty();
        this.decalPanel.addDecal(paint, decalId);
        if (empty) {
            showDecalPanel();
            selectDecal(decalId);
        }
    }

    public void removeDecal(Paint paint, int decalId) {
        this.decalPanel.removeDecal(paint, decalId);
        if (this.decalPanel.isTabGroupEmpty()) {
            hideDecalPanel();
        }
    }

    public void updateDecal(Paint paint, int decalId) {
        int selected = this.decalPanel.getSelectedDecalId();
        if (decalId == selected) {
            Decal decal = this.stage.getPaintWrapper().getParent().getDecalById(decalId);
            this.sizeRotatePanel.setDisabledPlus(decal.getScale() == decal.getBase().getMaxScale());
            this.sizeRotatePanel.setDisabledMinus(decal.getScale() == decal.getBase().getMinScale());
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderLeft() {
        return this.stage.getPaintWrapper().getParent().getDecals().isEmpty() ? 0.0f : 228.0f;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderRight() {
        return this.stage.getPaintWrapper().getParent().getDecals().isEmpty() ? getWidth() : getWidth() - this.decalPanel.getPrefWidth();
    }

    public void setListener(DecalMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public float getScrollDecalX() {
        return this.decalList.getScrollDecalX();
    }

    public void setScrollDecalX(float scrollDecalX) {
        this.decalList.setScrollDecalX(scrollDecalX);
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.decalList.dispose();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeScale(float dv) {
        Decal decal;
        int decalId = this.decalPanel.getSelectedDecalId();
        if (decalId != -1 && (decal = this.stage.getPaintWrapper().getParent().getDecalById(decalId)) != null) {
            BaseDecal base = decal.getBase();
            if (base.isScaling()) {
                float step = 0.025f * dv;
                float newScale = decal.getScale() + step;
                float newScale2 = MathUtils.clamp(newScale, base.getMinScale(), base.getMaxScale());
                if (this.listener != null) {
                    this.listener.scaleDecal(decalId, newScale2);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rotateDecal(float dv) {
        Decal decal;
        int decalId = this.decalPanel.getSelectedDecalId();
        if (decalId != -1 && (decal = this.stage.getPaintWrapper().getParent().getDecalById(decalId)) != null) {
            float angle = 1.0f * dv;
            float newAngle = decal.getRotation() + angle;
            if (this.listener != null) {
                this.listener.rotateDecal(decalId, newAngle);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void moveDecal(float dx, float dy) {
        int decalId = this.decalPanel.getSelectedDecalId();
        if (decalId != -1) {
            Decal decal = this.stage.getPaintWrapper().getParent().getDecalById(decalId);
            if (decal != null && this.listener != null) {
                this.listener.moveDecal(decalId, dx, dy);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSwitchView(boolean showMove) {
        this.accuracyMode = showMove;
        if (showMove) {
            hideColors();
            hideDecalList();
            showMovePanel();
            showSizeRotatePanel();
            super.hideBackButton();
            float height = getHeight();
            this.paintSwitchButton.addAction(moveToAction(25.0f, height - this.paintSwitchButton.getHeight()));
            return;
        }
        showDecalList();
        hideMovePanel();
        hideSizeRotatePanel();
        super.showBackButton();
        int decalId = this.decalPanel.getSelectedDecalId();
        selectDecal(decalId);
        float height2 = getHeight();
        this.paintSwitchButton.addAction(moveToAction(25.0f, 0.5f * height2));
    }

    public static class SizeRotatePanel extends Container {
        private PaintRoundButton left;
        private SizeRotatePanelListener listener;
        private PaintRoundButton minus;
        private PaintRoundButton plus;
        private PaintRoundButton right;

        public interface SizeRotatePanelListener {
            void rotateLeft(float f);

            void rotateRight(float f);

            void scaleDown(float f);

            void scaleUp(float f);
        }

        private SizeRotatePanel() {
            this.plus = PaintRoundButton.newInstancePlus();
            this.minus = PaintRoundButton.newInstanceMinus();
            this.left = PaintRoundButton.newInstanceRotateLeft();
            this.right = PaintRoundButton.newInstanceRotateRight();
            this.plus.setVisible(false);
            this.minus.setVisible(false);
            this.left.setVisible(false);
            this.right.setVisible(false);
            this.left.setState(SRRoundButton.RoundButtonState.NORMAL);
            this.right.setState(SRRoundButton.RoundButtonState.NORMAL);
            addActor(this.plus);
            addActor(this.minus);
            addActor(this.left);
            addActor(this.right);
            addListeners();
        }

        public void layout(float width, float height) {
            this.plus.setPosition((width - (4.0f * 200.0f)) - 50.0f, 0.0f + 25.0f);
            this.minus.setPosition((width - (3.0f * 200.0f)) - 50.0f, 0.0f + 25.0f);
            this.left.setPosition((width - (2.0f * 200.0f)) - 50.0f, 0.0f + 25.0f);
            this.right.setPosition((width - 200.0f) - 50.0f, 0.0f + 25.0f);
        }

        private void addListeners() {
            this.plus.addListener(new ChangeValueListener(this.plus) { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.SizeRotatePanel.1
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    if (SizeRotatePanel.this.listener != null) {
                        SizeRotatePanel.this.listener.scaleUp(dv);
                    }
                }
            });
            this.minus.addListener(new ChangeValueListener(this.minus) { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.SizeRotatePanel.2
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    if (SizeRotatePanel.this.listener != null) {
                        SizeRotatePanel.this.listener.scaleDown(-dv);
                    }
                }
            });
            this.left.addListener(new ChangeValueListener(this.left) { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.SizeRotatePanel.3
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    if (SizeRotatePanel.this.listener != null) {
                        SizeRotatePanel.this.listener.rotateLeft(dv);
                    }
                }
            });
            this.right.addListener(new ChangeValueListener(this.right) { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.SizeRotatePanel.4
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    if (SizeRotatePanel.this.listener != null) {
                        SizeRotatePanel.this.listener.rotateRight(-dv);
                    }
                }
            });
        }

        public void show() {
            this.plus.show();
            this.minus.show();
            this.left.show();
            this.right.show();
        }

        public void hide() {
            this.plus.hide();
            this.minus.hide();
            this.left.hide();
            this.right.hide();
        }

        public void setDisabledPlus(boolean disabled) {
            if (disabled) {
                this.plus.setState(SRRoundButton.RoundButtonState.DISABLED);
            } else {
                this.plus.setState(SRRoundButton.RoundButtonState.NORMAL);
            }
        }

        public void setDisabledMinus(boolean disabled) {
            if (disabled) {
                this.minus.setState(SRRoundButton.RoundButtonState.DISABLED);
            } else {
                this.minus.setState(SRRoundButton.RoundButtonState.NORMAL);
            }
        }

        public void setListener(SizeRotatePanelListener listener) {
            this.listener = listener;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Actor
        public float getWidth() {
            return 932.0f;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Actor
        public float getHeight() {
            return 233.0f;
        }
    }

    public static class MovePanel extends Container {
        private PaintRoundButton down;
        private PaintRoundButton left;
        private MovePanelListener listener;
        private PaintRoundButton right;
        private PaintRoundButton up;

        public interface MovePanelListener {
            void moveDown(float f);

            void moveLeft(float f);

            void moveRight(float f);

            void moveUp(float f);
        }

        private MovePanel() {
            this.up = PaintRoundButton.newInstanceUp();
            this.down = PaintRoundButton.newInstanceDown();
            this.left = PaintRoundButton.newInstanceLeft();
            this.right = PaintRoundButton.newInstanceRight();
            this.up.setVisible(false);
            this.down.setVisible(false);
            this.left.setVisible(false);
            this.right.setVisible(false);
            this.up.setState(SRRoundButton.RoundButtonState.NORMAL);
            this.down.setState(SRRoundButton.RoundButtonState.NORMAL);
            this.left.setState(SRRoundButton.RoundButtonState.NORMAL);
            this.right.setState(SRRoundButton.RoundButtonState.NORMAL);
            addActor(this.up);
            addActor(this.left);
            addActor(this.right);
            addActor(this.down);
            this.left.toFront();
            this.right.toFront();
            addListeners();
        }

        public void layout(float x, float y) {
            this.up.setPosition((233.0f * 0.5f) + x + 25.0f, 233.0f + y + (25.0f * 2.0f));
            this.down.setPosition((233.0f * 0.5f) + x + 25.0f, y);
            this.left.setPosition(x, (233.0f * 0.5f) + y + 25.0f);
            this.right.setPosition(233.0f + x + (25.0f * 2.0f), (233.0f * 0.5f) + y + 25.0f);
        }

        private void addListeners() {
            this.up.addListener(new ChangeValueListener(this.up) { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.MovePanel.1
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    if (MovePanel.this.listener != null) {
                        MovePanel.this.listener.moveUp(dv);
                    }
                }
            });
            this.down.addListener(new ChangeValueListener(this.down) { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.MovePanel.2
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    if (MovePanel.this.listener != null) {
                        MovePanel.this.listener.moveDown(-dv);
                    }
                }
            });
            this.left.addListener(new ChangeValueListener(this.left) { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.MovePanel.3
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    if (MovePanel.this.listener != null) {
                        MovePanel.this.listener.moveLeft(-dv);
                    }
                }
            });
            this.right.addListener(new ChangeValueListener(this.right) { // from class: mobi.sr.game.ui.menu.paint.DecalMenu.MovePanel.4
                @Override // mobi.sr.game.ui.utils.ChangeValueListener
                public void changeValue(float dv) {
                    if (MovePanel.this.listener != null) {
                        MovePanel.this.listener.moveRight(dv);
                    }
                }
            });
        }

        public void show() {
            this.up.show();
            this.down.show();
            this.left.show();
            this.right.show();
        }

        public void hide() {
            this.up.hide();
            this.down.hide();
            this.left.hide();
            this.right.hide();
        }

        public void setListener(MovePanelListener listener) {
            this.listener = listener;
        }
    }
}

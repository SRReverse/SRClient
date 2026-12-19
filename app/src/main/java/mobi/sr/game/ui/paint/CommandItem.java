package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.commands.IDecalCmd;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class CommandItem extends Table implements Disposable {
    private SRButton buttonRemove;
    private PaintCmd cmd;
    private ItemIcon icon;
    private AdaptiveLabel labelName;
    private CommandItemListener listener;
    private MoneyWidget price;

    public interface CommandItemListener {
        void removeClicked(CommandItem commandItem);
    }

    private CommandItem(TextureAtlas atlas) {
        DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
        NinePatchDrawable bg = new NinePatchDrawable(atlas.createPatch("command_bg"));
        bg.setRightWidth(bg.getLeftWidth());
        setBackground(bg);
        this.icon = ItemIcon.newInstance(atlas);
        AdaptiveLabel.AdaptiveLabelStyle styleName = new AdaptiveLabel.AdaptiveLabelStyle();
        styleName.font = font;
        styleName.fontColor = new Color(-19563521);
        styleName.fontSize = 36.0f;
        this.labelName = AdaptiveLabel.newInstance("", styleName);
        this.labelName.setAlignment(8);
        this.price = MoneyWidget.newInstance(MoneyWidget.MoneyWidgetStyle.newFlatDefault());
        Button.ButtonStyle styleRemove = new Button.ButtonStyle();
        styleRemove.up = new TextureRegionDrawable(atlas.findRegion("button_cross_up"));
        styleRemove.down = new TextureRegionDrawable(atlas.findRegion("button_cross_down"));
        styleRemove.disabled = new TextureRegionDrawable(atlas.findRegion("button_cross_disabled"));
        this.buttonRemove = SRButton.newInstance(styleRemove);
        add(this.icon);
        add(this.labelName).expandX().fillX().padLeft(64.0f);
        Table t = new Table();
        t.left();
        t.add(this.price);
        add(t).padRight(32.0f).padLeft(32.0f).minWidth(180.0f);
        add(this.buttonRemove).padRight(24.0f);
        this.buttonRemove.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.CommandItem.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && CommandItem.this.listener != null) {
                    CommandItem.this.listener.removeClicked(CommandItem.this);
                }
            }
        });
    }

    public static CommandItem newInstance(TextureAtlas atlas) {
        CommandItem instance = new CommandItem(atlas);
        return instance;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void setCommandIcon(PaintCmd paintCmd) {
        if (paintCmd == 0) {
            this.icon.setEmpty();
        }
        switch (paintCmd.getType()) {
            case FULL:
            case INSTALL_TINT:
            case PAINT_CENTER_BUMPER:
            case PAINT_CHASSIS:
            case PAINT_DECAL:
            case PAINT_DISK:
            case PAINT_DISK_FRONT:
            case PAINT_RIM:
            case PAINT_RIM_FRONT:
            case PAINT_FRONT_BUMPER:
            case PAINT_REAR_BUMPER:
                this.icon.setPaintIcon();
                break;
            case ADD_DECAL:
            case ADD_USER_DECAL:
                IDecalCmd decalCmd = (IDecalCmd) paintCmd;
                if (decalCmd.getDecal() != null) {
                    this.icon.setDecalIcon(decalCmd.getDecal());
                }
                break;
            case REMOVE_DECAL:
            case UPDATE_DECAL:
                break;
            default:
                this.icon.setEmpty();
                break;
        }
    }

    private void setCommandName(PaintCmd cmd) {
        if (cmd != null && cmd.getType() != null) {
            String typeName = cmd.getType().name();
            this.labelName.setText(SRGame.getInstance().getString("L_COMMAND_ITEM_NAME_" + typeName, new Object[0]));
        } else {
            this.labelName.setEmptyText();
        }
    }

    private void setCommandPrice(PaintCmd cmd) {
        if (cmd == null) {
            this.price.setPrice(Money.EMPTY);
        } else {
            this.price.setPrice(cmd.isFree() ? Money.EMPTY : cmd.getPrice());
        }
    }

    public void setCommand(PaintCmd cmd) {
        this.cmd = cmd;
        if (this.cmd == null) {
            setCommandIcon(null);
            setCommandName(null);
            setCommandPrice(null);
        } else {
            setCommandIcon(cmd);
            setCommandName(cmd);
            setCommandPrice(cmd);
        }
    }

    public PaintCmd getCommand() {
        return this.cmd;
    }

    public void setListener(CommandItemListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.icon.dispose();
    }

    public static class ItemIcon extends Container implements Disposable {
        private DecalIcon decalIcon;
        private Image paintIcon = new Image();

        protected ItemIcon(TextureAtlas atlas) {
            this.paintIcon.setFillParent(true);
            this.paintIcon.setRegion(atlas.findRegion("icon_part"));
            addActor(this.paintIcon);
            this.decalIcon = DecalIcon.newInstance(atlas);
            this.decalIcon.setFillParent(true);
            this.decalIcon.setVisible(false);
            addActor(this.decalIcon);
        }

        public static ItemIcon newInstance(TextureAtlas atlas) {
            ItemIcon instance = new ItemIcon(atlas);
            return instance;
        }

        private void hideAll() {
            this.paintIcon.setVisible(false);
            this.decalIcon.setVisible(false);
        }

        public void setPaintIcon() {
            hideAll();
            this.paintIcon.setVisible(true);
        }

        public void setDecalIcon(Decal decal) {
            hideAll();
            this.decalIcon.setVisible(true);
            this.decalIcon.setDecal(decal);
        }

        public void setBaseDecalIcon(BaseDecal baseDecal) {
            hideAll();
            this.decalIcon.setVisible(true);
            this.decalIcon.setBaseDecal(baseDecal);
        }

        public void setEmpty() {
            hideAll();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.decalIcon.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.decalIcon.getPrefHeight();
        }

        @Override // com.badlogic.gdx.utils.Disposable
        public void dispose() {
            this.decalIcon.dispose();
        }
    }

    public static class DecalIcon extends Container implements Disposable {
        private DecalWidget decalWidget;
        private Image background = new Image();

        protected DecalIcon(TextureAtlas atlas) {
            this.background.setRegion(atlas.findRegion("icon_decal_bg"));
            this.background.setFillParent(true);
            addActor(this.background);
            this.decalWidget = new DecalWidget();
            addActor(this.decalWidget);
        }

        public static DecalIcon newInstance(TextureAtlas atlas) {
            DecalIcon instance = new DecalIcon(atlas);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            float width = getWidth();
            float height = getHeight();
            this.decalWidget.setPosition(4.0f, 4.0f);
            this.decalWidget.setSize(width - 8.0f, height - 8.0f);
        }

        public void setDecal(Decal decal) {
            this.decalWidget.setDecal(decal);
        }

        public void setBaseDecal(BaseDecal baseDecal) {
            this.decalWidget.setBaseDecal(baseDecal);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.background.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.background.getPrefHeight();
        }

        @Override // com.badlogic.gdx.utils.Disposable
        public void dispose() {
            this.decalWidget.dispose();
        }
    }
}

package mobi.sr.game.ui.menu.paint;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.PaintStage;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.paint.CommandItem;
import mobi.sr.game.ui.paint.CommandList;
import mobi.sr.game.ui.paint.PriceWidget;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.PaintWrapper;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ApplyPaintMenu extends MenuBase implements Disposable, IObserver {
    private final TextureAtlas atlasPaint;
    private SRTextButton buttonBuy;
    private SRTextButton buttonRefuse;
    private CommandList commandList;
    private ApplyPaintMenuListener listener;
    private Sound soundBuy;
    private Sound soundClick;
    private final PaintStage stage;
    private PriceWidget totalPrice;

    public interface ApplyPaintMenuListener extends MenuBase.MenuBaseListener {
        @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
        void backClicked();

        void buyClicked();

        void refuseClicked();

        void removeCommandClicked(PaintCmd paintCmd);
    }

    public ApplyPaintMenu(PaintStage stage) {
        super(stage, false);
        this.stage = stage;
        this.atlasPaint = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Paint.pack");
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        this.soundBuy = SRGame.getInstance().getSound(SRSounds.BUY);
        this.buttonRefuse = SRTextButton.newButton(SRTextButton.ButtonColor.RED, SRGame.getInstance().getString("L_APPLY_PAINT_MENU_REFUSE", new Object[0]), 24.0f);
        addActor(this.buttonRefuse);
        this.totalPrice = PriceWidget.newInstance(this.atlasPaint);
        this.totalPrice.setCheckMoney(true);
        addActor(this.totalPrice);
        this.buttonBuy = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_APPLY_PAINT_MENU_BUY", new Object[0]));
        this.buttonBuy.setSoundClick(null);
        addActor(this.buttonBuy);
        this.commandList = CommandList.newInstance();
        addActor(this.commandList);
        addListeners();
    }

    private void addListeners() {
        this.commandList.setListener(new CommandList.CommandListListener() { // from class: mobi.sr.game.ui.menu.paint.ApplyPaintMenu.1
            @Override // mobi.sr.game.ui.paint.CommandList.CommandListListener
            public void removeCommand(CommandItem sender) {
                if (ApplyPaintMenu.this.listener != null) {
                    ApplyPaintMenu.this.listener.removeCommandClicked(sender.getCommand());
                }
            }
        });
        this.buttonRefuse.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.paint.ApplyPaintMenu.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && ApplyPaintMenu.this.listener != null) {
                    ApplyPaintMenu.this.listener.refuseClicked();
                }
            }
        });
        this.buttonBuy.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.paint.ApplyPaintMenu.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    User user = SRGame.getInstance().getUser();
                    Money price = ApplyPaintMenu.this.totalPrice.getPrice();
                    if (price.isZero() || !user.getMoney().checkMoney(price)) {
                        if (ApplyPaintMenu.this.soundClick != null) {
                            ApplyPaintMenu.this.soundClick.play();
                        }
                    } else if (ApplyPaintMenu.this.soundBuy != null) {
                        ApplyPaintMenu.this.soundBuy.play();
                    }
                    if (ApplyPaintMenu.this.listener != null) {
                        ApplyPaintMenu.this.listener.buyClicked();
                    }
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.buttonRefuse.setPosition(-this.buttonRefuse.getWidth(), height - 150.0f);
        this.buttonBuy.setPosition(-this.buttonBuy.getWidth(), (this.buttonRefuse.getY() - this.buttonBuy.getHeight()) - 16.0f);
        this.totalPrice.setSize(this.buttonBuy.getWidth() * 0.9f, this.totalPrice.getPrefHeight());
        this.totalPrice.setPosition(-this.totalPrice.getWidth(), (this.buttonBuy.getY() - this.totalPrice.getHeight()) + 32.0f);
        this.commandList.setSize(((width - 4.0f) - this.buttonRefuse.getWidth()) - 64.0f, this.buttonRefuse.getTop() - 32.0f);
        this.commandList.setPosition(width, 32.0f);
        this.buttonRefuse.addAction(Actions.moveTo(4.0f, height - 150.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.buttonBuy.addAction(moveToAction(4.0f, (this.buttonRefuse.getY() - this.buttonBuy.getHeight()) - 16.0f));
        this.totalPrice.addAction(moveToAction(((this.buttonBuy.getWidth() - this.totalPrice.getWidth()) * 0.5f) + 4.0f, (this.buttonBuy.getY() - this.totalPrice.getHeight()) + 32.0f));
        this.commandList.addAction(moveToAction((width - this.commandList.getWidth()) - 32.0f, 32.0f));
        showCommands();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.buttonRefuse.addAction(Actions.moveTo(-this.buttonRefuse.getWidth(), height - 150.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.buttonBuy.addAction(moveToAction(-this.buttonBuy.getWidth(), (this.buttonRefuse.getY() - this.buttonBuy.getHeight()) - 16.0f));
        this.totalPrice.addAction(moveToAction(-this.totalPrice.getWidth(), (this.buttonBuy.getY() - this.totalPrice.getHeight()) + 32.0f));
        this.commandList.addAction(moveToAction(width, 32.0f));
    }

    private void showCommands() {
        this.commandList.removeAllCommands();
        PaintWrapper wrapper = this.stage.getPaintWrapper();
        setTotalPrice(wrapper.getTotalCost());
        for (PaintCmd cmd : wrapper.getCommands()) {
            if (cmd.isVisible()) {
                CommandItem commandItem = CommandItem.newInstance(this.atlasPaint);
                commandItem.setCommand(cmd);
                this.commandList.addCommand(commandItem);
            }
        }
        if (this.commandList.isEmpty() && this.listener != null) {
            this.listener.backClicked();
        }
    }

    public void removeCommand(PaintCmd cmd) {
        this.commandList.removeCommand(cmd);
        if (this.commandList.isEmpty() && this.listener != null) {
            this.listener.backClicked();
        }
    }

    public void updateCommandList() {
        showCommands();
    }

    public void setTotalPrice(Money price) {
        this.totalPrice.setPrice(price);
        updateBuyButton();
    }

    private void updateBuyButton() {
        User user = SRGame.getInstance().getUser();
        Money price = this.totalPrice.getPrice();
        if (user.getMoney().checkMoney(price)) {
            this.buttonBuy.setDisabled(false);
        } else if (SRUtils.moneyIsNotEnoughDollar(price)) {
            this.buttonBuy.setDisabled(false);
        } else {
            this.buttonBuy.setDisabled(true);
        }
    }

    public void setListener(ApplyPaintMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object sender, int event, Object... objects) {
        if (isVisible() && (sender instanceof User)) {
            updateBuyButton();
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.commandList.dispose();
    }
}

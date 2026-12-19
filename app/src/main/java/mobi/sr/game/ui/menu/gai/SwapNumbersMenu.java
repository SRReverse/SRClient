package mobi.sr.game.ui.menu.gai;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.util.Collection;
import mobi.square.common.exception.GameException;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.CarNumberWidget;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.EventDropTarget;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.garage.Garage;
import mobi.sr.logic.police.CarNumber;

/* JADX INFO: loaded from: classes3.dex */
public class SwapNumbersMenu extends MenuBase {
    private SRButton buttonLeftDown;
    private SRButton buttonLeftUp;
    private SRButton buttonRightDown;
    private SRButton buttonRightUp;
    private SRTextButton buttonSwap;
    private long[] carIds;
    private CarNumberWidget carNumberLeft;
    private CarNumberWidget carNumberRight;
    private DragAndDrop dragAndDrop;
    private AdaptiveLabel hint;
    private int leftCarIndex;
    private SwapNumbersMenuListener listener;
    private int rightCarIndex;
    private static final String TAG = SwapNumbersMenu.class.getSimpleName();

    public interface SwapNumbersMenuListener extends MenuBase.MenuBaseListener {
        void switchLeftCar(long j);

        void switchRightCar(long j);
    }

    public SwapNumbersMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlasGai = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Gai.pack");
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        Button.ButtonStyle styleUp = new Button.ButtonStyle();
        styleUp.up = new TextureRegionDrawable(atlasGai.findRegion("arrow_up"));
        Button.ButtonStyle styleDown = new Button.ButtonStyle();
        styleDown.up = new TextureRegionDrawable(atlasGai.findRegion("arrow_down"));
        this.buttonLeftUp = SRButton.newInstance(styleUp);
        this.buttonLeftDown = SRButton.newInstance(styleDown);
        this.buttonRightUp = SRButton.newInstance(styleUp);
        this.buttonRightDown = SRButton.newInstance(styleDown);
        addActor(this.buttonLeftUp);
        addActor(this.buttonLeftDown);
        addActor(this.buttonRightUp);
        addActor(this.buttonRightDown);
        AdaptiveLabel.AdaptiveLabelStyle styleHint = new AdaptiveLabel.AdaptiveLabelStyle();
        styleHint.font = fontTahoma;
        styleHint.fontColor = Color.WHITE;
        styleHint.fontSize = 28.0f;
        styleHint.background = new TextureRegionDrawable(atlasGai.findRegion("hint_bg"));
        this.hint = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SWAP_NUMBERS_MENU_HINT", new Object[0]), styleHint);
        this.hint.setAlignment(1);
        addActor(this.hint);
        SRTextButton.TextButtonStyle styleSwap = new SRTextButton.TextButtonStyle();
        styleSwap.font = fontNeuropol;
        styleSwap.fontSize = 24.0f;
        styleSwap.fontColor = Color.WHITE;
        styleSwap.up = new TextureRegionDrawable(atlasGai.findRegion("round_button_up"));
        styleSwap.down = new TextureRegionDrawable(atlasGai.findRegion("round_button_down"));
        styleSwap.disabled = new TextureRegionDrawable(atlasGai.findRegion("round_button_disabled"));
        this.buttonSwap = new SRTextButton(SRGame.getInstance().getString("L_SWAP_NUMBERS_MENU_SWAP", new Object[0]), styleSwap);
        this.buttonSwap.pack();
        addActor(this.buttonSwap);
        this.carNumberRight = CarNumberWidget.newInstance();
        this.carNumberRight.setOrigin(1);
        addActor(this.carNumberRight);
        this.carNumberLeft = CarNumberWidget.newInstance();
        this.carNumberLeft.setOrigin(1);
        addActor(this.carNumberLeft);
        this.dragAndDrop = new DragAndDrop();
        this.dragAndDrop.addSource(new CarNumberDADSource(this.dragAndDrop, this.carNumberLeft));
        this.dragAndDrop.addSource(new CarNumberDADSource(this.dragAndDrop, this.carNumberRight));
        this.dragAndDrop.addTarget(new CarNumberDADTarget(this.carNumberLeft));
        this.dragAndDrop.addTarget(new CarNumberDADTarget(this.carNumberRight));
        addListeners();
    }

    private void addListeners() {
        this.buttonLeftUp.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.gai.SwapNumbersMenu.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... objects) {
                if (event == 1) {
                    SwapNumbersMenu.this.switchLeftIndex(SwapNumbersMenu.this.nextIndex(SwapNumbersMenu.this.leftCarIndex, 1, SwapNumbersMenu.this.rightCarIndex));
                }
            }
        });
        this.buttonLeftDown.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.gai.SwapNumbersMenu.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... objects) {
                if (event == 1) {
                    SwapNumbersMenu.this.switchLeftIndex(SwapNumbersMenu.this.nextIndex(SwapNumbersMenu.this.leftCarIndex, -1, SwapNumbersMenu.this.rightCarIndex));
                }
            }
        });
        this.buttonRightUp.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.gai.SwapNumbersMenu.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... objects) {
                if (event == 1) {
                    SwapNumbersMenu.this.switchRightIndex(SwapNumbersMenu.this.nextIndex(SwapNumbersMenu.this.rightCarIndex, 1, SwapNumbersMenu.this.leftCarIndex));
                }
            }
        });
        this.buttonRightDown.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.gai.SwapNumbersMenu.4
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... objects) {
                if (event == 1) {
                    SwapNumbersMenu.this.switchRightIndex(SwapNumbersMenu.this.nextIndex(SwapNumbersMenu.this.rightCarIndex, -1, SwapNumbersMenu.this.leftCarIndex));
                }
            }
        });
        this.buttonSwap.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.gai.SwapNumbersMenu.5
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... objects) {
                if (event == 1) {
                    SwapNumbersMenu.this.swapNumbers();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int nextIndex(int index, int d, int neighborIndex) {
        int nextIndex;
        int nextIndex2 = index + d;
        if (nextIndex2 < 0) {
            nextIndex = nextIndex2 + this.carIds.length;
        } else {
            nextIndex = nextIndex2 % this.carIds.length;
        }
        if (nextIndex == neighborIndex) {
            nextIndex += d;
        }
        if (nextIndex < 0) {
            return nextIndex + this.carIds.length;
        }
        return nextIndex % this.carIds.length;
    }

    private boolean isCanSwap() {
        Garage garage = SRGame.getInstance().getUser().getGarage();
        UserCar leftCar = garage.getCar(this.carIds[this.leftCarIndex]);
        UserCar rightCar = garage.getCar(this.carIds[this.rightCarIndex]);
        if (leftCar == null || rightCar == null) {
            return false;
        }
        return (leftCar.getNumber().isTransit() && rightCar.getNumber().isTransit()) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchLeftIndex(int index) {
        this.leftCarIndex = index;
        Gdx.app.debug(TAG, String.format("switchLeftIndex: %d", Integer.valueOf(index)));
        Garage garage = SRGame.getInstance().getUser().getGarage();
        this.carNumberLeft.setCarNumber(garage.getCar(this.carIds[index]).getNumber());
        boolean isCanSwap = isCanSwap();
        this.buttonSwap.setDisabled(isCanSwap ? false : true);
        this.carNumberLeft.setTouchable(isCanSwap);
        this.carNumberRight.setTouchable(isCanSwap);
        if (this.listener != null) {
            this.listener.switchLeftCar(this.carIds[index]);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchRightIndex(int index) {
        this.rightCarIndex = index;
        Gdx.app.debug(TAG, String.format("switchRightIndex: %d", Integer.valueOf(index)));
        Garage garage = SRGame.getInstance().getUser().getGarage();
        this.carNumberRight.setCarNumber(garage.getCar(this.carIds[index]).getNumber());
        boolean isCanSwap = isCanSwap();
        this.buttonSwap.setDisabled(isCanSwap ? false : true);
        this.carNumberLeft.setTouchable(isCanSwap);
        this.carNumberRight.setTouchable(isCanSwap);
        if (this.listener != null) {
            this.listener.switchRightCar(this.carIds[index]);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void swapNumbers() {
        long leftCarId = this.carIds[this.leftCarIndex];
        long rightCarId = this.carIds[this.rightCarIndex];
        try {
            SRGame.getInstance().getController().swapNumbers(leftCarId, rightCarId);
            Interpolation interp = Interpolation.exp10;
            lock();
            this.carNumberLeft.addAction(Actions.parallel(Actions.sequence(Actions.scaleTo(1.25f, 1.25f, 0.25f, interp), Actions.scaleTo(1.0f, 1.0f, 0.25f, interp)), Actions.moveTo(this.carNumberRight.getX(), this.carNumberRight.getY(), 0.5f, interp)));
            this.carNumberRight.addAction(Actions.parallel(Actions.sequence(Actions.scaleTo(0.75f, 0.75f, 0.25f, interp), Actions.scaleTo(1.0f, 1.0f, 0.25f, interp), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.menu.gai.SwapNumbersMenu.6
                @Override // java.lang.Runnable
                public void run() {
                    SwapNumbersMenu.this.unlock();
                    CarNumberWidget tmpWidget = SwapNumbersMenu.this.carNumberLeft;
                    SwapNumbersMenu.this.carNumberLeft = SwapNumbersMenu.this.carNumberRight;
                    SwapNumbersMenu.this.carNumberRight = tmpWidget;
                    SwapNumbersMenu.this.swapActor(SwapNumbersMenu.this.carNumberLeft, SwapNumbersMenu.this.carNumberRight);
                    CarNumber tmpNumber = SwapNumbersMenu.this.carNumberLeft.getCarNumber();
                    SwapNumbersMenu.this.carNumberLeft.setCarNumber(SwapNumbersMenu.this.carNumberRight.getCarNumber());
                    SwapNumbersMenu.this.carNumberRight.setCarNumber(tmpNumber);
                }
            })), Actions.moveTo(this.carNumberLeft.getX(), this.carNumberLeft.getY(), 0.5f, interp)));
        } catch (GameException ex) {
            this.stage.handleGameException(ex);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void swapNumbersDAD(CarNumberWidget dropWidget) {
        long leftCarId = this.carIds[this.leftCarIndex];
        long rightCarId = this.carIds[this.rightCarIndex];
        float width = getWidth();
        Vector2 vec = new Vector2();
        vec.x = dropWidget.getX();
        vec.y = dropWidget.getY();
        stageToLocalCoordinates(vec);
        addActor(dropWidget);
        dropWidget.setX(vec.x);
        dropWidget.setY(vec.y);
        float leftX = ((0.5f * width) - this.carNumberLeft.getWidth()) - 16.0f;
        float leftY = this.buttonSwap.getHeight() + this.hint.getHeight() + 64.0f;
        float rightX = (0.5f * width) + 16.0f;
        float rightY = this.buttonSwap.getHeight() + this.hint.getHeight() + 64.0f;
        try {
            SRGame.getInstance().getController().swapNumbers(leftCarId, rightCarId);
            Interpolation interp = Interpolation.exp10;
            lock();
            this.carNumberLeft.addAction(Actions.moveTo(rightX, rightY, 0.25f, interp));
            this.carNumberRight.addAction(Actions.parallel(Actions.sequence(Actions.run(new Runnable() { // from class: mobi.sr.game.ui.menu.gai.SwapNumbersMenu.7
                @Override // java.lang.Runnable
                public void run() {
                    SwapNumbersMenu.this.unlock();
                    CarNumberWidget tmpWidget = SwapNumbersMenu.this.carNumberLeft;
                    SwapNumbersMenu.this.carNumberLeft = SwapNumbersMenu.this.carNumberRight;
                    SwapNumbersMenu.this.carNumberRight = tmpWidget;
                    SwapNumbersMenu.this.swapActor(SwapNumbersMenu.this.carNumberLeft, SwapNumbersMenu.this.carNumberRight);
                    CarNumber tmpNumber = SwapNumbersMenu.this.carNumberLeft.getCarNumber();
                    SwapNumbersMenu.this.carNumberLeft.setCarNumber(SwapNumbersMenu.this.carNumberRight.getCarNumber());
                    SwapNumbersMenu.this.carNumberRight.setCarNumber(tmpNumber);
                }
            })), Actions.moveTo(leftX, leftY, 0.25f, interp)));
        } catch (GameException ex) {
            this.stage.handleGameException(ex);
        }
    }

    private void init() {
        Garage garage = SRGame.getInstance().getUser().getGarage();
        UserCar currentCar = garage.getCurrentCar();
        Collection<UserCar> cars = garage.getCars().values();
        int size = cars.size();
        this.carIds = new long[size];
        int i = 0;
        for (UserCar userCar : cars) {
            this.carIds[i] = userCar.getId();
            i++;
        }
        int lindex = SRUtils.findIndex(this.carIds, currentCar.getId());
        int rindex = lindex != 0 ? 0 : 1;
        switchLeftIndex(lindex);
        switchRightIndex(rindex);
        boolean visibleArrow = cars.size() > 2;
        this.buttonLeftUp.setVisible(visibleArrow);
        this.buttonLeftDown.setVisible(visibleArrow);
        this.buttonRightUp.setVisible(visibleArrow);
        this.buttonRightDown.setVisible(visibleArrow);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        init();
        float width = getWidth();
        float height = getHeight();
        this.buttonLeftUp.setPosition(-this.buttonLeftUp.getWidth(), (height - 32.0f) - this.buttonLeftUp.getHeight());
        this.buttonLeftDown.setPosition(-this.buttonLeftDown.getWidth(), 32.0f);
        this.buttonRightUp.setPosition(width, (height - 32.0f) - this.buttonRightUp.getHeight());
        this.buttonRightDown.setPosition(width, 32.0f);
        this.buttonLeftUp.addAction(moveToAction(32.0f, this.buttonLeftUp.getY()));
        this.buttonSwap.setPosition((width - this.buttonSwap.getWidth()) * 0.5f, -this.buttonSwap.getHeight());
        this.hint.setSize(width * 0.5f, this.hint.getPrefHeight() * 1.5f);
        this.hint.setPosition((width - this.hint.getWidth()) * 0.5f, -this.hint.getHeight());
        this.carNumberLeft.setPosition(-this.carNumberLeft.getWidth(), this.buttonSwap.getHeight() + this.hint.getHeight() + 64.0f);
        this.carNumberRight.setPosition(width, this.buttonSwap.getHeight() + this.hint.getHeight() + 64.0f);
        this.buttonLeftDown.addAction(moveToAction(32.0f, this.buttonLeftDown.getY()));
        this.buttonRightUp.addAction(moveToAction((width - this.buttonRightUp.getWidth()) - 32.0f, this.buttonRightUp.getY()));
        this.buttonRightDown.addAction(moveToAction((width - this.buttonRightDown.getWidth()) - 32.0f, this.buttonRightDown.getY()));
        this.buttonSwap.addAction(moveToAction((width - this.buttonSwap.getWidth()) * 0.5f, 32.0f));
        this.hint.addAction(moveToAction((width - this.hint.getWidth()) * 0.5f, this.buttonSwap.getHeight() + 48.0f));
        this.carNumberLeft.addAction(moveToAction(((width * 0.5f) - this.carNumberLeft.getWidth()) - 16.0f, this.buttonSwap.getHeight() + this.hint.getHeight() + 64.0f));
        this.carNumberRight.addAction(moveToAction((width * 0.5f) + 16.0f, this.buttonSwap.getHeight() + this.hint.getHeight() + 64.0f));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.buttonLeftUp.addAction(moveToAction(-this.buttonLeftUp.getWidth(), (height - 32.0f) - this.buttonLeftUp.getHeight()));
        this.buttonLeftDown.addAction(moveToAction(-this.buttonLeftDown.getWidth(), 32.0f));
        this.buttonRightUp.addAction(moveToAction(width, (height - 32.0f) - this.buttonRightUp.getHeight()));
        this.buttonRightDown.addAction(moveToAction(width, 32.0f));
        this.buttonSwap.addAction(moveToAction((width - this.buttonSwap.getWidth()) * 0.5f, -this.buttonSwap.getHeight()));
        this.hint.addAction(moveToAction((width - this.hint.getWidth()) * 0.5f, -this.hint.getHeight()));
        this.carNumberLeft.addAction(moveToAction(-this.carNumberLeft.getWidth(), this.buttonSwap.getHeight() + this.hint.getHeight() + 64.0f));
        this.carNumberRight.addAction(moveToAction(width, this.buttonSwap.getHeight() + this.hint.getHeight() + 64.0f));
    }

    public void setListener(SwapNumbersMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public class CarNumberDADSource extends DragAndDrop.Source {
        private float oldX;
        private float oldY;
        private DragAndDrop parent;
        private CarNumberWidget widget;

        public CarNumberDADSource(DragAndDrop parent, CarNumberWidget widget) {
            super(widget);
            this.parent = parent;
            this.widget = widget;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public DragAndDrop.Payload dragStart(InputEvent event, float x, float y, int pointer) {
            this.oldX = this.widget.getX();
            this.oldY = this.widget.getY();
            DragAndDrop.Payload payload = new DragAndDrop.Payload();
            payload.setDragActor(this.widget);
            this.parent.setDragActorPosition(getActor().getWidth() * 0.5f, (-getActor().getHeight()) * 0.5f);
            return payload;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public void dragStop(InputEvent event, float x, float y, int pointer, DragAndDrop.Payload payload, DragAndDrop.Target target) {
            if (target == null || !(target.getActor() instanceof CarNumberWidget)) {
                this.widget.setPosition(this.oldX, this.oldY);
                SwapNumbersMenu.this.addActor(this.widget);
            }
        }
    }

    public class CarNumberDADTarget extends EventDropTarget {
        private CarNumberWidget widget;

        public CarNumberDADTarget(CarNumberWidget widget) {
            super(widget);
            this.widget = widget;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            if (!(payload.getDragActor() instanceof CarNumberWidget)) {
                return false;
            }
            this.widget.setEffectVisible(true);
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void reset(DragAndDrop.Source source, DragAndDrop.Payload payload) {
            super.reset(source, payload);
            this.widget.setEffectVisible(false);
        }

        @Override // mobi.sr.game.ui.base.EventDropTarget, com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            super.drop(source, payload, x, y, pointer);
            if (payload.getDragActor() instanceof CarNumberWidget) {
                CarNumberWidget carNumberWidget = (CarNumberWidget) payload.getDragActor();
                SwapNumbersMenu.this.swapNumbersDAD(carNumberWidget);
            }
        }
    }
}

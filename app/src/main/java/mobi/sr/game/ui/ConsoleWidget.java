package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;
import mobi.square.console.Command;
import mobi.square.console.Console;
import mobi.square.console.IConsole;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.game.utils.observer.Observable;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class ConsoleWidget extends Container implements IObserver {
    public static final int MAX_SYMBOLS = 2000;
    private AnimationVisibleManager animationVisibleManager;
    private static StringBuffer buffer;
    private final IConsole console;
    private int historyIndex;
    private TextField input;
    private Console internal;
    private static Observable observable;
    private AdaptiveLabel output;
    private SRScrollPane pane;
    private Table root;
    private static PrintStream syserr;
    private static PrintStream sysout;
    private Table table;
    private static boolean inited = false;

    public interface ConsoleListener {
        void onChanged(CharSequence charSequence);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void checkBuffer() {
        if (buffer.length() >= 2000) {
            int index = buffer.indexOf(StringUtils.LF);
            if (index != -1) {
                buffer.delete(0, index + 1);
            } else {
                buffer.delete(0, (buffer.length() - 2000) + 1);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void clearBuffer() {
        buffer.setLength(0);
        checkBuffer();
        notifyEvent(buffer, 0);
    }

    public static void init() {
        if (!inited) {
            inited = true;
            observable = new Observable();
            buffer = new StringBuffer();
            sysout = System.out;
            syserr = System.err;
            System.setOut(new PrintStream(new OutputStream() { // from class: mobi.sr.game.ui.ConsoleWidget.1
                @Override // java.io.OutputStream
                public void write(int b) throws IOException {
                    ConsoleWidget.sysout.write(b);
                    if (b != 13) {
                        ConsoleWidget.buffer.append((char) b);
                        ConsoleWidget.checkBuffer();
                        ConsoleWidget.notifyEvent(ConsoleWidget.buffer, 0);
                    }
                }
            }));
            System.setErr(new PrintStream(new OutputStream() { // from class: mobi.sr.game.ui.ConsoleWidget.2
                @Override // java.io.OutputStream
                public void write(int b) throws IOException {
                    ConsoleWidget.syserr.write(b);
                    if (b != 13) {
                        ConsoleWidget.buffer.append((char) b);
                        ConsoleWidget.checkBuffer();
                        ConsoleWidget.notifyEvent(ConsoleWidget.buffer, 0);
                    }
                }
            }));
        }
    }

    public static void destroy() {
        if (inited) {
            inited = false;
            System.setOut(sysout);
            System.setErr(syserr);
            observable = null;
            buffer = null;
        }
    }

    public static boolean isInited() {
        return inited;
    }

    public static void addObserver(IObserver observer) {
        observable.addObserver(observer);
    }

    public static void removeObserver(IObserver observer) {
        observable.removeObserver(observer);
    }

    public static void notifyEvent(Object sender, int event) {
        observable.notifyEvent(sender, event);
    }

    public ConsoleWidget(IConsole console) {
        if (!inited) {
            throw new IllegalStateException("ConsoleWidget not inited!");
        }
        if (console == null) {
            throw new IllegalArgumentException("console cannot be null");
        }
        this.console = console;
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        BitmapFont font = SRGame.getInstance().getFontDejavu();
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle styleOutput = new AdaptiveLabel.AdaptiveLabelStyle();
        styleOutput.font = font;
        styleOutput.fontColor = Color.BLACK;
        styleOutput.fontSize = 24.0f;
        this.output = AdaptiveLabel.newInstance(styleOutput);
        this.output.setAlignment(10);
        this.output.setWrap(true);
        TextField.TextFieldStyle styleInput = new TextField.TextFieldStyle();
        styleInput.font = font;
        styleInput.fontColor = Color.BLACK;
        styleInput.background = new NinePatchDrawable(atlas.createPatch("console_bg"));
        styleInput.cursor = new TextureRegionDrawable(atlas.findRegion("console_cursor"));
        styleInput.selection = new TextureRegionDrawable(atlas.findRegion("console_selection"));
        this.input = new TextField("", styleInput);
        this.table = new Table();
        this.table.add(this.output).expand().fill();
        this.pane = new SRScrollPane(this.table);
        Table t = new Table();
        t.setBackground(new NinePatchDrawable(atlas.createPatch("console_bg")));
        t.add(this.pane).grow();
        this.root.add(t).grow().row();
        this.root.add(this.input).growX().row();
        setVisible(false);
        this.animationVisibleManager = new AnimationVisibleManager(this);
        this.historyIndex = -1;
        update();
        this.internal = new Console();
        this.internal.addCommand(new Clear());
        addListeners();
    }

    private void addListeners() {
        this.animationVisibleManager.setAnimator(new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.ConsoleWidget.3
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                Stage stage = ConsoleWidget.this.getStage();
                if (stage == null) {
                    return null;
                }
                return Actions.sequence(Actions.moveTo(0.0f, stage.getHeight()), Actions.moveTo(0.0f, stage.getHeight() * 0.5f, 0.25f, Interpolation.exp10));
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                Stage stage = ConsoleWidget.this.getStage();
                if (stage == null) {
                    return null;
                }
                return Actions.moveTo(0.0f, stage.getHeight(), 0.25f, Interpolation.exp10);
            }
        });
        this.animationVisibleManager.setListener(new AnimationVisibleManager.AnimationVisibleManagerListener() { // from class: mobi.sr.game.ui.ConsoleWidget.4
            @Override // mobi.sr.game.ui.AnimationVisibleManager.AnimationVisibleManagerListener
            public void onShowStart(Actor actor) {
                ConsoleWidget.this.update();
                ConsoleWidget.this.toFront();
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.AnimationVisibleManagerListener
            public void onShowFinish(Actor actor) {
                ConsoleWidget.this.setKeyboardFocus();
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.AnimationVisibleManagerListener
            public void onHideStart(Actor actor) {
                Stage stage = ConsoleWidget.this.getStage();
                if (stage != null && stage.getKeyboardFocus() == ConsoleWidget.this.input) {
                    stage.setKeyboardFocus(null);
                }
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.AnimationVisibleManagerListener
            public void onHideFinish(Actor actor) {
            }
        });
        this.input.setTextFieldFilter(new TextField.TextFieldFilter() { // from class: mobi.sr.game.ui.ConsoleWidget.5
            @Override // com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldFilter
            public boolean acceptChar(TextField textField, char c) {
                return (c == '`' || c == '~') ? false : true;
            }
        });
        this.input.addListener(new InputListener() { // from class: mobi.sr.game.ui.ConsoleWidget.6
            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == 66) {
                    String text = ConsoleWidget.this.input.getText().trim();
                    ConsoleWidget.this.input.setText("");
                    if (text.isEmpty()) {
                        return true;
                    }
                    try {
                        ConsoleWidget.this.execute(text);
                        return true;
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        return true;
                    }
                }
                if (keycode == 19) {
                    ConsoleWidget.this.keyDownUp();
                    return true;
                }
                if (keycode == 20) {
                    ConsoleWidget.this.keyDownDown();
                    return true;
                }
                return super.keyDown(event, keycode);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void execute(String text) {
        this.historyIndex = -1;
        this.console.execute(text);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    protected void setStage(Stage stage) {
        super.setStage(stage);
    }

    public void show() {
        this.animationVisibleManager.show();
    }

    public void hide() {
        this.animationVisibleManager.hide();
    }

    public void onResize() {
        setSize(getStage().getWidth(), getStage().getHeight() * 0.5f);
        if (this.animationVisibleManager.isShown()) {
            this.animationVisibleManager.hide();
            this.animationVisibleManager.show();
        }
    }

    public boolean isShown() {
        return this.animationVisibleManager.isShown();
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object sender, int event, Object... objects) {
        if (isShown()) {
            CharSequence str = (CharSequence) sender;
            updateText(str);
        }
    }

    public void update() {
        updateText(buffer);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void keyDownUp() {
        if (this.console.getHistorySize() != 0) {
            if (this.historyIndex == -1) {
                this.historyIndex = this.console.getHistorySize() - 1;
            } else {
                this.historyIndex--;
                if (this.historyIndex == -1) {
                    this.historyIndex = this.console.getHistorySize() - 1;
                }
            }
            this.input.setText(this.console.getHistory(this.historyIndex));
            this.input.setCursorPosition(this.input.getText().length());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void keyDownDown() {
        if (this.console.getHistorySize() != 0) {
            if (this.historyIndex == -1) {
                this.historyIndex = this.console.getHistorySize() - 1;
            } else {
                this.historyIndex++;
                if (this.historyIndex >= this.console.getHistorySize()) {
                    this.historyIndex = 0;
                }
            }
            this.input.setText(this.console.getHistory(this.historyIndex));
            this.input.setCursorPosition(this.input.getText().length());
        }
    }

    private void updateText(CharSequence str) {
        this.output.setText(str);
        this.output.validate();
        this.table.validate();
        this.pane.validate();
        this.pane.setScrollPercentY(1.0f);
    }

    public IConsole getConsole() {
        return this.console;
    }

    public void setKeyboardFocus() {
        getStage().setKeyboardFocus(this.input);
    }

    private class Clear extends Command {
        private Clear() {
        }

        @Override // mobi.square.console.Command
        public String getName() {
            return "clear";
        }

        @Override // mobi.square.console.Command
        public void execute(List<String> args) {
            ConsoleWidget.clearBuffer();
        }

        @Override // mobi.square.console.Command
        public String getHelp() {
            return null;
        }
    }
}

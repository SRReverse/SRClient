package mobi.sr.game.ui.base;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.StageBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Disableable;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.UIUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Clipboard;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.Pools;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.Timer;
import io.netty.util.internal.StringUtil;
import mobi.sr.game.statistics.Statistics;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class AdaptiveTextField extends Widget implements Disableable {
    private static final char BACKSPACE = '\b';
    private static final char BULLET = 149;
    private static final char DELETE = 127;
    protected static final char ENTER_ANDROID = '\n';
    protected static final char ENTER_DESKTOP = '\r';
    private static final char TAB = '\t';
    Clipboard clipboard;
    protected int cursor;
    boolean disabled;
    protected CharSequence displayText;
    TextFieldFilter filter;
    protected float fontOffset;
    protected boolean hasSelection;
    InputListener inputListener;
    long lastBlink;
    TextFieldListener listener;
    private String messageText;
    boolean onlyFontChars = true;
    private StringBuilder passwordBuffer;
    boolean passwordMode;
    boolean programmaticChangeEvents;
    float renderOffset;
    protected int selectionStart;
    private float selectionWidth;
    private float selectionX;
    TextField.TextFieldStyle style;
    protected String text;
    protected float textHeight;
    protected float textOffset;
    private int visibleTextEnd;
    private int visibleTextStart;
    protected boolean writeEnters;
    private static final Vector2 tmp1 = new Vector2();
    private static final Vector2 tmp2 = new Vector2();
    private static final Vector2 tmp3 = new Vector2();
    public static float keyRepeatInitialTime = 0.4f;
    public static float keyRepeatTime = 0.1f;
    protected final GlyphLayout layout = new GlyphLayout();
    protected final FloatArray glyphPositions = new FloatArray();
    OnscreenKeyboard keyboard = new DefaultOnscreenKeyboard();
    boolean focusTraversal = true;
    private int textHAlign = 8;
    private char passwordCharacter = BULLET;
    private int maxLength = 0;
    private float blinkTime = 0.32f;
    boolean cursorOn = true;
    KeyRepeatTask keyRepeatTask = new KeyRepeatTask();
    private float fontScale = 1.0f;
    private float fontSize = 0.0f;

    public interface OnscreenKeyboard {
        void show(boolean z);
    }

    public interface TextFieldListener {
        void keyTyped(AdaptiveTextField adaptiveTextField, char c);
    }

    public AdaptiveTextField(String text, AdaptiveTextFieldStyle style) {
        setStyle(style);
        this.clipboard = Gdx.app.getClipboard();
        initialize();
        setText(text);
        setSize(getPrefWidth(), getPrefHeight());
    }

    protected void initialize() {
        InputListener inputListenerCreateInputListener = createInputListener();
        this.inputListener = inputListenerCreateInputListener;
        addListener(inputListenerCreateInputListener);
    }

    protected InputListener createInputListener() {
        return new TextFieldClickListener();
    }

    protected int letterUnderCursor(float x) {
        float x2 = x - (this.renderOffset + this.textOffset);
        int index = this.glyphPositions.size - 1;
        float[] glyphPositions = this.glyphPositions.items;
        int n = this.glyphPositions.size;
        for (int i = 0; i < n; i++) {
            if (glyphPositions[i] > x2) {
                index = i - 1;
                break;
            }
        }
        return Math.max(0, index);
    }

    protected boolean isWordCharacter(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
    }

    protected int[] wordUnderCursor(int at) {
        String text = this.text;
        int right = text.length();
        int left = 0;
        for (int index = at; index < right; index++) {
            if (!isWordCharacter(text.charAt(index))) {
                right = index;
                break;
            }
        }
        for (int index2 = at - 1; index2 > -1; index2--) {
            if (!isWordCharacter(text.charAt(index2))) {
                left = index2 + 1;
                break;
            }
        }
        return new int[]{left, right};
    }

    int[] wordUnderCursor(float x) {
        return wordUnderCursor(letterUnderCursor(x));
    }

    boolean withinMaxLength(int size) {
        return this.maxLength <= 0 || size < this.maxLength;
    }

    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }

    public int getMaxLength() {
        return this.maxLength;
    }

    public void setOnlyFontChars(boolean onlyFontChars) {
        this.onlyFontChars = onlyFontChars;
    }

    public void setStyle(AdaptiveTextFieldStyle style) {
        if (style == null) {
            throw new IllegalArgumentException("style cannot be null.");
        }
        this.style = style;
        this.fontSize = style.fontSize;
        computeFontScale();
        this.textHeight = (style.font.getCapHeight() - (style.font.getDescent() * 2.0f)) * this.fontScale;
        invalidateHierarchy();
    }

    public TextField.TextFieldStyle getStyle() {
        return this.style;
    }

    protected void calculateOffsets() {
        float visibleWidth = getWidth();
        if (this.style.background != null) {
            visibleWidth -= this.style.background.getLeftWidth() + this.style.background.getRightWidth();
        }
        float position = this.glyphPositions.get(this.cursor);
        float distance = position - Math.abs(this.renderOffset);
        if (distance <= 0.0f) {
            if (this.cursor > 0) {
                this.renderOffset = -this.glyphPositions.get(this.cursor - 1);
            } else {
                this.renderOffset = 0.0f;
            }
        } else if (distance > visibleWidth) {
            this.renderOffset -= distance - visibleWidth;
        }
        this.visibleTextStart = 0;
        this.textOffset = 0.0f;
        float start = Math.abs(this.renderOffset);
        int glyphCount = this.glyphPositions.size;
        float[] glyphPositions = this.glyphPositions.items;
        float startPos = 0.0f;
        for (int i = 0; i < glyphCount; i++) {
            if (glyphPositions[i] >= start) {
                this.visibleTextStart = i;
                startPos = glyphPositions[i];
                this.textOffset = startPos - start;
                break;
            }
        }
        this.visibleTextEnd = Math.min(this.displayText.length(), this.cursor + 1);
        while (this.visibleTextEnd <= this.displayText.length() && !(glyphPositions[this.visibleTextEnd] - startPos > visibleWidth)) {
            this.visibleTextEnd++;
        }
        this.visibleTextEnd = Math.max(0, this.visibleTextEnd - 1);
        if (this.hasSelection) {
            int minIndex = Math.min(this.cursor, this.selectionStart);
            int maxIndex = Math.max(this.cursor, this.selectionStart);
            float minX = Math.max(glyphPositions[minIndex], startPos);
            float maxX = Math.min(glyphPositions[maxIndex], glyphPositions[this.visibleTextEnd]);
            this.selectionX = minX;
            this.selectionWidth = (maxX - minX) - this.style.font.getData().cursorX;
        }
        if ((this.textHAlign & 8) == 0) {
            this.textOffset = visibleWidth - (glyphPositions[this.visibleTextEnd] - startPos);
            if ((this.textHAlign & 1) != 0) {
                this.textOffset = Math.round(this.textOffset * 0.5f);
            }
            if (this.hasSelection) {
                this.selectionX += this.textOffset;
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (batch instanceof StageBatch) {
            StageBatch stageBatch = (StageBatch) batch;
            stageBatch.setDistanceFieldShader();
            drawTextField(batch, parentAlpha);
            stageBatch.setDefaultShader();
            return;
        }
        drawTextField(batch, parentAlpha);
    }

    private void drawTextField(Batch batch, float parentAlpha) {
        Color fontColor;
        Drawable background;
        Stage stage = getStage();
        boolean focused = stage != null && stage.getKeyboardFocus() == this;
        if (!focused) {
            this.keyRepeatTask.cancel();
        }
        BitmapFont font = this.style.font;
        float oldScaleX = font.getScaleX();
        float oldScaleY = font.getScaleY();
        if (this.fontScale != 1.0f) {
            font.getData().setScale(this.fontScale, this.fontScale);
        }
        if (!this.disabled || this.style.disabledFontColor == null) {
            fontColor = (!focused || this.style.focusedFontColor == null) ? this.style.fontColor : this.style.focusedFontColor;
        } else {
            fontColor = this.style.disabledFontColor;
        }
        Drawable selection = this.style.selection;
        Drawable cursorPatch = this.style.cursor;
        if (!this.disabled || this.style.disabledBackground == null) {
            background = (!focused || this.style.focusedBackground == null) ? this.style.background : this.style.focusedBackground;
        } else {
            background = this.style.disabledBackground;
        }
        Color color = getColor();
        float x = getX();
        float y = getY();
        float width = getWidth();
        float height = getHeight();
        batch.setColor(color.r, color.g, color.b, color.a * parentAlpha);
        float bgLeftWidth = 0.0f;
        float bgRightWidth = 0.0f;
        if (background != null) {
            background.draw(batch, x, y, width, height);
            bgLeftWidth = background.getLeftWidth();
            bgRightWidth = background.getRightWidth();
        }
        float textY = getTextY(font, background);
        try {
            calculateOffsets();
            if (focused && this.hasSelection && selection != null) {
                drawSelection(selection, batch, font, x + bgLeftWidth, y + textY);
            }
            float yOffset = font.isFlipped() ? -this.textHeight : 0.0f;
            if (this.displayText.length() == 0) {
                if (!focused && this.messageText != null) {
                    if (this.style.messageFontColor != null) {
                        font.setColor(this.style.messageFontColor.r, this.style.messageFontColor.g, this.style.messageFontColor.b, this.style.messageFontColor.a * color.a * parentAlpha);
                    } else {
                        font.setColor(0.7f, 0.7f, 0.7f, color.a * parentAlpha);
                    }
                    BitmapFont messageFont = this.style.messageFont != null ? this.style.messageFont : font;
                    messageFont.draw(batch, this.messageText, x + bgLeftWidth, y + textY + yOffset, 0, this.messageText.length(), (width - bgLeftWidth) - bgRightWidth, this.textHAlign, false, "...");
                }
            } else {
                font.setColor(fontColor.r, fontColor.g, fontColor.b, fontColor.a * color.a * parentAlpha);
                drawText(batch, font, x + bgLeftWidth, y + textY + yOffset);
            }
            if (focused && !this.disabled) {
                blink();
                if (this.cursorOn && cursorPatch != null) {
                    drawCursor(cursorPatch, batch, font, x + bgLeftWidth, y + textY);
                }
            }
            if (this.fontScale != 1.0f) {
                font.getData().setScale(oldScaleX, oldScaleY);
            }
        } catch (Exception e) {
            Exception ex = new Exception(this.text, e);
            Statistics.onError(ex);
        }
    }

    protected float getTextY(BitmapFont font, Drawable background) {
        float textY;
        float height = getHeight();
        float textY2 = (this.textHeight / 2.0f) + font.getDescent();
        if (background != null) {
            float bottom = background.getBottomHeight();
            textY = (((height - background.getTopHeight()) - bottom) / 2.0f) + textY2 + bottom;
        } else {
            textY = textY2 + (height / 2.0f);
        }
        return font.usesIntegerPositions() ? (int) textY : textY;
    }

    protected void drawSelection(Drawable selection, Batch batch, BitmapFont font, float x, float y) {
        selection.draw(batch, this.selectionX + x + this.renderOffset + this.fontOffset, (y - this.textHeight) - font.getDescent(), this.selectionWidth, this.textHeight);
    }

    protected void drawText(Batch batch, BitmapFont font, float x, float y) {
        font.draw(batch, this.displayText, x + this.textOffset, y, this.visibleTextStart, this.visibleTextEnd, 0.0f, 8, false);
    }

    protected void drawCursor(Drawable cursorPatch, Batch batch, BitmapFont font, float x, float y) {
        cursorPatch.draw(batch, (((this.textOffset + x) + this.glyphPositions.get(this.cursor)) - this.glyphPositions.get(this.visibleTextStart)) + this.fontOffset + font.getData().cursorX, (y - this.textHeight) - font.getDescent(), cursorPatch.getMinWidth(), this.textHeight);
    }

    void updateDisplayText() {
        BitmapFont font = this.style.font;
        float oldScaleX = font.getScaleX();
        float oldScaleY = font.getScaleY();
        if (this.fontScale != 1.0f) {
            font.getData().setScale(this.fontScale, this.fontScale);
        }
        BitmapFont.BitmapFontData data = font.getData();
        String text = this.text;
        int textLength = text.length();
        StringBuilder buffer = new StringBuilder();
        for (int i = 0; i < textLength; i++) {
            char c = text.charAt(i);
            if (!data.hasGlyph(c)) {
                c = StringUtil.SPACE;
            }
            buffer.append(c);
        }
        String newDisplayText = buffer.toString();
        if (this.passwordMode && data.hasGlyph(this.passwordCharacter)) {
            if (this.passwordBuffer == null) {
                this.passwordBuffer = new StringBuilder(newDisplayText.length());
            }
            if (this.passwordBuffer.length() > textLength) {
                this.passwordBuffer.setLength(textLength);
            } else {
                for (int i2 = this.passwordBuffer.length(); i2 < textLength; i2++) {
                    this.passwordBuffer.append(this.passwordCharacter);
                }
            }
            this.displayText = this.passwordBuffer;
        } else {
            this.displayText = newDisplayText;
        }
        this.layout.setText(font, this.displayText);
        this.glyphPositions.clear();
        float x = 0.0f;
        if (this.layout.runs.size > 0) {
            GlyphLayout.GlyphRun run = this.layout.runs.first();
            FloatArray xAdvances = run.xAdvances;
            this.fontOffset = xAdvances.first();
            int n = xAdvances.size;
            for (int i3 = 1; i3 < n; i3++) {
                this.glyphPositions.add(x);
                x += xAdvances.get(i3);
            }
        } else {
            this.fontOffset = 0.0f;
        }
        this.glyphPositions.add(x);
        if (this.selectionStart > newDisplayText.length()) {
            this.selectionStart = textLength;
        }
        if (this.fontScale != 1.0f) {
            font.getData().setScale(oldScaleX, oldScaleY);
        }
    }

    private void blink() {
        if (!Gdx.graphics.isContinuousRendering()) {
            this.cursorOn = true;
            return;
        }
        long time = TimeUtils.nanoTime();
        if ((time - this.lastBlink) / 1.0E9f > this.blinkTime) {
            this.cursorOn = this.cursorOn ? false : true;
            this.lastBlink = time;
        }
    }

    public void copy() {
        if (this.hasSelection && !this.passwordMode) {
            this.clipboard.setContents(this.text.substring(Math.min(this.cursor, this.selectionStart), Math.max(this.cursor, this.selectionStart)));
        }
    }

    public void cut() {
        cut(this.programmaticChangeEvents);
    }

    void cut(boolean fireChangeEvent) {
        if (this.hasSelection && !this.passwordMode) {
            copy();
            this.cursor = delete(fireChangeEvent);
            updateDisplayText();
        }
    }

    void paste(String content, boolean fireChangeEvent) {
        if (content != null) {
            StringBuilder buffer = new StringBuilder();
            int textLength = this.text.length();
            if (this.hasSelection) {
                textLength -= Math.abs(this.cursor - this.selectionStart);
            }
            BitmapFont.BitmapFontData data = this.style.font.getData();
            int n = content.length();
            for (int i = 0; i < n && withinMaxLength(buffer.length() + textLength); i++) {
                char c = content.charAt(i);
                if ((this.writeEnters && (c == '\n' || c == '\r')) || ((!this.onlyFontChars || data.hasGlyph(c)) && (this.filter == null || this.filter.acceptChar(this, c)))) {
                    buffer.append(c);
                }
            }
            String content2 = buffer.toString();
            if (this.hasSelection) {
                this.cursor = delete(fireChangeEvent);
            }
            if (fireChangeEvent) {
                changeText(this.text, insert(this.cursor, content2, this.text));
            } else {
                this.text = insert(this.cursor, content2, this.text);
            }
            updateDisplayText();
            this.cursor += content2.length();
        }
    }

    String insert(int position, CharSequence text, String to) {
        return to.length() == 0 ? text.toString() : to.substring(0, position) + ((Object) text) + to.substring(position, to.length());
    }

    int delete(boolean fireChangeEvent) {
        int from = this.selectionStart;
        int to = this.cursor;
        int minIndex = Math.min(from, to);
        int maxIndex = Math.max(from, to);
        String newText = (minIndex > 0 ? this.text.substring(0, minIndex) : "") + (maxIndex < this.text.length() ? this.text.substring(maxIndex, this.text.length()) : "");
        if (fireChangeEvent) {
            changeText(this.text, newText);
        } else {
            this.text = newText;
        }
        clearSelection();
        return minIndex;
    }

    public void next(boolean up) {
        Stage stage = getStage();
        if (stage != null) {
            getParent().localToStageCoordinates(tmp1.set(getX(), getY()));
            AdaptiveTextField textField = findNextTextField(stage.getActors(), null, tmp2, tmp1, up);
            if (textField == null) {
                if (up) {
                    tmp1.set(Float.MIN_VALUE, Float.MIN_VALUE);
                } else {
                    tmp1.set(Float.MAX_VALUE, Float.MAX_VALUE);
                }
                textField = findNextTextField(getStage().getActors(), null, tmp2, tmp1, up);
            }
            if (textField != null) {
                stage.setKeyboardFocus(textField);
            } else {
                Gdx.input.setOnscreenKeyboardVisible(false);
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:32:0x0073  */
    private AdaptiveTextField findNextTextField(Array<Actor> actors, AdaptiveTextField best, Vector2 bestCoords, Vector2 currentCoords, boolean up) {
        int n = actors.size;
        for (int i = 0; i < n; i++) {
            Actor actor = actors.get(i);
            if (actor != this) {
                if (actor instanceof AdaptiveTextField) {
                    AdaptiveTextField textField = (AdaptiveTextField) actor;
                    if (!textField.isDisabled() && textField.focusTraversal) {
                        Vector2 actorCoords = actor.getParent().localToStageCoordinates(tmp3.set(actor.getX(), actor.getY()));
                        if ((actorCoords.y < currentCoords.y || (actorCoords.y == currentCoords.y && actorCoords.x > currentCoords.x)) ^ up) {
                            if (best == null) {
                                best = (AdaptiveTextField) actor;
                                bestCoords.set(actorCoords);
                            } else if ((actorCoords.y > bestCoords.y || (actorCoords.y == bestCoords.y && actorCoords.x < bestCoords.x)) ^ up) {
                                best = (AdaptiveTextField) actor;
                                bestCoords.set(actorCoords);
                            }
                        }
                    }
                } else if (actor instanceof Group) {
                    best = findNextTextField(((Group) actor).getChildren(), best, bestCoords, currentCoords, up);
                }
            }
        }
        return best;
    }

    public InputListener getDefaultInputListener() {
        return this.inputListener;
    }

    public void setTextFieldListener(TextFieldListener listener) {
        this.listener = listener;
    }

    public void setTextFieldFilter(TextFieldFilter filter) {
        this.filter = filter;
    }

    public TextFieldFilter getTextFieldFilter() {
        return this.filter;
    }

    public void setFocusTraversal(boolean focusTraversal) {
        this.focusTraversal = focusTraversal;
    }

    public String getMessageText() {
        return this.messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public void appendText(String str) {
        if (str == null) {
            str = "";
        }
        clearSelection();
        this.cursor = this.text.length();
        paste(str, this.programmaticChangeEvents);
    }

    public void setText(String str) {
        if (str == null) {
            str = "";
        }
        if (!str.equals(this.text)) {
            clearSelection();
            String oldText = this.text;
            this.text = "";
            paste(str, false);
            if (this.programmaticChangeEvents) {
                changeText(oldText, this.text);
            }
            this.cursor = 0;
        }
    }

    public String getText() {
        return this.text;
    }

    boolean changeText(String oldText, String newText) {
        if (newText.equals(oldText)) {
            return false;
        }
        this.text = newText;
        ChangeListener.ChangeEvent changeEvent = (ChangeListener.ChangeEvent) Pools.obtain(ChangeListener.ChangeEvent.class);
        boolean cancelled = fire(changeEvent);
        if (!cancelled) {
            oldText = newText;
        }
        this.text = oldText;
        Pools.free(changeEvent);
        return !cancelled;
    }

    public void setProgrammaticChangeEvents(boolean programmaticChangeEvents) {
        this.programmaticChangeEvents = programmaticChangeEvents;
    }

    public int getSelectionStart() {
        return this.selectionStart;
    }

    public String getSelection() {
        return this.hasSelection ? this.text.substring(Math.min(this.selectionStart, this.cursor), Math.max(this.selectionStart, this.cursor)) : "";
    }

    public void setSelection(int selectionStart, int selectionEnd) {
        if (selectionStart < 0) {
            throw new IllegalArgumentException("selectionStart must be >= 0");
        }
        if (selectionEnd < 0) {
            throw new IllegalArgumentException("selectionEnd must be >= 0");
        }
        int selectionStart2 = Math.min(this.text.length(), selectionStart);
        int selectionEnd2 = Math.min(this.text.length(), selectionEnd);
        if (selectionEnd2 == selectionStart2) {
            clearSelection();
            return;
        }
        if (selectionEnd2 < selectionStart2) {
            selectionEnd2 = selectionStart2;
            selectionStart2 = selectionEnd2;
        }
        this.hasSelection = true;
        this.selectionStart = selectionStart2;
        this.cursor = selectionEnd2;
    }

    public void selectAll() {
        setSelection(0, this.text.length());
    }

    public void clearSelection() {
        this.hasSelection = false;
    }

    public void setCursorPosition(int cursorPosition) {
        if (cursorPosition < 0) {
            throw new IllegalArgumentException("cursorPosition must be >= 0");
        }
        clearSelection();
        this.cursor = Math.min(cursorPosition, this.text.length());
    }

    public int getCursorPosition() {
        return this.cursor;
    }

    public OnscreenKeyboard getOnscreenKeyboard() {
        return this.keyboard;
    }

    public void setOnscreenKeyboard(OnscreenKeyboard keyboard) {
        this.keyboard = keyboard;
    }

    public void setClipboard(Clipboard clipboard) {
        this.clipboard = clipboard;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 150.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        float prefHeight = this.textHeight;
        if (this.style.background != null) {
            return Math.max(this.style.background.getBottomHeight() + prefHeight + this.style.background.getTopHeight(), this.style.background.getMinHeight());
        }
        return prefHeight;
    }

    public void setAlignment(int alignment) {
        this.textHAlign = alignment;
    }

    public void setPasswordMode(boolean passwordMode) {
        this.passwordMode = passwordMode;
        updateDisplayText();
    }

    public boolean isPasswordMode() {
        return this.passwordMode;
    }

    public void setPasswordCharacter(char passwordCharacter) {
        this.passwordCharacter = passwordCharacter;
        if (this.passwordMode) {
            updateDisplayText();
        }
    }

    public void setBlinkTime(float blinkTime) {
        this.blinkTime = blinkTime;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public boolean isDisabled() {
        return this.disabled;
    }

    protected void moveCursor(boolean forward, boolean jump) {
        int limit = forward ? this.text.length() : 0;
        int charOffset = forward ? 0 : -1;
        do {
            if (forward) {
                int i = this.cursor + 1;
                this.cursor = i;
                if (i >= limit) {
                    return;
                }
            } else {
                int i2 = this.cursor - 1;
                this.cursor = i2;
                if (i2 <= limit) {
                    return;
                }
            }
            if (!jump) {
                return;
            }
        } while (continueCursor(this.cursor, charOffset));
    }

    protected boolean continueCursor(int index, int offset) {
        char c = this.text.charAt(index + offset);
        return isWordCharacter(c);
    }

    public void setFontSize(float fontSize) {
        this.fontSize = fontSize;
        computeFontScale();
    }

    private void computeFontScale() {
        BitmapFont.BitmapFontData data = getStyle().font.getData();
        float lineHeight = (data.lineHeight - data.padBottom) - data.padTop;
        this.fontScale = (this.fontSize * 1.0f) / lineHeight;
    }

    class KeyRepeatTask extends Timer.Task {
        int keycode;

        KeyRepeatTask() {
        }

        @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
        public void run() {
            AdaptiveTextField.this.inputListener.keyDown(null, this.keycode);
        }
    }

    public interface TextFieldFilter {
        boolean acceptChar(AdaptiveTextField adaptiveTextField, char c);

        public static class DigitsOnlyFilter implements TextFieldFilter {
            @Override // mobi.sr.game.ui.base.AdaptiveTextField.TextFieldFilter
            public boolean acceptChar(AdaptiveTextField textField, char c) {
                return Character.isDigit(c);
            }
        }
    }

    public static class DefaultOnscreenKeyboard implements OnscreenKeyboard {
        @Override // mobi.sr.game.ui.base.AdaptiveTextField.OnscreenKeyboard
        public void show(boolean visible) {
            Gdx.input.setOnscreenKeyboardVisible(visible);
        }
    }

    public class TextFieldClickListener extends ClickListener {
        public TextFieldClickListener() {
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
        public void clicked(InputEvent event, float x, float y) {
            int count = getTapCount() % 4;
            if (count == 0) {
                AdaptiveTextField.this.clearSelection();
            }
            if (count == 2) {
                int[] array = AdaptiveTextField.this.wordUnderCursor(x);
                AdaptiveTextField.this.setSelection(array[0], array[1]);
            }
            if (count == 3) {
                AdaptiveTextField.this.selectAll();
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener, com.badlogic.gdx.scenes.scene2d.InputListener
        public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
            if (!super.touchDown(event, x, y, pointer, button)) {
                return false;
            }
            if (pointer == 0 && button != 0) {
                return false;
            }
            if (AdaptiveTextField.this.disabled) {
                return true;
            }
            setCursorPosition(x, y);
            AdaptiveTextField.this.selectionStart = AdaptiveTextField.this.cursor;
            Stage stage = AdaptiveTextField.this.getStage();
            if (stage != null) {
                stage.setKeyboardFocus(AdaptiveTextField.this);
            }
            AdaptiveTextField.this.keyboard.show(true);
            AdaptiveTextField.this.hasSelection = true;
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener, com.badlogic.gdx.scenes.scene2d.InputListener
        public void touchDragged(InputEvent event, float x, float y, int pointer) {
            super.touchDragged(event, x, y, pointer);
            setCursorPosition(x, y);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener, com.badlogic.gdx.scenes.scene2d.InputListener
        public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
            if (AdaptiveTextField.this.selectionStart == AdaptiveTextField.this.cursor) {
                AdaptiveTextField.this.hasSelection = false;
            }
            super.touchUp(event, x, y, pointer, button);
        }

        protected void setCursorPosition(float x, float y) {
            AdaptiveTextField.this.lastBlink = 0L;
            AdaptiveTextField.this.cursorOn = false;
            AdaptiveTextField.this.cursor = AdaptiveTextField.this.letterUnderCursor(x);
        }

        protected void goHome(boolean jump) {
            AdaptiveTextField.this.cursor = 0;
        }

        protected void goEnd(boolean jump) {
            AdaptiveTextField.this.cursor = AdaptiveTextField.this.text.length();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.InputListener
        public boolean keyDown(InputEvent event, int keycode) {
            if (AdaptiveTextField.this.disabled) {
                return false;
            }
            AdaptiveTextField.this.lastBlink = 0L;
            AdaptiveTextField.this.cursorOn = false;
            Stage stage = AdaptiveTextField.this.getStage();
            if (stage == null || stage.getKeyboardFocus() != AdaptiveTextField.this) {
                return false;
            }
            boolean repeat = false;
            boolean ctrl = UIUtils.ctrl();
            boolean jump = ctrl && !AdaptiveTextField.this.passwordMode;
            if (ctrl) {
                if (keycode == 50) {
                    AdaptiveTextField.this.paste(AdaptiveTextField.this.clipboard.getContents(), true);
                    repeat = true;
                }
                if (keycode == 31 || keycode == 133) {
                    AdaptiveTextField.this.copy();
                    return true;
                }
                if (keycode == 52) {
                    AdaptiveTextField.this.cut(true);
                    return true;
                }
                if (keycode == 29) {
                    AdaptiveTextField.this.selectAll();
                    return true;
                }
            }
            if (UIUtils.shift()) {
                if (keycode == 133) {
                    AdaptiveTextField.this.paste(AdaptiveTextField.this.clipboard.getContents(), true);
                }
                if (keycode == 112) {
                    AdaptiveTextField.this.cut(true);
                }
                int temp = AdaptiveTextField.this.cursor;
                if (keycode == 21) {
                    AdaptiveTextField.this.moveCursor(false, jump);
                    repeat = true;
                } else if (keycode == 22) {
                    AdaptiveTextField.this.moveCursor(true, jump);
                    repeat = true;
                } else if (keycode == 3) {
                    goHome(jump);
                } else if (keycode == 132) {
                    goEnd(jump);
                }
                if (!AdaptiveTextField.this.hasSelection) {
                    AdaptiveTextField.this.selectionStart = temp;
                    AdaptiveTextField.this.hasSelection = true;
                }
            } else {
                if (keycode == 21) {
                    AdaptiveTextField.this.moveCursor(false, jump);
                    AdaptiveTextField.this.clearSelection();
                    repeat = true;
                }
                if (keycode == 22) {
                    AdaptiveTextField.this.moveCursor(true, jump);
                    AdaptiveTextField.this.clearSelection();
                    repeat = true;
                }
                if (keycode == 3) {
                    goHome(jump);
                    AdaptiveTextField.this.clearSelection();
                }
                if (keycode == 132) {
                    goEnd(jump);
                    AdaptiveTextField.this.clearSelection();
                }
            }
            AdaptiveTextField.this.cursor = MathUtils.clamp(AdaptiveTextField.this.cursor, 0, AdaptiveTextField.this.text.length());
            if (repeat) {
                scheduleKeyRepeatTask(keycode);
            }
            return true;
        }

        protected void scheduleKeyRepeatTask(int keycode) {
            if (!AdaptiveTextField.this.keyRepeatTask.isScheduled() || AdaptiveTextField.this.keyRepeatTask.keycode != keycode) {
                AdaptiveTextField.this.keyRepeatTask.keycode = keycode;
                AdaptiveTextField.this.keyRepeatTask.cancel();
                Timer.schedule(AdaptiveTextField.this.keyRepeatTask, AdaptiveTextField.keyRepeatInitialTime, AdaptiveTextField.keyRepeatTime);
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.InputListener
        public boolean keyUp(InputEvent event, int keycode) {
            if (AdaptiveTextField.this.disabled) {
                return false;
            }
            AdaptiveTextField.this.keyRepeatTask.cancel();
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.InputListener
        public boolean keyTyped(InputEvent event, char character) {
            boolean add;
            if (AdaptiveTextField.this.disabled) {
                return false;
            }
            switch (character) {
                case '\b':
                case '\t':
                case '\n':
                case '\r':
                    break;
                case 11:
                case '\f':
                default:
                    if (character < ' ') {
                        return false;
                    }
                    break;
            }
            Stage stage = AdaptiveTextField.this.getStage();
            if (stage == null || stage.getKeyboardFocus() != AdaptiveTextField.this) {
                return false;
            }
            if (UIUtils.isMac && Gdx.input.isKeyPressed(63)) {
                return true;
            }
            if ((character == '\t' || character == '\n') && AdaptiveTextField.this.focusTraversal) {
                AdaptiveTextField.this.next(UIUtils.shift());
            } else {
                boolean delete = character == 127;
                boolean backspace = character == '\b';
                boolean enter = character == '\r' || character == '\n';
                if (enter) {
                    add = AdaptiveTextField.this.writeEnters;
                } else {
                    add = !AdaptiveTextField.this.onlyFontChars || AdaptiveTextField.this.style.font.getData().hasGlyph(character);
                }
                boolean remove = backspace || delete;
                if (add || remove) {
                    String oldText = AdaptiveTextField.this.text;
                    int oldCursor = AdaptiveTextField.this.cursor;
                    if (AdaptiveTextField.this.hasSelection) {
                        AdaptiveTextField.this.cursor = AdaptiveTextField.this.delete(false);
                    } else {
                        if (backspace && AdaptiveTextField.this.cursor > 0) {
                            AdaptiveTextField adaptiveTextField = AdaptiveTextField.this;
                            StringBuilder sbAppend = new StringBuilder().append(AdaptiveTextField.this.text.substring(0, AdaptiveTextField.this.cursor - 1));
                            String str = AdaptiveTextField.this.text;
                            AdaptiveTextField adaptiveTextField2 = AdaptiveTextField.this;
                            int i = adaptiveTextField2.cursor;
                            adaptiveTextField2.cursor = i - 1;
                            adaptiveTextField.text = sbAppend.append(str.substring(i)).toString();
                            AdaptiveTextField.this.renderOffset = 0.0f;
                        }
                        if (delete && AdaptiveTextField.this.cursor < AdaptiveTextField.this.text.length()) {
                            AdaptiveTextField.this.text = AdaptiveTextField.this.text.substring(0, AdaptiveTextField.this.cursor) + AdaptiveTextField.this.text.substring(AdaptiveTextField.this.cursor + 1);
                        }
                    }
                    if (add && !remove) {
                        if ((!enter && AdaptiveTextField.this.filter != null && !AdaptiveTextField.this.filter.acceptChar(AdaptiveTextField.this, character)) || !AdaptiveTextField.this.withinMaxLength(AdaptiveTextField.this.text.length())) {
                            return true;
                        }
                        String insertion = enter ? StringUtils.LF : String.valueOf(character);
                        AdaptiveTextField adaptiveTextField3 = AdaptiveTextField.this;
                        AdaptiveTextField adaptiveTextField4 = AdaptiveTextField.this;
                        AdaptiveTextField adaptiveTextField5 = AdaptiveTextField.this;
                        int i2 = adaptiveTextField5.cursor;
                        adaptiveTextField5.cursor = i2 + 1;
                        adaptiveTextField3.text = adaptiveTextField4.insert(i2, insertion, AdaptiveTextField.this.text);
                    }
                    if (!AdaptiveTextField.this.changeText(oldText, AdaptiveTextField.this.text)) {
                        AdaptiveTextField.this.cursor = oldCursor;
                    }
                    AdaptiveTextField.this.updateDisplayText();
                }
            }
            if (AdaptiveTextField.this.listener != null) {
                AdaptiveTextField.this.listener.keyTyped(AdaptiveTextField.this, character);
            }
            return true;
        }
    }

    public static class AdaptiveTextFieldStyle extends TextField.TextFieldStyle {
        public float fontSize;

        public AdaptiveTextFieldStyle() {
        }

        public AdaptiveTextFieldStyle(AdaptiveTextFieldStyle style) {
            super(style);
            this.fontSize = style.fontSize;
        }
    }
}

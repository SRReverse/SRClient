package mobi.sr.game.ui.help;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.utils.Array;
import com.facebook.appevents.AppEventsConstants;
import com.google.common.collect.Sets;
import java.util.Set;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class TutorialEditorView extends Window {
    public static final float BASE_PADDING = 14.0f;
    public static final String COUNT_TEMPLATE = "%s of %s";
    private static final float DEFAULT_CONTROL_SIZE = 52.0f;
    private static final float DIVIDER_WIDTH = 2.0f;
    public static final float EDITOR_WIDTH = 485.0f;
    private static final float LINE_SPACE = 10.0f;
    private static final float TITLE_FONT_SIZE = 28.0f;
    private static final float TOP_PADDING = 68.0f;
    private ControlTextButton addScreenButton;
    private ControlTextButton addStickerButton;
    private final Sprite arrow;
    private TutorialEditorControlListener controlListener;
    private DigitMaskInputListener digitMaskInputListener;
    private final TextureAtlas.AtlasRegion divTexture;
    private ButtonGroup<CheckBox> gravityButtons;
    private ControlTextButton helpButton;
    private final AdaptiveLabel.AdaptiveLabelStyle labelStyle;
    private ButtonGroup<CheckBox> nextGroup;
    private ControlButton nextScreenButton;
    private ControlButton nextStickerButton;
    private Table nextTable;
    private AdaptiveLabel nextTargetField;
    private TextField nextTitleField;
    private TextField nextXPosField;
    private TextField nextYPosField;
    private ControlButton previousScreenButton;
    private ControlButton previousStickerButton;
    private ControlTextButton removeScreenButton;
    private ControlTextButton removeStickerButton;
    private AdaptiveLabel screenLabel;
    private Table screenTable;
    private final AdaptiveLabel.AdaptiveLabelStyle sectionStyle;
    private TextButton selectTopicButton;
    private ButtonGroup<CheckBox> skipGroup;
    private Table skipTable;
    private TextField skipTitleField;
    private ButtonGroup<CheckBox> skipVisibleGroup;
    private TextField skipXPosField;
    private TextField skipYPosField;
    private AdaptiveLabel stickerLabel;
    private Table stickerTable;
    private TextField stickerXPosField;
    private TextField stickerYPosField;
    private AdaptiveLabel targetField;
    private SelectBox<TutorialConfig.TargetShape> targetShapesBox;
    private TextField topicField;
    private SelectBox<TutorialConfig.ActionType> typesBox;
    private TextField widthField;

    public TutorialEditorView(String title, Window.WindowStyle style) {
        super(title, style);
        this.digitMaskInputListener = new DigitMaskInputListener();
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        Skin skin = SRGame.getInstance().getSkin();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.arrow = atlasCommon.createSprite("hint_line_arrow_hr_blue");
        this.divTexture = atlasCommon.findRegion("white_bg");
        this.helpButton = ControlTextButton.newInstance();
        getTitleTable().top();
        getTitleTable().add(this.helpButton).padTop(10.0f).right().top();
        pad(14.0f).padTop(TOP_PADDING).top().defaults().colspan(3);
        getTitleLabel().setFontScale(SRUtils.computeFontScale(style.titleFont, TITLE_FONT_SIZE));
        this.labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        this.labelStyle.font = fontTahoma;
        this.labelStyle.fontColor = Color.WHITE;
        this.labelStyle.fontSize = 22.0f;
        this.sectionStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        this.sectionStyle.font = fontTahoma;
        this.sectionStyle.fontColor = Color.YELLOW;
        this.sectionStyle.fontSize = 26.0f;
        this.screenTable = new Table();
        this.stickerTable = new Table();
        this.nextTable = new Table();
        this.skipTable = new Table();
        Image dividerScreen = new Image(this.divTexture);
        add(dividerScreen).growX().height(2.0f).top().padTop(2.0f).padBottom(2.0f).row();
        add(this.screenTable).growX().row();
        Image dividerSticker = new Image(this.divTexture);
        add(dividerSticker).growX().height(2.0f).top().padTop(2.0f).padBottom(2.0f).row();
        add(this.stickerTable).growX().row();
        Image dividerButtons = new Image(this.divTexture);
        add(dividerButtons).growX().height(2.0f).top().padTop(2.0f).padBottom(2.0f).row();
        add(this.skipTable).growX().top().colspan(1);
        add(new Image(this.divTexture)).growY().width(2.0f).padTop(14.0f).colspan(1);
        add(this.nextTable).growX().top().colspan(1).row();
        buildScreenSection();
        buildStickerSection(skin);
        buildSkipSection(skin);
        buildNextSection(skin);
    }

    public static TutorialEditorView newInstance(String title) {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        NinePatchDrawable bg = new NinePatchDrawable(atlasCommon.createPatch("popup_info_bg"));
        Window.WindowStyle style = new Window.WindowStyle();
        style.titleFont = fontTahoma;
        style.titleFontColor = Color.WHITE;
        style.background = bg;
        return new TutorialEditorView(title, style);
    }

    public void setControlListener(TutorialEditorControlListener controlListener) {
        this.controlListener = controlListener;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Window, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 485.0f;
    }

    public void setConfig(TutorialConfig config) {
        this.skipTitleField.setText(config.getSkipTitle());
        Vector2 pos = config.getSkipPosition();
        float x = pos != null ? pos.x : 0.0f;
        float y = pos != null ? pos.y : 0.0f;
        this.skipXPosField.setText(x + "");
        this.skipYPosField.setText(y + "");
        int idx = (pos == null || pos.equals(Vector2.Zero)) ? 0 : 1;
        ((CheckBox) this.skipGroup.getButtons().get(idx)).setChecked(true);
    }

    public void setScreen(TutorialConfig.TutorialScreenConfig screen, int idx, int count) {
        int group = 2;
        this.screenLabel.setText(String.format(COUNT_TEMPLATE, String.valueOf(idx + 1), String.valueOf(count)));
        boolean hasSticker = screen.getNextStickerIndex() != -1;
        boolean hasAction = !SRUtils.isEmpty(screen.getActionTarget());
        if (hasSticker || !hasAction) {
        }
        if (hasSticker) {
            group = 0;
        } else if (hasAction) {
            group = 1;
        }
        ((CheckBox) this.nextGroup.getButtons().get(group)).setChecked(true);
        this.nextTargetField.setText(screen.getActionTarget());
        this.typesBox.setSelected(screen.getActionType());
        Vector2 pos = screen.getNextPosition();
        if (pos == null) {
            pos = Vector2.Zero;
        }
        this.nextXPosField.setText(pos.x + "");
        this.nextYPosField.setText(pos.y + "");
        this.nextTitleField.setText(screen.getNextTitle());
        int visGroup = screen.isSkip() ? 0 : 1;
        ((CheckBox) this.skipVisibleGroup.getButtons().get(visGroup)).setChecked(true);
    }

    public void setSticker(TutorialConfig.TutorialStickerConfig sticker, int idx, int count) {
        this.stickerLabel.setText(String.format(COUNT_TEMPLATE, String.valueOf(idx + 1), String.valueOf(count)));
        this.topicField.setText(sticker.getTopic());
        this.widthField.setText(sticker.getWidth() + "");
        Vector2 pos = sticker.getPosition();
        if (pos == null) {
            pos = Vector2.Zero;
        }
        this.stickerXPosField.setText(pos.x + "");
        this.stickerYPosField.setText(pos.y + "");
        this.targetField.setText(sticker.getTarget());
        this.targetShapesBox.setSelected(sticker.getTargetShape());
        int group = sticker.getGravity().ordinal();
        ((CheckBox) this.gravityButtons.getButtons().get(group)).setChecked(true);
    }

    private void buildScreenSection() {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.previousScreenButton = new ControlButton(this.arrow);
        this.previousScreenButton.setOrigin(this.previousScreenButton.getWidth() / 2.0f, this.previousScreenButton.getHeight() / 2.0f);
        this.previousScreenButton.rotateBy(180.0f);
        this.previousScreenButton.addListener(new ScreenUpdateClickListener(TutorialEditorControlListener.ScreenUpdateAction.PREVIOUS_SCREEN));
        this.nextScreenButton = new ControlButton(this.arrow);
        this.nextScreenButton.addListener(new ScreenUpdateClickListener(TutorialEditorControlListener.ScreenUpdateAction.NEXT_SCREEN));
        AdaptiveLabel.AdaptiveLabelStyle styleScreenLabel = new AdaptiveLabel.AdaptiveLabelStyle();
        styleScreenLabel.font = fontTahoma;
        styleScreenLabel.fontColor = Color.WHITE;
        styleScreenLabel.fontSize = 44.0f;
        this.screenLabel = AdaptiveLabel.newInstance(styleScreenLabel);
        this.screenLabel.setAlignment(1);
        this.screenLabel.setText(AppEventsConstants.EVENT_PARAM_VALUE_YES);
        this.removeScreenButton = ControlTextButton.newInstance("-", 38.0f);
        this.removeScreenButton.addListener(new ScreenUpdateClickListener(TutorialEditorControlListener.ScreenUpdateAction.REMOVE_SCREEN));
        this.addScreenButton = ControlTextButton.newInstance(SRKeymap.Keystroke.DIVIDER, 38.0f);
        this.addScreenButton.addListener(new ScreenUpdateClickListener(TutorialEditorControlListener.ScreenUpdateAction.ADD_SCREEN));
        SectionTitle screenTitle = new SectionTitle("Screen", this.sectionStyle);
        this.screenTable.padTop(4.0f).padBottom(14.0f);
        this.screenTable.add(screenTitle).center().padBottom(14.0f).colspan(5).row();
        this.screenTable.add(this.removeScreenButton).expandX().left();
        this.screenTable.add(this.previousScreenButton);
        this.screenTable.add(this.screenLabel).width(110.0f).center();
        this.screenTable.add(this.nextScreenButton);
        this.screenTable.add(this.addScreenButton).expandX().right();
    }

    private void buildStickerSection(Skin skin) {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.previousStickerButton = new ControlButton(this.arrow);
        this.previousStickerButton.setOrigin(20.8f, 20.8f);
        this.previousStickerButton.rotateBy(180.0f);
        this.previousStickerButton.addListener(new StickerUpdateClickListener(TutorialEditorControlListener.StickerUpdateAction.PREVIOUS_STICKER));
        this.nextStickerButton = new ControlButton(this.arrow);
        this.nextStickerButton.addListener(new StickerUpdateClickListener(TutorialEditorControlListener.StickerUpdateAction.NEXT_STICKER));
        AdaptiveLabel.AdaptiveLabelStyle styleScreenLabel = new AdaptiveLabel.AdaptiveLabelStyle();
        styleScreenLabel.font = fontTahoma;
        styleScreenLabel.fontColor = Color.WHITE;
        styleScreenLabel.fontSize = 26.0f;
        this.stickerLabel = AdaptiveLabel.newInstance(styleScreenLabel);
        this.stickerLabel.setAlignment(1);
        this.stickerLabel.setText(AppEventsConstants.EVENT_PARAM_VALUE_YES);
        this.removeStickerButton = ControlTextButton.newInstance("-", 22.0f);
        this.removeStickerButton.addListener(new StickerUpdateClickListener(TutorialEditorControlListener.StickerUpdateAction.REMOVE_STICKER));
        this.addStickerButton = ControlTextButton.newInstance(SRKeymap.Keystroke.DIVIDER, 22.0f);
        this.addStickerButton.addListener(new StickerUpdateClickListener(TutorialEditorControlListener.StickerUpdateAction.ADD_STICKER));
        Table navigationTable = new Table();
        navigationTable.defaults().size(41.6f, 41.6f);
        navigationTable.add(this.removeStickerButton).expandX().left();
        navigationTable.add(this.previousStickerButton);
        navigationTable.add(this.stickerLabel).width(70.0f).center();
        navigationTable.add(this.nextStickerButton);
        navigationTable.add(this.addStickerButton).expandX().right();
        AdaptiveLabel topicLabel = AdaptiveLabel.newInstance("Topic: ", this.labelStyle);
        this.topicField = new TextField("", skin);
        this.topicField.addListener(new StickerUpdateChangeListener(TutorialEditorControlListener.StickerUpdateAction.TOPIC) { // from class: mobi.sr.game.ui.help.TutorialEditorView.1
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                return TutorialEditorView.this.topicField.getText();
            }
        });
        this.selectTopicButton = new TextButton("...", skin);
        this.selectTopicButton.addListener(new StickerUpdateClickListener(TutorialEditorControlListener.StickerUpdateAction.TOPIC_EDITOR));
        Table topicTable = new Table();
        topicTable.add(this.topicField).growX();
        topicTable.add(this.selectTopicButton);
        AdaptiveLabel widthLabel = AdaptiveLabel.newInstance("Width: ", this.labelStyle);
        this.widthField = new TextField(AppEventsConstants.EVENT_PARAM_VALUE_NO, skin);
        this.widthField.addCaptureListener(this.digitMaskInputListener);
        this.widthField.addListener(new StickerUpdateChangeListener(TutorialEditorControlListener.StickerUpdateAction.WIDTH) { // from class: mobi.sr.game.ui.help.TutorialEditorView.2
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                try {
                    return Float.valueOf(TutorialEditorView.this.widthField.getText());
                } catch (NumberFormatException e) {
                    return Float.valueOf(0.0f);
                }
            }
        });
        AdaptiveLabel positionLabel = AdaptiveLabel.newInstance("Position: ", this.labelStyle);
        AdaptiveLabel xLabel = AdaptiveLabel.newInstance("X: ", this.labelStyle);
        AdaptiveLabel yLabel = AdaptiveLabel.newInstance("Y: ", this.labelStyle);
        this.stickerXPosField = new TextField(AppEventsConstants.EVENT_PARAM_VALUE_NO, skin);
        this.stickerYPosField = new TextField(AppEventsConstants.EVENT_PARAM_VALUE_NO, skin);
        this.stickerXPosField.addCaptureListener(this.digitMaskInputListener);
        this.stickerYPosField.addCaptureListener(this.digitMaskInputListener);
        this.stickerXPosField.addListener(new StickerUpdateChangeListener(TutorialEditorControlListener.StickerUpdateAction.POSITION_X) { // from class: mobi.sr.game.ui.help.TutorialEditorView.3
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                try {
                    return Float.valueOf(TutorialEditorView.this.stickerXPosField.getText());
                } catch (NumberFormatException e) {
                    return Float.valueOf(0.0f);
                }
            }
        });
        this.stickerYPosField.addListener(new StickerUpdateChangeListener(TutorialEditorControlListener.StickerUpdateAction.POSITION_Y) { // from class: mobi.sr.game.ui.help.TutorialEditorView.4
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                try {
                    return Float.valueOf(TutorialEditorView.this.stickerYPosField.getText());
                } catch (NumberFormatException e) {
                    return Float.valueOf(0.0f);
                }
            }
        });
        Table posTable = new Table().padLeft(14.0f);
        posTable.add(xLabel);
        posTable.add(this.stickerXPosField).minWidth(50.0f).growX();
        posTable.add(yLabel).padLeft(10.0f);
        posTable.add(this.stickerYPosField).minWidth(50.0f).growX();
        AdaptiveLabel targetLabel = AdaptiveLabel.newInstance("Target: ", this.labelStyle);
        this.targetField = AdaptiveLabel.newInstance(this.labelStyle);
        AdaptiveLabel targetShapeLabel = AdaptiveLabel.newInstance("Target shape: ", this.labelStyle);
        this.targetShapesBox = new SelectBox<>(skin);
        this.targetShapesBox.setItems(TutorialConfig.TargetShape.values());
        this.targetShapesBox.setSelectedIndex(0);
        this.targetShapesBox.addListener(new StickerUpdateChangeListener(TutorialEditorControlListener.StickerUpdateAction.TARGET_SHAPE) { // from class: mobi.sr.game.ui.help.TutorialEditorView.5
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                return TutorialEditorView.this.targetShapesBox.getSelected();
            }
        });
        AdaptiveLabel gravityLabel = AdaptiveLabel.newInstance("Gravity: ", this.labelStyle);
        this.gravityButtons = new ButtonGroup<>();
        for (int i = 0; i < TutorialConfig.Gravity.values().length; i++) {
            final CheckBox box = new CheckBox(TutorialConfig.Gravity.values()[i].toString(), skin);
            box.addListener(new StickerUpdateClickListener(TutorialEditorControlListener.StickerUpdateAction.TARGET_GRAVITY) { // from class: mobi.sr.game.ui.help.TutorialEditorView.6
                @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateClickListener
                public Object provideValue() {
                    return TutorialConfig.Gravity.byName(box.getText().toString());
                }
            });
            this.gravityButtons.add(box);
        }
        this.gravityButtons.setChecked(TutorialConfig.Gravity.LEFT.toString());
        SectionTitle stickerTitle = new SectionTitle("Sticker", this.sectionStyle);
        this.stickerTable.padTop(4.0f).left().top().defaults().padBottom(10.0f);
        this.stickerTable.add(stickerTitle).colspan(2).center().padRight(20.0f).row();
        this.stickerTable.add(navigationTable).colspan(2).growX().row();
        this.stickerTable.add(topicLabel).right();
        this.stickerTable.add(topicTable).growX().row();
        this.stickerTable.add(widthLabel).right();
        this.stickerTable.add(this.widthField).growX().row();
        this.stickerTable.add(positionLabel).right();
        this.stickerTable.add(posTable).growX().row();
        this.stickerTable.add(targetLabel).right();
        this.stickerTable.add(this.targetField).growX().row();
        this.stickerTable.add(targetShapeLabel).right();
        this.stickerTable.add(this.targetShapesBox).growX().row();
        this.stickerTable.add(gravityLabel).right();
        Table buttonsTable = new Table();
        Array<T> buttons = this.gravityButtons.getButtons();
        for (int i2 = 0; i2 < buttons.size; i2++) {
            buttonsTable.add((Actor) buttons.get(i2)).expandX();
        }
        this.stickerTable.add(buttonsTable).growX().row();
    }

    private void buildSkipSection(Skin skin) {
        this.skipGroup = new ButtonGroup<>();
        this.skipGroup.setMinCheckCount(1);
        this.skipGroup.setMaxCheckCount(1);
        this.skipGroup.setUncheckLast(true);
        CheckBox attachToNextCheckbox = new CheckBox("Attach to Next", skin);
        attachToNextCheckbox.setChecked(true);
        attachToNextCheckbox.addListener(new ConfigUpdateClickListener(TutorialEditorControlListener.ConfigUpdateAction.SKIP_ATTACH));
        CheckBox positionCheckBox = new CheckBox("Position:", skin);
        positionCheckBox.addListener(new ConfigUpdateClickListener(TutorialEditorControlListener.ConfigUpdateAction.SKIP_POSITION));
        this.skipGroup.add(attachToNextCheckbox, positionCheckBox);
        AdaptiveLabel xLabel = AdaptiveLabel.newInstance("X: ", this.labelStyle);
        AdaptiveLabel yLabel = AdaptiveLabel.newInstance("Y: ", this.labelStyle);
        this.skipXPosField = new TextField(AppEventsConstants.EVENT_PARAM_VALUE_NO, skin);
        this.skipYPosField = new TextField(AppEventsConstants.EVENT_PARAM_VALUE_NO, skin);
        this.skipXPosField.addCaptureListener(this.digitMaskInputListener);
        this.skipYPosField.addCaptureListener(this.digitMaskInputListener);
        this.skipXPosField.addListener(new ConfigUpdateChangeListener(TutorialEditorControlListener.ConfigUpdateAction.POSITION_X) { // from class: mobi.sr.game.ui.help.TutorialEditorView.7
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                try {
                    return Float.valueOf(TutorialEditorView.this.skipXPosField.getText());
                } catch (NumberFormatException e) {
                    return Float.valueOf(0.0f);
                }
            }
        });
        this.skipYPosField.addListener(new ConfigUpdateChangeListener(TutorialEditorControlListener.ConfigUpdateAction.POSITION_Y) { // from class: mobi.sr.game.ui.help.TutorialEditorView.8
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                try {
                    return Float.valueOf(TutorialEditorView.this.skipYPosField.getText());
                } catch (NumberFormatException e) {
                    return Float.valueOf(0.0f);
                }
            }
        });
        Table posTable = new Table().padLeft(14.0f);
        posTable.add(xLabel);
        posTable.add(this.skipXPosField).minWidth(50.0f).growX();
        posTable.add(yLabel).padLeft(10.0f);
        posTable.add(this.skipYPosField).minWidth(50.0f).growX();
        Image divider = new Image(this.divTexture);
        AdaptiveLabel visibleLabel = AdaptiveLabel.newInstance("Visible: ", this.labelStyle);
        this.skipVisibleGroup = new ButtonGroup<>();
        CheckBox yesButton = new CheckBox("Yes", skin);
        yesButton.addListener(new ScreenUpdateClickListener(TutorialEditorControlListener.ScreenUpdateAction.SKIP_VISIBILITY) { // from class: mobi.sr.game.ui.help.TutorialEditorView.9
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateClickListener
            public Object provideValue() {
                return true;
            }
        });
        CheckBox noButton = new CheckBox("No", skin);
        noButton.addListener(new ScreenUpdateClickListener(TutorialEditorControlListener.ScreenUpdateAction.SKIP_VISIBILITY) { // from class: mobi.sr.game.ui.help.TutorialEditorView.10
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateClickListener
            public Object provideValue() {
                return false;
            }
        });
        this.skipVisibleGroup.add(yesButton, noButton);
        Table visibleTable = new Table();
        visibleTable.add(visibleLabel);
        visibleTable.add(yesButton).expandX();
        visibleTable.add(noButton).expandX();
        AdaptiveLabel titleLabel = AdaptiveLabel.newInstance("Title: ", this.labelStyle);
        this.skipTitleField = new TextField(TutorialConfig.DEFAULT_SKIP_TITLE_KEY, skin);
        this.skipTitleField.addListener(new ConfigUpdateChangeListener(TutorialEditorControlListener.ConfigUpdateAction.SKIP_TITLE) { // from class: mobi.sr.game.ui.help.TutorialEditorView.11
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                return TutorialEditorView.this.skipTitleField.getText();
            }
        });
        Table titleTable = new Table();
        titleTable.add(titleLabel);
        titleTable.add(this.skipTitleField).growX();
        SectionTitle skipTitle = new SectionTitle("Skip", this.sectionStyle);
        this.skipTable.pad(14.0f).padLeft(0.0f).left().top().defaults().left().padBottom(10.0f);
        this.skipTable.add(skipTitle).center().row();
        this.skipTable.add(attachToNextCheckbox).expandX().row();
        this.skipTable.add(positionCheckBox).row();
        this.skipTable.add(posTable).growX().row();
        this.skipTable.add(divider).height(2.0f).growX().row();
        this.skipTable.add(visibleTable).growX().row();
        this.skipTable.add(titleTable).growX().row();
    }

    private void buildNextSection(Skin skin) {
        this.nextGroup = new ButtonGroup<>();
        CheckBox attachButton = new CheckBox("Attach to sticker", skin);
        attachButton.setChecked(true);
        attachButton.addListener(new ScreenUpdateClickListener(TutorialEditorControlListener.ScreenUpdateAction.NEXT_ATTACH));
        CheckBox actionButton = new CheckBox("Action: ", skin);
        actionButton.addListener(new ScreenUpdateClickListener(TutorialEditorControlListener.ScreenUpdateAction.NEXT_ACTION));
        CheckBox positionButton = new CheckBox("Position: ", skin);
        positionButton.addListener(new ScreenUpdateClickListener(TutorialEditorControlListener.ScreenUpdateAction.NEXT_POSITION));
        this.nextGroup.add(attachButton, actionButton, positionButton);
        AdaptiveLabel typeLabel = AdaptiveLabel.newInstance("Type: ", this.labelStyle);
        AdaptiveLabel targetLabel = AdaptiveLabel.newInstance("Target: ", this.labelStyle);
        this.typesBox = new SelectBox<>(skin);
        this.typesBox.setItems(TutorialConfig.ActionType.values());
        this.typesBox.setSelectedIndex(0);
        this.typesBox.addListener(new ScreenUpdateChangeListener(TutorialEditorControlListener.ScreenUpdateAction.ACTION_TYPE) { // from class: mobi.sr.game.ui.help.TutorialEditorView.12
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                return TutorialEditorView.this.typesBox.getSelected();
            }
        });
        this.nextTargetField = AdaptiveLabel.newInstance(this.labelStyle);
        Table actionTable = new Table().padLeft(14.0f);
        actionTable.add(typeLabel).padBottom(10.0f);
        actionTable.add(this.typesBox).minWidth(50.0f).growX().padBottom(10.0f).row();
        actionTable.add(targetLabel);
        actionTable.add(this.nextTargetField).growX();
        AdaptiveLabel xLabel = AdaptiveLabel.newInstance("X: ", this.labelStyle);
        AdaptiveLabel yLabel = AdaptiveLabel.newInstance("Y: ", this.labelStyle);
        this.nextXPosField = new TextField(AppEventsConstants.EVENT_PARAM_VALUE_NO, skin);
        this.nextYPosField = new TextField(AppEventsConstants.EVENT_PARAM_VALUE_NO, skin);
        this.nextXPosField.addCaptureListener(this.digitMaskInputListener);
        this.nextYPosField.addCaptureListener(this.digitMaskInputListener);
        this.nextXPosField.addListener(new ScreenUpdateChangeListener(TutorialEditorControlListener.ScreenUpdateAction.POSITION_X) { // from class: mobi.sr.game.ui.help.TutorialEditorView.13
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                try {
                    return Float.valueOf(TutorialEditorView.this.nextXPosField.getText());
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
        });
        this.nextYPosField.addListener(new ScreenUpdateChangeListener(TutorialEditorControlListener.ScreenUpdateAction.POSITION_Y) { // from class: mobi.sr.game.ui.help.TutorialEditorView.14
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                try {
                    return Float.valueOf(TutorialEditorView.this.nextYPosField.getText());
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
        });
        Table posTable = new Table().padLeft(14.0f);
        posTable.add(xLabel);
        posTable.add(this.nextXPosField).minWidth(50.0f).growX();
        posTable.add(yLabel).padLeft(10.0f);
        posTable.add(this.nextYPosField).minWidth(50.0f).growX();
        Image divider = new Image(this.divTexture);
        AdaptiveLabel titleLabel = AdaptiveLabel.newInstance("Title: ", this.labelStyle);
        this.nextTitleField = new TextField(TutorialConfig.DEFAULT_NEXT_TITLE_KEY, skin);
        this.nextTitleField.addListener(new ScreenUpdateChangeListener(TutorialEditorControlListener.ScreenUpdateAction.NEXT_TITLE) { // from class: mobi.sr.game.ui.help.TutorialEditorView.15
            @Override // mobi.sr.game.ui.help.TutorialEditorView.UpdateChangeListener
            public Object provideValue() {
                return TutorialEditorView.this.nextTitleField.getText();
            }
        });
        Table titleTable = new Table();
        titleTable.add(titleLabel);
        titleTable.add(this.nextTitleField).growX();
        SectionTitle nextTitle = new SectionTitle("Next", this.sectionStyle);
        this.nextTable.pad(14.0f).padRight(0.0f).padBottom(0.0f).left().top().defaults().left().padBottom(10.0f);
        this.nextTable.add(nextTitle).center().row();
        this.nextTable.add(attachButton).expandX().row();
        this.nextTable.add(actionButton).row();
        this.nextTable.add(actionTable).growX().row();
        this.nextTable.add(positionButton).row();
        this.nextTable.add(posTable).growX().row();
        this.nextTable.add(divider).height(2.0f).growX().row();
        this.nextTable.add(titleTable).growX().row();
    }

    private class ScreenUpdateClickListener extends UpdateClickListener<TutorialEditorControlListener.ScreenUpdateAction> {
        public ScreenUpdateClickListener(TutorialEditorControlListener.ScreenUpdateAction action) {
            super(action);
        }
    }

    private class ScreenUpdateChangeListener extends UpdateChangeListener<TutorialEditorControlListener.ScreenUpdateAction> {
        public ScreenUpdateChangeListener(TutorialEditorControlListener.ScreenUpdateAction action) {
            super(action);
        }
    }

    private class ConfigUpdateClickListener extends UpdateClickListener<TutorialEditorControlListener.ConfigUpdateAction> {
        public ConfigUpdateClickListener(TutorialEditorControlListener.ConfigUpdateAction action) {
            super(action);
        }
    }

    private class ConfigUpdateChangeListener extends UpdateChangeListener<TutorialEditorControlListener.ConfigUpdateAction> {
        public ConfigUpdateChangeListener(TutorialEditorControlListener.ConfigUpdateAction action) {
            super(action);
        }
    }

    private class StickerUpdateClickListener extends UpdateClickListener<TutorialEditorControlListener.StickerUpdateAction> {
        public StickerUpdateClickListener(TutorialEditorControlListener.StickerUpdateAction action) {
            super(action);
        }
    }

    private class StickerUpdateChangeListener extends UpdateChangeListener<TutorialEditorControlListener.StickerUpdateAction> {
        public StickerUpdateChangeListener(TutorialEditorControlListener.StickerUpdateAction action) {
            super(action);
        }
    }

    private class UpdateClickListener<T extends Enum> extends ClickListener {
        private T action;

        public UpdateClickListener(T action) {
            this.action = action;
        }

        public Object provideValue() {
            return null;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
        public void clicked(InputEvent event, float x, float y) {
            if (TutorialEditorView.this.controlListener != null) {
                if (this.action instanceof TutorialEditorControlListener.ScreenUpdateAction) {
                    TutorialEditorView.this.controlListener.onScreenChanged((TutorialEditorControlListener.ScreenUpdateAction) this.action, provideValue());
                } else if (this.action instanceof TutorialEditorControlListener.ConfigUpdateAction) {
                    TutorialEditorView.this.controlListener.onConfigChanged((TutorialEditorControlListener.ConfigUpdateAction) this.action, provideValue());
                } else if (this.action instanceof TutorialEditorControlListener.StickerUpdateAction) {
                    TutorialEditorView.this.controlListener.onStickerChanges((TutorialEditorControlListener.StickerUpdateAction) this.action, provideValue());
                }
            }
        }
    }

    private class UpdateChangeListener<T extends Enum> extends ChangeListener {
        private T action;

        public UpdateChangeListener(T action) {
            this.action = action;
        }

        public Object provideValue() {
            return null;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
        public void changed(ChangeListener.ChangeEvent event, Actor actor) {
            if (TutorialEditorView.this.controlListener != null) {
                if (this.action instanceof TutorialEditorControlListener.ScreenUpdateAction) {
                    TutorialEditorView.this.controlListener.onScreenChanged((TutorialEditorControlListener.ScreenUpdateAction) this.action, provideValue());
                } else if (this.action instanceof TutorialEditorControlListener.ConfigUpdateAction) {
                    TutorialEditorView.this.controlListener.onConfigChanged((TutorialEditorControlListener.ConfigUpdateAction) this.action, provideValue());
                } else if (this.action instanceof TutorialEditorControlListener.StickerUpdateAction) {
                    TutorialEditorView.this.controlListener.onStickerChanges((TutorialEditorControlListener.StickerUpdateAction) this.action, provideValue());
                }
            }
        }
    }

    public static class DigitMaskInputListener extends InputListener {
        private static final String ALLOWED_CHARACTER = "0123456789.";
        private static final Set ALLOWED_KEYS = Sets.newHashSet(67, 67, 112, 21, 22, 19, 20);

        @Override // com.badlogic.gdx.scenes.scene2d.InputListener
        public boolean keyTyped(InputEvent event, char character) {
            if (ALLOWED_CHARACTER.contains(character + "") || ALLOWED_KEYS.contains(Integer.valueOf(event.getKeyCode()))) {
                return false;
            }
            event.stop();
            return true;
        }
    }

    public static class ControlButton extends Button {
        ControlButton(Sprite image) {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            Button.ButtonStyle style = new Button.ButtonStyle();
            style.up = new SpriteDrawable(image);
            style.pressedScale = 0.9f;
            setStyle(style);
            pack();
            setBackground(new NinePatchDrawable(atlasCommon.createPatch("console_bg")));
            background(new NinePatchDrawable(atlasCommon.createPatch("console_bg")));
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return TutorialEditorView.DEFAULT_CONTROL_SIZE;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return TutorialEditorView.DEFAULT_CONTROL_SIZE;
        }
    }

    public class SectionTitle extends AdaptiveLabel implements HelpTarget {
        public SectionTitle(CharSequence text, AdaptiveLabel.AdaptiveLabelStyle style) {
            super(text, style);
        }

        @Override // mobi.sr.game.ui.help.HelpTarget
        public HelpConfig getHelpConfig() {
            String topic = "tutorial_editor_" + getText().toString().toUpperCase();
            return HelpConfig.from(TutorialEditorView.this, topic);
        }
    }

    public static class ControlTextButton extends Button implements HelpTarget {
        private Label label;

        ControlTextButton(String text, float fontSize) {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            BitmapFont fontDejavu = SRGame.getInstance().getFontDejavu();
            Button.ButtonStyle style = new Button.ButtonStyle();
            style.up = new NinePatchDrawable(atlasCommon.createPatch("console_bg"));
            style.pressedScale = 0.9f;
            setStyle(style);
            AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
            styleLabel.font = fontDejavu;
            styleLabel.fontColor = Color.BLACK;
            styleLabel.fontSize = !(fontSize > 0.0f) ? 22.0f : fontSize;
            this.label = new AdaptiveLabel(text, styleLabel);
            add(this.label);
            pack();
            setOrigin(1);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return TutorialEditorView.DEFAULT_CONTROL_SIZE;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return TutorialEditorView.DEFAULT_CONTROL_SIZE;
        }

        @Override // mobi.sr.game.ui.help.HelpTarget
        public HelpConfig getHelpConfig() {
            if (!this.label.getText().toString().equals("?")) {
                return null;
            }
            SRKeymap keymap = SRKeymap.getInstance();
            return HelpConfig.from(this, Topics.TUTORIAL_EDITOR).formatText(keymap.getKeystroke(SRKeymap.ACTION_SHOW_TUTORIAL_EDITOR), keymap.getKeystroke(SRKeymap.ACTION_SWITCH_TUTORIAL_EDITOR_MODE), keymap.getKeystroke(SRKeymap.ACTION_SAVE_TUTORIAL), keymap.getKeystroke(SRKeymap.ACTION_LOAD_TUTORIAL), keymap.getKeystroke(SRKeymap.ACTION_REFRESH_TUTORIAL));
        }

        public static ControlTextButton newInstance() {
            return new ControlTextButton("?", 0.0f);
        }

        public static ControlTextButton newInstance(String text, float fontSize) {
            return new ControlTextButton(text, fontSize);
        }
    }
}

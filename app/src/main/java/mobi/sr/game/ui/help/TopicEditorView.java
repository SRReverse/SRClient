package mobi.sr.game.ui.help;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.List;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextArea;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class TopicEditorView extends Window {
    private static final float DEFAULT_EDITOR_WIDTH = 600.0f;
    private static final float TITLE_FONT_SIZE = 24.0f;
    private TextButton cancelButton;
    private TopicEditorControlListener controlListener;
    private AdaptiveLabel.AdaptiveLabelStyle labelStyle;
    private SelectBox<String> languageBox;
    private Array<String> languages;
    private Table leftTable;
    private SRScrollPane pane;
    private Table rightTable;
    private TextButton saveButton;
    private TextField topicNameField;
    private TextArea topicTextField;
    private TextField topicTitleField;
    private List<String> topicsList;
    private SRScrollPane topicsPane;

    public TopicEditorView(String title, Window.WindowStyle style) {
        super(title, style);
        this.languages = new Array<String>() { // from class: mobi.sr.game.ui.help.TopicEditorView.1
            {
                add("en");
                add("ru");
            }
        };
        Skin skin = SRGame.getInstance().getSkin();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        this.labelStyle.font = fontTahoma;
        this.labelStyle.fontColor = Color.WHITE;
        this.labelStyle.fontSize = 22.0f;
        getTitleLabel().setFontScale(SRUtils.computeFontScale(style.titleFont, 24.0f));
        padTop(getTitleLabel().getPrefHeight() + 8.0f);
        this.leftTable = new Table();
        this.rightTable = new Table();
        add(this.leftTable).grow();
        add(this.rightTable).padLeft(10.0f).growY().width(170.0f);
        buildLeftSection(skin);
        buildRightSection(skin);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Window, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return DEFAULT_EDITOR_WIDTH;
    }

    public void setControlListener(TopicEditorControlListener controlListener) {
        this.controlListener = controlListener;
    }

    public void setTopics(Array<String> topics) {
        this.topicsList.getSelection().setRequired(false);
        this.topicsList.getSelection().clear();
        this.topicsList.setItems(topics);
    }

    public void loadTopic(String topic, String title, String text) {
        String text2 = text.replace('\n', '\r');
        String title2 = title.replace('\n', '\r');
        this.topicNameField.setText(topic);
        this.topicTitleField.setText(title2);
        this.topicTextField.setText(text2);
    }

    private void buildLeftSection(Skin skin) {
        Table topicTable = new Table();
        topicTable.add(AdaptiveLabel.newInstance("Topic:", this.labelStyle)).growX();
        topicTable.add(AdaptiveLabel.newInstance("Language:", this.labelStyle)).padLeft(8.0f).padRight(8.0f).row();
        this.topicNameField = new TextField("", skin);
        this.topicNameField.addListener(new UpdateChangeListener(TopicEditorControlListener.UpdateAction.TOPIC) { // from class: mobi.sr.game.ui.help.TopicEditorView.2
            @Override // mobi.sr.game.ui.help.TopicEditorView.UpdateChangeListener
            public Object provideValue() {
                return TopicEditorView.this.topicNameField.getText();
            }
        });
        topicTable.add(this.topicNameField).growX();
        this.languageBox = new SelectBox<>(skin);
        topicTable.add(this.languageBox).width(100.0f).row();
        this.languageBox.setItems(this.languages);
        this.languageBox.setSelected(SRGame.getInstance().getLanguage());
        this.languageBox.addListener(new UpdateChangeListener(TopicEditorControlListener.UpdateAction.LANGUAGE) { // from class: mobi.sr.game.ui.help.TopicEditorView.3
            @Override // mobi.sr.game.ui.help.TopicEditorView.UpdateChangeListener
            public Object provideValue() {
                return TopicEditorView.this.languageBox.getSelected();
            }
        });
        this.leftTable.add(topicTable).growX().row();
        this.leftTable.add(AdaptiveLabel.newInstance("Title:", this.labelStyle)).growX().row();
        this.topicTitleField = new TextField("", skin);
        this.topicTitleField.addListener(new UpdateChangeListener(TopicEditorControlListener.UpdateAction.TITLE) { // from class: mobi.sr.game.ui.help.TopicEditorView.4
            @Override // mobi.sr.game.ui.help.TopicEditorView.UpdateChangeListener
            public Object provideValue() {
                return TopicEditorView.this.topicTitleField.getText().replace('\r', '\n');
            }
        });
        this.leftTable.add(this.topicTitleField).growX().row();
        this.leftTable.add(AdaptiveLabel.newInstance("Text:", this.labelStyle)).growX().row();
        this.topicTextField = new TextArea("", skin);
        this.topicTextField.addListener(new UpdateChangeListener(TopicEditorControlListener.UpdateAction.TEXT) { // from class: mobi.sr.game.ui.help.TopicEditorView.5
            @Override // mobi.sr.game.ui.help.TopicEditorView.UpdateChangeListener
            public Object provideValue() {
                return TopicEditorView.this.topicTextField.getText().replace('\r', '\n');
            }
        });
        this.topicTextField.setPrefRows(16.0f);
        this.pane = new SRScrollPane(this.topicTextField);
        this.pane.setFadeScrollBars(false);
        this.pane.setFlickScroll(false);
        this.leftTable.add(this.pane).growX().row();
        Table buttonsTable = new Table();
        this.saveButton = new TextButton(" Save ", skin);
        this.saveButton.addListener(new UpdateClickListener(TopicEditorControlListener.UpdateAction.SAVE));
        this.cancelButton = new TextButton(" Cancel ", skin);
        this.cancelButton.addListener(new UpdateClickListener(TopicEditorControlListener.UpdateAction.CANCEL));
        buttonsTable.center().left();
        buttonsTable.add(this.saveButton).pad(10.0f).center().left();
        buttonsTable.add(this.cancelButton).pad(10.0f).center().left();
        this.leftTable.add(buttonsTable).growX().row();
    }

    private void buildRightSection(Skin skin) {
        this.topicsList = new List<>(skin);
        this.topicsList.addListener(new UpdateChangeListener(TopicEditorControlListener.UpdateAction.SELECT_TOPIC) { // from class: mobi.sr.game.ui.help.TopicEditorView.6
            @Override // mobi.sr.game.ui.help.TopicEditorView.UpdateChangeListener
            public Object provideValue() {
                return TopicEditorView.this.topicsList.getSelected();
            }
        });
        this.topicsPane = new SRScrollPane(this.topicsList);
        this.topicsPane.setFlickScroll(true);
        this.topicsPane.setFadeScrollBars(true);
        this.rightTable.add(AdaptiveLabel.newInstance("Topics:", this.labelStyle)).top().left().growX().row();
        this.rightTable.add(this.topicsPane).growX().height(400.0f);
    }

    public static TopicEditorView newInstance() {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        NinePatchDrawable bg = new NinePatchDrawable(atlasCommon.createPatch("popup_info_bg"));
        Window.WindowStyle style = new Window.WindowStyle();
        style.titleFont = fontTahoma;
        style.titleFontColor = Color.WHITE;
        style.background = bg;
        return new TopicEditorView("Topic editor", style);
    }

    private class UpdateClickListener extends ClickListener {
        private TopicEditorControlListener.UpdateAction action;

        public UpdateClickListener(TopicEditorControlListener.UpdateAction action) {
            this.action = action;
        }

        public Object provideValue() {
            return null;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
        public void clicked(InputEvent event, float x, float y) {
            if (TopicEditorView.this.controlListener != null) {
                TopicEditorView.this.controlListener.onUpdate(this.action, provideValue());
            }
        }
    }

    private class UpdateChangeListener extends ChangeListener {
        private TopicEditorControlListener.UpdateAction action;

        public UpdateChangeListener(TopicEditorControlListener.UpdateAction action) {
            this.action = action;
        }

        public Object provideValue() {
            return null;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
        public void changed(ChangeListener.ChangeEvent event, Actor actor) {
            if (TopicEditorView.this.controlListener != null) {
                TopicEditorView.this.controlListener.onUpdate(this.action, provideValue());
            }
        }
    }
}

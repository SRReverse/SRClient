package mobi.sr.game.ui.help;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.utils.SRUtils;
import org.apache.commons.configuration2.PropertiesConfiguration;
import org.apache.commons.configuration2.builder.FileBasedConfigurationBuilder;
import org.apache.commons.configuration2.builder.fluent.Parameters;
import org.apache.commons.configuration2.convert.DefaultListDelimiterHandler;
import org.apache.commons.configuration2.convert.ValueTransformer;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.commons.lang3.text.translate.AggregateTranslator;
import org.apache.commons.lang3.text.translate.EntityArrays;
import org.apache.commons.lang3.text.translate.LookupTranslator;
import org.apache.commons.lang3.text.translate.UnicodeEscaper;

/* JADX INFO: loaded from: classes3.dex */
public class TopicEditor implements Disposable, TopicEditorControlListener {
    public static final String TOPIC_SEARCH_PATTERN = "HELP_(.*?)_TEXT";
    private ResultCallback callback;
    private PropertiesConfiguration properties;
    private SRStageBase stage;
    private String text;
    private String title;
    private String topic;
    private TopicEditorView view;
    public static final FileHandle TOPIC_DIR = Gdx.files.local(SRConfig.ASSET_EXT_DIR).child("i18n");
    private String language = SRGame.getInstance().getLanguage();

    public interface ResultCallback {
        void onResult(String str);
    }

    public TopicEditor() {
        this.properties = new PropertiesConfiguration();
        FileBasedConfigurationBuilder<PropertiesConfiguration> builder = new FileBasedConfigurationBuilder(PropertiesConfiguration.class).configure(new Parameters().properties().setEncoding("UTF-8").setListDelimiterHandler(new DefaultListDelimiterHandler(';') { // from class: mobi.sr.game.ui.help.TopicEditor.1
            @Override // org.apache.commons.configuration2.convert.AbstractListDelimiterHandler, org.apache.commons.configuration2.convert.ListDelimiterHandler
            public Object escape(Object value, ValueTransformer transformer) {
                ValueTransformer valueTransformer = new ValueTransformer() { // from class: mobi.sr.game.ui.help.TopicEditor.1.1
                    @Override // org.apache.commons.configuration2.convert.ValueTransformer
                    public Object transformValue(Object value2) {
                        return new AggregateTranslator(new LookupTranslator(new String[][]{new String[]{"\\", "\\\\"}}), new LookupTranslator(EntityArrays.JAVA_CTRL_CHARS_ESCAPE()), UnicodeEscaper.outsideOf(32, 11776)).translate(value2.toString());
                    }
                };
                return valueTransformer.transformValue(value);
            }
        }).setThrowExceptionOnMissing(false));
        try {
            this.properties = builder.getConfiguration();
        } catch (ConfigurationException e) {
            e.printStackTrace();
        }
    }

    public void start(SRStageBase stage, String topic, ResultCallback resultCallback) {
        this.stage = stage;
        this.callback = resultCallback;
        this.view = buildView();
        this.view.pack();
        this.view.setPosition((stage.getWidth() - this.view.getWidth()) / 2.0f, (stage.getHeight() - this.view.getHeight()) / 2.0f);
        this.view.setControlListener(this);
        stage.addActor(this.view);
        Array<String> topics = loadTopics();
        this.view.setTopics(topics);
        if (!SRUtils.isEmpty(topic)) {
            loadTopic(topic);
        }
    }

    public void end() {
        if (this.stage != null && this.view != null) {
            this.stage.getRoot().removeActor(this.view);
            this.view.setControlListener(null);
            this.stage = null;
            this.view = null;
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        end();
    }

    @Override // mobi.sr.game.ui.help.TopicEditorControlListener
    public void onUpdate(TopicEditorControlListener.UpdateAction action, Object value) {
        switch (action) {
            case SAVE:
                save();
                end();
                break;
            case CANCEL:
                end();
                break;
            case TOPIC:
                this.topic = (String) value;
                break;
            case SELECT_TOPIC:
                if (!SRUtils.isEmpty((String) value)) {
                    loadTopic((String) value);
                }
                break;
            case TITLE:
                this.title = (String) value;
                break;
            case TEXT:
                this.text = (String) value;
                break;
        }
    }

    public void save() {
        if (!SRUtils.isEmpty(this.topic) && !SRUtils.isEmpty(this.text)) {
            String titleKey = String.format(ResourceHelpDataProvider.TOPIC_TITLE_KEY, this.topic.toUpperCase());
            String textKey = String.format(ResourceHelpDataProvider.TOPIC_TEXT_KEY, this.topic.toUpperCase());
            this.properties.setProperty(titleKey, this.title);
            this.properties.setProperty(textKey, this.text);
            ResourceHelpDataProvider.updateCache(this.topic, this.title, this.text);
            saveToFile();
            sendResult();
        }
    }

    protected Array<String> loadTopics() {
        FileHandle target = TOPIC_DIR.child("help_" + this.language + ".properties");
        Array<String> topics = new Array<>();
        if (target.exists()) {
            Reader reader = target.reader();
            try {
                this.properties.read(reader);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (ConfigurationException e2) {
                e2.printStackTrace();
            }
        }
        Iterator<String> iterator = this.properties.getKeys();
        Pattern pattern = Pattern.compile(TOPIC_SEARCH_PATTERN);
        while (iterator.hasNext()) {
            String key = iterator.next();
            Matcher matcher = pattern.matcher(key);
            if (matcher.find()) {
                topics.add(matcher.group(1));
            }
        }
        return topics;
    }

    protected TopicEditorView buildView() {
        return TopicEditorView.newInstance();
    }

    private void loadTopic(String topic) {
        this.topic = topic;
        HelpManager.DataProvider dataProvider = this.stage.getHelpManager().getDataProvider();
        HelpData data = dataProvider.get(HelpConfig.from(this.view, this.topic));
        if (data != null) {
            this.title = data.getTitle();
            this.text = data.getText();
            this.view.loadTopic(this.topic, this.title, this.text);
        }
    }

    /* JADX WARN: Code duplicated, block: B:11:0x0036 A[ExcHandler: IOException -> 0x0036] */
    private void saveToFile() {
        FileHandle target = TOPIC_DIR.child("help_" + this.language + ".properties");
        Writer writer = target.writer(false);
        try {
            this.properties.write(writer);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ConfigurationException e2) {
        } finally {
            try {
                writer.close();
            } catch (IOException e3) {
            }
        }
    }

    private void sendResult() {
        if (this.callback != null) {
            this.callback.onResult(this.topic);
        }
    }
}

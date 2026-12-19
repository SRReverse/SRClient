package mobi.sr.game.ui.help;

import com.badlogic.gdx.utils.ObjectMap;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class ResourceHelpDataProvider implements HelpManager.DataProvider {
    public static final String TOPIC_PREFIX = "HELP_";
    public static final String TOPIC_TEXT_KEY = "HELP_%s_TEXT";
    public static final String TOPIC_TITLE_KEY = "HELP_%s_TITLE";
    private static ObjectMap<String, BasicHelpData> cache = new ObjectMap<>();

    @Override // mobi.sr.game.ui.help.HelpManager.DataProvider
    public HelpData get(HelpConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("Config can't be null");
        }
        String topicId = config.topicId.toUpperCase();
        if (cache.containsKey(topicId)) {
            return cache.get(topicId);
        }
        String titleKey = String.format(TOPIC_TITLE_KEY, topicId);
        String textKey = String.format(TOPIC_TEXT_KEY, topicId);
        SRGame game = SRGame.getInstance();
        String title = game.getHelpString(titleKey, config.formatTitle);
        String text = game.getHelpString(textKey, config.formatText);
        return updateCache(topicId, title, text);
    }

    public static void clearCache() {
        cache.clear();
    }

    public static HelpData updateCache(String topicId, String title, String text) {
        topicId.toUpperCase();
        BasicHelpData data = new BasicHelpData(title, text);
        return data;
    }
}

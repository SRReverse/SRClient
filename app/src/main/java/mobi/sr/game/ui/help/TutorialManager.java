package mobi.sr.game.ui.help;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.Timer;
import java.io.File;
import java.io.FilenameFilter;
import java.util.HashMap;
import java.util.Map;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.event.ShowTutorialEvent;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.utils.SRUtils;
import net.engio.mbassy.bus.MBassador;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class TutorialManager {
    private static final String TAG = "TutorialManager";
    public static final String TUTORIALS_DIR = "tutorials";
    public static final String TUTORIAL_FINISHED_SUFFIX = "_finished";
    public static final String TUTORIAL_PREFERENCES_PREFIX = "tutorial_";
    public static final String TUTORIAL_SCREEN_SUFFIX = "_screen";
    private static TutorialManager instance;
    private Map<String, TutorialConfig> configs;
    private TutorialEditor editor;
    private Timer.Task showTask;
    private Tutorial tutorial;

    public static TutorialManager getInstance() {
        if (instance == null) {
            instance = new TutorialManager();
        }
        return instance;
    }

    private TutorialManager() {
    }

    public void loadTutorialsConfigurations() {
        endTutorial();
        FileHandle dir = Gdx.files.local(SRConfig.ASSET_EXT_DIR).child(TUTORIALS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        FileHandle[] files = dir.list(new FilenameFilter() { // from class: mobi.sr.game.ui.help.TutorialManager.1
            @Override // java.io.FilenameFilter
            public boolean accept(File dir2, String name) {
                return name.contains(".tutorial");
            }
        });
        JsonReader reader = new JsonReader();
        if (this.configs != null) {
            this.configs.clear();
        }
        this.configs = new HashMap(files.length);
        for (FileHandle file : files) {
            JsonValue data = reader.parse(file);
            TutorialConfig config = TutorialConfig.from(data);
            this.configs.put(config.getName(), config);
        }
        MBassador bus = SRGame.getInstance().getGlobalBus();
        bus.subscribe(this);
    }

    void saveTutorialConfiguration(TutorialConfig config) {
        FileHandle dir = Gdx.files.local(SRConfig.ASSET_EXT_DIR).child(TUTORIALS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        FileHandle configFile = dir.child(config.getName() + ".tutorial");
        configFile.writeString(config.toJson(), false);
        this.configs.put(config.getName(), config);
    }

    TutorialConfig getConfig(String name) {
        return this.configs.get(name);
    }

    public void startFirstTime(String name, SRStageBase stage) {
        start(name, stage, false);
    }

    public void start(String name, SRStageBase stage, boolean forced) {
        if (this.configs == null || !this.configs.containsKey(name)) {
            Gdx.app.log(TAG, "Not found registered configuration with name = " + name);
            return;
        }
        if (this.editor == null || !this.editor.isStarted()) {
            Preferences userPreferences = SRGame.getInstance().getUserPrefs();
            String finishedPref = TUTORIAL_PREFERENCES_PREFIX + name + TUTORIAL_FINISHED_SUFFIX;
            String screenIdxPref = TUTORIAL_PREFERENCES_PREFIX + name + TUTORIAL_SCREEN_SUFFIX;
            boolean alreadyShowed = userPreferences.getBoolean(finishedPref, false);
            boolean show = forced || !alreadyShowed;
            int startScreen = alreadyShowed ? 0 : userPreferences.getInteger(screenIdxPref, 0);
            if (show) {
                start(this.configs.get(name), stage, startScreen, forced);
            }
        }
    }

    void start(TutorialConfig config, SRStageBase stage, final int screen, boolean forced) {
        if (config == null || SRUtils.isEmpty(config.getName())) {
            Gdx.app.log(TAG, "Can't start with null config (or with empty name)");
            return;
        }
        endTutorial();
        String name = config.getName();
        String finishedPref = TUTORIAL_PREFERENCES_PREFIX + name + TUTORIAL_FINISHED_SUFFIX;
        String screenIdxPref = TUTORIAL_PREFERENCES_PREFIX + name + TUTORIAL_SCREEN_SUFFIX;
        this.tutorial = buildTutorial(stage, config, finishedPref, screenIdxPref);
        if (!forced) {
            this.showTask = Timer.schedule(new Timer.Task() { // from class: mobi.sr.game.ui.help.TutorialManager.2
                @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
                public void run() {
                    TutorialManager.this.tutorial.start(screen);
                }
            }, 1.0f);
        } else {
            this.tutorial.start(screen);
        }
    }

    public void endTutorial() {
        if (this.tutorial != null) {
            this.tutorial.end();
            if (this.showTask != null && this.showTask.isScheduled()) {
                this.showTask.cancel();
            }
        }
    }

    public void endEdit() {
        if (this.editor != null) {
            this.editor.end();
            this.editor = null;
        }
    }

    public boolean isTutorialActive() {
        return (this.tutorial == null || this.tutorial.isFinished()) ? false : true;
    }

    public void edit(String name, SRStageBase stage) {
        TutorialConfig source = this.configs.get(name);
        if (source == null) {
            source = new TutorialConfig(name);
        }
        if (this.editor != null && this.editor.isStarted()) {
            endEdit();
        }
        if (this.editor == null) {
            this.editor = new TutorialEditor(stage, source);
        }
        if (this.editor.getConfig().getName().equals(name)) {
            this.editor.start();
        } else {
            endEdit();
            edit(name, stage);
        }
    }

    @Handler
    public void handleShowTutorialEvent(ShowTutorialEvent event) {
        TutorialConfig config = event.getConfig();
        String name = event.getName();
        int screen = event.getScreen();
        SRStageBase stage = event.getStage();
        if (config == null) {
            start(name, stage, true);
        } else {
            start(config, stage, screen, true);
        }
    }

    private Tutorial buildTutorial(SRStageBase stage, TutorialConfig config, String finishedPref, String screenPref) {
        Tutorial tutorial = new Tutorial(stage, config, finishedPref, screenPref);
        return tutorial;
    }
}

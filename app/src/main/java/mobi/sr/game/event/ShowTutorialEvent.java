package mobi.sr.game.event;

import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.ui.help.TutorialConfig;

/* JADX INFO: loaded from: classes3.dex */
public class ShowTutorialEvent {
    private TutorialConfig config;
    private String name;
    private int screen;
    private SRStageBase stage;

    public ShowTutorialEvent(SRStageBase stage, TutorialConfig config, int screen, String name) {
        this.stage = stage;
        this.config = config;
        this.screen = screen;
        this.name = name;
    }

    public SRStageBase getStage() {
        return this.stage;
    }

    public TutorialConfig getConfig() {
        return this.config;
    }

    public int getScreen() {
        return this.screen;
    }

    public String getName() {
        return this.name;
    }
}

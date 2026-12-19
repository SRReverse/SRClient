package mobi.sr.logic.quests.postprocessors;

import mobi.sr.logic.quests.IQuestPostProcessor;

/* JADX INFO: loaded from: classes3.dex */
public class QuestPostProcessorsFactory {
    public static IQuestPostProcessor createProcessor(QuestPostProcessorType event) {
        switch (event) {
            case FUEL:
                return new Post_FUEL();
            default:
                System.err.println("Не удалось создать пост-обработчик квеста: " + event);
                return null;
        }
    }
}

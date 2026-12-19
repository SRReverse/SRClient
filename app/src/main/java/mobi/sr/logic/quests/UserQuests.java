package mobi.sr.logic.quests;

import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class UserQuests implements ProtoConvertor<mobi.sr.common.proto.compiled.Quest.UserQuestsProto> {
    private List<IQuestListener> listeners;
    private List<Quest> quests;

    public UserQuests() {
        this.quests = null;
        this.listeners = null;
        this.quests = new LinkedList();
        this.listeners = new LinkedList();
    }

    public void notifyQuests(User user, int method, Object... args) {
        for (Quest observer : this.quests) {
            boolean isCompleted = observer.notifyQuest(user, method, args);
            if (isCompleted) {
                notifyListeners(observer);
            }
        }
    }

    public List<Quest> getQuests() {
        return this.quests;
    }

    public Quest getQuestById(int id) {
        for (Quest quest : this.quests) {
            if (quest.getId() == id) {
                return quest;
            }
        }
        return null;
    }

    public void addListener(IQuestListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(IQuestListener listener) {
        this.listeners.remove(listener);
    }

    public void clearLIsteners() {
        this.listeners.clear();
    }

    public boolean hasCompleted() {
        for (Quest quest : this.quests) {
            if (quest.isCompleted() && !quest.isFinished()) {
                return true;
            }
        }
        return false;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Quest.UserQuestsProto proto) {
        reset();
        List<mobi.sr.common.proto.compiled.Quest.QuestProto> list = proto.getQuestsList();
        for (mobi.sr.common.proto.compiled.Quest.QuestProto questProto : list) {
            this.quests.add(Quest.newInstance(questProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Quest.UserQuestsProto toProto() {
        mobi.sr.common.proto.compiled.Quest.UserQuestsProto.Builder builder = mobi.sr.common.proto.compiled.Quest.UserQuestsProto.newBuilder();
        for (Quest quest : this.quests) {
            builder.addQuests(quest.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.quests.clear();
    }

    private void notifyListeners(Quest quest) {
        for (IQuestListener iQuestListener : this.listeners) {
            iQuestListener.onComplete(quest);
        }
    }
}

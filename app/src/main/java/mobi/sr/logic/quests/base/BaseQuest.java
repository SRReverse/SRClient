package mobi.sr.logic.quests.base;

import java.util.ArrayList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Quest;
import mobi.sr.logic.config.Config;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.quests.QuestType;
import mobi.sr.logic.quests.handlers.QuestHandlerType;
import mobi.sr.logic.quests.postprocessors.QuestPostProcessorType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseQuest implements ProtoConvertor<Quest.BaseQuestProto> {
    private List<QuestHandlerType> handlers;
    private String ico;
    private int id;
    private Money money;
    private List<QuestPostProcessorType> postProcessors;
    private int maxCounter = 0;
    private int exp = 0;
    private QuestType type = QuestType.DAILY;
    private int showTime = -1;
    private int hideTime = -1;
    private int lootId = -1;

    public BaseQuest(int id) {
        this.id = 0;
        this.ico = null;
        this.money = null;
        this.handlers = null;
        this.postProcessors = null;
        this.id = id;
        this.money = Money.newInstance();
        this.ico = Config.S_DYMMY;
        this.handlers = new ArrayList();
        this.postProcessors = new ArrayList();
    }

    public static BaseQuest newInstance(Quest.BaseQuestProto proto) throws GameException {
        BaseQuest instance = new BaseQuest(proto.getId());
        instance.fromProto(proto);
        return instance;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMaxCounter() {
        return this.maxCounter;
    }

    public void setMaxCounter(int maxCounter) {
        if (maxCounter < 0) {
            throw new IllegalArgumentException("maxCounter не может быть < 0");
        }
        this.maxCounter = maxCounter;
    }

    public Money getMoney() {
        return this.money;
    }

    public void setMoney(Money money) {
        this.money = money;
    }

    public String getIco() {
        return this.ico;
    }

    public void setIco(String ico) {
        this.ico = ico;
    }

    public int getExp() {
        return this.exp;
    }

    public void setExp(int exp) {
        this.exp = exp;
    }

    public QuestType getType() {
        return this.type;
    }

    public void setType(QuestType type) {
        this.type = type;
    }

    public List<QuestHandlerType> getHandlers() {
        return this.handlers;
    }

    public void setHandlers(List<QuestHandlerType> handlers) {
        this.handlers = handlers;
    }

    public List<QuestPostProcessorType> getPostProcessors() {
        return this.postProcessors;
    }

    public void setPostProcessors(List<QuestPostProcessorType> postProcessors) {
        this.postProcessors = postProcessors;
    }

    public int getShowTime() {
        return this.showTime;
    }

    public void setShowTime(int showTime) {
        this.showTime = showTime;
    }

    public int getHideTime() {
        return this.hideTime;
    }

    public void setHideTime(int hideTime) {
        this.hideTime = hideTime;
    }

    public int getLootId() {
        return this.lootId;
    }

    public void setLootId(int lootId) {
        this.lootId = lootId;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Quest.BaseQuestProto proto) {
        reset();
        this.id = proto.getId();
        this.maxCounter = proto.getMaxCounter();
        this.ico = proto.getIco();
        this.exp = proto.getExp();
        this.type = QuestType.valueOf(proto.getType().toString());
        this.money.fromProto(proto.getMoney());
        List<Quest.BaseQuestProto.QuestHandlerType> protoHandlers = proto.getHandlersList();
        for (Quest.BaseQuestProto.QuestHandlerType questHandlerTypeProto : protoHandlers) {
            this.handlers.add(QuestHandlerType.valueOf(questHandlerTypeProto.toString()));
        }
        List<Quest.BaseQuestProto.QuestPostProcessorType> protoPostProcessors = proto.getPostprocessorsList();
        for (Quest.BaseQuestProto.QuestPostProcessorType questPostProcessorTypeProto : protoPostProcessors) {
            this.postProcessors.add(QuestPostProcessorType.valueOf(questPostProcessorTypeProto.toString()));
        }
        this.showTime = proto.getShowTime();
        this.hideTime = proto.getHideTime();
        this.lootId = proto.getLootId();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Quest.BaseQuestProto toProto() {
        Quest.BaseQuestProto.Builder builder = Quest.BaseQuestProto.newBuilder();
        builder.setId(this.id);
        builder.setMaxCounter(this.maxCounter);
        builder.setIco(this.ico);
        builder.setExp(this.exp);
        builder.setType(Quest.BaseQuestProto.QuestType.valueOf(this.type.toString()));
        builder.setMoney(this.money.toProto());
        for (QuestHandlerType questHandlerType : this.handlers) {
            builder.addHandlers(Quest.BaseQuestProto.QuestHandlerType.valueOf(questHandlerType.toString()));
        }
        for (QuestPostProcessorType questPostProcessotType : this.postProcessors) {
            builder.addPostprocessors(Quest.BaseQuestProto.QuestPostProcessorType.valueOf(questPostProcessotType.toString()));
        }
        builder.setShowTime(this.showTime);
        builder.setHideTime(this.hideTime);
        builder.setLootId(this.lootId);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.money = Money.newInstance();
        this.handlers.clear();
        this.postProcessors.clear();
        this.lootId = -1;
    }
}

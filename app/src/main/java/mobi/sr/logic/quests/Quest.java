package mobi.sr.logic.quests;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.database.LootDatabase;
import mobi.sr.logic.database.QuestDatabase;
import mobi.sr.logic.loot.LootList;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.quests.base.BaseQuest;
import mobi.sr.logic.quests.handlers.QuestHandlerType;
import mobi.sr.logic.quests.handlers.QuestHandlersFactory;
import mobi.sr.logic.quests.postprocessors.QuestPostProcessorType;
import mobi.sr.logic.quests.postprocessors.QuestPostProcessorsFactory;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes.dex */
public class Quest implements ProtoConvertor<mobi.sr.common.proto.compiled.Quest.QuestProto> {
    private int baseId;
    private BaseQuest baseQuest;
    private int counter;
    private String desc;
    private List<IQuestHandler> handlers;
    private boolean isFinished;
    private String name;
    private List<IQuestPostProcessor> postProcessors;
    private long saveTime;

    public Quest(BaseQuest baseQuest) throws GameException {
        this.baseId = -1;
        this.isFinished = false;
        this.counter = 0;
        this.saveTime = 0L;
        this.name = null;
        this.desc = null;
        this.baseQuest = null;
        this.handlers = null;
        this.postProcessors = null;
        if (baseQuest == null) {
            throw new GameException(Error.BASE_QUEST_NOT_FOUND);
        }
        this.baseId = baseQuest.getId();
        this.handlers = new ArrayList();
        this.postProcessors = new ArrayList();
        List<QuestHandlerType> handlersList = baseQuest.getHandlers();
        for (QuestHandlerType questHandlerType : handlersList) {
            this.handlers.add(QuestHandlersFactory.createHandler(questHandlerType));
        }
        List<QuestPostProcessorType> processorsList = baseQuest.getPostProcessors();
        for (QuestPostProcessorType questPostProcessorType : processorsList) {
            this.postProcessors.add(QuestPostProcessorsFactory.createProcessor(questPostProcessorType));
        }
    }

    private Quest() {
        this.baseId = -1;
        this.isFinished = false;
        this.counter = 0;
        this.saveTime = 0L;
        this.name = null;
        this.desc = null;
        this.baseQuest = null;
        this.handlers = null;
        this.postProcessors = null;
        this.handlers = new ArrayList();
        this.postProcessors = new ArrayList();
    }

    public static Quest valueOf(byte[] data) throws InvalidProtocolBufferException, GameException {
        if (data == null) {
            return null;
        }
        Quest instance = new Quest();
        instance.fromProto(mobi.sr.common.proto.compiled.Quest.QuestProto.parseFrom(data));
        return instance;
    }

    public static Quest newInstance(mobi.sr.common.proto.compiled.Quest.QuestProto proto) {
        Quest instance = new Quest();
        instance.fromProto(proto);
        return instance;
    }

    public boolean isCompleted() {
        return getCounter() >= getMaxCounter();
    }

    public void updateCounter(int value) {
        this.counter += value;
        if (this.counter < 0) {
            throw new IllegalArgumentException("counter не может быть < 0 value: " + value);
        }
    }

    public void complete(User user) throws GameException {
        if (!isFinished()) {
            for (IQuestPostProcessor postProcessor : this.postProcessors) {
                postProcessor.update(user, this);
            }
            setFinished(true);
        }
    }

    public boolean notifyQuest(User user, int method, Object... args) {
        if (isCompleted() || isFinished()) {
            return false;
        }
        for (IQuestHandler handler : this.handlers) {
            boolean eventProcessed = handler.onEvent(user, this, method, args);
            if (!eventProcessed) {
                return false;
            }
        }
        return isCompleted();
    }

    public boolean isAviableToPerform(User user) {
        boolean result = true;
        for (IQuestHandler handler : this.handlers) {
            if (handler.isTrigger() && !(result = handler.onEvent(user, this, Methods.NONE.getId(), new Object[0]))) {
                return false;
            }
        }
        return result;
    }

    public boolean isVisible(User user) {
        if (isCompleted()) {
            return true;
        }
        int hour = user.getWorld().getHour();
        int showTime = getBase().getShowTime();
        int hideTime = getBase().getHideTime();
        if (showTime != -1 && hour < showTime) {
            return false;
        }
        if (hideTime == -1 || hour < hideTime) {
            return hideTime == -1 || hideTime <= 24 || hour + 24 < hideTime;
        }
        return false;
    }

    public int getId() {
        return getBase().getId();
    }

    public String getNameKey() {
        return "QUEST_" + this.baseId;
    }

    public String getDescKey() {
        return "QUEST_DESC_" + this.baseId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name.intern();
    }

    public String getDesc() {
        return this.desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public int getMaxCounter() {
        return getBase().getMaxCounter();
    }

    public Money getMoney() {
        return getBase().getMoney();
    }

    public String getIco() {
        return getBase().getIco();
    }

    public QuestType getType() {
        return getBase().getType();
    }

    public int getExp() {
        return getBase().getExp();
    }

    public BaseQuest getBase() {
        if (this.baseQuest == null) {
            this.baseQuest = QuestDatabase.get(this.baseId);
        }
        return this.baseQuest;
    }

    public int getCounter() {
        if (this.counter > getMaxCounter()) {
            this.counter = getMaxCounter();
        }
        return this.counter;
    }

    public void setCounter(int counter) {
        if (counter < 0) {
            throw new IllegalArgumentException("counter не может быть < 0");
        }
        this.counter = counter;
    }

    public boolean isFinished() {
        return this.isFinished;
    }

    public void setFinished(boolean isFinished) {
        this.isFinished = isFinished;
    }

    @Deprecated
    public long getSaveTime() {
        return this.saveTime;
    }

    @Deprecated
    public void setSaveTime(long saveTime) {
        this.saveTime = saveTime;
    }

    @Deprecated
    public boolean checkFutureCheat(User user) {
        long userTime = user.getWorld().getTime();
        return userTime < getSaveTime();
    }

    public LootList getLoot() {
        return LootDatabase.get(getBase().getLootId());
    }

    public boolean isHasLoot() {
        return !getLoot().isEmpty();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Quest.QuestProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        if (proto.hasName()) {
            this.name = proto.getName().intern();
        }
        if (proto.hasDesc()) {
            this.desc = proto.getDesc().intern();
        }
        this.isFinished = proto.getIsFinished();
        this.counter = proto.getCounter();
        this.saveTime = proto.getSaveTime();
        if (getBase() != null) {
            List<QuestHandlerType> handlersList = getBase().getHandlers();
            for (QuestHandlerType questHandlerType : handlersList) {
                IQuestHandler handler = QuestHandlersFactory.createHandler(questHandlerType);
                if (handler != null) {
                    this.handlers.add(handler);
                }
            }
            List<QuestPostProcessorType> processorsList = getBase().getPostProcessors();
            for (QuestPostProcessorType questPostProcessorType : processorsList) {
                IQuestPostProcessor processor = QuestPostProcessorsFactory.createProcessor(questPostProcessorType);
                if (processor != null) {
                    this.postProcessors.add(processor);
                }
            }
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Quest.QuestProto toProto() {
        mobi.sr.common.proto.compiled.Quest.QuestProto.Builder builder = mobi.sr.common.proto.compiled.Quest.QuestProto.newBuilder();
        builder.setBaseId(this.baseId);
        if (this.name != null) {
            builder.setName(this.name);
        }
        if (this.desc != null) {
            builder.setDesc(this.desc);
        }
        builder.setIsFinished(this.isFinished);
        builder.setCounter(this.counter);
        builder.setSaveTime(this.saveTime);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.baseId = -1;
        this.baseQuest = null;
        this.handlers.clear();
    }
}

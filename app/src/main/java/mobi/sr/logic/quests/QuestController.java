package mobi.sr.logic.quests;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class QuestController implements IQuestController {
    private final User parent;

    public QuestController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.quests.IQuestController
    public void updateQuests() {
    }

    @Override // mobi.sr.logic.quests.IQuestController
    public Quest completeQuest(int id) throws GameException {
        Quest quest = this.parent.getQuests().getQuestById(id);
        if (quest == null) {
            throw new GameException(Error.QUEST_NOT_FOUND);
        }
        if (!quest.isCompleted()) {
            throw new GameException(Error.QUEST_NOT_COMPLETED);
        }
        if (quest.isFinished()) {
            throw new GameException(Error.QUEST_ALRADY_FINISHED);
        }
        quest.complete(this.parent);
        this.parent.getQuests().notifyQuests(this.parent, Methods.completeQuest.getId(), quest);
        return quest;
    }

    @Override // mobi.sr.logic.quests.IQuestController
    public void applyQuestAward(QuestAward award) throws GameException {
        this.parent.addExp(award.getExp());
        this.parent.getMoney().deposit(award.getMoney());
        List<CarUpgrade> upgrades = award.getUpgrades();
        List<IItem> items = award.getItems();
        for (CarUpgrade carUpgrade : upgrades) {
            this.parent.getInventory().putUpgrade(carUpgrade);
        }
        for (IItem inventoryItem : items) {
            this.parent.getInventory().putItem(inventoryItem);
        }
    }
}

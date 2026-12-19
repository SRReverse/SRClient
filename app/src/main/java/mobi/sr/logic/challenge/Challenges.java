package mobi.sr.logic.challenge;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Challenge;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class Challenges implements ProtoConvertor<Challenge.ChallengesProto> {
    private HashMap<Integer, ChallengeItem> items;

    public Challenges() {
        this.items = null;
        this.items = new HashMap<>();
    }

    public void update(User user) {
        Collection<ChallengeItem> list = this.items.values();
        for (ChallengeItem challengeItem : list) {
            challengeItem.update(user);
        }
    }

    public List<ChallengeItem> getChallengeList() {
        LinkedList<ChallengeItem> list = new LinkedList<>(this.items.values());
        Collections.sort(list, new Comparator<ChallengeItem>() { // from class: mobi.sr.logic.challenge.Challenges.1
            @Override // java.util.Comparator
            public int compare(ChallengeItem o1, ChallengeItem o2) {
                if (o1.getBase().getDay() > o2.getBase().getDay()) {
                    return 1;
                }
                if (o1.getBase().getDay() < o2.getBase().getDay()) {
                    return -1;
                }
                return 0;
            }
        });
        return list;
    }

    public ChallengeItem getChallengeById(int challengeId) {
        return this.items.get(Integer.valueOf(challengeId));
    }

    public HashMap<Integer, ChallengeItem> getItems() {
        return this.items;
    }

    public void setItems(HashMap<Integer, ChallengeItem> items) {
        this.items = items;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Challenge.ChallengesProto proto) {
        reset();
        List<Challenge.ChallengeItemProto> itemsList = proto.getItemsList();
        for (Challenge.ChallengeItemProto challengeItemProto : itemsList) {
            int baseId = challengeItemProto.getBaseId();
            this.items.put(Integer.valueOf(baseId), ChallengeItem.newInstance(challengeItemProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Challenge.ChallengesProto toProto() {
        Challenge.ChallengesProto.Builder builder = Challenge.ChallengesProto.newBuilder();
        Collection<ChallengeItem> itemsValues = this.items.values();
        for (ChallengeItem itemsValue : itemsValues) {
            builder.addItems(itemsValue.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.items.clear();
    }
}

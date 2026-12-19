package mobi.sr.logic.top;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class Top implements ProtoConvertor<mobi.sr.common.proto.compiled.Top.TopProto> {
    private List<ITopListener> listeners;
    private List<TopItem> pointsTop;
    private List<TopItem> ratingTop;
    private List<TopItem> timeTop;
    private List<TopItem> timeTopA;
    private List<TopItem> timeTopB;
    private List<TopItem> timeTopC;
    private List<TopItem> timeTopD;
    private List<TopItem> timeTopE;
    private List<TopItem> timeTopF;
    private List<TopItem> timeTopG;
    private List<TopItem> timeTopH;
    private List<TopItem> timeTopI;
    private List<TopItem> timeTopJ;
    private List<TopItem> timeTopK;
    private List<TopItem> timeTopL;
    private long updateTime = 0;
    private int place = -1;
    private int rating = -1;
    private int minRating = -1;
    private int maxRating = -1;

    public static Top valueOf(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        Top instance = new Top();
        try {
            instance.fromProto(mobi.sr.common.proto.compiled.Top.TopProto.parseFrom(bytes));
            return instance;
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Top() {
        this.pointsTop = null;
        this.ratingTop = null;
        this.timeTop = null;
        this.timeTopA = null;
        this.timeTopB = null;
        this.timeTopC = null;
        this.timeTopD = null;
        this.timeTopE = null;
        this.timeTopF = null;
        this.timeTopG = null;
        this.timeTopH = null;
        this.timeTopI = null;
        this.timeTopJ = null;
        this.timeTopK = null;
        this.timeTopL = null;
        this.listeners = null;
        this.pointsTop = new ArrayList();
        this.ratingTop = new ArrayList();
        this.timeTop = new ArrayList();
        this.timeTopA = new ArrayList();
        this.timeTopB = new ArrayList();
        this.timeTopC = new ArrayList();
        this.timeTopD = new ArrayList();
        this.timeTopE = new ArrayList();
        this.timeTopF = new ArrayList();
        this.timeTopG = new ArrayList();
        this.timeTopH = new ArrayList();
        this.timeTopI = new ArrayList();
        this.timeTopJ = new ArrayList();
        this.timeTopK = new ArrayList();
        this.timeTopL = new ArrayList();
        this.listeners = new LinkedList();
    }

    public void addListener(ITopListener listener) {
        this.listeners.add(listener);
    }

    public void deleteListener(ITopListener listener) {
        this.listeners.remove(listener);
    }

    public void clearListeners() {
        this.listeners.clear();
    }

    public void update(Top top) {
        changePlace(top.getPlace());
        changeRating(top.getRating());
        this.pointsTop.clear();
        this.pointsTop = top.getPointsTop();
        this.ratingTop.clear();
        this.ratingTop = top.getRatingTop();
        this.timeTop.clear();
        this.timeTop = top.getTimeTop();
        this.timeTopA.clear();
        this.timeTopA = top.getTimeTopA();
        this.timeTopB.clear();
        this.timeTopB = top.getTimeTopB();
        this.timeTopC.clear();
        this.timeTopC = top.getTimeTopC();
        this.timeTopD.clear();
        this.timeTopD = top.getTimeTopD();
        this.timeTopE.clear();
        this.timeTopE = top.getTimeTopE();
        this.timeTopF.clear();
        this.timeTopF = top.getTimeTopF();
        this.timeTopG.clear();
        this.timeTopG = top.getTimeTopG();
        this.timeTopH.clear();
        this.timeTopH = top.getTimeTopH();
        this.timeTopI.clear();
        this.timeTopI = top.getTimeTopI();
        this.timeTopJ.clear();
        this.timeTopJ = top.getTimeTopJ();
        this.timeTopK.clear();
        this.timeTopK = top.getTimeTopK();
        this.timeTopL.clear();
        this.timeTopL = top.getTimeTopL();
        setMinRating(top.getMinRating());
        setMaxRating(top.getMaxRating());
    }

    public List<TopItem> getRatingTop() {
        return this.ratingTop;
    }

    public void setRatingTop(List<TopItem> ratingTop) {
        this.ratingTop = ratingTop;
    }

    public List<TopItem> getPointsTop() {
        return this.pointsTop;
    }

    public void setPointsTop(List<TopItem> pointsTop) {
        this.pointsTop = pointsTop;
    }

    public List<TopItem> getTimeTop() {
        return this.timeTop;
    }

    public void setTimeTop(List<TopItem> timeTop) {
        this.timeTop = timeTop;
    }

    public List<TopItem> getTimeTopA() {
        return this.timeTopA;
    }

    public void setTimeTopA(List<TopItem> timeTopA) {
        this.timeTopA = timeTopA;
    }

    public List<TopItem> getTimeTopB() {
        return this.timeTopB;
    }

    public void setTimeTopB(List<TopItem> timeTopB) {
        this.timeTopB = timeTopB;
    }

    public List<TopItem> getTimeTopC() {
        return this.timeTopC;
    }

    public void setTimeTopC(List<TopItem> timeTopC) {
        this.timeTopC = timeTopC;
    }

    public List<TopItem> getTimeTopD() {
        return this.timeTopD;
    }

    public void setTimeTopD(List<TopItem> timeTopD) {
        this.timeTopD = timeTopD;
    }

    public List<TopItem> getTimeTopE() {
        return this.timeTopE;
    }

    public void setTimeTopE(List<TopItem> timeTopE) {
        this.timeTopE = timeTopE;
    }

    public List<TopItem> getTimeTopF() {
        return this.timeTopF;
    }

    public void setTimeTopF(List<TopItem> timeTopF) {
        this.timeTopF = timeTopF;
    }

    public List<TopItem> getTimeTopG() {
        return this.timeTopG;
    }

    public void setTimeTopG(List<TopItem> timeTopG) {
        this.timeTopG = timeTopG;
    }

    public List<TopItem> getTimeTopH() {
        return this.timeTopH;
    }

    public void setTimeTopH(List<TopItem> timeTopH) {
        this.timeTopH = timeTopH;
    }

    public List<TopItem> getTimeTopI() {
        return this.timeTopI;
    }

    public void setTimeTopI(List<TopItem> timeTopI) {
        this.timeTopI = timeTopI;
    }

    public List<TopItem> getTimeTopJ() {
        return this.timeTopJ;
    }

    public void setTimeTopJ(List<TopItem> timeTopJ) {
        this.timeTopJ = timeTopJ;
    }

    public List<TopItem> getTimeTopK() {
        return this.timeTopK;
    }

    public void setTimeTopK(List<TopItem> timeTopK) {
        this.timeTopK = timeTopK;
    }

    public List<TopItem> getTimeTopL() {
        return this.timeTopL;
    }

    public void setTimeTopL(List<TopItem> timeTopL) {
        this.timeTopL = timeTopL;
    }

    public int getPlace() {
        return this.place;
    }

    public void changePlace(int place) {
        if (this.place != place) {
            notifyPlaceChanged(place);
        }
        this.place = place;
    }

    public int getRating() {
        return this.rating;
    }

    public void changeRating(int rating) {
        if (this.rating != rating) {
            notifyRatingChange(rating);
        }
        this.rating = rating;
    }

    public int getMinRating() {
        return this.minRating;
    }

    public void setMinRating(int minRating) {
        this.minRating = minRating;
    }

    public int getMaxRating() {
        return this.maxRating;
    }

    public void setMaxRating(int maxRating) {
        this.maxRating = maxRating;
    }

    public long getUpdateTime() {
        return this.updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    private void notifyPlaceChanged(int newPlace) {
        for (ITopListener iTopListener : this.listeners) {
            iTopListener.onPlaceChanged(newPlace);
        }
    }

    private void notifyRatingChange(int newRating) {
        for (ITopListener iTopListener : this.listeners) {
            iTopListener.onRatingChanged(newRating);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Top.TopProto proto) {
        reset();
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> pList = proto.getPointsTopList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto : pList) {
            this.pointsTop.add(TopItem.newInstance(topItemProto));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> rList = proto.getRatingTopList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto2 : rList) {
            this.ratingTop.add(TopItem.newInstance(topItemProto2));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tList = proto.getTimeTopList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto3 : tList) {
            this.timeTop.add(TopItem.newInstance(topItemProto3));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListA = proto.getTimeTopAList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto4 : tListA) {
            this.timeTopA.add(TopItem.newInstance(topItemProto4));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListB = proto.getTimeTopBList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto5 : tListB) {
            this.timeTopB.add(TopItem.newInstance(topItemProto5));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListC = proto.getTimeTopCList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto6 : tListC) {
            this.timeTopC.add(TopItem.newInstance(topItemProto6));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListD = proto.getTimeTopDList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto7 : tListD) {
            this.timeTopD.add(TopItem.newInstance(topItemProto7));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListE = proto.getTimeTopEList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto8 : tListE) {
            this.timeTopE.add(TopItem.newInstance(topItemProto8));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListF = proto.getTimeTopFList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto9 : tListF) {
            this.timeTopF.add(TopItem.newInstance(topItemProto9));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListG = proto.getTimeTopGList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto10 : tListG) {
            this.timeTopG.add(TopItem.newInstance(topItemProto10));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListH = proto.getTimeTopHList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto11 : tListH) {
            this.timeTopH.add(TopItem.newInstance(topItemProto11));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListI = proto.getTimeTopIList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto12 : tListI) {
            this.timeTopI.add(TopItem.newInstance(topItemProto12));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListJ = proto.getTimeTopJList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto13 : tListJ) {
            this.timeTopJ.add(TopItem.newInstance(topItemProto13));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListK = proto.getTimeTopKList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto14 : tListK) {
            this.timeTopK.add(TopItem.newInstance(topItemProto14));
        }
        List<mobi.sr.common.proto.compiled.Top.TopItemProto> tListL = proto.getTimeTopLList();
        for (mobi.sr.common.proto.compiled.Top.TopItemProto topItemProto15 : tListL) {
            this.timeTopL.add(TopItem.newInstance(topItemProto15));
        }
        this.place = proto.getPlace();
        this.rating = proto.getRating();
        this.minRating = proto.getMinRating();
        this.maxRating = proto.getMaxRating();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Top.TopProto toProto() {
        mobi.sr.common.proto.compiled.Top.TopProto.Builder builder = mobi.sr.common.proto.compiled.Top.TopProto.newBuilder();
        for (TopItem topItem : this.pointsTop) {
            builder.addPointsTop(topItem.toProto());
        }
        for (TopItem topItem2 : this.ratingTop) {
            builder.addRatingTop(topItem2.toProto());
        }
        for (TopItem topItem3 : this.timeTop) {
            builder.addTimeTop(topItem3.toProto());
        }
        for (TopItem topItem4 : this.timeTopA) {
            builder.addTimeTopA(topItem4.toProto());
        }
        for (TopItem topItem5 : this.timeTopB) {
            builder.addTimeTopB(topItem5.toProto());
        }
        for (TopItem topItem6 : this.timeTopC) {
            builder.addTimeTopC(topItem6.toProto());
        }
        for (TopItem topItem7 : this.timeTopD) {
            builder.addTimeTopD(topItem7.toProto());
        }
        for (TopItem topItem8 : this.timeTopE) {
            builder.addTimeTopE(topItem8.toProto());
        }
        for (TopItem topItem9 : this.timeTopF) {
            builder.addTimeTopF(topItem9.toProto());
        }
        for (TopItem topItem10 : this.timeTopG) {
            builder.addTimeTopG(topItem10.toProto());
        }
        for (TopItem topItem11 : this.timeTopH) {
            builder.addTimeTopH(topItem11.toProto());
        }
        for (TopItem topItem12 : this.timeTopI) {
            builder.addTimeTopI(topItem12.toProto());
        }
        for (TopItem topItem13 : this.timeTopJ) {
            builder.addTimeTopJ(topItem13.toProto());
        }
        for (TopItem topItem14 : this.timeTopK) {
            builder.addTimeTopK(topItem14.toProto());
        }
        for (TopItem topItem15 : this.timeTopL) {
            builder.addTimeTopL(topItem15.toProto());
        }
        builder.setPlace(this.place);
        builder.setRating(this.rating);
        builder.setMinRating(this.minRating);
        builder.setMaxRating(this.maxRating);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.pointsTop.clear();
        this.ratingTop.clear();
        this.timeTop.clear();
        this.timeTopA.clear();
        this.timeTopB.clear();
        this.timeTopC.clear();
        this.timeTopD.clear();
        this.timeTopE.clear();
        this.timeTopF.clear();
        this.timeTopG.clear();
        this.timeTopH.clear();
        this.timeTopI.clear();
        this.timeTopJ.clear();
        this.timeTopK.clear();
        this.timeTopL.clear();
        this.place = -1;
        this.rating = -1;
    }
}

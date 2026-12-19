package mobi.sr.logic.challenge;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.ProtocolStringList;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.enums.DriveType;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.config.Config;

/* JADX INFO: loaded from: classes3.dex */
public class BaseChallenge implements ProtoConvertor<Base.BaseChallengeProto> {
    private int baseId;
    private List<String> classes;
    private int day;
    private DriveType driveType;
    private String image;

    public BaseChallenge(int baseId) {
        this.baseId = 0;
        this.day = 0;
        this.classes = null;
        this.driveType = DriveType.ALL;
        this.image = Config.S_DYMMY;
        this.baseId = baseId;
        this.classes = new LinkedList();
    }

    private BaseChallenge() {
        this.baseId = 0;
        this.day = 0;
        this.classes = null;
        this.driveType = DriveType.ALL;
        this.image = Config.S_DYMMY;
    }

    public static BaseChallenge valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            Base.BaseChallengeProto proto = Base.BaseChallengeProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        } catch (GameException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    public static BaseChallenge newInstance(Base.BaseChallengeProto proto) throws GameException {
        BaseChallenge instance = new BaseChallenge();
        instance.fromProto(proto);
        return instance;
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public int getDay() {
        return this.day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public List<String> getClasses() {
        return this.classes;
    }

    public void setClasses(List<String> classes) {
        this.classes = classes;
    }

    public DriveType getDriveType() {
        return this.driveType;
    }

    public void setDriveType(DriveType driveType) {
        this.driveType = driveType;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseChallengeProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        this.day = proto.getDay();
        ProtocolStringList list = proto.getClassesList();
        for (String carClass : list) {
            this.classes.add(carClass);
        }
        this.driveType = DriveType.valueOf(proto.getDriveType().toString());
        this.image = proto.getImage();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseChallengeProto toProto() {
        Base.BaseChallengeProto.Builder builder = Base.BaseChallengeProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setDay(this.day);
        for (String carClass : this.classes) {
            builder.addClasses(carClass);
        }
        builder.setDriveType(mobi.sr.common.proto.compiled.DriveTypeOuterClass.DriveType.valueOf(this.driveType.toString()));
        builder.setImage(this.image);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.classes.clear();
    }
}

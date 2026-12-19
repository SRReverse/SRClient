package mobi.sr.logic.race.track;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.enums.TrackType;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.config.Config;

/* JADX INFO: loaded from: classes3.dex */
public class BaseTrack implements ProtoConvertor<Base.BaseTrackProto> {
    private boolean autoTimesOfDay;
    private List<BaseTrackBackground> backgrounds;
    private int baseId;
    private float finishLineY1;
    private float finishLineY2;
    private float frequency;
    private String ground;
    private float groundFriction;
    private float groundHeight;
    private float groundOffset;
    private float groundStep;
    private float groundWidth;
    private float lacunarity;
    private int octaveCount;
    private float persistence;
    private TrackType type;

    private BaseTrack() {
        this.baseId = 0;
        this.ground = null;
        this.groundWidth = 12.0f;
        this.groundHeight = 12.0f;
        this.groundOffset = 7.55f;
        this.groundFriction = 1.0f;
        this.type = TrackType.ASPHALT;
        this.groundStep = 1.0f;
        this.backgrounds = null;
        this.frequency = 0.0f;
        this.octaveCount = 0;
        this.lacunarity = 0.0f;
        this.persistence = 0.0f;
        this.autoTimesOfDay = false;
        this.finishLineY1 = 7.0625f;
        this.finishLineY2 = 9.4375f;
        this.backgrounds = new ArrayList();
    }

    public static BaseTrack valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            Base.BaseTrackProto proto = Base.BaseTrackProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        } catch (GameException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    public static BaseTrack newInstance(Base.BaseTrackProto proto) throws GameException {
        BaseTrack instance = new BaseTrack();
        instance.fromProto(proto);
        return instance;
    }

    public BaseTrack(int baseId) {
        this.baseId = 0;
        this.ground = null;
        this.groundWidth = 12.0f;
        this.groundHeight = 12.0f;
        this.groundOffset = 7.55f;
        this.groundFriction = 1.0f;
        this.type = TrackType.ASPHALT;
        this.groundStep = 1.0f;
        this.backgrounds = null;
        this.frequency = 0.0f;
        this.octaveCount = 0;
        this.lacunarity = 0.0f;
        this.persistence = 0.0f;
        this.autoTimesOfDay = false;
        this.finishLineY1 = 7.0625f;
        this.finishLineY2 = 9.4375f;
        this.baseId = baseId;
        this.ground = Config.S_DYMMY;
        this.backgrounds = new LinkedList();
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public String getGround() {
        return this.ground;
    }

    public void setGround(String ground) {
        this.ground = ground;
    }

    public float getGroundWidth() {
        return this.groundWidth;
    }

    public void setGroundWidth(float groundWidth) {
        this.groundWidth = groundWidth;
    }

    public float getGroundHeight() {
        return this.groundHeight;
    }

    public void setGroundHeight(float groundHeight) {
        this.groundHeight = groundHeight;
    }

    public float getGroundOffset() {
        return this.groundOffset;
    }

    public void setGroundOffset(float groundOffset) {
        this.groundOffset = groundOffset;
    }

    public float getGroundFriction() {
        return this.groundFriction;
    }

    public void setGroundFriction(float groundFriction) {
        this.groundFriction = groundFriction;
    }

    public float getGroundStep() {
        return this.groundStep;
    }

    public void setGroundStep(float groundStep) {
        this.groundStep = groundStep;
    }

    public TrackType getType() {
        return this.type;
    }

    public void setType(TrackType type) {
        this.type = type;
    }

    public List<BaseTrackBackground> getBackgrounds() {
        return this.backgrounds;
    }

    public void setBackgrounds(List<BaseTrackBackground> backgrounds) {
        this.backgrounds = backgrounds;
    }

    public float getFrequency() {
        return this.frequency;
    }

    public void setFrequency(float frequency) {
        this.frequency = frequency;
    }

    public int getOctaveCount() {
        return this.octaveCount;
    }

    public void setOctaveCount(int octaveCount) {
        this.octaveCount = octaveCount;
    }

    public float getLacunarity() {
        return this.lacunarity;
    }

    public void setLacunarity(float lacunarity) {
        this.lacunarity = lacunarity;
    }

    public float getPersistence() {
        return this.persistence;
    }

    public void setPersistence(float persistence) {
        this.persistence = persistence;
    }

    public boolean isAutoTimesOfDay() {
        return this.autoTimesOfDay;
    }

    public void setAutoTimesOfDay(boolean autoTimesOfDay) {
        this.autoTimesOfDay = autoTimesOfDay;
    }

    public float getFinishLineY1() {
        return this.finishLineY1;
    }

    public void setFinishLineY1(float finishLineY1) {
        this.finishLineY1 = finishLineY1;
    }

    public float getFinishLineY2() {
        return this.finishLineY2;
    }

    public void setFinishLineY2(float finishLineY2) {
        this.finishLineY2 = finishLineY2;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseTrackProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        this.ground = proto.getGround();
        this.groundWidth = proto.getGroundWidth();
        this.groundHeight = proto.getGroundHeight();
        this.groundOffset = proto.getGroundOffset();
        this.groundFriction = proto.getGroundFriction();
        this.groundStep = proto.getGroundStep();
        this.type = TrackType.valueOf(proto.getType().toString());
        List<Base.BaseTrackProto.BaseTrackBackgroundProto> list = proto.getBackgroundsList();
        for (Base.BaseTrackProto.BaseTrackBackgroundProto baseTrackBackgroundProto : list) {
            this.backgrounds.add(BaseTrackBackground.newInstance(baseTrackBackgroundProto));
        }
        this.frequency = proto.getFrequency();
        this.octaveCount = proto.getOctaveCount();
        this.lacunarity = proto.getLacunarity();
        this.persistence = proto.getPersistence();
        this.autoTimesOfDay = proto.getAutoTimesOfDay();
        this.finishLineY1 = proto.getFinishLineY1();
        this.finishLineY2 = proto.getFinishLineY2();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseTrackProto toProto() {
        Base.BaseTrackProto.Builder builder = Base.BaseTrackProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setGround(this.ground);
        builder.setGroundWidth(this.groundWidth);
        builder.setGroundHeight(this.groundHeight);
        builder.setGroundOffset(this.groundOffset);
        builder.setGroundFriction(this.groundFriction);
        builder.setGroundStep(this.groundStep);
        builder.setType(Base.BaseTrackProto.TrackType.valueOf(this.type.toString()));
        for (BaseTrackBackground background : this.backgrounds) {
            builder.addBackgrounds(background.toProto());
        }
        builder.setFrequency(this.frequency);
        builder.setOctaveCount(this.octaveCount);
        builder.setLacunarity(this.lacunarity);
        builder.setPersistence(this.persistence);
        builder.setAutoTimesOfDay(this.autoTimesOfDay);
        builder.setFinishLineY1(this.finishLineY1);
        builder.setFinishLineY2(this.finishLineY2);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.backgrounds.clear();
        this.autoTimesOfDay = false;
    }

    public static class BaseTrackBackground implements ProtoConvertor<Base.BaseTrackProto.BaseTrackBackgroundProto> {
        private String name = null;
        private float offsetFactor = 0.0f;
        private float width = 0.0f;
        private float height = 0.0f;
        private float offset = 0.0f;

        public static BaseTrackBackground newInstance(Base.BaseTrackProto.BaseTrackBackgroundProto proto) {
            BaseTrackBackground instance = new BaseTrackBackground();
            instance.fromProto(proto);
            return instance;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        public float getOffsetFactor() {
            return this.offsetFactor;
        }

        public void setOffsetFactor(float offsetFactor) {
            this.offsetFactor = offsetFactor;
        }

        public float getWidth() {
            return this.width;
        }

        public void setWidth(float width) {
            this.width = width;
        }

        public float getHeight() {
            return this.height;
        }

        public void setHeight(float height) {
            this.height = height;
        }

        public float getOffset() {
            return this.offset;
        }

        public void setOffset(float offset) {
            this.offset = offset;
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void fromProto(Base.BaseTrackProto.BaseTrackBackgroundProto proto) {
            reset();
            this.name = proto.getName();
            this.offsetFactor = proto.getOffsetFactor();
            this.width = proto.getWidth();
            this.height = proto.getHeight();
            this.offset = proto.getOffset();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public Base.BaseTrackProto.BaseTrackBackgroundProto toProto() {
            Base.BaseTrackProto.BaseTrackBackgroundProto.Builder builder = Base.BaseTrackProto.BaseTrackBackgroundProto.newBuilder();
            builder.setName(this.name);
            builder.setOffsetFactor(this.offsetFactor);
            builder.setWidth(this.width);
            builder.setHeight(this.height);
            builder.setOffset(this.offset);
            return builder.build();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void reset() {
        }
    }
}

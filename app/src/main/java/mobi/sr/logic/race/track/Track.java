package mobi.sr.logic.race.track;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.enums.TrackType;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class Track implements ProtoConvertor<mobi.sr.common.proto.compiled.Track.TrackProto> {
    private float brakeDistance;
    private float distance;
    private float frequency;
    private String ground;
    private float lacunarity;
    private int octaveCount;
    private float persistence;
    private int baseId = 0;
    private float groundWidth = 12.0f;
    private float groundHeight = 12.0f;
    private float groundOffset = 7.55f;
    private float groundFriction = 1.0f;
    private TrackType type = TrackType.ASPHALT;
    private float groundStep = 1.0f;
    private float finishLineY1 = 7.0625f;
    private float finishLineY2 = 9.4375f;
    private List<Background> backgrounds = new ArrayList();

    public static Track valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            return valueOf(mobi.sr.common.proto.compiled.Track.TrackProto.parseFrom(data));
        } catch (InvalidProtocolBufferException e) {
            return null;
        }
    }

    public static Track valueOf(mobi.sr.common.proto.compiled.Track.TrackProto proto) {
        Track instance = new Track();
        instance.fromProto(proto);
        return instance;
    }

    public static Track newInstance(BaseTrack baseTrack, TimesOfDay timesOfDay) {
        Track instance = new Track();
        String dayPostfix = "";
        switch (timesOfDay) {
            case DAY:
                dayPostfix = "_day";
                break;
            case NIGHT:
                dayPostfix = "_night";
                break;
            case EVENING:
                dayPostfix = "_twilight";
                break;
            case MORNING:
                dayPostfix = "_morning";
                break;
        }
        String groundName = baseTrack.getGround();
        if (baseTrack.isAutoTimesOfDay()) {
            groundName = groundName.concat(dayPostfix);
        }
        instance.setBaseId(baseTrack.getBaseId());
        instance.setGround(groundName);
        instance.setGroundWidth(baseTrack.getGroundWidth());
        instance.setGroundHeight(baseTrack.getGroundHeight());
        instance.setGroundOffset(baseTrack.getGroundOffset());
        instance.setGroundFriction(baseTrack.getGroundFriction());
        instance.setGroundStep(baseTrack.getGroundStep());
        instance.setType(baseTrack.getType());
        List<BaseTrack.BaseTrackBackground> list = baseTrack.getBackgrounds();
        for (BaseTrack.BaseTrackBackground baseTrackBackground : list) {
            String backgroundName = baseTrackBackground.getName();
            if (baseTrack.isAutoTimesOfDay()) {
                backgroundName = backgroundName.concat(dayPostfix);
            }
            instance.addBackground(backgroundName, baseTrackBackground);
        }
        instance.setFrequency(baseTrack.getFrequency());
        instance.setOctaveCount(baseTrack.getOctaveCount());
        instance.setLacunarity(baseTrack.getLacunarity());
        instance.setPersistence(baseTrack.getPersistence());
        instance.setFinishLineY1(baseTrack.getFinishLineY1());
        instance.setFinishLineY2(baseTrack.getFinishLineY2());
        return instance;
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public float getDistance() {
        return this.distance;
    }

    public void setDistance(float distance) {
        this.distance = distance;
    }

    public float getBrakeDistance() {
        return this.brakeDistance;
    }

    public void setBrakeDistance(float brakeDistance) {
        this.brakeDistance = brakeDistance;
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

    public List<Background> getBackgrounds() {
        return this.backgrounds;
    }

    public void addBackground(String name, BaseTrack.BaseTrackBackground baseBackgoung) {
        Background background = new Background();
        background.setName(name);
        background.setOffsetFactor(baseBackgoung.getOffsetFactor());
        background.setWidth(baseBackgoung.getWidth());
        background.setHeight(baseBackgoung.getHeight());
        background.setOffset(baseBackgoung.getOffset());
        this.backgrounds.add(background);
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
    public void fromProto(mobi.sr.common.proto.compiled.Track.TrackProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        this.distance = proto.getDistance();
        this.brakeDistance = proto.getBrakeDistance();
        this.ground = proto.getGround();
        this.groundWidth = proto.getGroundWidth();
        this.groundHeight = proto.getGroundHeight();
        this.groundOffset = proto.getGroundOffset();
        this.groundFriction = proto.getGroundFriction();
        this.groundStep = proto.getGroundStep();
        this.type = TrackType.valueOf(proto.getType().toString());
        for (mobi.sr.common.proto.compiled.Track.TrackProto.BackgroundTrackProto backgroundProto : proto.getBackgroundsList()) {
            this.backgrounds.add(Background.newInstance(backgroundProto));
        }
        this.frequency = proto.getFrequency();
        this.octaveCount = proto.getOctaveCount();
        this.lacunarity = proto.getLacunarity();
        this.persistence = proto.getPersistence();
        this.finishLineY1 = proto.getFinishLineY1();
        this.finishLineY2 = proto.getFinishLineY2();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Track.TrackProto toProto() {
        mobi.sr.common.proto.compiled.Track.TrackProto.Builder builder = mobi.sr.common.proto.compiled.Track.TrackProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setDistance(this.distance);
        builder.setBrakeDistance(this.brakeDistance);
        builder.setGround(this.ground);
        builder.setGroundWidth(this.groundWidth);
        builder.setGroundHeight(this.groundHeight);
        builder.setGroundOffset(this.groundOffset);
        builder.setGroundFriction(this.groundFriction);
        builder.setGroundStep(this.groundStep);
        builder.setType(mobi.sr.common.proto.compiled.Track.TrackProto.TrackType.valueOf(this.type.toString()));
        for (Background background : this.backgrounds) {
            builder.addBackgrounds(background.toProto());
        }
        builder.setFrequency(this.frequency);
        builder.setOctaveCount(this.octaveCount);
        builder.setLacunarity(this.lacunarity);
        builder.setPersistence(this.persistence);
        builder.setFinishLineY1(this.finishLineY1);
        builder.setFinishLineY2(this.finishLineY2);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.backgrounds.clear();
    }

    public static class Background implements ProtoConvertor<mobi.sr.common.proto.compiled.Track.TrackProto.BackgroundTrackProto> {
        private float offsetFactor = 0.0f;
        private float width = 0.0f;
        private float height = 0.0f;
        private float offset = 0.0f;
        private String name = null;

        public static Background newInstance(mobi.sr.common.proto.compiled.Track.TrackProto.BackgroundTrackProto proto) {
            Background instance = new Background();
            instance.fromProto(proto);
            return instance;
        }

        public float getOffsetFactor() {
            return this.offsetFactor;
        }

        public void setOffsetFactor(float offsetFactor) {
            this.offsetFactor = offsetFactor;
        }

        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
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
        public void fromProto(mobi.sr.common.proto.compiled.Track.TrackProto.BackgroundTrackProto proto) {
            reset();
            this.name = proto.getName();
            this.offsetFactor = proto.getOffsetFactor();
            this.width = proto.getWidth();
            this.height = proto.getHeight();
            this.offset = proto.getOffset();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public mobi.sr.common.proto.compiled.Track.TrackProto.BackgroundTrackProto toProto() {
            mobi.sr.common.proto.compiled.Track.TrackProto.BackgroundTrackProto.Builder builder = mobi.sr.common.proto.compiled.Track.TrackProto.BackgroundTrackProto.newBuilder();
            builder.setName(this.name);
            builder.setOffsetFactor(this.offsetFactor);
            builder.setWidth(this.width);
            builder.setHeight(this.height);
            builder.setOffset(this.offset);
            return builder.build();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void reset() {
            this.name = null;
            this.offsetFactor = 0.0f;
        }
    }
}

package mobi.sr.game.ground;

import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.logic.race.track.Track;

/* JADX INFO: loaded from: classes3.dex */
public class TrackGroundInfo {
    private String fileNameGround;
    private Track track;
    private static final String TAG = TrackGround.class.getSimpleName();
    private final Array<BackgroundInfo> backgrounds = new Array<>();

    private TrackGroundInfo() {
    }

    public static TrackGroundInfo create(Track track) {
        if (track == null) {
            throw new IllegalArgumentException("track cannot be null");
        }
        TrackGroundInfo instance = new TrackGroundInfo();
        instance.track = track;
        instance.fileNameGround = findTrackImage(track.getGround());
        for (Track.Background background : track.getBackgrounds()) {
            String fileName = findTrackImage(background.getName());
            if (fileName != null) {
                BackgroundInfo backgroundInfo = new BackgroundInfo();
                backgroundInfo.setFileName(fileName);
                backgroundInfo.setWorldWidth(background.getWidth());
                backgroundInfo.setWorldHeight(background.getHeight());
                backgroundInfo.setWorldOffsetTop(background.getOffset());
                backgroundInfo.setWorldOffsetXFactor(background.getOffsetFactor());
                instance.backgrounds.add(backgroundInfo);
            }
        }
        return instance;
    }

    private static String findTrackImage(String name) {
        if (name == null) {
            return null;
        }
        String trimName = name.trim();
        if (trimName.isEmpty()) {
            return null;
        }
        String fileNamePng = "images/tracks/" + trimName + ".png";
        String fileNameJpg = "images/tracks/" + trimName + ".jpg";
        String fileNameAjpg = "images/tracks/" + trimName + ".a.jpg";
        String fileNameKtx = "images/tracks/" + trimName + ".ktx";
        SRGame game = SRGame.getInstance();
        if (!game.resolve(fileNamePng).exists()) {
            if (game.resolve(fileNameAjpg).exists()) {
                return fileNameAjpg;
            }
            if (game.resolve(fileNameJpg).exists()) {
                return fileNameJpg;
            }
            if (game.resolve(fileNameKtx).exists()) {
                return fileNameKtx;
            }
            return null;
        }
        return fileNamePng;
    }

    public boolean isGroundExists() {
        return this.fileNameGround != null;
    }

    public String getFileNameGround() {
        return this.fileNameGround;
    }

    public BackgroundInfo getBackground(int index) {
        return this.backgrounds.get(index);
    }

    public int getBackgroundsSize() {
        return this.backgrounds.size;
    }

    public Track getTrack() {
        return this.track;
    }

    public static class BackgroundInfo {
        private String fileName;
        private float worldHeight;
        private float worldOffsetTop;
        private float worldOffsetXFactor;
        private float worldWidth;

        private BackgroundInfo() {
            this.fileName = null;
            this.worldWidth = 0.0f;
            this.worldHeight = 0.0f;
            this.worldOffsetXFactor = 0.0f;
            this.worldOffsetTop = 0.0f;
        }

        public String getFileName() {
            return this.fileName;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public float getWorldWidth() {
            return this.worldWidth;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setWorldWidth(float worldWidth) {
            this.worldWidth = worldWidth;
        }

        public float getWorldHeight() {
            return this.worldHeight;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setWorldHeight(float worldHeight) {
            this.worldHeight = worldHeight;
        }

        public float getWorldOffsetXFactor() {
            return this.worldOffsetXFactor;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setWorldOffsetXFactor(float worldOffsetXFactor) {
            this.worldOffsetXFactor = worldOffsetXFactor;
        }

        public float getWorldOffsetTop() {
            return this.worldOffsetTop;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setWorldOffsetTop(float worldOffsetTop) {
            this.worldOffsetTop = worldOffsetTop;
        }
    }
}

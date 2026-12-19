package mobi.sr.game;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetErrorListener;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.I18NBundleLoader;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.I18NBundle;
import com.vk.sdk.api.VKApiConst;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.IDataListener;
import mobi.square.common.net.Pack;
import mobi.square.common.net.connector.Connector;
import mobi.square.common.net.connector.IConnectorListener;
import mobi.square.common.social.SocialType;
import mobi.square.lifecycle.GameBase;
import mobi.square.lifecycle.ScreenBase;
import mobi.square.net.GdxConnectionListener;
import mobi.square.net.IGdxConnectionListener;
import mobi.square.res.AssetException;
import mobi.square.res.DistanceFieldFontLoader;
import mobi.square.res.RequiredAssets;
import mobi.square.res.Resource;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.game.audio.music.SRMusic;
import mobi.sr.game.audio.music.action.SRMusicActions;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.audio.sound.SRSoundMock;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.game.car.render.DecalBatch;
import mobi.sr.game.car.render.effects.EngineSmokeEffect;
import mobi.sr.game.car.render.effects.PointSmokeEffect;
import mobi.sr.game.car.render.effects.SparkEffect;
import mobi.sr.game.car.render.effects.TraceTreadEffect;
import mobi.sr.game.car.render.effects.WheelDirtEffect;
import mobi.sr.game.car.render.effects.WheelDustEffect;
import mobi.sr.game.car.render.effects.WheelSmokeEffect;
import mobi.sr.game.console.SRConsole;
import mobi.sr.game.event.GameStateEvent;
import mobi.sr.game.event.SettingsEvent;
import mobi.sr.game.graphics.MultiTextureBatch;
import mobi.sr.game.graphics.OnGLThread;
import mobi.sr.game.lobby.OnlineController;
import mobi.sr.game.logic.GameController;
import mobi.sr.game.platform.v2.IPlatformApi;
import mobi.sr.game.platform.v2.social.IPlatformSocialApi;
import mobi.sr.game.platform.v2.social.SocialData;
import mobi.sr.game.res.AssetCache;
import mobi.sr.game.res.SRBaseAssets;
import mobi.sr.game.res.SRResource;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.res.TextureFileCache;
import mobi.sr.game.screens.DeadScreen;
import mobi.sr.game.screens.LoadingScreen;
import mobi.sr.game.screens.LoginScreen;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.help.TutorialManager;
import mobi.sr.game.ui.utils.FrameBufferManager;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.loader.ILoadingResultHandler;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.chat.Chat;
import mobi.sr.logic.chat.ChatMessage;
import mobi.sr.logic.chat.ChatRoom;
import mobi.sr.logic.chat.ChatRoomType;
import mobi.sr.logic.chat.IChatRoomListener;
import mobi.sr.logic.items.base.BaseTools;
import mobi.sr.logic.items.wrappers.Tools;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;
import net.engio.mbassy.bus.MBassador;
import net.engio.mbassy.bus.config.BusConfiguration;
import net.engio.mbassy.bus.config.Feature;
import net.engio.mbassy.bus.error.IPublicationErrorHandler;
import net.engio.mbassy.bus.error.PublicationError;

/* JADX INFO: loaded from: classes3.dex */
public class SRGame extends GameBase implements IGdxConnectionListener, IChatRoomListener, FileHandleResolver {
    private static AssetDescriptor<I18NBundle> I18N_HELP_TOPICS = null;
    private static AssetDescriptor<I18NBundle> I18N_NAMES = null;
    private static AssetDescriptor<I18NBundle> I18N_STRINGS = null;
    private static final String INVITED_BY_KEY = "invitedBy";
    private AssetCache assetCache;
    private TextureAtlas atlasBase;
    private TextureAtlas atlasCommon;
    private TextureAtlas atlasCommonAnim;
    private TextureAtlas atlasEffects;
    private TextureAtlas atlasUpgrade;
    private TextureAtlas atlasUpgradeIcons;
    private RequiredAssets baseRequiredAssets;
    private I18NBundle baseStrings;
    private MBassador bus;
    private DistanceFieldFont centurygothicregular;
    private Array<IChatCounterListener> chatCounterListeners;
    private Connector connector;
    private SRConsole console;
    private GameController controller;
    private DecalBatch decalBatch;
    private int drawCalls;
    private Texture emptyShaderTexture;
    private I18NBundle errors;
    private BitmapFont fontDejavu;
    private DistanceFieldFont fontNeuropol;
    private DistanceFieldFont fontTahoma;
    private DistanceFieldFont fontTickingTimeBombbb;
    private FrameBuffer frameBuffer1024x512;
    private I18NBundle helpTopics;
    private static SRGame instance;
    private boolean loaded;
    private LoadingScreen loadingScreen;
    private MultiTextureBatch multiTextureBatch;
    private SRMusic musicMain;
    private String musicMainName;
    private SRMusic musicRace;
    private String musicRaceName;
    private float musicVolume;
    private Array<SRMusic> musicsUpdate;
    private I18NBundle names;
    private final IPlatformApi platformApi;
    private Preferences prefs;
    private SRResource resource;
    private DistanceFieldFont sairaextracondencedregular;
    private DistanceFieldFont sairaextracondensedsemibold;
    private SRScreenBase screen;
    private ShaderProgram shaderAjpg;
    private ShaderProgram shaderBlink;
    private ShaderProgram shaderCDecal;
    private ShaderProgram shaderCar;
    private ShaderProgram shaderCarScreen;
    private ShaderProgram shaderCutMask;
    private ShaderProgram shaderDecal;
    private ShaderProgram shaderDefault;
    private ShaderProgram shaderGray;
    private ShaderProgram shaderInvMask;
    private ShaderProgram shaderLoading;
    private ShaderProgram shaderMask;
    private ShaderProgram shaderRadialCut;
    private ShaderProgram shaderRadialCutRich;
    private ShaderProgram shaderRims;
    private ShaderProgram shaderScreen;
    private ShaderProgram shaderTires;
    private ShaderProgram shaderTiresShadow;
    private Skin skin;
    private float soundVolume;
    private I18NBundle strings;
    private TextureFileCache textureFileCache;
    private Preferences userPrefs;
    private PolygonBatch wheelBatch;
    private static final String TAG = SRGame.class.getSimpleName();
    public static final Locale LOCALE_RU = new Locale("ru");
    public static final Locale LOCALE_EN = new Locale("en");
    public static final Locale LOCALE_UA = new Locale("ua");
    private FrameBufferManager fboManager = new FrameBufferManager();
    private boolean effects = true;
    private boolean tiresSound = true;
    private boolean cameraFluctuationEnabled = true;
    private boolean accelerometerEnabled = true;
    private boolean keepScreenOn = false;
    private TransmissionBlock.TransmissionMode transmissionMode = TransmissionBlock.TransmissionMode.AUTOMAT;
    private boolean transmissionSelected = false;
    private String lang = "RU";
    private boolean isNeedInventoryUpdate = true;
    private int fbCounter = 0;
    private final FileHandleResolver resolver = new FileHandleResolver() { // from class: mobi.sr.game.SRGame.1
        @Override // com.badlogic.gdx.assets.loaders.FileHandleResolver
        public FileHandle resolve(String fileName) {
            FileHandle handle;
            if (fileName.startsWith(SRConfig.ASSET_EXT_DIR) || fileName.startsWith("/assets_ext")) {
                handle = Gdx.files.local(fileName);
            } else {
                handle = Gdx.files.local(SRConfig.ASSET_EXT_DIR).child(fileName);
            }
            if (!handle.exists()) {
                if ((fileName.startsWith("i18n") || fileName.startsWith("shaders")) && SRGame.findStartWith(handle.parent(), handle.name())) {
                    return handle;
                }
                FileHandle handle2 = Gdx.files.internal(fileName);
                return handle2;
            }
            return handle;
        }
    };

    public interface IChatCounterListener {
        void onChange(ChatRoomType chatRoomType, int i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean findStartWith(FileHandle dir, String name) {
        for (FileHandle handle : dir.list()) {
            if (handle.name().startsWith(name)) {
                return true;
            }
        }
        return false;
    }

    public SRGame(IPlatformApi platformApi) {
        if (platformApi == null) {
            throw new IllegalArgumentException("platformApi cannot be null");
        }
        this.platformApi = platformApi;
        this.bus = new MBassador(new BusConfiguration().addFeature(Feature.SyncPubSub.Default()).addFeature(Feature.AsynchronousHandlerInvocation.Default()).addFeature(Feature.AsynchronousMessageDispatch.Default()).addPublicationErrorHandler(new IPublicationErrorHandler() { // from class: mobi.sr.game.SRGame.2
            @Override // net.engio.mbassy.bus.error.IPublicationErrorHandler
            public void handleError(PublicationError error) {
                error.getCause().printStackTrace();
            }
        }));
        WorldManager.getInstance(true);
        WorldManager.getInstance().setBus(this.bus);
        WorldManager.getInstance().setAlwaysContinuousRendering(false);
    }

    public static SRGame getInstance() {
        return instance;
    }

    public MBassador getGlobalBus() {
        return this.bus;
    }

    public FrameBufferManager getFboManager() {
        return this.fboManager;
    }

    private void deleteDataCacheV1() {
        try {
            FileHandle handleDataCacheV1 = Gdx.files.local("data_cache_v1");
            if (handleDataCacheV1.exists()) {
                handleDataCacheV1.deleteDirectory();
            }
        } catch (Exception ex) {
            Gdx.app.error(TAG, "deleteDataCacheV1", ex);
        }
    }

    @Override // mobi.square.lifecycle.GameBase, com.badlogic.gdx.ApplicationListener
    public void create() {
        ShaderProgram.pedantic = false;
        super.create();
        instance = this;
        Gdx.input.setCatchBackKey(true);
        Gdx.input.setCatchMenuKey(true);
        String lang = Locale.getDefault().getLanguage();
        if (lang.equals(LOCALE_EN.getLanguage())) {
            this.lang = "EN";
        } else {
            this.lang = "RU";
        }
        this.console = new SRConsole();
        this.prefs = Gdx.app.getPreferences(SRConfig.PREFS_NAME);
        if (this.prefs != null) {
            this.soundVolume = this.prefs.getFloat("soundVolume", 0.8f);
            this.musicVolume = this.prefs.getFloat("musicVolume", 0.5f);
            this.effects = this.prefs.getBoolean("effects", true);
            this.tiresSound = this.prefs.getBoolean("tiresSound", true);
            this.accelerometerEnabled = this.prefs.getBoolean("accelerometer", false);
            this.cameraFluctuationEnabled = this.prefs.getBoolean("cameraFluctuation", true);
            this.keepScreenOn = this.prefs.getBoolean("keepScreenOn", false);
            if (getPlatformApi().getPlatformSystemApi().isKeepScreenOnAvailable()) {
                getPlatformApi().getPlatformSystemApi().setKeepScreenOn(this.keepScreenOn);
            }
            this.transmissionMode = TransmissionBlock.TransmissionMode.valueOf(this.prefs.getString("transmission", TransmissionBlock.TransmissionMode.AUTOMAT.toString()));
            this.transmissionSelected = this.prefs.getBoolean("transmissionSelected", false);
            if (this.prefs.contains(VKApiConst.LANG)) {
                this.lang = this.prefs.getString(VKApiConst.LANG);
            }
        } else {
            this.soundVolume = 0.8f;
            this.musicVolume = 0.5f;
            this.effects = true;
            this.tiresSound = true;
            this.transmissionMode = TransmissionBlock.TransmissionMode.AUTOMAT;
            this.transmissionSelected = this.prefs.getBoolean("transmissionSelected", false);
        }
        this.musicMainName = (String) SRUtils.getRandomItem(SRSounds.MUSICS_MAIN);
        this.musicRaceName = (String) SRUtils.getRandomItem(SRSounds.MUSICS_RACE);
        this.userPrefs = null;
        this.resource = new SRResource(this.resolver);
        this.resource.setErrorListener(new AssetErrorListener() { // from class: mobi.sr.game.SRGame.3
            @Override // com.badlogic.gdx.assets.AssetErrorListener
            public void error(AssetDescriptor asset, Throwable throwable) {
                if (SRGame.this.screen != null) {
                    SRGame.this.screen.handleAssetError(asset, new AssetException(throwable));
                    return;
                }
                throw new GdxRuntimeException(throwable);
            }
        });
        this.assetCache = new AssetCache(this.resource);
        this.assetCache.setMaxAssetCached(64);
        this.textureFileCache = new TextureFileCache(16, 128);
        this.emptyShaderTexture = new Texture(1, 1, Pixmap.Format.RGB888);
        this.frameBuffer1024x512 = newFrameBuffer(Pixmap.Format.RGBA8888, 800, 328);
        this.multiTextureBatch = new MultiTextureBatch(16);
        this.chatCounterListeners = new Array<>();
        updateLang();
        SRKeymap.getInstance().load(this.prefs, (I18NBundle) this.resource.get(SRBaseAssets.I18N_DEFAULT_KEYMAP));
        this.baseRequiredAssets = new RequiredAssets();
        fillBaseRequiredAssets();
        this.resource.loadSync(this.baseRequiredAssets);
        fillRequiredAssets();
        this.loaded = false;
        this.musicsUpdate = new Array<>();
        this.connector = new Connector(SRConfig.getServerAddress(), SRConfig.getServerPort());
        GdxConnectionListener listener = new GdxConnectionListener(this);
        this.connector.addListener((IConnectorListener) listener);
        this.connector.addListener((IDataListener) listener);
        WorldManager.getInstance().setConnector(this.connector);
        deleteDataCacheV1();
        if (SRParams.getInvitedBy() != null) {
            String invitedBy = SRParams.getInvitedBy();
            SRParams.setInvitedBy(null);
            saveInvitedBy(invitedBy);
        }
        loadGame();
        WorldManager.getInstance().start();
    }

    public void updateLang() {
        I18NBundle.setExceptionOnMissingKey(false);
        this.baseStrings = null;
        this.strings = null;
        this.names = null;
        this.errors = null;
        if (this.lang.equals("EN")) {
            setLocale(LOCALE_EN);
            System.out.println("Change locale " + this.lang);
        } else {
            setLocale(LOCALE_RU);
            System.out.println("Change locale " + this.lang);
        }
        Locale locale = getLocale();
        if (this.resource.isLoaded("i18n/errors")) {
            this.resource.unload("i18n/errors");
        }
        if (this.resource.isLoaded("i18n/base_strings")) {
            this.resource.unload("i18n/base_strings");
        }
        AssetDescriptor<I18NBundle> errorAsset = Resource.newAsset(SRBaseAssets.I18N_ERROR, new I18NBundleLoader.I18NBundleParameter(locale));
        AssetDescriptor<I18NBundle> baseAsset = Resource.newAsset(SRBaseAssets.I18N_BASE_STRINGS, new I18NBundleLoader.I18NBundleParameter(locale));
        AssetDescriptor<I18NBundle> defaultKeymapAsset = Resource.newAsset(SRBaseAssets.I18N_DEFAULT_KEYMAP, new I18NBundleLoader.I18NBundleParameter(locale));
        RequiredAssets assets = new RequiredAssets();
        assets.addRequiredAsset(errorAsset);
        assets.addRequiredAsset(baseAsset);
        assets.addRequiredAsset(defaultKeymapAsset);
        this.resource.loadSync(assets);
    }

    public void updateLangAssets() {
        Locale locale = getLocale();
        if (this.resource.isLoaded("i18n/strings")) {
            this.resource.unload("i18n/strings");
        }
        if (this.resource.isLoaded("i18n/names")) {
            this.resource.unload("i18n/names");
        }
        I18N_STRINGS = Resource.newAsset("i18n/strings", I18NBundle.class);
        I18N_NAMES = Resource.newAsset("i18n/names", I18NBundle.class);
        I18N_HELP_TOPICS = Resource.newAsset("i18n/help", I18NBundle.class);
        AssetDescriptor<I18NBundle> stringAsset = Resource.newAsset(I18N_STRINGS, new I18NBundleLoader.I18NBundleParameter(locale));
        AssetDescriptor<I18NBundle> namesAsset = Resource.newAsset(I18N_NAMES, new I18NBundleLoader.I18NBundleParameter(locale));
        AssetDescriptor<I18NBundle> helpTopicsAsset = Resource.newAsset(I18N_HELP_TOPICS, new I18NBundleLoader.I18NBundleParameter(locale));
        RequiredAssets assets = new RequiredAssets();
        assets.addRequiredAsset(stringAsset);
        assets.addRequiredAsset(namesAsset);
        assets.addRequiredAsset(helpTopicsAsset);
        this.resource.loadSync(assets);
    }

    private void unloadLang() {
        if (this.resource.isLoaded("i18n/errors")) {
            this.resource.unload("i18n/errors");
        }
        if (this.resource.isLoaded("i18n/base_strings")) {
            this.resource.unload("i18n/base_strings");
        }
        if (this.resource.isLoaded("i18n/strings")) {
            this.resource.unload("i18n/strings");
        }
        if (this.resource.isLoaded("i18n/names")) {
            this.resource.unload("i18n/names");
        }
        if (this.resource.isLoaded("i18n/help")) {
            this.resource.unload("i18n/help");
        }
    }

    public void loadGame() {
        this.loadingScreen = new LoadingScreen(this);
        final LoginScreen firstScreen = new LoginScreen(this);
        this.loadingScreen.loadGame(this, firstScreen, new ILoadingResultHandler() { // from class: mobi.sr.game.SRGame.4
            @Override // mobi.sr.game.utils.loader.ILoadingResultHandler
            public void onSuccess() {
                SRGame.this.loaded = true;
                SRGame.this.updateLangAssets();
                TutorialManager.getInstance().loadTutorialsConfigurations();
                firstScreen.init();
                SRGame.this.setScreen(firstScreen);
            }

            @Override // mobi.sr.game.utils.loader.ILoadingResultHandler
            public void onFailed(Exception ex) {
                Gdx.app.exit();
            }

            @Override // mobi.sr.game.utils.loader.ILoadingResultHandler
            public void onCancelled() {
                Gdx.app.exit();
            }
        });
        setScreen(this.loadingScreen);
    }

    private void fillBaseRequiredAssets() {
        this.baseRequiredAssets.addRequiredAsset(SRBaseAssets.ATLAS_BASE);
        this.baseRequiredAssets.addRequiredAsset(SRBaseAssets.TEXTURE_LOADING_BG);
        this.baseRequiredAssets.addRequiredAsset(SRBaseAssets.FONT_TAHOMA);
        this.baseRequiredAssets.addRequiredAsset(SRBaseAssets.FONT_NEUROPOL);
        this.baseRequiredAssets.addRequiredAsset(SRBaseAssets.SOUND_BUTTON_CLICK);
        this.baseRequiredAssets.addRequiredAsset(SRBaseAssets.SOUND_SHOW_USUAL_WINDOW);
        this.baseRequiredAssets.addRequiredAsset(SRBaseAssets.SOUND_SHOW_ERROR_WINDOW);
        this.baseRequiredAssets.addRequiredAsset(SRBaseAssets.SKIN);
        if (this.musicMainName != null) {
            addRequiredAsset(Resource.newAsset(this.musicMainName, SRMusic.class));
        }
        if (this.musicRaceName != null) {
            addRequiredAsset(Resource.newAsset(this.musicRaceName, SRMusic.class));
        }
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset(SRSounds.NOTIFY_SHOW, SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset(SRSounds.NOTIFY_HIDE, SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset(SRSounds.LEVEL_UP, SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset(SRSounds.NEW_CHAT_MESSAGE, SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/bov1" + (SRConfig.IOS ? ".mp3" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/bov2" + (SRConfig.IOS ? ".mp3" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/engine_start0" + (SRConfig.IOS ? ".mp3" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/engine_start1" + (SRConfig.IOS ? ".mp3" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/exhaust_shot1" + (SRConfig.IOS ? ".mp3" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/exhaust_shot2" + (SRConfig.IOS ? ".mp3" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/exhaust_shot3" + (SRConfig.IOS ? ".mp3" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/gear_change" + (SRConfig.IOS ? ".mp3" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/turbo" + (SRConfig.IOS ? ".wav" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/tires" + (SRConfig.IOS ? ".wav" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/engine/normal" + (SRConfig.IOS ? ".wav" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("sounds/car/engine/muffler" + (SRConfig.IOS ? ".wav" : ".ogg"), SRSound.class));
        this.baseRequiredAssets.addRequiredAsset(Resource.newAsset("shaders/loading.glsl", ShaderProgram.class));
    }

    private void fillRequiredAssets() {
        addRequiredAsset(Resource.newAsset("atlas/Common.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/CommonAnim.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/Upgrade.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/UpgradeIcons.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/Effects.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("fonts/tickingtimebombbb.fnt", DistanceFieldFont.class, new DistanceFieldFontLoader.DistanceFieldFontParameter(4.5f)));
        addRequiredAsset(Resource.newAsset("fonts/SairaExtraCondensed-Regular.fnt", DistanceFieldFont.class, new DistanceFieldFontLoader.DistanceFieldFontParameter(4.5f)));
        addRequiredAsset(Resource.newAsset("fonts/sairaextracondensedsemibold.fnt", DistanceFieldFont.class, new DistanceFieldFontLoader.DistanceFieldFontParameter(4.5f)));
        addRequiredAsset(Resource.newAsset("fonts/centurygothicregular.fnt", DistanceFieldFont.class, new DistanceFieldFontLoader.DistanceFieldFontParameter(4.5f)));
        addRequiredAsset(Resource.newAsset("fonts/dejavu.fnt", BitmapFont.class));
        addRequiredAsset(Resource.newAsset("shaders/default.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/car.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/gray.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/decal.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/tires.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/mask.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/invmask.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/screen.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/ajpg.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/blink.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/carscreen.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/rims.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/tiresShadow.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/cutmask.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/radialCut.glsl", ShaderProgram.class));
        addRequiredAsset(Resource.newAsset("shaders/radialCutRich.glsl", ShaderProgram.class));
    }

    @Override // mobi.square.lifecycle.GameBase
    public void render(float delta) {
        this.textureFileCache.update();
        this.resource.update();
        Array<SRMusic> musicsUpdate = this.musicsUpdate;
        musicsUpdate.size = 0;
        this.resource.getAll(SRMusic.class, musicsUpdate);
        int size = musicsUpdate.size;
        for (int i = 0; i < size; i++) {
            musicsUpdate.get(i).act(delta);
        }
        super.render(delta);
    }

    @Override // com.badlogic.gdx.Game, com.badlogic.gdx.ApplicationListener
    public void resize(int width, int height) {
        super.resize(width, height);
    }

    public static void resetEffectsSprites() {
        WheelDustEffect.clearSprite();
        PointSmokeEffect.clearSprite();
        SparkEffect.clearSprite();
        EngineSmokeEffect.clearSprite();
        WheelDirtEffect.clearSprite();
        WheelSmokeEffect.clearSprite();
        TraceTreadEffect.clearSprite();
    }

    @Override // com.badlogic.gdx.Game, com.badlogic.gdx.ApplicationListener
    public void dispose() {
        super.dispose();
        System.err.println("SRGame disposed >>>");
        resetEffectsSprites();
        if (this.screen != null) {
            this.screen.dispose();
            this.resource.unload(this.screen);
            if (this.screen == this.loadingScreen) {
                this.loadingScreen = null;
            }
            this.screen = null;
        }
        if (this.loadingScreen != null) {
            this.loadingScreen.dispose();
            this.resource.unload(this.loadingScreen);
            this.loadingScreen = null;
        }
        if (this.assetCache != null) {
            this.assetCache.dispose();
            this.assetCache = null;
        }
        if (this.loaded) {
            this.loaded = false;
            this.resource.unload(this);
        }
        this.resource.unload(this.baseRequiredAssets);
        unloadLang();
        if (this.resource != null) {
            this.resource.dispose();
            this.resource = null;
        }
        if (this.emptyShaderTexture != null) {
            this.emptyShaderTexture.dispose();
            this.emptyShaderTexture = null;
        }
        if (this.frameBuffer1024x512 != null) {
            disposeFrameBuffer(this.frameBuffer1024x512);
            this.frameBuffer1024x512 = null;
        }
        if (this.multiTextureBatch != null) {
            this.multiTextureBatch.dispose();
            this.multiTextureBatch = null;
        }
        if (this.decalBatch != null) {
            this.decalBatch.dispose();
            this.decalBatch = null;
        }
        if (this.textureFileCache != null) {
            this.textureFileCache.dispose();
            this.textureFileCache = null;
        }
        clearAssetCacheLinks();
    }

    @Override // com.badlogic.gdx.Game, com.badlogic.gdx.ApplicationListener
    public void pause() {
        super.pause();
        clearAssetCacheLinks();
        WorldManager.getInstance().stop();
        getGlobalBus().post(new GameStateEvent(GameStateEvent.State.PAUSED)).now();
    }

    @Override // com.badlogic.gdx.Game, com.badlogic.gdx.ApplicationListener
    public void resume() {
        super.resume();
        WorldManager.getInstance().start();
        getGlobalBus().post(new GameStateEvent(GameStateEvent.State.RESUMED)).now();
    }

    private void clearAssetCacheLinks() {
        this.baseStrings = null;
        this.strings = null;
        this.names = null;
        this.errors = null;
        this.atlasBase = null;
        this.atlasCommon = null;
        this.atlasCommonAnim = null;
        this.atlasUpgrade = null;
        this.atlasUpgradeIcons = null;
        this.atlasEffects = null;
        this.shaderDefault = null;
        this.shaderCar = null;
        this.shaderDecal = null;
        this.shaderCDecal = null;
        this.shaderTires = null;
        this.shaderGray = null;
        this.shaderMask = null;
        this.shaderScreen = null;
        this.shaderAjpg = null;
        this.fontTahoma = null;
        this.fontNeuropol = null;
        this.fontDejavu = null;
        this.fontTickingTimeBombbb = null;
        this.sairaextracondencedregular = null;
        this.sairaextracondensedsemibold = null;
        this.centurygothicregular = null;
        this.musicMain = null;
        this.musicRace = null;
    }

    public void showDeadScreen(Exception ex) {
        loadScreen(new DeadScreen(this, ex));
    }

    @Override // com.badlogic.gdx.assets.loaders.FileHandleResolver
    public FileHandle resolve(String fileName) {
        return this.resolver.resolve(fileName);
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onConnected() {
        Gdx.app.debug(TAG, "onConnected");
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onError(Exception e) {
        Gdx.app.debug(TAG, "onError");
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onReceive(Pack pack) {
        try {
            int method = pack.getMethod();
            if (method == Methods.onNewMail.getId()) {
                this.controller.handleOnNewMail(pack);
            } else if (method == Methods.onNewChatMessage.getId()) {
                this.controller.handleOnNewChatMessage(pack);
            } else if (method == Methods.onDeleteChatMessage.getId()) {
                this.controller.handleOnDeleteChatMessage(pack);
            } else if (method == Methods.onTournamentSchedule.getId()) {
                this.controller.handleOnTournamentSchedule(pack);
            } else if (method == Methods.onTournamentStart.getId()) {
                this.controller.handleOnTournamentStart(pack);
            } else if (method == Methods.onTournamentFinish.getId()) {
                this.controller.handleOnTournamentFinish(pack);
            } else if (method == Methods.onTopPlaceChanged.getId()) {
                this.controller.handleOnTopPlaceChanged(pack);
            } else if (method == Methods.onTopRatingChanged.getId()) {
                this.controller.handleOnTopRatingChanged(pack);
            } else if (method == Methods.onLevelUp.getId()) {
                this.controller.handleOnLevelUp(pack);
            } else if (method == Methods.onChatRace.getId()) {
                this.controller.handleOnChatRace(pack);
            } else if (method == Methods.onShutdown.getId()) {
                this.controller.handleOnServerShutdown(pack);
            } else if (method == Methods.onLobbyEvent.getId()) {
                this.controller.getOnlineController().handleLobbyEventPack(pack);
            } else if (method == Methods.onOnlineRaceEvent.getId()) {
                this.controller.getOnlineController().handleRaceEventPack(pack);
            }
        } catch (GameException ex) {
            if (this.screen != null) {
                this.screen.handleException(ex);
            }
        } catch (Exception ex2) {
            if (this.screen != null) {
                this.screen.handleException(ex2);
            }
        }
    }

    @Override // mobi.square.net.IGdxConnectionListener
    public void onDisconnected() {
        Gdx.app.debug(TAG, "onDisconnected");
    }

    public void switchMusicMain() {
        SRMusic musicMain = getMusicMain();
        SRMusic musicRace = getMusicRace();
        if (musicRace != null && musicRace.isPlaying()) {
            stopMusicRace();
        }
        if (musicMain != null && !musicMain.isPlaying()) {
            musicMain.clearActions();
            musicMain.play();
            musicMain.setLooping(true);
            musicMain.setVolume(0.0f);
            musicMain.addAction(SRMusicActions.volumeTo(1.0f, 3.0f, Interpolation.linear));
        }
    }

    public void switchMusicRace() {
        SRMusic musicMain = getMusicMain();
        if (musicMain != null && musicMain.isPlaying()) {
            musicMain.clearActions();
            musicMain.addAction(SRMusicActions.sequence(SRMusicActions.volumeTo(0.0f, 3.0f, Interpolation.linear), SRMusicActions.pause()));
        }
    }

    public void stopMusicRace() {
        SRMusic musicRace = getInstance().getMusicRace();
        if (musicRace != null && musicRace.isPlaying()) {
            musicRace.clearActions();
            musicRace.addAction(SRMusicActions.sequence(SRMusicActions.volumeTo(0.0f, 3.0f, Interpolation.linear), SRMusicActions.pause()));
        }
    }

    public SRConsole getConsole() {
        return this.console;
    }

    public Preferences getUserPrefs() {
        return this.userPrefs;
    }

    public Preferences getPrefs() {
        return this.prefs;
    }

    @Override // mobi.square.lifecycle.GameBase
    public SRResource getResource() {
        return this.resource;
    }

    public <T> T getAsset(AssetDescriptor<T> assetDescriptor) {
        if (assetDescriptor == null) {
            return null;
        }
        return (T) this.resource.get(assetDescriptor.fileName, assetDescriptor.type);
    }

    public Texture getTexture(String name) {
        return (Texture) this.resource.get(name, Texture.class);
    }

    public TextureAtlas getAtlas(String name) {
        return (TextureAtlas) this.resource.get(name, TextureAtlas.class);
    }

    public TextureAtlas getAtlasByName(String name) {
        return (TextureAtlas) this.resource.get("atlas/" + name + ".pack", TextureAtlas.class);
    }

    public SRSound getSound(String name) {
        SRSound sound = (SRSound) this.resource.get(name, SRSound.class);
        if (sound == null) {
            Gdx.app.debug(TAG, String.format("getSound: sound \"%s\" not loaded!", name));
            return new SRSoundMock(name);
        }
        return sound;
    }

    public SRMusic getMusic(String name) {
        SRMusic music = (SRMusic) this.resource.get(name, SRMusic.class);
        return music;
    }

    public Texture getEmptyShaderTexture() {
        return this.emptyShaderTexture;
    }

    public FrameBuffer getFrameBuffer1024x512() {
        return this.frameBuffer1024x512;
    }

    public MultiTextureBatch getMultiTextureBatch() {
        return this.multiTextureBatch;
    }

    public DecalBatch getDecalBatch() {
        if (this.decalBatch == null) {
            this.decalBatch = new DecalBatch();
        }
        return this.decalBatch;
    }

    public PolygonBatch getWheelBatch() {
        if (this.wheelBatch == null) {
            this.wheelBatch = new PolygonBatch();
            this.wheelBatch.setShader(getInstance().getShaderDefault());
        }
        return this.wheelBatch;
    }

    public AssetCache getAssetCache() {
        return this.assetCache;
    }

    public TextureFileCache getAvatarTextureCache() {
        return this.textureFileCache;
    }

    public TextureFileCache.CachedTexture newCachedTexture(String key, byte[] data) {
        return this.textureFileCache.newTexture(key, data);
    }

    @OnGLThread
    public TextureFileCache.CachedTexture getCachedTexture(String key) {
        return this.textureFileCache.getTexture(key);
    }

    public void putCachedTextureData(String key, byte[] data) {
        this.textureFileCache.putData(key, data);
    }

    public Skin getSkin() {
        if (this.skin == null) {
            this.skin = (Skin) getAsset(SRBaseAssets.SKIN);
        }
        return this.skin;
    }

    public TextureAtlas getAtlasBase() {
        if (this.atlasBase == null) {
            this.atlasBase = (TextureAtlas) this.resource.get("atlas/Base.pack");
        }
        return this.atlasBase;
    }

    public TextureAtlas getAtlasCommon() {
        if (this.atlasCommon == null) {
            this.atlasCommon = (TextureAtlas) this.resource.get("atlas/Common.pack");
        }
        return this.atlasCommon;
    }

    public TextureAtlas getAtlasCommonAnim() {
        if (this.atlasCommonAnim == null) {
            this.atlasCommonAnim = (TextureAtlas) this.resource.get("atlas/CommonAnim.pack");
        }
        return this.atlasCommonAnim;
    }

    public TextureAtlas getAtlasUpgrade() {
        if (this.atlasUpgrade == null) {
            this.atlasUpgrade = (TextureAtlas) this.resource.get("atlas/Upgrade.pack");
        }
        return this.atlasUpgrade;
    }

    public TextureAtlas getAtlasUpgradeIcons() {
        if (this.atlasUpgradeIcons == null) {
            this.atlasUpgradeIcons = (TextureAtlas) this.resource.get("atlas/UpgradeIcons.pack");
        }
        return this.atlasUpgradeIcons;
    }

    public TextureAtlas getAtlasEffects() {
        if (this.atlasEffects == null) {
            this.atlasEffects = (TextureAtlas) this.resource.get("atlas/Effects.pack");
        }
        return this.atlasEffects;
    }

    public ShaderProgram getShaderTires() {
        if (this.shaderTires == null) {
            this.shaderTires = (ShaderProgram) getResource().get("shaders/tires.glsl");
        }
        return this.shaderTires;
    }

    public ShaderProgram getShaderGray() {
        if (this.shaderGray == null) {
            this.shaderGray = (ShaderProgram) getInstance().getResource().get("shaders/gray.glsl");
        }
        return this.shaderGray;
    }

    public ShaderProgram getShaderDefault() {
        if (this.shaderDefault == null) {
            this.shaderDefault = (ShaderProgram) getResource().get("shaders/default.glsl");
        }
        return this.shaderDefault;
    }

    public ShaderProgram getShaderCar() {
        if (this.shaderCar == null) {
            this.shaderCar = (ShaderProgram) getResource().get("shaders/car.glsl");
        }
        return this.shaderCar;
    }

    public ShaderProgram getShaderDecal() {
        if (this.shaderDecal == null) {
            this.shaderDecal = (ShaderProgram) getResource().get("shaders/decal.glsl");
        }
        return this.shaderDecal;
    }

    public ShaderProgram getShaderCDecal() {
        if (this.shaderCDecal == null) {
            this.shaderCDecal = (ShaderProgram) getResource().get("shaders/cdecal.glsl");
        }
        return this.shaderCDecal;
    }

    public ShaderProgram getShaderMask() {
        if (this.shaderMask == null) {
            this.shaderMask = (ShaderProgram) getResource().get("shaders/mask.glsl");
        }
        return this.shaderMask;
    }

    public ShaderProgram getShaderInvMask() {
        if (this.shaderInvMask == null) {
            this.shaderInvMask = (ShaderProgram) getResource().get("shaders/invmask.glsl");
        }
        return this.shaderInvMask;
    }

    public ShaderProgram getShaderCutMask() {
        if (this.shaderCutMask == null) {
            this.shaderCutMask = (ShaderProgram) getResource().get("shaders/cutmask.glsl");
        }
        return this.shaderCutMask;
    }

    public ShaderProgram getShaderScreen() {
        if (this.shaderScreen == null) {
            this.shaderScreen = (ShaderProgram) getResource().get("shaders/screen.glsl");
        }
        return this.shaderScreen;
    }

    public ShaderProgram getShaderAjpg() {
        if (this.shaderAjpg == null) {
            this.shaderAjpg = (ShaderProgram) getResource().get("shaders/ajpg.glsl");
        }
        return this.shaderAjpg;
    }

    public ShaderProgram getShaderBlink() {
        if (this.shaderBlink == null) {
            this.shaderBlink = (ShaderProgram) getResource().get("shaders/blink.glsl");
        }
        return this.shaderBlink;
    }

    public ShaderProgram getShaderLoading() {
        if (this.shaderLoading == null) {
            this.shaderLoading = (ShaderProgram) getResource().get("shaders/loading.glsl");
        }
        return this.shaderLoading;
    }

    public ShaderProgram getShaderCarScreen() {
        if (this.shaderCarScreen == null) {
            this.shaderCarScreen = (ShaderProgram) getResource().get("shaders/carscreen.glsl");
        }
        return this.shaderCarScreen;
    }

    public ShaderProgram getShaderRims() {
        if (this.shaderRims == null) {
            this.shaderRims = (ShaderProgram) getResource().get("shaders/rims.glsl");
        }
        return this.shaderRims;
    }

    public ShaderProgram getShaderTiresShadow() {
        if (this.shaderTiresShadow == null) {
            this.shaderTiresShadow = (ShaderProgram) getResource().get("shaders/tiresShadow.glsl");
        }
        return this.shaderTiresShadow;
    }

    public ShaderProgram getShaderRadialCut() {
        if (this.shaderRadialCut == null) {
            this.shaderRadialCut = (ShaderProgram) getResource().get("shaders/radialCut.glsl");
        }
        return this.shaderRadialCut;
    }

    public ShaderProgram getShaderRadialCutRich() {
        if (this.shaderRadialCutRich == null) {
            this.shaderRadialCutRich = (ShaderProgram) getResource().get("shaders/radialCutRich.glsl");
        }
        return this.shaderRadialCutRich;
    }

    public DistanceFieldFont getFontTahoma() {
        if (this.fontTahoma == null) {
            this.fontTahoma = (DistanceFieldFont) this.resource.get("fonts/tahoma.fnt");
        }
        return this.fontTahoma;
    }

    public DistanceFieldFont getFontNeuropol() {
        if (this.fontNeuropol == null) {
            this.fontNeuropol = (DistanceFieldFont) this.resource.get("fonts/neuropol.fnt");
        }
        return this.fontNeuropol;
    }

    public BitmapFont getFontDejavu() {
        if (this.fontDejavu == null) {
            this.fontDejavu = (BitmapFont) this.resource.get("fonts/dejavu.fnt");
        }
        return this.fontDejavu;
    }

    public DistanceFieldFont getFontTickingTimeBombbb() {
        if (this.fontTickingTimeBombbb == null) {
            this.fontTickingTimeBombbb = (DistanceFieldFont) this.resource.get("fonts/tickingtimebombbb.fnt");
        }
        return this.fontTickingTimeBombbb;
    }

    public DistanceFieldFont getFontSairaExtraCondencedRegular() {
        if (this.sairaextracondencedregular == null) {
            this.sairaextracondencedregular = (DistanceFieldFont) this.resource.get("fonts/SairaExtraCondensed-Regular.fnt");
        }
        return this.sairaextracondencedregular;
    }

    public DistanceFieldFont getFontSairaExtraCondencedSemiBold() {
        if (this.sairaextracondensedsemibold == null) {
            this.sairaextracondensedsemibold = (DistanceFieldFont) this.resource.get("fonts/sairaextracondensedsemibold.fnt");
        }
        return this.sairaextracondensedsemibold;
    }

    public DistanceFieldFont getFontCenturyGothicRegular() {
        if (this.centurygothicregular == null) {
            this.centurygothicregular = (DistanceFieldFont) this.resource.get("fonts/centurygothicregular.fnt");
        }
        return this.centurygothicregular;
    }

    public SRMusic getMusicMain() {
        if (this.musicMain == null && this.musicMainName != null && this.resource.isLoaded(this.musicMainName, SRMusic.class)) {
            this.musicMain = (SRMusic) this.resource.get(this.musicMainName, SRMusic.class);
        }
        return this.musicMain;
    }

    public SRMusic getMusicRace() {
        if (this.musicRace == null && this.musicRaceName != null && this.resource.isLoaded(this.musicRaceName, SRMusic.class)) {
            this.musicRace = (SRMusic) this.resource.get(this.musicRaceName, SRMusic.class);
        }
        return this.musicRace;
    }

    public String getCarName(int id) {
        return getName("CAR_" + id);
    }

    public CharSequence getRusRegionName(int code) {
        return getName("RUS_REGION_" + code);
    }

    public String getUpgradeName(UpgradeType type, long id) {
        return getName(type.name() + "_" + id);
    }

    public String getUpgradeName(Upgrade upgrade) {
        return upgrade == null ? "null" : getName(upgrade.getType().name() + "_" + upgrade.getBaseId());
    }

    public String getUpgradeDesc(Upgrade upgrade) {
        return upgrade == null ? "null" : getName(upgrade.getType().name() + "_DESC");
    }

    public String getUpgradeName(CarUpgrade carUpgrade) {
        return carUpgrade == null ? "null" : getName(carUpgrade.getType().name() + "_" + carUpgrade.getBaseId());
    }

    public String getToolsName(int baseId) {
        return getName("TOOLS_" + baseId);
    }

    public String getToolsName(BaseTools tools) {
        return tools == null ? "null" : getToolsName(tools.getBaseId());
    }

    public String getToolsName(Tools tools) {
        return tools == null ? "null" : getToolsName(tools.getBaseItem());
    }

    public String getChallengeName(int id) {
        return getName("CHALLENGE_" + id);
    }

    private String getName(String key) {
        if (this.names == null) {
            this.names = (I18NBundle) getResource().get("i18n/names", I18NBundle.class);
        }
        return this.names != null ? this.names.get(key) : "";
    }

    public String getBaseString(String key) {
        if (this.baseStrings == null && this.resource != null) {
            this.baseStrings = (I18NBundle) this.resource.get(SRBaseAssets.I18N_BASE_STRINGS);
        }
        return this.baseStrings != null ? this.baseStrings.get(key) : "";
    }

    public String getString(String key, Object... args) {
        if (this.strings == null) {
            this.strings = (I18NBundle) getResource().get("i18n/strings", I18NBundle.class);
        }
        if (this.strings != null) {
            return (args == null || args.length == 0) ? this.strings.get(key) : this.strings.format(key, args);
        }
        return "";
    }

    public String getHelpString(String key, Object... args) {
        if (this.helpTopics == null) {
            this.helpTopics = (I18NBundle) getResource().get("i18n/help", I18NBundle.class);
        }
        if (this.helpTopics != null) {
            return (args == null || args.length == 0) ? this.helpTopics.get(key) : this.helpTopics.format(key, args);
        }
        return "";
    }

    public String getError(String code) {
        if (this.errors == null) {
            this.errors = (I18NBundle) getResource().get("i18n/errors", I18NBundle.class);
        }
        return this.errors != null ? this.errors.get(code).intern() : "";
    }

    @Override // mobi.square.lifecycle.GameBase, com.badlogic.gdx.Game
    public SRScreenBase getScreen() {
        return this.screen;
    }

    public void loadScreen(SRScreenBase screen) {
        ScreenBase lastScreen = getScreen();
        if (lastScreen != null && lastScreen != this.loadingScreen) {
            setScreen(null);
            lastScreen.dispose();
            getResource().unload(lastScreen);
        }
        this.loadingScreen.loadScreen(screen);
        setScreen(this.loadingScreen);
    }

    public void unloadCurrentScreen() {
        ScreenBase lastScreen = getScreen();
        if (lastScreen != null && lastScreen != this.loadingScreen) {
            setScreen(null);
            lastScreen.dispose();
            getResource().unload(lastScreen);
        }
    }

    @Override // mobi.square.lifecycle.GameBase, com.badlogic.gdx.Game
    public void setScreen(Screen screen) {
        if (screen != null && !(screen instanceof SRScreenBase)) {
            throw new IllegalArgumentException("screen must be a SRScreenBase type");
        }
        super.setScreen(screen);
        this.screen = (SRScreenBase) screen;
        Application application = Gdx.app;
        String str = TAG;
        Object[] objArr = new Object[1];
        objArr[0] = screen == null ? "null" : screen.getClass().getSimpleName();
        application.debug(str, String.format("setScreen: %s", objArr));
    }

    public void createController(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user cannot be null");
        }
        if (this.controller != null) {
            destroyController();
        }
        this.userPrefs = Gdx.app.getPreferences("SRGame_" + user.getId());
        this.controller = new GameController(user, this.connector);
        this.controller.getUser().getMoney().setListener(new Money.MoneyListener() { // from class: mobi.sr.game.SRGame.5
            @Override // mobi.sr.logic.money.Money.MoneyListener
            public void onDeposit(Money money) {
                Statistics.onDeposit(money);
            }

            @Override // mobi.sr.logic.money.Money.MoneyListener
            public void onWithdraw(Money money) {
                Statistics.onWithdraw(money);
            }
        });
        try {
            Chat chat = this.controller.getUser().getChat();
            if (chat.getRoom(ChatRoomType.PRIVATE) != null) {
                chat.getRoom(ChatRoomType.PRIVATE).addListener(this);
            }
        } catch (GameException e) {
        }
    }

    public void destroyController() {
        if (this.controller != null) {
            try {
                Chat chat = this.controller.getUser().getChat();
                if (chat.getRoom(ChatRoomType.PRIVATE) != null) {
                    chat.getRoom(ChatRoomType.PRIVATE).removeListener(this);
                }
            } catch (GameException e) {
            }
            this.controller = null;
        }
    }

    public GameController getController() {
        return this.controller;
    }

    public OnlineController getOnlineController() {
        return this.controller.getOnlineController();
    }

    public User getUser() {
        if (this.controller == null) {
            return null;
        }
        return getController().getUser();
    }

    public Connector getConnector() {
        return this.connector;
    }

    protected String getMusicMainName() {
        return this.musicMainName;
    }

    protected String getMusicRaceName() {
        return this.musicRaceName;
    }

    public boolean isEnableSound() {
        return this.soundVolume > 0.0f;
    }

    public void setEnableSound(boolean isEnableSound) {
        float volume = isEnableSound ? 1.0f : 0.0f;
        setSoundVolume(volume);
    }

    public boolean isEnableMusic() {
        return this.musicVolume > 0.0f;
    }

    public void setEnableMusic(boolean isEnableMusic) {
        float volume = isEnableMusic ? 1.0f : 0.0f;
        setMusicVolume(volume);
    }

    public boolean isEffects() {
        return this.effects;
    }

    public void setEffects(boolean effects) {
        this.effects = effects;
        Preferences prefs = getPrefs();
        if (prefs != null) {
            prefs.putBoolean("effects", effects);
            prefs.flush();
        }
    }

    public boolean isTiresSound() {
        return this.tiresSound;
    }

    public void setTiresSound(boolean tiresSound) {
        this.tiresSound = tiresSound;
        Preferences prefs = getPrefs();
        if (prefs != null) {
            prefs.putBoolean("tiresSound", tiresSound);
            prefs.flush();
        }
    }

    public boolean isAccelerometerEnabled() {
        return this.accelerometerEnabled;
    }

    public SRGame setAccelerometerEnabled(boolean accelerometerEnabled) {
        this.accelerometerEnabled = accelerometerEnabled;
        Preferences preferences = getPrefs();
        if (preferences != null) {
            preferences.putBoolean("accelerometer", accelerometerEnabled).flush();
            getGlobalBus().post(new SettingsEvent(SettingsEvent.Settings.ACCELEROMETER, Boolean.valueOf(accelerometerEnabled))).now();
        }
        return this;
    }

    public boolean isCameraFluctuationEnabled() {
        return this.cameraFluctuationEnabled;
    }

    public SRGame setCameraFluctuationEnabled(boolean cameraFluctuationEnabled) {
        this.cameraFluctuationEnabled = cameraFluctuationEnabled;
        Preferences preferences = getPrefs();
        if (preferences != null) {
            preferences.putBoolean("cameraFluctuation", cameraFluctuationEnabled);
            getGlobalBus().post(new SettingsEvent(SettingsEvent.Settings.CAMERA_FLUCTUATION, Boolean.valueOf(cameraFluctuationEnabled))).now();
        }
        return this;
    }

    public boolean isKeepScreenOn() {
        return this.keepScreenOn;
    }

    public SRGame setKeepScreenOn(boolean keepScreenOn) {
        this.keepScreenOn = keepScreenOn;
        Preferences preferences = getPrefs();
        if (preferences != null) {
            preferences.putBoolean("keepScreenOn", keepScreenOn).flush();
            if (getPlatformApi().getPlatformSystemApi().isKeepScreenOnAvailable()) {
                getPlatformApi().getPlatformSystemApi().setKeepScreenOn(keepScreenOn);
            }
        }
        return this;
    }

    public void changeLang(String lang) {
        this.lang = lang;
        Preferences prefs = getPrefs();
        if (prefs != null) {
            prefs.putString(VKApiConst.LANG, this.lang);
            prefs.flush();
        }
    }

    public String getLang() {
        return this.lang;
    }

    public boolean isTransmissionSelected() {
        return this.transmissionSelected;
    }

    public void setTransmissionSelected(boolean transmissionSelected) {
        this.transmissionSelected = transmissionSelected;
        Preferences prefs = getPrefs();
        if (prefs != null) {
            prefs.putBoolean("transmissionSelected", transmissionSelected);
            prefs.flush();
        }
    }

    public TransmissionBlock.TransmissionMode getTransmissionMode() {
        return this.transmissionMode;
    }

    public void setTransmissionMode(TransmissionBlock.TransmissionMode transmissionMode) {
        this.transmissionMode = transmissionMode;
        Preferences prefs = getPrefs();
        if (prefs != null) {
            prefs.putString("transmission", transmissionMode.toString());
            prefs.flush();
        }
    }

    public float getSoundVolume() {
        return this.soundVolume;
    }

    public void setSoundVolume(float volume) {
        this.soundVolume = volume;
        Preferences prefs = getPrefs();
        if (prefs != null) {
            prefs.putFloat("soundVolume", volume);
            prefs.flush();
        }
        updateSoundsVolume();
    }

    public float getMusicVolume() {
        return this.musicVolume;
    }

    public void setMusicVolume(float volume) {
        this.musicVolume = volume;
        Preferences prefs = getPrefs();
        if (prefs != null) {
            prefs.putFloat("musicVolume", volume);
            prefs.flush();
        }
        updateMusicsVolume();
    }

    public IPlatformApi getPlatformApi() {
        return this.platformApi;
    }

    public IPlatformSocialApi getPlatformSocialApi() {
        SocialData socialData;
        if (this.platformApi == null || (socialData = this.platformApi.getSocialData()) == null) {
            return null;
        }
        SocialType socialType = socialData.getSocialType();
        switch (socialType) {
            case GPGS:
                String lng = getInstance().getLang();
                if (lng.equals("RU")) {
                    if (this.platformApi.isSupportedSocial(SocialType.VK)) {
                        return this.platformApi.getPlatformSocialApi(SocialType.VK);
                    }
                } else if (this.platformApi.isSupportedSocial(SocialType.FB)) {
                    return this.platformApi.getPlatformSocialApi(SocialType.FB);
                }
        }
        return this.platformApi.getPlatformSocialApi(socialType);
    }

    public List<IPlatformSocialApi> getPlatformsApi() {
        if (this.platformApi == null) {
            return new LinkedList();
        }
        SocialData socialData = this.platformApi.getSocialData();
        if (socialData == null) {
            return new LinkedList();
        }
        List<IPlatformSocialApi> result = new LinkedList<>();
        SocialType socialType = socialData.getSocialType();
        switch (socialType) {
            case GPGS:
                if (this.platformApi.isSupportedSocial(SocialType.VK)) {
                    result.add(this.platformApi.getPlatformSocialApi(SocialType.VK));
                }
                if (this.platformApi.isSupportedSocial(SocialType.OK)) {
                    result.add(this.platformApi.getPlatformSocialApi(SocialType.OK));
                }
                if (this.platformApi.isSupportedSocial(SocialType.FB)) {
                    result.add(this.platformApi.getPlatformSocialApi(SocialType.FB));
                    break;
                }
            case OK:
                if (this.platformApi.isSupportedSocial(SocialType.VK)) {
                    result.add(this.platformApi.getPlatformSocialApi(SocialType.VK));
                }
                if (this.platformApi.isSupportedSocial(SocialType.FB)) {
                    result.add(this.platformApi.getPlatformSocialApi(SocialType.FB));
                    break;
                }
            case VK:
                if (this.platformApi.isSupportedSocial(SocialType.OK)) {
                    result.add(this.platformApi.getPlatformSocialApi(SocialType.OK));
                }
                if (this.platformApi.isSupportedSocial(SocialType.FB)) {
                    result.add(this.platformApi.getPlatformSocialApi(SocialType.FB));
                    return result;
                }
                return result;
            default:
                return result;
        }
    }

    private void updateSoundsVolume() {
        Array<SRSound> out = new Array<>();
        this.resource.getAll(SRSound.class, out);
        int size = out.size;
        for (int i = 0; i < size; i++) {
            out.get(i).updateVolume();
        }
    }

    private void updateMusicsVolume() {
        Array<SRMusic> out = new Array<>();
        this.resource.getAll(SRMusic.class, out);
        int size = out.size;
        for (int i = 0; i < size; i++) {
            out.get(i).updateVolume();
        }
    }

    @Override // mobi.sr.logic.chat.IChatRoomListener
    public void onMessage(ChatRoom room, ChatMessage message) {
        ChatRoomType roomType = room.getType();
        if (roomType == ChatRoomType.PRIVATE) {
            notifyChatCounterListener(roomType, getChatCounter(roomType));
        }
    }

    @Override // mobi.sr.logic.chat.IChatRoomListener
    public void onDelete(ChatRoom room, ChatMessage message) {
        ChatRoomType roomType = room.getType();
        if (roomType == ChatRoomType.PRIVATE) {
            notifyChatCounterListener(roomType, getChatCounter(roomType));
        }
    }

    public String readInvitedBy() {
        return this.prefs.getString(INVITED_BY_KEY, null);
    }

    public void saveInvitedBy(String invitedBy) {
        if (invitedBy == null) {
            this.prefs.remove(INVITED_BY_KEY);
        } else {
            this.prefs.putString(INVITED_BY_KEY, invitedBy);
        }
        this.prefs.flush();
    }

    public boolean isNeedInventoryUpdate() {
        return this.isNeedInventoryUpdate;
    }

    public void setNeedInventoryUpdate(boolean needInventoryUpdate) {
        this.isNeedInventoryUpdate = needInventoryUpdate;
    }

    public void addChatCounterListener(IChatCounterListener listener) {
        this.chatCounterListeners.add(listener);
    }

    public void removeChatCounterListener(IChatCounterListener listener) {
        this.chatCounterListeners.removeValue(listener, true);
    }

    private void notifyChatCounterListener(ChatRoomType type, int unreadCount) {
        for (IChatCounterListener listener : this.chatCounterListeners) {
            listener.onChange(type, unreadCount);
        }
        Gdx.app.debug(TAG, String.format("notifyChatCounterListener: %s, %d", type.name(), Integer.valueOf(unreadCount)));
    }

    public long getLastReadId(ChatRoomType type) {
        if (type == null) {
            throw new IllegalArgumentException("type cannot be null");
        }
        User user = getUser();
        if (user == null) {
            return 0L;
        }
        return getUserPrefs().getLong("lastReadId_" + type.name(), 0L);
    }

    public void setLastReadId(ChatRoomType type, long lastReadId) {
        if (type == null) {
            throw new IllegalArgumentException("type cannot be null");
        }
        if (lastReadId < 0) {
            throw new IllegalArgumentException("lastReadId must be >= 0");
        }
        User user = getUser();
        if (user != null) {
            getUserPrefs().putLong("lastReadId_" + type.name(), lastReadId);
            getUserPrefs().flush();
            notifyChatCounterListener(type, getChatCounter(type));
        }
    }

    public int getChatCounter(ChatRoomType type) {
        if (type == null) {
            throw new IllegalArgumentException("type cannot be null");
        }
        User user = getUser();
        if (user == null) {
            return 0;
        }
        long lastReadId = getLastReadId(type);
        try {
            ChatRoom room = user.getChat().getRoom(type);
            long userId = user.getId();
            int counter = 0;
            List<ChatMessage> list = Collections.synchronizedList(room.getMessages());
            synchronized (list) {
                try {
                    for (ChatMessage msg : list) {
                        if (msg.getId() > lastReadId && msg.getFromUid() != userId) {
                            counter++;
                        }
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            return counter;
        } catch (GameException e) {
            return 0;
        }
    }

    public int getDrawCalls() {
        return this.drawCalls;
    }

    public FrameBuffer newFrameBuffer(Pixmap.Format format, int width, int height) {
        this.fbCounter++;
        return new FrameBuffer(format, width, height, false);
    }

    public void disposeFrameBuffer(FrameBuffer buffer) {
        this.fbCounter--;
        buffer.dispose();
    }

    public int getFbCounter() {
        return this.fbCounter;
    }
}

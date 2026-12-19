package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.protobuf.InvalidProtocolBufferException;
import java.util.TimeZone;
import mobi.square.common.exception.GameException;
import mobi.square.common.hash.CRC32;
import mobi.square.common.net.Pack;
import mobi.square.common.net.connector.Connector;
import mobi.sr.common.proto.compiled.GException;
import mobi.square.common.social.SocialType;
import mobi.square.net.GdxPackListener;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.common.proto.compiled.Database;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.platform.v2.IPlatformApi;
import mobi.sr.game.platform.v2.PlatformApiException;
import mobi.sr.game.platform.v2.bank.IabHelperInitializeListener;
import mobi.sr.game.platform.v2.social.SocialData;
import mobi.sr.game.screens.GarageScreen;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.screens.ShopScreen;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.windows.ErrorWindow;
import mobi.sr.game.ui.windows.OkWindow;
import mobi.sr.game.ui.windows.OkWindowBase;
import mobi.sr.game.utils.GdxActionResultHandler;
import mobi.sr.game.utils.IActionResultHandler;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.database.BlueprintDatabase;
import mobi.sr.logic.database.BrakeDatabase;
import mobi.sr.logic.database.BrakePadDatabase;
import mobi.sr.logic.database.CamshaftDatabase;
import mobi.sr.logic.database.CarDatabase;
import mobi.sr.logic.database.ChallengeDatabase;
import mobi.sr.logic.database.ChallengeTrackDatabase;
import mobi.sr.logic.database.ColorDatabase;
import mobi.sr.logic.database.DecalDatabase;
import mobi.sr.logic.database.DifferentialDatabase;
import mobi.sr.logic.database.DiskDatabase;
import mobi.sr.logic.database.EcuDatabase;
import mobi.sr.logic.database.EngineDatabase;
import mobi.sr.logic.database.ExhaustDatabase;
import mobi.sr.logic.database.IntakeDatabase;
import mobi.sr.logic.database.LootDatabase;
import mobi.sr.logic.database.PartDatabase;
import mobi.sr.logic.database.PneumoDatabase;
import mobi.sr.logic.database.QuestDatabase;
import mobi.sr.logic.database.SpringDatabase;
import mobi.sr.logic.database.SuspensionDatabase;
import mobi.sr.logic.database.TimingGearDatabase;
import mobi.sr.logic.database.TiresDatabase;
import mobi.sr.logic.database.ToolsDatabase;
import mobi.sr.logic.database.TournamentDatabase;
import mobi.sr.logic.database.TrackDatabase;
import mobi.sr.logic.database.TransmissionDatabase;
import mobi.sr.logic.database.TuningDatabase;
import mobi.sr.logic.database.Turbo1Database;
import mobi.sr.logic.database.Turbo2Database;
import mobi.sr.logic.shop.Shop;
import mobi.sr.logic.user.User;
import mobi.sr.logic.user.UserInfo;
import org.apache.commons.configuration2.tree.DefaultExpressionEngineSymbols;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes3.dex */
public class LoginStage extends SRStageBase {
    private Image background;
    private Table buttons;
    private final Connector connector;
    private final SRGame game;
    private boolean isAutoConnect;
    private boolean isDisabledButtons;
    private boolean isWaitConnect;
    private boolean isWaitData;
    private boolean isWaitDisconnect;
    private SRButton langEN;
    private SRButton langRU;
    private LoginButton loginButtonDebug;
    private LoginButton loginButtonFb;
    private LoginButton loginButtonGoogle;
    private LoginButton loginButtonOk;
    private LoginButton loginButtonVk;
    private final IActionResultHandler<SocialData, PlatformApiException> loginHandler;
    private Table root;
    private long serverDBHash;
    private SocialData socialData;
    private static final String TAG = LoginStage.class.getSimpleName();

    public LoginStage(SRScreenBase parent) {
        super(parent);
        this.serverDBHash = 0L;
        this.loginHandler = new IActionResultHandler<SocialData, PlatformApiException>() { // from class: mobi.sr.game.stages.LoginStage.1
            @Override // mobi.sr.game.utils.IActionResultHandler
            public void onSuccess(SocialData result) {
                Statistics.authEvent(result.getSocialType());
                LoginStage.this.connect(result);
            }

            @Override // mobi.sr.game.utils.IActionResultHandler
            public void onFailure(PlatformApiException error) {
                LoginStage.this.hideLoading();
                LoginStage.this.setDisabledButtons(false);
                final ErrorWindow errorWindow = new ErrorWindow();
                errorWindow.setErrorMessage(SRGame.getInstance().getError("AUTH_FAILURE"));
                errorWindow.setListener(new ErrorWindow.ErrorWindowListener() { // from class: mobi.sr.game.stages.LoginStage.1.1
                    @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                    public void closeClicked() {
                        errorWindow.hide();
                    }
                });
                errorWindow.setVisible(false);
                LoginStage.this.addActor(errorWindow);
                errorWindow.show();
            }

            @Override // mobi.sr.game.utils.IActionResultHandler
            public void onCancel() {
                LoginStage.this.hideLoading();
                LoginStage.this.setDisabledButtons(false);
            }
        };
        Texture textureLoginBg = SRGame.getInstance().getTexture("images/login_bg.jpg");
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setTexture(textureLoginBg);
        this.background.setScaling(Scaling.fill);
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.loginButtonGoogle = LoginButton.newInstance(LoginButton.LoginButtonType.GOOGLE);
        this.loginButtonOk = LoginButton.newInstance(LoginButton.LoginButtonType.OK);
        this.loginButtonVk = LoginButton.newInstance(LoginButton.LoginButtonType.VK);
        this.loginButtonFb = LoginButton.newInstance(LoginButton.LoginButtonType.FB);
        this.loginButtonDebug = LoginButton.newInstance(LoginButton.LoginButtonType.DEBUG);
        IPlatformApi platformApi = SRGame.getInstance().getPlatformApi();
        this.buttons = new Table();
        if (platformApi.isSupportedSocial(SocialType.GPGS)) {
            this.buttons.add(this.loginButtonGoogle).row();
        }
        if (platformApi.isSupportedSocial(SocialType.OK)) {
            this.buttons.add(this.loginButtonOk).row();
        }
        if (platformApi.isSupportedSocial(SocialType.VK)) {
            this.buttons.add(this.loginButtonVk).row();
        }
        if (platformApi.isSupportedSocial(SocialType.FB)) {
            this.buttons.add(this.loginButtonFb).row();
        }
        this.root.add(this.buttons).center().padLeft(50.0f);
        TextureAtlas baseAtlas = SRGame.getInstance().getAtlasBase();
        Table langTable = new Table();
        Button.ButtonStyle ruStyle = new Button.ButtonStyle();
        ruStyle.disabled = new TextureRegionDrawable(baseAtlas.findRegion("button_RU_disabled"));
        ruStyle.up = new TextureRegionDrawable(baseAtlas.findRegion("button_RU_checked"));
        ruStyle.down = new TextureRegionDrawable(baseAtlas.findRegion("button_RU_checked"));
        ruStyle.checked = new TextureRegionDrawable(baseAtlas.findRegion("button_RU"));
        this.langRU = SRButton.newInstance(ruStyle);
        Button.ButtonStyle enStyle = new Button.ButtonStyle();
        enStyle.disabled = new TextureRegionDrawable(baseAtlas.findRegion("button_EN_disabled"));
        enStyle.up = new TextureRegionDrawable(baseAtlas.findRegion("button_EN_checked"));
        enStyle.down = new TextureRegionDrawable(baseAtlas.findRegion("button_EN_checked"));
        enStyle.checked = new TextureRegionDrawable(baseAtlas.findRegion("button_EN"));
        this.langEN = SRButton.newInstance(enStyle);
        langTable.add(this.langRU).row();
        langTable.add(this.langEN);
        this.root.add(langTable).right().top().padRight(50.0f).expandX();
        this.socialData = null;
        this.isDisabledButtons = false;
        this.game = parent.getParent();
        this.connector = parent.getParent().getConnector();
        this.isWaitConnect = false;
        this.isWaitData = false;
        this.isWaitDisconnect = false;
        this.isAutoConnect = false;
        addListeners();
    }

    private void addListeners() {
        this.loginButtonGoogle.addObserver(new IObserver() { // from class: mobi.sr.game.stages.LoginStage.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    LoginStage.this.login(SocialType.GPGS);
                }
            }
        });
        this.loginButtonOk.addObserver(new IObserver() { // from class: mobi.sr.game.stages.LoginStage.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    LoginStage.this.login(SocialType.OK);
                }
            }
        });
        this.loginButtonVk.addObserver(new IObserver() { // from class: mobi.sr.game.stages.LoginStage.4
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    LoginStage.this.login(SocialType.VK);
                }
            }
        });
        this.loginButtonFb.addObserver(new IObserver() { // from class: mobi.sr.game.stages.LoginStage.5
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    LoginStage.this.login(SocialType.FB);
                }
            }
        });
        this.loginButtonDebug.addObserver(new IObserver() { // from class: mobi.sr.game.stages.LoginStage.6
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    LoginStage.this.login(SocialType.DEBUG);
                }
            }
        });
        this.langRU.addObserver(new IObserver() { // from class: mobi.sr.game.stages.LoginStage.7
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    SRGame.getInstance().changeLang("RU");
                    SRGame.getInstance().updateLang();
                    SRGame.getInstance().unloadCurrentScreen();
                    SRGame.getInstance().loadGame();
                }
            }
        });
        this.langEN.addObserver(new IObserver() { // from class: mobi.sr.game.stages.LoginStage.8
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    SRGame.getInstance().changeLang("EN");
                    SRGame.getInstance().updateLang();
                    SRGame.getInstance().unloadCurrentScreen();
                    SRGame.getInstance().loadGame();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void login(SocialType socialType) {
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_LOGIN"));
        setDisabledButtons(true);
        SRGame.getInstance().getPlatformApi().login(socialType, this.loginHandler);
    }

    private void checkValidLoggedIn() {
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_LOGIN"));
        setDisabledButtons(true);
        SRGame.getInstance().getPlatformApi().checkValidLoggedIn(this.loginHandler);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void initDatabases(Database.DatabaseProto db) {
        BrakeDatabase.initDatabase(db.getBrakeDatabase());
        BrakePadDatabase.initDatabase(db.getBrakePadDatabase());
        DiskDatabase.initDatabase(db.getDiskDatabase());
        PartDatabase.initDatabase(db.getPartsDatabase());
        TuningDatabase.initDatabase(db.getTuningDatabase());
        PneumoDatabase.initDatabase(db.getPneumoDatabase());
        SpringDatabase.initDatabase(db.getSpringDatabase());
        SuspensionDatabase.initDatabase(db.getSuspensionDatabase());
        TransmissionDatabase.initDatabase(db.getTransmissionDatabase());
        DifferentialDatabase.initDatabase(db.getDifferentialDatabase());
        TiresDatabase.initDatabase(db.getTiresDatabase());
        Turbo1Database.initDatabase(db.getTurbo1Database());
        Turbo2Database.initDatabase(db.getTurbo2Database());
        ColorDatabase.initDatabase(db.getColorDatabase());
        DecalDatabase.initDatabase(db.getDecalDatabase());
        QuestDatabase.initDatabase(db.getQuestDatabase());
        TournamentDatabase.initDatabase(db.getTournamentDatabase());
        ChallengeDatabase.initDatabase(db.getChallengeDatabase());
        ChallengeTrackDatabase.initDatabase(db.getChallengeTrackDatabase());
        TrackDatabase.initDatabase(db.getTrackDatabase());
        BlueprintDatabase.initDatabase(db.getBlueprintDatabase());
        ToolsDatabase.initDatabase(db.getToolsDatabase());
        EngineDatabase.initDatabase(db.getEngineDatabase());
        IntakeDatabase.initDatabase(db.getIntakeDatabase());
        ExhaustDatabase.initDatabase(db.getExhaustDatabase());
        TimingGearDatabase.initDatabase(db.getTimingGearDatabase());
        CamshaftDatabase.initDatabase(db.getCamshaftDatabase());
        EcuDatabase.initDatabase(db.getEcuDatabase());
        LootDatabase.initDatabase(db.getLootDatabase());
        CarDatabase.initDatabase(db.getCarDatabase());
        Shop.getInstance().updateFromDb();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendUserInfo(SocialData socialData, byte[] avatar) {
        UserInfo userInfo = SRGame.getInstance().getUser().getInfo();
        userInfo.setName(socialData.getName());
        userInfo.setAvatar(socialData.getAvatarUrl());
        Gdx.app.debug(TAG, "updateUserInfo");
        SRGame.getInstance().getController().updateUserInfo(userInfo, avatar);
    }

    private void connectToIabHelper() {
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_IAB_LOADING"));
        Gdx.app.debug(TAG, "Init iabHelper...");
        IPlatformApi platformApi = SRGame.getInstance().getPlatformApi();
        platformApi.getIPlatformBankApi().initializeIabHelper(new IabHelperInitializeListener() { // from class: mobi.sr.game.stages.LoginStage.9
            @Override // mobi.sr.game.platform.v2.bank.IabHelperInitializeListener
            public void onIabSetupFinished(boolean result, int responseCode, String message) {
                if (result) {
                    LoginStage.this.checkVersion();
                } else {
                    LoginStage.this.handleIabException(message + " [" + responseCode + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkVersion() {
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_CHECK_VERSION"));
        Pack packet = Pack.newInstance(Methods.checkVersion.getId());
        packet.writeInt(35);
        this.connector.sendPack(packet, new GdxPackListener() { // from class: mobi.sr.game.stages.LoginStage.10
            @Override // mobi.square.net.IGdxPackListener
            public void onReceive(Pack pack) {
                if (pack.isError()) {
                    LoginStage.this.isWaitData = false;
                    LoginStage.this.isWaitDisconnect = true;
                    LoginStage.this.connector.disconnect();
                    LoginStage.this.connector.clearListeners();
                    LoginStage.this.handleVersionException(pack);
                    return;
                }
                LoginStage.this.serverDBHash = pack.readLong();
                LoginStage.this.checkBan();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkBan() {
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_CHECK_BAN"));
        Pack packet = Pack.newInstance(Methods.checkBan.getId());
        packet.writeString(this.socialData.getSocialType().name);
        packet.writeString(this.socialData.getId());
        this.connector.sendPack(packet, new GdxPackListener() { // from class: mobi.sr.game.stages.LoginStage.11
            @Override // mobi.square.net.IGdxPackListener
            public void onReceive(Pack pack) {
                if (pack.isError()) {
                    LoginStage.this.isWaitData = false;
                    LoginStage.this.isWaitDisconnect = true;
                    LoginStage.this.connector.disconnect();
                    LoginStage.this.handleBanException(pack);
                    return;
                }
                LoginStage.this.initialize();
            }
        });
    }

    private long loadLocalDB() {
        FileHandle handle = Gdx.files.local(SRConfig.LOCAL_DB);
        if (!handle.exists()) {
            return 0L;
        }
        try {
            Database.DatabaseProto db = Database.DatabaseProto.parseFrom(handle.readBytes());
            long hash = CRC32.hashCRC32(handle.readBytes());
            initDatabases(db);
            return hash;
        } catch (Exception e) {
            handle.delete();
            return 0L;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initialize() {
        long hash = loadLocalDB();
        if (hash == this.serverDBHash) {
            loadUser();
        } else {
            System.out.println("load DB from server");
            loadDb();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveLocalDB(Database.DatabaseProto dbProto) {
        try {
            FileHandle handle = Gdx.files.local(SRConfig.LOCAL_DB);
            handle.writeBytes(dbProto.toByteArray(), false);
        } catch (Exception e) {
        }
    }

    private void loadDb() {
        Gdx.app.debug(TAG, "Get DB...");
        this.isWaitData = true;
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_GET_DB"));
        this.connector.sendPack(Pack.newInstance(Methods.load.getId()), new GdxPackListener() { // from class: mobi.sr.game.stages.LoginStage.12
            @Override // mobi.square.net.IGdxPackListener
            public void onReceive(Pack pack) {
                if (pack.isError()) {
                    LoginStage.this.isWaitData = false;
                    LoginStage.this.isWaitDisconnect = true;
                    LoginStage.this.connector.disconnect();
                    LoginStage.this.handleError(pack);
                    return;
                }
                try {
                    pack.getData().resetReaderIndex();
                    Database.DatabaseProto db = Database.DatabaseProto.parseFrom(pack.readBytes());
                    LoginStage.this.saveLocalDB(db);
                    LoginStage.initDatabases(db);
                    LoginStage.this.loadUser();
                } catch (InvalidProtocolBufferException ex) {
                    LoginStage.this.isWaitDisconnect = true;
                    LoginStage.this.connector.disconnect();
                    LoginStage.this.handleException(ex);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadUser() {
        final SocialData socialData = this.socialData;
        Pack packet = Pack.newInstance(Methods.init.getId());
        packet.writeString(socialData.getSocialType().name);
        packet.writeString(socialData.getId());
        packet.writeString(TimeZone.getDefault().getID());
        packet.writeString(this.game.getLanguage());
        packet.writeLong(System.currentTimeMillis());
        String invitedBy = SRGame.getInstance().readInvitedBy();
        if (invitedBy != null) {
            packet.writeString(invitedBy);
        }
        Gdx.app.debug(TAG, "Get USER...");
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_GET_USER"));
        this.connector.sendPack(packet, new GdxPackListener() { // from class: mobi.sr.game.stages.LoginStage.13
            @Override // mobi.square.net.IGdxPackListener
            public void onReceive(Pack pack) {
                if (pack.isError()) {
                    LoginStage.this.isWaitData = false;
                    LoginStage.this.isWaitDisconnect = true;
                    LoginStage.this.connector.disconnect();
                    LoginStage.this.handleError(pack);
                    return;
                }
                User user = User.valueOf(pack.readBytes());
                if (user == null) {
                    final ErrorWindow errorWindow = new ErrorWindow();
                    errorWindow.setErrorMessageCode("USER_IS_NULL", SRGame.getInstance().getError("USER_IS_NULL"));
                    errorWindow.setListener(new ErrorWindow.ErrorWindowListener() { // from class: mobi.sr.game.stages.LoginStage.13.1
                        @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                        public void closeClicked() {
                            errorWindow.hide();
                        }
                    });
                    errorWindow.setVisible(false);
                    LoginStage.this.addActor(errorWindow);
                    errorWindow.show();
                    LoginStage.this.isWaitDisconnect = true;
                    LoginStage.this.connector.disconnect();
                    return;
                }
                long deltaTime = pack.readLong();
                DateTimeUtils.setCurrentMillisOffset(deltaTime);
                SRGame.resetEffectsSprites();
                SRGame.getInstance().saveInvitedBy(null);
                SRGame.getInstance().createController(user);
                if (user.getGarage().isEmpty()) {
                    Statistics.firstCarShop();
                    ShopScreen screen = new ShopScreen(LoginStage.this.getGame(), 1);
                    screen.setFirstStart(true);
                    SRGame.getInstance().loadScreen(screen);
                } else {
                    SRGame.getInstance().loadScreen(new GarageScreen(LoginStage.this.getGame()));
                }
                if (socialData.getAvatarUrl() == null) {
                    LoginStage.this.sendUserInfo(socialData, null);
                } else {
                    SRUtils.loadAvatar(socialData.getAvatarUrl(), new GdxActionResultHandler(new IActionResultHandler<byte[], Void>() { // from class: mobi.sr.game.stages.LoginStage.13.2
                        @Override // mobi.sr.game.utils.IActionResultHandler
                        public void onSuccess(byte[] result) {
                            LoginStage.this.sendUserInfo(socialData, result);
                        }

                        @Override // mobi.sr.game.utils.IActionResultHandler
                        public void onFailure(Void error) {
                            Gdx.app.debug(LoginStage.TAG, "Failed to load avatar!");
                            LoginStage.this.sendUserInfo(socialData, null);
                        }

                        @Override // mobi.sr.game.utils.IActionResultHandler
                        public void onCancel() {
                        }
                    }));
                }
            }
        });
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public String getName() {
        return FirebaseAnalytics.Event.LOGIN;
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
        super.onShow();
        IPlatformApi platformApi = this.game.getPlatformApi();
        if (this.game.getController() != null) {
            this.game.destroyController();
        }
        if (this.connector.isConnected()) {
            setDisabledButtons(true);
            if (platformApi.isLoggedIn()) {
                this.isAutoConnect = true;
            }
            this.isWaitDisconnect = true;
            this.connector.disconnect();
        } else if (platformApi.isLoggedIn()) {
            checkValidLoggedIn();
        }
        String lng = SRGame.getInstance().getLang();
        if (lng.equals("RU")) {
            this.langRU.setChecked(true);
            this.langEN.setChecked(false);
        } else {
            this.langRU.setChecked(false);
            this.langEN.setChecked(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void connect(SocialData socialData) {
        Gdx.app.debug(TAG, "Connecting...");
        this.isWaitConnect = true;
        this.socialData = socialData;
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_CONNECT"));
        setDisabledButtons(true);
        this.connector.connect(SRConfig.getServerAddress());
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.net.IGdxConnectionListener
    public void onConnected() {
        if (this.isWaitConnect) {
            this.isWaitConnect = false;
            super.onConnected();
            connectToIabHelper();
        }
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.net.IGdxConnectionListener
    public void onError(Exception e) {
        if (this.isWaitConnect) {
            this.isWaitConnect = false;
            hideLoading();
            setDisabledButtons(false);
            super.onError(e);
            return;
        }
        if (this.isWaitData) {
            this.isWaitData = false;
            this.isWaitDisconnect = true;
            super.onError(e);
        }
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.net.IGdxConnectionListener
    public void onReceive(Pack pack) {
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.net.IGdxConnectionListener
    public void onDisconnected() {
        IPlatformApi platformApi = SRGame.getInstance().getPlatformApi();
        if (this.isWaitDisconnect) {
            this.isWaitDisconnect = false;
            super.onDisconnected();
            hideLoading();
            setDisabledButtons(false);
            if (this.isAutoConnect && platformApi.isLoggedIn()) {
                this.isAutoConnect = false;
                checkValidLoggedIn();
                return;
            }
            return;
        }
        if (this.isWaitData) {
            this.isWaitData = false;
            super.onDisconnected();
            hideLoading();
            setDisabledButtons(false);
            final ErrorWindow errorWindow = new ErrorWindow();
            errorWindow.setErrorMessage(SRGame.getInstance().getError(Error.DISCONNECTED));
            errorWindow.setListener(new ErrorWindow.ErrorWindowListener() { // from class: mobi.sr.game.stages.LoginStage.14
                @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                public void closeClicked() {
                    errorWindow.hide();
                }
            });
            errorWindow.setVisible(false);
            addActor(errorWindow);
            errorWindow.show();
        }
    }

    @Override // mobi.square.lifecycle.StageBase
    public void onHide() {
        super.onHide();
    }

    public boolean isDisabledButtons() {
        return this.isDisabledButtons;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDisabledButtons(boolean isDisabledButtons) {
        this.isDisabledButtons = isDisabledButtons;
        this.loginButtonGoogle.setDisabled(isDisabledButtons);
        this.loginButtonOk.setDisabled(isDisabledButtons);
        this.loginButtonVk.setDisabled(isDisabledButtons);
        this.loginButtonFb.setDisabled(isDisabledButtons);
        this.loginButtonDebug.setDisabled(isDisabledButtons);
    }

    public void handleIabException(String message) {
        hideLoading();
        final OkWindow okWindow = new OkWindow("", message);
        okWindow.setVisible(false);
        okWindow.setAutoRemove(true);
        okWindow.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.stages.LoginStage.15
            @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
            public void okClicked() {
                okWindow.hide();
                LoginStage.this.checkVersion();
            }

            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                okWindow.hide();
                LoginStage.this.checkVersion();
            }
        });
        addActor(okWindow);
        okWindow.show();
    }

    public void handleVersionException(Pack pack) {
        if (pack == null) {
            throw new IllegalArgumentException("pack cannot be null");
        }
        if (pack.isOk()) {
            throw new IllegalArgumentException("pack is ok!");
        }
        try {
            final int type = pack.readInt();
            GException.GameExceptionProto exceptionProto = GException.GameExceptionProto.parseFrom(pack.readBytes());
            GameException exception = new GameException();
            exception.fromProto(exceptionProto);
            if (isLoading()) {
                hideLoading();
            }
            System.out.println(exception.getErrorDescription() + " >>>");
            final OkWindow errorWindow = new OkWindow("", SRGame.getInstance().getError(exception.getErrorDescription()));
            errorWindow.setVisible(false);
            errorWindow.setAutoRemove(true);
            errorWindow.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.stages.LoginStage.16
                @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
                public void okClicked() {
                    errorWindow.hide();
                    LoginStage.this.setDisabledButtons(true);
                    if (type == -1) {
                        SRGame.getInstance().getPlatformApi().openUrl(SRConfig.MARKET_URL);
                    }
                }

                @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                public void closeClicked() {
                    errorWindow.hide();
                    LoginStage.this.setDisabledButtons(true);
                    if (type == -1) {
                        SRGame.getInstance().getPlatformApi().openUrl(SRConfig.MARKET_URL);
                    }
                }
            });
            addActor(errorWindow);
            errorWindow.show();
        } catch (Exception ex) {
            handleException(ex);
        }
    }

    public void handleBanException(Pack pack) {
        if (pack == null) {
            throw new IllegalArgumentException("pack cannot be null");
        }
        if (pack.isOk()) {
            throw new IllegalArgumentException("pack is ok!");
        }
        try {
            long uid = pack.readLong();
            String reason = pack.readString();
            GException.GameExceptionProto exceptionProto = GException.GameExceptionProto.parseFrom(pack.readBytes());
            GameException exception = new GameException();
            exception.fromProto(exceptionProto);
            if (isLoading()) {
                hideLoading();
            }
            System.out.println(exception.getErrorDescription() + " >>>");
            final OkWindow errorWindow = new OkWindow("", SRGame.getInstance().getError(exception.getErrorDescription()) + StringUtils.LF + reason + " \nID: " + uid);
            errorWindow.setVisible(false);
            errorWindow.setAutoRemove(true);
            errorWindow.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.stages.LoginStage.17
                @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
                public void okClicked() {
                    errorWindow.hide();
                    SRGame.getInstance().getPlatformApi().logoutAll();
                    LoginStage.this.setDisabledButtons(false);
                }

                @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                public void closeClicked() {
                    errorWindow.hide();
                    SRGame.getInstance().getPlatformApi().logoutAll();
                    LoginStage.this.setDisabledButtons(false);
                }
            });
            addActor(errorWindow);
            errorWindow.show();
        } catch (Exception ex) {
            handleException(ex);
        }
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostError(Exception ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostError(GameException ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(Exception ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(GameException ex) {
    }

    public static class LoginButton extends SRButton {
        private AdaptiveLabel label;

        public enum LoginButtonType {
            OK("ok", "L_LOGIN_BUTTON_LOGIN_OK", 32.0f),
            GOOGLE("google", "L_LOGIN_BUTTON_LOGIN_GOOGLE", 72.0f),
            VK("vk", "L_LOGIN_BUTTON_LOGIN_VK", 32.0f),
            FB("fb", "L_LOGIN_BUTTON_LOGIN_FB", 32.0f),
            DEBUG("debug", "L_LOGIN_BUTTON_LOGIN_DEBUG", 48.0f);

            public final float fontSize;
            public final String key;
            public final String region;

            LoginButtonType(String region, String key, float fontSize) {
                this.region = region;
                this.key = key;
                this.fontSize = fontSize;
            }
        }

        protected LoginButton(LoginButtonType type) {
            TextureAtlas atlasLogin = SRGame.getInstance().getAtlas("atlas/Login.pack");
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            Button.ButtonStyle styleButton = new Button.ButtonStyle();
            styleButton.up = new TextureRegionDrawable(atlasLogin.findRegion("login_button_" + type.region + "_up"));
            styleButton.down = new TextureRegionDrawable(atlasLogin.findRegion("login_button_" + type.region + "_down"));
            styleButton.disabled = new TextureRegionDrawable(atlasLogin.findRegion("login_button_" + type.region + "_disabled"));
            setStyle(styleButton);
            AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
            styleLabel.font = fontTahoma;
            styleLabel.fontColor = Color.WHITE;
            styleLabel.fontSize = type.fontSize;
            this.label = AdaptiveLabel.newInstance(SRGame.getInstance().getString(type.key, new Object[0]), styleLabel);
            this.label.setAlignment(1);
            add().width(200.0f);
            add(this.label).center().padBottom(20.0f).growX();
        }

        public static LoginButton newInstance(LoginButtonType type) {
            LoginButton instance = new LoginButton(type);
            return instance;
        }

        @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void draw(Batch batch, float parentAlpha) {
            if (isDisabled()) {
                this.label.setColor(Color.GRAY);
            } else {
                this.label.setColor(Color.WHITE);
            }
            super.draw(batch, parentAlpha);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void act(float delta) {
            super.act(delta);
            if (isPressed() && !isDisabled()) {
                this.label.setFontSizeScale(0.96f);
            } else {
                this.label.setFontSizeScale(1.0f);
            }
        }
    }
}

package mobi.sr.common.net.methods;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.net.HttpStatus;
import com.google.android.gms.games.GamesStatusCodes;
import mobi.square.common.methos.BaseMethods;
import mobi.square.common.methos.IMethod;

/* JADX INFO: loaded from: classes2.dex */
public enum Methods implements IMethod {
    NONE(0),
    getContentVersion(BaseMethods.getContentVersion.getId()),
    getContentPart(BaseMethods.getContentPart.getId()),
    checkVersion(BaseMethods.checkVersion.getId()),
    init(101),
    load(102),
    onLevelUp(103),
    checkBan(105),
    onShutdown(106),
    buyCar(200),
    buyUpgrade(201),
    buyItem(HttpStatus.SC_ACCEPTED),
    selectCar(300),
    removeCar(HttpStatus.SC_MOVED_PERMANENTLY),
    sellCar(HttpStatus.SC_MOVED_TEMPORARILY),
    removeUpgrade(400),
    sellUpgrade(HttpStatus.SC_UNAUTHORIZED),
    sellUpgrades(HttpStatus.SC_PAYMENT_REQUIRED),
    sellItem(HttpStatus.SC_FORBIDDEN),
    upgradeEngine(HttpStatus.SC_INTERNAL_SERVER_ERROR),
    installUpgrade(HttpStatus.SC_NOT_IMPLEMENTED),
    uninstallUpgrade(HttpStatus.SC_BAD_GATEWAY),
    configUpgrade(HttpStatus.SC_SERVICE_UNAVAILABLE),
    paintCar(HttpStatus.SC_GATEWAY_TIMEOUT),
    washCar(HttpStatus.SC_HTTP_VERSION_NOT_SUPPORTED),
    configUpgrades(506),
    loadSetting(HttpStatus.SC_INSUFFICIENT_STORAGE),
    updateWheelPosition(508),
    startDynoTest(509),
    saveDynoTest(510),
    loadDynoTest(511),
    configTransmission(GL20.GL_LEQUAL),
    saveSpeedTest(GL20.GL_GREATER),
    configMuffler(GL20.GL_NOTEQUAL),
    configShiftLamps(GL20.GL_GEQUAL),
    getUserDecal(GL20.GL_ALWAYS),
    selectGearSet(520),
    registerCar(601),
    unregisterCar(602),
    getNumbersShop(603),
    buyNumber(604),
    swapNumbers(605),
    updateEnemies(701),
    updatePointsEnemies(702),
    createRace(703),
    getRaceAward(704),
    brakeRace(705),
    updateQuests(801),
    completeQuest(802),
    updateChat(901),
    sendChatMessage(902),
    sendPrivateChatMessage(903),
    deleteChatMessage(904),
    onNewChatMessage(905),
    onDeleteChatMessage(906),
    onChatRace(907),
    getTelegramRegistration(908),
    loadMail(1001),
    sendMail(1002),
    readMail(1003),
    readAllMails(1004),
    deleteMail(1005),
    deleteReadedMails(1006),
    onNewMail(1007),
    registerInTournament(1101),
    getTournamentEnemy(1102),
    buyTournamentTry(1103),
    onTournamentStart(1104),
    onTournamentFinish(1105),
    onTournamentSchedule(1106),
    updateTop(1201),
    onTopPlaceChanged(1202),
    onTopRatingChanged(1203),
    updateUserInfo(1301),
    getAvatar(1302),
    updateAvatar(1303),
    inappPurchase(1401),
    getBank(1402),
    getPurchaseList(1403),
    exchange(1404),
    challengeSelectCar(1501),
    craftUpgrade(1601),
    saveCurrentPaint(1701),
    renamePaintItem(1702),
    applyPaint(1703),
    deletePaint(1704),
    sharePaint(1705),
    obtainPaint(1706),
    unSharePaint(1707),
    sendCarEvent(1800),
    onCarEvent(1801),
    updateMemberStatus(1802),
    createLobby(1900),
    joinLobby(1901),
    onLobbyEvent(1902),
    exitLobby(1903),
    readyLobby(1904),
    readyToRace(1905),
    pauseRace(1906),
    readyToGo(1907),
    sendRaceStartTime(1908),
    sendRaceFinishTime(1909),
    onOnlineRaceEvent(1910),
    socialUserInvited(2000),
    loadWallet(GamesStatusCodes.STATUS_ACHIEVEMENT_UNLOCK_FAILURE),
    updateWallet(GamesStatusCodes.STATUS_ACHIEVEMENT_UNKNOWN),
    refuel(GamesStatusCodes.STATUS_SNAPSHOT_CREATION_FAILED),
    addGameBan(990001),
    removeGameBan(990002),
    addChatBan(990003),
    removeChatBan(990004),
    addChatModerator(990005),
    removeChatModerator(990006),
    sendSystemMail(990007),
    setMoney(50001),
    setFuel(50002);

    private int id;

    Methods(int id) {
        this.id = id;
    }

    @Override // mobi.square.common.methos.IMethod
    public int getId() {
        return this.id;
    }

    public static Methods getMethodById(int methodId) {
        for (Methods method : values()) {
            if (method.getId() == methodId) {
                return method;
            }
        }
        return null;
    }
}

package mobi.sr.game.logic;

import com.badlogic.gdx.Gdx;
import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.common.net.connector.Connector;
import mobi.square.common.net.connector.PackListener;
import mobi.square.common.purchase.InappPurchase;
import mobi.square.common.social.SocialType;
import mobi.square.net.GdxPackListener;
import mobi.sr.bank.AndroidBankItem;
import mobi.sr.bank.Bank;
import mobi.sr.bank.BankPurchaseResult;
import mobi.sr.bank.ExchangeItem;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.common.proto.compiled.Craft;
import mobi.sr.common.proto.compiled.LobbyEventContainer;
import mobi.sr.common.proto.compiled.Mail;
import mobi.sr.common.proto.compiled.Paint;
import mobi.sr.game.SRGame;
import mobi.sr.game.lobby.OnlineController;
import mobi.sr.game.logic.events.OnNewLevelEvent;
import mobi.sr.game.logic.events.TopPlaceChangeEvent;
import mobi.sr.game.logic.events.UpdateUserEvent;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.garage.chat.events.ChatEvents;
import mobi.sr.game.ui.notify.NotificationEvent;
import mobi.sr.game.ui.notify.NotificationEventType;
import mobi.sr.game.ui.notify.events.MailMessageEvent;
import mobi.sr.game.ui.notify.events.OnNewMailEvent;
import mobi.sr.game.ui.notify.events.OnTournamentEvent;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.game.utils.observer.Observable;
import mobi.sr.logic.car.ACar;
import mobi.sr.logic.car.CarController;
import mobi.sr.logic.car.CarSettings;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.paint.PaintController;
import mobi.sr.logic.car.paint.PaintItem;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.challenge.ChallengeController;
import mobi.sr.logic.chat.ChatController;
import mobi.sr.logic.chat.ChatMessage;
import mobi.sr.logic.chat.ChatRoomType;
import mobi.sr.logic.config.Config;
import mobi.sr.logic.craft.CraftController;
import mobi.sr.logic.craft.CraftResult;
import mobi.sr.logic.dyno.Dyno;
import mobi.sr.logic.dyno.DynoController;
import mobi.sr.logic.dyno.DynoSpeed;
import mobi.sr.logic.dyno.DynoTest;
import mobi.sr.logic.fuel.Fuel;
import mobi.sr.logic.garage.GarageController;
import mobi.sr.logic.inventory.InventoryController;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.InventoryItem;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.items.wrappers.Tools;
import mobi.sr.logic.mail.MailBox;
import mobi.sr.logic.mail.MailController;
import mobi.sr.logic.mail.MailMessage;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.money.Wallet;
import mobi.sr.logic.police.CarNumber;
import mobi.sr.logic.police.PoliceController;
import mobi.sr.logic.quests.QuestAward;
import mobi.sr.logic.quests.QuestController;
import mobi.sr.logic.race.FinishParams;
import mobi.sr.logic.race.RaceController;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.StartParams;
import mobi.sr.logic.race.award.RaceAward;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.race.enemies.NetEnemy;
import mobi.sr.logic.race.enemies.PointsEnemies;
import mobi.sr.logic.race.enemies.UserEnemies;
import mobi.sr.logic.race.net.CarNetEvent;
import mobi.sr.logic.race.net.CarSyncData;
import mobi.sr.logic.race.track.Track;
import mobi.sr.logic.shop.ShopController;
import mobi.sr.logic.top.Top;
import mobi.sr.logic.top.TopController;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.TournamentController;
import mobi.sr.logic.user.LevelUpAward;
import mobi.sr.logic.user.User;
import mobi.sr.logic.user.UserController;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes.dex */
public class GameController extends Observable {
    private final CarController carController;
    private final ChallengeController challengeController;
    private final ChatController chatController;
    private final Connector connector;
    private final CraftController craftController;
    private final DynoController dynoController;
    private final GarageController garageController;
    private final InventoryController inventoryController;
    private final MailController mailController;
    private final OnlineController onlineController;
    private final PaintController paintController;
    private final User parent;
    private final PoliceController policeController;
    private final QuestController questController;
    private final RaceController raceController;
    private final ShopController shopController;
    private final TopController topController;
    private final TournamentController tournamentController;
    private final UserController userController;
    private static final String TAG = GameController.class.getSimpleName();
    private int ping = 0;

    public GameController(User user, Connector connector) {
        Gdx.app.debug(TAG, "CTOR");
        if (user == null) {
            throw new IllegalArgumentException("parent cannot be null");
        }
        if (connector == null) {
            throw new IllegalArgumentException("connector cannot be null");
        }
        this.parent = user;
        this.connector = connector;
        this.userController = new UserController(user);
        this.carController = new CarController(user);
        this.inventoryController = new InventoryController(user);
        this.garageController = new GarageController(user);
        this.shopController = new ShopController(user);
        this.policeController = new PoliceController(user);
        this.raceController = new RaceController(user);
        this.mailController = new MailController(user);
        this.questController = new QuestController(user);
        this.tournamentController = new TournamentController(user);
        this.topController = new TopController(user);
        this.chatController = new ChatController(user);
        this.challengeController = new ChallengeController(user);
        this.craftController = new CraftController(user);
        this.dynoController = new DynoController(user);
        this.paintController = new PaintController(user);
        this.onlineController = new OnlineController(user, connector);
    }

    private static void checkPackStrict(Pack pack, Methods method) {
        if (method == null) {
            throw new IllegalArgumentException("method cannot be null");
        }
        if (pack == null) {
            throw new IllegalArgumentException("pack cannot be null");
        }
        if (!pack.isOk()) {
            throw new IllegalArgumentException("pack is contains error");
        }
        if (pack.getMethod() != method.getId()) {
            throw new IllegalArgumentException("pack method have other id");
        }
    }

    private static boolean checkPack(Pack pack, Methods method) {
        return method != null && pack != null && pack.isOk() && pack.getMethod() == method.getId();
    }

    public OnlineController getOnlineController() {
        return this.onlineController;
    }

    @Override // mobi.sr.game.utils.observer.Observable, mobi.sr.game.utils.observer.IObservable
    public void addObserver(IObserver observer) {
        super.addObserver(observer);
    }

    @Override // mobi.sr.game.utils.observer.Observable, mobi.sr.game.utils.observer.IObservable
    public void removeObserver(IObserver observer) {
        super.removeObserver(observer);
    }

    public void updateAvatar(byte[] avatar) {
        Gdx.app.debug(TAG, "updateAvatar");
        Pack pack = Pack.newInstance(Methods.updateAvatar.getId());
        pack.writeBytes(avatar);
        this.connector.sendPack(pack);
    }

    public void updateUserInfo(UserInfo userInfo) {
        updateUserInfo(userInfo, null);
    }

    public void updateUserInfo(UserInfo userInfo, byte[] avatar) {
        Gdx.app.debug(TAG, "updateUserInfo");
        Pack pack = Pack.newInstance(Methods.updateUserInfo.getId());
        pack.writeBytes(userInfo.toProto().toByteArray());
        if (avatar != null) {
            pack.writeBytes(avatar);
        }
        this.connector.sendPack(pack);
    }

    public void getAvatar(long userId, GdxPackListener listener) {
        Gdx.app.debug(TAG, "updateUserInfo");
        Pack pack = Pack.newInstance(Methods.getAvatar.getId());
        pack.writeLong(userId);
        this.connector.sendPack(pack, listener);
    }

    public byte[] handleGetAvatar(Pack pack) {
        Gdx.app.debug(TAG, "handleGetAvatar");
        if (pack == null || pack.isError() || !pack.isHasBytes()) {
            return null;
        }
        return pack.readBytes();
    }

    public void getPurchaseList(GdxPackListener listener) {
        Gdx.app.debug(TAG, "getPurchaseList");
        Pack pack = Pack.newInstance(Methods.getPurchaseList.getId());
        this.connector.sendPack(pack, listener);
    }

    public List<String> handleGetPurchaseList(Pack pack) {
        if (!checkPack(pack, Methods.getPurchaseList)) {
            return null;
        }
        ArrayList<String> list = new ArrayList<>();
        while (pack.isHasBytes()) {
            list.add(pack.readString());
        }
        return list;
    }

    public void getBank(List<AndroidBankItem> items, GdxPackListener listener) {
        Gdx.app.debug(TAG, "getBank");
        if (items == null) {
            throw new IllegalArgumentException("items cannot be null");
        }
        Pack pack = Pack.newInstance(Methods.getBank.getId());
        for (AndroidBankItem item : items) {
            pack.writeBytes(item.toProto().toByteArray());
        }
        this.connector.sendPack(pack, listener);
    }

    public Bank handleGetBank(Pack pack) {
        if (!checkPack(pack, Methods.getBank)) {
            return null;
        }
        return Bank.valueOf(pack.readBytes());
    }

    public void inappPurchase(InappPurchase inappPurchase, GdxPackListener listener) {
        Gdx.app.debug(TAG, "inappPurchase");
        if (inappPurchase == null) {
            throw new IllegalArgumentException("inappPurchase cannot be null");
        }
        Pack pack = Pack.newInstance(Methods.inappPurchase.getId());
        pack.writeBytes(inappPurchase.toProto().toByteArray());
        this.connector.sendPack(pack, listener);
    }

    public BankPurchaseResult handleInappPurchase(Pack pack) throws GameException {
        BankPurchaseResult result;
        if (checkPack(pack, Methods.inappPurchase) && (result = BankPurchaseResult.valueOf(pack.readBytes())) != null) {
            this.userController.applyBankPurchase(result);
            notifyEvent(this.parent);
            Statistics.onPurchase(result.getPurchaseType(), result.getPurchaseId(), result.getRevenue());
            return result;
        }
        return null;
    }

    public void exchange(ExchangeItem item, GdxPackListener listener) {
        Gdx.app.debug(TAG, "inappPurchase");
        if (item == null) {
            throw new IllegalArgumentException("ExchangeItem cannot be null");
        }
        Pack pack = Pack.newInstance(Methods.exchange.getId());
        pack.writeString(item.getItemId());
        this.connector.sendPack(pack, listener);
    }

    public void handleExchange(Pack pack) throws GameException {
        ExchangeItem exchangeItem;
        if (checkPack(pack, Methods.exchange) && (exchangeItem = ExchangeItem.valueOf(pack.readBytes())) != null) {
            this.userController.exchange(exchangeItem);
            notifyEvent(this.parent);
        }
    }

    public LevelUpAward handleOnLevelUp(Pack pack) throws InvalidProtocolBufferException, GameException {
        Gdx.app.debug(TAG, "handleLevelUp");
        if (!checkPack(pack, Methods.onLevelUp)) {
            return null;
        }
        mobi.sr.common.proto.compiled.User.LevelUpAwardProto proto = mobi.sr.common.proto.compiled.User.LevelUpAwardProto.parseFrom(pack.readBytes());
        LevelUpAward levelUpAward = LevelUpAward.newInstance(proto);
        this.userController.applyLevelUpAward(levelUpAward);
        SRGame.getInstance().getGlobalBus().post(new OnNewLevelEvent(levelUpAward)).now();
        return levelUpAward;
    }

    public void configUpgrade(long carId, long upgradeId, float value) throws GameException {
        Gdx.app.debug(TAG, "configUpgrade");
        this.carController.configUpgrade(carId, upgradeId, value);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.configUpgrade.getId());
        pack.writeLong(carId);
        pack.writeLong(upgradeId);
        pack.writeFloat(value);
        this.connector.sendPack(pack);
    }

    public void configUpgrades(long carId, float frontSpring, float frontSuspension, float rearSpring, float rearSuspension, float clirence) throws GameException {
        Gdx.app.debug(TAG, "configUpgrades");
        this.carController.configUpgrades(carId, frontSpring, frontSuspension, rearSpring, rearSuspension, clirence);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.configUpgrades.getId());
        pack.writeLong(carId);
        pack.writeFloat(frontSpring);
        pack.writeFloat(frontSuspension);
        pack.writeFloat(rearSpring);
        pack.writeFloat(rearSuspension);
        pack.writeFloat(clirence);
        this.connector.sendPack(pack);
    }

    public void configTransmission(long carId, int gearSet, List<CarSettings.GearSetting> settings) throws GameException {
        Gdx.app.debug(TAG, "configTransmission");
        this.carController.configTransmission(carId, gearSet, settings);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.configTransmission.getId());
        pack.writeLong(carId);
        pack.writeInt(gearSet);
        for (CarSettings.GearSetting setting : settings) {
            pack.writeBytes(setting.toProto().toByteArray());
        }
        this.connector.sendPack(pack);
    }

    public void loadSetting(long carId, int settingId) throws GameException {
        Gdx.app.debug(TAG, "loadSetting");
        this.carController.loadSetting(carId, settingId);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.loadSetting.getId());
        pack.writeLong(carId);
        pack.writeInt(settingId);
        this.connector.sendPack(pack);
    }

    public List<CarUpgrade> installUpgrade(long carId, long upgradeId, UpgradeSlotType slot) throws GameException {
        Gdx.app.debug(TAG, "installUpgrade");
        List<CarUpgrade> list = this.carController.installUpgrade(carId, upgradeId, slot);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.installUpgrade.getId());
        pack.writeLong(carId);
        pack.writeLong(upgradeId);
        pack.writeString(slot.name());
        this.connector.sendPack(pack);
        return list;
    }

    public void uninstallUpgrade(long carId, UpgradeSlotType slot) throws GameException {
        Gdx.app.debug(TAG, "uninstallUpgrade");
        this.carController.uninstallUpgrade(carId, slot);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.uninstallUpgrade.getId());
        pack.writeLong(carId);
        pack.writeString(slot.name());
        this.connector.sendPack(pack);
    }

    public void upgradeEngine(long carId, ACar.EngineUpgradeType upgradeType) throws GameException {
        Gdx.app.debug(TAG, "upgradeEngine");
        this.carController.upgradeEngine(carId, upgradeType);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.upgradeEngine.getId());
        pack.writeLong(carId);
        pack.writeString(upgradeType.name());
        this.connector.sendPack(pack);
    }

    public int paintCar(long carId, Paint.PaintCommandsProto commandsProto, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "paintCar");
        Pack pack = Pack.newInstance(Methods.paintCar.getId());
        pack.writeLong(carId);
        pack.writeBytes(commandsProto.toByteArray());
        return this.connector.sendPack(pack, listener);
    }

    public void handlePaintCar(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handlePaintCar");
        if (checkPack(pack, Methods.paintCar)) {
            try {
                long carId = pack.readLong();
                Paint.PaintCommandsProto commands = Paint.PaintCommandsProto.parseFrom(pack.readBytes());
                this.carController.paintCar(carId, commands);
                this.paintController.saveDefaultPaint(carId);
                notifyEvent(this.parent);
            } catch (InvalidProtocolBufferException e) {
                e.printStackTrace();
            }
        }
    }

    public int getUserDecal(long carId, String fileName, GdxPackListener listener) {
        Pack pack = Pack.newInstance(Methods.getUserDecal.getId());
        pack.writeLong(carId);
        pack.writeString(fileName);
        return this.connector.sendPack(pack, listener);
    }

    public byte[] handleGetUserDecal(Pack pack) {
        if (!checkPack(pack, Methods.getUserDecal) || !pack.isHasBytes()) {
            return null;
        }
        byte[] result = pack.readBytes();
        return result;
    }

    public void updateWheelPosition(long carId, float frontX, float frontY, float rearX, float rearY) throws GameException {
        Gdx.app.debug(TAG, "updateWheelPosition");
        this.carController.updateWheelPosition(carId, frontX, frontY, rearX, rearY);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.updateWheelPosition.getId());
        pack.writeLong(carId);
        pack.writeFloat(frontX);
        pack.writeFloat(frontY);
        pack.writeFloat(rearX);
        pack.writeFloat(rearY);
        this.connector.sendPack(pack);
    }

    public void configMuffler(long carId, float offsetX, float offsetY) throws GameException {
        Gdx.app.debug(TAG, "configMuffler");
        this.carController.configMuffler(carId, offsetX, offsetY);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.configMuffler.getId());
        pack.writeLong(carId);
        pack.writeFloat(offsetX);
        pack.writeFloat(offsetY);
        this.connector.sendPack(pack);
    }

    public void configShiftLamps(long carId, int yellowZone, int greenZone, int redZone) throws GameException {
        Gdx.app.debug(TAG, "configShiftLamps");
        this.carController.configShiftLamps(carId, yellowZone, greenZone, redZone);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.configShiftLamps.getId());
        pack.writeLong(carId);
        pack.writeInt(yellowZone);
        pack.writeInt(greenZone);
        pack.writeInt(redZone);
        this.connector.sendPack(pack);
    }

    public void startDynoTest(long carId, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "startDynoTest");
        this.dynoController.startDynoTest(carId);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.startDynoTest.getId());
        pack.writeLong(carId);
        this.connector.sendPack(pack, listener);
    }

    public boolean handleStartDynoTest(Pack pack) {
        if (checkPack(pack, Methods.startDynoTest)) {
            return pack.isOk();
        }
        return false;
    }

    public void saveDynoTest(DynoTest test, GdxPackListener listener) {
        Gdx.app.debug(TAG, "saveDynoTest");
        Pack pack = Pack.newInstance(Methods.saveDynoTest.getId());
        pack.writeBytes(test.toProto().toByteArray());
        this.connector.sendPack(pack, listener);
    }

    public void saveSpeedTest(DynoSpeed test, GdxPackListener listener) {
        Gdx.app.debug(TAG, "saveSpeedTest");
        Pack pack = Pack.newInstance(Methods.saveSpeedTest.getId());
        pack.writeBytes(test.toProto().toByteArray());
        this.connector.sendPack(pack, listener);
    }

    public void handleUpdateDyno(Pack pack) throws GameException {
        if (checkPack(pack, Methods.saveDynoTest) || checkPack(pack, Methods.saveSpeedTest)) {
            this.dynoController.updateDyno(Dyno.valueOf(pack.readBytes()));
            notifyEvent(this.parent);
        }
    }

    public void removeListener(int sequence) {
        this.connector.removeListener(sequence);
    }

    public void selectCar(long carId) throws GameException {
        Gdx.app.debug(TAG, "selectCar");
        this.garageController.selectCar(carId);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.selectCar.getId());
        pack.writeLong(carId);
        this.connector.sendPack(pack);
    }

    public void removeCar(long carId) throws GameException {
        Gdx.app.debug(TAG, "removeCar");
        this.garageController.removeCar(carId);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.removeCar.getId());
        pack.writeLong(carId);
        this.connector.sendPack(pack);
    }

    public void sellCar(long carId) throws GameException {
        Gdx.app.debug(TAG, "sellCar");
        this.garageController.sellCar(carId);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.sellCar.getId());
        pack.writeLong(carId);
        this.connector.sendPack(pack);
    }

    public void removeUpgrade(long upgradeId) {
        Gdx.app.debug(TAG, "removeUpgrade");
        this.inventoryController.removeUpgrade(upgradeId);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.removeUpgrade.getId());
        pack.writeLong(upgradeId);
        this.connector.sendPack(pack);
    }

    public void sellUpgrades(long... upgradeId) throws GameException {
        Gdx.app.debug(TAG, "sellUpgrades");
        if (upgradeId != null && upgradeId.length != 0) {
            this.inventoryController.sellUpgrades(upgradeId);
            notifyEvent(this.parent);
            Pack pack = Pack.newInstance(Methods.sellUpgrades.getId());
            for (long j : upgradeId) {
                pack.writeLong(j);
            }
            this.connector.sendPack(pack);
        }
    }

    public void sellItem(long itemId, int count) throws GameException {
        Gdx.app.debug(TAG, "sellItem");
        this.inventoryController.sellItem(itemId, count);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.sellItem.getId());
        pack.writeLong(itemId);
        pack.writeInt(count);
        this.connector.sendPack(pack);
    }

    public void addBoughtUpgrade(CarUpgrade carUpgrade) throws GameException {
        Gdx.app.debug(TAG, "addBoughtUpgrade");
        this.parent.getInventory().putUpgrade(carUpgrade);
        notifyEvent(this.parent);
    }

    public void buyUpgrade(int baseId, UpgradeType upgradeType, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "buyUpgrade");
        this.shopController.buyUpgrade(baseId, upgradeType);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.buyUpgrade.getId());
        pack.writeInt(baseId);
        pack.writeString(upgradeType.toString());
        this.connector.sendPack(pack, listener);
    }

    public void buyCar(int carId, int color, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "buyCar");
        this.shopController.buyCar(carId, color);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.buyCar.getId());
        pack.writeInt(carId);
        pack.writeInt(color);
        this.connector.sendPack(pack, listener);
    }

    public UserCar handleBuyCar(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleBuyCar");
        if (pack == null || !pack.isOk()) {
            return null;
        }
        UserCar userCar = UserCar.valueOf(pack.readBytes());
        this.parent.getGarage().addCar(userCar);
        this.parent.getGarage().selectCar(userCar.getId());
        notifyEvent(this.parent);
        return userCar;
    }

    public void buyItem(int baseId, int count, ItemType itemType, GdxPackListener listener) throws GameException {
        this.shopController.buyItem(baseId, count, itemType);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.buyItem.getId());
        pack.writeInt(baseId);
        pack.writeInt(count);
        pack.writeString(itemType.name());
        this.connector.sendPack(pack, listener);
    }

    public IItem handleBuyItem(Pack pack) throws GameException {
        if (!checkPack(pack, Methods.buyItem)) {
            return null;
        }
        IItem item = InventoryItem.valueOf(pack.readBytes());
        this.parent.getInventory().putItem(item);
        notifyEvent(this.parent);
        return item;
    }

    public void registerCar(long carId, int region, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "registerCar");
        this.policeController.registerCar(carId, region);
        Pack pack = Pack.newInstance(Methods.registerCar.getId());
        pack.writeLong(carId);
        pack.writeInt(region);
        this.connector.sendPack(pack, listener);
    }

    public void setCarNumber(long carId, mobi.sr.common.proto.compiled.UserCar.CarNumberProto carNumber) throws GameException {
        Gdx.app.debug(TAG, "setCarNumber");
        UserCar userCar = this.parent.getGarage().getCar(carId);
        if (userCar != null) {
            userCar.getNumber().fromProto(carNumber);
            return;
        }
        throw new GameException("E_CAR_NOT_FOUND");
    }

    public void unregisterCar(long carId) throws GameException {
        Gdx.app.debug(TAG, "unregisterCar");
        this.policeController.unregisterCar(carId);
    }

    public void getNumbersShop(int region, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "getNumbersShop");
        this.policeController.getNumbersShop(region);
        Pack pack = Pack.newInstance(Methods.getNumbersShop.getId());
        pack.writeInt(region);
        this.connector.sendPack(pack, listener);
    }

    public NumbersShopList handleGetNumbersShop(Pack pack) {
        Gdx.app.debug(TAG, "handleGetNumbersShop");
        if (pack == null || !pack.isOk()) {
            return null;
        }
        int region = pack.readInt();
        int count = pack.readInt();
        int[] numbers = new int[count];
        for (int i = 0; i < count; i++) {
            numbers[i] = pack.readInt();
        }
        return new NumbersShopList(region, numbers);
    }

    public void buyNumber(long carId, int number, int region, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "buyNumber");
        this.policeController.buyNumber(carId, number, region);
        Pack pack = Pack.newInstance(Methods.buyNumber.getId());
        pack.writeLong(carId);
        pack.writeInt(number);
        pack.writeInt(region);
        this.connector.sendPack(pack, listener);
    }

    public CarNumber handleBuyNumber(Pack pack) throws InvalidProtocolBufferException, GameException {
        Gdx.app.debug(TAG, "handleBuyNumber");
        if (pack == null || !pack.isOk()) {
            return null;
        }
        mobi.sr.common.proto.compiled.UserCar.CarNumberProto proto = mobi.sr.common.proto.compiled.UserCar.CarNumberProto.parseFrom(pack.readBytes());
        UserCar userCar = this.parent.getGarage().getCar(proto.getCarId());
        userCar.getNumber().fromProto(proto);
        this.parent.getMoney().withdraw(Config.SHOP_NUMBERS_COST);
        notifyEvent(this.parent);
        return userCar.getNumber();
    }

    public void swapNumbers(long fromCarId, long toCarId) throws GameException {
        Gdx.app.debug(TAG, "swapNumbers");
        this.policeController.swapNumbers(fromCarId, toCarId);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.swapNumbers.getId());
        pack.writeLong(fromCarId);
        pack.writeLong(toCarId);
        this.connector.sendPack(pack);
    }

    public void updateEnemies(GdxPackListener listener) {
        Gdx.app.debug(TAG, "updateEnemies");
        try {
            this.raceController.updateEnemies();
            Pack pack = Pack.newInstance(Methods.updateEnemies.getId());
            this.connector.sendPack(pack, listener);
        } catch (GameException ex) {
            ex.printStackTrace();
        }
    }

    public UserEnemies handleUpdateEnemies(Pack pack) throws InvalidProtocolBufferException, GameException {
        Gdx.app.debug(TAG, "handleUpdateEnemies");
        if (pack == null || pack.isError()) {
            return null;
        }
        UserEnemies enemies = UserEnemies.valueOf(pack.readBytes());
        this.parent.setEnemies(enemies);
        return enemies;
    }

    public void updatePointsEnemies(GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "updatePointsEnemies");
        this.raceController.updatePointsEnemies();
        Pack pack = Pack.newInstance(Methods.updatePointsEnemies.getId());
        this.connector.sendPack(pack, listener);
    }

    public PointsEnemies handleUpdatePointsEnemies(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleUpdatePointsEnemies");
        if (pack == null || pack.isError()) {
            return null;
        }
        PointsEnemies enemies = PointsEnemies.valueOf(pack.readBytes());
        this.raceController.updatePointsEnemies(enemies);
        return enemies;
    }

    public void createRace(StartParams params, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "createRace");
        this.raceController.createRace(params);
        Pack pack = Pack.newInstance(Methods.createRace.getId());
        pack.writeBytes(params.toProto().toByteArray());
        this.connector.sendPack(pack, listener);
    }

    public CreateRaceResult handleCreateRace(StartParams params, Pack pack) throws GameException {
        Enemy enemy = null;
        Gdx.app.debug(TAG, "handleCreateRace");
        if (params == null || pack == null || pack.isError()) {
            return null;
        }
        if (pack.isHasBytes()) {
            Track track = Track.valueOf(pack.readBytes());
            if (pack.isHasBytes()) {
                enemy = params.getType().equals(RaceType.ONLINE) ? NetEnemy.valueOf(pack.readBytes()) : Enemy.valueOf(pack.readBytes());
            }
            CreateRaceResult result = new CreateRaceResult(params, track, enemy);
            this.raceController.startRace(enemy, track, params);
            notifyEvent(this.parent);
            return result;
        }
        throw new GameException(Error.INVALID_PACK);
    }

    public void getRaceAward(FinishParams params, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "getRaceAward");
        this.raceController.getRaceAward(params);
        Pack pack = Pack.newInstance(Methods.getRaceAward.getId());
        pack.writeBytes(params.toProto().toByteArray());
        this.connector.sendPack(pack, listener);
    }

    public RaceAward handleGetRaceAward(FinishParams params, Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleGetRaceAward");
        if (pack == null || !pack.isOk()) {
            return null;
        }
        RaceAward raceAward = RaceAward.valueOf(pack.readBytes());
        this.raceController.endRace(raceAward, params);
        notifyEvent(this.parent);
        return raceAward;
    }

    public void brakeRace() throws GameException {
        this.raceController.brakeRace();
        Pack pack = Pack.newInstance(Methods.brakeRace.getId());
        this.connector.sendPack(pack);
    }

    public void loadMail(PackListener listener) throws GameException {
        Gdx.app.debug(TAG, "loadMail");
        Pack pack = Pack.newInstance(Methods.loadMail.getId());
        this.connector.sendPack(pack, listener);
    }

    public MailBox handleLoadMail(Pack pack) throws InvalidProtocolBufferException, GameException {
        Gdx.app.debug(TAG, "handleLoadMail");
        if (pack == null || pack.isError()) {
            return null;
        }
        MailBox mailBox = this.parent.getMail();
        Mail.MailBoxProto proto = Mail.MailBoxProto.parseFrom(pack.readBytes());
        mailBox.fromProto(proto);
        return mailBox;
    }

    public void sendMail(MailMessage message) throws GameException {
        Gdx.app.debug(TAG, "sendMail");
        this.mailController.sendMail(message);
        Pack pack = Pack.newInstance(Methods.sendMail.getId());
        pack.writeBytes(message.toProto().toByteArray());
        this.connector.sendPack(pack);
    }

    public MailMessage readMail(long id) throws GameException {
        Gdx.app.debug(TAG, "readMail");
        MailMessage message = this.mailController.readMail(id);
        SRGame.getInstance().getGlobalBus().post(new MailMessageEvent.OnReadMailMessageEvent(message)).now();
        SRGame.getInstance().getGlobalBus().post(new MailMessageEvent.OnUpdateUnreadCountEvent()).now();
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.readMail.getId());
        pack.writeLong(id);
        this.connector.sendPack(pack);
        return message;
    }

    public List<MailMessage> readAllMails() throws GameException {
        Gdx.app.debug(TAG, "readAllMails");
        List<MailMessage> messages = this.mailController.readAllMails();
        SRGame.getInstance().getGlobalBus().post(new MailMessageEvent.OnReadAllMailMessagesEvent(messages)).now();
        SRGame.getInstance().getGlobalBus().post(new MailMessageEvent.OnUpdateUnreadCountEvent()).now();
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.readAllMails.getId());
        this.connector.sendPack(pack);
        return messages;
    }

    public void deleteMail(long id) throws GameException {
        Gdx.app.debug(TAG, "deleteMail");
        this.mailController.deleteMail(id);
        MailMessage message = SRGame.getInstance().getUser().getMail().getMail(id);
        if (message != null) {
            SRGame.getInstance().getGlobalBus().post(new MailMessageEvent.OnDeleteMailMessageEvent(message)).now();
        }
        SRGame.getInstance().getGlobalBus().post(new MailMessageEvent.OnUpdateUnreadCountEvent()).now();
        Pack pack = Pack.newInstance(Methods.deleteMail.getId());
        pack.writeLong(id);
        this.connector.sendPack(pack);
    }

    public List<Long> deleteReadedMails() throws GameException {
        Gdx.app.debug(TAG, "deleteReadedMails");
        List<Long> ids = this.mailController.deleteReadedMails();
        SRGame.getInstance().getGlobalBus().post(new MailMessageEvent.OnDeleteReadMailMessageEvent(ids)).now();
        SRGame.getInstance().getGlobalBus().post(new MailMessageEvent.OnUpdateUnreadCountEvent()).now();
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.deleteReadedMails.getId());
        this.connector.sendPack(pack);
        return ids;
    }

    private void onNewMail(MailMessage message) throws GameException {
        Gdx.app.debug(TAG, "onNewMail");
        this.mailController.onNewMail(message);
        SRGame.getInstance().getGlobalBus().post(new MailMessageEvent.OnNewMailEvent(message)).now();
        SRGame.getInstance().getGlobalBus().post(new MailMessageEvent.OnUpdateUnreadCountEvent()).now();
    }

    public void handleOnNewMail(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleOnNewMail");
        if (pack != null && pack.isOk() && pack.getMethod() == Methods.onNewMail.getId()) {
            MailMessage mailMessage = MailMessage.valueOf(pack.readBytes());
            SRGame.getInstance().getGlobalBus().post(new OnNewMailEvent(mailMessage)).now();
            onNewMail(mailMessage);
        }
    }

    public void completeQuest(int id, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "completeQuest");
        this.questController.completeQuest(id);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.completeQuest.getId());
        pack.writeInt(id);
        this.connector.sendPack(pack, listener);
    }

    public void applyQuestAward(Pack pack) throws GameException {
        if (pack != null && pack.isOk() && pack.isHasBytes()) {
            QuestAward award = QuestAward.valueOf(pack.readBytes());
            this.questController.applyQuestAward(award);
            notifyEvent(this.parent);
        }
    }

    public Enemy handleRegisterInTournament(long tournamentId, Pack pack) throws GameException {
        Enemy enemy = null;
        Gdx.app.debug(TAG, "handleRegisterInTournament");
        if (pack != null && pack.isOk()) {
            enemy = pack.isHasBytes() ? Enemy.valueOf(pack.readBytes()) : null;
            this.tournamentController.updateTournamentEnemy(tournamentId, enemy);
        }
        return enemy;
    }

    public void registerInTournament(long tournamentId, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "registerInTournament");
        this.tournamentController.registerInTournament(tournamentId);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.registerInTournament.getId());
        pack.writeLong(tournamentId);
        this.connector.sendPack(pack, listener);
    }

    public Enemy handleGetTournamentEnemy(long tournamentId, Pack pack) throws GameException {
        Enemy enemy = null;
        Gdx.app.debug(TAG, "handleGetTournamentEnemy");
        if (pack != null && pack.isOk()) {
            enemy = pack.isHasBytes() ? Enemy.valueOf(pack.readBytes()) : null;
            this.tournamentController.updateTournamentEnemy(tournamentId, enemy);
        }
        return enemy;
    }

    public void getTournamentEnemy(long tournamentId, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "getTournamentEnemy");
        this.tournamentController.getTournamentEnemy(tournamentId);
        Pack pack = Pack.newInstance(Methods.getTournamentEnemy.getId());
        pack.writeLong(tournamentId);
        this.connector.sendPack(pack, listener);
    }

    public void buyTournamentTry(long tournamentId) throws GameException {
        Gdx.app.debug(TAG, "buyTournamentTry");
        this.tournamentController.buyTournamentTry(tournamentId);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.buyTournamentTry.getId());
        pack.writeLong(tournamentId);
        this.connector.sendPack(pack);
    }

    public void handleOnTournamentSchedule(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleOnTournamentSchedule");
        if (pack != null && !pack.isError()) {
            Tournament tournament = Tournament.valueOf(pack.readBytes());
            this.tournamentController.onTournamentSchedule(tournament);
            SRGame.getInstance().getGlobalBus().post(new OnTournamentEvent.OnTournamentScheduleEvent(tournament)).now();
        }
    }

    public void handleOnTournamentStart(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleOnTournamentStart");
        if (pack != null && !pack.isError()) {
            Tournament tournament = Tournament.valueOf(pack.readBytes());
            this.tournamentController.onTournamentStart(tournament);
            SRGame.getInstance().getGlobalBus().post(new OnTournamentEvent.OnTournamentStartEvent(tournament)).now();
        }
    }

    public void handleOnTournamentFinish(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleOnTournamentFinish");
        if (pack != null && !pack.isError()) {
            Tournament tournament = Tournament.valueOf(pack.readBytes());
            this.tournamentController.onTournamentFinish(tournament);
            SRGame.getInstance().getGlobalBus().post(new OnTournamentEvent.OnTournamentFinishEvent(tournament)).now();
        }
    }

    public Top handleUpdateTop(Pack pack) throws InvalidProtocolBufferException, GameException {
        Gdx.app.debug(TAG, "handleUpdateTop");
        if (pack == null || pack.isError()) {
            return null;
        }
        mobi.sr.common.proto.compiled.Top.TopProto proto = mobi.sr.common.proto.compiled.Top.TopProto.parseFrom(pack.readBytes());
        Top top = new Top();
        top.fromProto(proto);
        this.topController.updateTop(top);
        TopPlaceChangeEvent placeChangedEvent = new TopPlaceChangeEvent(top.getPlace());
        SRGame.getInstance().getGlobalBus().post(placeChangedEvent).now();
        TopPlaceChangeEvent ratingChangeEvent = new TopPlaceChangeEvent(top.getRating());
        SRGame.getInstance().getGlobalBus().post(ratingChangeEvent).now();
        return this.parent.getTop();
    }

    public void updateTop(PackListener listener) throws GameException {
        Gdx.app.debug(TAG, "updateTop");
        this.topController.updateTop();
        Pack pack = Pack.newInstance(Methods.updateTop.getId());
        this.connector.sendPack(pack, listener);
    }

    public void handleOnTopPlaceChanged(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleOnTopPlaceChanged");
        if (pack != null && !pack.isError()) {
            int place = pack.readInt();
            this.topController.onTopPlaceChanged(place);
            TopPlaceChangeEvent event = new TopPlaceChangeEvent(place);
            SRGame.getInstance().getGlobalBus().post(event).now();
        }
    }

    public void handleOnTopRatingChanged(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleOnTopRatingChanged");
        if (pack != null && !pack.isError()) {
            int rating = pack.readInt();
            this.topController.onTopRatingChanged(rating);
            TopPlaceChangeEvent event = new TopPlaceChangeEvent(rating);
            SRGame.getInstance().getGlobalBus().post(event).now();
        }
    }

    public ChatMessage createMessage(String message) throws GameException {
        Gdx.app.debug(TAG, "createMessage");
        return this.chatController.createMessage(message);
    }

    public ChatMessage handleOnNewChatMessage(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleOnNewChatMessage");
        if (pack == null || pack.isError()) {
            return null;
        }
        String roomId = pack.readString();
        ChatMessage message = ChatMessage.valueOf(pack.readBytes());
        this.chatController.onNewChatMessage(roomId, message);
        ChatEvents.OnNewMessageEvent event = new ChatEvents.OnNewMessageEvent(roomId, message);
        SRGame.getInstance().getGlobalBus().post(event).now();
        return message;
    }

    public void handleOnDeleteChatMessage(Pack pack) {
        Gdx.app.debug(TAG, "handleOnDeleteChatMessage");
        if (pack != null && !pack.isError()) {
            String roomId = pack.readString();
            long messageId = pack.readLong();
            this.chatController.onDeleteChatMessage(roomId, messageId);
            ChatMessage message = this.chatController.getMessage(roomId, messageId);
            ChatEvents.OnMessageDelete event = new ChatEvents.OnMessageDelete(roomId, message);
            SRGame.getInstance().getGlobalBus().post(event).now();
        }
    }

    public void handleOnChatRace(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleOnChatRace");
        if (pack != null && pack.isOk() && pack.getMethod() == Methods.onChatRace.getId()) {
            UserInfo info = UserInfo.valueOf(pack.readBytes());
            RaceResult result = RaceResult.getById(pack.readInt());
            this.parent.notifyOnChatRace(info, result);
        }
    }

    public void handleUpdateChat(Pack pack) {
        Gdx.app.debug(TAG, "handleUpdateChat");
        if (pack == null || pack.isError()) {
        } else {
            throw new UnsupportedOperationException();
        }
    }

    public void updateChat(PackListener listener) throws GameException {
        Gdx.app.debug(TAG, "updateChat");
        this.chatController.updateChat();
        Pack pack = Pack.newInstance(Methods.updateChat.getId());
        this.connector.sendPack(pack, listener);
    }

    public String sendChatMessage(ChatRoomType type, ChatMessage message) throws GameException {
        Gdx.app.debug(TAG, "sendChatMessage");
        String id = this.chatController.sendChatMessage(type, message);
        Pack pack = Pack.newInstance(Methods.sendChatMessage.getId());
        pack.writeString(type.name());
        pack.writeBytes(message.toProto().toByteArray());
        this.connector.sendPack(pack);
        return id;
    }

    public String sendPrivateChatMessage(ChatMessage message, long toUid) throws GameException {
        Gdx.app.debug(TAG, "sendPrivateChatMessage");
        String id = this.chatController.sendPrivateChatMessage(message, toUid);
        Pack pack = Pack.newInstance(Methods.sendPrivateChatMessage.getId());
        pack.writeBytes(message.toProto().toByteArray());
        pack.writeLong(toUid);
        this.connector.sendPack(pack);
        return id;
    }

    public void getTelegramRegistration(GdxPackListener listener) {
        Pack pack = Pack.newInstance(Methods.getTelegramRegistration.getId());
        this.connector.sendPack(pack, listener);
    }

    public void challengeSelectCar(int challengeId, int challengeTrackId, long carId) throws GameException {
        Gdx.app.debug(TAG, "challengeSelectCar");
        this.challengeController.selectCar(challengeId, challengeTrackId, carId);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.challengeSelectCar.getId());
        pack.writeInt(challengeId);
        pack.writeInt(challengeTrackId);
        pack.writeLong(carId);
        this.connector.sendPack(pack);
    }

    public Blueprint getBlueprint(CarUpgrade carUpgrade) throws GameException {
        Gdx.app.debug(TAG, "getBlueprint");
        return this.craftController.getBlueprint(carUpgrade);
    }

    public Blueprint getBlueprint(long carId, long upgradeId) throws GameException {
        Gdx.app.debug(TAG, "getBlueprint");
        return this.craftController.getBlueprint(carId, upgradeId);
    }

    public List<Tools> getToolsList() {
        Gdx.app.debug(TAG, "getToolsList");
        return this.craftController.getToolsList();
    }

    public void craftUpgrade(long carId, long upgradeId, long blueprintId, GdxPackListener listener) throws GameException {
        craftUpgrade(carId, upgradeId, blueprintId, -1L, listener);
    }

    public void craftUpgrade(long carId, long upgradeId, long blueprintId, long toolsId, GdxPackListener listener) throws GameException {
        Gdx.app.debug(TAG, "craftUpgrade");
        Pack pack = Pack.newInstance(Methods.craftUpgrade.getId());
        pack.writeLong(carId);
        pack.writeLong(upgradeId);
        pack.writeLong(blueprintId);
        pack.writeLong(toolsId);
        this.connector.sendPack(pack, listener);
    }

    public CraftResult handleCraftUpgrade(Pack pack) throws InvalidProtocolBufferException, GameException {
        Gdx.app.debug(TAG, "handleCraftUpgrade");
        if (!checkPack(pack, Methods.craftUpgrade)) {
            return null;
        }
        Craft.CraftResultProto proto = Craft.CraftResultProto.parseFrom(pack.readBytes());
        CraftResult result = new CraftResult();
        result.fromProto(proto);
        this.craftController.applyCraftResult(result);
        notifyEvent(this.parent);
        return result;
    }

    @Deprecated
    public void updateWallet(Long fromTransaction, int limit, GdxPackListener listener) {
        Gdx.app.debug(TAG, "updateWallet");
        Pack pack = Pack.newInstance(Methods.updateWallet.getId());
        pack.writeInt(limit);
        if (fromTransaction != null) {
            pack.writeLong(fromTransaction.longValue());
        }
        this.connector.sendPack(pack, listener);
    }

    public void loadWallet(long uid, Long fromTransaction, int limit, GdxPackListener listener) {
        Gdx.app.debug(TAG, "loadWallet");
        Pack pack = Pack.newInstance(Methods.loadWallet.getId());
        pack.writeLong(uid);
        pack.writeInt(limit);
        if (fromTransaction != null) {
            pack.writeLong(fromTransaction.longValue());
        }
        this.connector.sendPack(pack, listener);
    }

    public Wallet handleWalletResponse(Pack pack) throws InvalidProtocolBufferException, GameException {
        Gdx.app.debug(TAG, "handleWalletResponse");
        if (checkPack(pack, Methods.updateWallet) || checkPack(pack, Methods.loadWallet)) {
            return Wallet.valueOf(pack.readBytes());
        }
        return null;
    }

    public void refuel() throws GameException {
        this.userController.refuelCar();
        Pack pack = Pack.newInstance(Methods.refuel.getId());
        this.connector.sendPack(pack);
        notifyEvent(this.parent);
        Statistics.buyFuel(this.parent.getTimersAndCounters().getRefuelCount());
    }

    public void saveCurrentPaint(long carId, GdxPackListener listener) {
        Pack pack = Pack.newInstance(Methods.saveCurrentPaint.getId());
        pack.writeLong(carId);
        this.connector.sendPack(pack, listener);
    }

    public void handleOnPaintSaved(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleOnPaintSaved");
        if (pack != null && pack.isOk() && pack.getMethod() == Methods.saveCurrentPaint.getId()) {
            long carId = pack.readLong();
            PaintItem paintItem = PaintItem.valueOf(pack.readBytes());
            if (paintItem != null) {
                this.paintController.saveCurrentPaint(carId, paintItem);
            }
        }
    }

    public void applyPaint(long paintId, long carId) throws GameException {
        Pack pack = Pack.newInstance(Methods.applyPaint.getId());
        pack.writeLong(paintId);
        pack.writeLong(carId);
        this.connector.sendPack(pack);
        this.paintController.applyPaint(paintId, carId);
    }

    public void deletePaint(long paintId) {
        Pack pack = Pack.newInstance(Methods.deletePaint.getId());
        pack.writeLong(paintId);
        this.connector.sendPack(pack);
        this.paintController.deletePaint(paintId);
    }

    public void renamePaint(long paintId, String name) throws GameException {
        if (name != null && !name.isEmpty()) {
            Pack pack = Pack.newInstance(Methods.renamePaintItem.getId());
            pack.writeLong(paintId);
            pack.writeString(name);
            this.connector.sendPack(pack);
            this.paintController.renamePaintItem(paintId, name);
        }
    }

    public void sharePaint(long paintId) throws GameException {
        this.paintController.sharePaint(paintId);
        Pack pack = Pack.newInstance(Methods.sharePaint.getId());
        pack.writeLong(paintId);
        this.connector.sendPack(pack);
    }

    public void unSharePaint(long paintId) throws GameException {
        this.paintController.unSharePaint(paintId);
        Pack pack = Pack.newInstance(Methods.unSharePaint.getId());
        pack.writeLong(paintId);
        this.connector.sendPack(pack);
    }

    public void obtainPaint(long paintId, GdxPackListener listener) {
        Pack pack = Pack.newInstance(Methods.obtainPaint.getId());
        pack.writeLong(paintId);
        this.connector.sendPack(pack, listener);
    }

    public PaintItem handleObtainPaint(Pack pack) throws GameException {
        PaintItem paintItem = null;
        Gdx.app.debug(TAG, "handleObtainPaint");
        if (pack != null && pack.isOk() && pack.getMethod() == Methods.obtainPaint.getId() && (paintItem = PaintItem.valueOf(pack.readBytes())) != null) {
            this.paintController.addSharedPaintItem(paintItem);
        }
        return paintItem;
    }

    public void addGameBan(long uid, GdxPackListener listener) throws GameException {
        Pack pack = Pack.newInstance(Methods.addGameBan.getId());
        pack.writeLong(this.parent.getId());
        pack.writeLong(uid);
        pack.writeInt(62208000);
        this.connector.sendPack(pack, listener);
    }

    public void removeGameBan(long uid, GdxPackListener listener) throws GameException {
        Pack pack = Pack.newInstance(Methods.removeGameBan.getId());
        pack.writeLong(this.parent.getId());
        pack.writeLong(uid);
        this.connector.sendPack(pack, listener);
    }

    public void sendSystemMail(long uid, Money money, GdxPackListener listener) {
        Pack pack = Pack.newInstance(Methods.sendSystemMail.getId());
        pack.writeLong(this.parent.getId());
        pack.writeLong(uid);
        pack.writeBytes(money.toProto().toByteArray());
        this.connector.sendPack(pack, listener);
    }

    public void socialUserInvited(SocialType socialType, String id, String rawResponse) {
        Gdx.app.debug(TAG, "socialUserInvited");
        Pack pack = Pack.newInstance(Methods.socialUserInvited);
        pack.writeString(socialType.name());
        pack.writeString(id);
        pack.writeString(rawResponse);
        this.connector.sendPack(pack);
    }

    public void handleOnServerShutdown(Pack pack) throws GameException {
        Gdx.app.debug(TAG, "handleOnServerShutdown");
        if (pack != null && pack.isOk() && pack.getMethod() == Methods.onShutdown.getId()) {
            int seconds = pack.readInt();
            NotificationEvent event = new NotificationEvent(NotificationEventType.ON_SHUTDOWN_EVENT, new Integer(seconds));
            SRGame.getInstance().getGlobalBus().post(event).now();
        }
    }

    public void createLobbyDirect(long withUser) {
        Pack pack = Pack.newInstance(Methods.createLobby.getId());
        pack.writeLong(getUser().getId());
        pack.writeLong(withUser);
        this.connector.sendPack(pack);
    }

    public void setMoney(Money money) throws GameException {
        Gdx.app.debug(TAG, "setMoney");
        this.parent.getMoney().fromProto(money.toProto());
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.setMoney.getId());
        pack.writeBytes(money.toProto().toByteArray());
        this.connector.sendPack(pack);
    }

    public void setFuel(int value) throws GameException {
        Gdx.app.debug(TAG, "setFuel");
        Fuel fuel = this.parent.getFuel();
        fuel.withdrawFuel(fuel.getFuel());
        fuel.addFuel(value);
        notifyEvent(this.parent);
        Pack pack = Pack.newInstance(Methods.setFuel.getId());
        pack.writeInt(value);
        this.connector.sendPack(pack);
    }

    @Deprecated
    private void sendCarEvent(long lobbyId, long carId, CarEvent.CarEventProto.CarEventType type, float value) {
        sendCarEvent(lobbyId, carId, type, value, null, null, 0.0f);
    }

    @Deprecated
    private void sendCarEvent(long lobbyId, long carId, CarEvent.CarEventProto.CarEventType type, float value, CarSyncData syncData, List<CarDataContainer.CarDataProto> carData, float time) {
        Pack pack = Pack.newInstance(Methods.sendCarEvent.getId());
        CarNetEvent event = new CarNetEvent().setType(type).setTimestamp(System.currentTimeMillis()).setData(carData);
        pack.writeBytes(event.toProto().toByteArray());
        this.connector.sendPackWithFlush(pack);
    }

    @Deprecated
    public void readyToRace(long lobbyId, boolean ready) {
        Gdx.app.debug(TAG, "readyToRace");
        Pack pack = Pack.newInstance(Methods.readyToRace.getId());
        pack.writeLong(lobbyId);
        pack.writeInt(ready ? 1 : 0);
        this.connector.sendPack(pack);
    }

    @Deprecated
    public void readyToGo(long lobbyId, long carId, boolean ready) {
        Gdx.app.debug(TAG, "readyToGo");
        Pack pack = Pack.newInstance(Methods.readyToGo.getId());
        pack.writeLong(lobbyId);
        pack.writeLong(carId);
        pack.writeInt(ready ? 1 : 0);
        this.connector.sendPack(pack);
    }

    @Deprecated
    public void pauseRace(long lobbyId, boolean pause) {
        Gdx.app.debug(TAG, "pauseRace");
        Pack pack = Pack.newInstance(Methods.pauseRace.getId());
        pack.writeLong(lobbyId);
        pack.writeInt(pause ? 1 : 0);
        this.connector.sendPack(pack);
    }

    @Deprecated
    public void sendRaceStartTime(long lobbyId, float startTime) {
        Gdx.app.debug(TAG, "sendRaceStartTime");
        Pack pack = Pack.newInstance(Methods.sendRaceStartTime.getId());
        pack.writeLong(lobbyId);
        pack.writeFloat(startTime);
        this.connector.sendPack(pack);
    }

    @Deprecated
    public void sendRaceFinishTime(long lobbyId, long carId, LobbyEventContainer.MemberResultProto.FinishStatus status, float finishTime) {
        Gdx.app.debug(TAG, "sendRaceFinishTime");
        Pack pack = Pack.newInstance(Methods.sendRaceFinishTime.getId());
        pack.writeLong(lobbyId);
        pack.writeLong(carId);
        pack.writeInt(status.getNumber());
        pack.writeFloat(finishTime);
        this.connector.sendPack(pack);
    }

    public int getPing() {
        return this.ping;
    }

    public User getUser() {
        return this.parent;
    }

    public void updateUser(mobi.sr.common.proto.compiled.User.UserProto proto) {
        if (proto != null) {
            this.parent.fromProto(proto);
            notifyEvent(this.parent);
        }
    }

    @Override // mobi.sr.game.utils.observer.Observable
    public void notifyEvent(Object sender) {
        super.notifyEvent(sender);
        UpdateUserEvent event = new UpdateUserEvent(this.parent);
        SRGame.getInstance().getGlobalBus().post(event).now();
    }
}

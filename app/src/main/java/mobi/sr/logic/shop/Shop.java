package mobi.sr.logic.shop;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import mobi.sr.logic.car.base.BaseBrake;
import mobi.sr.logic.car.base.BaseBrakePad;
import mobi.sr.logic.car.base.BaseCamshaft;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.car.base.BaseDifferential;
import mobi.sr.logic.car.base.BaseDisk;
import mobi.sr.logic.car.base.BaseECU;
import mobi.sr.logic.car.base.BaseExhaust;
import mobi.sr.logic.car.base.BaseIntake;
import mobi.sr.logic.car.base.BasePart;
import mobi.sr.logic.car.base.BasePneumo;
import mobi.sr.logic.car.base.BaseSpring;
import mobi.sr.logic.car.base.BaseSuspension;
import mobi.sr.logic.car.base.BaseTimingGear;
import mobi.sr.logic.car.base.BaseTires;
import mobi.sr.logic.car.base.BaseTransmission;
import mobi.sr.logic.car.base.BaseTuning;
import mobi.sr.logic.car.base.BaseTurbo1;
import mobi.sr.logic.car.base.BaseTurbo2;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.database.BlueprintDatabase;
import mobi.sr.logic.database.BrakeDatabase;
import mobi.sr.logic.database.BrakePadDatabase;
import mobi.sr.logic.database.CamshaftDatabase;
import mobi.sr.logic.database.CarDatabase;
import mobi.sr.logic.database.ColorDatabase;
import mobi.sr.logic.database.DecalDatabase;
import mobi.sr.logic.database.DifferentialDatabase;
import mobi.sr.logic.database.DiskDatabase;
import mobi.sr.logic.database.EcuDatabase;
import mobi.sr.logic.database.ExhaustDatabase;
import mobi.sr.logic.database.IntakeDatabase;
import mobi.sr.logic.database.PartDatabase;
import mobi.sr.logic.database.PneumoDatabase;
import mobi.sr.logic.database.SpringDatabase;
import mobi.sr.logic.database.SuspensionDatabase;
import mobi.sr.logic.database.TimingGearDatabase;
import mobi.sr.logic.database.TiresDatabase;
import mobi.sr.logic.database.ToolsDatabase;
import mobi.sr.logic.database.TransmissionDatabase;
import mobi.sr.logic.database.TuningDatabase;
import mobi.sr.logic.database.Turbo1Database;
import mobi.sr.logic.database.Turbo2Database;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.base.BaseBlueprint;
import mobi.sr.logic.items.base.BaseItem;
import mobi.sr.logic.items.base.BaseTools;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class Shop {
    private static Shop instance = null;
    private List<BaseCar> cars = null;
    private List<BaseBrake> brakes = null;
    private List<BaseBrakePad> brakePads = null;
    private List<BaseDisk> disks = null;
    private List<BasePart> parts = null;
    private List<BaseTuning> tuning = null;
    private List<BasePneumo> pneumos = null;
    private List<BaseSpring> springs = null;
    private List<BaseSuspension> suspensions = null;
    private List<BaseTires> tires = null;
    private List<BaseTurbo1> turbos1 = null;
    private List<BaseTurbo2> turbos2 = null;
    private List<BaseTransmission> transmissions = null;
    private List<BaseDifferential> differentials = null;
    private List<BaseDecal> decals = null;
    private List<BaseColor> colors = null;
    private List<BaseBlueprint> blueprints = null;
    private List<BaseTools> tools = null;
    private List<BaseIntake> intake = null;
    private List<BaseExhaust> exhaust = null;
    private List<BaseTimingGear> timingGear = null;
    private List<BaseCamshaft> camshaft = null;
    private List<BaseECU> ecu = null;

    private Shop() {
    }

    public static synchronized Shop getInstance() {
        if (instance == null) {
            instance = new Shop();
        }
        return instance;
    }

    public void updateFromDb() {
        this.cars = new ArrayList(CarDatabase.getCollection());
        this.brakes = new ArrayList(BrakeDatabase.getCollection());
        this.brakePads = new ArrayList(BrakePadDatabase.getCollection());
        this.disks = new ArrayList(DiskDatabase.getCollection());
        this.parts = new ArrayList(PartDatabase.getCollection());
        this.tuning = new ArrayList(TuningDatabase.getCollection());
        this.pneumos = new ArrayList(PneumoDatabase.getCollection());
        this.springs = new ArrayList(SpringDatabase.getCollection());
        this.suspensions = new ArrayList(SuspensionDatabase.getCollection());
        this.tires = new ArrayList(TiresDatabase.getCollection());
        this.turbos1 = new ArrayList(Turbo1Database.getCollection());
        this.turbos2 = new ArrayList(Turbo2Database.getCollection());
        this.transmissions = new ArrayList(TransmissionDatabase.getCollection());
        this.differentials = new ArrayList(DifferentialDatabase.getCollection());
        this.decals = new ArrayList(DecalDatabase.getCollection());
        this.colors = new ArrayList(ColorDatabase.getCollection());
        this.blueprints = new ArrayList(BlueprintDatabase.getCollection());
        this.tools = new ArrayList(ToolsDatabase.getCollection());
        this.intake = new ArrayList(IntakeDatabase.getCollection());
        this.exhaust = new ArrayList(ExhaustDatabase.getCollection());
        this.timingGear = new ArrayList(TimingGearDatabase.getCollection());
        this.camshaft = new ArrayList(CamshaftDatabase.getCollection());
        this.ecu = new ArrayList(EcuDatabase.getCollection());
        Collections.sort(this.cars, new Comparator<BaseCar>() { // from class: mobi.sr.logic.shop.Shop.1
            @Override // java.util.Comparator
            public int compare(BaseCar o1, BaseCar o2) {
                if (o1.getLevel() > o2.getLevel()) {
                    return 1;
                }
                if (o1.getLevel() < o2.getLevel()) {
                    return -1;
                }
                if (o1.getPrice().getGold() > o2.getPrice().getGold()) {
                    return 1;
                }
                if (o1.getPrice().getGold() < o2.getPrice().getGold()) {
                    return -1;
                }
                if (o1.getPrice().getMoney() <= o2.getPrice().getMoney()) {
                    return o1.getPrice().getMoney() < o2.getPrice().getMoney() ? -1 : 0;
                }
                return 1;
            }
        });
        new Comparator<Upgrade>() { // from class: mobi.sr.logic.shop.Shop.2
            @Override // java.util.Comparator
            public int compare(Upgrade o1, Upgrade o2) {
                if (o1.getLevel() > o2.getLevel()) {
                    return 1;
                }
                if (o1.getLevel() < o2.getLevel()) {
                    return -1;
                }
                if (o1.getBaseId() <= o2.getBaseId()) {
                    return o1.getBaseId() < o2.getBaseId() ? -1 : 0;
                }
                return 1;
            }
        };
        Comparator<Upgrade> priceComparator = new Comparator<Upgrade>() { // from class: mobi.sr.logic.shop.Shop.3
            @Override // java.util.Comparator
            public int compare(Upgrade o1, Upgrade o2) {
                if (o1.getPrice().getGold() > o2.getPrice().getGold()) {
                    return 1;
                }
                if (o1.getPrice().getGold() < o2.getPrice().getGold()) {
                    return -1;
                }
                if (o1.getPrice().getMoney() <= o2.getPrice().getMoney()) {
                    return o1.getPrice().getMoney() < o2.getPrice().getMoney() ? -1 : 0;
                }
                return 1;
            }
        };
        Comparator<Upgrade> idComparator = new Comparator<Upgrade>() { // from class: mobi.sr.logic.shop.Shop.4
            @Override // java.util.Comparator
            public int compare(Upgrade o1, Upgrade o2) {
                if (o1.getBaseId() > o2.getBaseId()) {
                    return 1;
                }
                return o1.getBaseId() < o2.getBaseId() ? -1 : 0;
            }
        };
        new Comparator<BaseCar>() { // from class: mobi.sr.logic.shop.Shop.5
            @Override // java.util.Comparator
            public int compare(BaseCar o1, BaseCar o2) {
                if (o1.getBaseId() > o2.getBaseId()) {
                    return 1;
                }
                return o1.getBaseId() < o2.getBaseId() ? -1 : 0;
            }
        };
        Collections.sort(this.brakes, priceComparator);
        Collections.sort(this.brakePads, priceComparator);
        Collections.sort(this.disks, priceComparator);
        Collections.sort(this.parts, priceComparator);
        Collections.sort(this.tuning, priceComparator);
        Collections.sort(this.pneumos, priceComparator);
        Collections.sort(this.springs, priceComparator);
        Collections.sort(this.suspensions, priceComparator);
        Collections.sort(this.tires, idComparator);
        Collections.sort(this.differentials, priceComparator);
        Collections.sort(this.turbos1, priceComparator);
        Collections.sort(this.turbos2, priceComparator);
        Collections.sort(this.transmissions, priceComparator);
        Collections.sort(this.intake, priceComparator);
        Collections.sort(this.exhaust, priceComparator);
        Collections.sort(this.timingGear, priceComparator);
        Collections.sort(this.camshaft, priceComparator);
        Collections.sort(this.ecu, priceComparator);
        Collections.sort(this.colors, new Comparator<BaseColor>() { // from class: mobi.sr.logic.shop.Shop.6
            @Override // java.util.Comparator
            public int compare(BaseColor o1, BaseColor o2) {
                if (o1.getBaseId() > o2.getBaseId()) {
                    return 1;
                }
                return o1.getBaseId() < o2.getBaseId() ? -1 : 0;
            }
        });
        Comparator<BaseItem> itemComparator = new Comparator<BaseItem>() { // from class: mobi.sr.logic.shop.Shop.7
            @Override // java.util.Comparator
            public int compare(BaseItem o1, BaseItem o2) {
                if (o1.getBaseId() > o2.getBaseId()) {
                    return 1;
                }
                return o1.getBaseId() < o2.getBaseId() ? -1 : 0;
            }
        };
        Collections.sort(this.blueprints, itemComparator);
        Collections.sort(this.tools, itemComparator);
        Comparator<BaseDecal> decalComparator = new Comparator<BaseDecal>() { // from class: mobi.sr.logic.shop.Shop.8
            @Override // java.util.Comparator
            public int compare(BaseDecal o1, BaseDecal o2) {
                if (o1.getBaseId() > o2.getBaseId()) {
                    return 1;
                }
                return o1.getBaseId() < o2.getBaseId() ? -1 : 0;
            }
        };
        Collections.sort(this.decals, decalComparator);
    }

    public List<BaseCar> getCars(int shopIndex, int userLevel) {
        List<BaseCar> result = new ArrayList<>();
        for (BaseCar item : this.cars) {
            if (item.getShopIndex() == shopIndex && item.getLevel() <= userLevel) {
                result.add(item);
            }
        }
        return result;
    }

    public List<ShopItem<BaseCar>> getCars(int shopIndex, int userLevel, Money userMoney) {
        List<ShopItem<BaseCar>> result = new ArrayList<>();
        for (BaseCar item : this.cars) {
            if (item.getShopIndex() == shopIndex && item.getLevel() <= userLevel) {
                ShopItem<BaseCar> shopItem = new ShopItem<>(item);
                if (item.getLevel() > userLevel) {
                    shopItem.setLocked(true);
                }
                if (!userMoney.checkMoney(item.getPrice())) {
                    shopItem.setCanBuy(false);
                }
            }
        }
        return result;
    }

    public List<BaseBrake> getBrakes(int shopIndex) {
        List<BaseBrake> result = new ArrayList<>();
        for (BaseBrake item : this.brakes) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseBrakePad> getBrakePads(int shopIndex) {
        List<BaseBrakePad> result = new ArrayList<>();
        for (BaseBrakePad item : this.brakePads) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseDisk> getDisks(int shopIndex) {
        List<BaseDisk> result = new ArrayList<>();
        for (BaseDisk item : this.disks) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseDisk> getDisks(int shopIndex, float radius) {
        List<BaseDisk> result = new ArrayList<>();
        for (BaseDisk item : this.disks) {
            if (item.isSels() && item.getShopIndex() == shopIndex && item.getRadius() == radius) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BasePart> getParts(int shopIndex) {
        List<BasePart> result = new ArrayList<>();
        for (BasePart item : this.parts) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseTuning> getTunings(int shopIndex) {
        List<BaseTuning> result = new ArrayList<>();
        for (BaseTuning item : this.tuning) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BasePneumo> getPneumos(int shopIndex) {
        List<BasePneumo> result = new ArrayList<>();
        for (BasePneumo item : this.pneumos) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseSpring> getSprings(int shopIndex) {
        List<BaseSpring> result = new ArrayList<>();
        for (BaseSpring item : this.springs) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseSuspension> getSuspensions(int shopIndex) {
        List<BaseSuspension> result = new ArrayList<>();
        for (BaseSuspension item : this.suspensions) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseTires> getTires(int shopIndex, float radius) {
        List<BaseTires> result = new ArrayList<>();
        for (BaseTires item : this.tires) {
            if (item.isSels() && item.getShopIndex() == shopIndex && item.getRadius() == radius) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseTires> getTires(int shopIndex) {
        List<BaseTires> result = new ArrayList<>();
        for (BaseTires item : this.tires) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseTurbo1> getTurbos1(int shopIndex) {
        List<BaseTurbo1> result = new ArrayList<>();
        for (BaseTurbo1 item : this.turbos1) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseTurbo2> getTurbos2(int shopIndex) {
        List<BaseTurbo2> result = new ArrayList<>();
        for (BaseTurbo2 item : this.turbos2) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseTransmission> getTransmission(int shopIndex) {
        List<BaseTransmission> result = new ArrayList<>();
        for (BaseTransmission item : this.transmissions) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseDifferential> getDifferential(int shopIndex) {
        List<BaseDifferential> result = new ArrayList<>();
        for (BaseDifferential item : this.differentials) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseDecal> getDecals(int shopIndex) {
        List<BaseDecal> result = new ArrayList<>();
        for (BaseDecal item : this.decals) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseColor> getColors(int shopIndex) {
        List<BaseColor> result = new ArrayList<>();
        for (BaseColor item : this.colors) {
            if (item.isSels() && item.getShopIndex() == shopIndex && item.getType() == BaseColor.ColorType.COLOR) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseColor> getTintColors(int shopIndex) {
        List<BaseColor> result = new ArrayList<>();
        for (BaseColor item : this.colors) {
            if (item.isSels() && item.getShopIndex() == shopIndex && item.getType() == BaseColor.ColorType.TINT) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseBlueprint> getBlueprints(int shopIndex) {
        List<BaseBlueprint> result = new ArrayList<>();
        for (BaseBlueprint item : this.blueprints) {
            if (item.isSels() && item.getShopIndex() == shopIndex && item.getType() == ItemType.BLUEPRINT) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseTools> getTools(int shopIndex) {
        List<BaseTools> result = new ArrayList<>();
        for (BaseTools item : this.tools) {
            if (item.isSels() && item.getShopIndex() == shopIndex && item.getType() == ItemType.TOOLS) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseIntake> getIntake(int shopIndex) {
        List<BaseIntake> result = new ArrayList<>();
        for (BaseIntake item : this.intake) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseExhaust> getExhaust(int shopIndex) {
        List<BaseExhaust> result = new ArrayList<>();
        for (BaseExhaust item : this.exhaust) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseTimingGear> getTimingGear(int shopIndex) {
        List<BaseTimingGear> result = new ArrayList<>();
        for (BaseTimingGear item : this.timingGear) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseCamshaft> getCamshaft(int shopIndex) {
        List<BaseCamshaft> result = new ArrayList<>();
        for (BaseCamshaft item : this.camshaft) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }

    public List<BaseECU> getEcu(int shopIndex) {
        List<BaseECU> result = new ArrayList<>();
        for (BaseECU item : this.ecu) {
            if (item.isSels() && item.getShopIndex() == shopIndex) {
                result.add(item);
            }
        }
        return result;
    }
}

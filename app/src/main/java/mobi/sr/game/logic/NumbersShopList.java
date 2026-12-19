package mobi.sr.game.logic;

import mobi.sr.logic.police.CarNumber;

/* JADX INFO: loaded from: classes3.dex */
public class NumbersShopList {
    private int[] numbers;
    private int region;

    public NumbersShopList(int region, int[] numbers) {
        this.region = region;
        this.numbers = numbers;
    }

    public int getRegion() {
        return this.region;
    }

    public int[] getNumbers() {
        return this.numbers;
    }

    public int length() {
        return this.numbers.length;
    }

    public CarNumber getCarNumber(int index) {
        return CarNumber.valueOf(this.numbers[index], this.region);
    }
}

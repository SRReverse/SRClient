package mobi.square.utils.rectpacker;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Sort;
import java.util.Comparator;
import org.apache.commons.configuration2.tree.DefaultExpressionEngineSymbols;

/* JADX INFO: loaded from: classes2.dex */
public class MaxRectsPacker implements RectPacker {
    private RectPackerSettings settings;
    private RectComparator rectComparator = new RectComparator();
    private FreeRectChoiceHeuristic[] methods = FreeRectChoiceHeuristic.values();
    private MaxRects maxRects = new MaxRects();
    private Sort sort = new Sort();

    public enum FreeRectChoiceHeuristic {
        BestShortSideFit,
        BestLongSideFit,
        BestAreaFit,
        BottomLeftRule,
        ContactPointRule
    }

    public MaxRectsPacker(RectPackerSettings settings) {
        this.settings = settings;
        if (settings.minWidth > settings.maxWidth) {
            throw new RuntimeException("Page min width cannot be higher than max width.");
        }
        if (settings.minHeight > settings.maxHeight) {
            throw new RuntimeException("Page min height cannot be higher than max height.");
        }
    }

    public Array<Page> pack(Array<Rect> inputRects) {
        int nn = inputRects.size;
        for (int i = 0; i < nn; i++) {
            Rect rect = inputRects.get(i);
            rect.width += this.settings.paddingX;
            rect.height += this.settings.paddingY;
        }
        if (this.settings.fast) {
            if (this.settings.rotation) {
                this.sort.sort(inputRects, new Comparator<Rect>() { // from class: mobi.square.utils.rectpacker.MaxRectsPacker.1
                    @Override // java.util.Comparator
                    public int compare(Rect o1, Rect o2) {
                        int n1 = o1.width > o1.height ? o1.width : o1.height;
                        int n2 = o2.width > o2.height ? o2.width : o2.height;
                        return n2 - n1;
                    }
                });
            } else {
                this.sort.sort(inputRects, new Comparator<Rect>() { // from class: mobi.square.utils.rectpacker.MaxRectsPacker.2
                    @Override // java.util.Comparator
                    public int compare(Rect o1, Rect o2) {
                        return o2.width - o1.width;
                    }
                });
            }
        }
        Array<Page> pages = new Array<>();
        while (inputRects.size > 0) {
            Page result = packPage(inputRects);
            pages.add(result);
            inputRects = result.remainingRects;
        }
        return pages;
    }

    private Page packPage(Array<Rect> inputRects) {
        int paddingX = this.settings.paddingX;
        int paddingY = this.settings.paddingY;
        float maxWidth = this.settings.maxWidth;
        float maxHeight = this.settings.maxHeight;
        int edgePaddingX = 0;
        int edgePaddingY = 0;
        if (this.settings.edgePadding) {
            if (this.settings.duplicatePadding) {
                maxWidth -= paddingX;
                maxHeight -= paddingY;
            } else {
                maxWidth -= paddingX * 2;
                maxHeight -= paddingY * 2;
                edgePaddingX = paddingX;
                edgePaddingY = paddingY;
            }
        }
        int minWidth = Integer.MAX_VALUE;
        int minHeight = Integer.MAX_VALUE;
        int nn = inputRects.size;
        for (int i = 0; i < nn; i++) {
            Rect rect = inputRects.get(i);
            minWidth = Math.min(minWidth, rect.width);
            minHeight = Math.min(minHeight, rect.height);
            float width = rect.width - paddingX;
            float height = rect.height - paddingY;
            if (this.settings.rotation) {
                if ((width > maxWidth || height > maxHeight) && (width > maxHeight || height > maxWidth)) {
                    String paddingMessage = (edgePaddingX > 0 || edgePaddingY > 0) ? " and edge padding " + paddingX + "," + paddingY : "";
                    throw new RuntimeException("Image does not fit with max page size " + this.settings.maxWidth + "x" + this.settings.maxHeight + paddingMessage + ": " + rect.name + "[" + width + "," + height + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
                }
            } else {
                if (width > maxWidth) {
                    String paddingMessage2 = edgePaddingX > 0 ? " and X edge padding " + paddingX : "";
                    throw new RuntimeException("Image does not fit with max page width " + this.settings.maxWidth + paddingMessage2 + ": " + rect.name + "[" + width + "," + height + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
                }
                if (height > maxHeight && (!this.settings.rotation || width > maxHeight)) {
                    String paddingMessage3 = edgePaddingY > 0 ? " and Y edge padding " + paddingY : "";
                    throw new RuntimeException("Image does not fit in max page height " + this.settings.maxHeight + paddingMessage3 + ": " + rect.name + "[" + width + "," + height + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
                }
            }
        }
        int minWidth2 = Math.max(minWidth, this.settings.minWidth);
        int minHeight2 = Math.max(minHeight, this.settings.minHeight);
        if (!this.settings.silent) {
            System.out.print("Packing");
        }
        Page bestResult = null;
        if (this.settings.square) {
            int minSize = Math.max(minWidth2, minHeight2);
            int maxSize = Math.min(this.settings.maxWidth, this.settings.maxHeight);
            BinarySearch sizeSearch = new BinarySearch(minSize, maxSize, this.settings.fast ? 25 : 15, this.settings.pot);
            int size = sizeSearch.reset();
            int i2 = 0;
            while (size != -1) {
                Page result = packAtSize(true, size - edgePaddingX, size - edgePaddingY, inputRects);
                if (!this.settings.silent) {
                    i2++;
                    if (i2 % 70 == 0) {
                        System.out.println();
                    }
                    System.out.print(DefaultExpressionEngineSymbols.DEFAULT_PROPERTY_DELIMITER);
                }
                bestResult = getBest(bestResult, result);
                size = sizeSearch.next(result == null);
            }
            if (!this.settings.silent) {
                System.out.println();
            }
            if (bestResult == null) {
                bestResult = packAtSize(false, maxSize - edgePaddingX, maxSize - edgePaddingY, inputRects);
            }
            this.sort.sort(bestResult.outputRects, this.rectComparator);
            bestResult.width = Math.max(bestResult.width, bestResult.height);
            bestResult.height = Math.max(bestResult.width, bestResult.height);
            return bestResult;
        }
        BinarySearch widthSearch = new BinarySearch(minWidth2, this.settings.maxWidth, this.settings.fast ? 25 : 15, this.settings.pot);
        BinarySearch heightSearch = new BinarySearch(minHeight2, this.settings.maxHeight, this.settings.fast ? 25 : 15, this.settings.pot);
        int width2 = widthSearch.reset();
        int i3 = 0;
        int height2 = this.settings.square ? width2 : heightSearch.reset();
        while (true) {
            Page bestWidthResult = null;
            while (width2 != -1) {
                Page result2 = packAtSize(true, width2 - edgePaddingX, height2 - edgePaddingY, inputRects);
                if (!this.settings.silent) {
                    i3++;
                    if (i3 % 70 == 0) {
                        System.out.println();
                    }
                    System.out.print(DefaultExpressionEngineSymbols.DEFAULT_PROPERTY_DELIMITER);
                }
                bestWidthResult = getBest(bestWidthResult, result2);
                width2 = widthSearch.next(result2 == null);
                if (this.settings.square) {
                    height2 = width2;
                }
            }
            bestResult = getBest(bestResult, bestWidthResult);
            if (this.settings.square) {
                break;
            }
            height2 = heightSearch.next(bestWidthResult == null);
            if (height2 == -1) {
                break;
            }
            width2 = widthSearch.reset();
        }
        if (!this.settings.silent) {
            System.out.println();
        }
        if (bestResult == null) {
            bestResult = packAtSize(false, this.settings.maxWidth - edgePaddingX, this.settings.maxHeight - edgePaddingY, inputRects);
        }
        this.sort.sort(bestResult.outputRects, this.rectComparator);
        return bestResult;
    }

    private Page packAtSize(boolean fully, int width, int height, Array<Rect> inputRects) {
        Page result;
        Page bestResult = null;
        int n = this.methods.length;
        for (int i = 0; i < n; i++) {
            this.maxRects.init(width, height);
            if (!this.settings.fast) {
                result = this.maxRects.pack(inputRects, this.methods[i]);
            } else {
                Array<Rect> remaining = new Array<>();
                int ii = 0;
                int nn = inputRects.size;
                while (ii < nn) {
                    Rect rect = inputRects.get(ii);
                    if (this.maxRects.insert(rect, this.methods[i]) == null) {
                        int ii2 = ii;
                        while (ii2 < nn) {
                            remaining.add(inputRects.get(ii2));
                            ii2++;
                        }
                        ii = ii2;
                    }
                    ii++;
                }
                result = this.maxRects.getResult();
                result.remainingRects = remaining;
            }
            if ((!fully || result.remainingRects.size <= 0) && result.outputRects.size != 0) {
                bestResult = getBest(bestResult, result);
            }
        }
        return bestResult;
    }

    private Page getBest(Page result1, Page result2) {
        if (result1 == null) {
            return result2;
        }
        return (result2 == null || result1.occupancy > result2.occupancy) ? result1 : result2;
    }

    static class BinarySearch {
        int current;
        int fuzziness;
        int high;
        int low;
        int max;
        int min;
        boolean pot;

        public BinarySearch(int min, int max, int fuzziness, boolean pot) {
            this.pot = pot;
            this.fuzziness = pot ? 0 : fuzziness;
            this.min = pot ? (int) (Math.log(MathUtils.nextPowerOfTwo(min)) / Math.log(2.0d)) : min;
            this.max = pot ? (int) (Math.log(MathUtils.nextPowerOfTwo(max)) / Math.log(2.0d)) : max;
        }

        public int reset() {
            this.low = this.min;
            this.high = this.max;
            this.current = (this.low + this.high) >>> 1;
            return this.pot ? (int) Math.pow(2.0d, this.current) : this.current;
        }

        public int next(boolean result) {
            if (this.low >= this.high) {
                return -1;
            }
            if (result) {
                this.low = this.current + 1;
            } else {
                this.high = this.current - 1;
            }
            this.current = (this.low + this.high) >>> 1;
            if (Math.abs(this.low - this.high) >= this.fuzziness) {
                return this.pot ? (int) Math.pow(2.0d, this.current) : this.current;
            }
            return -1;
        }
    }

    class MaxRects {
        private int binHeight;
        private int binWidth;
        private final Array<Rect> usedRectangles = new Array<>();
        private final Array<Rect> freeRectangles = new Array<>();

        MaxRects() {
        }

        public void init(int width, int height) {
            this.binWidth = width;
            this.binHeight = height;
            this.usedRectangles.clear();
            this.freeRectangles.clear();
            Rect n = new Rect();
            n.x = 0;
            n.y = 0;
            n.width = width;
            n.height = height;
            this.freeRectangles.add(n);
        }

        public Rect insert(Rect rect, FreeRectChoiceHeuristic method) {
            Rect newNode = scoreRect(rect, method);
            if (newNode.height == 0) {
                return null;
            }
            int numRectanglesToProcess = this.freeRectangles.size;
            int i = 0;
            while (i < numRectanglesToProcess) {
                if (splitFreeNode(this.freeRectangles.get(i), newNode)) {
                    this.freeRectangles.removeIndex(i);
                    i--;
                    numRectanglesToProcess--;
                }
                i++;
            }
            pruneFreeList();
            Rect bestNode = new Rect();
            bestNode.set(rect);
            bestNode.score1 = newNode.score1;
            bestNode.score2 = newNode.score2;
            bestNode.x = newNode.x;
            bestNode.y = newNode.y;
            bestNode.width = newNode.width;
            bestNode.height = newNode.height;
            bestNode.rotated = newNode.rotated;
            this.usedRectangles.add(bestNode);
            return bestNode;
        }

        public Page pack(Array<Rect> rects, FreeRectChoiceHeuristic method) {
            Array<Rect> rects2 = new Array<>(rects);
            while (rects2.size > 0) {
                int bestRectIndex = -1;
                Rect bestNode = new Rect();
                bestNode.score1 = Integer.MAX_VALUE;
                bestNode.score2 = Integer.MAX_VALUE;
                for (int i = 0; i < rects2.size; i++) {
                    Rect newNode = scoreRect(rects2.get(i), method);
                    if (newNode.score1 < bestNode.score1 || (newNode.score1 == bestNode.score1 && newNode.score2 < bestNode.score2)) {
                        bestNode.set(rects2.get(i));
                        bestNode.score1 = newNode.score1;
                        bestNode.score2 = newNode.score2;
                        bestNode.x = newNode.x;
                        bestNode.y = newNode.y;
                        bestNode.width = newNode.width;
                        bestNode.height = newNode.height;
                        bestNode.rotated = newNode.rotated;
                        bestRectIndex = i;
                    }
                }
                if (bestRectIndex == -1) {
                    break;
                }
                placeRect(bestNode);
                rects2.removeIndex(bestRectIndex);
            }
            Page result = getResult();
            result.remainingRects = rects2;
            return result;
        }

        public Page getResult() {
            int w = 0;
            int h = 0;
            for (int i = 0; i < this.usedRectangles.size; i++) {
                Rect rect = this.usedRectangles.get(i);
                w = Math.max(w, rect.x + rect.width);
                h = Math.max(h, rect.y + rect.height);
            }
            Page result = new Page();
            result.outputRects = new Array<>(this.usedRectangles);
            result.occupancy = getOccupancy();
            result.width = w;
            result.height = h;
            return result;
        }

        private void placeRect(Rect node) {
            int numRectanglesToProcess = this.freeRectangles.size;
            int i = 0;
            while (i < numRectanglesToProcess) {
                if (splitFreeNode(this.freeRectangles.get(i), node)) {
                    this.freeRectangles.removeIndex(i);
                    i--;
                    numRectanglesToProcess--;
                }
                i++;
            }
            pruneFreeList();
            this.usedRectangles.add(node);
        }

        private Rect scoreRect(Rect rect, FreeRectChoiceHeuristic method) {
            int width = rect.width;
            int height = rect.height;
            int rotatedWidth = (height - MaxRectsPacker.this.settings.paddingY) + MaxRectsPacker.this.settings.paddingX;
            int rotatedHeight = (width - MaxRectsPacker.this.settings.paddingX) + MaxRectsPacker.this.settings.paddingY;
            boolean rotate = rect.canRotate && MaxRectsPacker.this.settings.rotation;
            Rect newNode = null;
            switch (method) {
                case BestShortSideFit:
                    newNode = findPositionForNewNodeBestShortSideFit(width, height, rotatedWidth, rotatedHeight, rotate);
                    break;
                case BottomLeftRule:
                    newNode = findPositionForNewNodeBottomLeft(width, height, rotatedWidth, rotatedHeight, rotate);
                    break;
                case ContactPointRule:
                    newNode = findPositionForNewNodeContactPoint(width, height, rotatedWidth, rotatedHeight, rotate);
                    newNode.score1 = -newNode.score1;
                    break;
                case BestLongSideFit:
                    newNode = findPositionForNewNodeBestLongSideFit(width, height, rotatedWidth, rotatedHeight, rotate);
                    break;
                case BestAreaFit:
                    newNode = findPositionForNewNodeBestAreaFit(width, height, rotatedWidth, rotatedHeight, rotate);
                    break;
            }
            if (newNode.height == 0) {
                newNode.score1 = Integer.MAX_VALUE;
                newNode.score2 = Integer.MAX_VALUE;
            }
            return newNode;
        }

        private float getOccupancy() {
            int usedSurfaceArea = 0;
            for (int i = 0; i < this.usedRectangles.size; i++) {
                usedSurfaceArea += this.usedRectangles.get(i).height * this.usedRectangles.get(i).width;
            }
            return usedSurfaceArea / (this.binWidth * this.binHeight);
        }

        private Rect findPositionForNewNodeBottomLeft(int width, int height, int rotatedWidth, int rotatedHeight, boolean rotate) {
            int topSideY;
            int topSideY2;
            Rect bestNode = new Rect();
            bestNode.score1 = Integer.MAX_VALUE;
            for (int i = 0; i < this.freeRectangles.size; i++) {
                if (this.freeRectangles.get(i).width >= width && this.freeRectangles.get(i).height >= height && ((topSideY2 = this.freeRectangles.get(i).y + height) < bestNode.score1 || (topSideY2 == bestNode.score1 && this.freeRectangles.get(i).x < bestNode.score2))) {
                    bestNode.x = this.freeRectangles.get(i).x;
                    bestNode.y = this.freeRectangles.get(i).y;
                    bestNode.width = width;
                    bestNode.height = height;
                    bestNode.score1 = topSideY2;
                    bestNode.score2 = this.freeRectangles.get(i).x;
                    bestNode.rotated = false;
                }
                if (rotate && this.freeRectangles.get(i).width >= rotatedWidth && this.freeRectangles.get(i).height >= rotatedHeight && ((topSideY = this.freeRectangles.get(i).y + rotatedHeight) < bestNode.score1 || (topSideY == bestNode.score1 && this.freeRectangles.get(i).x < bestNode.score2))) {
                    bestNode.x = this.freeRectangles.get(i).x;
                    bestNode.y = this.freeRectangles.get(i).y;
                    bestNode.width = rotatedWidth;
                    bestNode.height = rotatedHeight;
                    bestNode.score1 = topSideY;
                    bestNode.score2 = this.freeRectangles.get(i).x;
                    bestNode.rotated = true;
                }
            }
            return bestNode;
        }

        private Rect findPositionForNewNodeBestShortSideFit(int width, int height, int rotatedWidth, int rotatedHeight, boolean rotate) {
            Rect bestNode = new Rect();
            bestNode.score1 = Integer.MAX_VALUE;
            for (int i = 0; i < this.freeRectangles.size; i++) {
                if (this.freeRectangles.get(i).width >= width && this.freeRectangles.get(i).height >= height) {
                    int leftoverHoriz = Math.abs(this.freeRectangles.get(i).width - width);
                    int leftoverVert = Math.abs(this.freeRectangles.get(i).height - height);
                    int shortSideFit = Math.min(leftoverHoriz, leftoverVert);
                    int longSideFit = Math.max(leftoverHoriz, leftoverVert);
                    if (shortSideFit < bestNode.score1 || (shortSideFit == bestNode.score1 && longSideFit < bestNode.score2)) {
                        bestNode.x = this.freeRectangles.get(i).x;
                        bestNode.y = this.freeRectangles.get(i).y;
                        bestNode.width = width;
                        bestNode.height = height;
                        bestNode.score1 = shortSideFit;
                        bestNode.score2 = longSideFit;
                        bestNode.rotated = false;
                    }
                }
                if (rotate && this.freeRectangles.get(i).width >= rotatedWidth && this.freeRectangles.get(i).height >= rotatedHeight) {
                    int flippedLeftoverHoriz = Math.abs(this.freeRectangles.get(i).width - rotatedWidth);
                    int flippedLeftoverVert = Math.abs(this.freeRectangles.get(i).height - rotatedHeight);
                    int flippedShortSideFit = Math.min(flippedLeftoverHoriz, flippedLeftoverVert);
                    int flippedLongSideFit = Math.max(flippedLeftoverHoriz, flippedLeftoverVert);
                    if (flippedShortSideFit < bestNode.score1 || (flippedShortSideFit == bestNode.score1 && flippedLongSideFit < bestNode.score2)) {
                        bestNode.x = this.freeRectangles.get(i).x;
                        bestNode.y = this.freeRectangles.get(i).y;
                        bestNode.width = rotatedWidth;
                        bestNode.height = rotatedHeight;
                        bestNode.score1 = flippedShortSideFit;
                        bestNode.score2 = flippedLongSideFit;
                        bestNode.rotated = true;
                    }
                }
            }
            return bestNode;
        }

        private Rect findPositionForNewNodeBestLongSideFit(int width, int height, int rotatedWidth, int rotatedHeight, boolean rotate) {
            Rect bestNode = new Rect();
            bestNode.score2 = Integer.MAX_VALUE;
            for (int i = 0; i < this.freeRectangles.size; i++) {
                if (this.freeRectangles.get(i).width >= width && this.freeRectangles.get(i).height >= height) {
                    int leftoverHoriz = Math.abs(this.freeRectangles.get(i).width - width);
                    int leftoverVert = Math.abs(this.freeRectangles.get(i).height - height);
                    int shortSideFit = Math.min(leftoverHoriz, leftoverVert);
                    int longSideFit = Math.max(leftoverHoriz, leftoverVert);
                    if (longSideFit < bestNode.score2 || (longSideFit == bestNode.score2 && shortSideFit < bestNode.score1)) {
                        bestNode.x = this.freeRectangles.get(i).x;
                        bestNode.y = this.freeRectangles.get(i).y;
                        bestNode.width = width;
                        bestNode.height = height;
                        bestNode.score1 = shortSideFit;
                        bestNode.score2 = longSideFit;
                        bestNode.rotated = false;
                    }
                }
                if (rotate && this.freeRectangles.get(i).width >= rotatedWidth && this.freeRectangles.get(i).height >= rotatedHeight) {
                    int leftoverHoriz2 = Math.abs(this.freeRectangles.get(i).width - rotatedWidth);
                    int leftoverVert2 = Math.abs(this.freeRectangles.get(i).height - rotatedHeight);
                    int shortSideFit2 = Math.min(leftoverHoriz2, leftoverVert2);
                    int longSideFit2 = Math.max(leftoverHoriz2, leftoverVert2);
                    if (longSideFit2 < bestNode.score2 || (longSideFit2 == bestNode.score2 && shortSideFit2 < bestNode.score1)) {
                        bestNode.x = this.freeRectangles.get(i).x;
                        bestNode.y = this.freeRectangles.get(i).y;
                        bestNode.width = rotatedWidth;
                        bestNode.height = rotatedHeight;
                        bestNode.score1 = shortSideFit2;
                        bestNode.score2 = longSideFit2;
                        bestNode.rotated = true;
                    }
                }
            }
            return bestNode;
        }

        private Rect findPositionForNewNodeBestAreaFit(int width, int height, int rotatedWidth, int rotatedHeight, boolean rotate) {
            Rect bestNode = new Rect();
            bestNode.score1 = Integer.MAX_VALUE;
            for (int i = 0; i < this.freeRectangles.size; i++) {
                int areaFit = (this.freeRectangles.get(i).height * this.freeRectangles.get(i).width) - (width * height);
                if (this.freeRectangles.get(i).width >= width && this.freeRectangles.get(i).height >= height) {
                    int leftoverHoriz = Math.abs(this.freeRectangles.get(i).width - width);
                    int leftoverVert = Math.abs(this.freeRectangles.get(i).height - height);
                    int shortSideFit = Math.min(leftoverHoriz, leftoverVert);
                    if (areaFit < bestNode.score1 || (areaFit == bestNode.score1 && shortSideFit < bestNode.score2)) {
                        bestNode.x = this.freeRectangles.get(i).x;
                        bestNode.y = this.freeRectangles.get(i).y;
                        bestNode.width = width;
                        bestNode.height = height;
                        bestNode.score2 = shortSideFit;
                        bestNode.score1 = areaFit;
                        bestNode.rotated = false;
                    }
                }
                if (rotate && this.freeRectangles.get(i).width >= rotatedWidth && this.freeRectangles.get(i).height >= rotatedHeight) {
                    int leftoverHoriz2 = Math.abs(this.freeRectangles.get(i).width - rotatedWidth);
                    int leftoverVert2 = Math.abs(this.freeRectangles.get(i).height - rotatedHeight);
                    int shortSideFit2 = Math.min(leftoverHoriz2, leftoverVert2);
                    if (areaFit < bestNode.score1 || (areaFit == bestNode.score1 && shortSideFit2 < bestNode.score2)) {
                        bestNode.x = this.freeRectangles.get(i).x;
                        bestNode.y = this.freeRectangles.get(i).y;
                        bestNode.width = rotatedWidth;
                        bestNode.height = rotatedHeight;
                        bestNode.score2 = shortSideFit2;
                        bestNode.score1 = areaFit;
                        bestNode.rotated = true;
                    }
                }
            }
            return bestNode;
        }

        private int commonIntervalLength(int i1start, int i1end, int i2start, int i2end) {
            if (i1end < i2start || i2end < i1start) {
                return 0;
            }
            return Math.min(i1end, i2end) - Math.max(i1start, i2start);
        }

        private int contactPointScoreNode(int x, int y, int width, int height) {
            int score = (x == 0 || x + width == this.binWidth) ? 0 + height : 0;
            if (y == 0 || y + height == this.binHeight) {
                score += width;
            }
            Array<Rect> usedRectangles = this.usedRectangles;
            int n = usedRectangles.size;
            for (int i = 0; i < n; i++) {
                Rect rect = usedRectangles.get(i);
                if (rect.x == x + width || rect.x + rect.width == x) {
                    score += commonIntervalLength(rect.y, rect.y + rect.height, y, y + height);
                }
                if (rect.y == y + height || rect.y + rect.height == y) {
                    score += commonIntervalLength(rect.x, rect.x + rect.width, x, x + width);
                }
            }
            return score;
        }

        private Rect findPositionForNewNodeContactPoint(int width, int height, int rotatedWidth, int rotatedHeight, boolean rotate) {
            int score;
            int score2;
            Rect bestNode = new Rect();
            bestNode.score1 = -1;
            Array<Rect> freeRectangles = this.freeRectangles;
            int n = freeRectangles.size;
            for (int i = 0; i < n; i++) {
                Rect free = freeRectangles.get(i);
                if (free.width >= width && free.height >= height && (score2 = contactPointScoreNode(free.x, free.y, width, height)) > bestNode.score1) {
                    bestNode.x = free.x;
                    bestNode.y = free.y;
                    bestNode.width = width;
                    bestNode.height = height;
                    bestNode.score1 = score2;
                    bestNode.rotated = false;
                }
                if (rotate && free.width >= rotatedWidth && free.height >= rotatedHeight && (score = contactPointScoreNode(free.x, free.y, rotatedWidth, rotatedHeight)) > bestNode.score1) {
                    bestNode.x = free.x;
                    bestNode.y = free.y;
                    bestNode.width = rotatedWidth;
                    bestNode.height = rotatedHeight;
                    bestNode.score1 = score;
                    bestNode.rotated = true;
                }
            }
            return bestNode;
        }

        private boolean splitFreeNode(Rect freeNode, Rect usedNode) {
            if (usedNode.x >= freeNode.x + freeNode.width || usedNode.x + usedNode.width <= freeNode.x || usedNode.y >= freeNode.y + freeNode.height || usedNode.y + usedNode.height <= freeNode.y) {
                return false;
            }
            if (usedNode.x < freeNode.x + freeNode.width && usedNode.x + usedNode.width > freeNode.x) {
                if (usedNode.y > freeNode.y && usedNode.y < freeNode.y + freeNode.height) {
                    Rect newNode = new Rect(freeNode);
                    newNode.height = usedNode.y - newNode.y;
                    this.freeRectangles.add(newNode);
                }
                if (usedNode.y + usedNode.height < freeNode.y + freeNode.height) {
                    Rect newNode2 = new Rect(freeNode);
                    newNode2.y = usedNode.y + usedNode.height;
                    newNode2.height = (freeNode.y + freeNode.height) - (usedNode.y + usedNode.height);
                    this.freeRectangles.add(newNode2);
                }
            }
            if (usedNode.y < freeNode.y + freeNode.height && usedNode.y + usedNode.height > freeNode.y) {
                if (usedNode.x > freeNode.x && usedNode.x < freeNode.x + freeNode.width) {
                    Rect newNode3 = new Rect(freeNode);
                    newNode3.width = usedNode.x - newNode3.x;
                    this.freeRectangles.add(newNode3);
                }
                if (usedNode.x + usedNode.width < freeNode.x + freeNode.width) {
                    Rect newNode4 = new Rect(freeNode);
                    newNode4.x = usedNode.x + usedNode.width;
                    newNode4.width = (freeNode.x + freeNode.width) - (usedNode.x + usedNode.width);
                    this.freeRectangles.add(newNode4);
                }
            }
            return true;
        }

        private void pruneFreeList() {
            Array<Rect> freeRectangles = this.freeRectangles;
            int i = 0;
            int n = freeRectangles.size;
            while (i < n) {
                int j = i + 1;
                while (j < n) {
                    Rect rect1 = freeRectangles.get(i);
                    Rect rect2 = freeRectangles.get(j);
                    if (isContainedIn(rect1, rect2)) {
                        freeRectangles.removeIndex(i);
                        i--;
                        n--;
                        break;
                    } else {
                        if (isContainedIn(rect2, rect1)) {
                            freeRectangles.removeIndex(j);
                            j--;
                            n--;
                        }
                        j++;
                    }
                }
                i++;
            }
        }

        private boolean isContainedIn(Rect a, Rect b) {
            return a.x >= b.x && a.y >= b.y && a.x + a.width <= b.x + b.width && a.y + a.height <= b.y + b.height;
        }
    }

    class RectComparator implements Comparator<Rect> {
        RectComparator() {
        }

        @Override // java.util.Comparator
        public int compare(Rect o1, Rect o2) {
            return o1.name.compareTo(o2.name);
        }
    }
}

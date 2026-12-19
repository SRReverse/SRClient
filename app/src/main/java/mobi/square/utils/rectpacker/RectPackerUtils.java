package mobi.square.utils.rectpacker;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.Array;
import com.vk.sdk.api.model.VKAttachments;
import mobi.square.common.hash.CRC32;

/* JADX INFO: loaded from: classes2.dex */
public class RectPackerUtils {
    public static void drawPages(Array<Page> pages, String path) throws Exception {
        int size = pages.size;
        for (int i = 0; i < size; i++) {
            Page page = pages.get(i);
            Pixmap pixmap = null;
            try {
                Pixmap pixmap2 = new Pixmap(page.width, page.height, Pixmap.Format.RGBA8888);
                try {
                    for (Rect rect : page.outputRects) {
                        long crc32 = CRC32.hashCRC32(rect.name);
                        int p1 = (int) (((-4294967296L) & crc32) >> 32);
                        int p2 = (int) (4294967295L & crc32);
                        int color = (p1 ^ p2) | 255;
                        pixmap2.setColor(color);
                        pixmap2.drawRectangle(rect.x, rect.y, rect.width, rect.height);
                    }
                    PixmapIO.writePNG(Gdx.files.absolute(path).child(VKAttachments.TYPE_WIKI_PAGE + i + ".png"), pixmap2);
                    pixmap2.dispose();
                } catch (Exception e) {
                    pixmap = pixmap2;
                    if (pixmap != null) {
                        pixmap.dispose();
                    }
                    throw e;
                }
            } catch (Exception e2) {
//                ex = e2;
            }
        }
    }
}

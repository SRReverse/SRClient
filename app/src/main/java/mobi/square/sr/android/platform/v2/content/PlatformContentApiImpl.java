package mobi.square.sr.android.platform.v2.content;

import android.app.Activity;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import android.util.Log;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.IntMap;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.canhub.cropper.CropImage;
import com.canhub.cropper.CropImageView;
import java.io.IOException;
import java.io.OutputStream;
import mobi.square.android.IActivityResultHandler;
import mobi.square.android.RequestPermissionsResultHandler;
import mobi.square.sr.android.R;
import mobi.sr.game.SRConfig;
import mobi.sr.game.platform.v2.content.PlatformContentApi;
import mobi.sr.game.platform.v2.content.RequestImageCallback;
import mobi.sr.game.utils.content.FileSystemUtils;

/* JADX INFO: loaded from: classes2.dex */
public class PlatformContentApiImpl implements PlatformContentApi, IActivityResultHandler, RequestPermissionsResultHandler {
    public static final int DECAL_IMAGE_PICK_CODE = 756;
    public static final int REQUEST_STORAGE_PERMISSION_CODE = 333;
    private static final String TAG = "PlatformContentApiImpl";
    private Context context;
    private long userCarId;
    private IntMap<RequestImageCallback> callbacks = new IntMap<>();

    public PlatformContentApiImpl(Context context) {
        this.context = context;
    }

    public static String getPath(Context context, Uri uri) {
        boolean isKitKat = Build.VERSION.SDK_INT >= 19;
        if (isKitKat && DocumentsContract.isDocumentUri(context, uri)) {
            if (isExternalStorageDocument(uri)) {
                String docId = DocumentsContract.getDocumentId(uri);
                String[] split = docId.split(":");
                if ("primary".equalsIgnoreCase(split[0])) {
                    return Environment.getExternalStorageDirectory() + "/" + split[1];
                }
                return null;
            }
            if (isDownloadsDocument(uri)) {
                String id = DocumentsContract.getDocumentId(uri);
                Uri contentUri = ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"), Long.valueOf(id).longValue());
                return getDataColumn(context, contentUri, null, null);
            }
            if (!isMediaDocument(uri)) {
                return null;
            }
            String docId2 = DocumentsContract.getDocumentId(uri);
            String[] split2 = docId2.split(":");
            String type = split2[0];
            Uri contentUri2 = null;
            if ("image".equals(type)) {
                contentUri2 = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            } else if ("video".equals(type)) {
                contentUri2 = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
            } else if ("audio".equals(type)) {
                contentUri2 = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            }
            String[] selectionArgs = {split2[1]};
            return getDataColumn(context, contentUri2, "_id=?", selectionArgs);
        }
        if (FirebaseAnalytics.Param.CONTENT.equalsIgnoreCase(uri.getScheme())) {
            if (isGooglePhotosUri(uri)) {
                return uri.getLastPathSegment();
            }
            return getDataColumn(context, uri, null, null);
        }
        if ("file".equalsIgnoreCase(uri.getScheme())) {
            return uri.getPath();
        }
        return null;
    }

    public static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }

    public static boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    public static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }

    public static boolean isGooglePhotosUri(Uri uri) {
        return "com.google.android.apps.photos.content".equals(uri.getAuthority());
    }

    public static String getDataColumn(Context context, Uri uri, String selection, String[] selectionArgs) {
        Cursor cursor = null;
        String[] projection = {"_data"};
        try {
            cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null);
            if (cursor == null || !cursor.moveToFirst()) {
                return null;
            }
            int column_index = cursor.getColumnIndexOrThrow("_data");
            String string = cursor.getString(column_index);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    @Override // mobi.sr.game.platform.v2.content.PlatformContentApi
    public void requestImageForDecal(long userCarId, RequestImageCallback callback) {
        if (this.context instanceof Activity) {
            if (ContextCompat.checkSelfPermission(this.context, "android.permission.READ_EXTERNAL_STORAGE") != 0) {
                this.userCarId = userCarId;
                this.callbacks.put(DECAL_IMAGE_PICK_CODE, callback);
                ActivityCompat.requestPermissions((Activity) this.context, new String[]{"android.permission.READ_EXTERNAL_STORAGE"}, 333);
            } else {
                this.callbacks.put(DECAL_IMAGE_PICK_CODE, callback);
                this.userCarId = userCarId;
                CropImage.activity(null).setGuidelines(CropImageView.Guidelines.ON).setCropShape(CropImageView.CropShape.RECTANGLE).setAllowFlipping(false).setFixAspectRatio(false).setOutputCompressFormat(Bitmap.CompressFormat.PNG).setOutputCompressQuality(100).start((Activity) this.context);
            }
        }
    }

    @Override // mobi.square.android.RequestPermissionsResultHandler
    public boolean handleRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case 333:
                if (grantResults.length > 0 && grantResults[0] == 0) {
                    requestImageForDecal(this.userCarId, this.callbacks.remove(DECAL_IMAGE_PICK_CODE));
                }
                return true;
            default:
                return false;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // mobi.square.android.IActivityResultHandler
    public boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 203) {
            RequestImageCallback callback = this.callbacks.remove(DECAL_IMAGE_PICK_CODE);
            switch (resultCode) {
                case -1:
                    handleDecalImageRequest(data, callback);
                    break;
                case 204:
                    CropImage.ActivityResult result = CropImage.getActivityResult(data);
                    Exception exception = result.getError();
                    exception.printStackTrace();
                    callback.onImageRequested(false, null);
                    break;
            }
        }
        return false;
    }

    @Override // mobi.sr.game.platform.v2.content.PlatformContentApi
    public Texture getTextureFromWebP(FileHandle webpFile) {
        Bitmap webp = BitmapFactory.decodeFile(webpFile.file().getAbsolutePath());
        Texture texture = new Texture(webp.getWidth(), webp.getHeight(), Pixmap.Format.RGBA8888);
        GLES20.glBindTexture(GL20.GL_TEXTURE_2D, texture.getTextureObjectHandle());
        GLUtils.texImage2D(GL20.GL_TEXTURE_2D, 0, webp, 0);
        GLES20.glBindTexture(GL20.GL_TEXTURE_2D, 0);
        webp.recycle();
        webpFile.file().setLastModified(System.currentTimeMillis());
        return texture;
    }

    @Override // mobi.sr.game.platform.v2.content.PlatformContentApi
    public void sendImage(FileHandle image) {
        if (this.context != null) {
            try {
                Intent share = new Intent("android.intent.action.SEND");
                share.setType("image/*");
                Uri uri = FileProvider.getUriForFile(this.context, "mobi.square.sr.fileprovider", image.file());
                share.putExtra("android.intent.extra.STREAM", uri);
                try {
                    share.putExtra("android.intent.extra.TEXT", this.context.getString(R.string.share_text));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                share.addFlags(1);
                this.context.startActivity(Intent.createChooser(share, this.context.getString(R.string.share_screenshot)));
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
    }

    private void handleDecalImageRequest(Intent data, RequestImageCallback callback) {
        Log.d(TAG, "handleDecalImageRequest: " + data);
        FileHandle root = Gdx.files.local(SRConfig.USER_DECALS_DIR);
        if (!root.exists()) {
            root.mkdirs();
        }
        Log.d(TAG, "Use user decals dir: " + root.path());
        CropImage.ActivityResult result = CropImage.getActivityResult(data);
        String imagePath = getPath(this.context, result.getUri());
        Log.d(TAG, "Image path: " + imagePath);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(imagePath, options);
        options.inSampleSize = calculateInSampleSize(options, 400, 400);
        options.inJustDecodeBounds = false;
        Bitmap cropped = BitmapFactory.decodeFile(imagePath, options);
        boolean scale = cropped.getWidth() > 400 || cropped.getHeight() > 400;
        Bitmap decalBitmap = cropped;
        if (scale) {
            float scaleFactor = 400.0f / Math.max(cropped.getWidth(), cropped.getHeight());
            int scaledWidth = MathUtils.clamp((int) (cropped.getWidth() * scaleFactor), 0, 400);
            int scaledHeight = MathUtils.clamp((int) (cropped.getHeight() * scaleFactor), 0, 400);
            decalBitmap = Bitmap.createScaledBitmap(cropped, scaledWidth, scaledHeight, false);
        }
        FileHandle target = FileSystemUtils.getTargetFileForDecal(PlatformContentApi.DECAL_FILENAME_PATTERN);
        OutputStream out = null;
        try {
            out = target.write(false);
            decalBitmap.compress(Bitmap.CompressFormat.WEBP, 20, out);
            cropped.recycle();
            if (!decalBitmap.isRecycled()) {
                decalBitmap.recycle();
            }
            try {
                out.flush();
                out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            Log.d(TAG, "Success write to target: " + target);
            callback.onImageRequested(true, target);
        } catch (Throwable th) {
            try {
                out.flush();
                out.close();
            } catch (IOException e2) {
                e2.printStackTrace();
            }
            throw th;
        }
    }

    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;
        if (height > reqHeight || width > reqWidth) {
            int halfHeight = height / 2;
            int halfWidth = width / 2;
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }
}

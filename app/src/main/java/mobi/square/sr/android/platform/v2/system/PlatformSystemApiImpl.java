package mobi.square.sr.android.platform.v2.system;

import android.app.Activity;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Debug;
import com.badlogic.gdx.utils.StringBuilder;
import java.util.Locale;
import mobi.square.common.util.SquareUtils;
import mobi.sr.game.platform.v2.system.IPlatformSystemApi;

/* JADX INFO: loaded from: classes2.dex */
public class PlatformSystemApiImpl implements IPlatformSystemApi, SensorEventListener {
    private float accelerometerRange;
    private Activity activity;
    private Debug.MemoryInfo memoryInfo = new Debug.MemoryInfo();

    public PlatformSystemApiImpl(Activity activity) {
        this.activity = activity;
        SensorManager sensorManager = (SensorManager) activity.getSystemService("sensor");
        Sensor accelerometer = sensorManager.getDefaultSensor(1);
        if (accelerometer != null) {
            this.accelerometerRange = accelerometer.getMaximumRange();
            sensorManager.registerListener(this, accelerometer, 3);
        }
    }

    @Override // mobi.sr.game.platform.v2.system.IPlatformSystemApi
    public Locale getLocale() {
        return Locale.getDefault();
    }

    @Override // mobi.sr.game.platform.v2.system.IPlatformSystemApi
    public String getMemoryInfo() {
        Debug.MemoryInfo info = this.memoryInfo;
        Debug.getMemoryInfo(info);
        StringBuilder builder = new StringBuilder();
        builder.append("TotalPrivateDirty: ").append(SquareUtils.humanReadableByteCount(info.getTotalPrivateDirty() * 1024, false)).append('\n');
        builder.append("TotalPss: ").append(SquareUtils.humanReadableByteCount(info.getTotalPss() * 1024, false)).append('\n');
        builder.append("TotalSharedDirty: ").append(SquareUtils.humanReadableByteCount(info.getTotalSharedDirty() * 1024, false));
        return builder.toString();
    }

    @Override // mobi.sr.game.platform.v2.system.IPlatformSystemApi
    public boolean isKeepScreenOnAvailable() {
        return true;
    }

    @Override // mobi.sr.game.platform.v2.system.IPlatformSystemApi
    public void setKeepScreenOn(final boolean keepScreenOn) {
        this.activity.runOnUiThread(new Runnable() { // from class: mobi.square.sr.android.platform.v2.system.PlatformSystemApiImpl.1
            @Override // java.lang.Runnable
            public void run() {
                if (keepScreenOn) {
                    PlatformSystemApiImpl.this.activity.getWindow().addFlags(128);
                } else {
                    PlatformSystemApiImpl.this.activity.getWindow().clearFlags(128);
                }
            }
        });
    }

    @Override // mobi.sr.game.platform.v2.system.IPlatformSystemApi
    public float getAccelerometerMaximumRange() {
        return this.accelerometerRange;
    }

    @Override // android.hardware.SensorEventListener
    public void onSensorChanged(SensorEvent event) {
    }

    @Override // android.hardware.SensorEventListener
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        if (sensor != null) {
            this.accelerometerRange = sensor.getMaximumRange();
        }
    }
}

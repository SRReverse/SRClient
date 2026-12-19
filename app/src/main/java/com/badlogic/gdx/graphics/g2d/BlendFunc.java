package com.badlogic.gdx.graphics.g2d;

import com.badlogic.gdx.graphics.GL20;

/* JADX INFO: loaded from: classes.dex */
public class BlendFunc {
    public int dstFunc;
    public int dstFuncAlpha;
    public int srcFunc;
    public int srcFuncAlpha;
    public static final BlendFunc SCREEN = new BlendFunc(1, GL20.GL_ONE_MINUS_SRC_COLOR);

    public BlendFunc() {
    }

    public BlendFunc(int srcFunc, int dstFunc) {
        this.srcFunc = srcFunc;
        this.srcFuncAlpha = srcFunc;
        this.dstFunc = dstFunc;
        this.dstFuncAlpha = dstFunc;
    }

    public BlendFunc(int srcFunc, int srcFuncAlpha, int dstFunc, int dstFuncAlpha) {
        this.srcFunc = srcFunc;
        this.srcFuncAlpha = srcFuncAlpha;
        this.dstFunc = dstFunc;
        this.dstFuncAlpha = dstFuncAlpha;
    }
}

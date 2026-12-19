package com.badlogic.gdx.graphics.g2d;

/* JADX INFO: loaded from: classes.dex */
public interface IBlendFunc {
    void disableBlending();

    void enableBlending();

    int getBlendDstFunc();

    int getBlendDstFuncAlpha();

    int getBlendSrcFunc();

    int getBlendSrcFuncAlpha();

    boolean isBlendingEnabled();

    void popBlendFunc();

    void pushBlendFunc();

    void setBlendFunction(int i, int i2, int i3, int i4);

    void setBlendFunction(BlendFunc blendFunc);
}

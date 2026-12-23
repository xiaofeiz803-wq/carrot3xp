package com.fujiang.carrot3xp;

public class NativeHook {
    public static native void setRatio(int r);
    public static native int getRatio();
    public static native boolean isHooked();
}
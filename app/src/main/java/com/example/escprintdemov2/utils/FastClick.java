package com.example.escprintdemov2.utils;

public class FastClick {
    private static final int MIN_CLICK_DELAY_TIME = 1000;
    private static long lastClickTime;

    //TODO:2024-06-15 --> 加时间戳 防止暴力点击
    /*public static boolean isFastClick() {
        long currentTime = System.currentTimeMillis();
        boolean isFast = (currentTime - lastClickTime) < MIN_CLICK_DELAY_TIME;
        if (!isFast) {
            lastClickTime = currentTime;
        }
        return !isFast;
    }*/

    public static boolean isFastClick() {
        long currentTime = System.currentTimeMillis();
        long timeInterval = currentTime - lastClickTime;
        if (timeInterval < MIN_CLICK_DELAY_TIME) {
            return true;
        }
        lastClickTime = currentTime;
        return false;
    }
    //TODO:END
}

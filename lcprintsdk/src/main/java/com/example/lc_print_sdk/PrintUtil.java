package com.example.lc_print_sdk;//package com.example.print_sdk;

import android.bld.PrintManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;

//import io.flutter.plugin.common.MethodChannel;
/**
 * S60A的SDK
 */

/**
 * Created by JinXing
 * on 2021/8/12
 */
public class PrintUtil /*implements MethodChannel.MethodCallHandler*/ {

//    private MethodChannel methodChannel;
    private static final String TAG = "Printer";
    private static PrintManager printManager=null;
    private PrinterBinderListener mListener=null;
    public interface PrinterBinderListener extends android.bld.print.aidl.PrinterBinderListener {
        void onPrintCallback(int state);
        void onVersion(String version);

    }
    //获取实例
    //懒汉
    private static PrintUtil singleCase = null;
    public static synchronized PrintUtil getInstance(Context context) {
        if (singleCase == null) {
            try {
                singleCase = new PrintUtil();
                printManager=PrintManager.getDefaultInstance (context);
                printManager.open ();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return singleCase;
    }


    public static synchronized void setPrintEventListener(PrinterBinderListener aListener) {
        printManager.addPrintListener (aListener);
        aListener.onVersion (printManager.getPrinterVer ());
    }

    public static synchronized void removePrintListener(PrinterBinderListener aListener) {
        printManager.removePrintListener (aListener);
    }

    public static synchronized String getVersion() {
        return printManager.getPrinterVer ();
    }

    public static synchronized void open() {
        printManager.open ();
    }

    public static synchronized void close() {
        printManager.close ();
    }

    //TODO：2024-10-23 --> 设置获取浓度、兼容新旧OS
    /*public static long newVer = 202410230000L;
    public static long nowVer = Long.parseLong(printManager.getPrinterVer().substring(1));*/

    public static synchronized void printConcentration(int density) {
        long newVer = 202410230000L;
        long nowVer = Long.parseLong(printManager.getPrinterVer().substring(1));
        Log.d ("aa", "(int)Math.ceil(density/4): "+(((int)Math.ceil(density/4))+1));
        if (nowVer >= newVer){//新版本
            printManager.setDensityEx(density);
            printManager.setDensity (((int)Math.ceil(density/4))+1);
        } else { //旧版本
            printManager.setDensity (((int)Math.ceil(density/4))+1);
//            printManager.setDensity (((int)Math.floor(density/4)+1));
        }
    }

    public static synchronized int getConcentration() {
        long newVer = 202410230000L;
        long nowVer = Long.parseLong(printManager.getPrinterVer().substring(1));
        if (nowVer >= newVer) {//新版本
            return printManager.getDensityEx();
        } else {//旧版本
            return printManager.getDensity ()*4;
        }
    }
    //TODO：end

    public static synchronized void resetPrint() {
        printManager.reset ();
    }

    public static synchronized void printFontSize(int fontSize) {
        printManager.setFontSize (fontSize);
    }

    public static synchronized int getFontSize() {
        return printManager.getFontSize ();
    }

    public static synchronized void printTextBold(boolean fontBold) {
        printManager.setFontBold (fontBold);
    }

    public static synchronized boolean isFontBold() {
        return printManager.isFontBold ();
    }

    public static synchronized void printEnableMark(boolean enable) {
        printManager.setBlackLabel (enable);
    }

    public static synchronized boolean isBlackLabel() {
        return printManager.isBlackLabel ();
    }

    public static synchronized void setUnderLine(boolean enable) {
        printManager.setUnderLine (enable);
    }

    public static synchronized boolean isUnderLine() {
        return printManager.isUnderLine ();
    }

    public static synchronized void setFeedPaperSpace(int space) {
        printManager.setFeedPaperSpace (space);
    }

    public static synchronized int getFeedPaperSpace() {
        return printManager.getFeedPaperSpace ();
    }

    public static synchronized void setUnwindPaperLen(int length) {
        printManager.setUnwindPaperLen (length);
    }

    public static synchronized int getUnwindPaperLen() {
        return printManager.getUnwindPaperLen ();
    }

    public static synchronized void printText(int offset, int fontSize, boolean isBold, boolean isUnderLine, String content) {
        printManager.addText (offset, fontSize, isBold, isUnderLine, content);
    }

    public static synchronized void printText( String content) {
        printManager.addText (PrintConfig.Align.ALIGN_LEFT, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, content);
    }

    public static synchronized void printBarcode(int offset, int height, String content, int barcodeType, int hriPosition) {
        printManager.addBarcode (offset, height, content, barcodeType, hriPosition);
    }

    public static synchronized void printBarcode( int height, String content, int barcodeType) {
        printManager.addBarcode (PrintConfig.Align.ALIGN_CENTER, height, content, barcodeType, PrintConfig.HRIPosition.POSITION_BELOW);
    }

    public static synchronized void printQR(int offset, int height, String content) {
        printManager.addQRCode (offset, height, content);
    }

    public static synchronized void printQR( String content) {
        printManager.addQRCode (PrintConfig.Align.ALIGN_CENTER, 384, content);
    }

    public static synchronized void printBitmap(int offset, Bitmap image) {
        printManager.addImage (offset, image);
    }

    public static synchronized void printBitmap( Bitmap image) {
        printManager.addImage (PrintConfig.Align.ALIGN_CENTER, image);
    }

    public static synchronized void printBitmap(int offset, String imagePath) {
        printManager.addImageFile (offset, imagePath);
    }

    public static synchronized void printBitmap( String imagePath) {
        printManager.addImageFile (PrintConfig.Align.ALIGN_CENTER, imagePath);
    }

    public static synchronized void printLine(int lines) {
        printManager.addLineFeed (lines);
    }

    public static synchronized void start() {
        printManager.start ();
    }

    public static synchronized void setReverse(boolean reverse) {
        printManager.setReverse (reverse);
    }

    public static synchronized boolean isReverse() {
        return printManager.isReverse ();
    }

    public synchronized void printGoToNextMark(int distance) {
        printManager.setFeedPaperSpace(distance);
        printManager.start ();
    }

    public synchronized void printGoToNextMark() {
        printManager.setFeedPaperSpace(1000);
        printManager.start ();
    }

    /**
     * 设置字体库类型
     * @param fontTypePath 字体库的路径：放到设备的/system/fonts/xxx.ttf
     */
    /**public void setFontType(String fontTypePath){
        printManager.setFontType(fontTypePath);
    }**/

    /**
     * 接口功能：设置文本内容间距，单位倍数
     * @param spacing 走纸缝隙大小
     *
     */
    public synchronized void setPrintLineSpacing(float spacing){
       printManager.setLineSpacing (spacing);
    }

    /**
     * 接口功能：获取本内容间距,单位倍数
     */
    public synchronized float getPrintLineSpacing(){
        return  printManager.getLineSpacing ();
    }

    /**
     * 接口功能：获取本内容间距,单位倍数
     */
    public static synchronized int getsupportprint(){
        return  SystemProperties.getInt ("ro.blovedream_support_print",0);
    }


    //TODO:2024-01-18
    /**
     * 接口功能：获取打印机状态
     * @param stateType
     * @return
     */
    public static synchronized int getPrinterState(int stateType){
        return printManager.getPrinterState(stateType);
    }
    //TODO:end


    //TODO:2024-04-16

    /**
     * 返回值384（2寸）或576（3寸），可以兼容处理绘制384或576的bitmap
     * @return
     */
    /*public static synchronized int getPaperWidth(){
        return printManager.getPaperWidth();
    }*/

    /**
     * 黑标校准，包含3步：走纸、拿值、设置值，返回值0为正常值，其他值参照error常量表
     * @return
     */
    /*public static synchronized int calibrate(){
        return printManager.calibrate();
    }*/

    /**
     * 往下设置自定义黑标阈值
     * @param threshold
     * @return
     */
    /*public static synchronized int setThreshold(int threshold){
        return printManager.setThreshold(threshold);
    }*/

    /**
     * 获取黑标阈值，calibrate校准值、或setThreshold自定义值
     * @return
     */
    /*public static synchronized int getThreshold(){
        return printManager.getThreshold();
    }*/

    /**
     * 传入字体绝对路径（公用目录下，比如/storage/emulated/0/xxx.ttf）
     * @param fontTypePath
     */
    public static synchronized void setFontType(String fontTypePath){
        printManager.setFontType(fontTypePath);
    }
    //TODO:end

    //TODO:2024-09-25 --> 获取字体类型
    public static synchronized void getFontType(){
        printManager.getFontType();
    }
    //TODO:END

    //TODO:2024-05-21 --> 接口功能:校准黑标是否用自动还是使用设置的参数。
    //mode 0-默认自动，1-使用设置参数
    /*public static synchronized boolean setMarkMode(int mode){
        return printManager.setBMarkMode(mode);
    }*/
    //TODO:END


    //TODO:2024-02-04
    /*public static synchronized void print(byte[] bs){
        if (this.check_paper) {
            Log.e(TAG, "print: " + ByteUtils.Bytes2HexString(bs));
            int i = 0;
            byte[] var3 = bs;
            int var4 = bs.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                byte by = var3[var5];
                this.mOutputStream.write(by);
                if (i++ >= 512) {
                    this.mOutputStream.flush();
                    i = 0;
                }
            }

            if (i > 0) {
                this.mOutputStream.flush();
            }

        }
    }*/
    //TODO:end

}
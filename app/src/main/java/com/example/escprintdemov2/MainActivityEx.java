    package com.example.escprintdemov2;

    import android.annotation.SuppressLint;
    import android.bld.print.aidl.PrinterBinderListener;
    import android.bld.print.configuration.PrintConfig;
    import android.content.Context;
    import android.graphics.Bitmap;
    import android.graphics.BitmapFactory;
    import android.graphics.Canvas;
    import android.graphics.Color;
    import android.graphics.Paint;
    import android.os.Bundle;
    import android.os.Environment;
    import android.os.Looper;
    import android.util.Log;
    import android.view.View;
    import android.widget.Button;
    import android.widget.EditText;
    import android.widget.Toast;

    import androidx.appcompat.app.AppCompatActivity;

    import com.example.escprintdemov2.utils.BitmapUtils;
    //import com.example.lc_print_sdk.PrintUtil;
    import com.example.lc_print_sdk.PrintUtil;
    import com.google.zxing.BarcodeFormat;
    import com.google.zxing.EncodeHintType;
    import com.google.zxing.MultiFormatWriter;
    import com.google.zxing.WriterException;
    import com.google.zxing.common.BitMatrix;
    import com.google.zxing.qrcode.QRCodeWriter;
    import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

    import java.io.BufferedInputStream;
    import java.io.File;
    import java.io.FileInputStream;
    import java.io.FileNotFoundException;
    import java.io.FileOutputStream;
    import java.io.IOException;
    import java.util.HashMap;
    import java.util.Hashtable;
    import java.util.UUID;

    public class MainActivityEx extends AppCompatActivity implements View.OnClickListener, PrinterBinderListener, PrintUtil.PrinterBinderListener {

        private Button mBtnSetType;
        private Button mBtnLabel;
        private Bitmap mBitmap;
        private Bitmap BlackWhiteBitmap;//打印所需bitmap

        private PrintUtil printUtil;

        private static final String TAG = "LJH###";

        //TODO:2023-12-21
        private Button mButtonPrintPic;
        private Button mButtonPrintBarcode;
        private Button mButtonTestQRCode;
        private Button mButtonTestPrinter;
        private Button mButtonTestPrinterLine;
        private Button mButtonResetPrinter;


        private Button mButtonSetDensityPrinter;
        private Button mButtonGetDensityPrinter;

        private Button mBtnPrintQr;

        private EditText edit_continue_time,edit_density_time;
        private int return_edit_continue_time = 0;
        private int currentPrint = 0;
        //TODO:end

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_label_test);
            mBtnSetType = findViewById(R.id.set_text_type);
            mBtnLabel = findViewById(R.id.btn_print);
            mButtonPrintPic = findViewById(R.id.btn_print_pic);
            mButtonPrintBarcode = findViewById(R.id.btn_print_barcode);
            //add by ljh
            edit_continue_time = findViewById(R.id.edit_continue_time);
            //add end
            //TODO:2024-01-17
            mButtonTestQRCode = findViewById(R.id.btn_print_test_qrcode);
            //TODO:end
            //TODO:2024-01-18
            mButtonTestPrinter = findViewById(R.id.btn_print_test_printCode);
            //TODO:end
            //TODO:2024-01-29
            mButtonTestPrinterLine = findViewById(R.id.btn_print_test_printLine);
            //TODO:end
            //TODO:2024-05-28
            mButtonResetPrinter = findViewById(R.id.btn_print_reset);
            mToast = Toast.makeText(this, null, Toast.LENGTH_SHORT);
            //TODO:END
            mBtnPrintQr = findViewById(R.id.btn_print_qr_test);

            //TODO:2024-10-23
            mButtonSetDensityPrinter= findViewById(R.id.btn_print_setDensity);
            mButtonGetDensityPrinter= findViewById(R.id.btn_print_getDensity);
            edit_density_time = findViewById(R.id.edit_density_time);
            //TODO:END
            mBtnSetType.setOnClickListener(this);
            mBtnLabel.setOnClickListener(this);
            mButtonPrintPic.setOnClickListener(this);
            mButtonPrintBarcode.setOnClickListener(this);
            mButtonTestQRCode.setOnClickListener(this);
            mButtonTestPrinter.setOnClickListener(this);
            mButtonTestPrinterLine.setOnClickListener(this);
            mButtonResetPrinter.setOnClickListener(this);
            mBtnPrintQr.setOnClickListener(this);

            mButtonSetDensityPrinter.setOnClickListener(this);
            mButtonGetDensityPrinter.setOnClickListener(this);


            printUtil = PrintUtil.getInstance(this);
            printUtil.setPrintEventListener(this);
            printUtil.setUnwindPaperLen(55);//微调范围:5-65

            printUtil.printEnableMark (true);//开启黑标
    //        printUtil.printEnableMark (false);//关闭黑标
        }

        @Override
        protected void onDestroy() {
            super.onDestroy();
            printUtil.removePrintListener(this);
        }

        //方框
        public Bitmap drawBoxes(int rows, int columns, int boxWidth, int boxHeight) {
            // 计算总宽度和高度
            int width = columns * boxWidth;
            int height = rows * boxHeight;
            // 创建一个空的 Bitmap
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            // 创建一个 Canvas，将 Bitmap 与 Canvas 关联
            Canvas canvas = new Canvas(bitmap);
            // 创建一个画笔
            Paint paint = new Paint();
            paint.setColor(Color.BLACK); // 设置方框颜色
            paint.setStyle(Paint.Style.STROKE); // 设置描边样式
            paint.setStrokeWidth(2); // 设置描边宽度
            // 画方框
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < columns; col++) {
                    int left = col * boxWidth;
                    int top = row * boxHeight;
                    int right = left + boxWidth;
                    int bottom = top + boxHeight;
                    canvas.drawRect(left, top, right, bottom, paint);
                }
            }
            return bitmap;
        }

        public void printTemplate() {
            Bitmap boxBitmap = drawBoxes(3, 3, 100, 100);
            printUtil.printBitmap(PrintConfig.Align.ALIGN_CENTER, boxBitmap);//打印方框
            printUtil.printGoToNextMark();
        }


        public void setTextType() {
    //        printUtil.printFontSize(1);
    //        printUtil.setFontType("/sdcard/system/fonts/ChivoMono-Regular.ttf");//设置字体库,测试设置字体库
    //        printUtil.setFontType("/sdcard/system/fonts/ChivoMono-Black.ttf");//设置字体库,测试设置字体库
    //        printUtil.setFontType("/sdcard/system/fonts/ChivoMono-Thin.ttf");//设置字体库,测试设置字体库
    //        printUtil.setFontType("/system/fonts/NotoSansGurmukhiUI-Bold.ttf");//设置字体库,测试设置字体库
    //        printUtil.setFontType("/system/fonts/Roboto-Thin.ttf");//设置字体库,测试设置字体库
            printUtil.printEnableMark (false);//开启黑标
    //        printUtil.setFontType("/system/fonts/RobotoCondensed-MediumItalic.ttf");//设置字体库,测试设置字体库
            printUtil.printConcentration(39);
            printUtil.setUnwindPaperLen(20);
            /**
             * monospace.ttf
             * GenJyuuGothic-Monospace-Regular-2.ttf
             */
    //        printUtil.setFontType("/system/fonts/ChivoMono-Regular.ttf");//设置字体库,测试设置字体库
            printUtil.setFontType("/system/fonts/Zfull-GB.ttf");//设置字体库,测试设置字体库
    //        printUtil.setFontType("/system/fonts/ChivoMono-Bold.ttf");//设置字体库,测试设置字体库
    //        printUtil.setFontType("/sdcard/system/fonts/ChivoMono-ExtraBold.ttf");//设置字体库,测试设置字体库
    //        printUtil.setFontType("/sdcard/system/fonts/ChivoMono-ExtraBoldItalic.ttf");//设置字体库,测试设置字体库
        }

        //TODO: 2023-12-19 图片转成bitmap
        private Bitmap testPic() {
            Bitmap bb = null;//add by ljh for test
            if(mBitmap != null){
                int width=mBitmap.getWidth ();
                int height=mBitmap.getHeight ();
                int scay=width / 300;
                if (BlackWhiteBitmap == null) {//打印等比缩放的mBitmap
                    bb = BitmapUtils.compressPic (mBitmap, width / scay, height / scay);
                }
            }
            return bb;
        }

        /**
         * 将本地图片转成Bitmap
         * @param path 已有图片的路径
         * @return
         */
        public static Bitmap openImage(String path) {
            Bitmap bitmap = null;
            try {
                BufferedInputStream bis = new BufferedInputStream(new FileInputStream(path));
                bitmap = BitmapFactory.decodeStream(bis);
                bis.close();
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return bitmap;
        }
        //TODO: 2023-12-19

        private int align_mode = PrintConfig.Align.ALIGN_LEFT;
        private int mode_enlarge = PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE;
        private int mode_enlarge1 = PrintConfig.FontSize.TOP_FONT_SIZE_LARGE;
        private int mode_enlarge2 = PrintConfig.FontSize.TOP_FONT_SIZE_XSUPER;
        private boolean bold = false;
        private boolean underline = false;

        //打印开始
        public void printTemplate(int concentration,int distance) {
    //        Bitmap boxBitmap = drawBoxes(3, 3, 100, 100);
            printUtil.setUnwindPaperLen(60);
            printUtil.printEnableMark (false);//关闭黑标
    //        printUtil.printEnableMark (true);//开启黑标
    //
    //        printUtil.printConcentration(39);
            //设置居左,字体大小为3,未加粗,不加下划线,打印内容...
    //        printUtil.printText("供应商:江苏金发科技新材料有限公司--------------");
    //        printUtil.printText(1,3,false,false,"供应商:江苏金发科技新材料有限公司--------------" + "\n");
            /*printUtil.printText(1,3,false,false,"     System + Service\n" +
                    "       Horstring 5\n" +
                    "      76870 Kandel\n" +
                    "\n" +
                    " KassenID:  fs902-9\n" +
                    " UstID:     311/12345/6789\n" +
                    "\n" +
                    " Internet: www.sus-edv.com\n" +
                    "___________________________\n" +
                    "Beleg Nr.  902.1446.1902000\n" +
                    "Datum      2023-11-30 16:43\n" +
                    "Drucker    9:Alpenrausch\n" +
                    "Bediener   Chef\n" +
                    "___________________________\n" +
                    "Anz. Artikel          Summe\n" +
                    "Pfand35 ...           -3.50\n" +
                    "---------------------------\n" +
                    "Summe:                -3.50 \n" +
                    "---------------------------\n" +
                    "Zwischensumme:        -3.50\n" +
                    "---------------------------\n" +
                    "Zu zahlen:            -3.50\n" +
                    "___________________________\n" +
                    "MwST. Netto  Steuer  Brutto\n" +
                    "0%    -3.50    0.00  -3.50A\n" +
                    "---------------------------\n" +
                    "___________________________\n" +
                    "Bar                   -3.50\n" +
                    "---------------------------\n" +
                    "---------------------------\n" +
                    "\n" +
                    " Alle Preisangaben in Euro \n" +
                    "    Auf Wiedersehen!\n" +
                    "___________________________\n");
            printUtil.printText(1,3,false,false,"BILLING REPORT\n" +
                    "\n" +
                    "------------------------------------------------DATE:22-05-2024                TIME:17:13:52 \n" +
                    "\n" +
                    "       S3-AUSTIN TOWN (140014)  \n" +
                    "\n" +
                    "------------------------------------------------       MRCODE:14001408      READING DAY:3\n" +
                    "\n" +
                    " \n" +
                    "\n" +
                    "             TariffWise Abstract \n" +
                    "\n" +
                    "----------------------------------------------\n" +
                    "\n" +
                    "TARIFF  ASGN   BILLED     CONS           AMT\n" +
                    "\n" +
                    "1LT6    1       1       14560         180129\n" +
                    "\n" +
                    "TOTAL:  1       1       14560         180129");*/
            String strContent1 = "厦门梦幻王国,熊大汉堡店";
            String strContent2 = "啊啊啊啊啊啊啊啊";
            String strContent3 = "abcdefghijhlmnopqrst";
            String strContent4 = "                                              ";

            printUtil.printText (align_mode, 48, bold, underline, strContent1);
            printUtil.printLine(1);
            printUtil.printText (align_mode, 48, bold, underline, strContent2);
            printUtil.printLine(1);
            printUtil.printText (align_mode, 48, bold, underline, strContent3);
            printUtil.printLine(1);
            printUtil.printText(align_mode, 48, bold, true, strContent4);
    //        printUtil.printText("厦门梦幻王国,熊大汉堡店");
    //        printUtil.printBitmap(PrintConfig.Align.ALIGN_CENTER, boxBitmap);//打印方框
    //        printUtil.printBitmap(openImage("res/drawable/b.png"));
    //        Bitmap bitmap2 = BitmapFactory.decodeResource(this.getResources(), R.drawable.b); //R.drawable.test1);
    //        bitmap2 = BitmapUtils.compressPic(bitmap2, 380, 261, 80);
    //        printUtil.printBitmap(bitmap2);
            printUtil.printLine(distance);//打印空行
    //        printUtil.printLine(10);
            printUtil.start();
    //        printUtil.printLine(10);
    //        printUtil.printGoToNextMark();
        }


        //TODO: 2023-12-21 : 添加图片打印的方法
        private void printPic() {
    //        printUtil.printQR("1234567890");
            /*printUtil.printText("测试"+"\n");
            printUtil.printText("这是一个二维码"+"\n");*/
    //        printUtil.setFeedPaperSpace(550);
            Integer text = R.drawable.c;
            Bitmap bitmap2 = BitmapFactory.decodeResource(this.getResources(), R.drawable.o); //R.drawable.test1);
    //        bitmap2 = BitmapUtils.compressPic(bitmap2, 199, 453, 80);
            saveBitmap(this,bitmap2);
            printUtil.printBitmap(2,bitmap2);
    //        printUtil.printQR("123456");
    //        printUtil.printLine(2);
    //        printUtil.printBitmap("../res/drawable/a.jpg");
    //        printUtil.printBarcode();
    //        printUtil.printLine(10);
            printUtil.printGoToNextMark();
    //        printUtil.start();
        }
        //TODO: end

        //TODO:2025-04-29 --> 打印二维码
        private void printQRTest(){
            printUtil.printQR(PrintConfig.Align.ALIGN_LEFT,100,"EGG:ID");
            printUtil.printGoToNextMark();
        }
        //TODO:end

        //TODO: 2023-12-22 : 添加条码打印的方法
        private void printCode() {
    //        printUtil.printBarcode(2,100,"1234567890",PrintConfig.BarCodeType.TOP_TYPE_CODE39,PrintConfig.HRIPosition.POSITION_BELOW);
    //        printUtil.printBarcode(2, 100, "692116851128", PrintConfig.BarCodeType.TOP_TYPE_CODE39, PrintConfig.HRIPosition.POSITION_BELOW);//条码长度超过14
            printUtil.printBarcode(2,100,"XSDDX-20240624-",PrintConfig.BarCodeType.TOP_TYPE_CODE128,PrintConfig.HRIPosition.POSITION_BELOW);
    //        printUtil.printText("_____________________________________________");
            printUtil.printLine(10);
    //        printUtil.printEnableMark (true);//开启黑标
    //        printUtil.printText("你好111" + "\n");
    //        printUtil.printLine(1);
    //        printUtil.printText("你好111"+ "\n");
    //        printUtil.printLine(1);
    //        printUtil.printText("你好111"+ "\n");
    //        printUtil.printLine(1);
    //        printUtil.printText("你好111"+ "\n");
    //        printUtil.printLine(1);
            printUtil.start();
    //        printUtil.printGoToNextMark();
        }
        //TODO: end

        //TODO:2023-01-17:测试客户代码
        private void testQRCode(){
            //设置回纸距离
    //        PrintUtil.setUnwindPaperLen(60);
            //设置打印不超过标签下边续
            PrintUtil.printEnableMark(true);
    //        PrintUtil.setUnwindPaperLen(60);
            printUtil.printText("标题");
            // 二维码
            Bitmap bitmap2 = BitmapFactory.decodeResource(this.getResources(), R.drawable.o); //R.drawable.test1);
            bitmap2 = BitmapUtils.compressPic(bitmap2, 384, 208, 80);
            printUtil.printBitmap(bitmap2);
            printUtil.printLine(2);
            printUtil.printText( "奥赛能涡轮增压系统(重庆)有限公司");
            printUtil.printText( "(Accelleron) Material identification");
            //分割线
            //让打印机游标走到下一张标签。
            printUtil.printGoToNextMark();
    //        printUtil.printGoToNextMark(1200);
        }
        //TODO:end

        //TODO:2023-01-18:测试打印机状态
        private int testPrinterState() {
            //printUtil.getPrinterstate();
            Log.e(TAG, "testPrinterState: "+ printUtil.getPrinterState(1));
            int res = printUtil.getPrinterState(1);
            switch (res){
                case 19:
                    Toast.makeText(this, "指令错误状态", Toast.LENGTH_SHORT).show();
                    break;
                case 165:
                    Toast.makeText(this, "输入参数错误状态", Toast.LENGTH_SHORT).show();
                    break;
                case 18:
                    Toast.makeText(this, "数据非法状态", Toast.LENGTH_SHORT).show();
                    break;
                case 7:
                    Toast.makeText(this, "黑标检测状态", Toast.LENGTH_SHORT).show();
                    break;
                case 5:
                    Toast.makeText(this, "正在走纸状态", Toast.LENGTH_SHORT).show();
                    break;
                case 1:
                    Toast.makeText(this, "设备忙状态", Toast.LENGTH_SHORT).show();
                    break;
                case 16:
                    Toast.makeText(this, "设备未打开状态", Toast.LENGTH_SHORT).show();
                    break;
                case 4:
                    Toast.makeText(this, "低电状态", Toast.LENGTH_SHORT).show();
                    break;
                case 6:
                    Toast.makeText(this, "正在打印状态", Toast.LENGTH_SHORT).show();
                    break;
                case 20:
                    Toast.makeText(this, "浓度非法状态", Toast.LENGTH_SHORT).show();
                    break;
                case 17:
                    Toast.makeText(this, "打印数据不能为空状态", Toast.LENGTH_SHORT).show();
                    break;
                case 0:
                    Toast.makeText(this, "正常状态", Toast.LENGTH_SHORT).show();
                    break;
                case 162:
                    Toast.makeText(this, "打印条码错误状态", Toast.LENGTH_SHORT).show();
                    break;
                case 161:
                    Toast.makeText(this, "打印位图错误状态", Toast.LENGTH_SHORT).show();
                    break;
                case 164:
                    Toast.makeText(this, "打印位图宽度溢出状态", Toast.LENGTH_SHORT).show();
                    break;
                case 167:
                    Toast.makeText(this, "Mac 校验错误状态", Toast.LENGTH_SHORT).show();
                    break;
                case 2:
                    Toast.makeText(this, "高温状态", Toast.LENGTH_SHORT).show();
                    break;
                case 166:
                    Toast.makeText(this, "参数错误状态", Toast.LENGTH_SHORT).show();
                    break;
                case 3:
                    Toast.makeText(this, "缺纸状态", Toast.LENGTH_SHORT).show();
                    break;
                case 163:
                    Toast.makeText(this, "打印二维码错误状态", Toast.LENGTH_SHORT).show();
                    break;

                case 160:
                    Toast.makeText(this, "打印文本错误状态", Toast.LENGTH_SHORT).show();
                    break;
                case 255:
                    Toast.makeText(this, "未知错误状态", Toast.LENGTH_SHORT).show();
                    break;
                case 168:
                    Toast.makeText(this, "结果已存在状态", Toast.LENGTH_SHORT).show();
                    break;
                case 169:
                    Toast.makeText(this, "超时状态", Toast.LENGTH_SHORT).show();
                    break;
                default:
                    break;
            }
            //Toast.makeText(this, Integer.valueOf(res).toString(), Toast.LENGTH_SHORT).show();
            return printUtil.getPrinterState(1);//CHECK ALL,返回值为0,-->打印机可用,返回值为3,未装纸
        }
        //TODO:END

        //TODO:2024-01-22
        private void testQRPrint() {
            Bitmap bitmap2 = BitmapFactory.decodeResource(this.getResources(), R.drawable.o); //R.drawable.test1);
            bitmap2 = BitmapUtils.compressPic(bitmap2, 300, 300, 80);
            printUtil.printBitmap(bitmap2);
        }

        //TODO:2024-05-28
        private void testResetPrint(){
            printUtil.resetPrint();
        }
        //TODO:END

        private void testTextPrint() {
            printUtil.printFontSize(3);
            printUtil.printTextBold(true);
            printUtil.printConcentration( 25);
            printUtil.printText("你好11111111111111111111111111111111" +
                    "1111111111111111111111111111111111111" +
                    "1111111111111111111111111111111111111111" +
                    "111111111111111111111111111111111111111111" +
                    "1111111111111111111111111111111111111111111111" +
                    "11111111111111111111111111111111111111111111111111111111");
        }

        private void testStartPrint() {
            testQRPrint();
            testTextPrint();
            testQRPrint();
            testQRPrint();
            testQRPrint();
            printUtil.printLine(8);
            printUtil.start();
        }
        //TODO:END

        //TODO:2024-01-29
        private void testPrintLine(){
    //        printUtil.printText(1,3,false,false,"规格: ");
    //        printUtil.printText(1,3,false,false,"PCBBMS-GD305-LPBF48200-COMM V1.0,TG130");
    //        printUtil.printText("PCBBMS-GD305-LPBF48200-COMM V1.0,TG130" + "\n");
            //printUtil.printText("\n规格:"+"PCBBMS-GD305-LPBF48200-COMM V1.0,TG130" + "\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, "------------------------------------------------------\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_LARGE, true, true, "路边停车缴费\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, "------------------------------------------------------\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, "------------------------------------------------------\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_LARGE, true, true, "路边停车缴费\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, "------------------------------------------------------\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, "------------------------------------------------------\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_LARGE, true, true, "路边停车缴费\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, "------------------------------------------------------\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, "------------------------------------------------------\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_LARGE, true, true, "路边停车缴费\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, "------------------------------------------------------\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, "------------------------------------------------------\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_LARGE, true, true, "路边停车缴费\n");
            printUtil.printText(PrintConfig.Align.ALIGN_CENTER, PrintConfig.FontSize.TOP_FONT_SIZE_MIDDLE, false, false, "------------------------------------------------------\n");
            //printUtil.start();
        }
        //TODO:end

        //TODO:2024-01-30
        private void testPrintOtherQRCode(){
            //printUtil.printText("\n规格:"+"PCBBMS-GD305-LPBF48200-COMM V1.0,TG130" + "\n");
            testPrintLine();
            for (int i=0;i<11;i++) {
                String url = "http://www.baidu.com" + i + "1003";
                //String url = "https://csdn.pucsdn.com/?code=Ce0556694c1455454caec916d4e39383d78937493875496234238994092436895496725034899523486824359243694393427878934yujriuhl09834987879458903945978457789589589895988959854895489548989548954789789578958900954089438093948080934809435094580945809434-04" + i ;
                //Bitmap qrCodeBitmap = createQRCode(url, 300, 300);
    //            String content = url.remove(0);
                Bitmap bitmap = BitmapUtils.encode2dAsBitmap(url, BarcodeFormat.QR_CODE, 300, 300);
                printUtil.printBitmap(bitmap);
                printUtil.printText("\n规格:"+ i +" PCBBMS-GD305-LPBF48200-COMM V1.0,TG130" + "\n");
            }
            printUtil.printText("\n规格:"+"PCBBMS-GD305-LPBF48200-COMM V1.0,TG130" + "\n");
            printUtil.printLine(3);
            //printUtil.start();
        }

        //根据HTTP链接生成QRCode
        public Bitmap createQRCode(String url, int width, int height) {
            try {
                Hashtable<EncodeHintType, Object> hints = new Hashtable<EncodeHintType, Object>();
                hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
                hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
                hints.put(EncodeHintType.MARGIN, 1);
                BitMatrix matrix = new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, width, height);
                //matrix = deleteWhite(matrix);//删除白边
                width = matrix.getWidth();
                height = matrix.getHeight();
                int[] pixels = new int[width * height];
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        if (matrix.get(x, y)) {
                            pixels[y * width + x] = Color.BLACK;
                        } else {
                            pixels[y * width + x] = Color.WHITE;
                        }
                    }
                }
                Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
                return bitmap;
            } catch (Exception e) {
                return null;
            }
        }

        //TODO:END


        //TODO:2024-10-23 --> 获取浓度
        public void setConcentration(int density){
            printUtil.printConcentration(density);
        }

        public void getConcentration(){
            int getDensity = printUtil.getConcentration();
    //        Toast.makeText(this, getDensity, Toast.LENGTH_SHORT).show();
            Log.e(TAG, "getConcentration: "+getDensity);
        }
        //TODO:end


        @Override
        public void onClick(View v) {
            switch (v.getId()){
                case R.id.set_text_type:
                    Log.e(TAG, "onClick: 测试设置字体类型");
                    setTextType();
                    break;
                case R.id.btn_print:
                    Log.e(TAG, "onClick: 开始模板打印" );
                    printTemplate(33,8);//热敏打印：设置浓度为33,打印8行空行
    //                printTemplate(33,600);//标签打印：设置浓度为33,走纸600
                    break;
                case R.id.edit_continue_time:
                    return_edit_continue_time = Integer.valueOf(edit_continue_time.getText().toString().trim());
                    break;
                case R.id.btn_print_pic:
                    //add by ljh : 获取循环打印次数，做循环打印
                    return_edit_continue_time = Integer.valueOf(edit_continue_time.getText().toString().trim());
                    // 初始化循环打印次数
                    currentPrint = 0;
                    Log.e(TAG, "onClick: 开始循环打印" );
                    printPic();
                    break;
                case R.id.btn_print_barcode:
                    printCode();
                    break;
                case R.id.btn_print_test_qrcode:
                    //testQRCode();
                    //testStartPrint();
                    testPrintOtherQRCode();
                    testPrintLine();
                    printUtil.printLine(6);
                    printUtil.start();
                    try {
                        Thread.sleep(8000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    break;
                case R.id.btn_print_test_printCode:
                    testPrinterState();
                    break;
                case R.id.btn_print_test_printLine:
                    testPrintLine();
                    break;
                case R.id.btn_print_reset://测试重置打印机
                    testResetPrint();
                    break;
                case R.id.btn_print_setDensity:
                    int editConcentration = Integer.parseInt(edit_density_time.getText().toString().trim());
                    setConcentration(editConcentration);
                    break;
                case R.id.btn_print_getDensity:
                    getConcentration();
                    break;
                case R.id.btn_print_qr_test:
                    printQRTest();
                    break;
                default:
                    Log.e(TAG, "onClick: ");
                    break;
            }
        }


        @Override
        public void onPrintCallback(int state) {//打印的回调
            Log.e ("testtest", "  state:" + state);
            if (PrintConfig.IErrorCode.ERROR_NO_ERROR == state) {
                //打印成功
                Log.e(TAG, "onPrintCallback: 打印成功");
                Toast.makeText(this, "打印成功", Toast.LENGTH_SHORT).show();

                //TODO: 2023-12-21 --> 添加循环打印
                currentPrint++;
                Log.d(TAG, "onPrintCallback: currentPrint-->第"+currentPrint+"次打印");
                Log.d(TAG, "onPrintCallback: return_edit_continue_time-->打印次数:"+return_edit_continue_time);
                if (currentPrint < return_edit_continue_time){//开始循环打印
                    //执行打印操作
                    printPic();
                    //testPrintQr(currentPrint);
                }

                //TODO: end
            }else if (PrintConfig.IErrorCode.ERROR_PRINT_NOPAPER == state) {
                Toast.makeText(this,getString(R.string.toast_no_paper),Toast.LENGTH_SHORT).show();
            }
        }

        /*@Override
        public void onPrintCallback(int state) {
            Log.e ("testtest", "  state:"+state);

    //        canBack = true;
            if (PrintConfig.IErrorCode.ERROR_NO_ERROR == state) {
                //打印成功
                showToast(getString(R.string.toast_print_success));
            } else if (PrintConfig.IErrorCode.ERROR_PRINT_NOPAPER == state) {
                showToast(getString(R.string.toast_no_paper));
            } else if ( PrintConfig.IErrorCode.ERROR_DATA_INPUT==state ) {
                showToast(getString(R.string.toast_input_parameter_error));
            } else if ( PrintConfig.IErrorCode.ERROR_CMD==state) {
                showToast(getString(R.string.toast_Instruction_error));
            } else if ( PrintConfig.IErrorCode.ERROR_DATA_INVALID==state) {
                showToast(getString(R.string.toast_data_is_invalid));
            } else if ( PrintConfig.IErrorCode.ERROR_DEV_BMARK==state) {
                showToast(getString(R.string.toast_abnormal_black_mark_detection));
            }else if ( PrintConfig.IErrorCode.ERROR_DEV_FEED==state) {
                showToast(getString(R.string.toast_moving_paper));
            }else if ( PrintConfig.IErrorCode.ERROR_DEV_IS_BUSY==state) {
                showToast(getString(R.string.toast_device_busy));
            }else if ( PrintConfig.IErrorCode.ERROR_DEV_NOT_OPEN==state) {
                showToast(getString(R.string.toast_device_is_not_turned_on));
            }else if ( PrintConfig.IErrorCode.ERROR_DEV_NO_BATTERY==state) {
                showToast(getString(R.string.toast_low_electricity));
            }else if ( PrintConfig.IErrorCode.ERROR_DEV_PRINT==state) {
                showToast(getString(R.string.toast_print_now));
            }else if ( PrintConfig.IErrorCode.ERROR_GRAY_INVALID==state) {
                showToast(getString(R.string.toast_illegal_concentrationr));
            }else if ( PrintConfig.IErrorCode.ERROR_NO_DATA==state) {
                showToast(getString (R.string.toast_no_data));
            }else if ( PrintConfig.IErrorCode.ERROR_PRINT_BARCODE==state) {
                showToast(getString(R.string.toast_error_printing_barcode));
            }else if ( PrintConfig.IErrorCode.ERROR_PRINT_BITMAP==state) {
                showToast(getString(R.string.toast_error_printing_bitmap));
            }else if ( PrintConfig.IErrorCode.ERROR_PRINT_BITMAP_WIDTH_OVERFLOW==state) {
                showToast(getString(R.string.toast_print_bitmap_width_overflow));
            }else if ( PrintConfig.IErrorCode.ERROR_PRINT_DATA_MAC==state) {
                showToast(getString(R.string.toast_mac_check_error));
            }else if ( PrintConfig.IErrorCode.ERROR_PRINT_HOT==state) {
                showToast(getString (R.string.toast_high_temperature));
            }else if ( PrintConfig.IErrorCode.ERROR_PRINT_ILLEGAL_ARGUMENT==state) {
                showToast(getString(R.string.toast_parameter_error));
            }else if ( PrintConfig.IErrorCode.ERROR_PRINT_QRCODE==state) {
                showToast(getString(R.string.toast_error_printing_qrcode));
            }else if ( PrintConfig.IErrorCode.ERROR_PRINT_TEXT==state) {
                showToast(getString(R.string.toast_print_text_error));
            }else if ( PrintConfig.IErrorCode.ERROR_PRINT_UNKNOWN==state) {
                showToast(getString(R.string.toast_unknown_error));
            }else if ( PrintConfig.IErrorCode.ERROR_RESULT_EXIST==state) {
                showToast(getString(R.string.toast_result_already_exists));
            }else if ( PrintConfig.IErrorCode.ERROR_TIME_OUT==state) {
                showToast(getString(R.string.toast_overtime));
            }else {
                showToast("Printer error. state=" + state);
            }
        }*/

        /**
         * 弹出Toast提示
         */
        private Toast mToast;
        private void showToast(String msg) {
            mToast.setText (msg);
            if (Looper.getMainLooper () != Looper.myLooper ()){
                runOnUiThread (new Runnable () {
                    @Override
                    public void run() {
                        mToast.show ();
                    }
                });
            } else {
                mToast.show ();
            }
        }

        @Override
        public void onVersion(String version) {
            Log.e(TAG, "onVersion: "+version);
        }

        private static final String SD_PATH = "/sdcard/ljh/pic/";
        private static final String IN_PATH = "/ljh/pic/";

        //TODO:2024-09-20 --> 保存图片
        /**
         * 随机生产文件名
         *
         * @return
         */
        private static String generateFileName() {
            return UUID.randomUUID().toString();
        }

        /**
         * 保存bitmap到本地
         *
         * @param context
         * @param mBitmap
         * @return
         */
        public static String saveBitmap(Context context, Bitmap mBitmap) {
            String savePath;
            File filePic;
            if (Environment.getExternalStorageState().equals(
                    Environment.MEDIA_MOUNTED)) {
                savePath = SD_PATH;
            } else {
                savePath = context.getApplicationContext().getFilesDir()
                        .getAbsolutePath()
                        + IN_PATH;
            }
            try {
                filePic = new File(savePath + generateFileName() + ".jpg");
                if (!filePic.exists()) {
                    filePic.getParentFile().mkdirs();
                    filePic.createNewFile();
                }
                FileOutputStream fos = new FileOutputStream(filePic);
                mBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                fos.flush();
                fos.close();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                return null;
            }

            return filePic.getAbsolutePath();
        }
        //TODO:end

    }
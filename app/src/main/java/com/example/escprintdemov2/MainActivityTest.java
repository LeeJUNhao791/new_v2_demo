package com.example.escprintdemov2;

import android.Manifest;
import android.app.Activity;
import android.bld.print.aidl.PrinterBinderListener;
import android.bld.print.configuration.PrintConfig;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.escprintdemov2.utils.BitmapUtils;
import com.example.escprintdemov2.utils.EventListener;
import com.example.escprintdemov2.utils.FastClick;
import com.example.lc_print_sdk.PrintUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

public class MainActivityTest extends AppCompatActivity implements View.OnClickListener, CompoundButton.OnCheckedChangeListener, PrinterBinderListener, PrintUtil.PrinterBinderListener {

    private PrintUtil printUtil;

    private static final String TAG = "LJH###";

    //TODO:2024-04-16 --> 5个接口
    private Button widthButton,calibateButton,setThresholdButton,getThresholdButton,fontTypeButton,printButton,copyAssetsButton,setMarkMode;

    private Switch setMarkModeSwitch;

    private EditText etSetThreshold,etSetMarkMode,etGetPath,etSourcePath,etTargetPath;

    private Context mContext;

    private static final int MIN_CLICK_DELAY_TIME = 1000;
    private static long lastClickTime;

    private static final int REQUEST_PERMISSIONS = 100;

    private Handler handler = new Handler(Looper.getMainLooper());

    /**
     * 1.int getPaperWidth() // 返回值384（2寸）或576（3寸），可以兼容处理绘制384或576的bitmap
     * 2.int calibrate() //黑标校准，包含3步：走纸、拿值、设置值，返回值0为正常值，其他值参照error常量表
     * 3.void setThreshold(int threshold) //往下设置自定义黑标阈值
     * 4.int getThreshold() //获取黑标阈值，calibrate校准值、或setThreshold自定义值
     * 5.setFontType(String fontTypePath) //传入字体绝对路径（公用目录下，比如/storage/emulated/0/xxx.ttf）
     * @param savedInstanceState
     */
    //TODO:END

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_print_test);

        printUtil = PrintUtil.getInstance(this);
        printUtil.setPrintEventListener(this);

        mToast = Toast.makeText(this, null, Toast.LENGTH_SHORT);

        widthButton = findViewById(R.id.get_width_button);
        calibateButton = findViewById(R.id.calibrate_button);
//        calibateButton = findClickView(R.id.calibrate_button);
        setThresholdButton = findViewById(R.id.set_threshold_button);
        getThresholdButton = findViewById(R.id.get_threshold_button);
        fontTypeButton = findViewById(R.id.set_fonttype_button);
        printButton = findViewById(R.id.print_button);
        copyAssetsButton = findViewById(R.id.copy_assets);//防止过度点击
//        setMarkMode = findViewById(R.id.set_markmode_button);
        setMarkModeSwitch = findViewById(R.id.set_markmode_switch);

        etSetThreshold = findViewById(R.id.et_set_threshold);
//        etSetMarkMode = findViewById(R.id.et_set_markmode);
        etGetPath = findViewById(R.id.et_get_path);
        etSourcePath = findViewById(R.id.et_source_path);
        etTargetPath = findViewById(R.id.et_target_path);

        if (!allPermissionsGranted()) {
            requestPermissions();
        }

        // 检查并请求权限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQUEST_PERMISSIONS);
        }

        widthButton.setOnClickListener(this);
        calibateButton.setOnClickListener(this);
        setThresholdButton.setOnClickListener(this);
        getThresholdButton.setOnClickListener(this);
        fontTypeButton.setOnClickListener(this);
        printButton.setOnClickListener(this);
        copyAssetsButton.setOnClickListener(this);
//        setMarkMode.setOnClickListener(this);
        setMarkModeSwitch.setOnCheckedChangeListener(this);

//        printUtil.printEnableMark (true);//开启黑标
        printUtil.printEnableMark (false);//关闭黑标
    }

    public MainActivityTest(Context context) {
        mContext = context;
    }

    public MainActivityTest() {
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        printUtil.removePrintListener(this);
    }

    //TODO:2024-06-15 --> 防止过度点击
    /**
     * Find出来的View，自带防抖功能
     */
    public <T extends View> T findClickView(int id) {

        T view = (T) findViewById(id);
        view.setOnClickListener(new EventListener(this));
        return view;
    }
    //TODO:END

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


    @Override
    public void onClick(View v) {
        switch (v.getId()){
            case R.id.get_width_button:
//                getPaperWidth();
                break;
            case R.id.calibrate_button:
                //calibateButton.setEnabled(true);
                if (!FastClick.isFastClick()){
                    calibateButton.setEnabled(false);//禁用按钮
                    /*new Thread(new Runnable() {
                        @Override
                        public void run() {
                            printUtil.printEnableMark (true);//关闭黑标
                            final int calibrateValue = calibrate();

                            //在操作完成后重新启用按钮
                            calibateButton.post(new Runnable() {
                                @Override
                                public void run() {
                                    calibateButton.setEnabled(true);
                                    if (calibrateValue == 0) {
                                        Toast.makeText(MainActivityTest.this, "校准完成", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(MainActivityTest.this, "校准失败", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                        }
                    }).start();*/
                    /*new Thread(() -> {
                        printUtil.printEnableMark(true); // 关闭黑标
                        final int calibrateValue = calibrate();

                        // 在操作完成后重新启用按钮
                        new Handler(Looper.getMainLooper()).post(() -> {
                            calibateButton.setEnabled(true);
                            if (calibrateValue == 0) {
                                Toast.makeText(MainActivityTest.this, "校准完成", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(MainActivityTest.this, "校准失败", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }).start();*/
                }

                /*int calValue = calibrate();
                if(calValue == 0){
                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    calibrate();
                }*/
                break;
            case R.id.set_threshold_button:
                if (TextUtils.isEmpty(etSetThreshold.getText().toString().trim())) {
                    Toast.makeText(this, "阈值不能为空", Toast.LENGTH_SHORT).show();
                    return;
                } else if (etSetThreshold.getText().toString().trim().equals("0")){
                    Toast.makeText(this, "阈值不能为0", Toast.LENGTH_SHORT).show();
                    return;
                }
                Log.e(TAG, "set_threshold --> "+ Integer.parseInt(etSetThreshold.getText().toString()));
//                setThreshold(Integer.parseInt(etSetThreshold.getText().toString()));
               /* if(setThreshold(Integer.parseInt(etSetThreshold.getText().toString())) == 0){
                    showToast("设置成功");
                }else{
                    showToast("设置失败");
                }*/
                break;
            case R.id.get_threshold_button:
//                getThreshold();
                break;
            case R.id.set_fonttype_button:
//                setFontType("/system/fonts/Roboto-Italic.ttf");
//                setFontType("/system/fonts/Roboto-ThinItalic.ttf");
//                setFontType("/storage/emulated/0/Android/data/ChivoMono-Regular.ttf");
//                setFontType("/storage/emulated/0/Android/data/ChivoMono-Bold.ttf");
//                setFontType("/storage/emulated/0/ChivoMono-Regular.ttf");
//                setFontType("/storage/emulated/0/ChivoMono-Bold.ttf");
                String fonts = etGetPath.getText().toString();
                File file = new File(fonts);
                if (!file.exists()) {
                    Toast.makeText(this, "文件不存在", Toast.LENGTH_SHORT).show();
                    return;
                }
                Log.e(TAG, "onClick: " + fonts );
                setFontType("/system/fonts/Zfull-GB.ttf");
//                setFontType(fonts);
//                setFontType("/storage/emulated/0/8512.ttf");
//                setFontType(fonts);
//                setFontType("assets/Roboto-ThinItalic.ttf");
                break;
            case R.id.copy_assets://拷贝字体库
//                copyAssetsDir2Phone(MainActivityTest.this,"/assets/a/");
//                copyFolder("/assets/a/","/assets/b/");
                //TODO:2024-06-07:拷贝文件
                /*String sourcePath = etSourcePath.getText().toString().trim();
                String destinationPath = etTargetPath.getText().toString().trim();

                if (copyFileToDir(sourcePath, destinationPath)) {
                    Toast.makeText(this, "File copied successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "File copy failed", Toast.LENGTH_SHORT).show();
                }*/

                // 检查并请求权限
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                        ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                    String sourcePath = etSourcePath.getText().toString().trim();
                    String destinationPath = etTargetPath.getText().toString().trim();
                    // 权限已授予，执行文件拷贝操作
                    if (copyFileToDir(sourcePath, destinationPath)) {
                        Toast.makeText(this, "File copied successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "File copy failed", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // 请求权限
                    /*ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE},
                            REQUEST_PERMISSIONS);*/
                    requestPermissions();
                }
                //TODO:END
                break;
            case R.id.print_button:
                if (!FastClick.isFastClick()){
                    printButton.setEnabled(false);//禁用按钮
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            printTest();//开始打印
                            /*printButton.post(new Runnable() {
                                @Override
                                public void run() {
                                    printButton.setEnabled(true);//启用按钮
                                }
                            });*/
                            // 打印完成后在主线程启用按钮
                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    printButton.setEnabled(true); // 启用按钮
                                }
                            });
                        }
                    }).start();
                }
//                printTest();
//                printPic();
                break;
            /*case R.id.set_markmode_button:
                Log.e(TAG, "set_markMode --> "+ Integer.parseInt(etSetMarkMode.getText().toString()));
                setMarkMode(Integer.parseInt(etSetMarkMode.getText().toString()));
                break;*/
            default:
                break;
        }
    }

    //TODO:2024-06-15 --> A13获取权限
    private static final int REQUEST_CODE_PERMISSIONS = 1;
    private static final String[] REQUIRED_PERMISSIONS = {
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
    };

    private boolean allPermissionsGranted() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()){

            } else {
                /*Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + mContext.getPackageName()));
                startActivityForResult(intent, REQUEST_CODE_PERMISSIONS);*/
            }
        }
        ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                Toast.makeText(this, "Permissions granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permissions not granted", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    //TODO:end

    //TODO:2024-06-07:拷贝文件
    private void copyFiles(String sourcePath, String destinationPath) throws IOException {
        File sourceFile = new File(sourcePath);
        File destinationFile = new File(destinationPath);

        if (!sourceFile.exists()) {
            throw new IOException("Source file does not exist");
        }

        if (destinationFile.exists()) {
            destinationFile.delete();
        }

        FileInputStream fis = new FileInputStream(sourceFile);
        FileOutputStream fos = new FileOutputStream(destinationFile);

        byte[] buffer = new byte[1024];
        int length;
        while ((length = fis.read(buffer)) > 0) {
            fos.write(buffer, 0, length);
        }

        fis.close();
        fos.close();
    }

    private void copyFiless(String sourcePath, String targetPath) throws IOException {
        File sourceFile = new File(sourcePath);
        File targetFile = new File(targetPath);

        if (!sourceFile.exists()) {
            throw new IOException("Source file does not exist");
        }

        try (FileInputStream fis = new FileInputStream(sourceFile);
             FileOutputStream fos = new FileOutputStream(targetFile)) {

            byte[] buffer = new byte[1024];
            int length;

            while ((length = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
        }
    }

    /**
     * 拷贝原文件目录到目标文件夹下
     * @param sourcePath
     * @param destinationPath
     * @return
     */
    private boolean copyFileToDir(String sourcePath, String destinationPath) {
        File sourceFile = new File(sourcePath);
        if (!sourceFile.exists()) {
            Toast.makeText(this, "Source file does not exist", Toast.LENGTH_SHORT).show();
            return false;
        }

        File destinationDir = new File(destinationPath);
        if (!destinationDir.exists()) {
            if (!destinationDir.mkdirs()) {
                Toast.makeText(this, "Failed to create destination directory", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        File destinationFile = new File(destinationDir, sourceFile.getName());
        try (FileInputStream fis = new FileInputStream(sourceFile);
             FileOutputStream fos = new FileOutputStream(destinationFile)) {

            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    /*private boolean copyFileToDir(String sourcePath, String destinationPath) {
        ContentResolver contentResolver = getContentResolver();
        Uri sourceUri = Uri.fromFile(new File(sourcePath));
        Uri destinationUri = Uri.parse(destinationPath);

        try {
            ParcelFileDescriptor pfdSource = contentResolver.openFileDescriptor(sourceUri, "r");
            ParcelFileDescriptor pfdDestination = contentResolver.openFileDescriptor(destinationUri, "w");

            if (pfdSource == null || pfdDestination == null) {
                return false;
            }

            FileInputStream fis = new FileInputStream(pfdSource.getFileDescriptor());
            FileOutputStream fos = new FileOutputStream(pfdDestination.getFileDescriptor());

            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }

            fis.close();
            fos.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }*/
    //TODO:END

    private void printTest() {
//        printUtil.printEnableMark (false);//关闭黑标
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
                "___________________________\n");*/
//        printUtil.printText("这是一段文本,这是一段文本,这是一段文本!!\n");
//        printUtil.printText("这是一段文本,这是一段文本,这是一段文本!!\n");
//        printUtil.printText("这是一段文本,这是一段文本,这是一段文本!!\n");
//        printUtil.printText("这是一段文本,这是一段文本,这是一段文本!!\n");
//        printUtil.printText("这是一段文本,这是一段文本,这是一段文本!!\n");
        printUtil.printText(1,3,false,false,"厦门梦幻王国\n" +
                "熊大汉堡店\n" +
                "B区\n" +
                "结账单\n" +
                "台号:B15账单号:1234567890收银员:001l自助小程序自助值台员:z01自助开台时间:2024-06-01 13:22:42结账时间:2024-06-01 14:21:38-----商品明细-\n" +
                "人数:7\n" +
                "菜品名称\n" +
                "数量单价\n" +
                "1 家常超白玉丝瓜剁制鈧钞椒鱼头(配面条)2花果茶3茶油炒土鸡4土油豆腐闷拆骨肉5\n" +
                "消费合计:\n" +
                "账单赠送:\n" +
                "1I\n" +
                "?g\n" +
                "6.9\n" +
                "1\n" +
                "I\n" +
                "78.5\n" +
                "1 49.99\n" +
                "372.7\n" +
                "12\n" +
                "发票金额:应收:\n" +
                "360.7\n" +
                "372.7\n" +
                "微信支付:360.59微信补贴:0.11\n" +
                "#A 堂食台号:一楼A2\n" +
                "就袷量重量3下单时间:2024-07-04 15:14:22订单来源:扫码点餐-先付后吃厨打设备:爱普生厨打设备\n" +
                "名称\n" +
                "数量/重量\n" +
                ".丹东芒果-多属性草莓+去冰]\n" +
                "X1\n" +
                "合计\n" +
                "1件商品\n" +
                "1078盐田壹海城店来!\n" +
                "祝您用餐愉\n" +
                "电话:0755-22375034地址:深圳市盐田区海山街道办事处深盐路南面海山路北面壹海城0neMallL3层08号");
        printUtil.printLine(8);
        printUtil.printConcentration(30);
        printUtil.start();
//        printUtil.printGoToNextMark();
    }

    //TODO:2024-05-21 --> 黑标校准: 默认值为0,打开设置为1-->0-默认自动，1-使用设置参数
    /*private void setMarkMode(int mode){
        PrintUtil.setMarkMode(mode);
    }*/
    //TODO:end

    //TODO:2024-04-16
    /**
     * 返回值384（2寸）或576（3寸），可以兼容处理绘制384或576的bitmap
     * @return
     */
    /*private int getPaperWidth(){
        int paperWidth = printUtil.getPaperWidth();
//        Toast.makeText(this, ""printUtil.getPaperWidth(), Toast.LENGTH_SHORT).show();
        Toast.makeText(this, ""+paperWidth, Toast.LENGTH_SHORT).show();
        return paperWidth;
    }*/

    /**
     *  从assets目录中复制整个文件夹内容,考贝到 /data/data/包名/files/目录中
     *  @param  activity  activity 使用CopyFiles类的Activity
     *  @param  filePath  String  文件路径,如：/assets/aa
     */
    public static void copyAssetsDir2Phone(Activity activity, String filePath) {
        Log.e(TAG, "copyAssetsDir2Phone: " + filePath );
        try {
            String[] fileList = activity.getAssets().list(filePath);
            if(fileList.length>0) {//如果是目录
                File file=new File(activity.getFilesDir().getAbsolutePath()+ File.separator+filePath);
                file.mkdirs();//如果文件夹不存在，则递归
                for (String fileName:fileList){
                    filePath=filePath+File.separator+fileName;

                    copyAssetsDir2Phone(activity,filePath);

                    filePath=filePath.substring(0,filePath.lastIndexOf(File.separator));
                    Log.e("oldPath",filePath);
                }
            } else {//如果是文件
                InputStream inputStream=activity.getAssets().open(filePath);
                File file=new File(activity.getFilesDir().getAbsolutePath()+ File.separator+filePath);
                Log.i("copyAssets2Phone","file:"+file);
                if(!file.exists() || file.length()==0) {
                    FileOutputStream fos=new FileOutputStream(file);
                    int len=-1;
                    byte[] buffer=new byte[1024];
                    while ((len=inputStream.read(buffer))!=-1){
                        fos.write(buffer,0,len);
                    }
                    fos.flush();
                    inputStream.close();
                    fos.close();
//                    showToast(activity,"模型文件复制完毕");
                    Toast.makeText(activity, "模型文件复制完毕", Toast.LENGTH_SHORT).show();
                } else {
//                    showToast(activity,"模型文件已存在，无需复制");
                    Toast.makeText(activity, "模型文件已存在，无需复制", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 将文件从assets目录，考贝到 /data/data/包名/files/ 目录中。assets 目录中的文件，会不经压缩打包至APK包中，使用时还应从apk包中导出来
     * @param fileName 文件名,如aaa.txt
     */
    public static void copyAssetsFile2Phone(Activity activity, String fileName){
        try {
            InputStream inputStream = activity.getAssets().open(fileName);
            //getFilesDir() 获得当前APP的安装路径 /data/data/包名/files 目录
            File file = new File(activity.getFilesDir().getAbsolutePath() + File.separator + fileName);
            if(!file.exists() || file.length()==0) {
                FileOutputStream fos =new FileOutputStream(file);//如果文件不存在，FileOutputStream会自动创建文件
                int len=-1;
                byte[] buffer = new byte[1024];
                while ((len=inputStream.read(buffer))!=-1){
                    fos.write(buffer,0,len);
                }
                fos.flush();//刷新缓存区
                inputStream.close();
                fos.close();
//                showToast(activity,"模型文件复制完毕");
                Toast.makeText(activity, "模型文件复制完毕", Toast.LENGTH_SHORT).show();
            } else {
//                showToast(activity,"模型文件已存在，无需复制");
                Toast.makeText(activity, "模型文件已存在，无需复制", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //TODO:2024-04-29 --> 复制文件夹和文件的方法
    /**
     * 复制单个文件
     * @param oldPath String 原文件路径 如：c:/fqf.txt
     * @param newPath String 复制后路径 如：f:/fqf.txt
     * @return boolean
     */
    public void copyFile(String oldPath, String newPath) {
        try {
            int bytesum = 0;
            int byteread = 0;
            File oldfile = new File(oldPath);
            if (oldfile.exists()) { //文件存在时
                InputStream inStream = new FileInputStream(oldPath); //读入原文件
                FileOutputStream fs = new FileOutputStream(newPath);
                byte[] buffer = new byte[1444];
                int length;
                while ( (byteread = inStream.read(buffer)) != -1) {
                    bytesum += byteread; //字节数 文件大小
                    System.out.println(bytesum);
                    fs.write(buffer, 0, byteread);
                }
                inStream.close();
            }
        }
        catch (Exception e) {
            System.out.println("复制单个文件操作出错");
            e.printStackTrace();
        }
    }

    /**
     * 复制整个文件夹内容
     * @param oldPath String 原文件路径 如：c:/fqf
     * @param newPath String 复制后路径 如：f:/fqf/ff
     * @return boolean
     */
    public void copyFolder(String oldPath, String newPath) {
        Log.e(TAG, "copyFolder: " + oldPath );
        Log.e(TAG, "copyFolder: " + newPath );
        try {
            (new File(newPath)).mkdirs(); //如果文件夹不存在 则建立新文件夹
            File a=new File(oldPath);
            String[] file=a.list();
            File temp=null;
            for (int i = 0; i < file.length; i++) {
                if(oldPath.endsWith(File.separator)){
                    temp=new File(oldPath+file[i]);
                }
                else{
                    temp=new File(oldPath+File.separator+file[i]);
                }

                if(temp.isFile()){
                    FileInputStream input = new FileInputStream(temp);
                    FileOutputStream output = new FileOutputStream(newPath + "/" +
                            (temp.getName()).toString());
                    byte[] b = new byte[1024 * 5];
                    int len;
                    while ( (len = input.read(b)) != -1) {
                        output.write(b, 0, len);
                    }
                    output.flush();
                    output.close();
                    input.close();
                }
                if(temp.isDirectory()){//如果是子文件夹
                    copyFolder(oldPath+"/"+file[i],newPath+"/"+file[i]);
                }
            }
        }
        catch (Exception e) {
            System.out.println("复制整个文件夹内容操作出错");
            e.printStackTrace();
        }
    }
    //TODO:END

    //TODO:2024-04-30 --> 拷贝文件夹或者文件

    //TODO:END

    //TODO: 2024-04-17 : 添加图片打印的方法
    private void printPic() {
//        Bitmap bitmap2 = BitmapFactory.decodeResource(this.getResources(), R.drawable.g); //R.drawable.test1);
        Bitmap bitmap2 = BitmapFactory.decodeResource(this.getResources(), R.drawable.b); //R.drawable.test1);
        bitmap2 = BitmapUtils.compressPic(bitmap2, 380, 261, 80);
//        printUtil.printEnableMark (true);//开启黑标
        printUtil.printConcentration(39);
        printUtil.printBitmap(0,bitmap2);
        printUtil.printGoToNextMark();
    }
    //TODO: end

    /**
     * 黑标校准，包含3步：走纸、拿值、设置值，返回值0为正常值，其他值参照error常量表
     * 黑标校准功能需要先开启黑标,再使用黑标校准接口
     * @return
     */
    /*private int calibrate(){
        int calibrateValue = printUtil.calibrate();
//        printUtil.printEnableMark (true);//开启黑标
        Log.e(TAG, "isBlackLabel: " + printUtil.isBlackLabel() );
        if (calibrateValue == 0){
//            Toast.makeText(this, "校准完成", Toast.LENGTH_SHORT).show();
            setMarkMode(0);//校准完成后默认自动设置黑标模式
        } else{
//            Toast.makeText(this, "校准失败", Toast.LENGTH_SHORT).show();
        }
        Log.e(TAG, "calibrate: " + calibrateValue);
        return calibrateValue;
    }*/

    /**
     * 往下设置自定义黑标阈值
     * @param threshold
     * @return
     */
   /* private int setThreshold(int threshold){
        if (threshold == 0){
//            setThresholdValue = -1;
            return -1;
        }
        int setThresholdValue = printUtil.setThreshold(threshold);
        if (setThresholdValue == 0){
            Toast.makeText(this, "设置成功", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "设置失败", Toast.LENGTH_SHORT).show();
        }
        return setThresholdValue;
    }*/

    /**
     * 获取黑标阈值，calibrate校准值、或setThreshold自定义值
     * @return
     */
    /*private int getThreshold(){
        int getThresholdValue = printUtil.getThreshold();
        Toast.makeText(this, ""+getThresholdValue, Toast.LENGTH_SHORT).show();
        return getThresholdValue;
    }*/

    /**
     * 传入字体绝对路径（公用目录下，比如/storage/emulated/0/xxx.ttf）
     * @param fontTypePath
     */
    private void setFontType(String fontTypePath){
        Toast.makeText(this, "已设置完成", Toast.LENGTH_SHORT).show();
        printUtil.setFontType(fontTypePath);
    }
    //TODO:END

    @Override
    public void onPrintCallback(int state) {//打印的回调
        Log.e ("testtest", "  state:" + state);
        if (PrintConfig.IErrorCode.ERROR_NO_ERROR == state) {
            //打印成功
            Log.e(TAG, "onPrintCallback: 打印成功");
            Toast.makeText(this, "打印成功", Toast.LENGTH_SHORT).show();
        }else if (PrintConfig.IErrorCode.ERROR_PRINT_NOPAPER == state) {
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
    }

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

    /**
     * switch改变状态
     * @param buttonView
     * @param isChecked
     */
    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        Log.e(TAG, "onCheckedChanged: "+ isChecked );
        switch (buttonView.getId()){
            case R.id.set_markmode_switch:
                if (isChecked){
                    Log.e(TAG, "setMarkMode onCheckedChanged: " +isChecked );
//                    setMarkMode(1);
                    Toast.makeText(this, "使用设置参数开启成功", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e(TAG, "setMarkMode onCheckedChanged: " +isChecked );
//                    setMarkMode(0);
                    Toast.makeText(this, "使用默认参数", Toast.LENGTH_SHORT).show();
                }
                break;
            default:
                break;
        }
    }

    private static final String SD_PATH = "/sdcard/ljh/pic/";
    private static final String IN_PATH = "/ljh/pic/";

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
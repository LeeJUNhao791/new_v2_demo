package com.example.escprintdemov2.utils;

import android.content.Context;
import android.os.Environment;
import android.widget.Toast;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class SDFileHelper {

    private Context mContext;

    //构造方法
    public SDFileHelper() {
    }

    public SDFileHelper(Context mContext) {
        this.mContext = mContext;
    }

    //往SD卡写入文件的方法
    public void saveFileToSD(String filename,String filecontent) throws IOException {
        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)){
            filename = Environment.getExternalStorageDirectory().getCanonicalPath() + "/" + filename;
            FileOutputStream outputStream = new FileOutputStream(filename);
            outputStream.write(filecontent.getBytes());
            //将String字符串以字节流的形式写入到输出流中
            outputStream.close();
        } else {
            Toast.makeText(mContext, "SD卡不存在", Toast.LENGTH_SHORT).show();
        }
    }

    //读取SD卡的信息
    private String readFileFromSD(String fileName) throws IOException {
        StringBuilder sb = new StringBuilder();
        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)){
            fileName = Environment.getExternalStorageDirectory().getCanonicalPath() + "/" + fileName;
            FileInputStream fileInputStream = new FileInputStream(fileName);
            byte[] tmp = new byte[1024];

            int len = 0;
            //读取文件内容
            while((len = fileInputStream.read(tmp)) > 0){
                sb.append(new String(tmp,0,len));
            }
            //关闭输入流
            fileInputStream.close();
        }
        return sb.toString();
    }

}

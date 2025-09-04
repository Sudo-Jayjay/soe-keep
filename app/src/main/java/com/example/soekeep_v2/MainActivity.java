package com.example.soekeep_v2;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.util.SparseArray;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.vision.Frame;
import com.google.android.gms.vision.text.TextBlock;
import com.google.android.gms.vision.text.TextRecognizer;

import org.opencv.android.OpenCVLoader;
import org.opencv.android.Utils;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.imgproc.Imgproc;

import java.util.HashMap;
import java.util.Map;

import butterknife.ButterKnife;
import butterknife.OnClick;

public class MainActivity extends AppCompatActivity
        implements PhotoFragment.OnFragmentInteractionListener {

    int PERMISSION_ALL = 1;
    boolean flagPermissions = false;
    String resetText = "";
    TextView textView;
    String[] PERMISSIONS = {
            android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
            android.Manifest.permission.CAMERA
    };

    String serialNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        textView = findViewById(R.id.txtSerialNumber);
        OpenCVLoader.initDebug();
        ButterKnife.bind(this);
        checkPermissions();

        textView.setText("Place serial number inside the blue box.");
    }

    @OnClick(R.id.make_photo_button)
    void onClickScanButton() {
        // check permissions
        if (!flagPermissions) {
            checkPermissions();
            return;
        }
        //reset the serial code text
        textView.setText(resetText);
        //start photo fragment
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.res_photo_layout, new PhotoFragment())
                .addToBackStack(null)
                .commit();
    }

    void checkPermissions() {
        if (!hasPermissions(this, PERMISSIONS)) {
            requestPermissions(PERMISSIONS,
                    PERMISSION_ALL);
            flagPermissions = false;
        }
        flagPermissions = true;
    }

    public static boolean hasPermissions(Context context, String... permissions) {
        if (context != null && permissions != null) {
            for (String permission : permissions) {
                if (ActivityCompat.checkSelfPermission(context, permission)
                        != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void onBackPressed() {
        //reset the serial code text
        textView.setText(resetText);
//        super.onBackPressed();
        Intent intent=new Intent(MainActivity.this,AdminHome.class);
        startActivity(intent);
        finish();
    }

    String reverse(String str){
        StringBuilder s = new StringBuilder(100);
        String entereda = str;
        int str_len = entereda.length();

        for (int i = (str_len - 1); i >= 0; i--) {
            System.out.print(entereda.charAt(i));
            s.append(entereda.charAt(i));
        }

        if (s.charAt(0) == 'O'){
            s.setCharAt(0,'0');
        }
        if (s.charAt(1) == 'O'){
            s.setCharAt(1,'0');
        }
        if (s.charAt(2) == 'O') {
            s.setCharAt(2, '0');
        }
        return s.toString();
    }

    String convert(String str){
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.reverse();
        return sb.toString();
    }


    @Override
    public void onFragmentInteraction(Bitmap bitmap) {
        if (bitmap != null) {
            Mat tmp = new Mat (bitmap.getWidth(), bitmap.getHeight(), CvType.CV_8UC1);
            Mat filter = new Mat (bitmap.getWidth(), bitmap.getHeight(), CvType.CV_8UC1);
            Utils.bitmapToMat(bitmap, tmp);
            Imgproc.cvtColor(tmp, tmp, Imgproc.COLOR_RGB2GRAY);
            Imgproc.bilateralFilter(tmp,filter,11,17,17);
            Utils.matToBitmap(filter, bitmap);
            //Code for OCR
            TextRecognizer textRecognizer = new TextRecognizer.Builder(this).build();
            Frame frameImage  = new Frame.Builder().setBitmap(bitmap).build();
            SparseArray<TextBlock> textBlockSparseArray = textRecognizer.detect(frameImage);
            String stringImageText = ""; //dito ako nagsesend ng serial number
            for(int i = 0; i<textBlockSparseArray.size(); i++){
                TextBlock textBlock = textBlockSparseArray.get(textBlockSparseArray.keyAt(i));
                stringImageText = stringImageText + " " + textBlock.getValue();
            }

            if (stringImageText.isEmpty()){
                Toast.makeText(MainActivity.this, "Error. No serial number scanned.", Toast.LENGTH_SHORT).show();
                Intent toAdminHome = new Intent(MainActivity.this, AdminHome.class);
                startActivity(toAdminHome);
                finish();
            }

            //dito mo kunahin yung serial number hehe
            StringBuffer buffer = new StringBuffer(stringImageText);
            buffer.reverse();
            if (buffer.charAt(0) == 'O'){
                buffer.setCharAt(0,'0');
            }
            if (buffer.charAt(1) == 'O'){
                buffer.setCharAt(1,'0');
            }
            if (buffer.charAt(2) == 'O') {
                buffer.setCharAt(2, '0');
            }
            buffer.reverse();
            stringImageText = buffer.toString();
            textView.setText(stringImageText);
            stringImageText = stringImageText.trim();
            ImageFragment imageFragment = new ImageFragment();
            imageFragment.imageSetupFragment(bitmap);
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.res_photo_layout, imageFragment)
                    .addToBackStack(null)
                    .commit();

            //serialNumber = "ABC123";
            String finalStringImageText = stringImageText;

            StringRequest request = new StringRequest(Request.Method.POST, Constant.checkSerialNumberURL, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    //serialNumber = textView.getText().toString();
                    String reorganize;

                    Toast.makeText(MainActivity.this, finalStringImageText, Toast.LENGTH_SHORT).show();

                    SharedPreferences serialPref = getSharedPreferences("SerialPref",MODE_PRIVATE);
                    SharedPreferences.Editor editor = serialPref.edit();
                    editor.putString("serial_number", finalStringImageText);
                    editor.commit();

                    if (finalStringImageText.length() == 10){
                        if (response.equals("success")) {
//                            Toast.makeText(MainActivity.this, "I am in the Database", Toast.LENGTH_SHORT).show();

                            Intent toEditItem = new Intent(MainActivity.this, SetItemDetailsForEditItem.class);
                            startActivity(toEditItem);
                            finish();
                        } else if (response.equals("failure")) {
//                            Toast.makeText(MainActivity.this, "Not in the Database", Toast.LENGTH_SHORT).show();

                            Intent toAddItem = new Intent(MainActivity.this, SetItemDetailsForAddItem.class);
                            startActivity(toAddItem);
                            finish();
                        } else {
                            Toast.makeText(MainActivity.this, "Error", Toast.LENGTH_SHORT).show();
                            Intent toAdminHome = new Intent(MainActivity.this, AdminHome.class);
                            startActivity(toAdminHome);
                            finish();
                        }
                    } else {
                        Toast.makeText(MainActivity.this, "Error. You may have scanned extra characters" +
                                " or too little characters.", Toast.LENGTH_SHORT).show();
                        Intent toAdminHome = new Intent(MainActivity.this, AdminHome.class);
                        startActivity(toAdminHome);
                        finish();
                    }

                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    Toast.makeText(MainActivity.this, error.toString().trim(), Toast.LENGTH_SHORT).show();
                }
            }){
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> data = new HashMap<>();
                    data.put("serial_number", finalStringImageText);
                    return data;
                }
            };
            RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
            requestQueue.add(request);

        }
    }
}
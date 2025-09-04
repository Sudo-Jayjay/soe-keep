package com.example.soekeep_v2;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import net.gotev.uploadservice.MultipartUploadRequest;
import net.gotev.uploadservice.UploadNotificationConfig;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Map;
import java.util.UUID;

import javax.net.ssl.HttpsURLConnection;

public class SetItemDetailsForAddItem extends AppCompatActivity implements AdapterView.OnItemSelectedListener {
    Spinner spnrItemCondition;

    String addSerialNumber, addCondition, addQuantity, addRemarks, groupCode;
    int groupQuantity;

    Button btnAddCancel, btnAddSaveDetails;
    TextView txtAddSerialNumber, txtItemStatus;

    ImageView imageViewAdd;
    ImageButton btnAddImg;

    String[] dispGroupItemName = new String[]{};
    String[] dispGroupItemQuantity = new String[]{};

    Bitmap bitmap;
    String imagePath = "image_path";
    ProgressDialog progressDialog;

    boolean check = true;

    AlertDialog noCodeDialog, saveDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_set_item_details_additem);

        spnrItemCondition = findViewById(R.id.spnrItemCondition);
        btnAddCancel = findViewById(R.id.btnAddCancel);
        btnAddSaveDetails = findViewById(R.id.btnAddSaveDetails);
        txtAddSerialNumber = findViewById(R.id.txtAddSerialNumber);
        imageViewAdd = findViewById(R.id.imageViewAdd);
        btnAddImg = findViewById(R.id.btnAddImg);

        txtItemStatus = findViewById(R.id.txtItemStatus);

        final TextInputEditText txtItemGroupNameDisp = findViewById(R.id.txtItemGroupNameDisp);
        final TextInputEditText txtQuantityDisp = findViewById(R.id.txtQuantityDisp);
        final TextInputEditText txtItemRemarksInput = findViewById(R.id.txtItemRemarksInput);


        SharedPreferences serialPref = getSharedPreferences("SerialPref", MODE_PRIVATE);
        addSerialNumber = serialPref.getString("serial_number", "");

        txtAddSerialNumber.setText(addSerialNumber);

        groupCode = addSerialNumber.substring(3,7);

        getAddGroupData();

        if(dispGroupItemName.length == 0){
            noCodeDialog = new AlertDialog.Builder(SetItemDetailsForAddItem.this).create();
            noCodeDialog.setTitle("ERROR");
            noCodeDialog.setMessage("This group item code does not exist. Add code?");
            noCodeDialog.setCancelable(false);
            noCodeDialog.setButton(DialogInterface.BUTTON_NEGATIVE, "CANCEL", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    noCodeDialog.dismiss();
                    Intent intent = new Intent(SetItemDetailsForAddItem.this, AdminHome.class);
                    startActivity(intent);
                    finish();

                }
            });

            noCodeDialog.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    String itemStatus = "invalid";
                    SharedPreferences itemGroup = getSharedPreferences("ItemGroupPref",MODE_PRIVATE);
                    SharedPreferences.Editor editor = itemGroup.edit();
                    editor.putString("item_code", groupCode);
                    editor.putString("item_status", itemStatus);
                    editor.commit();

                    Intent addCode = new Intent(SetItemDetailsForAddItem.this, AddItemGroup.class);
                    startActivity(addCode);
                    finish();
                }
            });

            noCodeDialog.show();
        }else{

            txtItemGroupNameDisp.setText(dispGroupItemName[0]);
            txtItemGroupNameDisp.setEnabled(false);
            txtItemGroupNameDisp.setFocusable(false);
            txtItemGroupNameDisp.setClickable(false);
            txtItemGroupNameDisp.setCursorVisible(false);
            txtItemGroupNameDisp.setKeyListener(null);

            txtQuantityDisp.setText(dispGroupItemQuantity[0]);
            txtQuantityDisp.setEnabled(false);
            txtQuantityDisp.setFocusable(false);
            txtQuantityDisp.setClickable(false);
            txtQuantityDisp.setCursorVisible(false);
            txtQuantityDisp.setKeyListener(null);

            groupQuantity = Integer.parseInt(dispGroupItemQuantity[0]);
            groupQuantity++;
            addQuantity = Integer.toString(groupQuantity);

            //for item condition spinner
            ArrayAdapter<String> itemConditionAdapter = new ArrayAdapter<>(SetItemDetailsForAddItem.this,
                    R.layout.color_spinner_layout, getResources().getStringArray(R.array.ItemCondition));

            itemConditionAdapter.setDropDownViewResource(R.layout.spinner_dropdown_layout);

            spnrItemCondition.setAdapter(itemConditionAdapter);

            spnrItemCondition.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {
                    addCondition = itemConditionAdapter.getItem(pos);
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {

                }
            });


            btnAddImg.setClickable(true);
            btnAddImg.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent();
                    intent.setType("image/*");
                    intent.setAction(Intent.ACTION_GET_CONTENT);
                    startActivityForResult(Intent.createChooser(intent, "Select Image From Gallery"), 1);
                }
            });

            btnAddSaveDetails.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    saveDialog = new AlertDialog.Builder(SetItemDetailsForAddItem.this).create();
                    saveDialog.setTitle("Confirm Action");
                    saveDialog.setMessage("Are you sure you want add this item?");
                    saveDialog.setCancelable(false);

                    saveDialog.setButton(DialogInterface.BUTTON_NEGATIVE, "CANCEL", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            saveDialog.dismiss();
                        }
                    });

                    saveDialog.setButton(DialogInterface.BUTTON_POSITIVE, "YES", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            //sample hardcoded serial number
                            //addSerialNumber = "ABC123";

                            addRemarks = txtItemRemarksInput.getText().toString();

                            addItem();
                            updateItemGroup();
                            imageUploadToServerFunction();
                        }
                    });

                    saveDialog.show();
                }
            });

            btnAddCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent toAdminHome = new Intent(SetItemDetailsForAddItem.this, AdminHome.class);
                    startActivity(toAdminHome);
                    finish();
                }
            });

        }

    }

    @Override
    protected void onActivityResult(int RC, int RQC, Intent I) {
        super.onActivityResult(RC, RQC, I);
        if (RC == 1 && RQC == RESULT_OK && I != null && I.getData() != null) {
            Uri uri = I.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                imageViewAdd.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void imageUploadToServerFunction(){
        ByteArrayOutputStream byteArrayOutputStreamObject ;
        byteArrayOutputStreamObject = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStreamObject);
        byte[] byteArrayVar = byteArrayOutputStreamObject.toByteArray();

        final String ConvertImage = Base64.encodeToString(byteArrayVar, Base64.DEFAULT);

        class AsyncTaskUploadClass extends AsyncTask<Void,Void,String> {
            @Override
            protected void onPreExecute() {
                super.onPreExecute();
                progressDialog = ProgressDialog.show(SetItemDetailsForAddItem.this,"Saving details.","Please Wait",false,false);
            }

            @Override
            protected void onPostExecute(String string1) {
                super.onPostExecute(string1);

                // Dismiss the progress dialog after done uploading.
                progressDialog.dismiss();

                // Printing uploading success message coming from server on android app.
                Toast.makeText(SetItemDetailsForAddItem.this,string1,Toast.LENGTH_LONG).show();

                // Setting image as transparent after done uploading.
                imageViewAdd.setImageResource(android.R.color.transparent);

                Intent toAdminHome = new Intent(SetItemDetailsForAddItem.this, AdminHome.class);
                startActivity(toAdminHome);
                finish();
            }

            @Override
            protected String doInBackground(Void... params) {
                ImageProcessClass imageProcessClass = new ImageProcessClass();
                HashMap<String,String> HashMapParams = new HashMap<String,String>();
                HashMapParams.put("serial_number", addSerialNumber);
                HashMapParams.put(imagePath, ConvertImage);

                String FinalData = imageProcessClass.ImageHttpRequest(Constant.uploadImageURL, HashMapParams);

                return FinalData;
            }
        }
        AsyncTaskUploadClass AsyncTaskUploadClassOBJ = new AsyncTaskUploadClass();

        AsyncTaskUploadClassOBJ.execute();
    }

    public class ImageProcessClass{
        public String ImageHttpRequest(String requestURL,HashMap<String, String> PData) {
            StringBuilder stringBuilder = new StringBuilder();

            try {
                URL url;
                HttpURLConnection httpURLConnectionObject ;
                OutputStream OutPutStream;
                BufferedWriter bufferedWriterObject ;
                BufferedReader bufferedReaderObject ;
                int RC ;

                url = new URL(requestURL);
                httpURLConnectionObject = (HttpURLConnection) url.openConnection();
                httpURLConnectionObject.setReadTimeout(19000);
                httpURLConnectionObject.setConnectTimeout(19000);
                httpURLConnectionObject.setRequestMethod("POST");
                httpURLConnectionObject.setDoInput(true);
                httpURLConnectionObject.setDoOutput(true);

                OutPutStream = httpURLConnectionObject.getOutputStream();
                bufferedWriterObject = new BufferedWriter(
                        new OutputStreamWriter(OutPutStream, "UTF-8"));

                bufferedWriterObject.write(bufferedWriterDataFN(PData));
                bufferedWriterObject.flush();
                bufferedWriterObject.close();
                OutPutStream.close();

                RC = httpURLConnectionObject.getResponseCode();

                if (RC == HttpsURLConnection.HTTP_OK) {
                    bufferedReaderObject = new BufferedReader(new InputStreamReader(httpURLConnectionObject.getInputStream()));
                    stringBuilder = new StringBuilder();
                    String RC2;

                    while ((RC2 = bufferedReaderObject.readLine()) != null){
                        stringBuilder.append(RC2);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
            return stringBuilder.toString();
        }

        private String bufferedWriterDataFN(HashMap<String, String> HashMapParams) throws UnsupportedEncodingException {
            StringBuilder stringBuilderObject;
            stringBuilderObject = new StringBuilder();

            for (Map.Entry<String, String> KEY : HashMapParams.entrySet()) {
                if (check)
                    check = false;
                else
                    stringBuilderObject.append("&");

                stringBuilderObject.append(URLEncoder.encode(KEY.getKey(), "UTF-8"));
                stringBuilderObject.append("=");
                stringBuilderObject.append(URLEncoder.encode(KEY.getValue(), "UTF-8"));
            }

            return stringBuilderObject.toString();
        }

    }



    public void getAddGroupData(){
        try {

            //create a java class that inherits / super class is asynctask
            //then call the created class here and get the result
            Object result = new FetchEditGroupData(groupCode).execute().get();

            //use the result to fill our variables
            //1. convert string to JSON array since the record composed of many records
            //JSON (JavaScript Object Notation) object is like this
            /*
                {
                    name: "juan",
                    age: "18"
                }
             */
            JSONArray ja = new JSONArray (result.toString ());

            //2. Iterate the data of JSONArray and convert it to JSONObject;


            for (int i = 0; i < ja.length (); i++) {
                JSONObject jo = ja.getJSONObject (i);

                String item_name = jo.getString ("item_name");
                String item_quantity = jo.getString ("item_quantity");


                //push data in their respective array variable
                dispGroupItemName = ArrayHelper.push (dispGroupItemName, item_name);
                dispGroupItemQuantity = ArrayHelper.push (dispGroupItemQuantity, item_quantity);

            }

        } catch (Exception ex) {
            Log.d ("Conversion ERROR", ex.getMessage ());
        }
    }

    public void addItem(){
        RequestQueue requestQueue = Volley.newRequestQueue(SetItemDetailsForAddItem.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constant.addItemURL, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Log.i("Hitesh"," "+response);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Log.i("Hitesh",""+error);
                Toast.makeText(SetItemDetailsForAddItem.this, ""+error, Toast.LENGTH_SHORT).show();

            }
        }){
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> stringMap = new HashMap<>();
                stringMap.put("serial_number", addSerialNumber);
                stringMap.put("equipment_code", groupCode);
                stringMap.put("remarks", addRemarks);
                stringMap.put("equipment_condition", addCondition);
                return stringMap;
            }
        };

        requestQueue.add(stringRequest);
    }

    public void updateItemGroup(){
        RequestQueue requestQueue = Volley.newRequestQueue(SetItemDetailsForAddItem.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constant.updateItemGroupQuantityURL, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Log.i("Hitesh"," "+response);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Log.i("Hitesh",""+error);
                Toast.makeText(SetItemDetailsForAddItem.this, ""+error, Toast.LENGTH_SHORT).show();

            }
        }){
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> stringMap = new HashMap<>();
                stringMap.put("item_code", groupCode);
                stringMap.put("item_quantity", addQuantity);

                return stringMap;
            }
        };

        requestQueue.add(stringRequest);
    }



    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        Toast.makeText(this, adapterView.getSelectedItem().toString(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }




}
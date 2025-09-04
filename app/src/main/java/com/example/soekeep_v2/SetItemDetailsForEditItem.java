package com.example.soekeep_v2;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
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

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

public class SetItemDetailsForEditItem extends AppCompatActivity implements AdapterView.OnItemSelectedListener {

    TextView txtEditSerialNumber;
    Button btnChangeImg, btnDeleteItem, btnEditCancel, btnEditSaveDetails;
    TextInputEditText txtEditItemGroupNameDisp, txtEditQuantityDisp, txtEditItemRemarksInput;
    ImageView imageViewEdit;

    Spinner spnrEditItemCondition;

    String cmpSerialNumber, cmpGroupCode;
    String editCondition, editQuantity, editRemarks;

    int quantity;

    String[] dispEditGroupItemName = new String[]{};
    String[] dispEditGroupItemQuantity = new String[]{};
    String[] dispEditRemarks = new String[]{};
    String[] dispEditItemCondition = new String[]{};

    Bitmap bitmapEdit;
    String imagePathEdit = "image_path";
    ProgressDialog progressDialogEdit;

    AlertDialog confirmSave, confirmDelete;

    boolean checkEdit = true;

    int checker = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_set_item_details_editcurrentitem);

        txtEditSerialNumber = findViewById(R.id.txtEditSerialNumber);
        btnChangeImg = findViewById(R.id.btnChangeImg);
        btnDeleteItem = findViewById(R.id.btnDeleteItem);
        btnEditCancel = findViewById(R.id.btnEditCancel);
        btnEditSaveDetails = findViewById(R.id.btnEditSaveDetails);
        txtEditItemGroupNameDisp = findViewById(R.id.txtEditItemGroupNameDisp);
        txtEditQuantityDisp = findViewById(R.id.txtEditQuantityDisp);
        txtEditItemRemarksInput = findViewById(R.id.txtEditItemRemarksInput);
        imageViewEdit = findViewById(R.id.imageViewEdit);


        SharedPreferences serialPref = getSharedPreferences("SerialPref", MODE_PRIVATE);
        cmpSerialNumber = serialPref.getString("serial_number", "");

        txtEditSerialNumber.setText(cmpSerialNumber);

        cmpGroupCode = cmpSerialNumber.substring(3,7);

        //get current item details
        getEditData();

        //get item group details
        getEditGroupData();

        Picasso.with(this).load("https://soekeep.000webhostapp.com/equipment_images/" + cmpSerialNumber + ".jpg")
                .memoryPolicy(MemoryPolicy.NO_CACHE).networkPolicy(NetworkPolicy.NO_CACHE).into(imageViewEdit);
        //Picasso.with(this).load("/storage/ssd4/830/18852830/public_html/" + cmpSerialNumber + ".jpg").into(imageViewEdit);

        txtEditSerialNumber.setText(cmpSerialNumber);
        txtEditItemRemarksInput.setText(dispEditRemarks[0]);

        txtEditItemGroupNameDisp.setText(dispEditGroupItemName[0]);
        txtEditItemGroupNameDisp.setEnabled(false);
        txtEditItemGroupNameDisp.setFocusable(false);
        txtEditItemGroupNameDisp.setClickable(false);
        txtEditItemGroupNameDisp.setCursorVisible(false);
        txtEditItemGroupNameDisp.setKeyListener(null);

        txtEditQuantityDisp.setText(dispEditGroupItemQuantity[0]);
        txtEditQuantityDisp.setEnabled(false);
        txtEditQuantityDisp.setFocusable(false);
        txtEditQuantityDisp.setClickable(false);
        txtEditQuantityDisp.setCursorVisible(false);
        txtEditQuantityDisp.setKeyListener(null);


        //editCurrentItemSpinners
        spnrEditItemCondition = findViewById(R.id.spnrEditItemCondition);


        //for item condition spinner
        ArrayAdapter<String> itemConditionAdapter1 = new ArrayAdapter<>(SetItemDetailsForEditItem.this,
                R.layout.color_spinner_layout, getResources().getStringArray(R.array.ItemCondition));

        itemConditionAdapter1.setDropDownViewResource(R.layout.spinner_dropdown_layout);

        spnrEditItemCondition.setAdapter(itemConditionAdapter1);

        for (int x = 0; x < itemConditionAdapter1.getCount(); x++){
            if (itemConditionAdapter1.getItem(x).toString().equals(dispEditItemCondition[0])){
                spnrEditItemCondition.setSelection(x);
            }
        }


        spnrEditItemCondition.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {
                editCondition = itemConditionAdapter1.getItem(pos);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        btnChangeImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(intent, "Select Image From Gallery"), 1);

                checker = 1;
            }
        });


        btnEditSaveDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                confirmSave = new AlertDialog.Builder(SetItemDetailsForEditItem.this).create();
                confirmSave.setTitle("Confirm Action");
                confirmSave.setMessage("Are you sure you want to save your changes?");
                confirmSave.setCancelable(false);

                confirmSave.setButton(DialogInterface.BUTTON_NEGATIVE, "CANCEL", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        confirmSave.dismiss();
                    }
                });

                confirmSave.setButton(DialogInterface.BUTTON_POSITIVE, "YES", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        editRemarks = txtEditItemRemarksInput.getText().toString();

                        setEditData();

                        if (checker == 1){
                            editImageUploadToServerFunction();
                        }else{
                            Intent toAdminHome = new Intent(SetItemDetailsForEditItem.this, AdminHome.class);
                            startActivity(toAdminHome);
                            finish();
                        }
                    }
                });

                confirmSave.show();
            }
        });

        btnEditCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toAdminHome = new Intent(SetItemDetailsForEditItem.this, AdminHome.class);
                startActivity(toAdminHome);
                finish();
            }
        });

        btnDeleteItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                confirmDelete = new AlertDialog.Builder(SetItemDetailsForEditItem.this).create();
                confirmDelete.setTitle("Confirm Action");
                confirmDelete.setMessage("Are you sure you want to delete this item and all its data?");
                confirmDelete.setCancelable(false);

                confirmDelete.setButton(DialogInterface.BUTTON_NEGATIVE, "CANCEL", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        confirmDelete.dismiss();
                    }
                });

                confirmDelete.setButton(DialogInterface.BUTTON_POSITIVE, "YES", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        editQuantity = dispEditGroupItemQuantity[0];
                        quantity = Integer.parseInt(editQuantity);
                        if (quantity > 0){
                            quantity--;
                        }else{
                            quantity = 0;
                        }

                        editQuantity = Integer.toString(quantity);

                        updateEditItemGroup();
                        deleteEditData();

                        Intent toAdminHome = new Intent(SetItemDetailsForEditItem.this, AdminHome.class);
                        startActivity(toAdminHome);
                        finish();
                    }
                });

                confirmDelete.show();
            }
        });

    }

    @Override
    protected void onActivityResult(int RC, int RQC, Intent I) {
        super.onActivityResult(RC, RQC, I);
        if (RC == 1 && RQC == RESULT_OK && I != null && I.getData() != null) {
            Uri uri = I.getData();
            try {
                bitmapEdit = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                imageViewEdit.setImageBitmap(bitmapEdit);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void editImageUploadToServerFunction(){
        ByteArrayOutputStream byteArrayOutputStreamObject ;
        byteArrayOutputStreamObject = new ByteArrayOutputStream();
        bitmapEdit.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStreamObject);
        byte[] byteArrayVar = byteArrayOutputStreamObject.toByteArray();

        final String ConvertImage = Base64.encodeToString(byteArrayVar, Base64.DEFAULT);

        class AsyncTaskUploadClass extends AsyncTask<Void,Void,String> {
            @Override
            protected void onPreExecute() {
                super.onPreExecute();
                progressDialogEdit = ProgressDialog.show(SetItemDetailsForEditItem.this,"Saving details.","Please Wait",false,false);
            }

            @Override
            protected void onPostExecute(String string1) {
                super.onPostExecute(string1);

                // Dismiss the progress dialog after done uploading.
                progressDialogEdit.dismiss();

                // Printing uploading success message coming from server on android app.
                Toast.makeText(SetItemDetailsForEditItem.this,string1,Toast.LENGTH_LONG).show();

                // Setting image as transparent after done uploading.
                imageViewEdit.setImageResource(android.R.color.transparent);

                Intent toAdminHome = new Intent(SetItemDetailsForEditItem.this, AdminHome.class);
                startActivity(toAdminHome);
                finish();
            }

            @Override
            protected String doInBackground(Void... params) {
                SetItemDetailsForEditItem.EditImageProcessClass imageProcessClass = new SetItemDetailsForEditItem.EditImageProcessClass();
                HashMap<String,String> HashMapParams = new HashMap<String,String>();
                HashMapParams.put("serial_number", cmpSerialNumber);
                HashMapParams.put(imagePathEdit, ConvertImage);

                String FinalData = imageProcessClass.ImageHttpRequest(Constant.updateUploadImageURL, HashMapParams);

                return FinalData;
            }
        }
        AsyncTaskUploadClass AsyncTaskUploadClassOBJ = new AsyncTaskUploadClass();

        AsyncTaskUploadClassOBJ.execute();
    }

    public class EditImageProcessClass{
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
                if (checkEdit)
                    checkEdit = false;
                else
                    stringBuilderObject.append("&");

                stringBuilderObject.append(URLEncoder.encode(KEY.getKey(), "UTF-8"));
                stringBuilderObject.append("=");
                stringBuilderObject.append(URLEncoder.encode(KEY.getValue(), "UTF-8"));
            }

            return stringBuilderObject.toString();
        }

    }



    public void getEditGroupData(){
        try {

            //create a java class that inherits / super class is asynctask
            //then call the created class here and get the result
            Object result = new FetchEditGroupData(cmpGroupCode).execute().get();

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
                dispEditGroupItemName = ArrayHelper.push (dispEditGroupItemName, item_name);
                dispEditGroupItemQuantity = ArrayHelper.push (dispEditGroupItemQuantity, item_quantity);

            }

        } catch (Exception ex) {
            Log.d ("Conversion ERROR", ex.getMessage ());
        }
    }

    public void getEditData(){
        try {

            //create a java class that inherits / super class is asynctask
            //then call the created class here and get the result
            Object result = new FetchEditData(cmpSerialNumber).execute().get();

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

                String equipment_condition = jo.getString ("equipment_condition");
                String remarks = jo.getString ("remarks");

                //push data in their respective array variable
                dispEditItemCondition = ArrayHelper.push (dispEditItemCondition, equipment_condition);
                dispEditRemarks = ArrayHelper.push (dispEditRemarks, remarks);
            }

        } catch (Exception ex) {
            Log.d ("Conversion ERROR", ex.getMessage ());
        }
    }

    public void setEditData(){
        RequestQueue requestQueue = Volley.newRequestQueue(SetItemDetailsForEditItem.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constant.editItemURL, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Log.i("Hitesh"," "+response);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Log.i("Hitesh",""+error);
                Toast.makeText(SetItemDetailsForEditItem.this, ""+error, Toast.LENGTH_SHORT).show();

            }
        }){
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> stringMap = new HashMap<>();
                stringMap.put("remarks", editRemarks);
                stringMap.put("equipment_condition", editCondition);
                stringMap.put("serial_number", cmpSerialNumber);
                return stringMap;
            }
        };

        requestQueue.add(stringRequest);
    }

    public void deleteEditData(){
        RequestQueue requestQueue = Volley.newRequestQueue(SetItemDetailsForEditItem.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constant.deleteEditItemURL, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Log.i("Hitesh"," "+response);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Log.i("Hitesh",""+error);
                Toast.makeText(SetItemDetailsForEditItem.this, ""+error, Toast.LENGTH_SHORT).show();

            }
        }){
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> stringMap = new HashMap<>();
                stringMap.put("serial_number", cmpSerialNumber);
                return stringMap;
            }
        };

        requestQueue.add(stringRequest);
    }

    public void updateEditItemGroup(){
        RequestQueue requestQueue = Volley.newRequestQueue(SetItemDetailsForEditItem.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constant.updateItemGroupQuantityURL, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Log.i("Hitesh"," "+response);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Log.i("Hitesh",""+error);
                Toast.makeText(SetItemDetailsForEditItem.this, ""+error, Toast.LENGTH_SHORT).show();

            }
        }){
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> stringMap = new HashMap<>();
                stringMap.put("item_code", cmpGroupCode);
                stringMap.put("item_quantity", editQuantity);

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
package com.example.soekeep_v2;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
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

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class AddItemGroup extends AppCompatActivity {

    TextView txtItemGroupLbl, lblStatus;
    TextInputEditText txtItemCodeDisp, txtItemNameDisp, txtItemQuantityDisp, txtItemDescrDisp;
    Button btnGroupCancel, btnGroupSave;
    Spinner spnrItemGroupCategory;
    ArrayAdapter<String> itemGroupAdapter;
    AlertDialog saveGroup;

    String passedItemCode, itemStatus;
    String editGroupCode, editGroupName, editGroupCategory, editGroupDescription;

    String url = "";

    String[] groupItemCode = new String[]{};
    String[] groupItemName = new String[]{};
    String[] groupItemCategory = new String[]{};
    String[] groupItemDescription = new String[]{};
    String[] groupItemQuantity = new String[]{};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_edit_item_group);

        txtItemGroupLbl = findViewById(R.id.txtItemGroupLbl);
        lblStatus = findViewById(R.id.lblStatus);
        txtItemCodeDisp = findViewById(R.id.txtItemCodeDisp);
        txtItemNameDisp = findViewById(R.id.txtItemNameDisp);
        txtItemQuantityDisp = findViewById(R.id.txtItemQuantityDisp);
        txtItemDescrDisp = findViewById(R.id.txtItemDescrDisp);
        spnrItemGroupCategory = findViewById(R.id.spnrItemGroupCategory);
        btnGroupCancel = findViewById(R.id.btnGroupCancel);
        btnGroupSave = findViewById(R.id.btnGroupSave);

        SharedPreferences itemGroup = getSharedPreferences("ItemGroupPref", MODE_PRIVATE);
        passedItemCode = itemGroup.getString("item_code", "");
        itemStatus = itemGroup.getString("item_status", "");

        txtItemQuantityDisp.setEnabled(false);
        txtItemQuantityDisp.setFocusable(false);
        txtItemQuantityDisp.setClickable(false);
        txtItemQuantityDisp.setCursorVisible(false);
        txtItemQuantityDisp.setKeyListener(null);


        itemGroupAdapter = new ArrayAdapter<>(AddItemGroup.this,
                R.layout.color_spinner_layout, getResources().getStringArray(R.array.ItemCategory));

        itemGroupAdapter.setDropDownViewResource(R.layout.spinner_dropdown_layout);

        spnrItemGroupCategory.setAdapter(itemGroupAdapter);


        if (itemStatus.equals("valid")){
            url = Constant.editItemGroupURL;
//            Toast.makeText(AddItemGroup.this, url, Toast.LENGTH_SHORT).show();
            getGroupData();
            showGroupData();

            for (int x = 0; x < itemGroupAdapter.getCount(); x++){
                if (itemGroupAdapter.getItem(x).toString().equals(groupItemCategory[0])){
                    spnrItemGroupCategory.setSelection(x);
                }
            }

        }else if(itemStatus.equals("invalid")){
            url = Constant.addItemGroupURL;
//            Toast.makeText(AddItemGroup.this, url, Toast.LENGTH_SHORT).show();
            txtItemGroupLbl.setText("Add Item Group");
            lblStatus.setText("This item group is not yet in the inventory system. Add new item group.");
            txtItemCodeDisp.setText(passedItemCode);
        }else{
            Toast.makeText(AddItemGroup.this, "Error", Toast.LENGTH_SHORT).show();
            Intent toAdminHome = new Intent(AddItemGroup.this, AdminHome.class);
            startActivity(toAdminHome);
            finish();
        }


        //for item category spinner
        spnrItemGroupCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long l) {
                editGroupCategory = itemGroupAdapter.getItem(pos);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        btnGroupSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                saveGroup = new AlertDialog.Builder(AddItemGroup.this).create();
                saveGroup.setTitle("Confirm Action");
                saveGroup.setMessage("Are you sure you want add this item group?");
                saveGroup.setCancelable(false);

                saveGroup.setButton(DialogInterface.BUTTON_NEGATIVE, "CANCEL", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        saveGroup.dismiss();
                    }
                });

                saveGroup.setButton(DialogInterface.BUTTON_POSITIVE, "YES", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //sample hardcoded serial number
                        //addSerialNumber = "ABC123";

                        editGroupCode = txtItemCodeDisp.getText().toString();
                        editGroupName = txtItemNameDisp.getText().toString();
                        editGroupDescription = txtItemDescrDisp.getText().toString();

//                        Toast.makeText(AddItemGroup.this, editGroupCode + ", " + editGroupName + ", " + editGroupDescription + ", " + editGroupCategory, Toast.LENGTH_SHORT).show();

                        setGroupData();

                        Intent toAdminHome = new Intent(AddItemGroup.this, AdminHome.class);
                        startActivity(toAdminHome);
                        finish();
                    }
                });

                saveGroup.show();
            }
        });


        btnGroupCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toAdminHome = new Intent(AddItemGroup.this, AdminHome.class);
                startActivity(toAdminHome);
                finish();
            }
        });

    }

    public void showGroupData(){
        txtItemGroupLbl.setText("Edit Item Group");
        lblStatus.setText("This item group is in the inventory system. Edit item group.");
        txtItemCodeDisp.setText(groupItemCode[0]);
        txtItemNameDisp.setText(groupItemName[0]);
        txtItemQuantityDisp.setText(groupItemQuantity[0]);
        txtItemDescrDisp.setText(groupItemDescription[0]);
    }


    public void getGroupData(){
        try {

            //create a java class that inherits / super class is asynctask
            //then call the created class here and get the result
            Object result = new FetchEditGroupData(passedItemCode).execute().get();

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

                String item_code = jo.getString ("item_code");
                String item_name = jo.getString ("item_name");
                String item_category = jo.getString ("item_category");
                String item_description = jo.getString ("item_description");
                String item_quantity = jo.getString ("item_quantity");


                //push data in their respective array variable
                groupItemCode = ArrayHelper.push (groupItemCode, item_code);
                groupItemName = ArrayHelper.push (groupItemName, item_name);
                groupItemCategory = ArrayHelper.push (groupItemCategory, item_category);
                groupItemDescription = ArrayHelper.push (groupItemDescription, item_description);
                groupItemQuantity = ArrayHelper.push (groupItemQuantity, item_quantity);

            }

        } catch (Exception ex) {
            Log.d ("Conversion ERROR", ex.getMessage ());
        }
    }

    public void setGroupData(){
        RequestQueue requestQueue = Volley.newRequestQueue(AddItemGroup.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Log.i("Hitesh"," "+response);

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Log.i("Hitesh",""+error);
                Toast.makeText(AddItemGroup.this, ""+error, Toast.LENGTH_SHORT).show();

            }
        }){
            @Override
            protected Map<String, String> getParams() {
                Map<String,String> stringMap = new HashMap<>();
                stringMap.put("item_code", editGroupCode);
                stringMap.put("item_name", editGroupName);
                stringMap.put("item_category", editGroupCategory);
                stringMap.put("item_description", editGroupDescription);

                return stringMap;
            }
        };

        requestQueue.add(stringRequest);
    }

}
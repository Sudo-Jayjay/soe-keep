package com.example.soekeep_v2;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class AdminHome extends AppCompatActivity {

    Button btnScanSerialNumber, btnViewReports, btnLogout, btnAddItemGroup;
    AlertDialog alertDialog, alertDialogInput, alertDialogNotice;
    TextView txtDate;
    EditText alertInput;

    String date, itemCode, itemStatus;
    SimpleDateFormat dateFormat;

    private TextView txtTime;
    private SimpleDateFormat timeFormat = new SimpleDateFormat("KK:mm aaa");
    private boolean active;
    private final Handler handler;

    private final Runnable dateTimeRunnable = new Runnable() {
        @Override
        public void run() {
            if(active){
                if(txtTime != null){
                    txtTime.setText(getTime());
                }
                handler.postDelayed(dateTimeRunnable, 1000);
            }
        }
    };

    public AdminHome() {
        handler = new Handler();
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        btnScanSerialNumber = findViewById(R.id.btnScanSerialNumber);
        btnViewReports = findViewById(R.id.btnViewReports);
        btnLogout = findViewById(R.id.btnLogout);
        txtDate = findViewById(R.id.txtDate);
        txtTime = findViewById(R.id.txtTime);
        btnAddItemGroup = findViewById(R.id.btnAddItemGroup);

        startClock();

        dateFormat = new SimpleDateFormat("dd LLL yyyy");
        date = dateFormat.format(new Date());
        txtDate.setText(date);

        btnScanSerialNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialogNotice = new AlertDialog.Builder(AdminHome.this).create();
                alertDialogNotice.setTitle("Notice!");
                alertDialogNotice.setMessage("This system only accounts for items for recalibration. Proceed?");
                alertDialogNotice.setCancelable(false);
                alertDialogNotice.setButton(DialogInterface.BUTTON_NEGATIVE, "CANCEL", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        alertDialogNotice.dismiss();

                    }
                });

                alertDialogNotice.setButton(DialogInterface.BUTTON_POSITIVE, "YES", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent toCamera = new Intent(AdminHome.this, MainActivity.class);
                        startActivity(toCamera);
                        finish();
                    }
                });

                alertDialogNotice.show();
            }
        });

        btnViewReports.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toReports = new Intent(AdminHome.this, AdminViewInventoryReports.class);
                startActivity(toReports);
            }
        });

        btnAddItemGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialogInput = new AlertDialog.Builder(AdminHome.this).create();
                alertDialogInput.setTitle("Item Group Code");
                alertDialogInput.setMessage("Enter Item Group Code to check if it exists.");
                alertDialogInput.setCancelable(false);

                alertInput = new EditText(AdminHome.this);
                alertDialogInput.setView(alertInput);

                alertDialogInput.setButton(DialogInterface.BUTTON_POSITIVE, "SUBMIT", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        itemCode = alertInput.getText().toString();

                        if(!itemCode.isEmpty()){
                            StringRequest request = new StringRequest(Request.Method.POST, Constant.checkItemCodeURL, new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    //String responseResult = response.substring(0,7);
                                    //String response_UserID = response.substring(8);

                                    if (response.equals("success")) {
                                        itemStatus = "valid";

                                        SharedPreferences itemGroup = getSharedPreferences("ItemGroupPref",MODE_PRIVATE);
                                        SharedPreferences.Editor editor = itemGroup.edit();
                                        editor.putString("item_code", itemCode);
                                        editor.putString("item_status", itemStatus);
                                        editor.commit();

                                        Intent toAdminHome = new Intent(AdminHome.this, AddItemGroup.class);
                                        startActivity(toAdminHome);
                                        finish();
                                    } else if (response.equals("failure")) {
                                        itemStatus = "invalid";
                                        SharedPreferences itemGroup = getSharedPreferences("ItemGroupPref",MODE_PRIVATE);
                                        SharedPreferences.Editor editor = itemGroup.edit();
                                        editor.putString("item_code", itemCode);
                                        editor.putString("item_status", itemStatus);
                                        editor.commit();

                                        Intent toAdminHome = new Intent(AdminHome.this, AddItemGroup.class);
                                        startActivity(toAdminHome);
                                        finish();
                                    }
                                }
                            }, new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    Toast.makeText(AdminHome.this, error.toString().trim(), Toast.LENGTH_SHORT).show();
                                }
                            }){
                                @Override
                                protected Map<String, String> getParams() throws AuthFailureError {
                                    Map<String, String> data = new HashMap<>();
                                    data.put("item_code", itemCode);
                                    return data;
                                }
                            };
                            RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
                            requestQueue.add(request);
                        }else {
                            Toast.makeText(AdminHome.this, "Incomplete fields.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                alertDialogInput.setButton(DialogInterface.BUTTON_NEGATIVE, "CANCEL", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        alertDialogInput.dismiss();
                    }
                });

                alertDialogInput.show();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                alertDialog = new AlertDialog.Builder(AdminHome.this).create();
                alertDialog.setTitle("Logout");
                alertDialog.setMessage("Are you sure you want to logout?");
                alertDialog.setCancelable(false);
                alertDialog.setButton(DialogInterface.BUTTON_NEGATIVE, "CANCEL", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        alertDialog.dismiss();

                    }
                });

                alertDialog.setButton(DialogInterface.BUTTON_POSITIVE, "OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(AdminHome.this, Login.class);
                        startActivity(intent);
                        finish();
                    }
                });

                alertDialog.show();
            }
        });

    }

    private String getTime(){
        return timeFormat.format(new Date());
    }

    private void startClock(){
        active = true;
        handler.post(dateTimeRunnable);
    }

}



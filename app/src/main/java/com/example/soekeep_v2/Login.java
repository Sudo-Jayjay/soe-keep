package com.example.soekeep_v2;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

public class Login extends AppCompatActivity {

    String urlWebApp = "http://192.168.1.18/eslo_webapp/";
    String username, password;

    Button btnCancel2;
    ProgressBar adminProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        btnCancel2 = findViewById(R.id.btnCancel2);
        final Button btnLogIn = findViewById(R.id.btnLogin);
        final TextInputEditText txtEmail = findViewById(R.id.txtInputEmailLoginAdmin);
        final TextInputEditText txtPassword = findViewById(R.id.txtInputPassLoginAdmin);
        adminProgress = findViewById(R.id.adminProgress);


        btnLogIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                username = txtEmail.getText().toString();
                password = txtPassword.getText().toString();

                if(!(username.isEmpty() )&& !(password.isEmpty())){
                    adminProgress.setVisibility(View.VISIBLE);
                    StringRequest request = new StringRequest(Request.Method.POST, Constant.loginURL, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            //String responseResult = response.substring(0,7);
                            //String response_UserID = response.substring(8);

                            if (response.equals("success")) {
                                adminProgress.setVisibility(View.GONE);

//                                SharedPreferences sharedPreferences = getSharedPreferences("MySharedPref",MODE_PRIVATE);
//                                SharedPreferences.Editor editor = sharedPreferences.edit();
//                                editor.putString("userid", response_UserID);
//                                editor.commit();

                                Intent toAdminHome = new Intent(Login.this, AdminHome.class);
                                startActivity(toAdminHome);
                                finish();
                            } else if (response.equals("failure")) {
                                adminProgress.setVisibility(View.GONE);
                                Toast.makeText(Login.this, "Incorrect login credentials.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Toast.makeText(Login.this, error.toString().trim(), Toast.LENGTH_SHORT).show();
                        }
                    }){
                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {
                            Map<String, String> data = new HashMap<>();
                            data.put("username", username);
                            data.put("password", password);
                            return data;
                        }
                    };
                    RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
                    requestQueue.add(request);
                }else {
                    Toast.makeText(Login.this, "Incomplete fields.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnCancel2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toUser = new Intent(Login.this, UserHome.class);
                startActivity(toUser);
                finish();
            }
        });
    }

}

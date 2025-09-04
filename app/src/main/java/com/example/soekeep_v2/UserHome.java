package com.example.soekeep_v2;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class UserHome extends AppCompatActivity {

    Button btnBorrowItem, btnAdminLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_home);

        btnBorrowItem = findViewById(R.id.btnBorrowItem);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);

        btnBorrowItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toWebApp = new Intent(UserHome.this, EsloLogin.class);
                startActivity(toWebApp);
            }
        });

        btnAdminLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toAdminLogin = new Intent(UserHome.this, Login.class);
                startActivity(toAdminLogin);
            }
        });

    }
}
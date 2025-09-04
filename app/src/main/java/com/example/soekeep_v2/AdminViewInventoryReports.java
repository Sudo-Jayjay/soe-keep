package com.example.soekeep_v2;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class AdminViewInventoryReports extends AppCompatActivity {

    Button btnBorrowedItem, btnDamagedItem, btnTransactionTrail, btnBackInventoryReports;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_view_inventory_reports);

        btnBorrowedItem = findViewById(R.id.btnBorrowedItem);
        btnDamagedItem = findViewById(R.id.btnDamagedItem);
        btnTransactionTrail = findViewById(R.id.btnTransactionTrail);
        btnBackInventoryReports = findViewById(R.id.btnBackInventoryReports);

        btnBorrowedItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toBorrowReports = new Intent(AdminViewInventoryReports.this, BorrowReports.class);
                startActivity(toBorrowReports);
            }
        });

        btnDamagedItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toDamageReports = new Intent(AdminViewInventoryReports.this, DamageReports.class);
                startActivity(toDamageReports);
            }
        });

        btnTransactionTrail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toTransactionTrail = new Intent(AdminViewInventoryReports.this, TransactionTrail.class);
                startActivity(toTransactionTrail);
            }
        });

        btnBackInventoryReports.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent backToHome = new Intent(AdminViewInventoryReports.this, AdminHome.class);
                startActivity(backToHome);
                finish();
            }
        });

    }
}
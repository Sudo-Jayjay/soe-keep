package com.example.soekeep_v2;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import java.util.ArrayList;

public class TransactionTrailDetails extends AppCompatActivity {

    Button btnBackToList;
    ListView trailListView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_trail_details);

        btnBackToList = findViewById(R.id.btnBackToList);
        trailListView = findViewById(R.id.trailListView);

        ArrayList trailDetails = (ArrayList)getIntent().getSerializableExtra("trailDetails");

        ArrayAdapter detailAdapter = new ArrayAdapter(TransactionTrailDetails.this, R.layout.trail_details_layout, trailDetails);
        trailListView.setAdapter(detailAdapter);

        btnBackToList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toTrail = new Intent(TransactionTrailDetails.this, TransactionTrail.class);
                startActivity(toTrail);
                finish();
            }
        });

    }
}
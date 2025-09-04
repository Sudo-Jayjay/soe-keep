package com.example.soekeep_v2;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class TransactionTrail extends AppCompatActivity {

    Button btnReturned, btnApproved, btnRequested, btnBackTransactionTrail;

    ListView listTransactionTrail;
    SwipeRefreshLayout trailRefresh;
    ArrayAdapter adapter;

    int x;
    int pointer = 0;

    String[] request_id = {};
    String[] student_name = {};
    String[] student_num = {};
    String[] section = {};
    String[] instructor_name = {};
    String[] borrowed_datetime = {};
    String[] returned_datetime = {};
    String[] returned_to = {};
    String[] status = {};
    String[] remarks = {};

    ArrayList<String> requestIDList = new ArrayList<>();
    ArrayList<String> detailList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_transaction_trail);

        btnReturned = findViewById(R.id.btnReturned);
        btnApproved = findViewById(R.id.btnApproved);
        btnRequested = findViewById(R.id.btnRequested);
        btnBackTransactionTrail = findViewById(R.id.btnBackTransactionTrail);
        //trailRefresh = findViewById(R.id.trailRefresh);
        listTransactionTrail = findViewById(R.id.listTransactionTrail);


        btnReturned.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                pointer = 1;

                adapter = new ArrayAdapter(TransactionTrail.this, android.R.layout.simple_list_item_1, requestIDList);
                adapter.clear();
                requestIDList.clear();
                detailList.clear();

                getReports();

                for (x = 0; x < request_id.length; x++){
                    if (status[x].equals("RETURNED")){
                        requestIDList.add(request_id[x]);
                    }
                }

                adapter = new ArrayAdapter(TransactionTrail.this, R.layout.trail_list_layout, requestIDList);
                listTransactionTrail.setAdapter(adapter);

                //trailRefresh.setRefreshing(false);

                clearString();
            }
        });



        btnApproved.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                pointer = 2;

                adapter = new ArrayAdapter(TransactionTrail.this, android.R.layout.simple_list_item_1, requestIDList);
                adapter.clear();
                requestIDList.clear();
                detailList.clear();

                getReports();
                for (x = 0; x < request_id.length; x++){
                    if (status[x].equals("APPROVED BY INSTRUCTOR")){
                        requestIDList.add(request_id[x]);
                    }
                }

                adapter = new ArrayAdapter(TransactionTrail.this, R.layout.trail_list_layout, requestIDList);
                listTransactionTrail.setAdapter(adapter);

                //trailRefresh.setRefreshing(false);

                clearString();
            }
        });


        btnRequested.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                pointer = 3;

                adapter = new ArrayAdapter(TransactionTrail.this, android.R.layout.simple_list_item_1, requestIDList);
                adapter.clear();
                requestIDList.clear();
                detailList.clear();

                getReports();
                for (x = 0; x < request_id.length; x++){
                    if (status[x].equals("REQUESTED")){
                        requestIDList.add(request_id[x]);
                    }
                }

                adapter = new ArrayAdapter(TransactionTrail.this, R.layout.trail_list_layout, requestIDList);
                listTransactionTrail.setAdapter(adapter);

                // trailRefresh.setRefreshing(false);

                clearString();
            }
        });

        
        btnBackTransactionTrail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent toReports = new Intent(TransactionTrail.this, AdminViewInventoryReports.class);
                startActivity(toReports);
                finish();
            }
        });

        listTransactionTrail.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {

                getReports();

                for (int i = 0; i < status.length; i++){
                    if(request_id[i].equals(requestIDList.get(position))){
                        detailList.add("Request ID: " + request_id[i]);
                        detailList.add("Student Name: " + student_name[i]);
                        detailList.add("Student No.: " + student_num[i]);
                        detailList.add("Section: " + section[i]);
                        detailList.add("Instructor Name: " + instructor_name[i]);
                        detailList.add("Date Borrowed: " + borrowed_datetime[i]);
                        detailList.add("Date Returned: " + returned_datetime[i]);
                        detailList.add("Remarks: " + remarks[i]);
                    }
                }


                Intent toTrailDetails = new Intent(TransactionTrail.this, TransactionTrailDetails.class);
                toTrailDetails.putStringArrayListExtra("trailDetails", detailList);
                startActivity(toTrailDetails);
            }
        });

    }



    public void getReports(){
        try {

            //create a java class that inherits / super class is asynctask
            //then call the created class here and get the result
            Object result = new FetchTransactionTrail().execute ().get ();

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

                String req_id = jo.getString ("request_id");
                String stdnt_name = jo.getString ("student_name");
                String stndt_num = jo.getString ("student_num");
                String sec = jo.getString ("section");
                String inst_name = jo.getString ("instructor_name");
                String borrow_date = jo.getString ("borrowed_datetime");
                String return_date = jo.getString ("returned_datetime");
                String ret_to = jo.getString ("returned_to");
                String stat = jo.getString ("status");
                String rem = jo.getString ("remarks");

                //push data in their respective array variable
                request_id = ArrayHelper.push (request_id, req_id);
                student_name = ArrayHelper.push (student_name, stdnt_name);
                student_num = ArrayHelper.push (student_num, stndt_num);
                section = ArrayHelper.push (section, sec);
                instructor_name = ArrayHelper.push (instructor_name, inst_name);
                borrowed_datetime = ArrayHelper.push (borrowed_datetime, borrow_date);
                returned_datetime = ArrayHelper.push (returned_datetime, return_date);
                returned_to = ArrayHelper.push (returned_to, ret_to);
                status = ArrayHelper.push (status, stat);
                remarks = ArrayHelper.push (remarks, rem);

            }

        } catch (Exception ex) {
            Log.d ("Conversion ERROR", ex.getMessage ());
        }
    }

    public void clearString() {
        request_id = new String[0];
        student_name = new String[0];
        student_num = new String[0];;
        section = new String[0];
        instructor_name = new String[0];
        borrowed_datetime = new String[0];
        returned_datetime = new String[0];
        returned_to = new String[0];
        status = new String[0];
        remarks = new String[0];
    }

    public void setDetailList(){
        detailList.add("Request ID: " + request_id[x]);
        detailList.add("Student Name: " + student_name[x]);
        detailList.add("Student No.: " + student_num[x]);
        detailList.add("Section: " + section[x]);
        detailList.add("Instructor Name: " + instructor_name[x]);
        detailList.add("Date Borrowed: " + borrowed_datetime[x]);
        detailList.add("Date Returned: " + returned_datetime[x]);
        detailList.add("Remarks: " + remarks[x]);
    }

}
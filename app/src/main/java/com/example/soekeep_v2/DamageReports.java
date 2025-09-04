package com.example.soekeep_v2;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.os.Bundle;
import android.util.Log;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class DamageReports extends AppCompatActivity {

    SwipeRefreshLayout logsDamageRefresh;
    HorizontalBarChart chartDamageReport;
    BarDataSet chartData;

    String[] eqp_quantity = {};
    String[] eqp_condition = {};

    ArrayList reportDamageData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_damage_reports);

        chartDamageReport = findViewById(R.id.chartDamageReport);
        logsDamageRefresh = findViewById(R.id.logsDamageRefresh);

        getReports();
        setReportData();

        logsDamageRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                reportDamageData.clear();
                getReports();
                setReportData();

                logsDamageRefresh.setRefreshing(false);
            }
        });

    }

    public void getReports(){
        try {

            //create a java class that inherits / super class is asynctask
            //then call the created class here and get the result
            Object result = new FetchDamageReports().execute ().get ();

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

                String quantity = jo.getString ("Quantity");
                String condition = jo.getString ("equipment_condition");

                //push data in their respective array variable
                eqp_quantity = ArrayHelper.push (eqp_quantity, quantity);
                eqp_condition = ArrayHelper.push (eqp_condition, condition);

            }

        } catch (Exception ex) {
            Log.d ("Conversion ERROR", ex.getMessage ());
        }

    }

    public void setReportData() {


        chartData = new BarDataSet(getEntries(),"Equipment");
        chartData.setColor(getApplicationContext().getResources().getColor(R.color.soekeep_buttons));

        //add data set to bar
        BarData reportData = new BarData(chartData);
        chartDamageReport.setData(reportData);
        chartDamageReport.getDescription().setEnabled(false);

        //get X Axis
        XAxis equipment = chartDamageReport.getXAxis();
        //set value formatter, add string equipment to x axis
        equipment.setValueFormatter(new IndexAxisValueFormatter(eqp_condition));
        //position x axis to the bottom of the chart
        equipment.setPosition(XAxis.XAxisPosition.TOP);
        //set granularity (detailedness) to x axis
        equipment.setGranularity(1);
        equipment.setGranularityEnabled(true);

        reportData.setBarWidth(0.3f);

        //make chart draggable
        chartDamageReport.setDragEnabled(true);
        //set max visible range
        chartDamageReport.setVisibleXRangeMaximum(3);
        chartDamageReport.setFitBars(true);


        chartDamageReport.animate();
        chartDamageReport.invalidate();

        eqp_quantity = new String[]{};
        eqp_condition = new String[]{};

    }

    private ArrayList<BarEntry> getEntries(){
        reportDamageData = new ArrayList<>();

        for(int i = 0; i < eqp_quantity.length; i++){
            float x = i;
            reportDamageData.add(new BarEntry(x, Float.parseFloat(eqp_quantity[i])));

        }

        return reportDamageData;

    }

}
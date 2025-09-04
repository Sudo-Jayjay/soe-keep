package com.example.soekeep_v2;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;

public class BorrowReports extends AppCompatActivity {

    SwipeRefreshLayout logsBorrowRefresh;
    HorizontalBarChart chartBorrowReport;
    BarDataSet chartBorrowData;
    TextView startDatePicker, endDatePicker;
    DatePickerDialog.OnDateSetListener startPicker, endPicker;

    Button viewBorrowed;

    String passedDateRange;
    String setEndDate, setStartDate;

    String[] eqp_code = new String[]{};
    String[] eqp_quantity = new String[]{};

    ArrayList reportBorrowData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_borrow_reports);
        chartBorrowReport = findViewById(R.id.chartBorrowReport);
        logsBorrowRefresh = findViewById(R.id.logsBorrowRefresh);
        startDatePicker = findViewById(R.id.startDate);
        endDatePicker = findViewById(R.id.endDate);
        viewBorrowed = findViewById(R.id.viewBorrowed);

        startDatePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Calendar cal1 = Calendar.getInstance();
                int startYear = cal1.get(Calendar.YEAR);
                int startMonth = cal1.get(Calendar.MONTH);
                int startDay = cal1.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog dialogStart = new DatePickerDialog(BorrowReports.this,

                        startPicker, startYear, startMonth, startDay);

                dialogStart.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialogStart.show();
            }
        });

        startPicker = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int yearS, int monthS, int dayS) {
                monthS= monthS + 1;
                setStartDate = yearS + "-" + monthS + "-" + dayS;
                startDatePicker.setText(setStartDate);
                passedDateRange = setStartDate;
            }
        };

        endDatePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Calendar cal2 = Calendar.getInstance();
                int endYear = cal2.get(Calendar.YEAR);
                int endMonth = cal2.get(Calendar.MONTH);
                int endDay = cal2.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog dialogEnd = new DatePickerDialog(BorrowReports.this,

                        endPicker, endYear, endMonth, endDay);

                dialogEnd.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialogEnd.show();
            }
        });

        endPicker = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int yearE, int monthE, int dayE) {
                monthE = monthE + 1;
                setEndDate = yearE + "-" + monthE + "-" + dayE;
                endDatePicker.setText(setEndDate);
                passedDateRange = passedDateRange + "&end=" + setEndDate;
            }
        };

       // passedDateRange = setStartDate + "&end=" + setEndDate;

        viewBorrowed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getReports();
                setReportData();
//                Toast.makeText(BorrowReports.this, passedDateRange, Toast.LENGTH_SHORT).show();

            }
        });

        logsBorrowRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                reportBorrowData.clear();
                getReports();
                setReportData();

                logsBorrowRefresh.setRefreshing(false);
            }
        });

    }

    public void getReports(){
        try {

            //create a java class that inherits / super class is asynctask
            //then call the created class here and get the result
            Object result = new FetchBorrowReports(passedDateRange).execute ().get ();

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

                String equipment_code = jo.getString ("equipment_code");
                String Item_Quantity = jo.getString ("Item_Quantity");

                //push data in their respective array variable
                eqp_code = ArrayHelper.push (eqp_code, equipment_code);
                eqp_quantity = ArrayHelper.push (eqp_quantity, Item_Quantity);

            }

        } catch (Exception ex) {
            Log.d ("Conversion ERROR", ex.getMessage ());
        }
    }


    public void setReportData() {

        chartBorrowData = new BarDataSet(getEntries(),"Number of Items Borrowed");
        chartBorrowData.setColor(getApplicationContext().getResources().getColor(R.color.soekeep_buttons));

        //add data set to bar
        BarData reportData = new BarData(chartBorrowData);
        chartBorrowReport.setData(reportData);
        chartBorrowReport.getDescription().setEnabled(false);

        //get X Axis
        XAxis equipment = chartBorrowReport.getXAxis();
        //set value formatter, add string equipment to x axis
        equipment.setValueFormatter(new IndexAxisValueFormatter(eqp_code));
        //position x axis to the bottom of the chart
        equipment.setPosition(XAxis.XAxisPosition.TOP);
        //set granularity (detailedness) to x axis
        equipment.setGranularity(1);
        equipment.setGranularityEnabled(true);

        reportData.setBarWidth(0.3f);

        //make chart draggable
        chartBorrowReport.setDragEnabled(true);
        //set max visible range
        chartBorrowReport.setVisibleXRangeMaximum(3);
        chartBorrowReport.setFitBars(true);

        chartBorrowReport.getXAxis().setAxisMinimum(-0.5f);

        chartBorrowReport.animate();
        chartBorrowReport.invalidate();

        eqp_code = new String[]{};
        eqp_quantity = new String[]{};

    }

    private ArrayList<BarEntry> getEntries(){
        reportBorrowData = new ArrayList<>();

        for(int i = 0; i < eqp_quantity.length; i++){
            float x = i;
            reportBorrowData.add(new BarEntry(x, Float.parseFloat(eqp_quantity[i])));
        }

        return reportBorrowData;

    }

}
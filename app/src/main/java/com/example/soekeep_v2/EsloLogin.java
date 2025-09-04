package com.example.soekeep_v2;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class EsloLogin extends AppCompatActivity {

    WebView webEx;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_eslo_login);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(Constant.borrowerURL));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            // Use Google Chrome browser
            intent.setPackage("com.android.chrome");
            startActivity(intent);
        } catch (Exception ex) {
            // Use default browser
            intent.setPackage(null);
            startActivity(intent);
        }
    }

    private class MyBrowser extends WebViewClient {
        @SuppressWarnings("deprecation")
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url){
            view.loadUrl(url);
            return true;
        }

    }
}
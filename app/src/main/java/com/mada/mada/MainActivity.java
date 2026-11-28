package com.mada.mada;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        RelativeLayout root = new RelativeLayout(this);
        root.setBackgroundColor(Color.parseColor("#111111"));
        root.setPadding(48, 80, 48, 64);

        // اسم التطبيق في أعلى الشاشة بالمنتصف
        TextView appTitle = new TextView(this);
        appTitle.setId(View.generateViewId());
        appTitle.setText("Mada");
        appTitle.setTextColor(Color.WHITE);
        appTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 34f);
        appTitle.setTypeface(Typeface.DEFAULT_BOLD);
        appTitle.setGravity(Gravity.CENTER);

        RelativeLayout.LayoutParams titleParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        titleParams.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        titleParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        titleParams.setMargins(0, 48, 0, 0);
        appTitle.setLayoutParams(titleParams);

        // حاوية الأزرار في أسفل الشاشة بالمنتصف
        LinearLayout bottomButtonsBox = new LinearLayout(this);
        bottomButtonsBox.setId(View.generateViewId());
        bottomButtonsBox.setOrientation(LinearLayout.VERTICAL);
        bottomButtonsBox.setGravity(Gravity.CENTER);

        RelativeLayout.LayoutParams bottomParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        bottomParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottomParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        bottomButtonsBox.setLayoutParams(bottomParams);

        // زر إنشاء حساب جديد
        Button createAccountBtn = new Button(this);
        createAccountBtn.setText("انشاء حساب جديد");
        createAccountBtn.setTextColor(Color.parseColor("#111111"));
        createAccountBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        createAccountBtn.setTypeface(Typeface.DEFAULT_BOLD);
        createAccountBtn.setAllCaps(false);

        GradientDrawable primaryBg = new GradientDrawable();
        primaryBg.setColor(Color.WHITE);
        primaryBg.setCornerRadius(28f);
        createAccountBtn.setBackground(primaryBg);

        LinearLayout.LayoutParams createParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                135
        );
        createAccountBtn.setLayoutParams(createParams);

        // زر تسجيل دخول أسفل زر إنشاء الحساب
        Button loginBtn = new Button(this);
        loginBtn.setText("تسجيل دخول");
        loginBtn.setTextColor(Color.WHITE);
        loginBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        loginBtn.setTypeface(Typeface.DEFAULT_BOLD);
        loginBtn.setAllCaps(false);

        GradientDrawable secondaryBg = new GradientDrawable();
        secondaryBg.setColor(Color.parseColor("#222222"));
        secondaryBg.setStroke(2, Color.parseColor("#444444"));
        secondaryBg.setCornerRadius(28f);
        loginBtn.setBackground(secondaryBg);

        LinearLayout.LayoutParams loginParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                135
        );
        loginParams.setMargins(0, 24, 0, 0);
        loginBtn.setLayoutParams(loginParams);

        createAccountBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "صفحة انشاء حساب جديد", Toast.LENGTH_SHORT).show();
            }
        });

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "صفحة تسجيل دخول", Toast.LENGTH_SHORT).show();
            }
        });

        bottomButtonsBox.addView(createAccountBtn);
        bottomButtonsBox.addView(loginBtn);

        root.addView(appTitle);
        root.addView(bottomButtonsBox);

        setContentView(root);
    }
}

package com.mada.mada;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#111111"));
        root.setPadding(40, 40, 40, 40);

        TextView title = new TextView(this);
        title.setText("Mada");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30f);

        Button startBtn = new Button(this);
        startBtn.setText("ابدأ الخطوة الأولى");
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnParams.setMargins(0, 32, 0, 0);
        startBtn.setLayoutParams(btnParams);

        startBtn.setOnClickListener(v ->
                Toast.makeText(this, "الأساس شغال وجاهز للخطوة التالية", Toast.LENGTH_SHORT).show()
        );

        root.addView(title);
        root.addView(startBtn);
        setContentView(root);
    }
}

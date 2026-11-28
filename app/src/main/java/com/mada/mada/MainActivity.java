package com.mada.mada;
package com.mada.mada;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#111111"));

        TextView title = new TextView(this);
        title.setText("Mada");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28f);

        root.addView(title);
        setContentView(root);
    }
}

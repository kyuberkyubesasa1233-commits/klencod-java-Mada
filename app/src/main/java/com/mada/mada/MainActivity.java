<!-- ==================== FILE 1: res/layout/activity_main.xml ==================== -->
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#0E1318"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="24dp"
        android:gravity="center">

        <TextView
            android:id="@+id/tvAppTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Mada"
            android:textColor="#38BDF8"
            android:textSize="34sp"
            android:textStyle="bold"
            android:layout_marginBottom="24dp" />

        <LinearLayout
            android:id="@+id/layoutSignup"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:background="#161E26"
            android:padding="20dp"
            android:visibility="visible">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="إنشاء حساب جديد"
                android:textColor="#FFFFFF"
                android:textSize="20sp"
                android:textStyle="bold"
                android:layout_marginBottom="16dp" />

            <EditText
                android:id="@+id/etSignupName"
                android:layout_width="match_parent"
                android:layout_height="50dp"
                android:hint="الاسم الكامل"
                android:textColor="#FFFFFF"
                android:textColorHint="#7B8A9B"
                android:background="#0E1318"
                android:paddingHorizontal="14dp"
                android:inputType="textPersonName"
                android:layout_marginBottom="12dp" />

            <EditText
                android:id="@+id/etSignupEmail"
                android:layout_width="match_parent"
                android:layout_height="50dp"
                android:hint="البريد الإلكتروني (example@gmail.com)"
                android:textColor="#FFFFFF"
                android:textColorHint="#7B8A9B"
                android:background="#0E1318"
                android:paddingHorizontal="14dp"
                android:inputType="textEmailAddress"
                android:layout_marginBottom="12dp" />

            <EditText
                android:id="@+id/etSignupPassword"
                android:layout_width="match_parent"
                android:layout_height="50dp"
                android:hint="كلمة المرور (6 أحرف فأكثر)"
                android:textColor="#FFFFFF"
                android:textColorHint="#7B8A9B"
                android:background="#0E1318"
                android:paddingHorizontal="14dp"
                android:inputType="textPassword"
                android:layout_marginBottom="18dp" />

            <Button
                android:id="@+id/btnConfirmSignup"
                android:layout_width="match_parent"
                android:layout_height="52dp"
                android:text="تأكيد وإرسال رمز التحقق"
                android:textColor="#0E1318"
                android:textStyle="bold"
                android:backgroundTint="#38BDF8"
                android:layout_marginBottom="14dp" />

            <TextView
                android:id="@+id/tvGoToLogin"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="لديك حساب بالفعل؟ تسجيل الدخول"
                android:textColor="#38BDF8"
                android:gravity="center"
                android:padding="8dp" />
        </LinearLayout>

        <LinearLayout
            android:id="@+id/layoutLogin"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:background="#161E26"
            android:padding="20dp"
            android:visibility="gone">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="تسجيل الدخول"
                android:textColor="#FFFFFF"
                android:textSize="20sp"
                android:textStyle="bold"
                android:layout_marginBottom="16dp" />

            <EditText
                android:id="@+id/etLoginEmail"
                android:layout_width="match_parent"
                android:layout_height="50dp"
                android:hint="البريد الإلكتروني (Gmail)"
                android:textColor="#FFFFFF"
                android:textColorHint="#7B8A9B"
                android:background="#0E1318"
                android:paddingHorizontal="14dp"
                android:inputType="textEmailAddress"
                android:layout_marginBottom="12dp" />

            <EditText
                android:id="@+id/etLoginPassword"
                android:layout_width="match_parent"
                android:layout_height="50dp"
                android:hint="كلمة المرور"
                android:textColor="#FFFFFF"
                android:textColorHint="#7B8A9B"
                android:background="#0E1318"
                android:paddingHorizontal="14dp"
                android:inputType="textPassword"
                android:layout_marginBottom="18dp" />

            <Button
                android:id="@+id/btnLogin"
                android:layout_width="match_parent"
                android:layout_height="52dp"
                android:text="دخول"
                android:textColor="#0E1318"
                android:textStyle="bold"
                android:backgroundTint="#38BDF8"
                android:layout_marginBottom="14dp" />

            <TextView
                android:id="@+id/tvGoToSignup"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="ليس لديك حساب؟ إنشاء حساب جديد"
                android:textColor="#38BDF8"
                android:gravity="center"
                android:padding="8dp" />
        </LinearLayout>

        <LinearLayout
            android:id="@+id/layoutVerify"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:background="#161E26"
            android:padding="20dp"
            android:visibility="gone">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="تأكيد البريد الإلكتروني"
                android:textColor="#FFFFFF"
                android:textSize="20sp"
                android:textStyle="bold"
                android:layout_marginBottom="8dp" />

            <TextView
                android:id="@+id/tvTargetEmail"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:textColor="#38BDF8"
                android:textSize="14sp"
                android:layout_marginBottom="8dp" />

            <TextView
                android:id="@+id/tvVerifyStatus"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:textColor="#B8C4D0"
                android:textSize="13sp"
                android:layout_marginBottom="16dp" />

            <EditText
                android:id="@+id/etOtpCode"
                android:layout_width="match_parent"
                android:layout_height="52dp"
                android:hint="أدخل رمز التحقق (6 أرقام)"
                android:textColor="#FFFFFF"
                android:textColorHint="#7B8A9B"
                android:background="#0E1318"
                android:paddingHorizontal="14dp"
                android:inputType="number"
                android:maxLength="6"
                android:gravity="center"
                android:layout_marginBottom="16dp" />

            <Button
                android:id="@+id/btnVerifyCode"
                android:layout_width="match_parent"
                android:layout_height="52dp"
                android:text="تحقق والدخول إلى التطبيق"
                android:textColor="#0E1318"
                android:textStyle="bold"
                android:backgroundTint="#38BDF8"
                android:layout_marginBottom="10dp" />

            <Button
                android:id="@+id/btnResendCode"
                android:layout_width="match_parent"
                android:layout_height="48dp"
                android:text="إعادة إرسال"
                android:textColor="#FFFFFF"
                android:backgroundTint="#253240"
                android:layout_marginBottom="10dp" />

            <TextView
                android:id="@+id/tvBackFromVerify"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="العودة إلى إنشاء الحساب"
                android:textColor="#8FA1B3"
                android:gravity="center"
                android:padding="8dp" />
        </LinearLayout>

    </LinearLayout>
</ScrollView>

<!-- ==================== FILE 2: MainActivity.java ==================== -->
package com.mada.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String EMAILJS_SERVICE_ID = "service_20impc1";
    private static final String EMAILJS_TEMPLATE_ID = "template_bzdbr9f";
    private static final String EMAILJS_PUBLIC_KEY = "zpZIgFyubs-jJzPOd";
    private static final String EMAILJS_ENDPOINT = "https://api.emailjs.com/api/v1.0/email/send";

    private static final String PREFS_NAME = "MadaPrefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_SAVED_NAME = "saved_name";
    private static final String KEY_SAVED_EMAIL = "saved_email";
    private static final String KEY_SAVED_PASSWORD = "saved_password";
    private static final String KEY_EMAIL_VERIFIED = "email_verified";

    private static final long RESEND_COOLDOWN_MS = 60_000L;
    private static final long OTP_EXPIRY_MS = 10 * 60_000L;

    private LinearLayout layoutSignup;
    private LinearLayout layoutLogin;
    private LinearLayout layoutVerify;

    private EditText etSignupName;
    private EditText etSignupEmail;
    private EditText etSignupPassword;
    private Button btnConfirmSignup;
    private TextView tvGoToLogin;

    private EditText etLoginEmail;
    private EditText etLoginPassword;
    private Button btnLogin;
    private TextView tvGoToSignup;

    private TextView tvTargetEmail;
    private TextView tvVerifyStatus;
    private EditText etOtpCode;
    private Button btnVerifyCode;
    private Button btnResendCode;
    private TextView tvBackFromVerify;

    private String pendingName = "";
    private String pendingEmail = "";
    private String pendingPassword = "";
    private String generatedOtp = "";
    private long otpGeneratedAtMillis = 0L;
    private CountDownTimer resendTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (prefs.getBoolean(KEY_IS_LOGGED_IN, false) && prefs.getBoolean(KEY_EMAIL_VERIFIED, false)) {
            openAppHomeScreen();
            return;
        }

        setContentView(R.layout.activity_main);
        initViews();
        setupListeners();
    }

    private void initViews() {
        layoutSignup = findViewById(R.id.layoutSignup);
        layoutLogin = findViewById(R.id.layoutLogin);
        layoutVerify = findViewById(R.id.layoutVerify);

        etSignupName = findViewById(R.id.etSignupName);
        etSignupEmail = findViewById(R.id.etSignupEmail);
        etSignupPassword = findViewById(R.id.etSignupPassword);
        btnConfirmSignup = findViewById(R.id.btnConfirmSignup);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToSignup = findViewById(R.id.tvGoToSignup);

        tvTargetEmail = findViewById(R.id.tvTargetEmail);
        tvVerifyStatus = findViewById(R.id.tvVerifyStatus);
        etOtpCode = findViewById(R.id.etOtpCode);
        btnVerifyCode = findViewById(R.id.btnVerifyCode);
        btnResendCode = findViewById(R.id.btnResendCode);
        tvBackFromVerify = findViewById(R.id.tvBackFromVerify);

        showSignupScreen();
    }

    private void showSignupScreen() {
        layoutSignup.setVisibility(View.VISIBLE);
        layoutLogin.setVisibility(View.GONE);
        layoutVerify.setVisibility(View.GONE);
    }

    private void showLoginScreen() {
        layoutSignup.setVisibility(View.GONE);
        layoutLogin.setVisibility(View.VISIBLE);
        layoutVerify.setVisibility(View.GONE);
    }

    private void showVerifyScreen(String email) {
        layoutSignup.setVisibility(View.GONE);
        layoutLogin.setVisibility(View.GONE);
        layoutVerify.setVisibility(View.VISIBLE);
        etOtpCode.setText("");
        tvTargetEmail.setText(email);
        tvVerifyStatus.setText("تم إرسال رمز التحقق إلى بريدك في Gmail (" + email + "). افتح صندوق الوارد أو Spam وأدخل الرمز هنا.");
    }

    private void setupListeners() {
        tvGoToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoginScreen();
            }
        });

        tvGoToSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSignupScreen();
            }
        });

        tvBackFromVerify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopResendTimer();
                showSignupScreen();
            }
        });

        btnConfirmSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etSignupName.getText().toString().trim();
                String email = etSignupEmail.getText().toString().trim().toLowerCase(Locale.US);
                String password = etSignupPassword.getText().toString().trim();

                if (TextUtils.isEmpty(name)) {
                    etSignupName.setError("أدخل الاسم");
                    etSignupName.requestFocus();
                    return;
                }
                if (!isValidGmail(email)) {
                    etSignupEmail.setError("أدخل بريد Gmail صحيحاً ينتهي بـ @gmail.com");
                    etSignupEmail.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(password) || password.length() < 6) {
                    etSignupPassword.setError("كلمة المرور يجب أن تكون 6 أحرف على الأقل");
                    etSignupPassword.requestFocus();
                    return;
                }

                pendingName = name;
                pendingEmail = email;
                pendingPassword = password;

                showVerifyScreen(pendingEmail);
                generateAndSendOtp(pendingEmail);
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etLoginEmail.getText().toString().trim().toLowerCase(Locale.US);
                String password = etLoginPassword.getText().toString().trim();

                if (!isValidGmail(email)) {
                    etLoginEmail.setError("أدخل بريد Gmail صحيحاً");
                    etLoginEmail.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    etLoginPassword.setError("أدخل كلمة المرور");
                    etLoginPassword.requestFocus();
                    return;
                }

                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                String savedEmail = prefs.getString(KEY_SAVED_EMAIL, "");
                String savedPassword = prefs.getString(KEY_SAVED_PASSWORD, "");
                boolean verified = prefs.getBoolean(KEY_EMAIL_VERIFIED, false);

                if (!TextUtils.isEmpty(savedEmail) && email.equals(savedEmail) && password.equals(savedPassword)) {
                    if (verified) {
                        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply();
                        Toast.makeText(MainActivity.this, "تم تسجيل الدخول بنجاح", Toast.LENGTH_SHORT).show();
                        openAppHomeScreen();
                    } else {
                        pendingEmail = savedEmail;
                        showVerifyScreen(pendingEmail);
                        generateAndSendOtp(pendingEmail);
                    }
                } else {
                    Toast.makeText(MainActivity.this, "بيانات الدخول غير صحيحة أو الحساب غير موجود", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnResendCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(pendingEmail)) {
                    Toast.makeText(MainActivity.this, "البريد الإلكتروني غير متوفر", Toast.LENGTH_SHORT).show();
                    return;
                }
                generateAndSendOtp(pendingEmail);
            }
        });

        btnVerifyCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String enteredOtp = etOtpCode.getText().toString().trim();
                if (TextUtils.isEmpty(enteredOtp) || enteredOtp.length() != 6) {
                    etOtpCode.setError("أدخل الرمز المكون من 6 أرقام");
                    etOtpCode.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(generatedOtp)) {
                    etOtpCode.setError("اطلب إرسال رمز التحقق أولاً");
                    etOtpCode.requestFocus();
                    return;
                }
                if (System.currentTimeMillis() - otpGeneratedAtMillis > OTP_EXPIRY_MS) {
                    etOtpCode.setError("انتهت صلاحية الرمز، اضغط إعادة إرسال");
                    etOtpCode.requestFocus();
                    return;
                }

                if (enteredOtp.equals(generatedOtp)) {
                    stopResendTimer();

                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    if (!TextUtils.isEmpty(pendingName)) {
                        editor.putString(KEY_SAVED_NAME, pendingName);
                    }
                    if (!TextUtils.isEmpty(pendingPassword)) {
                        editor.putString(KEY_SAVED_PASSWORD, pendingPassword);
                    }
                    editor.putString(KEY_SAVED_EMAIL, pendingEmail)
                            .putBoolean(KEY_EMAIL_VERIFIED, true)
                            .putBoolean(KEY_IS_LOGGED_IN, true)
                            .apply();

                    Toast.makeText(MainActivity.this, "تم تأكيد الحساب بنجاح", Toast.LENGTH_SHORT).show();
                    openAppHomeScreen();
                } else {
                    etOtpCode.setError("رمز التحقق غير صحيح");
                    etOtpCode.requestFocus();
                }
            }
        });
    }

    private boolean isValidGmail(String email) {
        if (TextUtils.isEmpty(email)) return false;
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) return false;
        return email.endsWith("@gmail.com");
    }

    private void generateAndSendOtp(final String targetEmail) {
        int code = 100000 + new Random().nextInt(900000);
        generatedOtp = String.format(Locale.US, "%06d", code);
        otpGeneratedAtMillis = System.currentTimeMillis();

        btnResendCode.setEnabled(false);
        btnConfirmSignup.setEnabled(false);
        btnLogin.setEnabled(false);
        tvVerifyStatus.setText("جاري إرسال رمز التحقق إلى " + targetEmail + " في Gmail...");

        new Thread(new Runnable() {
            @Override
            public void run() {
                int responseCode = -1;
                String errorMessage = "";
                try {
                    URL url = new URL(EMAILJS_ENDPOINT);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    conn.setRequestProperty("Accept", "application/json");
                    conn.setDoOutput(true);
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(15000);

                    String jsonPayload = "{"
                            + "\"service_id\":\"" + escapeJson(EMAILJS_SERVICE_ID) + "\","
                            + "\"template_id\":\"" + escapeJson(EMAILJS_TEMPLATE_ID) + "\","
                            + "\"user_id\":\"" + escapeJson(EMAILJS_PUBLIC_KEY) + "\","
                            + "\"template_params\":{"
                            + "\"email\":\"" + escapeJson(targetEmail) + "\","
                            + "\"to_email\":\"" + escapeJson(targetEmail) + "\","
                            + "\"passcode\":\"" + escapeJson(generatedOtp) + "\","
                            + "\"otp_code\":\"" + escapeJson(generatedOtp) + "\""
                            + "}"
                            + "}";

                    OutputStream os = conn.getOutputStream();
                    os.write(jsonPayload.getBytes("UTF-8"));
                    os.flush();
                    os.close();

                    responseCode = conn.getResponseCode();
                    conn.disconnect();
                } catch (Exception e) {
                    errorMessage = e.getMessage();
                }

                final int finalCode = responseCode;
                final String finalErr = errorMessage;

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        btnConfirmSignup.setEnabled(true);
                        btnLogin.setEnabled(true);

                        if (finalCode >= 200 && finalCode < 300) {
                            startResendTimer();
                            tvVerifyStatus.setText("تم إرسال الرمز إلى " + targetEmail + " في Gmail. تفقد صندوق الوارد أو Spam.");
                            Toast.makeText(MainActivity.this, "تم إرسال الرمز إلى Gmail", Toast.LENGTH_LONG).show();
                        } else {
                            btnResendCode.setEnabled(true);
                            btnResendCode.setText("إعادة إرسال");
                            tvVerifyStatus.setText("تعذر إرسال الرمز (" + finalCode + "). تحقق من الإنترنت أو إعدادات EmailJS.");
                            Toast.makeText(MainActivity.this, "فشل الإرسال: " + (TextUtils.isEmpty(finalErr) ? String.valueOf(finalCode) : finalErr), Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        }).start();
    }

    private void startResendTimer() {
        stopResendTimer();
        btnResendCode.setEnabled(false);

        resendTimer = new CountDownTimer(RESEND_COOLDOWN_MS, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000L;
                btnResendCode.setText("إعادة إرسال (" + seconds + "ث)");
            }

            @Override
            public void onFinish() {
                btnResendCode.setEnabled(true);
                btnResendCode.setText("إعادة إرسال");
            }
        }.start();
    }

    private void stopResendTimer() {
        if (resendTimer != null) {
            resendTimer.cancel();
            resendTimer = null;
        }
    }

    private void openAppHomeScreen() {
        Intent intent = new Intent(MainActivity.this, ChatActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        stopResendTimer();
        super.onDestroy();
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

<!-- ==================== FILE 3: res/layout/activity_chat.xml ==================== -->
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#0E1318"
    android:padding="16dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:background="#161E26"
        android:padding="14dp"
        android:layout_marginBottom="12dp">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvWelcomeUser"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="مرحباً بك في Mada"
                android:textColor="#FFFFFF"
                android:textSize="18sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/tvUserEmailBadge"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textColor="#38BDF8"
                android:textSize="12sp" />
        </LinearLayout>

        <Button
            android:id="@+id/btnLogout"
            android:layout_width="wrap_content"
            android:layout_height="40dp"
            android:text="خروج"
            android:textColor="#FFFFFF"
            android:backgroundTint="#253240" />
    </LinearLayout>

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:background="#161E26"
        android:padding="14dp"
        android:layout_marginBottom="12dp">

        <TextView
            android:id="@+id/tvChatMessages"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="بدأت الجلسة في Mada. اكتب رسالتك بالأسفل."
            android:textColor="#D8E2EC"
            android:textSize="15sp" />
    </ScrollView>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical">

        <EditText
            android:id="@+id/etMessageInput"
            android:layout_width="0dp"
            android:layout_height="50dp"
            android:layout_weight="1"
            android:hint="اكتب رسالة..."
            android:textColor="#FFFFFF"
            android:textColorHint="#7B8A9B"
            android:background="#161E26"
            android:paddingHorizontal="14dp"
            android:inputType="text"
            android:layout_marginEnd="8dp" />

        <Button
            android:id="@+id/btnSendMessage"
            android:layout_width="wrap_content"
            android:layout_height="50dp"
            android:text="إرسال"
            android:textColor="#0E1318"
            android:textStyle="bold"
            android:backgroundTint="#38BDF8" />
    </LinearLayout>

</LinearLayout>

<!-- ==================== FILE 4: ChatActivity.java ==================== -->
package com.mada.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ChatActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "MadaPrefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_SAVED_NAME = "saved_name";
    private static final String KEY_SAVED_EMAIL = "saved_email";

    private TextView tvWelcomeUser;
    private TextView tvUserEmailBadge;
    private TextView tvChatMessages;
    private EditText etMessageInput;
    private Button btnSendMessage;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvUserEmailBadge = findViewById(R.id.tvUserEmailBadge);
        tvChatMessages = findViewById(R.id.tvChatMessages);
        etMessageInput = findViewById(R.id.etMessageInput);
        btnSendMessage = findViewById(R.id.btnSendMessage);
        btnLogout = findViewById(R.id.btnLogout);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String name = prefs.getString(KEY_SAVED_NAME, "مستخدم Mada");
        String email = prefs.getString(KEY_SAVED_EMAIL, "");

        tvWelcomeUser.setText("مرحباً " + name);
        tvUserEmailBadge.setText(email);

        btnSendMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String msg = etMessageInput.getText().toString().trim();
                if (TextUtils.isEmpty(msg)) {
                    Toast.makeText(ChatActivity.this, "اكتب رسالة أولاً", Toast.LENGTH_SHORT).show();
                    return;
                }
                String currentText = tvChatMessages.getText().toString();
                tvChatMessages.setText(currentText + "\n\nأنت: " + msg);
                etMessageInput.setText("");
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply();
                Intent intent = new Intent(ChatActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}

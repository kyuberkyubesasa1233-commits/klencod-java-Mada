package com.mada.mada;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Patterns;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    // ألوان الهوية البصرية المعتمدة لتطبيق Mada
    public static final int COLOR_BG = Color.parseColor("#0E1318");
    public static final int COLOR_SURFACE = Color.parseColor("#18212A");
    public static final int COLOR_INPUT_BG = Color.parseColor("#131B23");
    public static final int COLOR_BORDER = Color.parseColor("#2B3A4A");
    public static final int COLOR_ACCENT = Color.parseColor("#38BDF8");
    public static final int COLOR_TEXT_PRIMARY = Color.parseColor("#F1F5F9");
    public static final int COLOR_TEXT_SECONDARY = Color.parseColor("#94A3B8");
    public static final int COLOR_ON_ACCENT = Color.parseColor("#07131C");
    public static final int COLOR_ERROR = Color.parseColor("#F87171");
    public static final int COLOR_SUCCESS = Color.parseColor("#34D399");
    public static final int COLOR_BUBBLE_IN = Color.parseColor("#1B2632");

    // مفاتيح EmailJS الخاصة بحسابك
    private static final String EMAILJS_SERVICE_ID = "service_20impc1";
    private static final String EMAILJS_TEMPLATE_ID = "template_bzdbr9f";
    private static final String EMAILJS_PUBLIC_KEY = "zpZIgFyubs-jJzPOd";
    private static final String EMAILJS_ENDPOINT = "https://api.emailjs.com/api/v1.0/email/send";

    // إعدادات الجلسة والأمان
    private static final long RESEND_COOLDOWN_MS = 60_000L;
    private static final long OTP_EXPIRY_MS = 10 * 60_000L;

    private static final String PREFS_NAME = "mada_account_prefs";
    private static final String KEY_HAS_ACCOUNT = "has_account";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_FIRST_NAME = "first_name";
    private static final String KEY_LAST_NAME = "last_name";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_GENDER = "gender";
    private static final String KEY_AGE = "age";
    private static final String KEY_AVATAR_B64 = "avatar_b64";

    private static final int PICK_IMAGE_REQUEST = 1001;

    private SharedPreferences prefs;
    private FrameLayout screenContainer;
    private ImageView avatarImageView;
    private TextView avatarHintView;
    private Bitmap selectedCircularBitmap;
    private String selectedGender = "";

    // بيانات مؤقتة بانتظار التحقق من البريد الإلكتروني
    private String pendingFirstName = "";
    private String pendingLastName = "";
    private String pendingHandle = "";
    private String pendingEmail = "";
    private String pendingPassword = "";
    private String pendingGender = "";
    private int pendingAge = 0;
    private Bitmap pendingAvatar = null;
    private String generatedOtpCode = "";
    private long otpGeneratedAtMillis = 0L;
    private CountDownTimer resendTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        screenContainer = new FrameLayout(this);
        screenContainer.setBackgroundColor(COLOR_BG);
        screenContainer.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        setContentView(screenContainer);

        boolean hasAccount = prefs.getBoolean(KEY_HAS_ACCOUNT, false);
        boolean isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false);

        if (hasAccount && isLoggedIn) {
            showChatScreen();
        } else {
            showWelcomeScreen();
        }
    }

    // ==================== الصفحة الأولى ====================
    private void showWelcomeScreen() {
        stopResendTimer();
        screenContainer.removeAllViews();

        RelativeLayout root = new RelativeLayout(this);
        root.setBackgroundColor(COLOR_BG);
        root.setPadding(dp(20), dp(24), dp(20), dp(28));

        LinearLayout headerBox = new LinearLayout(this);
        headerBox.setOrientation(LinearLayout.VERTICAL);
        headerBox.setGravity(Gravity.CENTER);
        headerBox.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, dp(22), 2));
        headerBox.setPadding(dp(28), dp(18), dp(28), dp(18));

        RelativeLayout.LayoutParams headerParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        headerParams.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        headerParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        headerParams.setMargins(0, dp(64), 0, 0);
        headerBox.setLayoutParams(headerParams);

        TextView appTitle = new TextView(this);
        appTitle.setText("Mada");
        appTitle.setTextColor(COLOR_ACCENT);
        appTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 36f);
        appTitle.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        appTitle.setLetterSpacing(0.06f);
        appTitle.setGravity(Gravity.CENTER);

        TextView subTitle = new TextView(this);
        subTitle.setText("منصة مدى");
        subTitle.setTextColor(COLOR_TEXT_SECONDARY);
        subTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        subTitle.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        subParams.setMargins(0, dp(4), 0, 0);
        subTitle.setLayoutParams(subParams);

        headerBox.addView(appTitle);
        headerBox.addView(subTitle);

        LinearLayout bottomButtonsBox = new LinearLayout(this);
        bottomButtonsBox.setOrientation(LinearLayout.VERTICAL);
        bottomButtonsBox.setGravity(Gravity.CENTER);

        RelativeLayout.LayoutParams bottomParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        bottomParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottomParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        bottomParams.setMargins(0, 0, 0, dp(10));
        bottomButtonsBox.setLayoutParams(bottomParams);

        Button createAccountBtn = createActionButton("انشاء حساب جديد", true);
        LinearLayout.LayoutParams createParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
        );
        createAccountBtn.setLayoutParams(createParams);
        createAccountBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSignUpScreen();
            }
        });

        Button loginBtn = createActionButton("تسجيل دخول", false);
        LinearLayout.LayoutParams loginParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
        );
        loginParams.setMargins(0, dp(12), 0, 0);
        loginBtn.setLayoutParams(loginParams);
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoginScreen();
            }
        });

        bottomButtonsBox.addView(createAccountBtn);
        bottomButtonsBox.addView(loginBtn);

        root.addView(headerBox);
        root.addView(bottomButtonsBox);
        screenContainer.addView(root);
    }

    // ==================== صفحة إنشاء حساب جديد ====================
    private void showSignUpScreen() {
        stopResendTimer();
        screenContainer.removeAllViews();
        selectedGender = "";

        RelativeLayout root = new RelativeLayout(this);
        root.setBackgroundColor(COLOR_BG);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);

        RelativeLayout.LayoutParams scrollParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT
        );
        scrollParams.addRule(RelativeLayout.ABOVE, 9001);
        scrollView.setLayoutParams(scrollParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(20), dp(26), dp(20), dp(24));

        TextView pageTitle = new TextView(this);
        pageTitle.setText("انشاء حساب جديد");
        pageTitle.setTextColor(COLOR_TEXT_PRIMARY);
        pageTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        pageTitle.setTypeface(Typeface.DEFAULT_BOLD);
        pageTitle.setGravity(Gravity.CENTER);
        content.addView(pageTitle);

        TextView pageSubtitle = new TextView(this);
        pageSubtitle.setText("أدخل بياناتك بدقة لإعداد حسابك في Mada");
        pageSubtitle.setTextColor(COLOR_TEXT_SECONDARY);
        pageSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        pageSubtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subTitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        subTitleParams.setMargins(0, dp(4), 0, dp(20));
        pageSubtitle.setLayoutParams(subTitleParams);
        content.addView(pageSubtitle);

        FrameLayout avatarWrapper = new FrameLayout(this);
        LinearLayout.LayoutParams avatarWrapperParams = new LinearLayout.LayoutParams(
                dp(118),
                dp(118)
        );
        avatarWrapperParams.gravity = Gravity.CENTER_HORIZONTAL;
        avatarWrapper.setLayoutParams(avatarWrapperParams);
        avatarWrapper.setBackground(createCircleDrawable(
                COLOR_SURFACE,
                selectedCircularBitmap != null ? COLOR_ACCENT : COLOR_BORDER,
                3
        ));
        avatarWrapper.setPadding(dp(4), dp(4), dp(4), dp(4));

        avatarImageView = new ImageView(this);
        avatarImageView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        avatarImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (selectedCircularBitmap != null) {
            avatarImageView.setImageBitmap(selectedCircularBitmap);
        }

        avatarHintView = new TextView(this);
        avatarHintView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        avatarHintView.setGravity(Gravity.CENTER);
        avatarHintView.setText("اختيار\nصورة");
        avatarHintView.setTextColor(COLOR_ACCENT);
        avatarHintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        avatarHintView.setTypeface(Typeface.DEFAULT_BOLD);
        avatarHintView.setVisibility(selectedCircularBitmap == null ? View.VISIBLE : View.GONE);

        avatarWrapper.addView(avatarImageView);
        avatarWrapper.addView(avatarHintView);

        View.OnClickListener pickAvatarListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker();
            }
        };
        avatarWrapper.setOnClickListener(pickAvatarListener);
        content.addView(avatarWrapper);

        TextView photoActionText = new TextView(this);
        photoActionText.setText(selectedCircularBitmap == null ? "اضغط لاختيار صورة شخصية دائرية" : "تغيير الصورة الشخصية");
        photoActionText.setTextColor(COLOR_TEXT_SECONDARY);
        photoActionText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        photoActionText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams photoTextParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        photoTextParams.setMargins(0, dp(8), 0, dp(22));
        photoActionText.setLayoutParams(photoTextParams);
        photoActionText.setOnClickListener(pickAvatarListener);
        content.addView(photoActionText);

        LinearLayout formCard = new LinearLayout(this);
        formCard.setOrientation(LinearLayout.VERTICAL);
        formCard.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, dp(18), 1));
        formCard.setPadding(dp(16), dp(18), dp(16), dp(18));

        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout firstNameBox = createLabeledInputBlock("الاسم الأول", "مثال: سجاد", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, false);
        LinearLayout.LayoutParams firstParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        firstParams.setMarginEnd(dp(8));
        firstNameBox.setLayoutParams(firstParams);
        final EditText firstNameInput = (EditText) firstNameBox.getTag();

        LinearLayout lastNameBox = createLabeledInputBlock("الاسم الثاني", "اللقب أو الأب", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, false);
        LinearLayout.LayoutParams lastParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lastParams.setMarginStart(dp(8));
        lastNameBox.setLayoutParams(lastParams);
        final EditText lastNameInput = (EditText) lastNameBox.getTag();

        nameRow.addView(firstNameBox);
        nameRow.addView(lastNameBox);
        formCard.addView(nameRow);

        LinearLayout usernameBox = createLabeledInputBlock("اسم المستخدم (المعرّف)", "مثال: mada_user", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, false);
        addTopMargin(usernameBox, 14);
        final EditText usernameInput = (EditText) usernameBox.getTag();
        usernameInput.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(25),
                new InputFilter() {
                    @Override
                    public CharSequence filter(CharSequence source, int start, int end, android.text.Spanned dest, int dstart, int dend) {
                        StringBuilder filtered = new StringBuilder();
                        for (int i = start; i < end; i++) {
                            char c = source.charAt(i);
                            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_' || c == '@') {
                                filtered.append(Character.toLowerCase(c));
                            }
                        }
                        return filtered.toString();
                    }
                }
        });

        final TextView usernamePreview = new TextView(this);
        usernamePreview.setText("المعرّف سيظهر كـ: @...");
        usernamePreview.setTextColor(COLOR_TEXT_SECONDARY);
        usernamePreview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        previewParams.setMargins(dp(4), dp(5), 0, 0);
        usernamePreview.setLayoutParams(previewParams);

        usernameInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String clean = s.toString().replace("@", "").trim();
                if (clean.isEmpty()) {
                    usernamePreview.setText("المعرّف سيظهر كـ: @...");
                    usernamePreview.setTextColor(COLOR_TEXT_SECONDARY);
                } else if (clean.length() < 4) {
                    usernamePreview.setText("المعرّف: @" + clean + " (يفضل 4 أحرف أو أكثر)");
                    usernamePreview.setTextColor(COLOR_ERROR);
                } else {
                    usernamePreview.setText("المعرّف جاهز: @" + clean);
                    usernamePreview.setTextColor(COLOR_ACCENT);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        formCard.addView(usernameBox);
        formCard.addView(usernamePreview);

        LinearLayout emailBox = createLabeledInputBlock("البريد الإلكتروني (Gmail)", "name@gmail.com", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, false);
        addTopMargin(emailBox, 14);
        final EditText emailInput = (EditText) emailBox.getTag();
        formCard.addView(emailBox);

        LinearLayout passwordBox = createLabeledInputBlock("كلمة المرور", "6 أحرف أو أكثر", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, true);
        addTopMargin(passwordBox, 14);
        final EditText passwordInput = (EditText) passwordBox.getTag();
        formCard.addView(passwordBox);

        LinearLayout confirmPasswordBox = createLabeledInputBlock("تأكيد كلمة المرور", "أعد كتابة كلمة المرور", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, true);
        addTopMargin(confirmPasswordBox, 14);
        final EditText confirmPasswordInput = (EditText) confirmPasswordBox.getTag();
        formCard.addView(confirmPasswordBox);

        TextView genderLabel = new TextView(this);
        genderLabel.setText("الجنس");
        genderLabel.setTextColor(COLOR_TEXT_PRIMARY);
        genderLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        genderLabel.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams genderLabelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        genderLabelParams.setMargins(0, dp(16), 0, dp(8));
        genderLabel.setLayoutParams(genderLabelParams);
        formCard.addView(genderLabel);

        LinearLayout genderRow = new LinearLayout(this);
        genderRow.setOrientation(LinearLayout.HORIZONTAL);
        genderRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(46)
        ));

        final TextView maleOption = createSelectableChip("ذكر");
        LinearLayout.LayoutParams maleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        maleParams.setMarginEnd(dp(8));
        maleOption.setLayoutParams(maleParams);

        final TextView femaleOption = createSelectableChip("أنثى");
        LinearLayout.LayoutParams femaleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        femaleParams.setMarginStart(dp(8));
        femaleOption.setLayoutParams(femaleParams);

        maleOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedGender = "ذكر";
                styleChip(maleOption, true);
                styleChip(femaleOption, false);
            }
        });

        femaleOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedGender = "أنثى";
                styleChip(femaleOption, true);
                styleChip(maleOption, false);
            }
        });

        genderRow.addView(maleOption);
        genderRow.addView(femaleOption);
        formCard.addView(genderRow);

        LinearLayout ageBox = createLabeledInputBlock("العمر", "مثال: 21", InputType.TYPE_CLASS_NUMBER, false);
        addTopMargin(ageBox, 14);
        final EditText ageInput = (EditText) ageBox.getTag();
        ageInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
        formCard.addView(ageBox);

        content.addView(formCard);

        Button confirmBtn = createActionButton("تأكيد وإرسال رمز التحقق", true);
        LinearLayout.LayoutParams confirmParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(52)
        );
        confirmParams.setMargins(0, dp(22), 0, dp(10));
        confirmBtn.setLayoutParams(confirmParams);
        content.addView(confirmBtn);

        scrollView.addView(content);

        RelativeLayout bottomBar = new RelativeLayout(this);
        bottomBar.setId(9001);
        bottomBar.setBackgroundColor(COLOR_BG);
        bottomBar.setPadding(dp(20), dp(8), dp(20), dp(18));

        RelativeLayout.LayoutParams bottomBarParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        bottomBarParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottomBar.setLayoutParams(bottomBarParams);

        Button backBtn = createActionButton("رجوع", false);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        RelativeLayout.LayoutParams backParams = new RelativeLayout.LayoutParams(
                dp(116),
                dp(44)
        );
        backParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        backParams.addRule(RelativeLayout.CENTER_VERTICAL);
        backBtn.setLayoutParams(backParams);
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showWelcomeScreen();
            }
        });

        bottomBar.addView(backBtn);

        confirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String firstName = firstNameInput.getText().toString().trim();
                String lastName = lastNameInput.getText().toString().trim();
                String rawUsername = usernameInput.getText().toString().replace("@", "").trim();
                String email = emailInput.getText().toString().trim().toLowerCase(Locale.US);
                String password = passwordInput.getText().toString();
                String confirmPassword = confirmPasswordInput.getText().toString();
                String ageStr = ageInput.getText().toString().trim();

                if (firstName.isEmpty()) {
                    firstNameInput.setError("اكتب الاسم الأول");
                    firstNameInput.requestFocus();
                    return;
                }
                if (lastName.isEmpty()) {
                    lastNameInput.setError("اكتب الاسم الثاني");
                    lastNameInput.requestFocus();
                    return;
                }
                if (rawUsername.length() < 4) {
                    usernameInput.setError("اسم المستخدم يجب أن يكون 4 أحرف على الأقل");
                    usernameInput.requestFocus();
                    return;
                }
                if (!isValidGmail(email)) {
                    emailInput.setError("أدخل بريد Gmail صحيحاً ينتهي بـ @gmail.com");
                    emailInput.requestFocus();
                    return;
                }
                if (password.length() < 6) {
                    passwordInput.setError("كلمة المرور يجب أن تكون 6 أحرف أو أكثر");
                    passwordInput.requestFocus();
                    return;
                }
                if (!password.equals(confirmPassword)) {
                    confirmPasswordInput.setError("كلمتا المرور غير متطابقتين");
                    confirmPasswordInput.requestFocus();
                    return;
                }
                if (selectedGender.isEmpty()) {
                    Toast.makeText(MainActivity.this, "يرجى تحديد الجنس (ذكر أو أنثى)", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (ageStr.isEmpty()) {
                    ageInput.setError("أدخل العمر");
                    ageInput.requestFocus();
                    return;
                }

                int age;
                try {
                    age = Integer.parseInt(ageStr);
                } catch (NumberFormatException e) {
                    ageInput.setError("عمر غير صالح");
                    ageInput.requestFocus();
                    return;
                }

                if (age < 13 || age > 120) {
                    ageInput.setError("العمر يجب أن يكون بين 13 و 120");
                    ageInput.requestFocus();
                    return;
                }

                pendingFirstName = firstName;
                pendingLastName = lastName;
                pendingHandle = "@" + rawUsername.toLowerCase(Locale.US);
                pendingEmail = email;
                pendingPassword = password;
                pendingGender = selectedGender;
                pendingAge = age;
                pendingAvatar = selectedCircularBitmap;

                showEmailVerificationScreen(true);
            }
        });

        root.addView(bottomBar);
        root.addView(scrollView);
        screenContainer.addView(root);
    }

    // ==================== شاشة التحقق من البريد الإلكتروني عبر Gmail ====================
    private void showEmailVerificationScreen(boolean sendImmediately) {
        screenContainer.removeAllViews();

        RelativeLayout root = new RelativeLayout(this);
        root.setBackgroundColor(COLOR_BG);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);

        RelativeLayout.LayoutParams scrollParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT
        );
        scrollParams.addRule(RelativeLayout.ABOVE, 9003);
        scrollView.setLayoutParams(scrollParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(20), dp(32), dp(20), dp(24));

        TextView title = new TextView(this);
        title.setText("التحقق من البريد الإلكتروني");
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        content.addView(title);

        TextView emailBadge = new TextView(this);
        emailBadge.setText(pendingEmail);
        emailBadge.setTextColor(COLOR_ACCENT);
        emailBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        emailBadge.setTypeface(Typeface.DEFAULT_BOLD);
        emailBadge.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams emailBadgeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        emailBadgeParams.setMargins(0, dp(6), 0, dp(18));
        emailBadge.setLayoutParams(emailBadgeParams);
        content.addView(emailBadge);

        LinearLayout inboxCard = new LinearLayout(this);
        inboxCard.setOrientation(LinearLayout.VERTICAL);
        inboxCard.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_ACCENT, dp(18), 2));
        inboxCard.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView msgHeader = new TextView(this);
        msgHeader.setText("إرسال رمز التحقق إلى بريدك في Gmail");
        msgHeader.setTextColor(COLOR_ACCENT);
        msgHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        msgHeader.setTypeface(Typeface.DEFAULT_BOLD);
        inboxCard.addView(msgHeader);

        final TextView msgBody = new TextView(this);
        msgBody.setText("تم إرسال رمز التحقق إلى (" + pendingEmail + ") عبر Gmail. افتح تطبيق Gmail (صندوق الوارد أو Spam) وأدخل الرمز المكون من 6 أرقام بالأسفل.");
        msgBody.setTextColor(COLOR_TEXT_PRIMARY);
        msgBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bodyParams.setMargins(0, dp(8), 0, dp(12));
        msgBody.setLayoutParams(bodyParams);
        inboxCard.addView(msgBody);

        final Button resendCodeBtn = createActionButton("إعادة إرسال", false);
        resendCodeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        resendCodeBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(42)
        ));
        inboxCard.addView(resendCodeBtn);

        content.addView(inboxCard);

        LinearLayout verifyCard = new LinearLayout(this);
        verifyCard.setOrientation(LinearLayout.VERTICAL);
        verifyCard.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, dp(18), 1));
        verifyCard.setPadding(dp(16), dp(18), dp(16), dp(18));
        addTopMargin(verifyCard, 18);

        LinearLayout codeBox = createLabeledInputBlock(
                "رمز التحقق (6 أرقام)",
                "أدخل الرمز الذي وصلك في Gmail",
                InputType.TYPE_CLASS_NUMBER,
                false
        );
        final EditText codeInput = (EditText) codeBox.getTag();
        codeInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        verifyCard.addView(codeBox);

        final Button verifyBtn = createActionButton("تحقق", true);
        LinearLayout.LayoutParams verifyBtnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(52)
        );
        verifyBtnParams.setMargins(0, dp(18), 0, 0);
        verifyBtn.setLayoutParams(verifyBtnParams);
        verifyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String enteredCode = codeInput.getText().toString().trim();
                if (enteredCode.length() < 6) {
                    codeInput.setError("أدخل رمز التحقق المكون من 6 أرقام");
                    codeInput.requestFocus();
                    return;
                }
                if (TextUtils.isEmpty(generatedOtpCode)) {
                    codeInput.setError("اطلب إرسال رمز التحقق أولاً");
                    codeInput.requestFocus();
                    return;
                }
                if (System.currentTimeMillis() - otpGeneratedAtMillis > OTP_EXPIRY_MS) {
                    codeInput.setError("انتهت صلاحية الرمز، اضغط إعادة إرسال");
                    codeInput.requestFocus();
                    return;
                }
                if (!enteredCode.equals(generatedOtpCode)) {
                    codeInput.setError("رمز التحقق غير صحيح، راجع رسالة Gmail");
                    codeInput.requestFocus();
                    return;
                }

                stopResendTimer();
                saveAccountAndEnterChat(
                        pendingFirstName,
                        pendingLastName,
                        pendingHandle,
                        pendingEmail,
                        pendingPassword,
                        pendingGender,
                        pendingAge,
                        pendingAvatar
                );
            }
        });
        verifyCard.addView(verifyBtn);

        content.addView(verifyCard);

        scrollView.addView(content);

        RelativeLayout bottomBar = new RelativeLayout(this);
        bottomBar.setId(9003);
        bottomBar.setBackgroundColor(COLOR_BG);
        bottomBar.setPadding(dp(20), dp(8), dp(20), dp(18));

        RelativeLayout.LayoutParams bottomBarParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        bottomBarParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottomBar.setLayoutParams(bottomBarParams);

        Button backBtn = createActionButton("رجوع", false);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        RelativeLayout.LayoutParams backParams = new RelativeLayout.LayoutParams(
                dp(116),
                dp(44)
        );
        backParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        backParams.addRule(RelativeLayout.CENTER_VERTICAL);
        backBtn.setLayoutParams(backParams);
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSignUpScreen();
            }
        });

        bottomBar.addView(backBtn);

        root.addView(bottomBar);
        root.addView(scrollView);
        screenContainer.addView(root);

        resendCodeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendOtpToGmail(pendingEmail, msgBody, resendCodeBtn, verifyBtn);
            }
        });

        if (sendImmediately) {
            sendOtpToGmail(pendingEmail, msgBody, resendCodeBtn, verifyBtn);
        }
    }

    private boolean isValidGmail(String email) {
        if (TextUtils.isEmpty(email)) return false;
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return false;
        return email.endsWith("@gmail.com");
    }

    private String generateSixDigitCode() {
        Random random = new Random();
        int num = 100000 + random.nextInt(900000);
        return String.format(Locale.US, "%06d", num);
    }

    private void sendOtpToGmail(
            final String targetEmail,
            final TextView statusView,
            final Button resendBtn,
            final Button verifyBtn
    ) {
        generatedOtpCode = generateSixDigitCode();
        otpGeneratedAtMillis = System.currentTimeMillis();

        stopResendTimer();
        resendBtn.setEnabled(false);
        verifyBtn.setEnabled(false);
        statusView.setText("جاري إرسال رمز التحقق إلى " + targetEmail + " في Gmail...");

        new Thread(new Runnable() {
            @Override
            public void run() {
                int responseCode = -1;
                String serverResponseText = "";
                try {
                    URL url = new URL(EMAILJS_ENDPOINT);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    conn.setRequestProperty("Accept", "application/json");
                    conn.setRequestProperty("Origin", "https://dashboard.emailjs.com");
                    conn.setDoOutput(true);
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(15000);

                    String jsonPayload = "{"
                            + "\"service_id\":\"" + escapeJson(EMAILJS_SERVICE_ID) + "\","
                            + "\"template_id\":\"" + escapeJson(EMAILJS_TEMPLATE_ID) + "\","
                            + "\"user_id\":\"" + escapeJson(EMAILJS_PUBLIC_KEY) + "\","
                            + "\"publicKey\":\"" + escapeJson(EMAILJS_PUBLIC_KEY) + "\","
                            + "\"template_params\":{"
                            + "\"email\":\"" + escapeJson(targetEmail) + "\","
                            + "\"to_email\":\"" + escapeJson(targetEmail) + "\","
                            + "\"passcode\":\"" + escapeJson(generatedOtpCode) + "\","
                            + "\"otp_code\":\"" + escapeJson(generatedOtpCode) + "\""
                            + "}"
                            + "}";

                    OutputStream os = conn.getOutputStream();
                    os.write(jsonPayload.getBytes("UTF-8"));
                    os.flush();
                    os.close();

                    responseCode = conn.getResponseCode();
                    InputStream stream = (responseCode >= 200 && responseCode < 300)
                            ? conn.getInputStream()
                            : conn.getErrorStream();

                    if (stream != null) {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            sb.append(line);
                        }
                        reader.close();
                        serverResponseText = sb.toString();
                    }
                    conn.disconnect();
                } catch (Exception e) {
                    serverResponseText = e.getMessage();
                }

                final int finalCode = responseCode;
                final String finalResp = serverResponseText;

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        verifyBtn.setEnabled(true);

                        if (finalCode >= 200 && finalCode < 300) {
                            statusView.setText("تم إرسال رمز التحقق إلى " + targetEmail + " في Gmail. تفقد صندوق الوارد أو Spam وأدخل الرمز هنا.");
                            Toast.makeText(MainActivity.this, "تم إرسال الرمز إلى Gmail", Toast.LENGTH_LONG).show();
                            startResendTimer(resendBtn);
                        } else {
                            resendBtn.setEnabled(true);
                            resendBtn.setText("إعادة إرسال");
                            String detail = TextUtils.isEmpty(finalResp) ? "" : (" - " + finalResp);
                            statusView.setText("تعذر إرسال الرمز (" + finalCode + ")" + detail);
                            Toast.makeText(MainActivity.this, "فشل الإرسال (" + finalCode + ")" + detail, Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        }).start();
    }

    private void startResendTimer(final Button resendBtn) {
        stopResendTimer();
        resendBtn.setEnabled(false);

        resendTimer = new CountDownTimer(RESEND_COOLDOWN_MS, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000L;
                resendBtn.setText("إعادة إرسال (" + seconds + "ث)");
            }

            @Override
            public void onFinish() {
                resendBtn.setEnabled(true);
                resendBtn.setText("إعادة إرسال");
            }
        }.start();
    }

    private void stopResendTimer() {
        if (resendTimer != null) {
            resendTimer.cancel();
            resendTimer = null;
        }
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void saveAccountAndEnterChat(
            String firstName,
            String lastName,
            String handle,
            String email,
            String password,
            String gender,
            int age,
            Bitmap avatar
    ) {
        String avatarBase64 = "";
        if (avatar != null) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            avatar.compress(Bitmap.CompressFormat.PNG, 90, baos);
            avatarBase64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
        }

        prefs.edit()
                .putBoolean(KEY_HAS_ACCOUNT, true)
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_FIRST_NAME, firstName)
                .putString(KEY_LAST_NAME, lastName)
                .putString(KEY_USERNAME, handle)
                .putString(KEY_EMAIL, email)
                .putString(KEY_PASSWORD, password)
                .putString(KEY_GENDER, gender)
                .putInt(KEY_AGE, age)
                .putString(KEY_AVATAR_B64, avatarBase64)
                .apply();

        Toast.makeText(this, "تم التحقق من البريد وتفعيل حسابك في Mada", Toast.LENGTH_SHORT).show();
        showChatScreen();
    }

    // ==================== صفحة تسجيل الدخول ====================
    private void showLoginScreen() {
        stopResendTimer();
        screenContainer.removeAllViews();

        RelativeLayout root = new RelativeLayout(this);
        root.setBackgroundColor(COLOR_BG);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);

        RelativeLayout.LayoutParams scrollParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT
        );
        scrollParams.addRule(RelativeLayout.ABOVE, 9002);
        scrollView.setLayoutParams(scrollParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(20), dp(48), dp(20), dp(24));

        TextView brandBadge = new TextView(this);
        brandBadge.setText("Mada");
        brandBadge.setTextColor(COLOR_ACCENT);
        brandBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32f);
        brandBadge.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        brandBadge.setGravity(Gravity.CENTER);
        content.addView(brandBadge);

        TextView title = new TextView(this);
        title.setText("تسجيل دخول");
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        titleParams.setMargins(0, dp(8), 0, dp(4));
        title.setLayoutParams(titleParams);
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("أدخل بريدك الإلكتروني وكلمة المرور للوصول إلى حسابك");
        subtitle.setTextColor(COLOR_TEXT_SECONDARY);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subParams.setMargins(0, 0, 0, dp(24));
        subtitle.setLayoutParams(subParams);
        content.addView(subtitle);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, dp(18), 1));
        card.setPadding(dp(16), dp(20), dp(16), dp(20));

        LinearLayout emailBox = createLabeledInputBlock(
                "البريد الإلكتروني",
                "name@example.com",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                false
        );
        final EditText emailInput = (EditText) emailBox.getTag();
        card.addView(emailBox);

        LinearLayout passwordBox = createLabeledInputBlock(
                "كلمة المرور",
                "أدخل كلمة المرور",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                true
        );
        addTopMargin(passwordBox, 16);
        final EditText passwordInput = (EditText) passwordBox.getTag();
        card.addView(passwordBox);

        TextView forgotPasswordBtn = new TextView(this);
        forgotPasswordBtn.setText("هل نسيت كلمة المرور؟");
        forgotPasswordBtn.setTextColor(COLOR_ACCENT);
        forgotPasswordBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        forgotPasswordBtn.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams forgotParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        forgotParams.setMargins(dp(4), dp(14), 0, 0);
        forgotPasswordBtn.setLayoutParams(forgotParams);
        forgotPasswordBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showForgotPasswordDialog(emailInput.getText().toString().trim());
            }
        });
        card.addView(forgotPasswordBtn);

        content.addView(card);

        Button submitLoginBtn = createActionButton("تسجيل", true);
        LinearLayout.LayoutParams loginBtnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(52)
        );
        loginBtnParams.setMargins(0, dp(24), 0, dp(10));
        submitLoginBtn.setLayoutParams(loginBtnParams);
        submitLoginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String enteredEmail = emailInput.getText().toString().trim().toLowerCase(Locale.ROOT);
                String enteredPassword = passwordInput.getText().toString();

                if (enteredEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(enteredEmail).matches()) {
                    emailInput.setError("أدخل بريد إلكتروني صحيح");
                    emailInput.requestFocus();
                    return;
                }
                if (enteredPassword.isEmpty()) {
                    passwordInput.setError("أدخل كلمة المرور");
                    passwordInput.requestFocus();
                    return;
                }

                boolean hasAccount = prefs.getBoolean(KEY_HAS_ACCOUNT, false);
                String savedEmail = prefs.getString(KEY_EMAIL, "").toLowerCase(Locale.ROOT);
                String savedPassword = prefs.getString(KEY_PASSWORD, "");

                if (!hasAccount || savedEmail.isEmpty()) {
                    Toast.makeText(MainActivity.this, "لا يوجد حساب مسجل بعد، أنشئ حساباً جديداً أولاً", Toast.LENGTH_LONG).show();
                    return;
                }

                if (enteredEmail.equals(savedEmail) && enteredPassword.equals(savedPassword)) {
                    prefs.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply();
                    Toast.makeText(MainActivity.this, "تم تسجيل الدخول واسترجاع حسابك بنجاح", Toast.LENGTH_SHORT).show();
                    showChatScreen();
                } else {
                    passwordInput.setError("البريد الإلكتروني أو كلمة المرور غير صحيحة");
                    passwordInput.requestFocus();
                }
            }
        });
        content.addView(submitLoginBtn);

        scrollView.addView(content);

        RelativeLayout bottomBar = new RelativeLayout(this);
        bottomBar.setId(9002);
        bottomBar.setBackgroundColor(COLOR_BG);
        bottomBar.setPadding(dp(20), dp(8), dp(20), dp(18));

        RelativeLayout.LayoutParams bottomBarParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        bottomBarParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottomBar.setLayoutParams(bottomBarParams);

        Button backBtn = createActionButton("رجوع", false);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        RelativeLayout.LayoutParams backParams = new RelativeLayout.LayoutParams(
                dp(116),
                dp(44)
        );
        backParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        backParams.addRule(RelativeLayout.CENTER_VERTICAL);
        backBtn.setLayoutParams(backParams);
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showWelcomeScreen();
            }
        });

        bottomBar.addView(backBtn);

        root.addView(bottomBar);
        root.addView(scrollView);
        screenContainer.addView(root);
    }

    private void showForgotPasswordDialog(String prefilledEmail) {
        Context dialogContext = this;
        LinearLayout dialogBox = new LinearLayout(dialogContext);
        dialogBox.setOrientation(LinearLayout.VERTICAL);
        dialogBox.setPadding(dp(20), dp(14), dp(20), dp(6));

        final EditText emailField = new EditText(dialogContext);
        emailField.setHint("البريد الإلكتروني المسجل");
        emailField.setText(prefilledEmail);
        emailField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        emailField.setTextColor(COLOR_TEXT_PRIMARY);
        emailField.setHintTextColor(COLOR_TEXT_SECONDARY);
        emailField.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, dp(12), 2));
        emailField.setPadding(dp(12), dp(10), dp(12), dp(10));
        dialogBox.addView(emailField);

        final EditText newPassField = new EditText(dialogContext);
        newPassField.setHint("كلمة المرور الجديدة (6 أحرف أو أكثر)");
        newPassField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        newPassField.setTextColor(COLOR_TEXT_PRIMARY);
        newPassField.setHintTextColor(COLOR_TEXT_SECONDARY);
        newPassField.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, dp(12), 2));
        newPassField.setPadding(dp(12), dp(10), dp(12), dp(10));
        addTopMargin(newPassField, 12);
        dialogBox.addView(newPassField);

        new AlertDialog.Builder(dialogContext)
                .setTitle("استعادة كلمة المرور")
                .setView(dialogBox)
                .setPositiveButton("تحديث", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String mail = emailField.getText().toString().trim().toLowerCase(Locale.ROOT);
                        String newPass = newPassField.getText().toString();
                        String savedMail = prefs.getString(KEY_EMAIL, "").toLowerCase(Locale.ROOT);

                        if (!prefs.getBoolean(KEY_HAS_ACCOUNT, false) || !mail.equals(savedMail)) {
                            Toast.makeText(MainActivity.this, "البريد الإلكتروني غير مطابق للحساب المسجل", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (newPass.length() < 6) {
                            Toast.makeText(MainActivity.this, "كلمة المرور الجديدة يجب أن تكون 6 أحرف أو أكثر", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        prefs.edit().putString(KEY_PASSWORD, newPass).apply();
                        Toast.makeText(MainActivity.this, "تم تحديث كلمة المرور بنجاح، سجل دخولك الآن", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    // ==================== واجهة الدردشة الأساسية بعد الدخول ====================
    private void showChatScreen() {
        stopResendTimer();
        screenContainer.removeAllViews();

        String firstName = prefs.getString(KEY_FIRST_NAME, "");
        String lastName = prefs.getString(KEY_LAST_NAME, "");
        String handle = prefs.getString(KEY_USERNAME, "@mada_user");
        String avatarB64 = prefs.getString(KEY_AVATAR_B64, "");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, 0, 1));
        topBar.setPadding(dp(16), dp(14), dp(16), dp(14));

        ImageView userAvatar = new ImageView(this);
        userAvatar.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        userAvatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Bitmap savedAvatar = decodeBase64Bitmap(avatarB64);
        if (savedAvatar != null) {
            userAvatar.setImageBitmap(createCircularBitmap(savedAvatar));
        } else {
            userAvatar.setBackground(createCircleDrawable(COLOR_ACCENT, COLOR_BORDER, 1));
        }

        LinearLayout userInfo = new LinearLayout(this);
        userInfo.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        infoParams.setMarginStart(dp(12));
        infoParams.setMarginEnd(dp(8));
        userInfo.setLayoutParams(infoParams);

        TextView nameView = new TextView(this);
        nameView.setText((firstName + " " + lastName).trim());
        nameView.setTextColor(COLOR_TEXT_PRIMARY);
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        nameView.setTypeface(Typeface.DEFAULT_BOLD);

        TextView handleView = new TextView(this);
        handleView.setText(handle);
        handleView.setTextColor(COLOR_ACCENT);
        handleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);

        userInfo.addView(nameView);
        userInfo.addView(handleView);

        Button logoutBtn = createActionButton("تسجيل خروج", false);
        logoutBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        logoutBtn.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
        logoutBtn.setPadding(dp(12), 0, dp(12), 0);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply();
                Toast.makeText(MainActivity.this, "تم تسجيل الخروج، يمكنك العودة بحسابك عبر تسجيل الدخول", Toast.LENGTH_SHORT).show();
                showWelcomeScreen();
            }
        });

        topBar.addView(userAvatar);
        topBar.addView(userInfo);
        topBar.addView(logoutBtn);
        root.addView(topBar);

        ScrollView messagesScroll = new ScrollView(this);
        messagesScroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));
        messagesScroll.setPadding(dp(16), dp(16), dp(16), dp(16));

        final LinearLayout messagesList = new LinearLayout(this);
        messagesList.setOrientation(LinearLayout.VERTICAL);
        messagesScroll.addView(messagesList);

        messagesList.addView(createChatBubble(
                "مرحباً بك في واجهة دردشة Mada (" + handle + "). تم التحقق من بريدك الإلكتروني وحسابك جاهز الآن.",
                false
        ));

        root.addView(messagesScroll);

        LinearLayout composerBar = new LinearLayout(this);
        composerBar.setOrientation(LinearLayout.HORIZONTAL);
        composerBar.setGravity(Gravity.CENTER_VERTICAL);
        composerBar.setBackgroundColor(COLOR_SURFACE);
        composerBar.setPadding(dp(12), dp(10), dp(12), dp(14));

        final EditText messageInput = new EditText(this);
        LinearLayout.LayoutParams msgInputParams = new LinearLayout.LayoutParams(0, dp(46), 1f);
        msgInputParams.setMarginEnd(dp(8));
        messageInput.setLayoutParams(msgInputParams);
        messageInput.setHint("اكتب رسالة...");
        messageInput.setHintTextColor(COLOR_TEXT_SECONDARY);
        messageInput.setTextColor(COLOR_TEXT_PRIMARY);
        messageInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        messageInput.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, dp(14), 2));
        messageInput.setPadding(dp(12), dp(8), dp(12), dp(8));

        Button sendBtn = createActionButton("إرسال", true);
        sendBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        sendBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(76), dp(46)));
        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = messageInput.getText().toString().trim();
                if (text.isEmpty()) {
                    return;
                }
                messagesList.addView(createChatBubble(text, true));
                messageInput.setText("");
            }
        });

        composerBar.addView(messageInput);
        composerBar.addView(sendBtn);
        root.addView(composerBar);

        screenContainer.addView(root);
    }

    private TextView createChatBubble(String text, boolean isOutgoing) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        bubble.setPadding(dp(14), dp(10), dp(14), dp(10));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(10));

        if (isOutgoing) {
            params.gravity = Gravity.END;
            bubble.setTextColor(COLOR_ON_ACCENT);
            bubble.setBackground(createCardDrawable(COLOR_ACCENT, COLOR_ACCENT, dp(16), 0));
        } else {
            params.gravity = Gravity.START;
            bubble.setTextColor(COLOR_TEXT_PRIMARY);
            bubble.setBackground(createCardDrawable(COLOR_BUBBLE_IN, COLOR_BORDER, dp(16), 1));
        }

        bubble.setLayoutParams(params);
        return bubble;
    }

    // ==================== اختيار الصورة الدائرية ====================
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                InputStream inputStream = getContentResolver().openInputStream(uri);
                Bitmap rawBitmap = BitmapFactory.decodeStream(inputStream);
                if (inputStream != null) {
                    inputStream.close();
                }
                if (rawBitmap != null) {
                    selectedCircularBitmap = createCircularBitmap(rawBitmap);
                    if (avatarImageView != null) {
                        avatarImageView.setImageBitmap(selectedCircularBitmap);
                    }
                    if (avatarHintView != null) {
                        avatarHintView.setVisibility(View.GONE);
                    }
                    Toast.makeText(this, "تم ضبط الصورة بشكل دائري", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "تعذر قراءة الصورة المختارة", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private Bitmap createCircularBitmap(Bitmap source) {
        int size = Math.min(source.getWidth(), source.getHeight());
        int x = (source.getWidth() - size) / 2;
        int y = (source.getHeight() - size) / 2;
        Bitmap squared = Bitmap.createBitmap(source, x, y, size, size);

        int outputSize = dp(110);
        Bitmap scaled = Bitmap.createScaledBitmap(squared, outputSize, outputSize, true);

        Bitmap output = Bitmap.createBitmap(outputSize, outputSize, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        BitmapShader shader = new BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        paint.setShader(shader);

        float radius = outputSize / 2f;
        canvas.drawCircle(radius, radius, radius, paint);
        return output;
    }

    private Bitmap decodeBase64Bitmap(String base64Str) {
        if (base64Str == null || base64Str.isEmpty()) {
            return null;
        }
        try {
            byte[] decoded = Base64.decode(base64Str, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== أدوات التصميم المساعدة ====================
    private LinearLayout createLabeledInputBlock(String labelText, String hintText, int inputType, boolean isPassword) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        TextView label = new TextView(this);
        label.setText(labelText);
        label.setTextColor(COLOR_TEXT_PRIMARY);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        labelParams.setMargins(0, 0, 0, dp(6));
        label.setLayoutParams(labelParams);

        LinearLayout fieldContainer = new LinearLayout(this);
        fieldContainer.setOrientation(LinearLayout.HORIZONTAL);
        fieldContainer.setGravity(Gravity.CENTER_VERTICAL);
        fieldContainer.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, dp(14), 2));
        fieldContainer.setPadding(dp(12), dp(2), dp(10), dp(2));
        fieldContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(48)
        ));

        final EditText editText = new EditText(this);
        editText.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        editText.setBackgroundColor(Color.TRANSPARENT);
        editText.setTextColor(COLOR_TEXT_PRIMARY);
        editText.setHint(hintText);
        editText.setHintTextColor(COLOR_TEXT_SECONDARY);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        editText.setInputType(inputType);
        editText.setSingleLine(true);

        fieldContainer.addView(editText);

        if (isPassword) {
            final TextView toggleBtn = new TextView(this);
            toggleBtn.setText("إظهار");
            toggleBtn.setTextColor(COLOR_ACCENT);
            toggleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            toggleBtn.setTypeface(Typeface.DEFAULT_BOLD);
            toggleBtn.setPadding(dp(8), dp(6), dp(4), dp(6));
            toggleBtn.setOnClickListener(new View.OnClickListener() {
                private boolean visible = false;

                @Override
                public void onClick(View v) {
                    visible = !visible;
                    if (visible) {
                        editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        toggleBtn.setText("إخفاء");
                    } else {
                        editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        toggleBtn.setText("إظهار");
                    }
                    editText.setSelection(editText.getText().length());
                }
            });
            fieldContainer.addView(toggleBtn);
        }

        box.addView(label);
        box.addView(fieldContainer);
        box.setTag(editText);
        return box;
    }

    private TextView createSelectableChip(String text) {
        TextView chip = new TextView(this);
        chip.setText(text);
        chip.setGravity(Gravity.CENTER);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        styleChip(chip, false);
        return chip;
    }

    private void styleChip(TextView chip, boolean selected) {
        if (selected) {
            chip.setBackground(createCardDrawable(COLOR_ACCENT, COLOR_ACCENT, dp(14), 2));
            chip.setTextColor(COLOR_ON_ACCENT);
        } else {
            chip.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, dp(14), 2));
            chip.setTextColor(COLOR_TEXT_PRIMARY);
        }
    }

    private Button createActionButton(String text, boolean primary) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setAllCaps(false);
        btn.setGravity(Gravity.CENTER);
        if (primary) {
            btn.setTextColor(COLOR_ON_ACCENT);
            btn.setBackground(createCardDrawable(COLOR_ACCENT, COLOR_ACCENT, dp(16), 0));
        } else {
            btn.setTextColor(COLOR_TEXT_PRIMARY);
            btn.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, dp(16), 2));
        }
        return btn;
    }

    private GradientDrawable createCardDrawable(int fillColor, int strokeColor, int radiusPx, int strokeWidthPx) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fillColor);
        drawable.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) {
            drawable.setStroke(strokeWidthPx, strokeColor);
        }
        return drawable;
    }

    private GradientDrawable createCircleDrawable(int fillColor, int strokeColor, int strokeWidthPx) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(fillColor);
        if (strokeWidthPx > 0) {
            drawable.setStroke(strokeWidthPx, strokeColor);
        }
        return drawable;
    }

    private void addTopMargin(View view, int topDp) {
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) view.getLayoutParams();
        if (params == null) {
            params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
        params.setMargins(0, dp(topDp), 0, 0);
        view.setLayoutParams(params);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        ));
    }

    @Override
    protected void onDestroy() {
        stopResendTimer();
        super.onDestroy();
    }
}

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
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Random;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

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

    // ألوان مميزة للغرف وحقول الدردشة العالمية
    private static final int COLOR_ROOM_LOCAL_BG = Color.parseColor("#132636");
    private static final int COLOR_ROOM_LOCAL_BORDER = Color.parseColor("#2DD4BF");
    private static final int COLOR_ROOM_IRAQ_BG = Color.parseColor("#1A233A");
    private static final int COLOR_ROOM_IRAQ_BORDER = Color.parseColor("#38BDF8");
    private static final int COLOR_ROOM_BAGHDAD_BG = Color.parseColor("#261C38");
    private static final int COLOR_ROOM_BAGHDAD_BORDER = Color.parseColor("#A78BFA");

    // إعدادات إرسال البريد المباشر عبر Gmail SMTP
    private static final String SMTP_SENDER_EMAIL = "r5tr123300@gmail.com";
    private static final String SMTP_APP_PASSWORD = "txcuvxlisuvbxnps";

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

    // تبويبات الشريط السفلي (0: الريلز، 1: المشتريات، 2: البروفايل في المنتصف، 3: الرومات، 4: الدردشة)
    private static final int TAB_REELS = 0;
    private static final int TAB_PURCHASES = 1;
    private static final int TAB_PROFILE = 2;
    private static final int TAB_ROOMS = 3;
    private static final int TAB_CHATS = 4;

    private static final int PICK_IMAGE_REQUEST = 1001;

    private SharedPreferences prefs;
    private FrameLayout screenContainer;
    private ImageView avatarImageView;
    private TextView avatarHintView;
    private Bitmap selectedCircularBitmap;
    private Bitmap cachedProfileAvatar;
    private String selectedGender = "";

    private int activeMainTab = TAB_CHATS;
    private FrameLayout mainTabContentContainer;
    private LinearLayout bottomNavBar;

    // الغرفة المفتوحة حالياً داخل الدردشة العالمية (null = قائمة الغرف الرئيسية)
    private String activeGlobalRoomTag = null;
    private final Map<String, Integer> roomOnlineCounts = new HashMap<String, Integer>();
    private final Map<String, StringBuilder> roomMessagesStore = new HashMap<String, StringBuilder>();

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

        // ضبط استجابة الكيبورد بحيث يدفع المحتوى وشريط الكتابة للأعلى ولا يخفيه
        getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                        | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        );

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        initGlobalRoomsState();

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
            showMainAppShell(TAB_CHATS);
        } else {
            showWelcomeScreen();
        }
    }

    private void initGlobalRoomsState() {
        roomOnlineCounts.put("#دردشه محليه", 148);
        roomOnlineCounts.put("#العراق", 412);
        roomOnlineCounts.put("#بغداد", 265);

        if (!roomMessagesStore.containsKey("#دردشه محليه")) {
            roomMessagesStore.put("#دردشه محليه", new StringBuilder(
                    "نور العراق|05:40 م|أهلاً بالجميع في الدردشة المحلية، شاركونا أخباركم وسوالفكم.\n"
                            + "ليث المياحي|05:44 م|مساء الخير شباب، الأجواء اليوم حلوة والكل متواجد."
            ));
        }
        if (!roomMessagesStore.containsKey("#العراق")) {
            roomMessagesStore.put("#العراق", new StringBuilder(
                    "حيدر البصري|05:31 م|حياكم الله في غرفة #العراق العالمية، من أي محافظة متواجدين اليوم؟\n"
                            + "مروة الكاظمية|05:37 م|من بغداد، منورين جميعاً."
            ));
        }
        if (!roomMessagesStore.containsKey("#بغداد")) {
            roomMessagesStore.put("#بغداد", new StringBuilder(
                    "مصطفى الكرادة|05:48 م|هلا بأهل بغداد وكل من يمر من هنا، دردشة مفتوحة للجميع.\n"
                            + "سارة المنصور|05:51 م|مساء الورد، شلونكم أهل بغداد؟"
            ));
        }
    }

    // ==================== الصفحة الأولى ====================
    private void showWelcomeScreen() {
        stopResendTimer();
        screenContainer.removeAllViews();

        RelativeLayout root = new RelativeLayout(this);
        root.setBackgroundColor(COLOR_BG);
        root.setPadding(dp(20), dp(36), dp(20), dp(54));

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
        headerParams.setMargins(0, dp(56), 0, 0);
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
        bottomParams.setMargins(0, 0, 0, dp(8));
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
        content.setPadding(dp(20), dp(36), dp(20), dp(20));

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
        bottomBar.setPadding(dp(20), dp(8), dp(20), dp(52));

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

    // ==================== شاشة التحقق من البريد الإلكتروني عبر Gmail SMTP ====================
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
        content.setPadding(dp(20), dp(42), dp(20), dp(20));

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
        msgBody.setText("سيتم إرسال رمز التحقق إلى (" + pendingEmail + ") في Gmail. افتح بريدك وأدخل الرمز المكون من 6 أرقام بالأسفل.");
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
                saveAccountAndEnterApp(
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
        bottomBar.setPadding(dp(20), dp(8), dp(20), dp(52));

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
                sendOtpViaGmailSmtp(pendingEmail, msgBody, resendCodeBtn, verifyBtn);
            }
        });

        if (sendImmediately) {
            sendOtpViaGmailSmtp(pendingEmail, msgBody, resendCodeBtn, verifyBtn);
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

    private void sendOtpViaGmailSmtp(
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
        statusView.setText("جاري إرسال رمز التحقق إلى " + targetEmail + " عبر Gmail...");

        new Thread(new Runnable() {
            @Override
            public void run() {
                String errorMessage = null;
                try {
                    Properties props = new Properties();
                    props.put("mail.smtp.host", "smtp.gmail.com");
                    props.put("mail.smtp.socketFactory.port", "465");
                    props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
                    props.put("mail.smtp.auth", "true");
                    props.put("mail.smtp.port", "465");

                    Session session = Session.getInstance(props, new Authenticator() {
                        @Override
                        protected PasswordAuthentication getPasswordAuthentication() {
                            return new PasswordAuthentication(SMTP_SENDER_EMAIL, SMTP_APP_PASSWORD);
                        }
                    });

                    MimeMessage message = new MimeMessage(session);
                    message.setFrom(new InternetAddress(SMTP_SENDER_EMAIL, "Mada", "UTF-8"));
                    message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(targetEmail));
                    message.setSubject("رمز التحقق الخاص بحسابك في Mada", "UTF-8");
                    message.setSentDate(new Date());
                    message.setText(
                            "مرحباً بك في منصة Mada\n\n"
                                    + "رمز التحقق الخاص بك هو: " + generatedOtpCode + "\n"
                                    + "صالح لمدة 10 دقائق.\n\n"
                                    + "إذا لم تطلب هذا الرمز فتجاهل الرسالة.",
                            "UTF-8"
                    );

                    Transport.send(message);
                } catch (Exception e) {
                    errorMessage = e.getMessage();
                }

                final String finalError = errorMessage;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        verifyBtn.setEnabled(true);

                        if (finalError == null) {
                            statusView.setText("تم إرسال رمز التحقق إلى " + targetEmail + " في Gmail. تفقد صندوق الوارد أو Spam وأدخل الرمز هنا.");
                            Toast.makeText(MainActivity.this, "تم إرسال الرمز إلى Gmail بنجاح", Toast.LENGTH_LONG).show();
                            startResendTimer(resendBtn);
                        } else {
                            resendBtn.setEnabled(true);
                            resendBtn.setText("إعادة إرسال");
                            statusView.setText("تعذر الإرسال: " + finalError);
                            Toast.makeText(MainActivity.this, "فشل الإرسال: " + finalError, Toast.LENGTH_LONG).show();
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

    private void saveAccountAndEnterApp(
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
            avatar.compress(Bitmap.CompressFormat.PNG, 85, baos);
            avatarBase64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
            cachedProfileAvatar = createCircularBitmap(avatar);
        } else {
            cachedProfileAvatar = null;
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
        showMainAppShell(TAB_CHATS);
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
        content.setPadding(dp(20), dp(54), dp(20), dp(20));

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
                    showMainAppShell(TAB_CHATS);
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
        bottomBar.setPadding(dp(20), dp(8), dp(20), dp(52));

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

    // ==================== الهيكل الرئيسي للتطبيق مع شريط التنقل السفلي ====================
    private void showMainAppShell(int initialTab) {
        stopResendTimer();
        screenContainer.removeAllViews();

        if (cachedProfileAvatar == null) {
            Bitmap savedRaw = decodeBase64Bitmap(prefs.getString(KEY_AVATAR_B64, ""));
            if (savedRaw != null) {
                cachedProfileAvatar = createCircularBitmap(savedRaw);
            }
        }

        LinearLayout shellRoot = new LinearLayout(this);
        shellRoot.setOrientation(LinearLayout.VERTICAL);
        shellRoot.setBackgroundColor(COLOR_BG);
        shellRoot.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        mainTabContentContainer = new FrameLayout(this);
        mainTabContentContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));
        mainTabContentContainer.setBackgroundColor(COLOR_BG);

        bottomNavBar = buildTelegramStyleBottomBar();
        LinearLayout.LayoutParams navParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bottomNavBar.setLayoutParams(navParams);

        shellRoot.addView(mainTabContentContainer);
        shellRoot.addView(bottomNavBar);
        screenContainer.addView(shellRoot);

        switchMainTab(initialTab);
    }

    private LinearLayout buildTelegramStyleBottomBar() {
        LinearLayout barWrapper = new LinearLayout(this);
        barWrapper.setOrientation(LinearLayout.VERTICAL);
        barWrapper.setBackgroundColor(COLOR_SURFACE);
        barWrapper.setPadding(dp(8), dp(6), dp(8), dp(46));

        View topDivider = new View(this);
        topDivider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        topDivider.setBackgroundColor(COLOR_BORDER);
        barWrapper.addView(topDivider);

        LinearLayout itemsRow = new LinearLayout(this);
        itemsRow.setOrientation(LinearLayout.HORIZONTAL);
        itemsRow.setGravity(Gravity.CENTER_VERTICAL);
        itemsRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(62)
        ));
        itemsRow.setPadding(0, dp(4), 0, 0);

        // ترتيب العناصر الخمسة:
        // 0: الريلز | 1: المشتريات | 2: البروفايل (في المنتصف ومميز) | 3: الرومات | 4: الدردشة
        itemsRow.addView(createBottomTabItem(TAB_REELS, "الريلز", "▶", false));
        itemsRow.addView(createBottomTabItem(TAB_PURCHASES, "المشتريات", "🛍", false));
        itemsRow.addView(createBottomTabItem(TAB_PROFILE, "البروفايل", "👤", true));
        itemsRow.addView(createBottomTabItem(TAB_ROOMS, "الرومات", "🎙", false));
        itemsRow.addView(createBottomTabItem(TAB_CHATS, "الدردشة", "💬", false));

        barWrapper.addView(itemsRow);
        return barWrapper;
    }

    private LinearLayout createBottomTabItem(final int tabIndex, String label, String symbol, final boolean isCenterProfile) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setTag(tabIndex);

        LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                isCenterProfile ? 1.25f : 1f
        );
        item.setLayoutParams(itemParams);

        TextView iconBadge = new TextView(this);
        iconBadge.setTag("icon");
        iconBadge.setGravity(Gravity.CENTER);
        iconBadge.setText(symbol);
        iconBadge.setTypeface(Typeface.DEFAULT_BOLD);

        if (isCenterProfile) {
            iconBadge.setLayoutParams(new LinearLayout.LayoutParams(dp(42), dp(34)));
            iconBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        } else {
            iconBadge.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(28)));
            iconBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        }

        TextView labelView = new TextView(this);
        labelView.setTag("label");
        labelView.setGravity(Gravity.CENTER);
        labelView.setText(label);
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, isCenterProfile ? 11f : 10.5f);
        labelView.setTypeface(Typeface.DEFAULT_BOLD);
        labelView.setSingleLine(true);

        LinearLayout.LayoutParams lblParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lblParams.setMargins(0, dp(2), 0, 0);
        labelView.setLayoutParams(lblParams);

        item.addView(iconBadge);
        item.addView(labelView);

        item.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchMainTab(tabIndex);
            }
        });

        return item;
    }

    private void refreshBottomBarSelection(int selectedTab) {
        if (bottomNavBar == null || bottomNavBar.getChildCount() < 2) return;
        LinearLayout itemsRow = (LinearLayout) bottomNavBar.getChildAt(1);
        for (int i = 0; i < itemsRow.getChildCount(); i++) {
            View child = itemsRow.getChildAt(i);
            if (!(child instanceof LinearLayout)) continue;
            LinearLayout tabItem = (LinearLayout) child;
            int tabId = (Integer) tabItem.getTag();
            boolean active = (tabId == selectedTab);
            boolean isCenterProfile = (tabId == TAB_PROFILE);

            TextView iconBadge = tabItem.findViewWithTag("icon");
            TextView labelView = tabItem.findViewWithTag("label");

            if (isCenterProfile) {
                if (active) {
                    iconBadge.setBackground(createCardDrawable(COLOR_ACCENT, COLOR_TEXT_PRIMARY, dp(12), 2));
                    iconBadge.setTextColor(COLOR_ON_ACCENT);
                    labelView.setTextColor(COLOR_ACCENT);
                } else {
                    iconBadge.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_ACCENT, dp(12), 2));
                    iconBadge.setTextColor(COLOR_ACCENT);
                    labelView.setTextColor(COLOR_TEXT_PRIMARY);
                }
            } else {
                if (active) {
                    iconBadge.setBackground(createCardDrawable(COLOR_BUBBLE_IN, COLOR_ACCENT, dp(10), 1));
                    iconBadge.setTextColor(COLOR_ACCENT);
                    labelView.setTextColor(COLOR_ACCENT);
                } else {
                    iconBadge.setBackgroundColor(Color.TRANSPARENT);
                    iconBadge.setTextColor(COLOR_TEXT_SECONDARY);
                    labelView.setTextColor(COLOR_TEXT_SECONDARY);
                }
            }
        }
    }

    private void switchMainTab(int tab) {
        activeMainTab = tab;
        refreshBottomBarSelection(tab);

        if (mainTabContentContainer == null) return;
        mainTabContentContainer.removeAllViews();

        switch (tab) {
            case TAB_REELS:
                mainTabContentContainer.addView(buildReelsTabView());
                break;
            case TAB_PURCHASES:
                mainTabContentContainer.addView(buildPurchasesEmptyTabView());
                break;
            case TAB_PROFILE:
                mainTabContentContainer.addView(buildProfileTabView());
                break;
            case TAB_ROOMS:
                mainTabContentContainer.addView(buildRoomsTabView());
                break;
            case TAB_CHATS:
            default:
                if (activeGlobalRoomTag != null) {
                    mainTabContentContainer.addView(buildGlobalRoomConversationView(activeGlobalRoomTag));
                } else {
                    mainTabContentContainer.addView(buildChatsRoomsHubView());
                }
                break;
        }
    }

    // ==================== تبويب الدردشة: حقول الغرف العالمية المميزة ====================
    private View buildChatsRoomsHubView() {
        String handle = prefs.getString(KEY_USERNAME, "@mada_user");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(COLOR_BG);
        scroll.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        root.setPadding(dp(16), dp(36), dp(16), dp(22));

        // رأس صفحة الدردشة
        LinearLayout topHeader = new LinearLayout(this);
        topHeader.setOrientation(LinearLayout.HORIZONTAL);
        topHeader.setGravity(Gravity.CENTER_VERTICAL);
        topHeader.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, dp(18), 1));
        topHeader.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = new TextView(this);
        titleView.setText("الدردشة العالمية");
        titleView.setTextColor(COLOR_TEXT_PRIMARY);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);

        TextView subtitleView = new TextView(this);
        subtitleView.setText("اختر حقلاً للدخول المباشر إلى المحادثة ومشاهدة المتصلين");
        subtitleView.setTextColor(COLOR_TEXT_SECONDARY);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        addTopMargin(subtitleView, 3);

        titleCol.addView(titleView);
        titleCol.addView(subtitleView);

        TextView userChip = new TextView(this);
        userChip.setText(handle);
        userChip.setTextColor(COLOR_ACCENT);
        userChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        userChip.setTypeface(Typeface.DEFAULT_BOLD);
        userChip.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_ACCENT, dp(12), 1));
        userChip.setPadding(dp(10), dp(6), dp(10), dp(6));

        topHeader.addView(titleCol);
        topHeader.addView(userChip);
        root.addView(topHeader);

        // عنوان قسم الحقول
        TextView sectionLabel = new TextView(this);
        sectionLabel.setText("غرف الدردشة المفتوحة");
        sectionLabel.setTextColor(COLOR_TEXT_SECONDARY);
        sectionLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sectionLabel.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams secParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        secParams.setMargins(dp(4), dp(18), 0, dp(10));
        sectionLabel.setLayoutParams(secParams);
        root.addView(sectionLabel);

        // الحقل الأول: #دردشه محليه
        root.addView(createFeaturedGlobalRoomCard(
                "#دردشه محليه",
                "مساحة تفاعلية سريعة للتواصل اليومي والأجواء المحلية",
                "مباشر",
                COLOR_ROOM_LOCAL_BG,
                COLOR_ROOM_LOCAL_BORDER,
                Color.parseColor("#2DD4BF")
        ));

        // الحقل الثاني: #العراق
        LinearLayout iraqCard = createFeaturedGlobalRoomCard(
                "#العراق",
                "تجمع أبناء المحافظات كافة في دردشة عامة نابضة بالحياة",
                "الأكثر نشاطاً",
                COLOR_ROOM_IRAQ_BG,
                COLOR_ROOM_IRAQ_BORDER,
                COLOR_ACCENT
        );
        addTopMargin(iraqCard, 12);
        root.addView(iraqCard);

        // الحقل الثالث: #بغداد
        LinearLayout baghdadCard = createFeaturedGlobalRoomCard(
                "#بغداد",
                "غرفة العاصمة للتعارف والنقاشات الحية لحظة بلحظة",
                "نشط الآن",
                COLOR_ROOM_BAGHDAD_BG,
                COLOR_ROOM_BAGHDAD_BORDER,
                Color.parseColor("#C4B5FD")
        );
        addTopMargin(baghdadCard, 12);
        root.addView(baghdadCard);

        scroll.addView(root);
        return scroll;
    }

    private LinearLayout createFeaturedGlobalRoomCard(
            final String hashtagTitle,
            String description,
            String tagBadgeText,
            int bgColor,
            int borderColor,
            int accentColor
    ) {
        int onlineCount = roomOnlineCounts.containsKey(hashtagTitle) ? roomOnlineCounts.get(hashtagTitle) : 100;

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createCardDrawable(bgColor, borderColor, dp(20), 2));
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        // الصف العلوي: الهاشتاغ + شارة الحالة
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView hashtagView = new TextView(this);
        hashtagView.setText(hashtagTitle);
        hashtagView.setTextColor(COLOR_TEXT_PRIMARY);
        hashtagView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        hashtagView.setTypeface(Typeface.DEFAULT_BOLD);
        hashtagView.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView statusPill = new TextView(this);
        statusPill.setText("● " + tagBadgeText);
        statusPill.setTextColor(accentColor);
        statusPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        statusPill.setTypeface(Typeface.DEFAULT_BOLD);
        statusPill.setBackground(createCardDrawable(COLOR_INPUT_BG, borderColor, dp(12), 1));
        statusPill.setPadding(dp(10), dp(4), dp(10), dp(4));

        topRow.addView(hashtagView);
        topRow.addView(statusPill);
        card.addView(topRow);

        // الوصف المختصر
        TextView descView = new TextView(this);
        descView.setText(description);
        descView.setTextColor(COLOR_TEXT_SECONDARY);
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        addTopMargin(descView, 7);
        card.addView(descView);

        // الصف السفلي: عدد الموجودين والمتصلين + زر الدخول للدردشة العالمية
        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER_VERTICAL);
        addTopMargin(bottomRow, 14);

        TextView onlineCounter = new TextView(this);
        onlineCounter.setText("👥 " + onlineCount + " موجود ومتصل");
        onlineCounter.setTextColor(COLOR_SUCCESS);
        onlineCounter.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        onlineCounter.setTypeface(Typeface.DEFAULT_BOLD);
        onlineCounter.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, dp(12), 1));
        onlineCounter.setPadding(dp(10), dp(6), dp(10), dp(6));

        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, dp(1), 1f));

        TextView enterBtn = new TextView(this);
        enterBtn.setText("دخول الدردشة ←");
        enterBtn.setTextColor(COLOR_ON_ACCENT);
        enterBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        enterBtn.setTypeface(Typeface.DEFAULT_BOLD);
        enterBtn.setBackground(createCardDrawable(accentColor, accentColor, dp(12), 0));
        enterBtn.setPadding(dp(12), dp(6), dp(12), dp(6));

        bottomRow.addView(onlineCounter);
        bottomRow.addView(spacer);
        bottomRow.addView(enterBtn);
        card.addView(bottomRow);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activeGlobalRoomTag = hashtagTitle;
                switchMainTab(TAB_CHATS);
            }
        });

        return card;
    }

    // ==================== شاشة المحادثة العالمية بأسلوب التليجرام ====================
    private View buildGlobalRoomConversationView(final String roomTag) {
        String firstName = prefs.getString(KEY_FIRST_NAME, "");
        String lastName = prefs.getString(KEY_LAST_NAME, "");
        final String currentSenderName = TextUtils.isEmpty((firstName + " " + lastName).trim())
                ? prefs.getString(KEY_USERNAME, "@mada_user")
                : (firstName + " " + lastName).trim();

        int onlineCount = roomOnlineCounts.containsKey(roomTag) ? roomOnlineCounts.get(roomTag) : 120;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // شريط علوي للغرفة بأسلوب التليجرام
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(COLOR_SURFACE);
        topBar.setPadding(dp(12), dp(34), dp(12), dp(12));

        TextView backToRoomsBtn = new TextView(this);
        backToRoomsBtn.setText("→ الغرف");
        backToRoomsBtn.setTextColor(COLOR_ACCENT);
        backToRoomsBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        backToRoomsBtn.setTypeface(Typeface.DEFAULT_BOLD);
        backToRoomsBtn.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, dp(12), 1));
        backToRoomsBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
        backToRoomsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activeGlobalRoomTag = null;
                switchMainTab(TAB_CHATS);
            }
        });

        LinearLayout roomMeta = new LinearLayout(this);
        roomMeta.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        metaParams.setMarginStart(dp(10));
        metaParams.setMarginEnd(dp(8));
        roomMeta.setLayoutParams(metaParams);

        TextView roomTitleView = new TextView(this);
        roomTitleView.setText(roomTag);
        roomTitleView.setTextColor(COLOR_TEXT_PRIMARY);
        roomTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        roomTitleView.setTypeface(Typeface.DEFAULT_BOLD);
        roomTitleView.setSingleLine(true);

        TextView roomOnlineView = new TextView(this);
        roomOnlineView.setText("● " + onlineCount + " متصل الآن في الدردشة العالمية");
        roomOnlineView.setTextColor(COLOR_SUCCESS);
        roomOnlineView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        roomOnlineView.setSingleLine(true);

        roomMeta.addView(roomTitleView);
        roomMeta.addView(roomOnlineView);

        topBar.addView(backToRoomsBtn);
        topBar.addView(roomMeta);
        root.addView(topBar);

        View headerDivider = new View(this);
        headerDivider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        headerDivider.setBackgroundColor(COLOR_BORDER);
        root.addView(headerDivider);

        // منطقة الرسائل القابلة للتمرير
        final ScrollView messagesScroll = new ScrollView(this);
        messagesScroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));
        messagesScroll.setPadding(dp(12), dp(12), dp(12), dp(12));
        messagesScroll.setFillViewport(true);

        final LinearLayout messagesList = new LinearLayout(this);
        messagesList.setOrientation(LinearLayout.VERTICAL);
        messagesScroll.addView(messagesList);

        // تحميل الرسائل السابقة للغرفة
        StringBuilder stored = roomMessagesStore.get(roomTag);
        if (stored != null && stored.length() > 0) {
            String[] lines = stored.toString().split("\n");
            for (String line : lines) {
                String[] parts = line.split("\\|", 3);
                if (parts.length == 3) {
                    boolean isMine = parts[0].equals(currentSenderName);
                    messagesList.addView(createTelegramStyleBubble(parts[0], parts[2], parts[1], isMine));
                }
            }
        }

        root.addView(messagesScroll);

        // شريط الكتابة السفلي بأسلوب التليجرام (مرئي وواضح عند فتح الكيبورد)
        LinearLayout composerBar = new LinearLayout(this);
        composerBar.setOrientation(LinearLayout.HORIZONTAL);
        composerBar.setGravity(Gravity.BOTTOM);
        composerBar.setBackgroundColor(COLOR_SURFACE);
        composerBar.setPadding(dp(10), dp(8), dp(10), dp(10));

        final EditText messageInput = new EditText(this);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inputParams.setMarginEnd(dp(8));
        messageInput.setLayoutParams(inputParams);
        messageInput.setMinHeight(dp(44));
        messageInput.setMaxLines(4);
        messageInput.setHint("رسالة...");
        messageInput.setHintTextColor(COLOR_TEXT_SECONDARY);
        messageInput.setTextColor(COLOR_TEXT_PRIMARY);
        messageInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        messageInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        messageInput.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, dp(18), 2));
        messageInput.setPadding(dp(14), dp(10), dp(14), dp(10));

        // عند التركيز على حقل الكتابة، نمرر الرسائل للأسفل لكي يظهر ما تكتبه بوضوح مع الكيبورد
        messageInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    messagesScroll.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            messagesScroll.fullScroll(View.FOCUS_DOWN);
                        }
                    }, 180);
                }
            }
        });

        Button sendBtn = createActionButton("إرسال", true);
        sendBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        sendBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(74), dp(44)));
        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = messageInput.getText().toString().trim();
                if (text.isEmpty()) return;

                String nowTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
                messagesList.addView(createTelegramStyleBubble(currentSenderName, text, nowTime, true));
                messageInput.setText("");

                StringBuilder sb = roomMessagesStore.get(roomTag);
                if (sb == null) {
                    sb = new StringBuilder();
                    roomMessagesStore.put(roomTag, sb);
                }
                if (sb.length() > 0) sb.append("\n");
                sb.append(currentSenderName).append("|").append(nowTime).append("|").append(text.replace("\n", " "));

                messagesScroll.post(new Runnable() {
                    @Override
                    public void run() {
                        messagesScroll.fullScroll(View.FOCUS_DOWN);
                    }
                });
            }
        });

        composerBar.addView(messageInput);
        composerBar.addView(sendBtn);
        root.addView(composerBar);

        messagesScroll.post(new Runnable() {
            @Override
            public void run() {
                messagesScroll.fullScroll(View.FOCUS_DOWN);
            }
        });

        return root;
    }

    private LinearLayout createTelegramStyleBubble(String senderName, String messageText, String timeText, boolean isOutgoing) {
        LinearLayout bubbleCard = new LinearLayout(this);
        bubbleCard.setOrientation(LinearLayout.VERTICAL);
        bubbleCard.setPadding(dp(12), dp(8), dp(12), dp(8));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(8));

        if (isOutgoing) {
            params.gravity = Gravity.END;
            bubbleCard.setBackground(createCardDrawable(Color.parseColor("#1D3B54"), COLOR_ACCENT, dp(16), 1));
        } else {
            params.gravity = Gravity.START;
            bubbleCard.setBackground(createCardDrawable(COLOR_BUBBLE_IN, COLOR_BORDER, dp(16), 1));
        }
        bubbleCard.setLayoutParams(params);

        if (!isOutgoing) {
            TextView senderView = new TextView(this);
            senderView.setText(senderName);
            senderView.setTextColor(COLOR_ACCENT);
            senderView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            senderView.setTypeface(Typeface.DEFAULT_BOLD);
            bubbleCard.addView(senderView);
        }

        TextView msgView = new TextView(this);
        msgView.setText(messageText);
        msgView.setTextColor(COLOR_TEXT_PRIMARY);
        msgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        LinearLayout.LayoutParams msgParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        msgParams.setMargins(0, isOutgoing ? 0 : dp(2), 0, dp(3));
        msgView.setLayoutParams(msgParams);
        bubbleCard.addView(msgView);

        TextView metaView = new TextView(this);
        metaView.setText(isOutgoing ? (timeText + " ✓✓") : timeText);
        metaView.setTextColor(isOutgoing ? COLOR_ACCENT : COLOR_TEXT_SECONDARY);
        metaView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        metaView.setGravity(Gravity.END);
        bubbleCard.addView(metaView);

        return bubbleCard;
    }

    // ==================== تبويب البروفايل (في المنتصف ومميز) ====================
    private View buildProfileTabView() {
        String firstName = prefs.getString(KEY_FIRST_NAME, "");
        String lastName = prefs.getString(KEY_LAST_NAME, "");
        String handle = prefs.getString(KEY_USERNAME, "@mada_user");
        String email = prefs.getString(KEY_EMAIL, "");
        String gender = prefs.getString(KEY_GENDER, "");
        int age = prefs.getInt(KEY_AGE, 0);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(COLOR_BG);
        scroll.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(18), dp(42), dp(18), dp(20));

        TextView headerTitle = new TextView(this);
        headerTitle.setText("الملف الشخصي");
        headerTitle.setTextColor(COLOR_TEXT_PRIMARY);
        headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        headerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        content.addView(headerTitle);

        FrameLayout avatarRing = new FrameLayout(this);
        LinearLayout.LayoutParams ringParams = new LinearLayout.LayoutParams(dp(112), dp(112));
        ringParams.setMargins(0, dp(18), 0, dp(10));
        avatarRing.setLayoutParams(ringParams);
        avatarRing.setBackground(createCircleDrawable(COLOR_SURFACE, COLOR_ACCENT, 3));
        avatarRing.setPadding(dp(4), dp(4), dp(4), dp(4));

        ImageView avatarView = new ImageView(this);
        avatarView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        avatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (cachedProfileAvatar != null) {
            avatarView.setImageBitmap(cachedProfileAvatar);
        }
        avatarRing.addView(avatarView);
        content.addView(avatarRing);

        TextView fullNameView = new TextView(this);
        fullNameView.setText((firstName + " " + lastName).trim());
        fullNameView.setTextColor(COLOR_TEXT_PRIMARY);
        fullNameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        fullNameView.setTypeface(Typeface.DEFAULT_BOLD);
        content.addView(fullNameView);

        TextView handleView = new TextView(this);
        handleView.setText(handle);
        handleView.setTextColor(COLOR_ACCENT);
        handleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        handleView.setTypeface(Typeface.DEFAULT_BOLD);
        content.addView(handleView);

        LinearLayout infoCard = new LinearLayout(this);
        infoCard.setOrientation(LinearLayout.VERTICAL);
        infoCard.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, dp(16), 1));
        infoCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        addTopMargin(infoCard, 20);

        infoCard.addView(createProfileInfoRow("البريد الإلكتروني", email));
        infoCard.addView(createProfileInfoRow("الجنس", gender.isEmpty() ? "-" : gender));
        infoCard.addView(createProfileInfoRow("العمر", age > 0 ? String.valueOf(age) : "-"));
        content.addView(infoCard);

        Button logoutBtn = createActionButton("تسجيل خروج", false);
        LinearLayout.LayoutParams logoutParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(48)
        );
        logoutParams.setMargins(0, dp(22), 0, 0);
        logoutBtn.setLayoutParams(logoutParams);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply();
                Toast.makeText(MainActivity.this, "تم تسجيل الخروج", Toast.LENGTH_SHORT).show();
                showWelcomeScreen();
            }
        });
        content.addView(logoutBtn);

        scroll.addView(content);
        return scroll;
    }

    private LinearLayout createProfileInfoRow(String title, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(8), 0, dp(8));

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(COLOR_TEXT_SECONDARY);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valView = new TextView(this);
        valView.setText(value);
        valView.setTextColor(COLOR_TEXT_PRIMARY);
        valView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        valView.setTypeface(Typeface.DEFAULT_BOLD);

        row.addView(titleView);
        row.addView(valView);
        return row;
    }

    // ==================== تبويب الرومات للاتصال الجماعي ====================
    private View buildRoomsTabView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        root.setPadding(dp(18), dp(42), dp(18), dp(18));

        TextView title = new TextView(this);
        title.setText("الرومات - الاتصال الجماعي");
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView desc = new TextView(this);
        desc.setText("مساحة مخصصة لغرف الاتصال الجماعي في Mada. سنضيف ميزات الرومات الصوتية والجماعية في الخطوة القادمة.");
        desc.setTextColor(COLOR_TEXT_SECONDARY);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        addTopMargin(desc, 8);
        root.addView(desc);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, dp(18), 1));
        card.setPadding(dp(20), dp(36), dp(20), dp(36));
        addTopMargin(card, 20);

        TextView badge = new TextView(this);
        badge.setText("🎙 غرف الاتصال الجماعي");
        badge.setTextColor(COLOR_ACCENT);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(badge);

        TextView sub = new TextView(this);
        sub.setText("جاهز لإضافة إنشاء الرومات والانضمام الجماعي");
        sub.setTextColor(COLOR_TEXT_SECONDARY);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        addTopMargin(sub, 8);
        card.addView(sub);

        root.addView(card);
        return root;
    }

    // ==================== تبويب المشتريات (فارغ حالياً كما طُلب) ====================
    private View buildPurchasesEmptyTabView() {
        FrameLayout emptyRoot = new FrameLayout(this);
        emptyRoot.setBackgroundColor(COLOR_BG);
        emptyRoot.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        return emptyRoot;
    }

    // ==================== تبويب الريلز ====================
    private View buildReelsTabView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        root.setPadding(dp(18), dp(42), dp(18), dp(18));

        TextView title = new TextView(this);
        title.setText("الريلز");
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView desc = new TextView(this);
        desc.setText("قسم المقاطع السريعة في Mada. جاهز لإضافة مشغل الفيديوهات والتفاعل في الخطوة القادمة.");
        desc.setTextColor(COLOR_TEXT_SECONDARY);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        addTopMargin(desc, 8);
        root.addView(desc);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, dp(18), 1));
        card.setPadding(dp(20), dp(36), dp(20), dp(36));
        addTopMargin(card, 20);

        TextView badge = new TextView(this);
        badge.setText("▶ ريلز Mada");
        badge.setTextColor(COLOR_ACCENT);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(badge);

        TextView sub = new TextView(this);
        sub.setText("مساحة الريلز جاهزة لتطوير ميزاتها");
        sub.setTextColor(COLOR_TEXT_SECONDARY);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        addTopMargin(sub, 8);
        card.addView(sub);

        root.addView(card);
        return root;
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

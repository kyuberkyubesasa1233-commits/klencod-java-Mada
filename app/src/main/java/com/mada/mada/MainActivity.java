package com.mada.mada;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.text.method.SingleLineTransformationMethod;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Patterns;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;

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
    public static final int COLOR_GLOW = Color.parseColor("#7DD3FC");
    public static final int COLOR_TEXT_PRIMARY = Color.parseColor("#F1F5F9");
    public static final int COLOR_TEXT_SECONDARY = Color.parseColor("#94A3B8");
    public static final int COLOR_ON_ACCENT = Color.parseColor("#07131C");
    public static final int COLOR_ERROR = Color.parseColor("#F87171");
    public static final int COLOR_SUCCESS = Color.parseColor("#34D399");
    public static final int COLOR_BUBBLE_IN = Color.parseColor("#1B2632");
    public static final int COLOR_BUBBLE_OUT = Color.parseColor("#1D3B54");

    // ألوان مميزة لحقول الغرف المفتوحة
    private static final int COLOR_ROOM_LOCAL_BG = Color.parseColor("#132636");
    private static final int COLOR_ROOM_LOCAL_BORDER = Color.parseColor("#2DD4BF");
    private static final int COLOR_ROOM_IRAQ_BG = Color.parseColor("#1A233A");
    private static final int COLOR_ROOM_IRAQ_BORDER = Color.parseColor("#38BDF8");
    private static final int COLOR_ROOM_BAGHDAD_BG = Color.parseColor("#261C38");
    private static final int COLOR_ROOM_BAGHDAD_BORDER = Color.parseColor("#A78BFA");

    // إعدادات إرسال البريد المباشر عبر Gmail SMTP
    private static final String SMTP_SENDER_EMAIL = "r5tr123300@gmail.com";
    private static final String SMTP_APP_PASSWORD = "txcuvxlisuvbxnps";

    // رابط قاعدة البيانات السحابية المشتركة بين كل الأجهزة (Firebase Realtime Database)
    private static final String FIREBASE_DB_URL = "https://mada-317f4-default-rtdb.firebaseio.com";

    // إعدادات الجلسة والأمان والوقت
    private static final long RESEND_COOLDOWN_MS = 60_000L;
    private static final long OTP_EXPIRY_MS = 10 * 60_000L;
    private static final long BACK_EXIT_WINDOW_MS = 2_000L;
    private static final long ONLINE_PRESENCE_TTL_MS = 35_000L;
    private static final long SYNC_INTERVAL_MS = 3_500L;

    // مفاتيح التخزين المحلي SharedPreferences
    private static final String PREFS_NAME = "mada_account_prefs";
    private static final String KEY_HAS_ACCOUNT = "has_account";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_FIRST_NAME = "first_name";
    private static final String KEY_LAST_NAME = "last_name";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_BIO = "bio";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_GENDER = "gender";
    private static final String KEY_AGE = "age";
    private static final String KEY_AVATAR_B64 = "avatar_b64";
    private static final String KEY_DEVICE_UID = "device_uid";
    private static final String KEY_LOCAL_MESSAGES_PREFIX = "room_msgs_v3_";
    private static final String KEY_DELETED_IDS_PREFIX = "room_deleted_ids_v1_";
    private static final String KEY_PINNED_MSG_PREFIX = "room_pinned_msg_v1_";

    // تبويبات الشريط السفلي
    private static final int TAB_REELS = 0;
    private static final int TAB_PURCHASES = 1;
    private static final int TAB_PROFILE = 2;
    private static final int TAB_ROOMS = 3;
    private static final int TAB_CHATS = 4;

    private static final int PICK_IMAGE_REQUEST = 1001;
    private static final int PICK_PROFILE_EDIT_IMAGE_REQUEST = 1002;

    // معرفات داخلية للعناصر
    private static final int ID_BOTTOM_BAR_SIGNUP = 9001;
    private static final int ID_BOTTOM_BAR_LOGIN = 9002;
    private static final int ID_BOTTOM_BAR_VERIFY = 9003;

    // السمايلات السريعة للتفاعل مع الرسائل بأسلوب تليجرام
    private static final String[] QUICK_REACTIONS = new String[]{"👍", "❤️", "😂", "🔥", "😮", "👏"};

    private SharedPreferences prefs;
    private FrameLayout screenContainer;
    private ImageView avatarImageView;
    private TextView avatarHintView;
    private Bitmap selectedCircularBitmap;
    private Bitmap cachedProfileAvatar;
    private String selectedGender = "";

    // مراجع تحديث الصورة الشخصية أثناء تعديل الملف الشخصي
    private ImageView editProfileAvatarView;
    private TextView editProfileAvatarFallback;
    private Bitmap pendingEditCircularBitmap;
    private boolean isEditingProfileScreen = false;

    private int activeMainTab = TAB_CHATS;
    private FrameLayout mainTabContentContainer;
    private LinearLayout bottomNavBar;

    // الغرفة المفتوحة حالياً (null = قائمة الغرف المفتوحة)
    private String activeGlobalRoomTag = null;
    private LinearLayout activeMessagesListView;
    private ScrollView activeMessagesScrollView;
    private TextView activeRoomOnlineCounterView;
    private LinearLayout activeReplyPreviewBar;
    private TextView activeReplyPreviewText;
    private ChatMessageItem replyingToMessage = null;
    private TextView activePinnedBannerView;
    private final Map<String, TextView> hubRoomCounterViews = new HashMap<String, TextView>();

    // هوامش أمان النظام الفعلية
    private int systemTopInsetPx = -1;
    private int systemBottomInsetPx = -1;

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

    // للرجوع عبر زر الإيماءات / زر الرجوع في الهاتف (ضغطتان للخروج النهائي)
    private long lastBackPressedMillis = 0L;

    // مؤقت مزامنة الرسائل والمتصلين الحقيقيين أونلاين
    private final Handler syncHandler = new Handler(Looper.getMainLooper());
    private final Runnable syncRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isFinishing() && !isDestroyed() && isLoggedInNow()) {
                pingPresenceAndFetchCloudData();
            }
            syncHandler.postDelayed(this, SYNC_INTERVAL_MS);
        }
    };

    private static class ChatMessageItem {
        final String id;
        final String senderName;
        final String senderHandle;
        final String senderAvatarB64;
        final String text;
        final String timeText;
        final long timestamp;
        final Map<String, Integer> reactions;
        final String replyToSender;
        final String replyToText;

        ChatMessageItem(
                String id,
                String senderName,
                String senderHandle,
                String senderAvatarB64,
                String text,
                String timeText,
                long timestamp,
                Map<String, Integer> reactions,
                String replyToSender,
                String replyToText
        ) {
            this.id = id;
            this.senderName = senderName;
            this.senderHandle = senderHandle;
            this.senderAvatarB64 = senderAvatarB64 != null ? senderAvatarB64 : "";
            this.text = text;
            this.timeText = timeText;
            this.timestamp = timestamp;
            this.reactions = reactions != null ? reactions : new HashMap<String, Integer>();
            this.replyToSender = replyToSender != null ? replyToSender : "";
            this.replyToText = replyToText != null ? replyToText : "";
        }
    }

    // ==================== دورة حياة النشاط ونظام الرجوع بأسلوب تليجرام ====================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                        | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        );

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        ensureDeviceUid();

        screenContainer = new FrameLayout(this);
        screenContainer.setBackgroundColor(COLOR_BG);
        screenContainer.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        installSystemInsetsListener();
        setContentView(screenContainer);

        if (isLoggedInNow()) {
            showMainAppShell(TAB_CHATS);
        } else {
            showWelcomeScreen();
        }
    }

    private void installSystemInsetsListener() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
            screenContainer.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        android.graphics.Insets sysBars = insets.getInsets(
                                WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                        );
                        systemTopInsetPx = sysBars.top;
                        systemBottomInsetPx = sysBars.bottom;
                    } else {
                        systemTopInsetPx = insets.getSystemWindowInsetTop();
                        systemBottomInsetPx = insets.getSystemWindowInsetBottom();
                    }
                    return insets;
                }
            });
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (isLoggedInNow()) {
            syncHandler.removeCallbacks(syncRunnable);
            syncHandler.post(syncRunnable);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isLoggedInNow()) {
            syncHandler.removeCallbacks(syncRunnable);
            syncHandler.post(syncRunnable);
        }
        if (mainTabContentContainer != null) {
            mainTabContentContainer.post(new Runnable() {
                @Override
                public void run() {
                    if (!isFinishing() && !isDestroyed()) {
                        attachTelegramComposerToActiveRoom();
                    }
                }
            });
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopResendTimer();
    }

    @Override
    protected void onStop() {
        super.onStop();
        syncHandler.removeCallbacks(syncRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopResendTimer();
        syncHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (event.getAction() == KeyEvent.ACTION_UP) {
                handleTelegramBackNavigation();
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    public void onBackPressed() {
        handleTelegramBackNavigation();
    }

    private void handleTelegramBackNavigation() {
        if (isLoggedInNow()) {
            if (activeMainTab == TAB_PROFILE && isEditingProfileScreen) {
                isEditingProfileScreen = false;
                switchMainTab(TAB_PROFILE);
                return;
            }
            if (activeMainTab == TAB_CHATS && activeGlobalRoomTag != null) {
                activeGlobalRoomTag = null;
                replyingToMessage = null;
                switchMainTab(TAB_CHATS);
                return;
            }
            if (activeMainTab != TAB_CHATS) {
                switchMainTab(TAB_CHATS);
                return;
            }
            long now = System.currentTimeMillis();
            if (now - lastBackPressedMillis <= BACK_EXIT_WINDOW_MS) {
                finish();
            } else {
                lastBackPressedMillis = now;
                Toast.makeText(this, "اضغط رجوع مرة أخرى للخروج من التطبيق", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        if (screenContainer != null && screenContainer.getChildCount() > 0) {
            showWelcomeScreen();
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastBackPressedMillis <= BACK_EXIT_WINDOW_MS) {
            finish();
        } else {
            lastBackPressedMillis = now;
            Toast.makeText(this, "اضغط رجوع مرة أخرى للخروج من التطبيق", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isLoggedInNow() {
        return prefs != null && prefs.getBoolean(KEY_HAS_ACCOUNT, false) && prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    private void ensureDeviceUid() {
        String uid = prefs.getString(KEY_DEVICE_UID, "");
        if (TextUtils.isEmpty(uid)) {
            uid = "dev_" + System.currentTimeMillis() + "_" + (1000 + new Random().nextInt(8999));
            prefs.edit().putString(KEY_DEVICE_UID, uid).apply();
        }
    }

    private String getCurrentDisplayName() {
        String firstName = prefs.getString(KEY_FIRST_NAME, "").trim();
        String lastName = prefs.getString(KEY_LAST_NAME, "").trim();
        String full = (firstName + " " + lastName).trim();
        if (!TextUtils.isEmpty(full)) return full;
        return prefs.getString(KEY_USERNAME, "@mada_user");
    }

    private String getRoomKey(String roomTag) {
        if ("#دردشه محليه".equals(roomTag)) return "local_chat";
        if ("#العراق".equals(roomTag)) return "iraq";
        if ("#بغداد".equals(roomTag)) return "baghdad";
        if (TextUtils.isEmpty(roomTag)) return "general_room";
        return roomTag.replaceAll("[^a-zA-Z0-9_]", "_");
    }

    private boolean isCloudConfigured() {
        return !TextUtils.isEmpty(FIREBASE_DB_URL) && FIREBASE_DB_URL.startsWith("https://");
    }

    // ==================== نظام التكيف التلقائي مع قياسات وأبعاد كل الشاشات ====================
    private float getResponsiveWidthScale() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        float widthDp = dm.widthPixels / Math.max(dm.density, 0.5f);
        if (widthDp <= 340f) return 0.88f;
        if (widthDp <= 380f) return 0.95f;
        if (widthDp >= 600f) return 1.15f;
        return 1.0f;
    }

    private int rdp(int baseDp) {
        return dp(Math.round(baseDp * getResponsiveWidthScale()));
    }

    private float rsp(float baseSp) {
        return baseSp * getResponsiveWidthScale();
    }

    private int getMaxBubbleWidthPx() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int screenW = dm.widthPixels;
        int calculated = (int) (screenW * 0.68f);
        int minW = dp(180);
        int maxW = dp(340);
        return Math.max(minW, Math.min(maxW, calculated));
    }

    private int getTopSafePaddingPx() {
        if (systemTopInsetPx >= 0) {
            return Math.max(dp(18), systemTopInsetPx + dp(8));
        }
        DisplayMetrics dm = getResources().getDisplayMetrics();
        float heightDp = dm.heightPixels / Math.max(dm.density, 0.5f);
        return dp(heightDp >= 780f ? 38 : 26);
    }

    private int getBottomSafePaddingPx() {
        if (systemBottomInsetPx >= 0) {
            return Math.max(dp(16), systemBottomInsetPx + dp(8));
        }
        DisplayMetrics dm = getResources().getDisplayMetrics();
        float heightDp = dm.heightPixels / Math.max(dm.density, 0.5f);
        return dp(heightDp >= 780f ? 36 : 24);
    }

    // ==================== الصفحة الأولى (شعار Mada بارز ومتوهج داخل البطاقة بوضوح تام) ====================
    private void showWelcomeScreen() {
        stopResendTimer();
        isEditingProfileScreen = false;
        screenContainer.removeAllViews();

        RelativeLayout root = new RelativeLayout(this);
        root.setBackgroundColor(COLOR_BG);
        root.setPadding(rdp(20), getTopSafePaddingPx(), rdp(20), getBottomSafePaddingPx());

        LinearLayout centerAnchor = new LinearLayout(this);
        centerAnchor.setOrientation(LinearLayout.VERTICAL);
        centerAnchor.setGravity(Gravity.CENTER);
        RelativeLayout.LayoutParams anchorParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        anchorParams.addRule(RelativeLayout.CENTER_IN_PARENT);
        anchorParams.setMargins(0, 0, 0, rdp(48));
        centerAnchor.setLayoutParams(anchorParams);

        LinearLayout headerBox = new LinearLayout(this);
        headerBox.setOrientation(LinearLayout.VERTICAL);
        headerBox.setGravity(Gravity.CENTER);
        headerBox.setBackground(createGlowCardDrawable(COLOR_SURFACE, COLOR_ACCENT, rdp(28), 2));
        headerBox.setPadding(rdp(44), rdp(28), rdp(44), rdp(28));
        headerBox.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView appTitle = new TextView(this);
        appTitle.setText("Mada");
        appTitle.setTextColor(COLOR_GLOW);
        appTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(42f));
        appTitle.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        appTitle.setLetterSpacing(0.06f);
        appTitle.setSingleLine(true);
        appTitle.setMaxLines(1);
        appTitle.setEllipsize(TextUtils.TruncateAt.END);
        appTitle.setGravity(Gravity.CENTER);
        appTitle.setShadowLayer(20f, 0f, 0f, COLOR_ACCENT);

        TextView subTitle = new TextView(this);
        subTitle.setText("منصة مدى");
        subTitle.setTextColor(COLOR_TEXT_PRIMARY);
        subTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(15f));
        subTitle.setTypeface(Typeface.DEFAULT_BOLD);
        subTitle.setSingleLine(true);
        subTitle.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        subParams.setMargins(0, rdp(6), 0, 0);
        subTitle.setLayoutParams(subParams);

        headerBox.addView(appTitle);
        headerBox.addView(subTitle);
        centerAnchor.addView(headerBox);

        LinearLayout bottomButtonsBox = new LinearLayout(this);
        bottomButtonsBox.setOrientation(LinearLayout.VERTICAL);
        bottomButtonsBox.setGravity(Gravity.CENTER);

        RelativeLayout.LayoutParams bottomParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        bottomParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottomParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        bottomParams.setMargins(0, 0, 0, rdp(6));
        bottomButtonsBox.setLayoutParams(bottomParams);

        Button createAccountBtn = createActionButton("انشاء حساب جديد", true);
        LinearLayout.LayoutParams createParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                rdp(52)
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
                rdp(52)
        );
        loginParams.setMargins(0, rdp(12), 0, 0);
        loginBtn.setLayoutParams(loginParams);
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoginScreen();
            }
        });

        bottomButtonsBox.addView(createAccountBtn);
        bottomButtonsBox.addView(loginBtn);

        root.addView(centerAnchor);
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
        scrollParams.addRule(RelativeLayout.ABOVE, ID_BOTTOM_BAR_SIGNUP);
        scrollView.setLayoutParams(scrollParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(rdp(20), getTopSafePaddingPx() + rdp(6), rdp(20), rdp(20));

        TextView pageTitle = new TextView(this);
        pageTitle.setText("انشاء حساب جديد");
        pageTitle.setTextColor(COLOR_TEXT_PRIMARY);
        pageTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(22f));
        pageTitle.setTypeface(Typeface.DEFAULT_BOLD);
        pageTitle.setGravity(Gravity.CENTER);
        content.addView(pageTitle);

        TextView pageSubtitle = new TextView(this);
        pageSubtitle.setText("أدخل بياناتك بدقة لإعداد حسابك في Mada");
        pageSubtitle.setTextColor(COLOR_TEXT_SECONDARY);
        pageSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        pageSubtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subTitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        subTitleParams.setMargins(0, rdp(4), 0, rdp(20));
        pageSubtitle.setLayoutParams(subTitleParams);
        content.addView(pageSubtitle);

        FrameLayout avatarWrapper = new FrameLayout(this);
        LinearLayout.LayoutParams avatarWrapperParams = new LinearLayout.LayoutParams(rdp(118), rdp(118));
        avatarWrapperParams.gravity = Gravity.CENTER_HORIZONTAL;
        avatarWrapper.setLayoutParams(avatarWrapperParams);
        avatarWrapper.setBackground(createCircleDrawable(
                COLOR_SURFACE,
                selectedCircularBitmap != null ? COLOR_ACCENT : COLOR_BORDER,
                3
        ));
        avatarWrapper.setPadding(rdp(4), rdp(4), rdp(4), rdp(4));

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
        avatarHintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        avatarHintView.setTypeface(Typeface.DEFAULT_BOLD);
        avatarHintView.setVisibility(selectedCircularBitmap == null ? View.VISIBLE : View.GONE);

        avatarWrapper.addView(avatarImageView);
        avatarWrapper.addView(avatarHintView);

        View.OnClickListener pickAvatarListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker(PICK_IMAGE_REQUEST);
            }
        };
        avatarWrapper.setOnClickListener(pickAvatarListener);
        content.addView(avatarWrapper);

        TextView photoActionText = new TextView(this);
        photoActionText.setText(selectedCircularBitmap == null ? "اضغط لاختيار صورة شخصية دائرية" : "تغيير الصورة الشخصية");
        photoActionText.setTextColor(COLOR_TEXT_SECONDARY);
        photoActionText.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(12f));
        photoActionText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams photoTextParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        photoTextParams.setMargins(0, rdp(8), 0, rdp(22));
        photoActionText.setLayoutParams(photoTextParams);
        photoActionText.setOnClickListener(pickAvatarListener);
        content.addView(photoActionText);

        LinearLayout formCard = new LinearLayout(this);
        formCard.setOrientation(LinearLayout.VERTICAL);
        formCard.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, rdp(18), 1));
        formCard.setPadding(rdp(16), rdp(18), rdp(16), rdp(18));

        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout firstNameBox = createLabeledInputBlock("الاسم الأول", "مثال: سجاد", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, false);
        LinearLayout.LayoutParams firstParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        firstParams.setMarginEnd(rdp(8));
        firstNameBox.setLayoutParams(firstParams);
        final EditText firstNameInput = (EditText) firstNameBox.getTag();

        LinearLayout lastNameBox = createLabeledInputBlock("الاسم الثاني", "اللقب أو الأب", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, false);
        LinearLayout.LayoutParams lastParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lastParams.setMarginStart(rdp(8));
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
                    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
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
        usernamePreview.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(12f));
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        previewParams.setMargins(rdp(4), rdp(5), 0, 0);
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
        genderLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        genderLabel.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams genderLabelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        genderLabelParams.setMargins(0, rdp(16), 0, rdp(8));
        genderLabel.setLayoutParams(genderLabelParams);
        formCard.addView(genderLabel);

        LinearLayout genderRow = new LinearLayout(this);
        genderRow.setOrientation(LinearLayout.HORIZONTAL);
        genderRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                rdp(46)
        ));

        final TextView maleOption = createSelectableChip("ذكر");
        LinearLayout.LayoutParams maleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        maleParams.setMarginEnd(rdp(8));
        maleOption.setLayoutParams(maleParams);

        final TextView femaleOption = createSelectableChip("أنثى");
        LinearLayout.LayoutParams femaleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        femaleParams.setMarginStart(rdp(8));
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
                rdp(52)
        );
        confirmParams.setMargins(0, rdp(22), 0, rdp(10));
        confirmBtn.setLayoutParams(confirmParams);
        content.addView(confirmBtn);

        scrollView.addView(content);

        RelativeLayout bottomBar = new RelativeLayout(this);
        bottomBar.setId(ID_BOTTOM_BAR_SIGNUP);
        bottomBar.setBackgroundColor(COLOR_BG);
        bottomBar.setPadding(rdp(20), rdp(10), rdp(20), getBottomSafePaddingPx());

        RelativeLayout.LayoutParams bottomBarParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        bottomBarParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottomBar.setLayoutParams(bottomBarParams);

        Button backBtn = createActionButton("رجوع", false);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        RelativeLayout.LayoutParams backParams = new RelativeLayout.LayoutParams(rdp(120), rdp(44));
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
        scrollParams.addRule(RelativeLayout.ABOVE, ID_BOTTOM_BAR_VERIFY);
        scrollView.setLayoutParams(scrollParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(rdp(20), getTopSafePaddingPx() + rdp(10), rdp(20), rdp(20));

        TextView title = new TextView(this);
        title.setText("التحقق من البريد الإلكتروني");
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(22f));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        content.addView(title);

        TextView emailBadge = new TextView(this);
        emailBadge.setText(pendingEmail);
        emailBadge.setTextColor(COLOR_ACCENT);
        emailBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        emailBadge.setTypeface(Typeface.DEFAULT_BOLD);
        emailBadge.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams emailBadgeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        emailBadgeParams.setMargins(0, rdp(6), 0, rdp(18));
        emailBadge.setLayoutParams(emailBadgeParams);
        content.addView(emailBadge);

        LinearLayout inboxCard = new LinearLayout(this);
        inboxCard.setOrientation(LinearLayout.VERTICAL);
        inboxCard.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_ACCENT, rdp(18), 2));
        inboxCard.setPadding(rdp(16), rdp(16), rdp(16), rdp(16));

        TextView msgHeader = new TextView(this);
        msgHeader.setText("إرسال رمز التحقق إلى بريدك في Gmail");
        msgHeader.setTextColor(COLOR_ACCENT);
        msgHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        msgHeader.setTypeface(Typeface.DEFAULT_BOLD);
        inboxCard.addView(msgHeader);

        final TextView msgBody = new TextView(this);
        msgBody.setText("سيتم إرسال رمز التحقق إلى (" + pendingEmail + ") في Gmail. افتح بريدك وأدخل الرمز المكون من 6 أرقام بالأسفل.");
        msgBody.setTextColor(COLOR_TEXT_PRIMARY);
        msgBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bodyParams.setMargins(0, rdp(8), 0, rdp(12));
        msgBody.setLayoutParams(bodyParams);
        inboxCard.addView(msgBody);

        final Button resendCodeBtn = createActionButton("إعادة إرسال", false);
        resendCodeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        resendCodeBtn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                rdp(42)
        ));
        inboxCard.addView(resendCodeBtn);

        content.addView(inboxCard);

        LinearLayout verifyCard = new LinearLayout(this);
        verifyCard.setOrientation(LinearLayout.VERTICAL);
        verifyCard.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, rdp(18), 1));
        verifyCard.setPadding(rdp(16), rdp(18), rdp(16), rdp(18));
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
                rdp(52)
        );
        verifyBtnParams.setMargins(0, rdp(18), 0, 0);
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
        bottomBar.setId(ID_BOTTOM_BAR_VERIFY);
        bottomBar.setBackgroundColor(COLOR_BG);
        bottomBar.setPadding(rdp(20), rdp(10), rdp(20), getBottomSafePaddingPx());

        RelativeLayout.LayoutParams bottomBarParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        bottomBarParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottomBar.setLayoutParams(bottomBarParams);

        Button backBtn = createActionButton("رجوع", false);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        RelativeLayout.LayoutParams backParams = new RelativeLayout.LayoutParams(rdp(120), rdp(44));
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
                        if (isFinishing() || isDestroyed()) return;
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

        uploadAccountToCloud(firstName, lastName, handle, email, password, gender, age, avatarBase64);

        Toast.makeText(this, "تم التحقق من البريد وتفعيل حسابك في Mada", Toast.LENGTH_SHORT).show();
        showMainAppShell(TAB_CHATS);
    }

    private void uploadAccountToCloud(
            final String firstName,
            final String lastName,
            final String handle,
            final String email,
            final String password,
            final String gender,
            final int age,
            final String avatarBase64
    ) {
        if (!isCloudConfigured()) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String safeKey = encodeFirebaseKey(email);
                    JSONObject obj = new JSONObject();
                    obj.put("firstName", firstName);
                    obj.put("lastName", lastName);
                    obj.put("username", handle);
                    obj.put("bio", prefs.getString(KEY_BIO, ""));
                    obj.put("email", email);
                    obj.put("password", password);
                    obj.put("gender", gender);
                    obj.put("age", age);
                    obj.put("avatarB64", avatarBase64);
                    httpPutJson(FIREBASE_DB_URL + "/users/" + safeKey + ".json", obj.toString());
                } catch (Exception ignored) {
                }
            }
        }).start();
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
        scrollParams.addRule(RelativeLayout.ABOVE, ID_BOTTOM_BAR_LOGIN);
        scrollView.setLayoutParams(scrollParams);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(rdp(20), getTopSafePaddingPx() + rdp(14), rdp(20), rdp(20));

        TextView brandBadge = new TextView(this);
        brandBadge.setText("Mada");
        brandBadge.setTextColor(COLOR_GLOW);
        brandBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(34f));
        brandBadge.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        brandBadge.setSingleLine(true);
        brandBadge.setGravity(Gravity.CENTER);
        brandBadge.setShadowLayer(16f, 0f, 0f, COLOR_ACCENT);
        content.addView(brandBadge);

        TextView title = new TextView(this);
        title.setText("تسجيل دخول");
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(22f));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        titleParams.setMargins(0, rdp(8), 0, rdp(4));
        title.setLayoutParams(titleParams);
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("أدخل بريدك الإلكتروني وكلمة المرور للوصول إلى حسابك");
        subtitle.setTextColor(COLOR_TEXT_SECONDARY);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subParams.setMargins(0, 0, 0, rdp(24));
        subtitle.setLayoutParams(subParams);
        content.addView(subtitle);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, rdp(18), 1));
        card.setPadding(rdp(16), rdp(20), rdp(16), rdp(20));

        LinearLayout emailBox = createLabeledInputBlock(
                "البريد الإلكتروني",
                "name@example.com",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                false
        );
        final EditText emailInput = (EditText) emailBox.getTag();
        String prefillEmail = prefs.getString(KEY_EMAIL, "");
        if (!TextUtils.isEmpty(prefillEmail)) {
            emailInput.setText(prefillEmail);
        }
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
        forgotPasswordBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        forgotPasswordBtn.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams forgotParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        forgotParams.setMargins(rdp(4), rdp(14), 0, 0);
        forgotPasswordBtn.setLayoutParams(forgotParams);
        forgotPasswordBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showForgotPasswordDialog(emailInput.getText().toString().trim());
            }
        });
        card.addView(forgotPasswordBtn);

        content.addView(card);

        final Button submitLoginBtn = createActionButton("تسجيل", true);
        LinearLayout.LayoutParams loginBtnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                rdp(52)
        );
        loginBtnParams.setMargins(0, rdp(24), 0, rdp(10));
        submitLoginBtn.setLayoutParams(loginBtnParams);
        submitLoginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String enteredEmail = emailInput.getText().toString().trim().toLowerCase(Locale.ROOT);
                final String enteredPassword = passwordInput.getText().toString();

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

                boolean hasLocalAccount = prefs.getBoolean(KEY_HAS_ACCOUNT, false);
                String savedEmail = prefs.getString(KEY_EMAIL, "").toLowerCase(Locale.ROOT);
                String savedPassword = prefs.getString(KEY_PASSWORD, "");

                if (hasLocalAccount && enteredEmail.equals(savedEmail) && enteredPassword.equals(savedPassword)) {
                    prefs.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply();
                    Toast.makeText(MainActivity.this, "تم تسجيل الدخول بنجاح", Toast.LENGTH_SHORT).show();
                    showMainAppShell(TAB_CHATS);
                    return;
                }

                if (isCloudConfigured()) {
                    submitLoginBtn.setEnabled(false);
                    submitLoginBtn.setText("جاري التحقق من الحساب...");
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                String safeKey = encodeFirebaseKey(enteredEmail);
                                String rawJson = httpGet(FIREBASE_DB_URL + "/users/" + safeKey + ".json");
                                if (rawJson != null && !rawJson.equals("null") && rawJson.trim().startsWith("{")) {
                                    JSONObject userObj = new JSONObject(rawJson);
                                    String cloudPass = userObj.optString("password", "");
                                    if (enteredPassword.equals(cloudPass)) {
                                        final String fName = userObj.optString("firstName", "");
                                        final String lName = userObj.optString("lastName", "");
                                        final String handle = userObj.optString("username", "@mada_user");
                                        final String bio = userObj.optString("bio", "");
                                        final String gender = userObj.optString("gender", "");
                                        final int age = userObj.optInt("age", 0);
                                        final String avatarB64 = userObj.optString("avatarB64", "");

                                        runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (isFinishing() || isDestroyed()) return;
                                                submitLoginBtn.setEnabled(true);
                                                submitLoginBtn.setText("تسجيل");
                                                Bitmap rawAv = decodeBase64Bitmap(avatarB64);
                                                cachedProfileAvatar = rawAv != null ? createCircularBitmap(rawAv) : null;
                                                prefs.edit()
                                                        .putBoolean(KEY_HAS_ACCOUNT, true)
                                                        .putBoolean(KEY_IS_LOGGED_IN, true)
                                                        .putString(KEY_FIRST_NAME, fName)
                                                        .putString(KEY_LAST_NAME, lName)
                                                        .putString(KEY_USERNAME, handle)
                                                        .putString(KEY_BIO, bio)
                                                        .putString(KEY_EMAIL, enteredEmail)
                                                        .putString(KEY_PASSWORD, enteredPassword)
                                                        .putString(KEY_GENDER, gender)
                                                        .putInt(KEY_AGE, age)
                                                        .putString(KEY_AVATAR_B64, avatarB64)
                                                        .apply();
                                                Toast.makeText(MainActivity.this, "تم استرجاع حسابك وتسجيل الدخول", Toast.LENGTH_SHORT).show();
                                                showMainAppShell(TAB_CHATS);
                                            }
                                        });
                                        return;
                                    }
                                }
                            } catch (Exception ignored) {
                            }

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (isFinishing() || isDestroyed()) return;
                                    submitLoginBtn.setEnabled(true);
                                    submitLoginBtn.setText("تسجيل");
                                    passwordInput.setError("البريد الإلكتروني أو كلمة المرور غير صحيحة");
                                    passwordInput.requestFocus();
                                }
                            });
                        }
                    }).start();
                } else {
                    passwordInput.setError("البريد الإلكتروني أو كلمة المرور غير صحيحة");
                    passwordInput.requestFocus();
                }
            }
        });
        content.addView(submitLoginBtn);

        scrollView.addView(content);

        RelativeLayout bottomBar = new RelativeLayout(this);
        bottomBar.setId(ID_BOTTOM_BAR_LOGIN);
        bottomBar.setBackgroundColor(COLOR_BG);
        bottomBar.setPadding(rdp(20), rdp(10), rdp(20), getBottomSafePaddingPx());

        RelativeLayout.LayoutParams bottomBarParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        bottomBarParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottomBar.setLayoutParams(bottomBarParams);

        Button backBtn = createActionButton("رجوع", false);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        RelativeLayout.LayoutParams backParams = new RelativeLayout.LayoutParams(rdp(120), rdp(44));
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
        dialogBox.setBackgroundColor(COLOR_SURFACE);
        dialogBox.setPadding(rdp(20), rdp(16), rdp(20), rdp(10));

        final EditText emailField = new EditText(dialogContext);
        emailField.setHint("البريد الإلكتروني المسجل");
        emailField.setText(prefilledEmail);
        emailField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        emailField.setTextColor(COLOR_TEXT_PRIMARY);
        emailField.setHintTextColor(COLOR_TEXT_SECONDARY);
        emailField.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, rdp(12), 2));
        emailField.setPadding(rdp(12), rdp(10), rdp(12), rdp(10));
        dialogBox.addView(emailField);

        LinearLayout passRow = createPasswordFieldWithToggle("كلمة المرور الجديدة (6 أحرف أو أكثر)");
        addTopMargin(passRow, 12);
        final EditText newPassField = (EditText) passRow.getTag();
        dialogBox.addView(passRow);

        AlertDialog dialog = new AlertDialog.Builder(dialogContext)
                .setTitle("استعادة كلمة المرور")
                .setView(dialogBox)
                .setPositiveButton("تحديث", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        final String mail = emailField.getText().toString().trim().toLowerCase(Locale.ROOT);
                        final String newPass = newPassField.getText().toString();
                        String savedMail = prefs.getString(KEY_EMAIL, "").toLowerCase(Locale.ROOT);

                        if (newPass.length() < 6) {
                            Toast.makeText(MainActivity.this, "كلمة المرور الجديدة يجب أن تكون 6 أحرف أو أكثر", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!TextUtils.isEmpty(savedMail) && mail.equals(savedMail)) {
                            prefs.edit().putString(KEY_PASSWORD, newPass).apply();
                        }

                        if (isCloudConfigured() && !TextUtils.isEmpty(mail)) {
                            new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        String safeKey = encodeFirebaseKey(mail);
                                        String rawJson = httpGet(FIREBASE_DB_URL + "/users/" + safeKey + ".json");
                                        if (rawJson != null && rawJson.trim().startsWith("{")) {
                                            JSONObject obj = new JSONObject(rawJson);
                                            obj.put("password", newPass);
                                            httpPutJson(FIREBASE_DB_URL + "/users/" + safeKey + ".json", obj.toString());
                                        }
                                    } catch (Exception ignored) {
                                    }
                                }
                            }).start();
                        }

                        Toast.makeText(MainActivity.this, "تم تحديث كلمة المرور بنجاح", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .create();
        dialog.show();
        styleDarkDialogWindow(dialog);
    }

    // ==================== الهيكل الرئيسي للتطبيق مع شريط التنقل السفلي ====================
    private void showMainAppShell(int initialTab) {
        stopResendTimer();
        isEditingProfileScreen = false;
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

        syncHandler.removeCallbacks(syncRunnable);
        syncHandler.post(syncRunnable);
    }

    private LinearLayout buildTelegramStyleBottomBar() {
        LinearLayout barWrapper = new LinearLayout(this);
        barWrapper.setOrientation(LinearLayout.VERTICAL);
        barWrapper.setBackgroundColor(COLOR_SURFACE);
        barWrapper.setPadding(rdp(8), rdp(6), rdp(8), getBottomSafePaddingPx());

        View topDivider = new View(this);
        topDivider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        topDivider.setBackgroundColor(COLOR_BORDER);
        barWrapper.addView(topDivider);

        LinearLayout itemsRow = new LinearLayout(this);
        itemsRow.setOrientation(LinearLayout.HORIZONTAL);
        itemsRow.setGravity(Gravity.CENTER_VERTICAL);
        itemsRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                rdp(62)
        ));
        itemsRow.setPadding(0, rdp(4), 0, 0);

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
            iconBadge.setLayoutParams(new LinearLayout.LayoutParams(rdp(42), rdp(34)));
            iconBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(16f));
        } else {
            iconBadge.setLayoutParams(new LinearLayout.LayoutParams(rdp(36), rdp(28)));
            iconBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        }

        TextView labelView = new TextView(this);
        labelView.setTag("label");
        labelView.setGravity(Gravity.CENTER);
        labelView.setText(label);
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(isCenterProfile ? 11f : 10.5f));
        labelView.setTypeface(Typeface.DEFAULT_BOLD);
        labelView.setSingleLine(true);

        LinearLayout.LayoutParams lblParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lblParams.setMargins(0, rdp(2), 0, 0);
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
                    iconBadge.setBackground(createCardDrawable(COLOR_ACCENT, COLOR_TEXT_PRIMARY, rdp(12), 2));
                    iconBadge.setTextColor(COLOR_ON_ACCENT);
                    labelView.setTextColor(COLOR_ACCENT);
                } else {
                    iconBadge.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_ACCENT, rdp(12), 2));
                    iconBadge.setTextColor(COLOR_ACCENT);
                    labelView.setTextColor(COLOR_TEXT_PRIMARY);
                }
            } else {
                if (active) {
                    iconBadge.setBackground(createCardDrawable(COLOR_BUBBLE_IN, COLOR_ACCENT, rdp(10), 1));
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
        if (tab != TAB_PROFILE) {
            isEditingProfileScreen = false;
        }
        refreshBottomBarSelection(tab);

        if (mainTabContentContainer == null) return;
        mainTabContentContainer.removeAllViews();
        activeMessagesListView = null;
        activeMessagesScrollView = null;
        activeRoomOnlineCounterView = null;
        activeReplyPreviewBar = null;
        activeReplyPreviewText = null;
        activePinnedBannerView = null;

        boolean insideConversation = (tab == TAB_CHATS && activeGlobalRoomTag != null)
                || (tab == TAB_PROFILE && isEditingProfileScreen);
        if (bottomNavBar != null) {
            bottomNavBar.setVisibility(insideConversation ? View.GONE : View.VISIBLE);
        }

        switch (tab) {
            case TAB_REELS:
                mainTabContentContainer.addView(buildReelsTabView());
                break;
            case TAB_PURCHASES:
                mainTabContentContainer.addView(buildPurchasesEmptyTabView());
                break;
            case TAB_PROFILE:
                if (isEditingProfileScreen) {
                    mainTabContentContainer.addView(buildFullEditProfileView());
                } else {
                    mainTabContentContainer.addView(buildProfileTabView());
                }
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

    // ==================== صفحة غرف الدردشة المفتوحة ====================
    private View buildChatsRoomsHubView() {
        hubRoomCounterViews.clear();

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
        root.setPadding(rdp(16), getTopSafePaddingPx() + rdp(6), rdp(16), rdp(22));

        TextView sectionLabel = new TextView(this);
        sectionLabel.setText("غرف الدردشة المفتوحة");
        sectionLabel.setTextColor(COLOR_TEXT_PRIMARY);
        sectionLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(19f));
        sectionLabel.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams secParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        secParams.setMargins(rdp(4), 0, 0, rdp(14));
        sectionLabel.setLayoutParams(secParams);
        root.addView(sectionLabel);

        root.addView(createFeaturedGlobalRoomCard(
                "#دردشه محليه",
                "غرفة الدردشة المحلية المباشرة",
                "مباشر",
                COLOR_ROOM_LOCAL_BG,
                COLOR_ROOM_LOCAL_BORDER,
                Color.parseColor("#2DD4BF")
        ));

        LinearLayout iraqCard = createFeaturedGlobalRoomCard(
                "#العراق",
                "غرفة الدردشة المفتوحة للعراق",
                "مفتوحة",
                COLOR_ROOM_IRAQ_BG,
                COLOR_ROOM_IRAQ_BORDER,
                COLOR_ACCENT
        );
        addTopMargin(iraqCard, 12);
        root.addView(iraqCard);

        LinearLayout baghdadCard = createFeaturedGlobalRoomCard(
                "#بغداد",
                "غرفة الدردشة المفتوحة لبغداد",
                "مفتوحة",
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
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(createCardDrawable(bgColor, borderColor, rdp(20), 2));
        card.setPadding(rdp(16), rdp(16), rdp(16), rdp(16));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView hashtagView = new TextView(this);
        hashtagView.setText(hashtagTitle);
        hashtagView.setTextColor(COLOR_TEXT_PRIMARY);
        hashtagView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(19f));
        hashtagView.setTypeface(Typeface.DEFAULT_BOLD);
        hashtagView.setSingleLine(true);
        hashtagView.setEllipsize(TextUtils.TruncateAt.END);
        hashtagView.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView statusPill = new TextView(this);
        statusPill.setText("● " + tagBadgeText);
        statusPill.setTextColor(accentColor);
        statusPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(11.5f));
        statusPill.setTypeface(Typeface.DEFAULT_BOLD);
        statusPill.setSingleLine(true);
        statusPill.setBackground(createCardDrawable(COLOR_INPUT_BG, borderColor, rdp(12), 1));
        statusPill.setPadding(rdp(10), rdp(4), rdp(10), rdp(4));

        topRow.addView(hashtagView);
        topRow.addView(statusPill);
        card.addView(topRow);

        TextView descView = new TextView(this);
        descView.setText(description);
        descView.setTextColor(COLOR_TEXT_SECONDARY);
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(12.5f));
        addTopMargin(descView, 7);
        card.addView(descView);

        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER_VERTICAL);
        addTopMargin(bottomRow, 14);

        TextView onlineCounter = new TextView(this);
        onlineCounter.setText("👥 1 متصل");
        onlineCounter.setTextColor(COLOR_SUCCESS);
        onlineCounter.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(12.5f));
        onlineCounter.setTypeface(Typeface.DEFAULT_BOLD);
        onlineCounter.setSingleLine(true);
        onlineCounter.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, rdp(12), 1));
        onlineCounter.setPadding(rdp(10), rdp(6), rdp(10), rdp(6));
        hubRoomCounterViews.put(hashtagTitle, onlineCounter);

        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, dp(1), 1f));

        TextView enterBtn = new TextView(this);
        enterBtn.setText("دخول الدردشة ←");
        enterBtn.setTextColor(COLOR_ON_ACCENT);
        enterBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(12.5f));
        enterBtn.setTypeface(Typeface.DEFAULT_BOLD);
        enterBtn.setSingleLine(true);
        enterBtn.setBackground(createCardDrawable(accentColor, accentColor, rdp(12), 0));
        enterBtn.setPadding(rdp(12), rdp(6), rdp(12), rdp(6));

        bottomRow.addView(onlineCounter);
        bottomRow.addView(spacer);
        bottomRow.addView(enterBtn);
        card.addView(bottomRow);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activeGlobalRoomTag = hashtagTitle;
                replyingToMessage = null;
                switchMainTab(TAB_CHATS);
            }
        });

        return card;
    }

    // ==================== شاشة المحادثة داخل الغرفة ====================
    private View buildGlobalRoomConversationView(final String roomTag) {
        final String currentSenderName = getCurrentDisplayName();
        final String currentSenderHandle = prefs.getString(KEY_USERNAME, "@mada_user");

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
        topBar.setBackgroundColor(COLOR_SURFACE);
        topBar.setPadding(rdp(12), getTopSafePaddingPx() + rdp(4), rdp(12), rdp(12));

        TextView backToRoomsBtn = new TextView(this);
        backToRoomsBtn.setText("→ الغرف");
        backToRoomsBtn.setTextColor(COLOR_ACCENT);
        backToRoomsBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        backToRoomsBtn.setTypeface(Typeface.DEFAULT_BOLD);
        backToRoomsBtn.setSingleLine(true);
        backToRoomsBtn.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, rdp(12), 1));
        backToRoomsBtn.setPadding(rdp(10), rdp(6), rdp(10), rdp(6));
        backToRoomsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activeGlobalRoomTag = null;
                replyingToMessage = null;
                switchMainTab(TAB_CHATS);
            }
        });

        LinearLayout roomMeta = new LinearLayout(this);
        roomMeta.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        metaParams.setMarginStart(rdp(10));
        metaParams.setMarginEnd(rdp(8));
        roomMeta.setLayoutParams(metaParams);

        TextView roomTitleView = new TextView(this);
        roomTitleView.setText(roomTag);
        roomTitleView.setTextColor(COLOR_TEXT_PRIMARY);
        roomTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(17f));
        roomTitleView.setTypeface(Typeface.DEFAULT_BOLD);
        roomTitleView.setSingleLine(true);
        roomTitleView.setEllipsize(TextUtils.TruncateAt.END);

        activeRoomOnlineCounterView = new TextView(this);
        activeRoomOnlineCounterView.setText("● 1 متصل الآن");
        activeRoomOnlineCounterView.setTextColor(COLOR_SUCCESS);
        activeRoomOnlineCounterView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(11.5f));
        activeRoomOnlineCounterView.setSingleLine(true);

        roomMeta.addView(roomTitleView);
        roomMeta.addView(activeRoomOnlineCounterView);

        topBar.addView(backToRoomsBtn);
        topBar.addView(roomMeta);
        root.addView(topBar);

        View headerDivider = new View(this);
        headerDivider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        headerDivider.setBackgroundColor(COLOR_BORDER);
        root.addView(headerDivider);

        // شريط الرسالة المثبتة أعلى الغرفة إذا وجدت
        activePinnedBannerView = new TextView(this);
        activePinnedBannerView.setTextColor(COLOR_TEXT_PRIMARY);
        activePinnedBannerView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(12f));
        activePinnedBannerView.setTypeface(Typeface.DEFAULT_BOLD);
        activePinnedBannerView.setSingleLine(true);
        activePinnedBannerView.setEllipsize(TextUtils.TruncateAt.END);
        activePinnedBannerView.setBackgroundColor(COLOR_BUBBLE_IN);
        activePinnedBannerView.setPadding(rdp(14), rdp(7), rdp(14), rdp(7));
        refreshPinnedMessageBanner(roomTag);
        root.addView(activePinnedBannerView);

        activeMessagesScrollView = new ScrollView(this);
        activeMessagesScrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));
        activeMessagesScrollView.setPadding(rdp(12), rdp(12), rdp(12), rdp(12));
        activeMessagesScrollView.setFillViewport(true);

        activeMessagesListView = new LinearLayout(this);
        activeMessagesListView.setOrientation(LinearLayout.VERTICAL);
        activeMessagesScrollView.addView(activeMessagesListView);

        renderRoomMessages(roomTag, loadLocalRoomMessages(roomTag), currentSenderHandle);
        root.addView(activeMessagesScrollView);

        // شريط معاينة الرد على رسالة محددة
        activeReplyPreviewBar = new LinearLayout(this);
        activeReplyPreviewBar.setOrientation(LinearLayout.HORIZONTAL);
        activeReplyPreviewBar.setGravity(Gravity.CENTER_VERTICAL);
        activeReplyPreviewBar.setBackgroundColor(COLOR_BUBBLE_IN);
        activeReplyPreviewBar.setPadding(rdp(12), rdp(7), rdp(12), rdp(7));
        activeReplyPreviewBar.setVisibility(View.GONE);

        activeReplyPreviewText = new TextView(this);
        activeReplyPreviewText.setTextColor(COLOR_ACCENT);
        activeReplyPreviewText.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(12f));
        activeReplyPreviewText.setSingleLine(true);
        activeReplyPreviewText.setEllipsize(TextUtils.TruncateAt.END);
        activeReplyPreviewText.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView cancelReplyBtn = new TextView(this);
        cancelReplyBtn.setText("✕");
        cancelReplyBtn.setTextColor(COLOR_TEXT_SECONDARY);
        cancelReplyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        cancelReplyBtn.setPadding(rdp(8), rdp(2), rdp(4), rdp(2));
        cancelReplyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                replyingToMessage = null;
                activeReplyPreviewBar.setVisibility(View.GONE);
            }
        });

        activeReplyPreviewBar.addView(activeReplyPreviewText);
        activeReplyPreviewBar.addView(cancelReplyBtn);
        root.addView(activeReplyPreviewBar);

        // شريط الكتابة السفلي الملتصق بالأسفل والكيبورد نظيفاً بدون أي فراغ أو إزاحة خاطئة
        LinearLayout composerBar = new LinearLayout(this);
        composerBar.setTag("MADA_COMPOSER_BAR");
        composerBar.setOrientation(LinearLayout.HORIZONTAL);
        composerBar.setGravity(Gravity.CENTER_VERTICAL);
        composerBar.setBackgroundColor(COLOR_SURFACE);
        composerBar.setPadding(rdp(10), rdp(8), rdp(10), rdp(10));

        final EditText messageInput = new EditText(this);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inputParams.setMarginEnd(rdp(8));
        messageInput.setLayoutParams(inputParams);
        messageInput.setMinHeight(rdp(44));
        messageInput.setMaxLines(4);
        messageInput.setHint("اكتب رسالتك...");
        messageInput.setHintTextColor(COLOR_TEXT_SECONDARY);
        messageInput.setTextColor(COLOR_TEXT_PRIMARY);
        messageInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14.5f));
        messageInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        messageInput.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, rdp(18), 2));
        messageInput.setPadding(rdp(14), rdp(10), rdp(14), rdp(10));

        messageInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus && activeMessagesScrollView != null) {
                    activeMessagesScrollView.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (!isFinishing() && !isDestroyed() && activeMessagesScrollView != null) {
                                activeMessagesScrollView.fullScroll(View.FOCUS_DOWN);
                            }
                        }
                    }, 180);
                }
            }
        });

        Button sendBtn = createActionButton("إرسال", true);
        sendBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        sendBtn.setLayoutParams(new LinearLayout.LayoutParams(rdp(74), rdp(44)));
        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = messageInput.getText().toString().trim();
                if (text.isEmpty()) return;

                long nowMs = System.currentTimeMillis();
                String nowTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date(nowMs));
                String msgId = "msg_" + nowMs + "_" + (100 + new Random().nextInt(899));
                String myAvatarB64 = prefs.getString(KEY_AVATAR_B64, "");

                String rSender = replyingToMessage != null ? replyingToMessage.senderName : "";
                String rText = replyingToMessage != null ? replyingToMessage.text : "";

                ChatMessageItem item = new ChatMessageItem(
                        msgId,
                        currentSenderName,
                        currentSenderHandle,
                        myAvatarB64,
                        text,
                        nowTime,
                        nowMs,
                        new HashMap<String, Integer>(),
                        rSender,
                        rText
                );

                replyingToMessage = null;
                if (activeReplyPreviewBar != null) {
                    activeReplyPreviewBar.setVisibility(View.GONE);
                }

                appendMessageToLocalStore(roomTag, item);
                messageInput.setText("");

                List<ChatMessageItem> currentList = loadLocalRoomMessages(roomTag);
                renderRoomMessages(roomTag, currentList, currentSenderHandle);

                if (isCloudConfigured()) {
                    pushMessageToCloud(roomTag, item);
                }
            }
        });

        composerBar.addView(messageInput);
        composerBar.addView(sendBtn);
        root.addView(composerBar);

        bindTelegramKeyboardComposer(root, composerBar, activeMessagesScrollView);
        pingPresenceAndFetchCloudData();
        return root;
    }

    private void refreshPinnedMessageBanner(String roomTag) {
        if (activePinnedBannerView == null) return;
        String pinned = prefs.getString(KEY_PINNED_MSG_PREFIX + getRoomKey(roomTag), "");
        if (TextUtils.isEmpty(pinned)) {
            activePinnedBannerView.setVisibility(View.GONE);
        } else {
            activePinnedBannerView.setText("📌 مثبتة: " + pinned);
            activePinnedBannerView.setVisibility(View.VISIBLE);
        }
    }

    private void renderRoomMessages(final String roomTag, List<ChatMessageItem> messages, final String currentSenderHandle) {
        if (activeMessagesListView == null) return;
        activeMessagesListView.removeAllViews();

        Set<String> deletedIds = getDeletedMessageIds(roomTag);
        List<ChatMessageItem> visibleMessages = new ArrayList<ChatMessageItem>();
        if (messages != null) {
            for (ChatMessageItem m : messages) {
                if (m != null && !deletedIds.contains(m.id)) {
                    visibleMessages.add(m);
                }
            }
        }

        if (visibleMessages.isEmpty()) {
            TextView emptyHint = new TextView(this);
            emptyHint.setText("لا توجد رسائل بعد في " + roomTag + " — ابدأ أول رسالة");
            emptyHint.setTextColor(COLOR_TEXT_SECONDARY);
            emptyHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
            emptyHint.setGravity(Gravity.CENTER);
            emptyHint.setPadding(rdp(16), rdp(40), rdp(16), rdp(20));
            activeMessagesListView.addView(emptyHint);
            return;
        }

        for (ChatMessageItem item : visibleMessages) {
            boolean isOutgoing = !TextUtils.isEmpty(currentSenderHandle) && currentSenderHandle.equals(item.senderHandle);
            activeMessagesListView.addView(createTelegramGroupMessageRow(roomTag, item, isOutgoing, currentSenderHandle));
        }

        if (activeMessagesScrollView != null) {
            activeMessagesScrollView.post(new Runnable() {
                @Override
                public void run() {
                    if (!isFinishing() && !isDestroyed() && activeMessagesScrollView != null) {
                        activeMessagesScrollView.fullScroll(View.FOCUS_DOWN);
                    }
                }
            });
        }
    }

    private LinearLayout createTelegramGroupMessageRow(
            final String roomTag,
            final ChatMessageItem item,
            final boolean isOutgoing,
            final String currentSenderHandle
    ) {
        LinearLayout outerRow = new LinearLayout(this);
        outerRow.setOrientation(LinearLayout.HORIZONTAL);
        outerRow.setGravity(isOutgoing ? Gravity.END : Gravity.START);
        LinearLayout.LayoutParams outerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        outerParams.setMargins(0, 0, 0, rdp(10));
        outerRow.setLayoutParams(outerParams);

        Bitmap avatarBmp = resolveMessageAvatar(item.senderAvatarB64, isOutgoing);
        View avatarBadge = createMiniAvatarBadge(item.senderName, avatarBmp, isOutgoing);

        LinearLayout messageColumn = new LinearLayout(this);
        messageColumn.setOrientation(LinearLayout.VERTICAL);
        messageColumn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout bubbleCard = new LinearLayout(this);
        bubbleCard.setOrientation(LinearLayout.VERTICAL);
        bubbleCard.setMinimumWidth(rdp(116));
        bubbleCard.setPadding(rdp(13), rdp(9), rdp(13), rdp(8));

        if (isOutgoing) {
            bubbleCard.setBackground(createCardDrawable(COLOR_BUBBLE_OUT, COLOR_ACCENT, rdp(16), 1));
        } else {
            bubbleCard.setBackground(createCardDrawable(COLOR_BUBBLE_IN, COLOR_BORDER, rdp(16), 1));
        }

        TextView senderView = new TextView(this);
        senderView.setText(isOutgoing ? (item.senderName + " (أنت)") : item.senderName);
        senderView.setTextColor(isOutgoing ? COLOR_GLOW : COLOR_ACCENT);
        senderView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(11.5f));
        senderView.setTypeface(Typeface.DEFAULT_BOLD);
        senderView.setSingleLine(true);
        senderView.setEllipsize(TextUtils.TruncateAt.END);
        bubbleCard.addView(senderView);

        // عرض اقتباس الرد إن وجد
        if (!TextUtils.isEmpty(item.replyToText)) {
            LinearLayout replyBox = new LinearLayout(this);
            replyBox.setOrientation(LinearLayout.VERTICAL);
            replyBox.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_ACCENT, rdp(10), 1));
            replyBox.setPadding(rdp(9), rdp(5), rdp(9), rdp(5));
            addTopMargin(replyBox, 4);

            TextView rSender = new TextView(this);
            rSender.setText(TextUtils.isEmpty(item.replyToSender) ? "رد" : item.replyToSender);
            rSender.setTextColor(COLOR_ACCENT);
            rSender.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(11f));
            rSender.setTypeface(Typeface.DEFAULT_BOLD);
            rSender.setSingleLine(true);

            TextView rBody = new TextView(this);
            rBody.setText(item.replyToText);
            rBody.setTextColor(COLOR_TEXT_SECONDARY);
            rBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(11.5f));
            rBody.setMaxLines(2);
            rBody.setEllipsize(TextUtils.TruncateAt.END);

            replyBox.addView(rSender);
            replyBox.addView(rBody);
            bubbleCard.addView(replyBox);
        }

        LinearLayout bodyAndTimeRow = new LinearLayout(this);
        bodyAndTimeRow.setOrientation(LinearLayout.HORIZONTAL);
        bodyAndTimeRow.setGravity(Gravity.BOTTOM);
        addTopMargin(bodyAndTimeRow, 3);

        TextView msgView = new TextView(this);
        msgView.setText(item.text);
        msgView.setTextColor(COLOR_TEXT_PRIMARY);
        msgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        msgView.setMaxWidth(getMaxBubbleWidthPx());

        TextView metaView = new TextView(this);
        metaView.setText(isOutgoing ? (item.timeText + " ✓✓") : item.timeText);
        metaView.setTextColor(isOutgoing ? COLOR_ACCENT : COLOR_TEXT_SECONDARY);
        metaView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(10.5f));
        metaView.setSingleLine(true);
        LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        metaParams.setMarginStart(rdp(10));
        metaView.setLayoutParams(metaParams);

        bodyAndTimeRow.addView(msgView);
        bodyAndTimeRow.addView(metaView);
        bubbleCard.addView(bodyAndTimeRow);

        View.OnClickListener messageActionClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMessageOptionsDialog(roomTag, item, isOutgoing, currentSenderHandle);
            }
        };
        View.OnLongClickListener messageActionLongClick = new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showMessageOptionsDialog(roomTag, item, isOutgoing, currentSenderHandle);
                return true;
            }
        };

        bubbleCard.setOnClickListener(messageActionClick);
        bubbleCard.setOnLongClickListener(messageActionLongClick);

        messageColumn.addView(bubbleCard);

        if (item.reactions != null && !item.reactions.isEmpty()) {
            LinearLayout reactionsBar = new LinearLayout(this);
            reactionsBar.setOrientation(LinearLayout.HORIZONTAL);
            reactionsBar.setGravity(isOutgoing ? Gravity.END : Gravity.START);
            addTopMargin(reactionsBar, 4);

            for (Map.Entry<String, Integer> entry : item.reactions.entrySet()) {
                if (entry.getValue() == null || entry.getValue() <= 0) continue;
                final String emoji = entry.getKey();
                TextView pill = new TextView(this);
                pill.setText(emoji + " " + entry.getValue());
                pill.setTextColor(COLOR_TEXT_PRIMARY);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(11.5f));
                pill.setTypeface(Typeface.DEFAULT_BOLD);
                pill.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_ACCENT, rdp(12), 1));
                pill.setPadding(rdp(8), rdp(2), rdp(8), rdp(2));
                LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                pillParams.setMarginEnd(rdp(5));
                pill.setLayoutParams(pillParams);
                pill.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        applyReactionToMessage(roomTag, item.id, emoji, currentSenderHandle);
                    }
                });
                reactionsBar.addView(pill);
            }

            if (reactionsBar.getChildCount() > 0) {
                messageColumn.addView(reactionsBar);
            }
        }

        if (isOutgoing) {
            LinearLayout.LayoutParams colParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            colParams.setMarginEnd(rdp(8));
            messageColumn.setLayoutParams(colParams);

            outerRow.addView(messageColumn);
            outerRow.addView(avatarBadge);
        } else {
            LinearLayout.LayoutParams colParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            colParams.setMarginStart(rdp(8));
            messageColumn.setLayoutParams(colParams);

            outerRow.addView(avatarBadge);
            outerRow.addView(messageColumn);
        }

        return outerRow;
    }

    private Bitmap resolveMessageAvatar(String avatarB64, boolean isOutgoing) {
        if (isOutgoing && cachedProfileAvatar != null) {
            return cachedProfileAvatar;
        }
        Bitmap decoded = decodeBase64Bitmap(avatarB64);
        if (decoded != null) {
            return createCircularBitmap(decoded);
        }
        return null;
    }

    private View createMiniAvatarBadge(String senderName, Bitmap circleBmp, boolean isOutgoing) {
        FrameLayout frame = new FrameLayout(this);
        frame.setLayoutParams(new LinearLayout.LayoutParams(rdp(34), rdp(34)));
        frame.setBackground(createCircleDrawable(
                COLOR_SURFACE,
                isOutgoing ? COLOR_ACCENT : COLOR_BORDER,
                2
        ));
        frame.setPadding(rdp(2), rdp(2), rdp(2), rdp(2));

        ImageView img = new ImageView(this);
        img.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);

        TextView letter = new TextView(this);
        letter.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        letter.setGravity(Gravity.CENTER);
        String initial = (!TextUtils.isEmpty(senderName)) ? senderName.trim().substring(0, 1).toUpperCase(Locale.ROOT) : "M";
        letter.setText(initial);
        letter.setTextColor(COLOR_ACCENT);
        letter.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        letter.setTypeface(Typeface.DEFAULT_BOLD);

        if (circleBmp != null) {
            img.setImageBitmap(circleBmp);
            letter.setVisibility(View.GONE);
        } else {
            letter.setVisibility(View.VISIBLE);
        }

        frame.addView(img);
        frame.addView(letter);
        return frame;
    }

    private void styleDarkDialogWindow(AlertDialog dialog) {
        if (dialog == null || dialog.getWindow() == null) return;
        dialog.getWindow().setBackgroundDrawable(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, rdp(20), 2));
        Button posBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        Button negBtn = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        Button neuBtn = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        if (posBtn != null) {
            posBtn.setTextColor(COLOR_ACCENT);
            posBtn.setTypeface(Typeface.DEFAULT_BOLD);
        }
        if (negBtn != null) {
            negBtn.setTextColor(COLOR_TEXT_SECONDARY);
            negBtn.setTypeface(Typeface.DEFAULT_BOLD);
        }
        if (neuBtn != null) {
            neuBtn.setTextColor(COLOR_TEXT_PRIMARY);
            neuBtn.setTypeface(Typeface.DEFAULT_BOLD);
        }
    }

    private void showMessageOptionsDialog(
            final String roomTag,
            final ChatMessageItem item,
            final boolean isOutgoing,
            final String currentSenderHandle
    ) {
        Context ctx = this;
        LinearLayout sheet = new LinearLayout(ctx);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackgroundColor(COLOR_SURFACE);
        sheet.setPadding(rdp(16), rdp(14), rdp(16), rdp(12));

        TextView reactTitle = new TextView(ctx);
        reactTitle.setText("تفاعل بسمايل");
        reactTitle.setTextColor(COLOR_TEXT_SECONDARY);
        reactTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(12.5f));
        reactTitle.setTypeface(Typeface.DEFAULT_BOLD);
        sheet.addView(reactTitle);

        LinearLayout emojiRow = new LinearLayout(ctx);
        emojiRow.setOrientation(LinearLayout.HORIZONTAL);
        emojiRow.setGravity(Gravity.CENTER);
        addTopMargin(emojiRow, 8);

        final AlertDialog[] holder = new AlertDialog[1];

        for (final String emoji : QUICK_REACTIONS) {
            TextView emojiBtn = new TextView(ctx);
            emojiBtn.setText(emoji);
            emojiBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(20f));
            emojiBtn.setGravity(Gravity.CENTER);
            emojiBtn.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, rdp(12), 1));
            emojiBtn.setPadding(rdp(6), rdp(6), rdp(6), rdp(6));
            LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            ep.setMarginEnd(rdp(3));
            ep.setMarginStart(rdp(3));
            emojiBtn.setLayoutParams(ep);
            emojiBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    applyReactionToMessage(roomTag, item.id, emoji, currentSenderHandle);
                    if (holder[0] != null) holder[0].dismiss();
                }
            });
            emojiRow.addView(emojiBtn);
        }
        sheet.addView(emojiRow);

        Button replyBtn = createActionButton("رد على الرسالة", true);
        replyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        LinearLayout.LayoutParams repLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rdp(44));
        repLp.topMargin = rdp(14);
        replyBtn.setLayoutParams(repLp);
        replyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                replyingToMessage = item;
                if (activeReplyPreviewBar != null && activeReplyPreviewText != null) {
                    activeReplyPreviewText.setText("رد على " + item.senderName + ": " + item.text);
                    activeReplyPreviewBar.setVisibility(View.VISIBLE);
                }
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        sheet.addView(replyBtn);

        Button pinBtn = createActionButton("تثبيت الرسالة", false);
        pinBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        LinearLayout.LayoutParams pinLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rdp(44));
        pinLp.topMargin = rdp(8);
        pinBtn.setLayoutParams(pinLp);
        pinBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putString(KEY_PINNED_MSG_PREFIX + getRoomKey(roomTag), item.senderName + ": " + item.text).apply();
                refreshPinnedMessageBanner(roomTag);
                Toast.makeText(MainActivity.this, "تم تثبيت الرسالة", Toast.LENGTH_SHORT).show();
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        sheet.addView(pinBtn);

        Button copyBtn = createActionButton("نسخ الرسالة", false);
        copyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rdp(44));
        copyLp.topMargin = rdp(8);
        copyBtn.setLayoutParams(copyLp);
        copyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cb != null) {
                    cb.setPrimaryClip(ClipData.newPlainText("MadaMessage", item.text));
                    Toast.makeText(MainActivity.this, "تم نسخ الرسالة", Toast.LENGTH_SHORT).show();
                }
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        sheet.addView(copyBtn);

        if (isOutgoing) {
            Button deleteBtn = createActionButton("حذف الرسالة", false);
            deleteBtn.setTextColor(COLOR_ERROR);
            deleteBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
            LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rdp(44));
            delLp.topMargin = rdp(8);
            deleteBtn.setLayoutParams(delLp);
            deleteBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deleteOwnMessage(roomTag, item.id, currentSenderHandle);
                    if (holder[0] != null) holder[0].dismiss();
                }
            });
            sheet.addView(deleteBtn);
        }

        Button closeBtn = createActionButton("إغلاق", false);
        closeBtn.setTextColor(COLOR_TEXT_SECONDARY);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13.5f));
        LinearLayout.LayoutParams clsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rdp(42));
        clsLp.topMargin = rdp(8);
        closeBtn.setLayoutParams(clsLp);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (holder[0] != null) holder[0].dismiss();
            }
        });
        sheet.addView(closeBtn);

        AlertDialog dialog = new AlertDialog.Builder(ctx)
                .setTitle(item.senderName)
                .setView(sheet)
                .create();
        holder[0] = dialog;
        dialog.show();
        styleDarkDialogWindow(dialog);
    }

    private void applyReactionToMessage(final String roomTag, final String messageId, final String emoji, final String currentSenderHandle) {
        List<ChatMessageItem> list = loadLocalRoomMessages(roomTag);
        ChatMessageItem updatedTarget = null;
        for (int i = 0; i < list.size(); i++) {
            ChatMessageItem m = list.get(i);
            if (m.id.equals(messageId)) {
                Map<String, Integer> nextMap = new HashMap<String, Integer>(m.reactions);
                int current = nextMap.containsKey(emoji) && nextMap.get(emoji) != null ? nextMap.get(emoji) : 0;
                if (current > 0) {
                    nextMap.put(emoji, current - 1);
                    if (nextMap.get(emoji) <= 0) nextMap.remove(emoji);
                } else {
                    nextMap.put(emoji, 1);
                }
                updatedTarget = new ChatMessageItem(
                        m.id,
                        m.senderName,
                        m.senderHandle,
                        m.senderAvatarB64,
                        m.text,
                        m.timeText,
                        m.timestamp,
                        nextMap,
                        m.replyToSender,
                        m.replyToText
                );
                list.set(i, updatedTarget);
                break;
            }
        }
        saveLocalRoomMessages(roomTag, list);
        renderRoomMessages(roomTag, list, currentSenderHandle);

        if (isCloudConfigured() && updatedTarget != null) {
            pushMessageToCloud(roomTag, updatedTarget);
        }
    }

    private void deleteOwnMessage(final String roomTag, final String messageId, final String currentSenderHandle) {
        Set<String> deleted = getDeletedMessageIds(roomTag);
        deleted.add(messageId);
        saveDeletedMessageIds(roomTag, deleted);

        List<ChatMessageItem> list = loadLocalRoomMessages(roomTag);
        List<ChatMessageItem> filtered = new ArrayList<ChatMessageItem>();
        for (ChatMessageItem m : list) {
            if (!m.id.equals(messageId)) {
                filtered.add(m);
            }
        }
        saveLocalRoomMessages(roomTag, filtered);
        renderRoomMessages(roomTag, filtered, currentSenderHandle);
        Toast.makeText(this, "تم حذف الرسالة", Toast.LENGTH_SHORT).show();

        if (isCloudConfigured()) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String roomKey = getRoomKey(roomTag);
                        httpDelete(FIREBASE_DB_URL + "/rooms/" + roomKey + "/messages/" + messageId + ".json");
                    } catch (Exception ignored) {
                    }
                }
            }).start();
        }
    }

    private Set<String> getDeletedMessageIds(String roomTag) {
        Set<String> set = new HashSet<String>();
        String raw = prefs.getString(KEY_DELETED_IDS_PREFIX + getRoomKey(roomTag), "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                set.add(arr.optString(i));
            }
        } catch (Exception ignored) {
        }
        return set;
    }

    private void saveDeletedMessageIds(String roomTag, Set<String> ids) {
        JSONArray arr = new JSONArray();
        for (String id : ids) {
            arr.put(id);
        }
        prefs.edit().putString(KEY_DELETED_IDS_PREFIX + getRoomKey(roomTag), arr.toString()).apply();
    }

    // ==================== التخزين المحلي والمزامنة السحابية الحقيقية ====================
    private List<ChatMessageItem> loadLocalRoomMessages(String roomTag) {
        List<ChatMessageItem> list = new ArrayList<ChatMessageItem>();
        String raw = prefs.getString(KEY_LOCAL_MESSAGES_PREFIX + getRoomKey(roomTag), "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Map<String, Integer> rx = parseReactionsJson(o.optJSONObject("reactions"));
                list.add(new ChatMessageItem(
                        o.optString("id", ""),
                        o.optString("senderName", ""),
                        o.optString("senderHandle", ""),
                        o.optString("senderAvatarB64", ""),
                        o.optString("text", ""),
                        o.optString("timeText", ""),
                        o.optLong("timestamp", 0L),
                        rx,
                        o.optString("replyToSender", ""),
                        o.optString("replyToText", "")
                ));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private Map<String, Integer> parseReactionsJson(JSONObject rObj) {
        Map<String, Integer> map = new HashMap<String, Integer>();
        if (rObj == null) return map;
        JSONArray names = rObj.names();
        if (names == null) return map;
        for (int i = 0; i < names.length(); i++) {
            String k = names.optString(i);
            int v = rObj.optInt(k, 0);
            if (!TextUtils.isEmpty(k) && v > 0) {
                map.put(k, v);
            }
        }
        return map;
    }

    private JSONObject reactionsToJson(Map<String, Integer> rx) {
        JSONObject obj = new JSONObject();
        if (rx == null) return obj;
        try {
            for (Map.Entry<String, Integer> e : rx.entrySet()) {
                if (e.getValue() != null && e.getValue() > 0) {
                    obj.put(e.getKey(), e.getValue());
                }
            }
        } catch (Exception ignored) {
        }
        return obj;
    }

    private void saveLocalRoomMessages(String roomTag, List<ChatMessageItem> list) {
        JSONArray arr = new JSONArray();
        try {
            for (ChatMessageItem item : list) {
                JSONObject o = new JSONObject();
                o.put("id", item.id);
                o.put("senderName", item.senderName);
                o.put("senderHandle", item.senderHandle);
                o.put("senderAvatarB64", item.senderAvatarB64);
                o.put("text", item.text);
                o.put("timeText", item.timeText);
                o.put("timestamp", item.timestamp);
                o.put("reactions", reactionsToJson(item.reactions));
                o.put("replyToSender", item.replyToSender);
                o.put("replyToText", item.replyToText);
                arr.put(o);
            }
        } catch (Exception ignored) {
        }
        prefs.edit().putString(KEY_LOCAL_MESSAGES_PREFIX + getRoomKey(roomTag), arr.toString()).apply();
    }

    private void appendMessageToLocalStore(String roomTag, ChatMessageItem newItem) {
        List<ChatMessageItem> existing = loadLocalRoomMessages(roomTag);
        for (ChatMessageItem item : existing) {
            if (!TextUtils.isEmpty(item.id) && item.id.equals(newItem.id)) {
                return;
            }
        }
        existing.add(newItem);
        saveLocalRoomMessages(roomTag, existing);
    }

    private void pushMessageToCloud(final String roomTag, final ChatMessageItem item) {
        if (!isCloudConfigured()) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String roomKey = getRoomKey(roomTag);
                    JSONObject obj = new JSONObject();
                    obj.put("id", item.id);
                    obj.put("senderName", item.senderName);
                    obj.put("senderHandle", item.senderHandle);
                    obj.put("senderAvatarB64", item.senderAvatarB64);
                    obj.put("text", item.text);
                    obj.put("timeText", item.timeText);
                    obj.put("timestamp", item.timestamp);
                    obj.put("reactions", reactionsToJson(item.reactions));
                    obj.put("replyToSender", item.replyToSender);
                    obj.put("replyToText", item.replyToText);
                    httpPutJson(FIREBASE_DB_URL + "/rooms/" + roomKey + "/messages/" + item.id + ".json", obj.toString());
                } catch (Exception ignored) {
                }
            }
        }).start();
    }

    private void pingPresenceAndFetchCloudData() {
        final String devUid = prefs.getString(KEY_DEVICE_UID, "dev_unknown");
        final String currentHandle = prefs.getString(KEY_USERNAME, "@mada_user");
        final String currentRoomKey = activeGlobalRoomTag != null ? getRoomKey(activeGlobalRoomTag) : "hub";
        final String currentRoomTag = activeGlobalRoomTag;

        if (!isCloudConfigured()) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (!isFinishing() && !isDestroyed()) {
                        updateOnlineCountersUI(1, 1, 1);
                    }
                }
            });
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    long now = System.currentTimeMillis();
                    JSONObject presenceObj = new JSONObject();
                    presenceObj.put("handle", currentHandle);
                    presenceObj.put("room", currentRoomKey);
                    presenceObj.put("lastSeen", now);
                    httpPutJson(FIREBASE_DB_URL + "/presence/" + devUid + ".json", presenceObj.toString());

                    String presenceRaw = httpGet(FIREBASE_DB_URL + "/presence.json");
                    int localCount = 0;
                    int iraqCount = 0;
                    int baghdadCount = 0;
                    Set<String> activeDevices = new HashSet<String>();

                    if (presenceRaw != null && !presenceRaw.equals("null") && presenceRaw.trim().startsWith("{")) {
                        JSONObject allPres = new JSONObject(presenceRaw);
                        JSONArray keys = allPres.names();
                        if (keys != null) {
                            for (int i = 0; i < keys.length(); i++) {
                                String k = keys.getString(i);
                                JSONObject p = allPres.optJSONObject(k);
                                if (p != null) {
                                    long seen = p.optLong("lastSeen", 0L);
                                    if (now - seen <= ONLINE_PRESENCE_TTL_MS) {
                                        activeDevices.add(k);
                                        String r = p.optString("room", "");
                                        if ("local_chat".equals(r)) localCount++;
                                        if ("iraq".equals(r)) iraqCount++;
                                        if ("baghdad".equals(r)) baghdadCount++;
                                    }
                                }
                            }
                        }
                    }

                    final int finalLocal = Math.max(localCount, activeDevices.size() > 0 ? 1 : 0);
                    final int finalIraq = Math.max(iraqCount, activeDevices.size() > 0 ? 1 : 0);
                    final int finalBaghdad = Math.max(baghdadCount, activeDevices.size() > 0 ? 1 : 0);

                    List<ChatMessageItem> mergedMessages = null;
                    if (currentRoomTag != null) {
                        Set<String> deletedSet = getDeletedMessageIds(currentRoomTag);
                        String msgsRaw = httpGet(FIREBASE_DB_URL + "/rooms/" + currentRoomKey + "/messages.json");
                        List<ChatMessageItem> localList = loadLocalRoomMessages(currentRoomTag);
                        Map<String, ChatMessageItem> byId = new HashMap<String, ChatMessageItem>();
                        for (ChatMessageItem m : localList) {
                            if (!deletedSet.contains(m.id)) {
                                byId.put(m.id, m);
                            }
                        }
                        if (msgsRaw != null && !msgsRaw.equals("null") && msgsRaw.trim().startsWith("{")) {
                            JSONObject msgsObj = new JSONObject(msgsRaw);
                            JSONArray mKeys = msgsObj.names();
                            if (mKeys != null) {
                                for (int i = 0; i < mKeys.length(); i++) {
                                    String mk = mKeys.getString(i);
                                    JSONObject mo = msgsObj.optJSONObject(mk);
                                    if (mo != null) {
                                        String id = mo.optString("id", mk);
                                        if (deletedSet.contains(id)) continue;
                                        ChatMessageItem cm = new ChatMessageItem(
                                                id,
                                                mo.optString("senderName", ""),
                                                mo.optString("senderHandle", ""),
                                                mo.optString("senderAvatarB64", ""),
                                                mo.optString("text", ""),
                                                mo.optString("timeText", ""),
                                                mo.optLong("timestamp", 0L),
                                                parseReactionsJson(mo.optJSONObject("reactions")),
                                                mo.optString("replyToSender", ""),
                                                mo.optString("replyToText", "")
                                        );
                                        byId.put(id, cm);
                                    }
                                }
                            }
                        }
                        mergedMessages = new ArrayList<ChatMessageItem>(byId.values());
                        Collections.sort(mergedMessages, new Comparator<ChatMessageItem>() {
                            @Override
                            public int compare(ChatMessageItem a, ChatMessageItem b) {
                                return Long.compare(a.timestamp, b.timestamp);
                            }
                        });
                        saveLocalRoomMessages(currentRoomTag, mergedMessages);
                    }

                    final List<ChatMessageItem> finalRoomMsgs = mergedMessages;

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || isDestroyed()) return;
                            updateOnlineCountersUI(finalLocal, finalIraq, finalBaghdad);
                            if (currentRoomTag != null && finalRoomMsgs != null && activeGlobalRoomTag != null && activeGlobalRoomTag.equals(currentRoomTag)) {
                                renderRoomMessages(currentRoomTag, finalRoomMsgs, currentHandle);
                            }
                        }
                    });
                } catch (Exception ignored) {
                }
            }
        }).start();
    }

    private void updateOnlineCountersUI(int localCount, int iraqCount, int baghdadCount) {
        TextView cLocal = hubRoomCounterViews.get("#دردشه محليه");
        if (cLocal != null) cLocal.setText("👥 " + localCount + " متصل");

        TextView cIraq = hubRoomCounterViews.get("#العراق");
        if (cIraq != null) cIraq.setText("👥 " + iraqCount + " متصل");

        TextView cBaghdad = hubRoomCounterViews.get("#بغداد");
        if (cBaghdad != null) cBaghdad.setText("👥 " + baghdadCount + " متصل");

        if (activeRoomOnlineCounterView != null && activeGlobalRoomTag != null) {
            int activeCount = 1;
            if ("#دردشه محليه".equals(activeGlobalRoomTag)) activeCount = localCount;
            else if ("#العراق".equals(activeGlobalRoomTag)) activeCount = iraqCount;
            else if ("#بغداد".equals(activeGlobalRoomTag)) activeCount = baghdadCount;
            activeRoomOnlineCounterView.setText("● " + activeCount + " متصل الآن");
        }
    }

    // ==================== تبويبات التطبيق الرئيسية ====================
    private View buildReelsTabView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(COLOR_BG);
        root.setPadding(rdp(24), rdp(24), rdp(24), rdp(24));
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        TextView iconView = new TextView(this);
        iconView.setText("▶");
        iconView.setTextColor(COLOR_ACCENT);
        iconView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(42f));
        iconView.setGravity(Gravity.CENTER);

        TextView titleView = new TextView(this);
        titleView.setText("الريلز");
        titleView.setTextColor(COLOR_TEXT_PRIMARY);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(20f));
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        addTopMargin(titleView, 10);

        TextView descView = new TextView(this);
        descView.setText("قسم الريلز في منصة Mada");
        descView.setTextColor(COLOR_TEXT_SECONDARY);
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13.5f));
        addTopMargin(descView, 4);

        root.addView(iconView);
        root.addView(titleView);
        root.addView(descView);
        return root;
    }

    private View buildPurchasesEmptyTabView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(COLOR_BG);
        root.setPadding(rdp(24), rdp(24), rdp(24), rdp(24));
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        TextView iconView = new TextView(this);
        iconView.setText("🛍");
        iconView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(42f));
        iconView.setGravity(Gravity.CENTER);

        TextView titleView = new TextView(this);
        titleView.setText("المشتريات");
        titleView.setTextColor(COLOR_TEXT_PRIMARY);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(20f));
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        addTopMargin(titleView, 10);

        TextView descView = new TextView(this);
        descView.setText("لا توجد مشتريات حالياً");
        descView.setTextColor(COLOR_TEXT_SECONDARY);
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13.5f));
        addTopMargin(descView, 4);

        root.addView(iconView);
        root.addView(titleView);
        root.addView(descView);
        return root;
    }

    // ==================== الملف الشخصي وشاشة تعديل الملف الشخصي المستقلة ====================
    private View buildProfileTabView() {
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
        content.setPadding(rdp(20), getTopSafePaddingPx() + rdp(6), rdp(20), rdp(24));

        LinearLayout headerCard = new LinearLayout(this);
        headerCard.setOrientation(LinearLayout.VERTICAL);
        headerCard.setGravity(Gravity.CENTER_HORIZONTAL);
        headerCard.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, rdp(20), 1));
        headerCard.setPadding(rdp(18), rdp(22), rdp(18), rdp(20));
        headerCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        FrameLayout avatarFrame = new FrameLayout(this);
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(rdp(116), rdp(116));
        avatarFrame.setLayoutParams(avatarParams);
        avatarFrame.setBackground(createCircleDrawable(COLOR_INPUT_BG, COLOR_ACCENT, 3));
        avatarFrame.setPadding(rdp(4), rdp(4), rdp(4), rdp(4));

        ImageView profImg = new ImageView(this);
        profImg.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        profImg.setScaleType(ImageView.ScaleType.CENTER_CROP);

        TextView profFallback = new TextView(this);
        profFallback.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        profFallback.setGravity(Gravity.CENTER);
        String disp = getCurrentDisplayName();
        profFallback.setText(!TextUtils.isEmpty(disp) ? disp.trim().substring(0, 1).toUpperCase(Locale.ROOT) : "M");
        profFallback.setTextColor(COLOR_ACCENT);
        profFallback.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(34f));
        profFallback.setTypeface(Typeface.DEFAULT_BOLD);

        if (cachedProfileAvatar != null) {
            profImg.setImageBitmap(cachedProfileAvatar);
            profFallback.setVisibility(View.GONE);
        } else {
            profFallback.setVisibility(View.VISIBLE);
        }

        avatarFrame.addView(profImg);
        avatarFrame.addView(profFallback);
        avatarFrame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isEditingProfileScreen = true;
                switchMainTab(TAB_PROFILE);
            }
        });
        headerCard.addView(avatarFrame);

        TextView fullNameView = new TextView(this);
        fullNameView.setText(disp);
        fullNameView.setTextColor(COLOR_TEXT_PRIMARY);
        fullNameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(21f));
        fullNameView.setTypeface(Typeface.DEFAULT_BOLD);
        fullNameView.setGravity(Gravity.CENTER);
        addTopMargin(fullNameView, 12);
        headerCard.addView(fullNameView);

        TextView handleView = new TextView(this);
        handleView.setText(prefs.getString(KEY_USERNAME, "@mada_user") + " • متصل");
        handleView.setTextColor(COLOR_SUCCESS);
        handleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13.5f));
        handleView.setTypeface(Typeface.DEFAULT_BOLD);
        handleView.setGravity(Gravity.CENTER);
        addTopMargin(handleView, 4);
        headerCard.addView(handleView);

        String savedBio = prefs.getString(KEY_BIO, "").trim();
        if (!TextUtils.isEmpty(savedBio)) {
            TextView bioView = new TextView(this);
            bioView.setText(savedBio);
            bioView.setTextColor(COLOR_TEXT_SECONDARY);
            bioView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
            bioView.setGravity(Gravity.CENTER);
            addTopMargin(bioView, 6);
            headerCard.addView(bioView);
        }

        Button editProfileBtn = createActionButton("تعديل الملف الشخصي", true);
        editProfileBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                rdp(48)
        );
        editLp.topMargin = rdp(16);
        editProfileBtn.setLayoutParams(editLp);
        editProfileBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isEditingProfileScreen = true;
                switchMainTab(TAB_PROFILE);
            }
        });
        headerCard.addView(editProfileBtn);

        content.addView(headerCard);

        // قسم معلومات الحساب بدون سطر المزامنة السحابية
        LinearLayout infoCard = new LinearLayout(this);
        infoCard.setOrientation(LinearLayout.VERTICAL);
        infoCard.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, rdp(18), 1));
        infoCard.setPadding(rdp(16), rdp(14), rdp(16), rdp(14));
        addTopMargin(infoCard, 16);

        TextView sectionHdr = new TextView(this);
        sectionHdr.setText("معلومات الحساب");
        sectionHdr.setTextColor(COLOR_ACCENT);
        sectionHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        sectionHdr.setTypeface(Typeface.DEFAULT_BOLD);
        infoCard.addView(sectionHdr);

        infoCard.addView(createProfileInfoRow("البريد الإلكتروني", prefs.getString(KEY_EMAIL, "-")));
        infoCard.addView(createProfileInfoRow("اسم المستخدم", prefs.getString(KEY_USERNAME, "@mada_user")));
        infoCard.addView(createProfileInfoRow("الجنس", prefs.getString(KEY_GENDER, "-")));
        int savedAge = prefs.getInt(KEY_AGE, 0);
        infoCard.addView(createProfileInfoRow("العمر", savedAge > 0 ? String.valueOf(savedAge) : "-"));

        content.addView(infoCard);

        Button logoutBtn = createActionButton("تسجيل الخروج", false);
        LinearLayout.LayoutParams logoutParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                rdp(48)
        );
        logoutParams.setMargins(0, rdp(20), 0, 0);
        logoutBtn.setLayoutParams(logoutParams);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply();
                activeGlobalRoomTag = null;
                replyingToMessage = null;
                showWelcomeScreen();
            }
        });
        content.addView(logoutBtn);

        scroll.addView(content);
        return scroll;
    }

    private View buildFullEditProfileView() {
        pendingEditCircularBitmap = cachedProfileAvatar;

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
        topBar.setBackgroundColor(COLOR_SURFACE);
        topBar.setPadding(rdp(12), getTopSafePaddingPx() + rdp(4), rdp(12), rdp(12));

        TextView backBtn = new TextView(this);
        backBtn.setText("→ رجوع");
        backBtn.setTextColor(COLOR_ACCENT);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13.5f));
        backBtn.setTypeface(Typeface.DEFAULT_BOLD);
        backBtn.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, rdp(12), 1));
        backBtn.setPadding(rdp(12), rdp(6), rdp(12), rdp(6));
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isEditingProfileScreen = false;
                switchMainTab(TAB_PROFILE);
            }
        });

        TextView pageTitle = new TextView(this);
        pageTitle.setText("تعديل الملف الشخصي");
        pageTitle.setTextColor(COLOR_TEXT_PRIMARY);
        pageTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(17f));
        pageTitle.setTypeface(Typeface.DEFAULT_BOLD);
        pageTitle.setGravity(Gravity.CENTER);
        pageTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        View balanceSpacer = new View(this);
        balanceSpacer.setLayoutParams(new LinearLayout.LayoutParams(rdp(68), dp(1)));

        topBar.addView(backBtn);
        topBar.addView(pageTitle);
        topBar.addView(balanceSpacer);
        root.addView(topBar);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(rdp(20), rdp(22), rdp(20), getBottomSafePaddingPx() + rdp(16));

        FrameLayout avContainer = new FrameLayout(this);
        avContainer.setLayoutParams(new LinearLayout.LayoutParams(rdp(126), rdp(126)));

        FrameLayout avFrame = new FrameLayout(this);
        avFrame.setLayoutParams(new FrameLayout.LayoutParams(rdp(120), rdp(120), Gravity.CENTER));
        avFrame.setBackground(createCircleDrawable(COLOR_SURFACE, COLOR_ACCENT, 3));
        avFrame.setPadding(rdp(4), rdp(4), rdp(4), rdp(4));

        editProfileAvatarView = new ImageView(this);
        editProfileAvatarView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        editProfileAvatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        editProfileAvatarFallback = new TextView(this);
        editProfileAvatarFallback.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        editProfileAvatarFallback.setGravity(Gravity.CENTER);
        editProfileAvatarFallback.setText("صورة");
        editProfileAvatarFallback.setTextColor(COLOR_ACCENT);
        editProfileAvatarFallback.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        editProfileAvatarFallback.setTypeface(Typeface.DEFAULT_BOLD);

        if (pendingEditCircularBitmap != null) {
            editProfileAvatarView.setImageBitmap(pendingEditCircularBitmap);
            editProfileAvatarFallback.setVisibility(View.GONE);
        } else {
            editProfileAvatarFallback.setVisibility(View.VISIBLE);
        }

        avFrame.addView(editProfileAvatarView);
        avFrame.addView(editProfileAvatarFallback);

        TextView cameraBadge = new TextView(this);
        cameraBadge.setText("📷");
        cameraBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(15f));
        cameraBadge.setGravity(Gravity.CENTER);
        cameraBadge.setBackground(createCircleDrawable(COLOR_ACCENT, COLOR_BG, 2));
        FrameLayout.LayoutParams camLp = new FrameLayout.LayoutParams(rdp(36), rdp(36));
        camLp.gravity = Gravity.BOTTOM | Gravity.END;
        cameraBadge.setLayoutParams(camLp);

        avContainer.addView(avFrame);
        avContainer.addView(cameraBadge);

        View.OnClickListener pickEditPhoto = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker(PICK_PROFILE_EDIT_IMAGE_REQUEST);
            }
        };
        avContainer.setOnClickListener(pickEditPhoto);
        box.addView(avContainer);

        TextView changePhotoHint = new TextView(this);
        changePhotoHint.setText("اضغط لتغيير الصورة الشخصية");
        changePhotoHint.setTextColor(COLOR_ACCENT);
        changePhotoHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(12.5f));
        changePhotoHint.setTypeface(Typeface.DEFAULT_BOLD);
        addTopMargin(changePhotoHint, 8);
        changePhotoHint.setOnClickListener(pickEditPhoto);
        box.addView(changePhotoHint);

        LinearLayout formCard = new LinearLayout(this);
        formCard.setOrientation(LinearLayout.VERTICAL);
        formCard.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, rdp(18), 1));
        formCard.setPadding(rdp(16), rdp(18), rdp(16), rdp(18));
        addTopMargin(formCard, 20);

        LinearLayout fNameBox = createLabeledInputBlock("الاسم الأول", "الاسم الأول", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, false);
        final EditText fNameEt = (EditText) fNameBox.getTag();
        fNameEt.setText(prefs.getString(KEY_FIRST_NAME, ""));
        formCard.addView(fNameBox);

        LinearLayout lNameBox = createLabeledInputBlock("الاسم الثاني", "الاسم الثاني", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, false);
        addTopMargin(lNameBox, 12);
        final EditText lNameEt = (EditText) lNameBox.getTag();
        lNameEt.setText(prefs.getString(KEY_LAST_NAME, ""));
        formCard.addView(lNameBox);

        LinearLayout userBox = createLabeledInputBlock("اسم المستخدم", "@username", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, false);
        addTopMargin(userBox, 12);
        final EditText userEt = (EditText) userBox.getTag();
        String currentHandle = prefs.getString(KEY_USERNAME, "@mada_user").replace("@", "");
        userEt.setText(currentHandle);
        formCard.addView(userBox);

        LinearLayout bioBox = createLabeledInputBlock("النبذة التعريفية (Bio)", "اكتب نبذة قصيرة عنك...", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, false);
        addTopMargin(bioBox, 12);
        final EditText bioEt = (EditText) bioBox.getTag();
        bioEt.setText(prefs.getString(KEY_BIO, ""));
        formCard.addView(bioBox);

        LinearLayout mailBox = createLabeledInputBlock("البريد الإلكتروني", "name@example.com", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, false);
        addTopMargin(mailBox, 12);
        final EditText mailEt = (EditText) mailBox.getTag();
        mailEt.setText(prefs.getString(KEY_EMAIL, ""));
        formCard.addView(mailBox);

        box.addView(formCard);

        Button saveBtn = createActionButton("حفظ التعديلات", true);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                rdp(52)
        );
        saveLp.topMargin = rdp(22);
        saveBtn.setLayoutParams(saveLp);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newFirst = fNameEt.getText().toString().trim();
                String newLast = lNameEt.getText().toString().trim();
                String cleanHandle = userEt.getText().toString().replace("@", "").trim().toLowerCase(Locale.ROOT);
                String newBio = bioEt.getText().toString().trim();
                String newEmail = mailEt.getText().toString().trim().toLowerCase(Locale.ROOT);

                if (newFirst.isEmpty() && newLast.isEmpty()) {
                    Toast.makeText(MainActivity.this, "يرجى إدخال الاسم", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (cleanHandle.length() < 3) {
                    userEt.setError("اسم المستخدم يجب أن يكون 3 أحرف على الأقل");
                    userEt.requestFocus();
                    return;
                }
                if (newEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                    mailEt.setError("يرجى إدخال بريد إلكتروني صحيح");
                    mailEt.requestFocus();
                    return;
                }

                String formattedHandle = "@" + cleanHandle;
                String avatarB64 = prefs.getString(KEY_AVATAR_B64, "");
                if (pendingEditCircularBitmap != null) {
                    cachedProfileAvatar = createCircularBitmap(pendingEditCircularBitmap);
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    cachedProfileAvatar.compress(Bitmap.CompressFormat.PNG, 85, baos);
                    avatarB64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
                }

                prefs.edit()
                        .putString(KEY_FIRST_NAME, newFirst)
                        .putString(KEY_LAST_NAME, newLast)
                        .putString(KEY_USERNAME, formattedHandle)
                        .putString(KEY_BIO, newBio)
                        .putString(KEY_EMAIL, newEmail)
                        .putString(KEY_AVATAR_B64, avatarB64)
                        .apply();

                uploadAccountToCloud(
                        newFirst,
                        newLast,
                        formattedHandle,
                        newEmail,
                        prefs.getString(KEY_PASSWORD, ""),
                        prefs.getString(KEY_GENDER, ""),
                        prefs.getInt(KEY_AGE, 0),
                        avatarB64
                );

                isEditingProfileScreen = false;
                Toast.makeText(MainActivity.this, "تم حفظ تعديلات الملف الشخصي بنجاح", Toast.LENGTH_SHORT).show();
                switchMainTab(TAB_PROFILE);
            }
        });
        box.addView(saveBtn);

        scroll.addView(box);
        root.addView(scroll);
        return root;
    }

    private LinearLayout createProfileInfoRow(String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, rdp(9), 0, rdp(9));

        TextView lbl = new TextView(this);
        lbl.setText(label);
        lbl.setTextColor(COLOR_TEXT_SECONDARY);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        lbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView val = new TextView(this);
        val.setText(TextUtils.isEmpty(value) ? "-" : value);
        val.setTextColor(COLOR_TEXT_PRIMARY);
        val.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13.5f));
        val.setTypeface(Typeface.DEFAULT_BOLD);
        val.setSingleLine(true);
        val.setEllipsize(TextUtils.TruncateAt.END);

        row.addView(lbl);
        row.addView(val);
        return row;
    }

    private View buildRoomsTabView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(COLOR_BG);
        root.setPadding(rdp(24), rdp(24), rdp(24), rdp(24));
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        TextView iconView = new TextView(this);
        iconView.setText("🎙");
        iconView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(42f));
        iconView.setGravity(Gravity.CENTER);

        TextView titleView = new TextView(this);
        titleView.setText("الرومات الصوتية");
        titleView.setTextColor(COLOR_TEXT_PRIMARY);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(20f));
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        addTopMargin(titleView, 10);

        TextView descView = new TextView(this);
        descView.setText("الرومات الصوتية قيد التطوير في منصة Mada");
        descView.setTextColor(COLOR_TEXT_SECONDARY);
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13.5f));
        addTopMargin(descView, 4);

        root.addView(iconView);
        root.addView(titleView);
        root.addView(descView);
        return root;
    }

    // ==================== اختيار الصور ومعالجتها الدائرية ====================
    private void openImagePicker(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ((requestCode == PICK_IMAGE_REQUEST || requestCode == PICK_PROFILE_EDIT_IMAGE_REQUEST)
                && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                Bitmap original = BitmapFactory.decodeStream(inputStream);
                if (inputStream != null) inputStream.close();
                if (original != null) {
                    Bitmap circular = createCircularBitmap(original);
                    if (requestCode == PICK_IMAGE_REQUEST) {
                        selectedCircularBitmap = circular;
                        if (avatarImageView != null) {
                            avatarImageView.setImageBitmap(selectedCircularBitmap);
                        }
                        if (avatarHintView != null) {
                            avatarHintView.setVisibility(View.GONE);
                        }
                    } else if (requestCode == PICK_PROFILE_EDIT_IMAGE_REQUEST) {
                        pendingEditCircularBitmap = circular;
                        if (editProfileAvatarView != null) {
                            editProfileAvatarView.setImageBitmap(pendingEditCircularBitmap);
                        }
                        if (editProfileAvatarFallback != null) {
                            editProfileAvatarFallback.setVisibility(View.GONE);
                        }
                    }
                }
            } catch (Exception e) {
                Toast.makeText(this, "تعذر تحميل الصورة المختارة", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private Bitmap createCircularBitmap(Bitmap source) {
        int size = Math.min(source.getWidth(), source.getHeight());
        int x = (source.getWidth() - size) / 2;
        int y = (source.getHeight() - size) / 2;
        Bitmap square = Bitmap.createBitmap(source, x, y, size, size);

        int outSize = 360;
        Bitmap scaled = Bitmap.createScaledBitmap(square, outSize, outSize, true);
        Bitmap output = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(output);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        BitmapShader shader = new BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        paint.setShader(shader);

        float radius = outSize / 2f;
        canvas.drawCircle(radius, radius, radius, paint);
        return output;
    }

    private Bitmap decodeBase64Bitmap(String b64) {
        if (TextUtils.isEmpty(b64)) return null;
        try {
            byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== أدوات الشبكة لـ Firebase Realtime Database ====================
    private String encodeFirebaseKey(String rawKey) {
        if (rawKey == null) return "unknown";
        String clean = rawKey.trim().toLowerCase(Locale.ROOT)
                .replace(".", "_")
                .replace("$", "_")
                .replace("#", "_")
                .replace("[", "_")
                .replace("]", "_")
                .replace("/", "_");
        try {
            return URLEncoder.encode(clean, "UTF-8");
        } catch (Exception e) {
            return clean;
        }
    }

    private String httpGet(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);

            int code = conn.getResponseCode();
            InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            if (is == null) return null;

            BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            return sb.toString();
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private boolean httpPutJson(String urlStr, String jsonBody) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setDoOutput(true);

            OutputStream os = conn.getOutputStream();
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            os.flush();
            os.close();

            int code = conn.getResponseCode();
            return code >= 200 && code < 300;
        } catch (Exception e) {
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private boolean httpDelete(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            int code = conn.getResponseCode();
            return code >= 200 && code < 300;
        } catch (Exception e) {
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // ==================== أيقونة عين متجهة احترافية لكلمة المرور ====================
    private Drawable createPasswordEyeDrawable(final boolean passwordVisible) {
        return new Drawable() {
            @Override
            public void draw(Canvas canvas) {
                Rect bounds = getBounds();
                int w = bounds.width();
                int h = bounds.height();
                if (w <= 0 || h <= 0) return;

                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(2f, Math.min(w, h) * 0.085f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(passwordVisible ? COLOR_ACCENT : COLOR_TEXT_SECONDARY);

                float cx = w * 0.5f;
                float cy = h * 0.5f;
                float eyeHalfW = w * 0.34f;
                float eyeHalfH = h * 0.19f;

                Path eyePath = new Path();
                eyePath.moveTo(cx - eyeHalfW, cy);
                eyePath.quadTo(cx, cy - eyeHalfH * 1.45f, cx + eyeHalfW, cy);
                eyePath.quadTo(cx, cy + eyeHalfH * 1.45f, cx - eyeHalfW, cy);
                eyePath.close();
                canvas.drawPath(eyePath, paint);

                Paint pupilPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                pupilPaint.setStyle(Paint.Style.FILL);
                pupilPaint.setColor(passwordVisible ? COLOR_ACCENT : COLOR_TEXT_SECONDARY);
                canvas.drawCircle(cx, cy, Math.min(w, h) * 0.085f, pupilPaint);

                if (!passwordVisible) {
                    canvas.drawLine(cx - eyeHalfW * 0.85f, cy + eyeHalfH * 1.25f, cx + eyeHalfW * 0.85f, cy - eyeHalfH * 1.25f, paint);
                }
            }

            @Override
            public void setAlpha(int alpha) {}

            @Override
            public void setColorFilter(ColorFilter colorFilter) {}

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };
    }

    // ==================== أدوات بناء الواجهات وحقول كلمة المرور مع زر الإظهار والإخفاء ====================
    private LinearLayout createLabeledInputBlock(String label, String hint, int inputType, boolean isPassword) {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);

        TextView lbl = new TextView(this);
        lbl.setText(label);
        lbl.setTextColor(COLOR_TEXT_PRIMARY);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13f));
        lbl.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lblParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lblParams.setMargins(0, 0, 0, rdp(6));
        lbl.setLayoutParams(lblParams);
        block.addView(lbl);

        if (isPassword) {
            LinearLayout fieldContainer = new LinearLayout(this);
            fieldContainer.setOrientation(LinearLayout.HORIZONTAL);
            fieldContainer.setGravity(Gravity.CENTER_VERTICAL);
            fieldContainer.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, rdp(14), 2));
            fieldContainer.setPadding(rdp(12), rdp(4), rdp(8), rdp(4));
            fieldContainer.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    rdp(48)
            ));

            final EditText input = new EditText(this);
            input.setHint(hint);
            input.setHintTextColor(COLOR_TEXT_SECONDARY);
            input.setTextColor(COLOR_TEXT_PRIMARY);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            input.setTransformationMethod(PasswordTransformationMethod.getInstance());
            input.setTypeface(Typeface.DEFAULT);
            input.setSingleLine(true);
            input.setBackgroundColor(Color.TRANSPARENT);
            input.setPadding(rdp(4), rdp(6), rdp(6), rdp(6));
            input.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

            final ImageView toggleEyeBtn = new ImageView(this);
            toggleEyeBtn.setLayoutParams(new LinearLayout.LayoutParams(rdp(38), rdp(38)));
            toggleEyeBtn.setPadding(rdp(6), rdp(6), rdp(6), rdp(6));
            toggleEyeBtn.setImageDrawable(createPasswordEyeDrawable(false));
            toggleEyeBtn.setTag(Boolean.FALSE);

            toggleEyeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean visible = Boolean.TRUE.equals(toggleEyeBtn.getTag());
                    int selStart = input.getSelectionStart();
                    int selEnd = input.getSelectionEnd();
                    if (!visible) {
                        input.setTransformationMethod(SingleLineTransformationMethod.getInstance());
                        toggleEyeBtn.setImageDrawable(createPasswordEyeDrawable(true));
                        toggleEyeBtn.setTag(Boolean.TRUE);
                    } else {
                        input.setTransformationMethod(PasswordTransformationMethod.getInstance());
                        toggleEyeBtn.setImageDrawable(createPasswordEyeDrawable(false));
                        toggleEyeBtn.setTag(Boolean.FALSE);
                    }
                    input.setTypeface(Typeface.DEFAULT);
                    if (selStart >= 0 && selEnd >= selStart) {
                        input.setSelection(selStart, selEnd);
                    }
                }
            });

            fieldContainer.addView(input);
            fieldContainer.addView(toggleEyeBtn);
            block.addView(fieldContainer);
            block.setTag(input);
            return block;
        }

        final EditText input = new EditText(this);
        input.setHint(hint);
        input.setHintTextColor(COLOR_TEXT_SECONDARY);
        input.setTextColor(COLOR_TEXT_PRIMARY);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        input.setInputType(inputType);
        input.setSingleLine(true);
        input.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, rdp(14), 2));
        input.setPadding(rdp(14), rdp(12), rdp(14), rdp(12));
        input.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                rdp(48)
        ));

        block.addView(input);
        block.setTag(input);
        return block;
    }

    private LinearLayout createPasswordFieldWithToggle(String hint) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);
        container.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, rdp(12), 2));
        container.setPadding(rdp(10), rdp(4), rdp(6), rdp(4));
        container.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rdp(46)));

        final EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(COLOR_TEXT_SECONDARY);
        et.setTextColor(COLOR_TEXT_PRIMARY);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(13.5f));
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        et.setTransformationMethod(PasswordTransformationMethod.getInstance());
        et.setSingleLine(true);
        et.setBackgroundColor(Color.TRANSPARENT);
        et.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        final ImageView eye = new ImageView(this);
        eye.setLayoutParams(new LinearLayout.LayoutParams(rdp(36), rdp(36)));
        eye.setPadding(rdp(6), rdp(6), rdp(6), rdp(6));
        eye.setImageDrawable(createPasswordEyeDrawable(false));
        eye.setTag(Boolean.FALSE);
        eye.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean vis = Boolean.TRUE.equals(eye.getTag());
                if (!vis) {
                    et.setTransformationMethod(SingleLineTransformationMethod.getInstance());
                    eye.setImageDrawable(createPasswordEyeDrawable(true));
                    eye.setTag(Boolean.TRUE);
                } else {
                    et.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    eye.setImageDrawable(createPasswordEyeDrawable(false));
                    eye.setTag(Boolean.FALSE);
                }
            }
        });

        container.addView(et);
        container.addView(eye);
        container.setTag(et);
        return container;
    }

    private TextView createSelectableChip(String text) {
        TextView chip = new TextView(this);
        chip.setText(text);
        chip.setGravity(Gravity.CENTER);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(14f));
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        styleChip(chip, false);
        return chip;
    }

    private void styleChip(TextView chip, boolean selected) {
        if (selected) {
            chip.setBackground(createCardDrawable(COLOR_ACCENT, COLOR_ACCENT, rdp(14), 2));
            chip.setTextColor(COLOR_ON_ACCENT);
        } else {
            chip.setBackground(createCardDrawable(COLOR_INPUT_BG, COLOR_BORDER, rdp(14), 2));
            chip.setTextColor(COLOR_TEXT_PRIMARY);
        }
    }

    private Button createActionButton(String text, boolean primary) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, rsp(15.5f));
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        if (primary) {
            btn.setBackground(createCardDrawable(COLOR_ACCENT, COLOR_ACCENT, rdp(15), 0));
            btn.setTextColor(COLOR_ON_ACCENT);
        } else {
            btn.setBackground(createCardDrawable(COLOR_SURFACE, COLOR_BORDER, rdp(15), 2));
            btn.setTextColor(COLOR_TEXT_PRIMARY);
        }
        return btn;
    }

    private GradientDrawable createCardDrawable(int fillColor, int strokeColor, int radiusPx, int strokeWidthDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(radiusPx);
        if (strokeWidthDp > 0) {
            gd.setStroke(dp(strokeWidthDp), strokeColor);
        }
        return gd;
    }

    private Drawable createGlowCardDrawable(final int fillColor, final int glowColor, final int radiusPx, final int strokeWidthDp) {
        return new Drawable() {
            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                if (b.width() <= 0 || b.height() <= 0) return;

                float pad = dp(4);
                RectF rf = new RectF(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);

                Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                glowPaint.setStyle(Paint.Style.STROKE);
                glowPaint.setStrokeWidth(dp(4));
                glowPaint.setColor(Color.argb(65, Color.red(glowColor), Color.green(glowColor), Color.blue(glowColor)));
                canvas.drawRoundRect(rf, radiusPx, radiusPx, glowPaint);

                Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                fillPaint.setStyle(Paint.Style.FILL);
                fillPaint.setColor(fillColor);
                canvas.drawRoundRect(rf, radiusPx, radiusPx, fillPaint);

                if (strokeWidthDp > 0) {
                    Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                    borderPaint.setStyle(Paint.Style.STROKE);
                    borderPaint.setStrokeWidth(dp(strokeWidthDp));
                    borderPaint.setColor(glowColor);
                    canvas.drawRoundRect(rf, radiusPx, radiusPx, borderPaint);
                }
            }

            @Override
            public void setAlpha(int alpha) {}

            @Override
            public void setColorFilter(ColorFilter colorFilter) {}

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };
    }

    private GradientDrawable createCircleDrawable(int fillColor, int strokeColor, int strokeWidthDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(fillColor);
        if (strokeWidthDp > 0) {
            gd.setStroke(dp(strokeWidthDp), strokeColor);
        }
        return gd;
    }

    private void addTopMargin(View view, int marginDp) {
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) lp).topMargin = rdp(marginDp);
            view.setLayoutParams(lp);
        } else if (lp instanceof RelativeLayout.LayoutParams) {
            ((RelativeLayout.LayoutParams) lp).topMargin = rdp(marginDp);
            view.setLayoutParams(lp);
        }
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        );
    }

    // ==================== ربط شريط الرسائل مع الكيبورد نظيفاً دون إزاحة خاطئة ====================
    private void bindTelegramKeyboardComposer(final View rootView, final View composerView, final ScrollView messagesScroll) {
        if (rootView == null || composerView == null) return;

        getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                        | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        );

        composerView.setTranslationY(0f);

        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            private int previousKeyboardVisible = -1;

            @Override
            public void onGlobalLayout() {
                if (isFinishing() || isDestroyed()) return;
                Rect rect = new Rect();
                rootView.getWindowVisibleDisplayFrame(rect);

                int screenHeight = rootView.getRootView().getHeight();
                int keyboardHeight = Math.max(0, screenHeight - rect.bottom);
                int isKeyboardOpen = keyboardHeight > dp(120) ? 1 : 0;

                if (isKeyboardOpen != previousKeyboardVisible) {
                    previousKeyboardVisible = isKeyboardOpen;
                    composerView.setTranslationY(0f);
                    if (messagesScroll != null) {
                        messagesScroll.post(new Runnable() {
                            @Override
                            public void run() {
                                if (!isFinishing() && !isDestroyed() && messagesScroll != null) {
                                    messagesScroll.fullScroll(View.FOCUS_DOWN);
                                }
                            }
                        });
                    }
                }
            }
        });
    }

    private View madaLocateComposerBar(View view) {
        if (view == null) return null;
        if ("MADA_COMPOSER_BAR".equals(view.getTag())) {
            return view;
        }
        if (view instanceof LinearLayout) {
            LinearLayout row = (LinearLayout) view;
            if (row.getOrientation() == LinearLayout.HORIZONTAL && row.getChildCount() >= 2) {
                boolean hasEdit = false;
                boolean hasAction = false;
                for (int i = 0; i < row.getChildCount(); i++) {
                    View child = row.getChildAt(i);
                    if (child instanceof EditText) hasEdit = true;
                    if (child instanceof Button || child instanceof ImageButton || child instanceof TextView) {
                        if (!(child instanceof EditText)) hasAction = true;
                    }
                }
                if (hasEdit && hasAction) {
                    return row;
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = madaLocateComposerBar(group.getChildAt(i));
                if (match != null) return match;
            }
        }
        return null;
    }

    private void attachTelegramComposerToActiveRoom() {
        if (activeMainTab != TAB_CHATS || activeGlobalRoomTag == null) return;
        final View rootView = mainTabContentContainer != null
                ? mainTabContentContainer.getChildAt(0)
                : getWindow().getDecorView().findViewById(android.R.id.content);
        if (rootView == null) return;

        View composer = madaLocateComposerBar(rootView);
        if (composer != null) {
            bindTelegramKeyboardComposer(rootView, composer, activeMessagesScrollView);
        }
    }
}
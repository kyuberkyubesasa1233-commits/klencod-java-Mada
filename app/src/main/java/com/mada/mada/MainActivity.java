package com.mada.mada;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "mada_chat_prefs";
    private static final String KEY_USERS = "users_json";
    private static final String KEY_CURRENT_USER = "current_user_json";
    private static final String KEY_MESSAGES_PREFIX = "messages_room_";

    private static final int TAB_CHATS = 0;
    private static final int TAB_EXPLORE = 1;
    private static final int TAB_PROFILE = 2;

    private static final long BACK_EXIT_WINDOW_MS = 2000L;

    private SharedPreferences prefs;
    private FrameLayout screenContainer;
    private FrameLayout mainTabContentContainer;
    private ScrollView activeMessagesScrollView;

    private int activeMainTab = TAB_CHATS;
    private String activeGlobalRoomTag = null;
    private long lastBackPressedMillis = 0L;

    private LinearLayout navChatsBtn;
    private LinearLayout navExploreBtn;
    private LinearLayout navProfileBtn;

    private final String[][] DEFAULT_ROOMS = new String[][]{
            {"general", "الغرفة العامة • الكل", "دردشة مفتوحة لجميع الأعضاء المتصلين الآن"},
            {"najaf", "ديوانية النجف والأحبة", "سوالف، ترحيب، وأخبار أهلنا الطيبين"},
            {"tech", "التقنية والبرمجة", "مناقشة التطبيقات، الألعاب، وتطوير الأندرويد"},
            {"poetry", "الشعر الشعبي والأبوذية", "مساحة خاصة للأبوذية والدارمي والكلام الجميل"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                        | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        );

        screenContainer = new FrameLayout(this);
        screenContainer.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        screenContainer.setBackgroundColor(Color.parseColor("#0B101B"));
        setContentView(screenContainer);

        if (isLoggedInNow()) {
            showMainAppShell();
        } else {
            showWelcomeScreen();
        }
    }

    private boolean isLoggedInNow() {
        String userJson = prefs.getString(KEY_CURRENT_USER, null);
        return !TextUtils.isEmpty(userJson);
    }

    private JSONObject getCurrentUser() {
        try {
            String raw = prefs.getString(KEY_CURRENT_USER, null);
            if (!TextUtils.isEmpty(raw)) {
                return new JSONObject(raw);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void showWelcomeScreen() {
        screenContainer.removeAllViews();
        activeGlobalRoomTag = null;

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(36), dp(24), dp(36));

        TextView badge = new TextView(this);
        badge.setText("MADA CHAT");
        badge.setTextColor(Color.parseColor("#38BDF8"));
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setPadding(dp(14), dp(6), dp(14), dp(6));
        badge.setBackground(makeRoundedBg("#1E293B", "#38BDF8", 20, 1));
        root.addView(badge);

        TextView title = new TextView(this);
        title.setText("أهلاً بك في مدى شات");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(18);
        root.addView(title, titleLp);

        TextView sub = new TextView(this);
        sub.setText("تواصل مباشر، غرف دردشة مفتوحة، وتجربة سريعة بتصميم عصري.");
        sub.setTextColor(Color.parseColor("#94A3B8"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(10);
        subLp.bottomMargin = dp(32);
        root.addView(sub, subLp);

        Button loginBtn = createPrimaryButton("تسجيل الدخول", "#2563EB");
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoginScreen();
            }
        });
        root.addView(loginBtn);

        Button registerBtn = createPrimaryButton("إنشاء حساب جديد", "#1E293B");
        registerBtn.setBackground(makeRoundedBg("#1E293B", "#334155", 14, 1));
        LinearLayout.LayoutParams regLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        regLp.topMargin = dp(14);
        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showRegisterScreen();
            }
        });
        root.addView(registerBtn, regLp);

        scroll.addView(root);
        screenContainer.addView(scroll);
    }

    private void showLoginScreen() {
        screenContainer.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(32), dp(24), dp(32));

        TextView backBtn = new TextView(this);
        backBtn.setText("← رجوع");
        backBtn.setTextColor(Color.parseColor("#38BDF8"));
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        backBtn.setTypeface(null, Typeface.BOLD);
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showWelcomeScreen();
            }
        });
        root.addView(backBtn);

        TextView heading = new TextView(this);
        heading.setText("تسجيل الدخول");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        heading.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.topMargin = dp(24);
        hLp.bottomMargin = dp(20);
        root.addView(heading, hLp);

        final EditText usernameInput = createStyledInput("اسم المستخدم");
        root.addView(usernameInput);

        final EditText passwordInput = createStyledInput("كلمة المرور");
        passwordInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams passLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        passLp.topMargin = dp(14);
        root.addView(passwordInput, passLp);

        Button submitBtn = createPrimaryButton("دخول إلى الدردشة", "#2563EB");
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        subLp.topMargin = dp(24);
        submitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameInput.getText().toString().trim();
                String password = passwordInput.getText().toString().trim();
                if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                    Toast.makeText(MainActivity.this, "يرجى إدخال اسم المستخدم وكلمة المرور", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (attemptLogin(username, password)) {
                    activeMainTab = TAB_CHATS;
                    activeGlobalRoomTag = null;
                    showMainAppShell();
                } else {
                    Toast.makeText(MainActivity.this, "بيانات الدخول غير صحيحة أو الحساب غير موجود", Toast.LENGTH_SHORT).show();
                }
            }
        });
        root.addView(submitBtn, subLp);

        scroll.addView(root);
        screenContainer.addView(scroll);
    }

    private void showRegisterScreen() {
        screenContainer.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(32), dp(24), dp(32));

        TextView backBtn = new TextView(this);
        backBtn.setText("← رجوع");
        backBtn.setTextColor(Color.parseColor("#38BDF8"));
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        backBtn.setTypeface(null, Typeface.BOLD);
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showWelcomeScreen();
            }
        });
        root.addView(backBtn);

        TextView heading = new TextView(this);
        heading.setText("إنشاء حساب جديد");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        heading.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.topMargin = dp(24);
        hLp.bottomMargin = dp(20);
        root.addView(heading, hLp);

        final EditText displayNameInput = createStyledInput("الاسم الظاهر في الدردشة (مثلاً: سجاد)");
        root.addView(displayNameInput);

        final EditText usernameInput = createStyledInput("اسم المستخدم للدخول (بالإنجليزي)");
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        uLp.topMargin = dp(14);
        root.addView(usernameInput, uLp);

        final EditText passwordInput = createStyledInput("كلمة المرور");
        passwordInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        pLp.topMargin = dp(14);
        root.addView(passwordInput, pLp);

        Button createBtn = createPrimaryButton("إنشاء الحساب والدخول", "#10B981");
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        cLp.topMargin = dp(24);
        createBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String displayName = displayNameInput.getText().toString().trim();
                String username = usernameInput.getText().toString().trim();
                String password = passwordInput.getText().toString().trim();

                if (TextUtils.isEmpty(displayName) || TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                    Toast.makeText(MainActivity.this, "يرجى ملء جميع الحقول", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (registerUser(displayName, username, password)) {
                    activeMainTab = TAB_CHATS;
                    activeGlobalRoomTag = null;
                    showMainAppShell();
                } else {
                    Toast.makeText(MainActivity.this, "اسم المستخدم مستخدم مسبقاً", Toast.LENGTH_SHORT).show();
                }
            }
        });
        root.addView(createBtn, cLp);

        scroll.addView(root);
        screenContainer.addView(scroll);
    }

    private boolean registerUser(String displayName, String username, String password) {
        try {
            JSONArray users = new JSONArray(prefs.getString(KEY_USERS, "[]"));
            for (int i = 0; i < users.length(); i++) {
                JSONObject u = users.getJSONObject(i);
                if (username.equalsIgnoreCase(u.optString("username"))) {
                    return false;
                }
            }
            JSONObject newUser = new JSONObject();
            newUser.put("displayName", displayName);
            newUser.put("username", username);
            newUser.put("password", password);
            newUser.put("bio", "عضو نشط في مدى شات");
            users.put(newUser);

            prefs.edit()
                    .putString(KEY_USERS, users.toString())
                    .putString(KEY_CURRENT_USER, newUser.toString())
                    .apply();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean attemptLogin(String username, String password) {
        try {
            JSONArray users = new JSONArray(prefs.getString(KEY_USERS, "[]"));
            for (int i = 0; i < users.length(); i++) {
                JSONObject u = users.getJSONObject(i);
                if (username.equalsIgnoreCase(u.optString("username"))
                        && password.equals(u.optString("password"))) {
                    prefs.edit().putString(KEY_CURRENT_USER, u.toString()).apply();
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private void showMainAppShell() {
        screenContainer.removeAllViews();

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        shell.setBackgroundColor(Color.parseColor("#0B101B"));

        mainTabContentContainer = new FrameLayout(this);
        LinearLayout.LayoutParams contentLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        shell.addView(mainTabContentContainer, contentLp);

        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setBackgroundColor(Color.parseColor("#111827"));
        bottomBar.setPadding(dp(8), dp(8), dp(8), dp(10));
        bottomBar.setElevation(dp(8));

        navChatsBtn = createNavTab("الدردشات", "💬", TAB_CHATS);
        navExploreBtn = createNavTab("الغرف", "🌐", TAB_EXPLORE);
        navProfileBtn = createNavTab("حسابي", "👤", TAB_PROFILE);

        bottomBar.addView(navChatsBtn);
        bottomBar.addView(navExploreBtn);
        bottomBar.addView(navProfileBtn);

        shell.addView(bottomBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        screenContainer.addView(shell);
        switchMainTab(activeMainTab);
    }

    private LinearLayout createNavTab(String label, String icon, final int tabIndex) {
        LinearLayout tab = new LinearLayout(this);
        tab.setOrientation(LinearLayout.VERTICAL);
        tab.setGravity(Gravity.CENTER);
        tab.setPadding(dp(6), dp(6), dp(6), dp(6));
        tab.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView iconTv = new TextView(this);
        iconTv.setText(icon);
        iconTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        iconTv.setGravity(Gravity.CENTER);
        tab.addView(iconTv);

        TextView labelTv = new TextView(this);
        labelTv.setText(label);
        labelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        labelTv.setTypeface(null, Typeface.BOLD);
        labelTv.setGravity(Gravity.CENTER);
        tab.addView(labelTv);

        tab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activeGlobalRoomTag = null;
                switchMainTab(tabIndex);
            }
        });
        return tab;
    }

    private void updateNavHighlight() {
        styleNavTab(navChatsBtn, activeMainTab == TAB_CHATS);
        styleNavTab(navExploreBtn, activeMainTab == TAB_EXPLORE);
        styleNavTab(navProfileBtn, activeMainTab == TAB_PROFILE);
    }

    private void styleNavTab(LinearLayout tab, boolean selected) {
        if (tab == null) return;
        tab.setBackground(selected ? makeRoundedBg("#1E293B", "#38BDF8", 12, 1) : null);
        if (tab.getChildCount() >= 2 && tab.getChildAt(1) instanceof TextView) {
            ((TextView) tab.getChildAt(1)).setTextColor(selected ? Color.parseColor("#38BDF8") : Color.parseColor("#94A3B8"));
        }
    }

    private void switchMainTab(int tab) {
        activeMainTab = tab;
        updateNavHighlight();
        mainTabContentContainer.removeAllViews();
        activeMessagesScrollView = null;

        if (tab == TAB_CHATS) {
            if (activeGlobalRoomTag != null) {
                openChatRoomView(activeGlobalRoomTag, findRoomTitle(activeGlobalRoomTag));
            } else {
                renderRoomsListView("المحادثات والغرف المفتوحة");
            }
        } else if (tab == TAB_EXPLORE) {
            renderRoomsListView("استكشاف القنوات العامة");
        } else if (tab == TAB_PROFILE) {
            renderProfileView();
        }
    }

    private String findRoomTitle(String roomTag) {
        for (String[] r : DEFAULT_ROOMS) {
            if (r[0].equals(roomTag)) return r[1];
        }
        return "غرفة الدردشة";
    }

    private void renderRoomsListView(String headerText) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout topHeader = new LinearLayout(this);
        topHeader.setOrientation(LinearLayout.VERTICAL);
        topHeader.setBackgroundColor(Color.parseColor("#111827"));
        topHeader.setPadding(dp(20), dp(18), dp(20), dp(16));

        TextView title = new TextView(this);
        title.setText(headerText);
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(null, Typeface.BOLD);
        topHeader.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("اختر أي غرفة للانضمام وإرسال الرسائل فوراً");
        subtitle.setTextColor(Color.parseColor("#94A3B8"));
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        topHeader.addView(subtitle);

        container.addView(topHeader);

        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16), dp(16), dp(16), dp(24));

        for (final String[] room : DEFAULT_ROOMS) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(makeRoundedBg("#162033", "#1E293B", 16, 1));
            card.setPadding(dp(18), dp(16), dp(18), dp(16));
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cLp.bottomMargin = dp(12);

            TextView rTitle = new TextView(this);
            rTitle.setText(room[1]);
            rTitle.setTextColor(Color.WHITE);
            rTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            rTitle.setTypeface(null, Typeface.BOLD);
            card.addView(rTitle);

            TextView rDesc = new TextView(this);
            rDesc.setText(room[2]);
            rDesc.setTextColor(Color.parseColor("#94A3B8"));
            rDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dLp.topMargin = dp(4);
            card.addView(rDesc, dLp);

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activeMainTab = TAB_CHATS;
                    activeGlobalRoomTag = room[0];
                    updateNavHighlight();
                    openChatRoomView(room[0], room[1]);
                }
            });

            list.addView(card, cLp);
        }

        scroll.addView(list);
        container.addView(scroll);
        mainTabContentContainer.addView(container);
    }

    private void openChatRoomView(final String roomTag, String roomTitle) {
        mainTabContentContainer.removeAllViews();

        final FrameLayout roomRoot = new FrameLayout(this);
        roomRoot.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        roomRoot.setBackgroundColor(Color.parseColor("#0B101B"));

        LinearLayout mainColumn = new LinearLayout(this);
        mainColumn.setOrientation(LinearLayout.VERTICAL);
        mainColumn.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // شريط علوي للغرفة مع زر رجوع
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(Color.parseColor("#111827"));
        header.setPadding(dp(14), dp(14), dp(16), dp(14));

        TextView backBtn = new TextView(this);
        backBtn.setText("←");
        backBtn.setTextColor(Color.parseColor("#38BDF8"));
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        backBtn.setTypeface(null, Typeface.BOLD);
        backBtn.setPadding(dp(8), dp(4), dp(12), dp(4));
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activeGlobalRoomTag = null;
                switchMainTab(TAB_CHATS);
            }
        });
        header.addView(backBtn);

        TextView titleTv = new TextView(this);
        titleTv.setText(roomTitle);
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        titleTv.setTypeface(null, Typeface.BOLD);
        header.addView(titleTv);

        mainColumn.addView(header);

        // قائمة الرسائل
        final ScrollView messagesScroll = new ScrollView(this);
        activeMessagesScrollView = messagesScroll;
        messagesScroll.setPadding(dp(14), dp(12), dp(14), dp(12));
        messagesScroll.setClipToPadding(false);

        final LinearLayout messagesList = new LinearLayout(this);
        messagesList.setOrientation(LinearLayout.VERTICAL);
        messagesScroll.addView(messagesList);

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        mainColumn.addView(messagesScroll, scrollLp);

        // شريط كتابة الرسائل بأسلوب تليجرام
        final LinearLayout composerBar = new LinearLayout(this);
        composerBar.setTag("MADA_COMPOSER_BAR");
        composerBar.setOrientation(LinearLayout.HORIZONTAL);
        composerBar.setGravity(Gravity.CENTER_VERTICAL);
        composerBar.setBackgroundColor(Color.parseColor("#111827"));
        composerBar.setPadding(dp(10), dp(8), dp(10), dp(10));
        composerBar.setElevation(dp(10));

        final EditText messageInput = new EditText(this);
        messageInput.setHint("اكتب رسالتك هنا...");
        messageInput.setHintTextColor(Color.parseColor("#64748B"));
        messageInput.setTextColor(Color.WHITE);
        messageInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        messageInput.setBackground(makeRoundedBg("#1E293B", "#334155", 22, 1));
        messageInput.setPadding(dp(16), dp(10), dp(16), dp(10));
        messageInput.setMaxLines(4);

        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inputLp.rightMargin = dp(8);
        composerBar.addView(messageInput, inputLp);

        TextView sendBtn = new TextView(this);
        sendBtn.setText("إرسال");
        sendBtn.setTextColor(Color.WHITE);
        sendBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sendBtn.setTypeface(null, Typeface.BOLD);
        sendBtn.setGravity(Gravity.CENTER);
        sendBtn.setBackground(makeRoundedBg("#2563EB", "#3B82F6", 20, 1));
        sendBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        composerBar.addView(sendBtn);

        mainColumn.addView(composerBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        roomRoot.addView(mainColumn);
        mainTabContentContainer.addView(roomRoot);

        loadAndRenderMessages(roomTag, messagesList, messagesScroll);

        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = messageInput.getText().toString().trim();
                if (TextUtils.isEmpty(text)) return;

                JSONObject user = getCurrentUser();
                String senderName = user != null ? user.optString("displayName", "مستخدم") : "مستخدم";
                String senderUsername = user != null ? user.optString("username", "user") : "user";

                saveRoomMessage(roomTag, senderName, senderUsername, text);
                messageInput.setText("");
                loadAndRenderMessages(roomTag, messagesList, messagesScroll);
            }
        });

        bindTelegramKeyboardComposer(roomRoot, composerBar, messagesScroll);
    }

    private void saveRoomMessage(String roomTag, String senderName, String senderUsername, String text) {
        try {
            String key = KEY_MESSAGES_PREFIX + roomTag;
            JSONArray arr = new JSONArray(prefs.getString(key, "[]"));
            JSONObject msg = new JSONObject();
            msg.put("senderName", senderName);
            msg.put("senderUsername", senderUsername);
            msg.put("text", text);
            msg.put("time", new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date()));
            arr.put(msg);
            prefs.edit().putString(key, arr.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    private void loadAndRenderMessages(String roomTag, LinearLayout messagesList, final ScrollView scroll) {
        messagesList.removeAllViews();
        JSONObject currentUser = getCurrentUser();
        String myUsername = currentUser != null ? currentUser.optString("username", "") : "";

        try {
            String key = KEY_MESSAGES_PREFIX + roomTag;
            JSONArray arr = new JSONArray(prefs.getString(key, "[]"));

            if (arr.length() == 0) {
                TextView emptyTv = new TextView(this);
                emptyTv.setText("لا توجد رسائل بعد. ابدأ المحادثة الآن!");
                emptyTv.setTextColor(Color.parseColor("#64748B"));
                emptyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                emptyTv.setGravity(Gravity.CENTER);
                emptyTv.setPadding(dp(16), dp(32), dp(16), dp(16));
                messagesList.addView(emptyTv);
                return;
            }

            for (int i = 0; i < arr.length(); i++) {
                JSONObject msg = arr.getJSONObject(i);
                String senderName = msg.optString("senderName", "مستخدم");
                String senderUsername = msg.optString("senderUsername", "");
                String text = msg.optString("text", "");
                String time = msg.optString("time", "");

                boolean isMine = !TextUtils.isEmpty(myUsername) && myUsername.equals(senderUsername);

                LinearLayout wrapper = new LinearLayout(this);
                wrapper.setOrientation(LinearLayout.VERTICAL);
                wrapper.setGravity(isMine ? Gravity.END : Gravity.START);
                LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                wLp.bottomMargin = dp(10);

                LinearLayout bubble = new LinearLayout(this);
                bubble.setOrientation(LinearLayout.VERTICAL);
                bubble.setPadding(dp(14), dp(10), dp(14), dp(8));
                bubble.setBackground(isMine
                        ? makeRoundedBg("#1D4ED8", "#3B82F6", 16, 1)
                        : makeRoundedBg("#1E293B", "#334155", 16, 1));

                TextView nameTv = new TextView(this);
                nameTv.setText(isMine ? "أنت (" + senderName + ")" : senderName);
                nameTv.setTextColor(isMine ? Color.parseColor("#BAE6FD") : Color.parseColor("#38BDF8"));
                nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                nameTv.setTypeface(null, Typeface.BOLD);
                bubble.addView(nameTv);

                TextView bodyTv = new TextView(this);
                bodyTv.setText(text);
                bodyTv.setTextColor(Color.WHITE);
                bodyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                bLp.topMargin = dp(3);
                bubble.addView(bodyTv, bLp);

                TextView timeTv = new TextView(this);
                timeTv.setText(time);
                timeTv.setTextColor(Color.parseColor("#CBD5E1"));
                timeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
                timeTv.setGravity(Gravity.END);
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                tLp.topMargin = dp(4);
                bubble.addView(timeTv, tLp);

                wrapper.addView(bubble, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                messagesList.addView(wrapper, wLp);
            }

            scroll.post(new Runnable() {
                @Override
                public void run() {
                    scroll.fullScroll(View.FOCUS_DOWN);
                }
            });
        } catch (Exception ignored) {
        }
    }

    private void renderProfileView() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));

        JSONObject user = getCurrentUser();
        String displayName = user != null ? user.optString("displayName", "مستخدم") : "مستخدم";
        String username = user != null ? user.optString("username", "user") : "user";

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(makeRoundedBg("#162033", "#1E293B", 18, 1));
        card.setPadding(dp(20), dp(20), dp(20), dp(20));

        TextView nameTv = new TextView(this);
        nameTv.setText(displayName);
        nameTv.setTextColor(Color.WHITE);
        nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        nameTv.setTypeface(null, Typeface.BOLD);
        card.addView(nameTv);

        TextView userTv = new TextView(this);
        userTv.setText("@" + username);
        userTv.setTextColor(Color.parseColor("#38BDF8"));
        userTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        uLp.topMargin = dp(4);
        card.addView(userTv, uLp);

        root.addView(card);

        Button logoutBtn = createPrimaryButton("تسجيل الخروج من الحساب", "#DC2626");
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lLp.topMargin = dp(24);
        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().remove(KEY_CURRENT_USER).apply();
                activeGlobalRoomTag = null;
                showWelcomeScreen();
            }
        });
        root.addView(logoutBtn, lLp);

        scroll.addView(root);
        mainTabContentContainer.addView(scroll);
    }

    private EditText createStyledInput(String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setHintTextColor(Color.parseColor("#64748B"));
        input.setTextColor(Color.WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setBackground(makeRoundedBg("#162033", "#334155", 14, 1));
        input.setPadding(dp(16), dp(14), dp(16), dp(14));
        input.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        return input;
    }

    private Button createPrimaryButton(String text, String hexColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setAllCaps(false);
        btn.setBackground(makeRoundedBg(hexColor, hexColor, 14, 0));
        btn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        return btn;
    }

    private GradientDrawable makeRoundedBg(String fillHex, String strokeHex, int radiusDp, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(fillHex));
        gd.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0 && strokeHex != null) {
            gd.setStroke(dp(strokeDp), Color.parseColor(strokeHex));
        }
        return gd;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private View madaLocateComposerBar(View root) {
        if (root == null) return null;
        if ("MADA_COMPOSER_BAR".equals(root.getTag())) {
            return root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = madaLocateComposerBar(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    // ==================== نظام الرجوع والإيماءات + شريط الرسائل بأسلوب تليجرام ====================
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

    private void handleTelegramBackNavigation() {
        if (isLoggedInNow()) {
            if (activeMainTab == TAB_CHATS && activeGlobalRoomTag != null) {
                activeGlobalRoomTag = null;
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

    private void bindTelegramKeyboardComposer(final View rootView, final View composerView, final ScrollView messagesScroll) {
        if (rootView == null || composerView == null) return;

        getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                        | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        );

        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            private int previousKeyboardHeight = -1;

            @Override
            public void onGlobalLayout() {
                Rect rect = new Rect();
                rootView.getWindowVisibleDisplayFrame(rect);

                int screenHeight = rootView.getRootView().getHeight();
                int visibleBottom = rect.bottom;
                int keyboardHeight = Math.max(0, screenHeight - visibleBottom);
                int effectiveKeyboard = keyboardHeight > dp(120) ? keyboardHeight : 0;

                if (effectiveKeyboard != previousKeyboardHeight) {
                    previousKeyboardHeight = effectiveKeyboard;

                    int bottomLift = effectiveKeyboard > 0 ? Math.max(0, effectiveKeyboard - dp(28)) : 0;
                    composerView.setTranslationY(-bottomLift);
                    composerView.bringToFront();

                    if (messagesScroll != null) {
                        int extraPad = effectiveKeyboard > 0 ? (bottomLift + dp(16)) : dp(12);
                        messagesScroll.setPadding(
                                messagesScroll.getPaddingLeft(),
                                messagesScroll.getPaddingTop(),
                                messagesScroll.getPaddingRight(),
                                extraPad
                        );
                        messagesScroll.post(new Runnable() {
                            @Override
                            public void run() {
                                messagesScroll.fullScroll(View.FOCUS_DOWN);
                            }
                        });
                    }
                }
            }
        });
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

    @Override
    protected void onResume() {
        super.onResume();
        if (mainTabContentContainer != null) {
            mainTabContentContainer.post(new Runnable() {
                @Override
                public void run() {
                    attachTelegramComposerToActiveRoom();
                }
            });
        }
    }
}
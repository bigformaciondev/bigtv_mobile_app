package com.code.files;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.widget.ImageViewCompat;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.code.files.adapters.InactiveSubscriptionAdapter;
import com.code.files.database.DatabaseHelper;
import com.code.files.network.RetrofitClient;
import com.code.files.network.apis.SubscriptionApi;
import com.code.files.network.apis.UserDataApi;
import com.code.files.network.model.ActiveStatus;
import com.code.files.network.model.InactiveSubscription;
import com.code.files.network.model.SubscriptionHistory;
import com.code.files.network.model.User;
import com.code.files.utils.NetworkInst;
import com.code.files.utils.PreferenceUtils;
import com.code.files.utils.RtlUtils;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.volcaniccoder.bottomify.BottomifyNavigationView;
import com.volcaniccoder.bottomify.OnNavigationItemChangeListener;
import com.bigtvbox.mobile.R;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/**
 * Perfil unificado solo lectura: datos de usuario + suscripción activa + historial.
 */
public class ProfileActivity extends AppCompatActivity {
    private static final String TAG = ProfileActivity.class.getSimpleName();
    private static final String GENDER_API_MALE = "Male";
    private static final String GENDER_API_FEMALE = "Female";

    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvProfilePhone;
    private TextView tvProfileGender;
    private ProgressBar progressBar;
    private MaterialCardView profilePersonalCard;

    private ShimmerFrameLayout shimmerFrameLayout;
    private LinearLayout profileSubscriptionContent;
    private RecyclerView mInactiveRv;
    private MaterialCardView activePlanLayout;
    private TextView activeUserName;
    private TextView activeEmail;
    private TextView activeActivePlan;
    private TextView activeExpireDate;
    private LinearLayout mSubHistoryLayout;
    private LinearLayout mNoHistoryContainer;
    private TextView mNoHistoryTv;
    private InactiveSubscriptionAdapter inactiveSubscriptionAdapter;

    private String id;
    private String userId;
    private boolean isDark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        RtlUtils.setScreenDirection(this);
        SharedPreferences sharedPreferences = getSharedPreferences("push", MODE_PRIVATE);
        isDark = sharedPreferences.getBoolean("dark", false);

        if (isDark) {
            setTheme(R.style.AppThemeDark);
        } else {
            setTheme(R.style.AppThemeLight);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        Toolbar toolbar = findViewById(R.id.toolbar);

        if (!isDark) {
            toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
        } else {
            toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window_light));
        }

        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.profile);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        int textColor = isDark ? ContextCompat.getColor(this, R.color.white) : ContextCompat.getColor(this, R.color.black);
        toolbar.setTitleTextColor(textColor);
        Drawable navIcon = toolbar.getNavigationIcon();
        if (navIcon != null) {
            navIcon = DrawableCompat.wrap(navIcon.mutate());
            DrawableCompat.setTint(navIcon, textColor);
            toolbar.setNavigationIcon(navIcon);
        }

        BottomifyNavigationView navDark = findViewById(R.id.bottomify_nav);
        BottomifyNavigationView navLight = findViewById(R.id.bottomify_nav_light);
        int activeIndex = 0;
        if (isDark) {
            if (navDark != null) {
                navDark.setVisibility(View.VISIBLE);
                navDark.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window_light));
                navDark.setActiveNavigationIndex(activeIndex);
                navDark.setOnNavigationItemChangedListener(createNavListener());
                setBottomifyIcons(navDark, activeIndex);
            }
            if (navLight != null) navLight.setVisibility(View.GONE);
        } else {
            if (navLight != null) {
                navLight.setVisibility(View.VISIBLE);
                navLight.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
                navLight.setActiveNavigationIndex(activeIndex);
                navLight.setOnNavigationItemChangedListener(createNavListener());
                setBottomifyIcons(navLight, activeIndex);
            }
            if (navDark != null) navDark.setVisibility(View.GONE);
        }

        View bottomNavDivider = findViewById(R.id.bottom_nav_divider);
        if (bottomNavDivider != null) {
            bottomNavDivider.setBackgroundColor(ContextCompat.getColor(this, isDark ? R.color.divider_dark : R.color.divider_light));
        }

        FirebaseAnalytics mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        Bundle bundle = new Bundle();
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, "id");
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, "profile_activity");
        bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "activity");
        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);

        tvProfileName = findViewById(R.id.tv_profile_name);
        tvProfileEmail = findViewById(R.id.tv_profile_email);
        tvProfilePhone = findViewById(R.id.tv_profile_phone);
        tvProfileGender = findViewById(R.id.tv_profile_gender);
        progressBar = findViewById(R.id.progress_bar);
        profilePersonalCard = findViewById(R.id.profile_personal_card);

        shimmerFrameLayout = findViewById(R.id.shimmer_view_container);
        profileSubscriptionContent = findViewById(R.id.profile_subscription_content);
        mInactiveRv = findViewById(R.id.inactive_sub_rv);
        activePlanLayout = findViewById(R.id.active_plan_card_view);
        activeUserName = findViewById(R.id.active_user_name);
        activeEmail = findViewById(R.id.active_email);
        activeActivePlan = findViewById(R.id.active_active_plan);
        activeExpireDate = findViewById(R.id.active_expire_date);
        mSubHistoryLayout = findViewById(R.id.sub_history_layout);
        mNoHistoryContainer = findViewById(R.id.no_history_container);
        mNoHistoryTv = findViewById(R.id.no_history_tv);

        if (activePlanLayout != null) {
            activePlanLayout.setStrokeWidth(0);
            activePlanLayout.setCardElevation(0f);
            if (isDark) {
                activePlanLayout.setCardBackgroundColor(
                        ContextCompat.getColor(this, R.color.drawer_dark_mode_card_bg_dark));
            } else {
                activePlanLayout.setCardBackgroundColor(
                        ContextCompat.getColor(this, R.color.subscription_card_surface_light));
            }
        }
        if (profilePersonalCard != null) {
            profilePersonalCard.setStrokeWidth(0);
            profilePersonalCard.setCardElevation(0f);
            if (isDark) {
                profilePersonalCard.setCardBackgroundColor(
                        ContextCompat.getColor(this, R.color.drawer_dark_mode_card_bg_dark));
            } else {
                profilePersonalCard.setCardBackgroundColor(
                        ContextCompat.getColor(this, R.color.subscription_card_surface_light));
            }
        }

        applyProfileEditorialColors();
        applySubscriptionSectionTheme();

        id = PreferenceUtils.getUserId(ProfileActivity.this);
        userId = id;

        mInactiveRv.setLayoutManager(new LinearLayoutManager(this));
        mInactiveRv.setHasFixedSize(true);

        if (shimmerFrameLayout != null) {
            shimmerFrameLayout.setVisibility(View.VISIBLE);
            shimmerFrameLayout.startShimmer();
        }
        if (profileSubscriptionContent != null) {
            profileSubscriptionContent.setVisibility(View.INVISIBLE);
        }

        getProfile();

        getWindow().getDecorView().postDelayed(() -> {
            if (isFinishing()) return;
            if (shimmerFrameLayout != null && shimmerFrameLayout.getVisibility() == View.VISIBLE) {
                dismissSubscriptionShimmerAndShowContent();
            }
        }, 5000);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (new NetworkInst(this).isNetworkAvailable()) {
            getSubscriptionHistory();
            getActiveSubscriptionFromDatabase();
        } else {
            dismissSubscriptionShimmerAndShowContent();
        }
    }

    private void dismissSubscriptionShimmerAndShowContent() {
        if (shimmerFrameLayout != null) {
            shimmerFrameLayout.stopShimmer();
            shimmerFrameLayout.setVisibility(View.GONE);
        }
        if (profileSubscriptionContent != null) {
            profileSubscriptionContent.setVisibility(View.VISIBLE);
        }
        if (isDark) {
            scheduleProfileSubscriptionUiRepair();
        }
    }

    private void scheduleProfileSubscriptionUiRepair() {
        View decor = getWindow().getDecorView();
        Runnable r = () -> {
            if (isFinishing()) return;
            reapplySubscriptionDarkColorsIfNeeded();
        };
        decor.post(r);
        decor.postDelayed(r, 50);
        decor.postDelayed(r, 250);
    }

    private void getSubscriptionHistory() {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        SubscriptionApi subscriptionApi = retrofit.create(SubscriptionApi.class);
        Call<SubscriptionHistory> call = subscriptionApi.getSubscriptionHistory(AppConfig.API_KEY, userId);
        call.enqueue(new Callback<SubscriptionHistory>() {
            @Override
            public void onResponse(Call<SubscriptionHistory> call, Response<SubscriptionHistory> response) {
                dismissSubscriptionShimmerAndShowContent();

                if (!response.isSuccessful() || response.body() == null) {
                    reapplySubscriptionDarkColorsIfNeeded();
                    return;
                }

                SubscriptionHistory subscriptionHistory = response.body();

                List<InactiveSubscription> inactiveList = subscriptionHistory.getInactiveSubscription();
                if (inactiveList == null) {
                    inactiveList = Collections.emptyList();
                }
                if (inactiveList.size() > 0) {
                    mNoHistoryContainer.setVisibility(View.GONE);
                    mSubHistoryLayout.setVisibility(View.VISIBLE);
                    inactiveSubscriptionAdapter = new InactiveSubscriptionAdapter(inactiveList,
                            ProfileActivity.this, isDark);
                    mInactiveRv.setAdapter(inactiveSubscriptionAdapter);
                } else {
                    mNoHistoryContainer.setVisibility(View.VISIBLE);
                    mSubHistoryLayout.setVisibility(View.GONE);
                }
                reapplySubscriptionDarkColorsIfNeeded();
            }

            @Override
            public void onFailure(Call<SubscriptionHistory> call, Throwable t) {
                dismissSubscriptionShimmerAndShowContent();
                Log.e(TAG, "getSubscriptionHistory", t);
                reapplySubscriptionDarkColorsIfNeeded();
            }
        });
    }

    private void getActiveSubscriptionFromDatabase() {
        DatabaseHelper db = DatabaseHelper.getInstance(ProfileActivity.this);
        if (db.getActiveStatusCount() > 0 && db.getUserDataCount() > 0) {
            activePlanLayout.setVisibility(View.VISIBLE);
            ActiveStatus activeStatus = db.getActiveStatusData();
            User user = db.getUserData();
            activeUserName.setText(user.getName());
            activeEmail.setText(user.getEmail());
            activeActivePlan.setText(activeStatus.getPackageTitle());
            activeExpireDate.setText(getString(R.string.subscription_expires_prefix, activeStatus.getExpireDate()));
        } else {
            activePlanLayout.setVisibility(View.GONE);
        }
        if (isDark) {
            reapplySubscriptionDarkColorsIfNeeded();
        }
    }

    private void getProfile() {
        progressBar.setVisibility(View.VISIBLE);
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        UserDataApi api = retrofit.create(UserDataApi.class);
        Call<User> call = api.getUserData(AppConfig.API_KEY, id);
        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                progressBar.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null) {
                    User user = response.body();
                    tvProfileName.setText(user.getName() != null ? user.getName() : "");
                    tvProfileEmail.setText(user.getEmail() != null ? user.getEmail() : "");
                    tvProfilePhone.setText(user.getPhone() != null ? user.getPhone() : "");
                    applyUserGenderFromApi(user.getGender());
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Log.e(TAG, "getProfile", t);
            }
        });
    }

    private void applyUserGenderFromApi(String apiGender) {
        if (apiGender == null || apiGender.trim().isEmpty()) {
            tvProfileGender.setText("");
            return;
        }
        tvProfileGender.setText(displayLabelForGenderApi(apiGender.trim()));
    }

    private String displayLabelForGenderApi(String api) {
        if (GENDER_API_MALE.equalsIgnoreCase(api)) {
            return getString(R.string.male);
        }
        if (GENDER_API_FEMALE.equalsIgnoreCase(api)) {
            return getString(R.string.female);
        }
        return api;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void applyProfileEditorialColors() {
        int pageBg = ContextCompat.getColor(this,
                isDark ? R.color.black_window_light : R.color.white);
        View body = findViewById(R.id.profile_body_container);
        if (body != null) {
            body.setBackgroundColor(pageBg);
        }
        View scrollRoot = findViewById(R.id.profile_scroll_root);
        if (scrollRoot != null) {
            scrollRoot.setBackgroundColor(Color.TRANSPARENT);
        }

        int[] labelIds = {
                R.id.profile_label_name, R.id.profile_label_email, R.id.profile_label_phone,
                R.id.profile_label_gender
        };
        if (!isDark) {
            int black = ContextCompat.getColor(this, R.color.black);
            for (int lid : labelIds) {
                TextView tv = findViewById(lid);
                if (tv != null) {
                    tv.setTextColor(black);
                }
            }
            for (TextView tv : new TextView[]{tvProfileName, tvProfileEmail, tvProfilePhone, tvProfileGender}) {
                if (tv != null) {
                    tv.setTextColor(black);
                    tv.setBackgroundColor(Color.TRANSPARENT);
                }
            }
        } else {
            applyPersonalSectionDarkColors();
        }
        TextView personalSectionTitle = findViewById(R.id.profile_section_personal_title);
        if (personalSectionTitle != null) {
            personalSectionTitle.setTextColor(
                    ContextCompat.getColor(this, isDark ? R.color.white : R.color.black));
        }
    }

    private void applyPersonalSectionDarkColors() {
        TextView personalSectionTitle = findViewById(R.id.profile_section_personal_title);
        if (personalSectionTitle != null) {
            personalSectionTitle.setTextColor(ContextCompat.getColor(this, R.color.white));
        }
        int secondary = ContextCompat.getColor(this, R.color.grey_20);
        int onSurf = ContextCompat.getColor(this, R.color.white);
        int[] labelIds = {
                R.id.profile_label_name, R.id.profile_label_email, R.id.profile_label_phone,
                R.id.profile_label_gender
        };
        for (int lid : labelIds) {
            TextView tv = findViewById(lid);
            if (tv != null) {
                tv.setTextColor(secondary);
            }
        }
        for (TextView tv : new TextView[]{tvProfileName, tvProfileEmail, tvProfilePhone, tvProfileGender}) {
            if (tv != null) {
                tv.setTextColor(onSurf);
            }
        }
    }

    private void applySubscriptionSectionTheme() {
        if (!isDark) return;
        View frame = findViewById(R.id.main_content);
        if (frame != null) {
            frame.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window_light));
        }
        reapplySubscriptionDarkColorsIfNeeded();
    }

    private void reapplySubscriptionDarkColorsIfNeeded() {
        if (!isDark) return;
        int primary = ContextCompat.getColor(this, R.color.white);
        int secondary = ContextCompat.getColor(this, R.color.grey_20);
        applyPersonalSectionDarkColors();
        applyTextColorRecursively(findViewById(R.id.profile_subscription_content), primary, secondary);
        if (inactiveSubscriptionAdapter != null) {
            inactiveSubscriptionAdapter.notifyDataSetChanged();
        }
    }

    private void applyTextColorRecursively(View root, int primary, int secondary) {
        if (root == null) return;
        if (root instanceof RecyclerView) {
            return;
        }
        if (root instanceof TextView) {
            TextView tv = (TextView) root;
            int vid = tv.getId();
            if (vid == R.id.active_expire_date || vid == R.id.no_history_tv) {
                tv.setTextColor(secondary);
                return;
            }
            CharSequence text = tv.getText();
            if (text != null && text.toString().trim().endsWith(":")) {
                tv.setTextColor(secondary);
                return;
            }
            tv.setTextColor(primary);
            return;
        }

        if (root instanceof ImageView) {
            ImageViewCompat.setImageTintList((ImageView) root, ColorStateList.valueOf(primary));
            return;
        }

        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyTextColorRecursively(vg.getChildAt(i), primary, secondary);
            }
        }
    }

    private OnNavigationItemChangeListener createNavListener() {
        return item -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra("open_tab", item.getPosition());
            startActivity(intent);
            finish();
        };
    }

    private void setBottomifyIcons(BottomifyNavigationView nav, int activeIndex) {
        if (nav == null) return;
        ImageView[] icons = findBottomifyItemIconsInOrder(nav);
        if (icons == null || icons.length < 5) return;
        int[] outline = {R.drawable.ic_nav_home_outline, R.drawable.ic_nav_hilo_musical_outline,
                R.drawable.ic_nav_en_directo_outline, R.drawable.ic_nav_a_la_carta_outline,
                R.drawable.ic_nav_favorite_outline};
        int[] filled = {R.drawable.ic_nav_home_filled, R.drawable.ic_nav_hilo_musical_filled,
                R.drawable.ic_nav_en_directo_filled, R.drawable.ic_nav_a_la_carta_filled,
                R.drawable.ic_nav_favorite_filled};
        for (int i = 0; i < 5 && i < icons.length; i++) {
            icons[i].setImageResource(i == activeIndex ? filled[i] : outline[i]);
        }
    }

    private ImageView[] findBottomifyItemIconsInOrder(View root) {
        java.util.ArrayList<ImageView> out = new java.util.ArrayList<>();
        collectViewsById(root, R.id.navigation_item_image, out);
        return out.toArray(new ImageView[0]);
    }

    private void collectViewsById(View v, int viewId, java.util.ArrayList<ImageView> out) {
        if (v == null) return;
        if (v.getId() == viewId && v instanceof ImageView) out.add((ImageView) v);
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++)
                collectViewsById(vg.getChildAt(i), viewId, out);
        }
    }
}

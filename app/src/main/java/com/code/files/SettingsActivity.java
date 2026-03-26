package com.code.files;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import androidx.appcompat.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.volcaniccoder.bottomify.BottomifyNavigationView;
import com.volcaniccoder.bottomify.OnNavigationItemChangeListener;

import com.code.files.network.RetrofitClient;
import com.code.files.network.apis.MovieRequestApi;
import com.code.files.utils.RtlUtils;
import com.code.files.utils.ToastMsg;
import com.code.files.utils.Tools;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.bigtvbox.mobile.R;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class SettingsActivity extends AppCompatActivity {
    private SwitchCompat switchCompat, switchDarkMode;
    private LinearLayout tvTerms, shareLayout, movieRequestLayout;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        RtlUtils.setScreenDirection(this);
        SharedPreferences sharedPreferences = getSharedPreferences("push", MODE_PRIVATE);
        boolean isDark = sharedPreferences.getBoolean("dark", false);

        if (isDark) {
            setTheme(R.style.AppThemeDark);
        } else {
            setTheme(R.style.AppThemeLight);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_2);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);

        if (!isDark) {
            toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
        } else {
            toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window_light));
        }

        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Configuración");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        int textColor = isDark ? ContextCompat.getColor(this, R.color.white) : ContextCompat.getColor(this, R.color.black);
        toolbar.setTitleTextColor(textColor);
        Drawable navIcon = toolbar.getNavigationIcon();
        if (navIcon != null) {
            navIcon = DrawableCompat.wrap(navIcon.mutate());
            DrawableCompat.setTint(navIcon, textColor);
            toolbar.setNavigationIcon(navIcon);
        }

        // Barra de navegación inferior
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
            bottomNavDivider.setBackgroundColor(ContextCompat.getColor(this,
                    isDark ? R.color.divider_dark : R.color.divider_light));
        }

        //---analytics-----------
        FirebaseAnalytics mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        Bundle bundle = new Bundle();
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, "id");
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, "settings_activity");
        bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "activity");
        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);

        switchCompat = findViewById(R.id.notify_switch);
        tvTerms = findViewById(R.id.tv_term);
        shareLayout = findViewById(R.id.share_layout);
        movieRequestLayout = findViewById(R.id.movieRequestLayout);

        SharedPreferences preferences = getSharedPreferences("push", MODE_PRIVATE);
        switchCompat.setChecked(preferences.getBoolean("status", true));

        switchCompat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                SharedPreferences.Editor editor = getSharedPreferences("push", MODE_PRIVATE).edit();
                editor.putBoolean("status", isChecked);
                editor.apply();
                editor.commit();
            }
        });

        tvTerms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, TermsActivity.class));
            }
        });

        shareLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Tools.share(SettingsActivity.this, "");
            }
        });

        movieRequestLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                movieRequestDialog(isDark);
            }
        });

    }

    private void movieRequestDialog(boolean isDark) {
        //open movie request dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.movie_request_dialog, null);
        builder.setView(view);
        final AlertDialog dialog = builder.create();
        dialog.setCancelable(false);

        TextInputEditText nameEt, emailEt, movieNameEt, messageEt;
        TextView title;
        Button sendButton, closeButton;
        nameEt      = view.findViewById(R.id.nameEditText);
        emailEt     = view.findViewById(R.id.emailEditText);
        movieNameEt = view.findViewById(R.id.movieNameEditText);
        messageEt   = view.findViewById(R.id.messageEditText);
        sendButton  = view.findViewById(R.id.sendButton);
        closeButton = view.findViewById(R.id.closeButton);
        title       = view.findViewById(R.id.title);

        if (!isDark)
            title.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));

        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name      = nameEt.getText().toString().trim();
                String email     = emailEt.getText().toString().trim();
                String movieName = movieNameEt.getText().toString().trim();
                String message   = messageEt.getText().toString().trim();
                if (!name.isEmpty() && !email.isEmpty() && !movieName.isEmpty() && !message.isEmpty()){
                    Retrofit retrofit = RetrofitClient.getRetrofitInstance();
                    MovieRequestApi api = retrofit.create(MovieRequestApi.class);
                    Call<ResponseBody> call = api.submitRequest(AppConfig.API_KEY, name, email, movieName, message);
                    call.enqueue(new Callback<ResponseBody>() {
                        @Override
                        public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                            if (response.code() == 200) {
                                new ToastMsg(getApplicationContext()).toastIconSuccess("Request submitted");
                            } else {
                                new ToastMsg(getApplicationContext()).toastIconError(getResources().getString(R.string.something_went_text));
                            }
                            dialog.dismiss();
                        }

                        @Override
                        public void onFailure(Call<ResponseBody> call, Throwable t) {
                            new ToastMsg(getApplicationContext()).toastIconError(getResources().getString(R.string.something_went_text));
                            dialog.dismiss();
                        }
                    });
                }
            }
        });

        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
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

    private void collectViewsById(View v, int id, java.util.ArrayList<ImageView> out) {
        if (v == null) return;
        if (v.getId() == id && v instanceof ImageView) out.add((ImageView) v);
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++)
                collectViewsById(vg.getChildAt(i), id, out);
        }
    }

}

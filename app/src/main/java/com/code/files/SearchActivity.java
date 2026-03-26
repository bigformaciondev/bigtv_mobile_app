package com.code.files;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.volcaniccoder.bottomify.BottomifyNavigationView;
import com.volcaniccoder.bottomify.OnNavigationItemChangeListener;

import com.google.android.material.slider.RangeSlider;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.bigtvbox.mobile.R;
import com.code.files.utils.Constants;
import com.code.files.utils.NetworkInst;
import com.code.files.utils.RtlUtils;
import com.code.files.utils.ToastMsg;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class SearchActivity extends AppCompatActivity {
    private boolean isDark;
    private RangeSlider range_seek_bar;
    private TextView year_min, year_max, range_tv;
    private Button search_btn, clear_btn, btn_flex_1, btn_flex_2, btn_flex_3;
    private EditText search_edit_text;
    private LinearLayout rangeLayout;
    private RelativeLayout tvCategoryLayout, genreLayout, countryLayout;
    private EditText genreSpinner, countrySpinner, tvCategorySpinner;
    private boolean [] selectedType = new boolean[3];
    private int selectedGenreId = 0;
    private int selectedTvCategoryId = 0;
    private int selectedCountryId = 0;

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
        setContentView(R.layout.activity_search);
        Toolbar toolbar = findViewById(R.id.toolbar);

        initComponent();

        if (!isDark) {
            toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
            search_btn.setBackgroundResource(R.drawable.btn_rect_primary);
            search_btn.setTextColor(ContextCompat.getColor(this, R.color.white));
            genreSpinner.setBackground(ContextCompat.getDrawable(this, R.drawable.edit_text_round_bg_overlay_light));
            tvCategorySpinner.setBackground(ContextCompat.getDrawable(this, R.drawable.edit_text_round_bg_overlay_light));
            countrySpinner.setBackground(ContextCompat.getDrawable(this, R.drawable.edit_text_round_bg_overlay_light));
            //flex btn
            btn_flex_1.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_rounded_primary_outline_flex));
            btn_flex_2.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_rounded_primary_outline_flex));
            btn_flex_3.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_rounded_primary_outline_flex));
        } else {
            toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window_light));
            search_btn.setBackgroundResource(R.drawable.btn_rect_grey_outline);
            search_btn.setTextColor(ContextCompat.getColor(this, R.color.white));
            clear_btn.setTextColor(ContextCompat.getColor(this, R.color.white));
            range_seek_bar.setTrackActiveTintList(android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.grey_60)));
            range_seek_bar.setThumbTintList(android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.grey_60)));
            //spinner
            genreSpinner.setBackground(ContextCompat.getDrawable(this, R.drawable.edit_text_round_bg_overlay_dark));
            tvCategorySpinner.setBackground(ContextCompat.getDrawable(this, R.drawable.edit_text_round_bg_overlay_dark));
            countrySpinner.setBackground(ContextCompat.getDrawable(this, R.drawable.edit_text_round_bg_overlay_dark));
            //flex btn
            btn_flex_1.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_rounded_grey_outline_flex));
            btn_flex_2.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_rounded_grey_outline_flex));
            btn_flex_3.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_rounded_grey_outline_flex));
        }

        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Buscar");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        int textColor = isDark ? ContextCompat.getColor(this, R.color.white) : ContextCompat.getColor(this, R.color.black);
        toolbar.setTitleTextColor(textColor);
        Drawable navIcon = toolbar.getNavigationIcon();
        if (navIcon != null) {
            navIcon = DrawableCompat.wrap(navIcon.mutate());
            DrawableCompat.setTint(navIcon, textColor);
            toolbar.setNavigationIcon(navIcon);
        }

        // Barra de navegación inferior (igual que Suscripción y A la carta)
        BottomifyNavigationView navDark = findViewById(R.id.bottomify_nav);
        BottomifyNavigationView navLight = findViewById(R.id.bottomify_nav_light);
        int activeIndex = 0; // Inicio por defecto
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

        //---analytics-----------
        FirebaseAnalytics mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        Bundle bundle = new Bundle();
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, "id");
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, "profile_activity");
        bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "activity");
        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);


    }

    private void initComponent() {
        search_btn = findViewById(R.id.search_btn);
        clear_btn = findViewById(R.id.clear_btn);
        genreLayout = findViewById(R.id.genre_layout);
        genreSpinner = findViewById(R.id.genre_spinner);
//        Ocultamos ambos layouts
        tvCategoryLayout = findViewById(R.id.tv_category_layout);
//        tvCategoryLayout.setVisibility(View.GONE);
        tvCategorySpinner = findViewById(R.id.tv_category_spinner);
//        tvCategorySpinner.setVisibility(View.GONE);
//        Fin
        countryLayout = findViewById(R.id.country_layout);
        countrySpinner = findViewById(R.id.country_spinner);
        btn_flex_1 = findViewById(R.id.btn_flex_1);
        btn_flex_2 = findViewById(R.id.btn_flex_2);
        btn_flex_3 = findViewById(R.id.btn_flex_3);
        btn_flex_1.setSelected(true);
        btn_flex_2.setSelected(true);
        btn_flex_3.setSelected(true);
        selectedType[0] = true;
        selectedType[1] = true;
        selectedType[2] = true;
        //populate genre list
        List<String> genreList = new ArrayList<>();
        if (Constants.genreList != null){
            genreList.add(0, "Todos");
            for (int i = 0; i < Constants.genreList.size(); i++) {
                genreList.add((i + 1), Constants.genreList.get(i).getName());
            }
        }
        final String[] genreArray = new String[genreList.size()];
        for (int i = 0; i < genreList.size(); i++) {
            genreArray[i] = genreList.get(i);
        }

        genreSpinner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(SearchActivity.this);
                builder.setTitle("Selecciona fecha");
                builder.setSingleChoiceItems(genreArray, -1, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        ((TextView) v).setText(genreArray[i]);
                        if (i != 0)
                            selectedGenreId = Integer.parseInt(Constants.genreList.get(i - 1).getGenreId());
                        else
                            selectedGenreId = 0;
                        dialogInterface.dismiss();
                    }
                });
                builder.show();
            }
        });

        //setup tv category spinner
        List<String> tvCategoryList = new ArrayList<>();
        if (Constants.tvCategoryList != null){
            tvCategoryList.add(0, "All Categories");
            for (int i = 0; i < Constants.tvCategoryList.size(); i++) {
                tvCategoryList.add((i + 1), Constants.tvCategoryList.get(i).getLiveTvCategory());
            }
        }
        final String[] tvCategoryArray = new String[tvCategoryList.size()];
        for (int i = 0; i < tvCategoryList.size(); i++) {
            tvCategoryArray[i] = tvCategoryList.get(i);
        }

        tvCategorySpinner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(SearchActivity.this);
                builder.setTitle("Select Tv Category");
                builder.setSingleChoiceItems(tvCategoryArray, -1, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        ((TextView) v).setText(tvCategoryArray[i]);
                        if (i != 0)
                            selectedTvCategoryId = Integer.parseInt(Constants.tvCategoryList.get(i - 1).getLiveTvCategoryId());
                        else
                            selectedTvCategoryId = 0;
                        dialogInterface.dismiss();
                    }
                });
                builder.show();
            }
        });


        //setup country spinner
        final List<String> countryList = new ArrayList<>();
        if (Constants.countryList != null) {
            countryList.add(0, "Todos los programas");
            for (int i = 0; i < Constants.countryList.size(); i++) {
                countryList.add((i + 1), Constants.countryList.get(i).getName());
            }
        }

        final String[] countryArray = new String[(countryList.size())];
        for (int i = 0; i < countryList.size(); i++) {
            countryArray[i] = countryList.get(i);
        }
        countrySpinner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(SearchActivity.this);
                builder.setTitle("Selecciona el programa");
                builder.setSingleChoiceItems(countryArray, -1, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        ((TextView) v).setText(countryArray[i]);
                        if (i != 0)
                            selectedCountryId = Integer.parseInt(Constants.countryList.get(i - 1).getCountryId());
                        else
                            selectedCountryId = 0;
                        dialogInterface.dismiss();
                    }
                });
                builder.show();
            }
        });

        range_tv = findViewById(R.id.rangeTV);
        rangeLayout = findViewById(R.id.range_picker_layout);
        range_seek_bar = findViewById(R.id.range_seek_bar);
        year_min = findViewById(R.id.year_min);
        year_max = findViewById(R.id.year_max);
        search_edit_text = findViewById(R.id.search_text);
        //set min year and max year
        float minYear = Float.parseFloat(getString(R.string.year_range_start));
        float maxYear = (float) Calendar.getInstance().get(Calendar.YEAR);
        range_seek_bar.setValueFrom(minYear);
        range_seek_bar.setValueTo(maxYear);
        range_seek_bar.setValues(minYear, maxYear);
        range_seek_bar.addOnChangeListener((slider, value, fromUser) -> {
            java.util.List<Float> values = slider.getValues();
            year_min.setText(String.valueOf(Math.round(values.get(0))));
            year_max.setText(String.valueOf(Math.round(values.get(1))));
        });

        search_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                search();
            }
        });
        clear_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void search() {
        String searchType = "";
        String search_text = search_edit_text.getText().toString();
        if (selectedType[0]) searchType+="movie";
        if (selectedType[1]) searchType+="tvseries";
        if (selectedType[2]) searchType += "live";
        int range_from =  Integer.parseInt(year_min.getText().toString());
        int range_to =  Integer.parseInt(year_max.getText().toString());

        if (TextUtils.isEmpty(search_text) && TextUtils.isEmpty(searchType)) {
            new ToastMsg(SearchActivity.this).toastIconError(getResources()
                    .getString(R.string.searcHError_message));
            return;
        }else if (!new NetworkInst(SearchActivity.this).isNetworkAvailable()) {
            new ToastMsg(SearchActivity.this).toastIconError(getResources()
                    .getString(R.string.no_internet));
            return;
        }

        Intent searchIntent = new Intent(SearchActivity.this, SearchResultActivity.class);
        searchIntent.putExtra("q", search_text);
        searchIntent.putExtra("type", searchType);
        searchIntent.putExtra("range_to", range_to);
        searchIntent.putExtra("range_from", range_from);
        searchIntent.putExtra("tv_category_id", selectedTvCategoryId);
        searchIntent.putExtra("genre_id", selectedGenreId);
        searchIntent.putExtra("country_id", selectedCountryId);
        startActivity(searchIntent);
    }

    public void btToggleClick(View view) {
        if (view instanceof Button) {
            Button b = (Button) view;
            if (b.isSelected()) {
                b.setTextColor(ContextCompat.getColor(this, R.color.grey_40));
                if (b.getText().equals(getResources().getString(R.string.movie))) {
                    selectedType[0] = false;
                    if (!selectedType[1]){
                        rangeLayout.setVisibility(View.GONE);
                        range_tv.setVisibility(View.GONE);
                        genreLayout.setVisibility(View.GONE);
                        genreSpinner.setVisibility(View.GONE);
                        countryLayout.setVisibility(View.GONE);
                        countrySpinner.setVisibility(View.GONE);
                    }
                } else if (b.getText().equals(getResources().getString(R.string.tv_series))) {
                    selectedType[1] = false;
                    if (!selectedType[0] ){
                        rangeLayout.setVisibility(View.GONE);
                        range_tv.setVisibility(View.GONE);
                        genreLayout.setVisibility(View.GONE);
                        genreSpinner.setVisibility(View.GONE);
                        countryLayout.setVisibility(View.GONE);
                        countrySpinner.setVisibility(View.GONE);
                    }
                } else if (b.getText().equals(getResources().getString(R.string.live_tv))) {
                    selectedType[2] = false;
                    tvCategoryLayout.setVisibility(View.GONE);
                    tvCategorySpinner.setVisibility(View.GONE);
                }

            } else {
                b.setTextColor(ContextCompat.getColor(this, R.color.white));
                if (b.getText().equals(getResources().getString(R.string.movie))) {
                    selectedType[0] = true;
                    rangeLayout.setVisibility(View.VISIBLE);
                    range_tv.setVisibility(View.VISIBLE);
                    genreLayout.setVisibility(View.VISIBLE);
                    genreSpinner.setVisibility(View.VISIBLE);
                    countryLayout.setVisibility(View.VISIBLE);
                    countrySpinner.setVisibility(View.VISIBLE);
                } else if (b.getText().equals(getResources().getString(R.string.tv_series))) {
                    selectedType[1] = true;
                    rangeLayout.setVisibility(View.VISIBLE);
                    range_tv.setVisibility(View.VISIBLE);
                    genreLayout.setVisibility(View.VISIBLE);
                    genreSpinner.setVisibility(View.VISIBLE);
                    countryLayout.setVisibility(View.VISIBLE);
                    countrySpinner.setVisibility(View.VISIBLE);
                } else if (b.getText().equals(getResources().getString(R.string.live_tv))) {
                    selectedType[2] = true;
                    tvCategoryLayout.setVisibility(View.VISIBLE);
                    tvCategorySpinner.setVisibility(View.VISIBLE);
                }
            }
            b.setSelected(!b.isSelected());
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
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

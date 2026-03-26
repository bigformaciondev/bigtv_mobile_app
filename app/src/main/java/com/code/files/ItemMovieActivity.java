package com.code.files;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.code.files.adapters.CommonGridAdapter;
import com.code.files.database.DatabaseHelper;
import com.code.files.database.config.ConfigViewModel;
import com.code.files.models.CommonModels;
import com.code.files.models.home_content.Video;
import com.code.files.network.RetrofitClient;
import com.code.files.network.apis.MovieApi;
import com.code.files.network.model.config.AdsConfig;
import com.code.files.utils.Constants;
import com.code.files.utils.HelperUtils;
import com.code.files.utils.NetworkInst;
import com.code.files.utils.PreferenceUtils;
import com.code.files.utils.RtlUtils;
import com.code.files.utils.SpacingItemDecoration;
import com.code.files.utils.Tools;
import com.code.files.utils.ads.BannerAds;
import com.code.files.utils.ads.PopUpAds;
import com.volcaniccoder.bottomify.BottomifyNavigationView;
import com.volcaniccoder.bottomify.OnNavigationItemChangeListener;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.bigtvbox.mobile.R;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class ItemMovieActivity extends AppCompatActivity {
    public static final String INTENT_TYPE_STAR = "star";
    public static final String INTENT_TYPE_GENRE = "genre";
    public static final String INTENT_TYPE_COUNTRY = "star";


    private ShimmerFrameLayout shimmerFrameLayout;
    private RecyclerView recyclerView;
    private CommonGridAdapter mAdapter;
    private List<CommonModels> list = new ArrayList<>();

    private boolean isLoading = false;
    private ProgressBar progressBar;
    /** Siguiente página a pedir al API (1-based). Solo avanza tras una respuesta exitosa con ítems. */
    private int nextPage = 1;
    /** Quedan más páginas en el servidor (respuesta vacía → false). */
    private boolean hasMorePages = true;
    /** Umbral de ítems respecto al final del grid para precargar la siguiente página. */
    private static final int PAGE_PRELOAD_THRESHOLD = 9;
    private SwipeRefreshLayout swipeRefreshLayout;
    private String id = "", type = "";
    private CoordinatorLayout coordinatorLayout;
    private TextView tvNoItem;
    private RelativeLayout adView;
    private FirebaseAnalytics mFirebaseAnalytics;
    private HelperUtils helperUtils;
    private boolean vpnStatus;
    private ConfigViewModel configViewModel;

    @Override
    protected void onResume() {
        super.onResume();
        //check vpn connection
        helperUtils = new HelperUtils(ItemMovieActivity.this);
        vpnStatus = helperUtils.isVpnConnectionAvailable();
        if (vpnStatus) {
            helperUtils.showWarningDialog(ItemMovieActivity.this, getString(R.string.vpn_detected), getString(R.string.close_vpn));

        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        //check vpn connection
        helperUtils = new HelperUtils(ItemMovieActivity.this);
        vpnStatus = helperUtils.isVpnConnectionAvailable();
        if (vpnStatus) {
            helperUtils.showWarningDialog(ItemMovieActivity.this, getString(R.string.vpn_detected), getString(R.string.close_vpn));
            return;
        }
    }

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
        setContentView(R.layout.activity_item_show);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        configViewModel = new ViewModelProvider(ItemMovieActivity.this).get(ConfigViewModel.class);

        //check vpn connection
        helperUtils = new HelperUtils(ItemMovieActivity.this);
        vpnStatus = helperUtils.isVpnConnectionAvailable();
        if (vpnStatus) {
            helperUtils.showWarningDialog(ItemMovieActivity.this, getString(R.string.vpn_detected), getString(R.string.close_vpn));
            return;
        }

        // Mismo fondo que la barra de navegación; título y flecha en negro
        if (isDark) {
            toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window_light));
        } else {
            toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
        }

        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(getIntent().getStringExtra("title"));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        int textColor = isDark ? ContextCompat.getColor(this, R.color.white) : ContextCompat.getColor(this, R.color.black);
        toolbar.setTitleTextColor(textColor);
        Drawable navIcon = toolbar.getNavigationIcon();
        if (navIcon != null) {
            navIcon = DrawableCompat.wrap(navIcon.mutate());
            DrawableCompat.setTint(navIcon, textColor);
            toolbar.setNavigationIcon(navIcon);
        }

        //---analytics-----------
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        Bundle bundle = new Bundle();
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, "id");
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, "movie_activity");
        bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "activity");
        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);


        adView = findViewById(R.id.adView);
        coordinatorLayout = findViewById(R.id.coordinator_lyt);
        progressBar = findViewById(R.id.item_progress_bar);
        shimmerFrameLayout = findViewById(R.id.shimmer_view_container);
        shimmerFrameLayout.startShimmer();

        swipeRefreshLayout = findViewById(R.id.swipe_layout);
        tvNoItem = findViewById(R.id.tv_noitem);

        if (isDark) {
            View mainContent = findViewById(R.id.main_content);
            if (mainContent != null) {
                mainContent.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window_light));
            }
            View decor = getWindow().getDecorView();
            Runnable r = () -> {
                if (isFinishing()) return;
                if (swipeRefreshLayout != null) {
                    swipeRefreshLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window));
                    swipeRefreshLayout.setColorSchemeColors(
                            ContextCompat.getColor(this, R.color.bigtv_accent_blue),
                            ContextCompat.getColor(this, R.color.white));
                    swipeRefreshLayout.setProgressBackgroundColorSchemeColor(
                            ContextCompat.getColor(this, R.color.drawer_dark_mode_card_bg_dark));
                }
                if (coordinatorLayout != null) {
                    coordinatorLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window));
                }
            };
            decor.post(r);
            decor.postDelayed(r, 50);
            decor.postDelayed(r, 250);
        }

        //----movie's recycler view-----------------
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        recyclerView.addItemDecoration(new SpacingItemDecoration(3, Tools.dpToPx(this, 8), true));
        recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(true);

        mAdapter = new CommonGridAdapter(this, list, PreferenceUtils.isMandatoryLogin(configViewModel),
                R.layout.item_grid_a_la_carta_video);
        recyclerView.setAdapter(mAdapter);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                super.onScrolled(rv, dx, dy);
                if (dy <= 0 || isLoading || !hasMorePages) {
                    return;
                }
                GridLayoutManager lm = (GridLayoutManager) rv.getLayoutManager();
                if (lm == null) {
                    return;
                }
                int total = lm.getItemCount();
                int lastVisible = lm.findLastVisibleItemPosition();
                if (total > 0 && lastVisible >= total - PAGE_PRELOAD_THRESHOLD) {
                    requestNextVideoPage();
                }
            }
        });

        id = getIntent().getStringExtra("id");
        type = getIntent().getStringExtra("type");

        if (new NetworkInst(this).isNetworkAvailable()) {
            initData();
        } else {
            tvNoItem.setText(getString(R.string.no_internet));
            shimmerFrameLayout.stopShimmer();
            shimmerFrameLayout.setVisibility(View.GONE);
            coordinatorLayout.setVisibility(View.VISIBLE);
        }


        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                coordinatorLayout.setVisibility(View.GONE);

                nextPage = 1;
                hasMorePages = true;

                list.clear();
                recyclerView.removeAllViews();
                mAdapter.notifyDataSetChanged();

                if (new NetworkInst(ItemMovieActivity.this).isNetworkAvailable()) {
                    initData();
                } else {
                    tvNoItem.setText(getString(R.string.no_internet));
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    coordinatorLayout.setVisibility(View.VISIBLE);
                }
            }
        });

        // Barra igual que Home: dark/light según tema + iconos outline/filled
        BottomifyNavigationView navDark = findViewById(R.id.bottomify_nav);
        BottomifyNavigationView navLight = findViewById(R.id.bottomify_nav_light);
        int activeIndex = 3;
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

        loadAd();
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

    private void getMovieByStarId(String id, final int requestedPage) {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        MovieApi api = retrofit.create(MovieApi.class);
        Call<List<Video>> call = api.getMovieByStarId(AppConfig.API_KEY, id, requestedPage);
        call.enqueue(new Callback<List<Video>>() {
            @Override
            public void onResponse(Call<List<Video>> call, Response<List<Video>> response) {
                if (response.code() == 200) {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);

                    List<Video> body = response.body();
                    if (body == null || body.isEmpty()) {
                        hasMorePages = false;
                        if (requestedPage == 1 && list.isEmpty()) {
                            coordinatorLayout.setVisibility(View.VISIBLE);
                        }
                        return;
                    }
                    coordinatorLayout.setVisibility(View.GONE);
                    nextPage = requestedPage + 1;

                    appendVideosFromPage(body, requestedPage);
                } else {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    if (requestedPage == 1 && list.isEmpty()) {
                        coordinatorLayout.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Video>> call, Throwable t) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                if (requestedPage == 1 && list.isEmpty()) {
                    coordinatorLayout.setVisibility(View.VISIBLE);
                }
            }
        });
    }


    private void initData() {
        nextPage = 1;
        hasMorePages = true;
        isLoading = true;
        if (id == null) {
            getMovie(1);
        } else if ("country".equals(type)) {
            getMovieByCountryId(id, 1);
        } else if (type != null && type.equalsIgnoreCase(INTENT_TYPE_STAR)) {
            getMovieByStarId(id, 1);
        } else {
            getMovieByGenreId(id, 1);
        }
    }

    private void requestNextVideoPage() {
        if (isLoading || !hasMorePages) {
            return;
        }
        isLoading = true;
        progressBar.setVisibility(View.VISIBLE);
        if (id == null) {
            getMovie(nextPage);
        } else if ("country".equals(type)) {
            getMovieByCountryId(id, nextPage);
        } else if (type != null && type.equalsIgnoreCase(INTENT_TYPE_STAR)) {
            getMovieByStarId(id, nextPage);
        } else {
            getMovieByGenreId(id, nextPage);
        }
    }

    /** Añade una página en orden del API; solo {@code notifyItemRangeInserted} (sin sort ni notifyDataSetChanged). */
    private void appendVideosFromPage(List<Video> body, int requestedPage) {
        if (body == null) {
            return;
        }
        ArrayList<Video> pageVideos = new ArrayList<>();
        for (int i = 0; i < body.size(); i++) {
            if (body.get(i) != null) {
                pageVideos.add(body.get(i));
            }
        }
        if (pageVideos.isEmpty()) {
            return;
        }
        int insertStart = list.size();
        for (int i = 0; i < pageVideos.size(); i++) {
            list.add(videoToCommonModel(pageVideos.get(i)));
        }
        mAdapter.notifyItemRangeInserted(insertStart, pageVideos.size());
        if (requestedPage == 1) {
            scrollGridToTopStable();
        }
    }

    private CommonModels videoToCommonModel(Video video) {
        CommonModels models = new CommonModels();
        models.setImageUrl(video.getThumbnailUrl());
        models.setTitle(video.getTitle());
        models.setQuality(video.getVideoQuality());
        models.setReleaseDate(video.getRelease());
        if ("1".equals(video.getIsTvseries())) {
            models.setVideoType("tvseries");
        } else {
            models.setVideoType("movie");
        }
        models.setId(video.getVideosId());
        return models;
    }

    private void scrollGridToTopStable() {
        if (recyclerView == null || isFinishing()) {
            return;
        }
        recyclerView.stopScroll();
        GridLayoutManager lm = (GridLayoutManager) recyclerView.getLayoutManager();
        if (lm != null) {
            lm.scrollToPositionWithOffset(0, 0);
        }
        recyclerView.post(() -> {
            if (isFinishing() || recyclerView == null) {
                return;
            }
            recyclerView.stopScroll();
            GridLayoutManager glm = (GridLayoutManager) recyclerView.getLayoutManager();
            if (glm != null) {
                glm.scrollToPositionWithOffset(0, 0);
            }
        });
    }

    private void getMovieByGenreId(String id, final int requestedPage) {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        MovieApi api = retrofit.create(MovieApi.class);
        Call<List<Video>> call = api.getMovieByGenreId(AppConfig.API_KEY, id, requestedPage);
        call.enqueue(new Callback<List<Video>>() {
            @Override
            public void onResponse(Call<List<Video>> call, retrofit2.Response<List<Video>> response) {
                if (response.code() == 200) {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);

                    List<Video> body = response.body();
                    if (body == null || body.isEmpty()) {
                        hasMorePages = false;
                        if (requestedPage == 1 && list.isEmpty()) {
                            coordinatorLayout.setVisibility(View.VISIBLE);
                        }
                        return;
                    }
                    coordinatorLayout.setVisibility(View.GONE);
                    nextPage = requestedPage + 1;

                    appendVideosFromPage(body, requestedPage);
                } else {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    if (requestedPage == 1 && list.isEmpty()) {
                        coordinatorLayout.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Video>> call, Throwable t) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                if (requestedPage == 1 && list.isEmpty()) {
                    coordinatorLayout.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void getMovieByCountryId(String id, final int requestedPage) {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        MovieApi api = retrofit.create(MovieApi.class);
        Call<List<Video>> call = api.getMovieByCountryId(AppConfig.API_KEY, id, requestedPage);
        call.enqueue(new Callback<List<Video>>() {
            @Override
            public void onResponse(Call<List<Video>> call, retrofit2.Response<List<Video>> response) {
                if (response.code() == 200) {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);

                    List<Video> body = response.body();
                    if (body == null || body.isEmpty()) {
                        hasMorePages = false;
                        if (requestedPage == 1 && list.isEmpty()) {
                            coordinatorLayout.setVisibility(View.VISIBLE);
                        }
                        return;
                    }
                    coordinatorLayout.setVisibility(View.GONE);
                    nextPage = requestedPage + 1;

                    appendVideosFromPage(body, requestedPage);
                } else {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    if (requestedPage == 1 && list.isEmpty()) {
                        coordinatorLayout.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Video>> call, Throwable t) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                if (requestedPage == 1 && list.isEmpty()) {
                    coordinatorLayout.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void loadAd() {
        new BannerAds(this,this,  adView, configViewModel).showBannerAds();
        //new PopUpAds(this).showInterstitialAd();
    }

    private void getMovie(final int requestedPage) {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        MovieApi api = retrofit.create(MovieApi.class);
        Call<List<Video>> call = api.getMovies(AppConfig.API_KEY, requestedPage);
        call.enqueue(new Callback<List<Video>>() {
            @Override
            public void onResponse(Call<List<Video>> call, retrofit2.Response<List<Video>> response) {
                if (response.code() == 200) {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);

                    List<Video> body = response.body();
                    if (body == null || body.isEmpty()) {
                        hasMorePages = false;
                        if (requestedPage == 1 && list.isEmpty()) {
                            coordinatorLayout.setVisibility(View.VISIBLE);
                        }
                        return;
                    }
                    coordinatorLayout.setVisibility(View.GONE);
                    nextPage = requestedPage + 1;

                    appendVideosFromPage(body, requestedPage);
                } else {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    if (requestedPage == 1 && list.isEmpty()) {
                        coordinatorLayout.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Video>> call, Throwable t) {
                isLoading = false;
                progressBar.setVisibility(View.GONE);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                if (requestedPage == 1 && list.isEmpty()) {
                    coordinatorLayout.setVisibility(View.VISIBLE);
                }
            }
        });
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

}

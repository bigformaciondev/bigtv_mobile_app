package com.code.files.fragments;


import androidx.core.content.ContextCompat;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.code.files.AppConfig;
import com.code.files.SplashScreenActivity;
import com.code.files.StripePaymentActivity;
import com.code.files.adapters.ContinueWatchingAdapter;
import com.code.files.adapters.CountryAdapter;
import com.code.files.adapters.GenreAdapter;
import com.code.files.adapters.GenreHomeAdapter;
import com.code.files.adapters.HiloMusicalHomeAdapter;
import com.code.files.adapters.HomePageAdapter;
import com.code.files.adapters.LiveTvHomeAdapter;
import com.code.files.adapters.PopularStarAdapter;
import com.code.files.adapters.SearchAdapter;
import com.code.files.adapters.SliderAdapter;
import com.code.files.database.DatabaseHelper;
import com.code.files.database.config.ConfigViewModel;
import com.code.files.database.continueWatching.ContinueWatchingModel;
import com.code.files.database.continueWatching.ContinueWatchingViewModel;
import com.code.files.database.homeContent.HomeContentViewModel;
import com.code.files.network.apis.HomeContentApi;
import com.code.files.network.apis.LiveTvApi;
import com.code.files.network.apis.SearchApi;
import com.code.files.network.model.Channel;
import com.code.files.network.model.LiveTvCategory;
import com.code.files.network.model.CommonModel;
import com.code.files.network.model.SearchModel;
import com.code.files.network.model.TvModel;
import com.code.files.network.model.config.AdsConfig;
import com.code.files.network.model.config.Configuration;
import com.code.files.utils.PreferenceUtils;
import com.code.files.utils.ads.BannerAds;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.github.islamkhsh.CardSliderViewPager;
import com.google.android.ads.nativetemplates.TemplateView;
import com.ixidev.gdpr.GDPRChecker;
import com.code.files.DetailsActivity;
import com.code.files.ItemMovieActivity;
import com.code.files.ItemSeriesActivity;
import com.code.files.ItemTVActivity;
import com.code.files.LoginActivity;
import com.code.files.MainActivity;
import com.code.files.nav_fragments.MainHomeFragment;
import com.bigtvbox.mobile.R;
import com.code.files.models.home_content.PopularStars;
import com.code.files.models.home_content.Slide;
import com.code.files.models.home_content.Slider;
import com.code.files.models.CommonModels;
import com.code.files.models.GenreModel;
import com.code.files.models.home_content.AllCountry;
import com.code.files.models.home_content.AllGenre;
import com.code.files.models.home_content.FeaturedTvChannel;
import com.code.files.models.home_content.FeaturesGenreAndMovie;
import com.code.files.models.home_content.HomeContent;
import com.code.files.models.home_content.LatestMovie;
import com.code.files.models.home_content.LatestTvseries;
import com.code.files.models.home_content.Video;
import com.code.files.network.RetrofitClient;
import com.code.files.utils.HelperUtils;
import com.code.files.utils.Constants;
import com.code.files.utils.NetworkInst;
import com.code.files.utils.SpacingItemDecoration;
import com.code.files.utils.Tools;
import com.code.files.listener.InPlaceSearchCollapsible;
import com.code.files.utils.SearchBarHelper;
import com.code.files.utils.ads.NativeAds;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;


public class HomeFragment extends Fragment implements InPlaceSearchCollapsible {

    CardSliderViewPager cViewPager;
    private ArrayList<CommonModels> listSlider = new ArrayList<>();
    private Timer timer;

    private ShimmerFrameLayout shimmerFrameLayout;
    private RecyclerView recyclerViewMovie, recyclerViewTv, recyclerViewTvSeries, recyclerViewGenre, recyclerViewContinueWatching;
    private LinearLayout continueWatchingLayout;
    private RecyclerView genreRv;
    private RecyclerView countryRv;
    private RecyclerView popularStarsRv;
    private GenreAdapter genreAdapter;
    private CountryAdapter countryAdapter;
    private PopularStarAdapter popularStarAdapter;
    private RelativeLayout genreLayout, countryLayout;
    private HomePageAdapter adapterSeries;
    private HiloMusicalHomeAdapter hiloMusicalAdapter;
    private LiveTvHomeAdapter adapterTv;
    private List<CommonModels> listMovie = new ArrayList<>();
    private List<CommonModels> listTv = new ArrayList<>();
    private List<CommonModels> listSeries = new ArrayList<>();
    private List<CommonModels> genreList = new ArrayList<>();
    private List<CommonModels> countryList = new ArrayList<>();
    private List<PopularStars> popularStarsList = new ArrayList<>();
    private Button btnMoreMovie, btnMoreTv, btnMoreSeries, btnContinueWatchingClear;

    private TextView tvNoItem;
    private CoordinatorLayout coordinatorLayout;
    private SwipeRefreshLayout swipeRefreshLayout;
    private NestedScrollView scrollView;

    private RelativeLayout adView, adView1, startappNativeAdView, admobNativeAdContainer;
    private TemplateView admobNativeAdView;
    private List<GenreModel> listGenre = new ArrayList<>();

    private GenreHomeAdapter genreHomeAdapter;
    private View sliderLayout;

    private MainActivity activity;
    private LinearLayout searchRootLayout;

    private CardView searchBar;
    private ImageView menuIv, searchIv;
    private TextView pageTitle;
    private DatabaseHelper db;
    private HomeContentViewModel homeContentViewModel;
    private HomeContent homeContent = null;
    private RelativeLayout popular_stars_layout, featuredTVLayout, movieLayout, tvSeriesLayout;
    private View mainContentContainer;
    private View searchResultsInclude;
    private RecyclerView searchResultsRv;
    private SearchAdapter searchAdapter;
    private List<CommonModel> searchResultsList = new ArrayList<>();
    private ContinueWatchingViewModel continueWatchingViewModel;
    private ContinueWatchingAdapter continueWatchingAdapter;
    private ConfigViewModel configViewModel;
    private Configuration configData;
    private boolean isMandaToryLogin = false;



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        activity = (MainActivity) getActivity();

        return inflater.inflate(R.layout.fragment_home, null);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = DatabaseHelper.getInstance(getContext());

        adView = view.findViewById(R.id.adView);
        adView1 = view.findViewById(R.id.adView1);
        admobNativeAdView = view.findViewById(R.id.admob_nativead_template);
        startappNativeAdView = view.findViewById(R.id.startappNativeAdContainer);
        btnMoreSeries = view.findViewById(R.id.btn_more_series);
        btnMoreTv = view.findViewById(R.id.btn_more_tv);
        btnMoreMovie = view.findViewById(R.id.btn_more_movie);
        btnContinueWatchingClear = view.findViewById(R.id.continue_watching_clear_btn);
        shimmerFrameLayout = view.findViewById(R.id.shimmer_view_container);
        tvNoItem = view.findViewById(R.id.tv_noitem);
        coordinatorLayout = view.findViewById(R.id.coordinator_lyt);
        swipeRefreshLayout = view.findViewById(R.id.swipe_layout);
        scrollView = view.findViewById(R.id.scrollView);
        sliderLayout = view.findViewById(R.id.slider_layout);
        genreRv = view.findViewById(R.id.genre_rv);
        countryRv = view.findViewById(R.id.country_rv);
        genreLayout = view.findViewById(R.id.genre_layout);
        popularStarsRv = view.findViewById(R.id.popular_stars_rv);
        countryLayout = view.findViewById(R.id.country_layout);
        cViewPager = view.findViewById(R.id.c_viewPager);
        searchRootLayout = view.findViewById(R.id.search_root_layout);
        searchBar = view.findViewById(R.id.search_bar);
        mainContentContainer = view.findViewById(R.id.main_content_container);
        searchResultsInclude = view.findViewById(R.id.search_results_include);
        searchResultsRv = searchResultsInclude != null ? searchResultsInclude.findViewById(R.id.search_results_rv) : null;
        menuIv = view.findViewById(R.id.bt_menu);
        pageTitle = view.findViewById(R.id.page_title_tv);
        searchIv = view.findViewById(R.id.search_iv);
        continueWatchingLayout = view.findViewById(R.id.continueWatchingLayout);
        recyclerViewContinueWatching = view.findViewById(R.id.recyclerViewContinueWatching);
        popular_stars_layout = view.findViewById(R.id.popular_stars_layout);
        featuredTVLayout = view.findViewById(R.id.featuredTvLayout);
        movieLayout = view.findViewById(R.id.movieLayout);
        tvSeriesLayout = view.findViewById(R.id.tvSeriesLayout);

        //config view Model
        configViewModel = new ViewModelProvider(getActivity()).get(ConfigViewModel.class);
        configData = configViewModel.getConfigData();
        if (configData != null && configData.getAppConfig() != null) {
            isMandaToryLogin = configData.getAppConfig().getMandatoryLogin();
            if (configData.getAppConfig().getGenreVisible()) {
                genreLayout.setVisibility(View.VISIBLE);
            } else {
                genreLayout.setVisibility(View.GONE);
            }
            if (configData.getAppConfig().getCountryVisible()) {
                countryLayout.setVisibility(View.VISIBLE);
            } else {
                countryLayout.setVisibility(View.GONE);
            }
        } else {
            // Config todavía no lista: evitar NPE y no mostrar secciones condicionadas
            genreLayout.setVisibility(View.GONE);
            countryLayout.setVisibility(View.GONE);
        }
        configViewModel.getConfigLiveData().observe(getViewLifecycleOwner(), cfg -> {
            configData = cfg;
            if (cfg != null && cfg.getAppConfig() != null) {
                isMandaToryLogin = cfg.getAppConfig().getMandatoryLogin();
                genreLayout.setVisibility(cfg.getAppConfig().getGenreVisible() ? View.VISIBLE : View.GONE);
                countryLayout.setVisibility(cfg.getAppConfig().getCountryVisible() ? View.VISIBLE : View.GONE);
                // Si ya tenemos contenido, re-renderiza ahora que llegó la config
                if (homeContent != null) {
                    populateViews();
                }
            }
        });

        // BiGtv branding: "BiG" bold + "tv" regular
        SpannableString bigTvTitle = new SpannableString("BiGtv");
        bigTvTitle.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), 0, 3, 0);
        pageTitle.setText(bigTvTitle);

        if (activity.isDark) {
            pageTitle.setTextColor(ContextCompat.getColor(activity, R.color.white));
            searchBar.setCardBackgroundColor(ContextCompat.getColor(activity, R.color.black_window_light));
            menuIv.setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.ic_menu));
            searchIv.setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.ic_search_white));
            // Títulos de sección del home: blanco en modo oscuro (congruente con el resto de la app)
            int whiteColor = ContextCompat.getColor(activity, R.color.white);
            applyDarkModeToSectionTitles(view, whiteColor);
        }

        if (mainContentContainer != null && searchResultsInclude != null && searchResultsRv != null) {
            searchAdapter = new SearchAdapter(searchResultsList, activity);
            searchAdapter.setOnItemClickListener(this::onSearchResultClick);
            searchResultsRv.setLayoutManager(new GridLayoutManager(activity, 3));
            searchResultsRv.addItemDecoration(new SpacingItemDecoration(3, Tools.dpToPx(activity, 8), true));
            searchResultsRv.setAdapter(searchAdapter);
            SearchBarHelper.setupSearchBarInPlace(searchBar, activity, mainContentContainer,
                    searchResultsInclude, this::fetchAndDisplaySearchResults);
        } else {
            SearchBarHelper.setupSearchBar(searchBar, activity);
        }

        //----init timer slider--------------------
        timer = new Timer();

        //----btn click-------------
        btnClick();

        /*----continue Watching view----*/
        continueWatchingViewModel = new ViewModelProvider(getActivity()).get(ContinueWatchingViewModel.class);
        continueWatchingViewModel.getAllContents().observe(getViewLifecycleOwner(), items -> {
            if (items.size() > 0) {
                Collections.reverse(items);
                continueWatchingLayout.setVisibility(View.VISIBLE);
                if (continueWatchingAdapter == null) {
                    continueWatchingAdapter = new ContinueWatchingAdapter(getContext(), items);
                    recyclerViewContinueWatching.setLayoutManager(new LinearLayoutManager(activity, RecyclerView.HORIZONTAL, false));
                    recyclerViewContinueWatching.setHasFixedSize(true);
                    recyclerViewContinueWatching.setNestedScrollingEnabled(false);
                    recyclerViewContinueWatching.setAdapter(continueWatchingAdapter);
                } else {
                    continueWatchingAdapter.updateData(items);
                }

            } else {
                recyclerViewContinueWatching.removeAllViews();
                continueWatchingLayout.setVisibility(View.GONE);
            }
        });


        // --- genre recycler view ---------
        genreRv.setLayoutManager(new LinearLayoutManager(activity, RecyclerView.HORIZONTAL, false));
        genreRv.setHasFixedSize(true);
        genreRv.setNestedScrollingEnabled(false);
        genreAdapter = new GenreAdapter(getActivity(), genreList, "genre", "home");
        genreRv.setAdapter(genreAdapter);

        // --- country recycler view ---------
        countryRv.setLayoutManager(new LinearLayoutManager(activity, RecyclerView.HORIZONTAL, false));
        countryRv.setHasFixedSize(true);
        countryRv.setNestedScrollingEnabled(false);
        countryAdapter = new CountryAdapter(getActivity(), countryList, "home");
        countryRv.setAdapter(countryAdapter);

        // --- popular stars recycler view ---------
        popularStarsRv.setLayoutManager(new LinearLayoutManager(activity, RecyclerView.HORIZONTAL, false));
        popularStarsRv.setHasFixedSize(true);
        popularStarsRv.setNestedScrollingEnabled(false);
        popularStarAdapter = new PopularStarAdapter(activity, popularStarsList);
        popularStarsRv.setAdapter(popularStarAdapter);


        //----featured tv recycler view-----------------
        recyclerViewTv = view.findViewById(R.id.recyclerViewTv);
        recyclerViewTv.setLayoutManager(new LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewTv.setHasFixedSize(true);
        recyclerViewTv.setNestedScrollingEnabled(false);
        adapterTv = new LiveTvHomeAdapter(getActivity(), configViewModel, listTv, "MainActivity",  isMandaToryLogin);
        recyclerViewTv.setAdapter(adapterTv);

        //----movie's recycler view (Hilo Musical: circular items)-----------------
        recyclerViewMovie = view.findViewById(R.id.recyclerView);
        recyclerViewMovie.setLayoutManager(new LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewMovie.setHasFixedSize(true);
        recyclerViewMovie.setNestedScrollingEnabled(false);
        hiloMusicalAdapter = new HiloMusicalHomeAdapter(isMandaToryLogin, this::openVideoFromHome);
        recyclerViewMovie.setAdapter(hiloMusicalAdapter);

        //----series's recycler view-----------------
        recyclerViewTvSeries = view.findViewById(R.id.recyclerViewTvSeries);
        recyclerViewTvSeries.setLayoutManager(new LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewTvSeries.setHasFixedSize(true);
        recyclerViewTvSeries.setNestedScrollingEnabled(false);
        adapterSeries = new HomePageAdapter(activity, listSeries, isMandaToryLogin, this::openVideoFromHome);
        recyclerViewTvSeries.setAdapter(adapterSeries);

        //----genre's recycler view (Explorar a la carta: categorías con carruseles de vídeos)----
        recyclerViewGenre = view.findViewById(R.id.recyclerView_by_genre);
        recyclerViewGenre.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewGenre.setHasFixedSize(true);
        recyclerViewGenre.setNestedScrollingEnabled(false);
        genreHomeAdapter = new GenreHomeAdapter(
                new ArrayList<>(),
                isMandaToryLogin,
                requireActivity(),
                this::onGenreSectionVideoClick
        );
        recyclerViewGenre.setAdapter(genreHomeAdapter);

        View btnMoreCountry = view.findViewById(R.id.btn_more_country);
        if (btnMoreCountry != null) {
            btnMoreCountry.setOnClickListener(v -> {
                Fragment parent = getParentFragment();
                if (parent instanceof MainHomeFragment) {
                    ((MainHomeFragment) parent).switchToALaCartaTab();
                }
            });
        }

        shimmerFrameLayout.startShimmer();

        //home content live data
        homeContentViewModel = new ViewModelProvider(getActivity()).get(HomeContentViewModel.class);
        homeContentViewModel.getAllContents().observe(getViewLifecycleOwner(), new Observer<HomeContent>() {
            @Override
            public void onChanged(HomeContent data) {
                if (data != null) {
                    //populate screen with data
                    homeContent = data;
                    populateViews();
                    Log.e("HomeContentDatabase", "onChanged");
                }
            }
        });


        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                genreList.clear();
                countryList.clear();
                listMovie.clear();
                listSeries.clear();
                listSlider.clear();
                listTv.clear();
                listGenre.clear();
                popularStarsList.clear();

                if (new NetworkInst(getContext()).isNetworkAvailable()) {
                    getHomeContentDataFromServer();
                } else {
                    tvNoItem.setText(getString(R.string.no_internet));
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    coordinatorLayout.setVisibility(View.VISIBLE);
                    scrollView.setVisibility(View.GONE);
                }
            }
        });


        scrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (scrollY < oldScrollY) { // up
                    animateSearchBar(false);
                }
                if (scrollY > oldScrollY) { // down
                    animateSearchBar(true);
                }
            }
        });

        getAdDetails();

        getHomeContentDataFromServer();

    }

    private static final String TAG_DETAILS_FLOW = "DetailsFlow";

    /**
     * Llamado al pulsar un vídeo en la sección de categorías (a la carta).
     * Se usa requireActivity() en el momento del clic para evitar contexto inválido.
     */
    private void onGenreSectionVideoClick(String vType, String id) {
        Log.d(TAG_DETAILS_FLOW, "onGenreSectionVideoClick vType=" + vType + " id=" + id + " isAdded=" + isAdded());
        if (id == null || id.isEmpty()) {
            Log.w(TAG_DETAILS_FLOW, "onGenreSectionVideoClick: id null or empty, skipping");
            return;
        }
        if (!isAdded()) {
            Log.w(TAG_DETAILS_FLOW, "onGenreSectionVideoClick: fragment not added, skipping");
            return;
        }
        try {
            android.app.Activity act = requireActivity();
            if (isMandaToryLogin && !PreferenceUtils.isLoggedIn(act)) {
                Log.d(TAG_DETAILS_FLOW, "onGenreSectionVideoClick: mandatory login, starting LoginActivity");
                startActivity(new Intent(act, LoginActivity.class));
                return;
            }
            Intent intent = new Intent(act, DetailsActivity.class);
            intent.putExtra("vType", vType != null ? vType : "movie");
            intent.putExtra("id", id);
            Log.d(TAG_DETAILS_FLOW, "onGenreSectionVideoClick: starting DetailsActivity with id=" + id + " vType=" + intent.getStringExtra("vType"));
            act.startActivity(intent);
        } catch (IllegalStateException e) {
            Log.w(TAG_DETAILS_FLOW, "onGenreSectionVideoClick: IllegalStateException " + e.getMessage());
        }
    }

    /** Usado por otras secciones del home (películas, series) para abrir detalle. */
    private void openVideoFromHome(String vType, String id) {
        onGenreSectionVideoClick(vType, id);
    }

    private void populateViews() {
        if (homeContent == null) {
            //tvNoItem.setText(getString(R.string.no_internet));
            shimmerFrameLayout.startShimmer();
            shimmerFrameLayout.setVisibility(View.VISIBLE);
            return;
        }
        swipeRefreshLayout.setRefreshing(false);
        shimmerFrameLayout.stopShimmer();
        shimmerFrameLayout.setVisibility(View.GONE);
        scrollView.setVisibility(View.VISIBLE);
        coordinatorLayout.setVisibility(View.GONE);

        genreList.clear();
        countryList.clear();
        listMovie.clear();
        listSeries.clear();
        listSlider.clear();
        listTv.clear();
        listGenre.clear();
        popularStarsList.clear();

        // ========== "Explora los últimos programas" = Últimos videos de En directo ==========
        applyUltimosEnDirectoToCarousel(homeContent);

        // Hilos musicales: última películas/series desde homeContent
        listMovie.clear();
        if (homeContent.getLatestMovies() != null && homeContent.getLatestMovies().size() > 0) {
            for (int i = 0; i < homeContent.getLatestMovies().size(); i++) {
                LatestMovie movie = homeContent.getLatestMovies().get(i);
                CommonModels models = new CommonModels();
                models.setImageUrl(movie.getThumbnailUrl());
                models.setTitle(movie.getTitle());
                models.setVideoType("movie");
                models.setReleaseDate(movie.getRelease());
                models.setQuality(movie.getVideoQuality());
                models.setId(movie.getVideosId());
                models.setIsPaid(movie.getIsPaid());
                listMovie.add(models);
            }
        }
        if (homeContent.getLatestTvseries() != null) {
            for (int i = 0; i < homeContent.getLatestTvseries().size(); i++) {
                LatestTvseries tvSeries = homeContent.getLatestTvseries().get(i);
                CommonModels models = new CommonModels();
                models.setImageUrl(tvSeries.getThumbnailUrl());
                models.setTitle(tvSeries.getTitle());
                models.setVideoType("tvseries");
                models.setReleaseDate(tvSeries.getRelease());
                models.setQuality(tvSeries.getVideoQuality());
                models.setId(tvSeries.getVideosId());
                models.setIsPaid(tvSeries.getIsPaid());
                listMovie.add(models);
            }
        }
        if (!listMovie.isEmpty()) {
            HelperUtils.sortCommonModelsByTitleAsc(listMovie);
            movieLayout.setVisibility(View.VISIBLE);
            hiloMusicalAdapter.replaceItems(listMovie);
        } else {
            movieLayout.setVisibility(View.GONE);
        }

        //genre data
        boolean genreVisible = configData != null
                && configData.getAppConfig() != null
                && configData.getAppConfig().getGenreVisible();
        if (genreVisible && homeContent.getAllGenre() != null) {
            for (int i = 0; i < homeContent.getAllGenre().size(); i++) {
                AllGenre genre = homeContent.getAllGenre().get(i);
                CommonModels models = new CommonModels();
                models.setId(genre.getGenreId());
                models.setTitle(genre.getName());
                models.setImageUrl(genre.getImageUrl());
                genreList.add(models);
            }
            genreAdapter.notifyDataSetChanged();
        } else {
            if (genreLayout != null) genreLayout.setVisibility(View.GONE);
        }

        //country data
        boolean countryVisible = configData != null
                && configData.getAppConfig() != null
                && configData.getAppConfig().getCountryVisible();
        if (countryVisible && homeContent.getAllCountry() != null) {
            for (int i = 0; i < homeContent.getAllCountry().size(); i++) {
                AllCountry country = homeContent.getAllCountry().get(i);
                CommonModels models = new CommonModels();
                models.setId(country.getCountryId());
                models.setTitle(country.getName());
                models.setImageUrl(country.getImageUrl());
                countryList.add(models);
            }
            countryAdapter.notifyDataSetChanged();
        } else {
            if (countryLayout != null) countryLayout.setVisibility(View.GONE);
        }

        //popular stars data
        if (homeContent.getPopularStarsList() != null) {
            if (homeContent.getPopularStarsList().size() > 0) {
                popular_stars_layout.setVisibility(View.VISIBLE);
                popularStarsList.addAll(homeContent.getPopularStarsList());
                popularStarAdapter.notifyDataSetChanged();
            }
        }

        //tv channel data
        if (homeContent.getFeaturedTvChannel() != null && homeContent.getFeaturedTvChannel().size() > 0) {
            for (int i = 0; i < homeContent.getFeaturedTvChannel().size(); i++) {
                FeaturedTvChannel tvChannel = homeContent.getFeaturedTvChannel().get(i);
                CommonModels models = new CommonModels();
                models.setImageUrl(tvChannel.getPosterUrl());
                models.setTitle(tvChannel.getTvName());
                models.setVideoType("tv");
                models.setId(tvChannel.getLiveTvId());
                models.setIsPaid(tvChannel.getIsPaid());
                models.setServerType(tvChannel.getStreamFrom());
                models.setStremURL(tvChannel.getStreamUrl());
                listTv.add(models);
            }
            featuredTVLayout.setVisibility(View.VISIBLE);
            adapterTv.notifyDataSetChanged();
        }

        //latest tv series
//        if (homeContent.getLatestTvseries().size() > 0) {
//            for (int i = 0; i < homeContent.getLatestTvseries().size(); i++) {
//                LatestTvseries tvSeries = homeContent.getLatestTvseries().get(i);
//                CommonModels models = new CommonModels();
//                models.setImageUrl(tvSeries.getThumbnailUrl());
//                models.setTitle(tvSeries.getTitle());
//                models.setVideoType("tvseries");
//                models.setReleaseDate(tvSeries.getRelease());
//                models.setQuality(tvSeries.getVideoQuality());
//                models.setId(tvSeries.getVideosId());
//                models.setIsPaid(tvSeries.getIsPaid());
//                listSeries.add(models);
//            }
//            tvSeriesLayout.setVisibility(View.VISIBLE);
//            adapterSeries.notifyDataSetChanged();
//        }

        //get data by genre
        if (homeContent.getFeaturesGenreAndMovie() != null) {
            for (int i = 0; i < homeContent.getFeaturesGenreAndMovie().size(); i++) {
                FeaturesGenreAndMovie genreAndMovie = homeContent.getFeaturesGenreAndMovie().get(i);
                GenreModel models = new GenreModel();

                models.setName(genreAndMovie.getName());
                models.setId(genreAndMovie.getGenreId());
                List<CommonModels> listGenreMovie = new ArrayList<>();
                if (genreAndMovie.getVideos() != null) {
                    for (int j = 0; j < genreAndMovie.getVideos().size(); j++) {
                        Video video = genreAndMovie.getVideos().get(j);
                        CommonModels commonModels = new CommonModels();

                        commonModels.setId(video.getVideosId());
                        commonModels.setTitle(video.getTitle());
                        commonModels.setIsPaid(video.getIsPaid());

                        if ("0".equals(video.getIsTvseries())) {
                            commonModels.setVideoType("movie");
                        } else {
                            commonModels.setVideoType("tvseries");
                        }

                        commonModels.setReleaseDate(video.getRelease());
                        commonModels.setQuality(video.getVideoQuality());
                        commonModels.setImageUrl(video.getThumbnailUrl());

                        listGenreMovie.add(commonModels);
                    }
                }
                HelperUtils.sortCommonModelsByTitleAsc(listGenreMovie);
                models.setList(listGenreMovie);

                listGenre.add(models);
            }
            genreHomeAdapter.replaceItems(listGenre);
        }
    }

    private static final int MAX_ULTIMOS_PROGRAMAS = 6;

    /**
     * Rellena el carrusel "Explora los últimos programas".
     * Prioridad: En directo (features_genre_and_movie) -> hilos temporales (latest_movies + latest_tvseries)
     * -> canales API -> featured_tv_channel.
     */
    private void applyUltimosEnDirectoToCarousel(HomeContent content) {
        if (!isAdded() || getActivity() == null || content == null) return;

        // Prioridad 1: videos de features_genre_and_movie (contenido En directo)
        List<CommonModels> videos = extractVideosFromFeaturesGenreAndMovie(content);
        HelperUtils.sortCommonModelsByReleaseDateDesc(videos);
        ArrayList<Slide> slides = buildSlidesFromCommonModels(videos, MAX_ULTIMOS_PROGRAMAS);
        if (!slides.isEmpty()) {
            showCarouselWithSlides(slides);
            return;
        }

        // Prioridad 2 (temporal): fallback de hilos musicales desde HomeContent.
        List<CommonModels> hilosFallback = new ArrayList<>();
        hilosFallback.addAll(extractLatestMovies(content));
        hilosFallback.addAll(extractLatestTvSeries(content));
        HelperUtils.sortCommonModelsByReleaseDateDesc(hilosFallback);
        slides = buildSlidesFromCommonModels(hilosFallback, MAX_ULTIMOS_PROGRAMAS);
        if (!slides.isEmpty()) {
            showCarouselWithSlides(slides);
            return;
        }

        // Prioridad 3: canales de all_tv_channel_by_category (async)
        fetchChannelsForCarousel(content);
    }

    private List<CommonModels> extractLatestMovies(HomeContent content) {
        List<CommonModels> result = new ArrayList<>();
        if (content.getLatestMovies() == null) return result;
        for (LatestMovie m : content.getLatestMovies()) {
            if (m == null || m.getVideosId() == null || m.getVideosId().isEmpty()) continue;
            CommonModels cm = new CommonModels();
            cm.setId(m.getVideosId());
            cm.setTitle(m.getTitle());
            cm.setImageUrl(m.getThumbnailUrl() != null ? m.getThumbnailUrl() : m.getPosterUrl());
            cm.setReleaseDate(m.getRelease());
            cm.setVideoType("movie");
            result.add(cm);
        }
        return result;
    }

    private List<CommonModels> extractLatestTvSeries(HomeContent content) {
        List<CommonModels> result = new ArrayList<>();
        if (content.getLatestTvseries() == null) return result;
        for (LatestTvseries tvs : content.getLatestTvseries()) {
            if (tvs == null || tvs.getVideosId() == null || tvs.getVideosId().isEmpty()) continue;
            CommonModels cm = new CommonModels();
            cm.setId(tvs.getVideosId());
            cm.setTitle(tvs.getTitle());
            cm.setImageUrl(tvs.getThumbnailUrl() != null ? tvs.getThumbnailUrl() : tvs.getPosterUrl());
            cm.setReleaseDate(tvs.getRelease());
            cm.setVideoType("tvseries");
            result.add(cm);
        }
        return result;
    }

    /** Solo BiG Orientación (géneros con fecha DD/MM/YY), sin hilos musicales. */
    private List<CommonModels> extractVideosFromFeaturesGenreAndMovie(HomeContent content) {
        List<CommonModels> result = new ArrayList<>();
        List<FeaturesGenreAndMovie> genres = content.getFeaturesGenreAndMovie();
        if (genres == null) return result;
        for (FeaturesGenreAndMovie g : genres) {
            if (g == null || g.getVideos() == null) continue;
            if (g.getName() == null || !g.getName().matches("\\d{1,2}/\\d{1,2}/\\d{2,4}")) continue; // solo En directo (fechas)
            String genreDate = g.getName();
            for (Video video : g.getVideos()) {
                if (video == null || "1".equals(video.getIsTvseries())) continue; // excluir series/hilos
                CommonModels model = new CommonModels();
                model.setId(video.getVideosId());
                model.setTitle(video.getTitle());
                model.setImageUrl(video.getThumbnailUrl() != null ? video.getThumbnailUrl() : video.getPosterUrl());
                model.setReleaseDate(genreDate != null ? genreDate : video.getRelease());
                model.setVideoType("movie");
                result.add(model);
            }
        }
        return result;
    }

    private ArrayList<Slide> buildSlidesFromCommonModels(List<CommonModels> items, int maxCount) {
        ArrayList<Slide> slides = new ArrayList<>();
        int limit = Math.min(maxCount, items.size());
        for (int i = 0; i < limit; i++) {
            CommonModels item = items.get(i);
            if (item == null) continue;
            String img = item.getImageUrl();
            if (img == null || img.isEmpty()) continue;
            Slide s = new Slide();
            s.setId(item.getId());
            s.setTitle(item.getTitle());
            s.setImageLink(img);
            s.setActionType(item.getVideoType() != null ? item.getVideoType() : "movie");
            s.setActionId(item.getId());
            slides.add(s);
        }
        return slides;
    }

    private ArrayList<Slide> buildSlidesFromChannels(List<Channel> channels, int maxCount) {
        ArrayList<Slide> slides = new ArrayList<>();
        int limit = Math.min(maxCount, channels.size());
        for (int i = 0; i < limit; i++) {
            Channel ch = channels.get(i);
            if (ch == null || ch.getLiveTvId() == null || ch.getLiveTvId().isEmpty()) continue;
            String img = ch.getPosterUrl() != null ? ch.getPosterUrl() : ch.getThumbnailUrl();
            if (img == null || img.isEmpty()) continue;
            Slide s = new Slide();
            s.setId(ch.getLiveTvId());
            s.setTitle(ch.getTvName());
            s.setImageLink(img);
            s.setActionType("tv");
            s.setActionId(ch.getLiveTvId());
            slides.add(s);
        }
        return slides;
    }

    private void showCarouselWithSlides(ArrayList<Slide> slides) {
        if (!isAdded() || sliderLayout == null || cViewPager == null) return;
        if (!slides.isEmpty()) {
            sliderLayout.setVisibility(View.VISIBLE);
            cViewPager.setAdapter(new SliderAdapter(slides, isMandaToryLogin, getActivity()));
        } else {
            sliderLayout.setVisibility(View.GONE);
        }
    }

    private void fetchChannelsForCarousel(final HomeContent content) {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        LiveTvApi api = retrofit.create(LiveTvApi.class);
        api.getLiveTvCategories(AppConfig.API_KEY).enqueue(new Callback<List<LiveTvCategory>>() {
            @Override
            public void onResponse(retrofit2.Call<List<LiveTvCategory>> call, retrofit2.Response<List<LiveTvCategory>> response) {
                if (!isAdded() || getActivity() == null || content == null) return;
                if (response.code() == 200 && response.body() != null) {
                    List<Channel> allChannels = new ArrayList<>();
                    for (LiveTvCategory cat : response.body()) {
                        if (cat != null && cat.getChannels() != null) {
                            allChannels.addAll(cat.getChannels());
                        }
                    }
                    HelperUtils.sortChannelsByDateDesc(allChannels);
                    ArrayList<Slide> slides = buildSlidesFromChannels(allChannels, MAX_ULTIMOS_PROGRAMAS);
                    if (!slides.isEmpty()) {
                        getActivity().runOnUiThread(() -> showCarouselWithSlides(slides));
                        return;
                    }
                }
                applyFeaturedTvToCarousel(content);
            }

            @Override
            public void onFailure(retrofit2.Call<List<LiveTvCategory>> call, Throwable t) {
                if (!isAdded() || getActivity() == null || content == null) return;
                applyFeaturedTvToCarousel(content);
            }
        });
    }

    private void applyFeaturedTvToCarousel(HomeContent content) {
        if (!isAdded() || getActivity() == null || content == null) return;
        List<FeaturedTvChannel> featured = content.getFeaturedTvChannel();
        if (featured == null || featured.isEmpty()) {
            showCarouselWithSlides(new ArrayList<>());
            return;
        }
        ArrayList<Slide> slides = new ArrayList<>();
        int limit = Math.min(MAX_ULTIMOS_PROGRAMAS, featured.size());
        for (int i = 0; i < limit; i++) {
            FeaturedTvChannel ch = featured.get(i);
            if (ch == null || ch.getLiveTvId() == null || ch.getLiveTvId().isEmpty()) continue;
            String img = ch.getPosterUrl() != null ? ch.getPosterUrl() : ch.getThumbnailUrl();
            if (img == null || img.isEmpty()) continue;
            Slide s = new Slide();
            s.setId(ch.getLiveTvId());
            s.setTitle(ch.getTvName());
            s.setImageLink(img);
            s.setActionType("tv");
            s.setActionId(ch.getLiveTvId());
            slides.add(s);
        }
        showCarouselWithSlides(slides);
    }

    private void getHomeContentDataFromServer() {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        HomeContentApi api = retrofit.create(HomeContentApi.class);
        Call<HomeContent> call = api.getHomeContent(AppConfig.API_KEY);
        call.enqueue(new Callback<HomeContent>() {
            @Override
            public void onResponse(Call<HomeContent> call, retrofit2.Response<HomeContent> response) {
                if (response.code() == 200) {

                    //insert data to room database
                    // homeContentViewModel = ViewModelProviders.of(getActivity()).get(HomeContentViewModel.class);
                    homeContent = response.body();
                    homeContent.setHomeContentId(1);
                    homeContentViewModel.insert(homeContent);

                    populateViews();
                    swipeRefreshLayout.setRefreshing(false);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    coordinatorLayout.setVisibility(View.GONE);
                    scrollView.setVisibility(View.VISIBLE);

                } else {
                    swipeRefreshLayout.setRefreshing(false);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    coordinatorLayout.setVisibility(View.VISIBLE);
                    scrollView.setVisibility(View.GONE);
                }

            }

            @Override
            public void onFailure(Call<HomeContent> call, Throwable t) {
                //              swipeRefreshLayout.setRefreshing(false);
//                shimmerFrameLayout.stopShimmer();
//                shimmerFrameLayout.setVisibility(View.GONE);
//                coordinatorLayout.setVisibility(View.VISIBLE);
//                scrollView.setVisibility(View.GONE);

            }
        });
    }

    private void loadAd() {
        ConfigViewModel configViewModel = new ViewModelProvider(getActivity()).get(ConfigViewModel.class);
        new BannerAds(getActivity(), getActivity(),  adView, configViewModel).showBannerAds();
        new NativeAds(getActivity(), getActivity(), admobNativeAdView, adView1, configViewModel).showNativeAds();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        NativeAds.releaseAdmobNativeAd();
    }

    private void btnClick() {

        btnMoreMovie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Fragment parent = getParentFragment();
                if (parent instanceof MainHomeFragment) {
                    ((MainHomeFragment) parent).switchToTab(1);
                }
            }
        });
        btnMoreTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), ItemTVActivity.class);
                intent.putExtra("title", "Live TV");
                getActivity().startActivity(intent);
            }
        });

        btnMoreSeries.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), ItemSeriesActivity.class);
                intent.putExtra("title", "TV Series");
                getActivity().startActivity(intent);
            }
        });

        btnContinueWatchingClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                continueWatchingViewModel.deleteAllContent();
            }
        });

    }

    private void getAdDetails() {
        if (configData == null || configData.getAdsConfig() == null) {
            loadAd();
            return;
        }
        AdsConfig adsConfig = configData.getAdsConfig();

        new GDPRChecker()
                .withContext(activity)
                .withPrivacyUrl(AppConfig.TERMS_URL)
                .withPublisherIds(adsConfig.getAdmobAppId())
                .check();

        loadAd();
    }

    @Override
    public void onStart() {
        super.onStart();

        menuIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                activity.openDrawer();
            }
        });

        shimmerFrameLayout.startShimmer();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden) {
            collapseInPlaceSearchIfExpanded();
        }
    }

    @Override
    public void collapseInPlaceSearchIfExpanded() {
        if (searchBar != null && activity != null && mainContentContainer != null && searchResultsInclude != null) {
            SearchBarHelper.collapseSearchBarInPlace(searchBar, activity, mainContentContainer, searchResultsInclude);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        shimmerFrameLayout.stopShimmer();
        timer.cancel();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    boolean isSearchBarHide = false;

    private void animateSearchBar(final boolean hide) {
        // Bar stays fixed - never hide on scroll (per spec: top bar MUST remain visible)
        if (hide) return;
        if (!isSearchBarHide) return;
        isSearchBarHide = false;
        searchRootLayout.animate().translationY(0).setDuration(300).start();
    }

    private void fetchAndDisplaySearchResults(String query) {
        if (!isAdded() || getActivity() == null || searchResultsInclude == null) return;
        SearchBarHelper.showSearchLoading(searchResultsInclude);

        int rangeTo = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        Retrofit retrofit = com.code.files.network.RetrofitClient.getRetrofitInstance();
        SearchApi searchApi = retrofit.create(SearchApi.class);
        retrofit2.Call<SearchModel> call = searchApi.getSearchData(AppConfig.API_KEY, query,
                "movietvserieslive", rangeTo, 1900, 0, 0, 0);
        call.enqueue(new retrofit2.Callback<SearchModel>() {
            @Override
            public void onResponse(retrofit2.Call<SearchModel> c, retrofit2.Response<SearchModel> response) {
                if (!isAdded() || getActivity() == null || searchResultsInclude == null) return;
                if (response.code() == 200 && response.body() != null) {
                    final SearchModel sm = response.body();
                    new Thread(() -> {
                        final List<CommonModel> computed = new ArrayList<>();
                        if (sm.getMovie() != null) computed.addAll(sm.getMovie());
                        if (sm.getTvseries() != null) computed.addAll(sm.getTvseries());
                        if (sm.getTvChannels() != null) {
                            for (TvModel tv : sm.getTvChannels()) {
                                CommonModel cm = new CommonModel();
                                cm.setVideosId(tv.getLiveTvId());
                                cm.setTitle(tv.getTvName());
                                cm.setThumbnailUrl(tv.getThumbnailUrl());
                                cm.setPosterUrl(tv.getPosterUrl());
                                cm.setIsTvseries("2");
                                computed.add(cm);
                            }
                        }
                        HelperUtils.sortNetworkCommonModelByTitleAsc(computed);
                        if (!isAdded() || getActivity() == null) return;
                        getActivity().runOnUiThread(() -> {
                            if (!isAdded() || getActivity() == null || searchResultsInclude == null) return;
                            searchResultsList.clear();
                            searchResultsList.addAll(computed);
                            searchAdapter.notifyDataSetChanged();
                            if (searchResultsList.isEmpty()) {
                                SearchBarHelper.showSearchNoResults(searchResultsInclude);
                            } else {
                                SearchBarHelper.showSearchResults(searchResultsInclude);
                            }
                        });
                    }).start();
                } else {
                    SearchBarHelper.showSearchNoResults(searchResultsInclude);
                }
            }

            @Override
            public void onFailure(retrofit2.Call<SearchModel> c, Throwable t) {
                if (isAdded() && getActivity() != null && searchResultsInclude != null) {
                    new com.code.files.utils.ToastMsg(getActivity()).toastIconError(getString(R.string.no_internet));
                    SearchBarHelper.showSearchNoResults(searchResultsInclude);
                }
            }
        });
    }

    private void onSearchResultClick(CommonModel commonModel) {
        if (commonModel == null || !isAdded()) return;
        String vType = "movie";
        if ("1".equals(commonModel.getIsTvseries())) {
            vType = "tvseries";
        } else if ("2".equals(commonModel.getIsTvseries())) {
            vType = "tv";
        }
        Intent intent = new Intent(getActivity(), DetailsActivity.class);
        intent.putExtra("vType", vType);
        intent.putExtra("id", commonModel.getVideosId());
        startActivity(intent);
    }

    /** Aplica color blanco a los títulos de sección del home en modo oscuro. */
    private void applyDarkModeToSectionTitles(View root, int whiteColor) {
        int[] titleIds = {
                R.id.explore_last_programs_title,
                R.id.tv_hilo_musical_title,
                R.id.tv_genre,
                R.id.tv_country,
                R.id.popular_stars_layout_title,
                R.id.featured_tv_layout_title,
                R.id.continue_watching_title
        };
        for (int id : titleIds) {
            TextView tv = root.findViewById(id);
            if (tv != null) tv.setTextColor(whiteColor);
        }
    }

}

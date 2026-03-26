package com.code.files.nav_fragments;

import android.app.Activity;
import androidx.core.content.ContextCompat;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.code.files.database.config.ConfigViewModel;
import com.code.files.database.homeContent.HomeContentViewModel;
import com.code.files.models.home_content.FeaturesGenreAndMovie;
import com.code.files.network.apis.HomeContentApi;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.code.files.AppConfig;
import com.code.files.MainActivity;
import com.bigtvbox.mobile.R;
import com.code.files.DetailsActivity;
import com.code.files.adapters.CommonGridAdapter;
import com.code.files.adapters.SearchAdapter;
import com.code.files.models.CommonModels;
import com.code.files.models.home_content.AllCountry;
import com.code.files.models.home_content.AllGenre;
import com.code.files.models.home_content.HomeContent;
import com.code.files.models.home_content.Video;
import com.code.files.network.model.Channel;
import com.code.files.network.model.CommonModel;
import com.code.files.network.model.LiveTvCategory;
import com.code.files.network.model.SearchModel;
import com.code.files.network.model.TvModel;
import com.code.files.network.RetrofitClient;
import com.code.files.network.apis.CountryApi;
import com.code.files.network.apis.GenreApi;
import com.code.files.network.apis.LiveTvApi;
import com.code.files.network.apis.MovieApi;
import com.code.files.network.apis.SearchApi;
import com.code.files.utils.HelperUtils;
import com.code.files.utils.PreferenceUtils;
import com.code.files.utils.ads.BannerAds;
import com.code.files.utils.NetworkInst;
import com.code.files.listener.InPlaceSearchCollapsible;
import com.code.files.utils.SearchBarHelper;
import com.code.files.utils.SpacingItemDecoration;
import com.code.files.utils.ToastMsg;
import com.code.files.utils.Tools;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class GenreFragment extends Fragment implements InPlaceSearchCollapsible {
    ShimmerFrameLayout shimmerFrameLayout;
    private RecyclerView recyclerView;
    private List<CommonModels> list = new ArrayList<>();
    private CommonGridAdapter mAdapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private CoordinatorLayout coordinatorLayout;
    private TextView tvNoItem;
    private RelativeLayout adView;
    private MainActivity activity;
    private LinearLayout searchRootLayout;
    private static final int HIDE_THRESHOLD = 20;
    private int scrolledDistance = 0;
    private boolean controlsVisible = true;
    private CardView searchBar;
    private ImageView menuIv, searchIv;
    private TextView pageTitle;
    private ConfigViewModel configViewModel;
    private HomeContentViewModel homeContentViewModel;
    private View mainContentContainer;
    private View searchResultsInclude;
    private RecyclerView searchResultsRv;
    private SearchAdapter searchAdapter;
    private List<CommonModel> searchResultsList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        activity = (MainActivity) getActivity();
        configViewModel = new ViewModelProvider(getActivity()).get(ConfigViewModel.class);
        homeContentViewModel = new ViewModelProvider(getActivity()).get(HomeContentViewModel.class);
        return inflater.inflate(R.layout.layout_country,container,false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getActivity().setTitle(getResources().getString(R.string.genre));

        adView=view.findViewById(R.id.adView);
        coordinatorLayout=view.findViewById(R.id.coordinator_lyt);
        shimmerFrameLayout=view.findViewById(R.id.shimmer_view_container);
        swipeRefreshLayout=view.findViewById(R.id.swipe_layout);
        recyclerView=view.findViewById(R.id.recyclerView);
        tvNoItem=view.findViewById(R.id.tv_noitem);
        searchRootLayout=view.findViewById(R.id.search_root_layout);
        searchBar           = view.findViewById(R.id.search_bar);
        mainContentContainer = view.findViewById(R.id.main_content_container);
        searchResultsInclude = view.findViewById(R.id.search_results_include);
        searchResultsRv = searchResultsInclude != null ? searchResultsInclude.findViewById(R.id.search_results_rv) : null;
        menuIv              = view.findViewById(R.id.bt_menu);
        pageTitle           = view.findViewById(R.id.page_title_tv);
        searchIv            = view.findViewById(R.id.search_iv);

        pageTitle.setText(getContext().getResources().getString(R.string.genre));


        if (activity.isDark) {
            pageTitle.setTextColor(ContextCompat.getColor(activity, R.color.white));
            searchBar.setCardBackgroundColor(ContextCompat.getColor(activity, R.color.black_window_light));
            menuIv.setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.ic_menu));
            searchIv.setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.ic_search_white));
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

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.addItemDecoration(new SpacingItemDecoration(3, Tools.dpToPx(getActivity(), 8), true));
        recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(false);
        mAdapter = new CommonGridAdapter(activity, list, PreferenceUtils.isMandatoryLogin(configViewModel),
                R.layout.item_grid_search_result);
        recyclerView.setAdapter(mAdapter);

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                if (scrolledDistance > HIDE_THRESHOLD && controlsVisible) {
                    animateSearchBar(true);
                    controlsVisible = false;
                    scrolledDistance = 0;
                } else if (scrolledDistance < -HIDE_THRESHOLD && !controlsVisible) {
                    animateSearchBar(false);
                    controlsVisible = true;
                    scrolledDistance = 0;
                }

                if((controlsVisible && dy>0) || (!controlsVisible && dy<0)) {
                    scrolledDistance += dy;
                }


            }
        });

        shimmerFrameLayout.startShimmer();

        if (new NetworkInst(getContext()).isNetworkAvailable()){
            fetchAllDirectos(false);
        }else {
            tvNoItem.setText(getString(R.string.no_internet));
            shimmerFrameLayout.stopShimmer();
            shimmerFrameLayout.setVisibility(View.GONE);
            coordinatorLayout.setVisibility(View.VISIBLE);
        }


        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                coordinatorLayout.setVisibility(View.GONE);

                recyclerView.removeAllViews();
                list.clear();
                mAdapter.notifyDataSetChanged();

                if (new NetworkInst(getContext()).isNetworkAvailable()){
                    fetchAllDirectos(true); // refresh: forzar red, no caché
                }else {
                    tvNoItem.setText(getString(R.string.no_internet));
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    coordinatorLayout.setVisibility(View.VISIBLE);
                }
            }
        });

        loadAd();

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
    public void onStart() {
        super.onStart();

        menuIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                activity.openDrawer();
            }
        });
    }

    private void loadAd() {
        new BannerAds(getActivity(),getActivity(),  adView, configViewModel).showBannerAds();
    }


    /**
     * Obtiene todos los directos. Estrategia para carga rápida:
     * 1) Caché de Home (instantáneo si el usuario ya visitó Inicio)
     * 2) Misma vía que carpeta BiG Orientación: all_country + content_by_country_id (rápido)
     * 3) home_content_for_android (1 sola llamada, trae géneros + videos)
     * 4) Si vacío: all_genre + content_by_genre_id (40 llamadas)
     * 5) Si falla: Live TV API (canales)
     */
    private void fetchAllDirectos(boolean forceRefresh) {
        fetchFromHomeContentApi(forceRefresh);
    }

    /** Una sola llamada API que trae todo el contenido. Mucho más rápido que 40 content_by_genre_id. */
    private void fetchFromHomeContentApi(final boolean forceRefresh) {
        if (forceRefresh) {
            tryBigOrientacionThenHomeNetwork();
            return;
        }
        // Si Home ya cargó, usar caché (carga instantánea)
        new Thread(new Runnable() {
            @Override
            public void run() {
                final HomeContent cached = homeContentViewModel.getHomeContent();
                if (cached != null) {
                    List<CommonModels> flat = extractVideosFromHomeContent(cached);
                    if (!flat.isEmpty() && isAdded()) {
                        applyHomeContentVideos(flat);
                        return;
                    }
                }
                if (!isAdded()) return;
                Activity act = getActivity();
                if (act == null) return;
                act.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!isAdded()) return;
                        tryBigOrientacionThenHomeNetwork();
                    }
                });
            }
        }).start();
    }

    /**
     * Igual que abrir la carpeta BiG Orientación en A la carta: localizar país por nombre y
     * {@code content_by_country_id}. Si no hay coincidencia o respuesta vacía, sigue el flujo anterior.
     */
    private void tryBigOrientacionThenHomeNetwork() {
        if (!isAdded()) {
            return;
        }
        final Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        final String targetFolderName = getString(R.string.directo_big_orientacion_folder_name);
        CountryApi countryApi = retrofit.create(CountryApi.class);
        countryApi.getAllCountry(AppConfig.API_KEY).enqueue(new Callback<List<AllCountry>>() {
            @Override
            public void onResponse(Call<List<AllCountry>> call, Response<List<AllCountry>> response) {
                if (!isAdded()) {
                    return;
                }
                String countryId = null;
                if (response.code() == 200 && response.body() != null) {
                    for (AllCountry c : response.body()) {
                        if (c != null && nameMatchesBigOrientacionFolder(c.getName(), targetFolderName)) {
                            countryId = c.getCountryId();
                            break;
                        }
                    }
                }
                if (countryId == null || countryId.isEmpty()) {
                    fetchFromHomeContentApiNetwork();
                    return;
                }
                MovieApi movieApi = retrofit.create(MovieApi.class);
                movieApi.getMovieByCountryId(AppConfig.API_KEY, countryId, 1).enqueue(new Callback<List<Video>>() {
                    @Override
                    public void onResponse(Call<List<Video>> call, Response<List<Video>> r) {
                        if (!isAdded()) {
                            return;
                        }
                        if (r.code() == 200 && r.body() != null && !r.body().isEmpty()) {
                            List<CommonModels> flat = mapVideosToDirectoModels(r.body());
                            if (!flat.isEmpty()) {
                                applyHomeContentVideos(flat);
                                return;
                            }
                        }
                        fetchFromHomeContentApiNetwork();
                    }

                    @Override
                    public void onFailure(Call<List<Video>> call, Throwable t) {
                        if (isAdded()) {
                            fetchFromHomeContentApiNetwork();
                        }
                    }
                });
            }

            @Override
            public void onFailure(Call<List<AllCountry>> call, Throwable t) {
                if (isAdded()) {
                    fetchFromHomeContentApiNetwork();
                }
            }
        });
    }

    private static String stripDiacriticsAndLower(String s) {
        if (s == null) {
            return "";
        }
        String n = Normalizer.normalize(s.trim(), Normalizer.Form.NFD);
        n = n.replaceAll("\\p{M}+", "");
        return n.toLowerCase(Locale.ROOT);
    }

    private static boolean nameMatchesBigOrientacionFolder(String apiName, String expectedFromResources) {
        String a = stripDiacriticsAndLower(apiName);
        String e = stripDiacriticsAndLower(expectedFromResources);
        if (e.isEmpty()) {
            return false;
        }
        return a.equals(e) || a.contains(e) || e.contains(a);
    }

    private static List<CommonModels> mapVideosToDirectoModels(List<Video> videos) {
        List<CommonModels> result = new ArrayList<>();
        if (videos == null) {
            return result;
        }
        for (Video video : videos) {
            if (video == null) {
                continue;
            }
            CommonModels model = new CommonModels();
            model.setId(video.getVideosId());
            model.setTitle(video.getTitle());
            model.setImageUrl(video.getThumbnailUrl() != null ? video.getThumbnailUrl() : video.getPosterUrl());
            model.setReleaseDate(video.getRelease());
            model.setQuality(video.getVideoQuality());
            model.setVideoType("1".equals(video.getIsTvseries()) ? "tvseries" : "movie");
            model.setIsPaid(video.getIsPaid());
            result.add(model);
        }
        return result;
    }

    private void fetchFromHomeContentApiNetwork() {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        HomeContentApi api = retrofit.create(HomeContentApi.class);
        api.getHomeContent(AppConfig.API_KEY).enqueue(new Callback<HomeContent>() {
            @Override
            public void onResponse(Call<HomeContent> call, Response<HomeContent> response) {
                if (!isAdded()) return;
                if (response.code() == 200 && response.body() != null) {
                    List<CommonModels> flat = extractVideosFromHomeContent(response.body());
                    if (!flat.isEmpty()) {
                        applyHomeContentVideos(flat);
                        return;
                    }
                }
                fetchFromGenreApi();
            }
            @Override
            public void onFailure(Call<HomeContent> call, Throwable t) {
                if (!isAdded()) return;
                fetchFromGenreApi();
            }
        });
    }

    /** Máximo de videos a mostrar: solo los más recientes subidos. */
    private static final int MAX_ULTIMOS_VIDEOS = 24;

    private List<CommonModels> extractVideosFromHomeContent(HomeContent content) {
        List<CommonModels> result = new ArrayList<>();
        List<FeaturesGenreAndMovie> genres = content.getFeaturesGenreAndMovie();
        if (genres == null) return result;
        for (FeaturesGenreAndMovie g : genres) {
            if (g == null || g.getVideos() == null) continue;
            String genreDate = (g.getName() != null && g.getName().matches("\\d{1,2}/\\d{1,2}/\\d{2,4}"))
                    ? g.getName() : null;
            for (Video video : g.getVideos()) {
                if (video == null) continue;
                CommonModels model = new CommonModels();
                model.setId(video.getVideosId());
                model.setTitle(video.getTitle());
                model.setImageUrl(video.getThumbnailUrl() != null ? video.getThumbnailUrl() : video.getPosterUrl());
                model.setReleaseDate(genreDate != null ? genreDate : video.getRelease());
                model.setQuality(video.getVideoQuality());
                model.setVideoType("1".equals(video.getIsTvseries()) ? "tvseries" : "movie");
                model.setIsPaid(video.getIsPaid());
                result.add(model);
            }
        }
        return result;
    }

    private void applyHomeContentVideos(final List<CommonModels> flat) {
        if (!isAdded()) return;
        Activity act = getActivity();
        if (act == null) return;
        act.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!isAdded()) return;
                HelperUtils.sortCommonModelsByReleaseDateDesc(flat);
                list.clear();
                int limit = Math.min(MAX_ULTIMOS_VIDEOS, flat.size());
                list.addAll(flat.subList(0, limit));
                mAdapter.notifyDataSetChanged();
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                coordinatorLayout.setVisibility(flat.isEmpty() ? View.VISIBLE : View.GONE);
                swipeRefreshLayout.setRefreshing(false);
            }
        });
    }

    private void fetchFromGenreApi() {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        GenreApi genreApi = retrofit.create(GenreApi.class);
        genreApi.getGenre(AppConfig.API_KEY).enqueue(new Callback<List<AllGenre>>() {
            @Override
            public void onResponse(Call<List<AllGenre>> call, Response<List<AllGenre>> response) {
                if (!isAdded()) return;
                if (response.code() != 200 || response.body() == null || response.body().isEmpty()) {
                    swipeRefreshLayout.setRefreshing(false);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    fetchFromLiveTvApi();
                    return;
                }
                fetchVideosForAllGenresParallel(response.body());
            }
            @Override
            public void onFailure(Call<List<AllGenre>> call, Throwable t) {
                if (!isAdded()) return;
                swipeRefreshLayout.setRefreshing(false);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                fetchFromLiveTvApi();
            }
        });
    }

    private void fetchFromLiveTvApi() {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        LiveTvApi api = retrofit.create(LiveTvApi.class);
        api.getLiveTvCategories(AppConfig.API_KEY).enqueue(new Callback<List<LiveTvCategory>>() {
            @Override
            public void onResponse(Call<List<LiveTvCategory>> call, Response<List<LiveTvCategory>> response) {
                if (!isAdded()) return;
                swipeRefreshLayout.setRefreshing(false);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null) {
                    List<Channel> allChannels = new ArrayList<>();
                    for (LiveTvCategory cat : response.body()) {
                        if (cat != null && cat.getChannels() != null) {
                            allChannels.addAll(cat.getChannels());
                        }
                    }
                    if (!allChannels.isEmpty()) {
                        applyChannelsToList(allChannels);
                        return;
                    }
                }
                api.getFeaturedTV(AppConfig.API_KEY, 1).enqueue(new Callback<List<Channel>>() {
                    @Override
                    public void onResponse(Call<List<Channel>> c, Response<List<Channel>> r) {
                        if (!isAdded()) return;
                        if (r.code() == 200 && r.body() != null && !r.body().isEmpty()) {
                            applyChannelsToList(r.body());
                        } else {
                            finishLoadingWithError();
                        }
                    }
                    @Override
                    public void onFailure(Call<List<Channel>> c, Throwable t2) {
                        if (isAdded()) finishLoadingWithError();
                    }
                });
            }
            @Override
            public void onFailure(Call<List<LiveTvCategory>> call, Throwable t) {
                if (!isAdded()) return;
                swipeRefreshLayout.setRefreshing(false);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                api.getFeaturedTV(AppConfig.API_KEY, 1).enqueue(new Callback<List<Channel>>() {
                    @Override
                    public void onResponse(Call<List<Channel>> c, Response<List<Channel>> r) {
                        if (!isAdded()) return;
                        if (r.code() == 200 && r.body() != null && !r.body().isEmpty()) {
                            applyChannelsToList(r.body());
                        } else {
                            finishLoadingWithError();
                        }
                    }
                    @Override
                    public void onFailure(Call<List<Channel>> c, Throwable t2) {
                        if (isAdded()) finishLoadingWithError();
                    }
                });
            }
        });
    }

    /** Máximo de géneros a consultar para evitar tiempos de carga de 60+ segundos. */
    private static final int MAX_GENRES_TO_FETCH = 40;

    private void fetchVideosForAllGenresParallel(final List<AllGenre> genres) {
        List<String> genreIds = new ArrayList<>();
        for (AllGenre g : genres) {
            if (g != null) {
                String id = g.getGenreId();
                if (id != null && !id.isEmpty()) genreIds.add(id);
            }
        }
        if (genreIds.isEmpty()) {
            if (isAdded()) {
                swipeRefreshLayout.setRefreshing(false);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                fetchFromLiveTvApi();
            }
            return;
        }
        // Limitar géneros para evitar 100+ peticiones de 2-3s cada una
        if (genreIds.size() > MAX_GENRES_TO_FETCH) {
            genreIds = genreIds.subList(0, MAX_GENRES_TO_FETCH);
        }
        final List<CommonModels> accumulated = Collections.synchronizedList(new ArrayList<CommonModels>());
        final AtomicInteger pending = new AtomicInteger(genreIds.size());
        final AtomicInteger shimmerStopped = new AtomicInteger(0);
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        MovieApi movieApi = retrofit.create(MovieApi.class);

        for (final String genreId : genreIds) {
            movieApi.getMovieByGenreId(AppConfig.API_KEY, genreId, 1).enqueue(new Callback<List<Video>>() {
                @Override
                public void onResponse(Call<List<Video>> call, Response<List<Video>> response) {
                    List<CommonModels> batch = new ArrayList<>();
                    if (isAdded() && response.code() == 200 && response.body() != null) {
                        for (Video video : response.body()) {
                            if (video == null) continue;
                            CommonModels model = new CommonModels();
                            model.setId(video.getVideosId());
                            model.setTitle(video.getTitle());
                            model.setImageUrl(video.getThumbnailUrl() != null ? video.getThumbnailUrl() : video.getPosterUrl());
                            model.setReleaseDate(video.getRelease());
                            model.setQuality(video.getVideoQuality());
                            model.setVideoType("1".equals(video.getIsTvseries()) ? "tvseries" : "movie");
                            model.setIsPaid(video.getIsPaid());
                            batch.add(model);
                            accumulated.add(model);
                        }
                    }
                    // Carga progresiva: mostrar datos en cuanto llegue la primera respuesta con contenido
                    if (!batch.isEmpty() && shimmerStopped.compareAndSet(0, 1)) {
                        applyProgressiveBatch(new ArrayList<>(accumulated));
                    }
                    if (pending.decrementAndGet() == 0) {
                        applyAccumulatedOnUiThread(accumulated);
                    }
                }
                @Override
                public void onFailure(Call<List<Video>> call, Throwable t) {
                    if (pending.decrementAndGet() == 0) {
                        applyAccumulatedOnUiThread(accumulated);
                    }
                }
            });
        }
    }

    /** Actualiza la UI con datos parciales (carga progresiva). */
    private void applyProgressiveBatch(final List<CommonModels> accumulated) {
        if (!isAdded()) return;
        Activity act = getActivity();
        if (act == null) return;
        act.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!isAdded()) return;
                List<CommonModels> copy = new ArrayList<>(accumulated);
                HelperUtils.sortCommonModelsByReleaseDateDesc(copy);
                list.clear();
                int limit = Math.min(MAX_ULTIMOS_VIDEOS, copy.size());
                list.addAll(copy.subList(0, limit));
                mAdapter.notifyDataSetChanged();
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                coordinatorLayout.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
            }
        });
    }

    private void applyAccumulatedOnUiThread(final List<CommonModels> accumulated) {
        if (!isAdded()) return;
        Activity act = getActivity();
        if (act == null) return;
        act.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!isAdded()) return;
                HelperUtils.sortCommonModelsByReleaseDateDesc(accumulated);
                list.clear();
                int limit = Math.min(MAX_ULTIMOS_VIDEOS, accumulated.size());
                list.addAll(accumulated.subList(0, limit));
                mAdapter.notifyDataSetChanged();
                coordinatorLayout.setVisibility(accumulated.isEmpty() ? View.VISIBLE : View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                if (accumulated.isEmpty()) {
                    fetchFromLiveTvApi();
                }
            }
        });
    }

    private void applyChannelsToList(List<Channel> channels) {
        if (!isAdded()) return;
        list.clear();
        for (Channel ch : channels) {
            if (ch == null) continue;
            String liveId = ch.getLiveTvId();
            if (liveId == null || liveId.isEmpty()) continue;
            CommonModels model = new CommonModels();
            model.setId(liveId);
            model.setTitle(ch.getTvName());
            String img = ch.getPosterUrl() != null ? ch.getPosterUrl() : ch.getThumbnailUrl();
            model.setImageUrl(img);
            model.setVideoType("tv");
            model.setReleaseDate(ch.getCreatedAt() != null ? ch.getCreatedAt() : ch.getUpdatedAt());
            model.setIsPaid(ch.getIsPaid());
            list.add(model);
        }
        HelperUtils.sortCommonModelsByReleaseDateDesc(list);
        mAdapter.notifyDataSetChanged();
        coordinatorLayout.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void finishLoadingWithError() {
        swipeRefreshLayout.setRefreshing(false);
        shimmerFrameLayout.stopShimmer();
        shimmerFrameLayout.setVisibility(View.GONE);
        new ToastMsg(getActivity()).toastIconError(getString(R.string.fetch_error));
        coordinatorLayout.setVisibility(View.VISIBLE);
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
        searchResultsList.clear();
        searchAdapter.notifyDataSetChanged();

        int rangeTo = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        SearchApi searchApi = retrofit.create(SearchApi.class);
        retrofit2.Call<SearchModel> call = searchApi.getSearchData(AppConfig.API_KEY, query,
                "movietvserieslive", rangeTo, 1900, 0, 0, 0);
        call.enqueue(new retrofit2.Callback<SearchModel>() {
            @Override
            public void onResponse(retrofit2.Call<SearchModel> c, retrofit2.Response<SearchModel> response) {
                if (!isAdded() || getActivity() == null || searchResultsInclude == null) return;
                if (response.code() == 200 && response.body() != null) {
                    SearchModel sm = response.body();
                    if (sm.getMovie() != null) searchResultsList.addAll(sm.getMovie());
                    if (sm.getTvseries() != null) searchResultsList.addAll(sm.getTvseries());
                    if (sm.getTvChannels() != null) {
                        for (TvModel tv : sm.getTvChannels()) {
                            CommonModel cm = new CommonModel();
                            cm.setVideosId(tv.getLiveTvId());
                            cm.setTitle(tv.getTvName());
                            cm.setThumbnailUrl(tv.getThumbnailUrl());
                            cm.setPosterUrl(tv.getPosterUrl());
                            cm.setIsTvseries("2");
                            searchResultsList.add(cm);
                        }
                    }
                    HelperUtils.sortNetworkCommonModelByTitleAsc(searchResultsList);
                    searchAdapter.notifyDataSetChanged();
                    if (searchResultsList.isEmpty()) {
                        SearchBarHelper.showSearchNoResults(searchResultsInclude);
                    } else {
                        SearchBarHelper.showSearchResults(searchResultsInclude);
                    }
                } else {
                    SearchBarHelper.showSearchNoResults(searchResultsInclude);
                }
            }

            @Override
            public void onFailure(retrofit2.Call<SearchModel> c, Throwable t) {
                if (isAdded() && getActivity() != null && searchResultsInclude != null) {
                    new ToastMsg(getActivity()).toastIconError(getString(R.string.no_internet));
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
}

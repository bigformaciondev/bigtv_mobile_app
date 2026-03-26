package com.code.files.fragments;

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
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.code.files.database.config.ConfigViewModel;
import com.code.files.utils.HelperUtils;
import com.code.files.utils.PreferenceUtils;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.code.files.AppConfig;
import com.code.files.MainActivity;
import com.bigtvbox.mobile.R;
import com.code.files.DetailsActivity;
import com.code.files.adapters.CommonGridAdapter;
import com.code.files.adapters.SearchAdapter;
import com.code.files.database.DatabaseHelper;
import com.code.files.models.CommonModels;
import com.code.files.models.home_content.Video;
import com.code.files.network.RetrofitClient;
import com.code.files.network.apis.MovieApi;
import com.code.files.network.apis.SearchApi;
import com.code.files.network.model.CommonModel;
import com.code.files.network.model.SearchModel;
import com.code.files.network.model.TvModel;
import com.code.files.network.model.config.AdsConfig;
import com.code.files.utils.ApiResources;
import com.code.files.utils.ads.BannerAds;
import com.code.files.utils.Constants;
import com.code.files.utils.NetworkInst;
import com.code.files.listener.InPlaceSearchCollapsible;
import com.code.files.utils.SearchBarHelper;
import com.code.files.utils.SpacingItemDecoration;
import com.code.files.utils.Tools;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;

public class MoviesFragment extends Fragment implements InPlaceSearchCollapsible {
    private ShimmerFrameLayout shimmerFrameLayout;
    private RecyclerView recyclerView;
    private CommonGridAdapter mAdapter;
    private List<CommonModels> list = new ArrayList<>();
    private ApiResources apiResources;
    private String URL = null;
    private boolean isLoading = false;
    private ProgressBar progressBar;
    private int pageCount = 1, checkPass = 0;
    private SwipeRefreshLayout swipeRefreshLayout;
    private CoordinatorLayout coordinatorLayout;
    private TextView tvNoItem;
    private RelativeLayout adView;
    private MainActivity activity;
    private LinearLayout searchRootLayout;
    private CardView searchBar;
    private ImageView menuIv, searchIv;
    private TextView pageTitle;
    private static final int HIDE_THRESHOLD = 20;
    private int scrolledDistance = 0;
    private boolean controlsVisible = true;
    private ConfigViewModel configViewModel;
    private View mainContentContainer;
    private View searchResultsInclude;
    private RecyclerView searchResultsRv;
    private SearchAdapter searchAdapter;
    private List<CommonModel> searchResultsList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        activity = (MainActivity) getActivity();

        return inflater.inflate(R.layout.fragment_movies, null);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        configViewModel = new ViewModelProvider(getActivity()).get(ConfigViewModel.class);
        initComponent(view);

        pageTitle.setText(getResources().getString(R.string.movie));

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

    private void initComponent(View view) {

        apiResources = new ApiResources();

        adView = view.findViewById(R.id.adView);
        progressBar = view.findViewById(R.id.item_progress_bar);
        shimmerFrameLayout = view.findViewById(R.id.shimmer_view_container);
        shimmerFrameLayout.startShimmer();
        swipeRefreshLayout = view.findViewById(R.id.swipe_layout);
        coordinatorLayout = view.findViewById(R.id.coordinator_lyt);
        tvNoItem = view.findViewById(R.id.tv_noitem);

        searchRootLayout = view.findViewById(R.id.search_root_layout);
        searchBar = view.findViewById(R.id.search_bar);
        mainContentContainer = view.findViewById(R.id.main_content_container);
        searchResultsInclude = view.findViewById(R.id.search_results_include);
        searchResultsRv = searchResultsInclude != null ? searchResultsInclude.findViewById(R.id.search_results_rv) : null;
        menuIv = view.findViewById(R.id.bt_menu);
        pageTitle = view.findViewById(R.id.page_title_tv);
        searchIv = view.findViewById(R.id.search_iv);
        //scrollView = view.findViewById(R.id.scrollView);

        //----movie's recycler view-----------------
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.addItemDecoration(new SpacingItemDecoration(3, Tools.dpToPx(getActivity(), 8), true));
        recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(false);
        mAdapter = new CommonGridAdapter(getContext(), list, PreferenceUtils.isMandatoryLogin(configViewModel),
                R.layout.item_grid_a_la_carta_video);
        recyclerView.setAdapter(mAdapter);

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                if (!recyclerView.canScrollVertically(1) && !isLoading) {

                    coordinatorLayout.setVisibility(View.GONE);

                    pageCount = pageCount + 1;
                    isLoading = true;

                    progressBar.setVisibility(View.VISIBLE);

                    getData(pageCount);
                }

            }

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


        if (new NetworkInst(getContext()).isNetworkAvailable()) {
            getData(pageCount);
        } else {
            tvNoItem.setText(getResources().getString(R.string.no_internet));
            shimmerFrameLayout.stopShimmer();
            shimmerFrameLayout.setVisibility(View.GONE);
            coordinatorLayout.setVisibility(View.VISIBLE);
        }

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                coordinatorLayout.setVisibility(View.GONE);
                pageCount = 1;
                list.clear();
                recyclerView.removeAllViews();
                mAdapter.notifyDataSetChanged();
                if (new NetworkInst(getContext()).isNetworkAvailable()) {
                    getData(pageCount);
                } else {
                    tvNoItem.setText(getResources().getString(R.string.no_internet));
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    coordinatorLayout.setVisibility(View.VISIBLE);
                }
            }
        });

        //getAdDetails(new ApiResources().getAdDetails());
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
    }

    private void loadAd() {
        new BannerAds(getActivity(),getActivity(),  adView, configViewModel).showBannerAds();
    }

    private void getData(int pageNum) {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        MovieApi api = retrofit.create(MovieApi.class);
        Call<List<Video>> call = api.getMovies(AppConfig.API_KEY, pageNum);
        call.enqueue(new Callback<List<Video>>() {
            @Override
            public void onResponse(Call<List<Video>> call, retrofit2.Response<List<Video>> response) {
                if (response.code() == 200){
                    isLoading=false;
                    progressBar.setVisibility(View.GONE);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);

                    if (String.valueOf(response).length()<10 && pageCount==1){
                        coordinatorLayout.setVisibility(View.VISIBLE);
                    }else {
                        coordinatorLayout.setVisibility(View.GONE);
                    }

                    for (int i = 0; i < response.body().size(); i++){
                        Video video = response.body().get(i);
                        CommonModels models =new CommonModels();
                        models.setImageUrl(video.getThumbnailUrl());
                        models.setTitle(video.getTitle());
                        models.setQuality(video.getVideoQuality());
                        models.setVideoType("movie");
                        models.setReleaseDate(video.getRelease());
                        if (video.getIsTvseries().equals("1") ) {
                            models.setVideoType("tvseries");
                        } else {
                            models.setVideoType("movie");
                        }


                        models.setId(video.getVideosId());
                        list.add(models);
                    }
                    HelperUtils.sortCommonModelsByTitleAsc(list);
                    mAdapter.notifyDataSetChanged();
                }else {
                    isLoading=false;
                    progressBar.setVisibility(View.GONE);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    if (pageCount==1){
                        coordinatorLayout.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Video>> call, Throwable t) {
                isLoading=false;
                progressBar.setVisibility(View.GONE);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                if (pageCount==1){
                    coordinatorLayout.setVisibility(View.VISIBLE);
                }
            }
        });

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

}
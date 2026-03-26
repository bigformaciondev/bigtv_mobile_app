package com.code.files;

/*
 * DETAILS ACTIVITY - Pantalla de detalle y reproductor.
 *
 * Flujo de entrada:
 * - Se abre con Intent que trae "id" y "vType" (movie | tvseries | tv). Opcionalmente
 *   IS_FROM_CONTINUE_WATCHING + STREAM_URL, POSITION, etc. para reanudar.
 *
 * Flujo al mostrarse (onStart):
 * - Si isFromContinueWatching: se reproduce directamente con mediaUrl/serverType (no se llama a la API de detalle).
 * - Si no: initGetData() comprueba login obligatorio (y puede redirigir a Login + finish()), luego VPN,
 *   y según categoryType llama getMovieData(), getSeriesData() o getTvData() para rellenar la pantalla desde la API.
 *
 * Flujo al reproducir:
 * - "Ver ahora" o elegir servidor -> playMovie(model) -> preparePlayer() -> initMoviePlayer(url, type).
 * - initMoviePlayer: si type es embed/gdrive abre WebView; si no, initVideoPlayer().
 * - initVideoPlayer: crea ExoPlayer; según type (hls, rtmp, youtube, etc.) crea MediaSource y play(), o abre YoutubeActivity.
 * - Los tipos "raros" (dailymotion, vimeo...) pasan por ParseStreamLink que devuelve una URL final y entonces se llama play().
 */

import android.annotation.SuppressLint;
import androidx.appcompat.app.AlertDialog;
import android.app.FragmentTransaction;
import android.app.UiModeManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Point;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.util.Log;
import android.util.SparseArray;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.OrientationEventListener;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.media3.cast.CastPlayer;
import androidx.media3.cast.SessionAvailabilityListener;
import androidx.mediarouter.app.MediaRouteButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.balysv.materialripple.MaterialRippleLayout;
import com.code.files.adapters.CastCrewAdapter;
import com.code.files.adapters.CommentsAdapter;
import com.code.files.adapters.DownloadAdapter;
import com.code.files.adapters.EpisodeDownloadAdapter;
import com.code.files.adapters.HomePageAdapter;
import com.code.files.adapters.ProgramAdapter;
import com.code.files.adapters.RelatedTvAdapter;
import com.code.files.adapters.ServerAdapter;
import com.code.files.database.DatabaseHelper;
import com.code.files.database.config.ConfigViewModel;
import com.code.files.database.continueWatching.ContinueWatchingModel;
import com.code.files.database.continueWatching.ContinueWatchingViewModel;
import com.code.files.database.downlaod.DownloadViewModel;
import com.code.files.network.apis.CommentApi;
import com.code.files.network.apis.FavouriteApi;
import com.code.files.network.apis.ReportApi;
import com.code.files.network.apis.SingleDetailsApi;
import com.code.files.network.apis.SingleDetailsTVApi;
import com.code.files.network.apis.SubscriptionApi;
import com.code.files.network.model.ActiveStatus;
import com.code.files.network.model.FavoriteModel;
import com.code.files.utils.SubscriptionDialog;
import com.code.files.utils.parser.LinkParserCallback;
import com.code.files.utils.parser.ParseStreamLink;
import com.code.files.utils.parser.Stream;
import com.facebook.shimmer.ShimmerFrameLayout;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.Timeline;
import androidx.media3.common.Tracks;
import androidx.media3.common.util.Util;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.datasource.rtmp.RtmpDataSource;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.hls.HlsMediaSource;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.MergingMediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.exoplayer.source.SingleSampleMediaSource;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.PlayerControlView;
import androidx.media3.ui.PlayerView;
import androidx.media3.ui.SubtitleView;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.MediaQueueItem;
import com.google.android.gms.cast.MediaStatus;
import com.google.android.gms.cast.framework.CastButtonFactory;
import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.CastState;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.common.images.WebImage;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.youtube.player.YouTubeInitializationResult;
import com.google.android.youtube.player.YouTubePlayer;
import com.google.android.youtube.player.YouTubePlayerFragment;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.bigtvbox.mobile.R;
import com.code.files.adapters.EpisodeAdapter;
import com.code.files.models.CastCrew;
import com.code.files.models.CommonModels;
import com.code.files.models.EpiModel;
import com.code.files.models.GetCommentsModel;
import com.code.files.models.PostCommentModel;
import com.code.files.models.Program;
import com.code.files.models.SubtitleModel;
import com.code.files.models.single_details.Cast;
import com.code.files.models.single_details.Director;
import com.code.files.models.single_details.DownloadLink;
import com.code.files.models.single_details.Episode;
import com.code.files.models.single_details.Genre;
import com.code.files.models.single_details.RelatedMovie;
import com.code.files.models.single_details.Season;
import com.code.files.models.single_details.SingleDetails;
import com.code.files.models.single_details.Subtitle;
import com.code.files.models.single_details.Video;
import com.code.files.models.single_details_tv.AdditionalMediaSource;
import com.code.files.models.single_details_tv.AllTvChannel;
import com.code.files.models.single_details_tv.ProgramGuide;
import com.code.files.models.single_details_tv.SingleDetailsTV;
import com.code.files.network.RetrofitClient;
import com.code.files.utils.HelperUtils;
import com.code.files.utils.PreferenceUtils;
import com.code.files.utils.RtlUtils;
import com.code.files.utils.ToastMsg;
import com.code.files.utils.Tools;
import com.code.files.utils.TrackSelectionDialog;
import com.code.files.utils.ads.BannerAds;
import com.code.files.utils.ads.PopUpAds;
import com.squareup.picasso.Picasso;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory.FLAG_ALLOW_NON_IDR_KEYFRAMES;
import static androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory.FLAG_DETECT_ACCESS_UNITS;
import static com.google.android.gms.ads.AdActivity.CLASS_NAME;
import static com.code.files.utils.Constants.CATEGORY_TYPE;
import static com.code.files.utils.Constants.CONTENT_ID;
import static com.code.files.utils.Constants.CONTENT_TITLE;
import static com.code.files.utils.Constants.IMAGE_URL;
import static com.code.files.utils.Constants.IS_FROM_CONTINUE_WATCHING;
import static com.code.files.utils.Constants.POSITION;
import static com.code.files.utils.Constants.SERVER_TYPE;
import static com.code.files.utils.Constants.STREAM_URL;
import static com.code.files.utils.Constants.YOUTUBE;
import static com.code.files.utils.Constants.YOUTUBE_LIVE;

@SuppressLint("StaticFieldLeak")
@SuppressWarnings("unchecked")
public class DetailsActivity extends AppCompatActivity implements SessionAvailabilityListener, ProgramAdapter.OnProgramClickListener, EpisodeAdapter.OnTVSeriesEpisodeItemClickListener,
        RelatedTvAdapter.RelatedTvClickListener, SubscriptionDialog.OnAdLoadingCallback {
    private static final int PRELOAD_TIME_S = 20;

    // Launcher para pedir permiso de almacenamiento (descargas); el resultado solo se usa para mostrar un toast.
    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    new ToastMsg(DetailsActivity.this).toastIconSuccess("Now You can download.");
                    Log.e("value", "Permission Granted, Now you can use local drive .");
                } else {
                    Log.e("value", "Permission Denied, You cannot use local drive .");
                }
            });
    public static final String TAG = DetailsActivity.class.getSimpleName();
    private TextView tvName, tvDirector, tvRelease, tvDes, tvGenre, tvRelated;
    private RecyclerView rvServer, rvServerForTV, rvRelated, rvComment, castRv;
    private Spinner seasonSpinner;
    private LinearLayout seasonSpinnerContainer;
    public static RelativeLayout lPlay;
    private RelativeLayout contentDetails;
    private LinearLayout subscriptionLayout, topbarLayout;
    private Button subscribeBt;
    private ImageView backIv, subBackIv;

    private ServerAdapter serverAdapter;
    private HomePageAdapter relatedAdapter;
    private RelatedTvAdapter relatedTvAdapter;
    private CastCrewAdapter castCrewAdapter;

    private String V_URL = "";
    public static WebView webView;
    public static ProgressBar progressBar;
    private boolean isFav = false;
    private TextView chromeCastTv;
    private final List<CommonModels> listServer = new ArrayList<>();
    private final List<CommonModels> listRelated = new ArrayList<>();
    private final List<GetCommentsModel> listComment = new ArrayList<>();
    private final List<CommonModels> listInternalDownload = new ArrayList<>();
    private final List<CommonModels> listExternalDownload = new ArrayList<>();
    private final List<CastCrew> castCrews = new ArrayList<>();
    private String strDirector = "", strGenre = "";
    public static LinearLayout llBottom, llBottomParent;
    public static RelativeLayout llcomment;
    private SwipeRefreshLayout swipeRefreshLayout;
    // Tipo de contenido e id vienen del Intent; determinan si se llama getMovieData, getSeriesData o getTvData. fromAds se usa en la lógica de anuncios.
    private String categoryType = "", id = "";
    private boolean fromAds = false;
    private ImageButton imgAddFav, shareIv2, reportIv;
    public static ImageView imgBack, serverIv;
    private Button watchNowBt, downloadBt, trailerBt;
    private LinearLayout downloadAndTrailerBtContainer;
    private ImageView posterIv, thumbIv;
    /** Carátula que se muestra cuando el contenido es solo audio (ej. MP3 en Hilo musical), para no dejar pantalla negra. */
    private ImageView audioOnlyPosterIv;
    /** Texto "Reproduciendo audio" sobre la carátula cuando el contenido es solo audio. */
    private TextView audioOnlyLabelTv;
    /** True si el contenido actual es solo audio (mp3 o sin pista de vídeo); usado para mostrar mensaje de error adecuado. */
    private boolean isAudioOnlyContent;

    private ShimmerFrameLayout shimmerFrameLayout;
    private Button btnComment;
    private EditText etComment;
    private CommentsAdapter commentsAdapter;
    private RelativeLayout adView;

    // Estáticos porque se referencian desde adapters/diálogos (p. ej. EpisodeAdapter, diálogo de subtítulos) para controlar el mismo reproductor.
    public static ExoPlayer player;
    public static PlayerView simpleExoPlayerView;
    public static FrameLayout youtubePlayerView;
    private static RelativeLayout exoplayerLayout;
    public PlayerControlView castControlView;
    public static SubtitleView subtitleView;
    private DefaultTrackSelector trackSelector;

    public static ImageView imgFull;
    public ImageView aspectRatioIv, externalPlayerIv, volumControlIv;
    private LinearLayout volumnControlLayout;
    private SeekBar volumnSeekbar;
    public MediaRouteButton mediaRouteButton;

    public static boolean isPlaying, isFullScr;
    public static View playerLayout;

    private int playerHeight;
    public static boolean isVideo = true;
    private final String strSubtitle = "Null";
    public static MediaSource mediaSource = null;
    public static ImageView imgSubtitle, imgAudio;
    private final List<SubtitleModel> listSub = new ArrayList<>();
    private AlertDialog alertDialog;
    // URL que está sonando ahora. isFromContinueWatching true implica que onStart debe llamar initVideoPlayer en vez de initGetData (ya tenemos URL y tipo).
    private String mediaUrl;
    private boolean isFromContinueWatching = false;
    private boolean tv = false;
    private String download_check = "";
    private String trailerUrl = "";

    private String season;
    private String episod;
    private String movieTitle;
    private String seriesTitle;

    private CastPlayer castPlayer;
    private boolean castSession;
    private String title;
    String castImageUrl;

    private LinearLayout tvLayout, sheduleLayout, tvTopLayout;
    private TextView tvTitleTv, watchStatusTv, timeTv, programTv, proGuideTv, watchLiveTv;
    private ProgramAdapter programAdapter;
    List<Program> programs = new ArrayList<>();
    private RecyclerView programRv;
    private ImageView tvThumbIv, shareIv, tvReportIV;

    private LinearLayout exoRewind, exoForward, seekbarLayout;
    ImageView exoDownloadIv;
    private TextView liveTv;

    boolean isDark;
    private OrientationEventListener myOrientationEventListener;
    private static String serverType;

    private boolean fullScreenByClick;
    private String currentProgramTime;
    private String currentProgramTitle;
    private String userId;

    private String urlType = "";
    private RelativeLayout descriptionLayout;
    private MaterialRippleLayout descriptionContatainer;
    private TextView dGenryTv;
    private RecyclerView internalServerRv, externalServerRv, serverRv;
    private LinearLayout internalDownloadLayout, externalDownloadLayout;
    private boolean activeMovie;

    private TextView sereisTitleTv;
    private RelativeLayout seriestLayout;
    private ImageView favIv;

    private RelativeLayout mRlTouch;
    private boolean intLeft, intRight;
    private int sWidth, sHeight;
    private long diffX, diffY;
    private Display display;
    private Point size;
    private float downX, downY;
    private AudioManager mAudioManager;
    private int aspectClickCount = 1;

    private DatabaseHelper db;
    private HelperUtils helperUtils;
    private boolean vpnStatus;
    private ContinueWatchingViewModel viewModel;
    private long resumePosition = 0L;
    private static long playerCurrentPosition = 0L;
    private static long mediaDuration = 0L;
    //season download
    private LinearLayout seasonDownloadLayout;
    private Spinner seasonDownloadSpinner;
    private RecyclerView seasonDownloadRecyclerView;
    private DownloadViewModel downloadViewModel;
    private ConfigViewModel configViewModel;
    private SubscriptionDialog subscriptionDialog;
    private boolean isPaid = false;
    private CommonModels selectedObj;

    // En dispositivos TV no se expone Chromecast (no tiene sentido emitir desde una TV).
    private boolean isNotTV() {
        UiModeManager uiModeManager = (UiModeManager) getSystemService(UI_MODE_SERVICE);
        return uiModeManager.getCurrentModeType() != android.content.res.Configuration.UI_MODE_TYPE_TELEVISION;
    }

    // Chromecast solo se configura cuando no es TV y Play Services está disponible; si no, el botón de cast no se muestra.
    private boolean isCastApiAvailable() {
        return isNotTV() && GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS;

    }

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
        setContentView(R.layout.activity_details);
        configViewModel = new ViewModelProvider(DetailsActivity.this).get(ConfigViewModel.class);

        Intent intent = getIntent();
        if (intent == null) {
            Log.w(TAG, "DetailsFlow: getIntent() null, finishing");
            finish();
            return;
        }
        isFromContinueWatching = intent.getBooleanExtra(IS_FROM_CONTINUE_WATCHING, false);
        categoryType = intent.getStringExtra("vType");
        id = intent.getStringExtra("id");
        Log.d(TAG, "DetailsFlow: onCreate intent id=" + id + " categoryType=" + categoryType + " isFromContinueWatching=" + isFromContinueWatching);

        if (!isFromContinueWatching && configViewModel != null && PreferenceUtils.isMandatoryLogin(configViewModel) && !PreferenceUtils.isLoggedIn(DetailsActivity.this)) {
            Log.d(TAG, "DetailsFlow: finishing (mandatory login, not logged in)");
            startActivity(new Intent(DetailsActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // La app bloquea uso con VPN: se muestra aviso y se cierra la actividad (evita NPE en onStart por no haber llamado initViews).
        helperUtils = new HelperUtils(DetailsActivity.this);
        vpnStatus = helperUtils.isVpnConnectionAvailable();
        if (vpnStatus) {
            Log.d(TAG, "DetailsFlow: finishing (VPN detected)");
            helperUtils.showWarningDialog(DetailsActivity.this, getString(R.string.vpn_detected), getString(R.string.close_vpn));
            finish();
            return;
        }

        db = DatabaseHelper.getInstance(DetailsActivity.this);

        mAudioManager = (AudioManager) getApplicationContext().getSystemService(Context.AUDIO_SERVICE);

        //---analytics-----------
        FirebaseAnalytics mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        Bundle bundle = new Bundle();
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, "id");
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, "details_activity");
        bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "activity");
        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);

        initViews();

        if (isDark) {
            tvTopLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window_light));
            sheduleLayout.setBackground(ContextCompat.getDrawable(this, R.drawable.rounded_black_transparent));
            etComment.setBackground(ContextCompat.getDrawable(this, R.drawable.round_grey_transparent));
            btnComment.setTextColor(ContextCompat.getColor(this, R.color.grey_20));
            topbarLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.dark));
            subscribeBt.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_rounded_dark));

            descriptionContatainer.setBackground(ContextCompat.getDrawable(this, R.drawable.gradient_black_transparent));
        }
        // chrome cast

        if (isCastApiAvailable()) {
            try {
                CastButtonFactory.setUpMediaRouteButton(getApplicationContext(), mediaRouteButton);
                CastContext castContext = CastContext.getSharedInstance(this);
                castPlayer = new CastPlayer(castContext);
                castPlayer.setSessionAvailabilityListener(this);

                // cast button will show if the cast device will be available
                if (castContext.getCastState() != CastState.NO_DEVICES_AVAILABLE)
                    mediaRouteButton.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                Log.e(TAG, "onCreate: cast is not available: " + e.getLocalizedMessage());
            }
        }


        // start the shimmer effect
        shimmerFrameLayout.setVisibility(VISIBLE);
        shimmerFrameLayout.startShimmer();
        playerHeight = lPlay.getLayoutParams().height;
        progressBar.setMax(100); // 100 maximum value for the progress value
        progressBar.setProgress(50);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webView.setWebChromeClient(new WebChromeClient());

        // Atrás: si hay reproducción en curso solo se sale de full screen y se muestra la descripción; si no hay vídeo activo se cierra la actividad (onBackPressed).
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activeMovie) {
                    setPlayerNormalScreen();
                    if (player != null) {
                        player.setPlayWhenReady(false);
                        player.stop();
                    }
                    showDescriptionLayout();
                    activeMovie = false;
                } else {
                    onBackPressed();
                }
            }
        });

        fromAds = intent.getBooleanExtra("fromAds", false);
        castSession = intent.getBooleanExtra("castSession", false);

        if (isFromContinueWatching) {
            id = intent.getStringExtra(CONTENT_ID);
            title = intent.getStringExtra(CONTENT_TITLE);
            castImageUrl = intent.getStringExtra(IMAGE_URL);
            categoryType = intent.getStringExtra(CATEGORY_TYPE);
            serverType = intent.getStringExtra(SERVER_TYPE);
            mediaUrl = intent.getStringExtra(STREAM_URL);
            playerCurrentPosition = intent.getLongExtra(POSITION, 0);
            resumePosition = playerCurrentPosition;
        }

        // userId solo se obtiene si hay sesión; así se evita NPE cuando no hay usuario en la BD.
        userId = null;
        if (PreferenceUtils.isLoggedIn(DetailsActivity.this)) {
            try {
                com.code.files.network.model.User user = db.getUserData();
                if (user != null) userId = user.getUserId();
            } catch (Exception e) {
                Log.e(TAG, "getUserData error", e);
            }
        }

        // Si no venimos de Continuar viendo y faltan id o tipo, no se puede cargar nada; se cierra para evitar NPE en getMovieData/getSeriesData/getTvData.
        if (!isFromContinueWatching && (id == null || id.isEmpty() || categoryType == null || categoryType.isEmpty())) {
            Log.w(TAG, "DetailsFlow: finishing (id or categoryType invalid: id=" + id + " categoryType=" + categoryType + ")");
            Toast.makeText(this, getString(R.string.error_toast), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        //ContinueWatching State
        viewModel = new ViewModelProvider(this).get(ContinueWatchingViewModel.class);
        /*initialize view model and pass it to adapter*/
        downloadViewModel = new ViewModelProvider(this).get(DownloadViewModel.class);


        // Sin login no tiene sentido mostrar favoritos: el backend necesita userId para guardar/consultar.
        if (PreferenceUtils.isLoggedIn(DetailsActivity.this)) {
            imgAddFav.setVisibility(VISIBLE);
        } else {
            imgAddFav.setVisibility(GONE);
        }

        commentsAdapter = new CommentsAdapter(this, listComment);
        rvComment.setLayoutManager(new LinearLayoutManager(this));
        rvComment.setHasFixedSize(true);
        rvComment.setNestedScrollingEnabled(false);
        rvComment.setAdapter(commentsAdapter);
        getComments();
        imgFull.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                controlFullScreenPlayer();
            }
        });
        imgSubtitle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSubtitleDialog(DetailsActivity.this, listSub);
            }
        });

        imgAudio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (player != null) {
                    TrackSelectionDialog.showForPlayer(
                            DetailsActivity.this,
                            player,
                            getString(R.string.track_selection_title));
                }
            }
        });

        btnComment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!PreferenceUtils.isLoggedIn(DetailsActivity.this)) {
                    startActivity(new Intent(DetailsActivity.this, LoginActivity.class));
                    new ToastMsg(DetailsActivity.this).toastIconError(getString(R.string.login_first));
                } else if (etComment.getText().toString().equals("")) {
                    new ToastMsg(DetailsActivity.this).toastIconError(getString(R.string.comment_empty));
                } else {
                    String comment = etComment.getText().toString();
                    addComment(id, PreferenceUtils.getUserId(DetailsActivity.this), comment);
                }
            }
        });

        imgAddFav.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isFav) {
                    removeFromFav();
                } else {
                    addToFav();
                }
            }
        });

        // its for tv series only when description layout visibility gone.
        favIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isFav) {
                    removeFromFav();
                } else {
                    addToFav();
                }
            }
        });


        if (!isNetworkAvailable()) {
            new ToastMsg(DetailsActivity.this).toastIconError(getString(R.string.no_internet));
        }
        // Pull-to-refresh vuelve a ejecutar initGetData(): limpia estado previo y recarga película/serie/TV desde la API (útil si falló la primera vez o cambió algo en el servidor).
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                clear_previous();
                initGetData();
            }
        });

        subscriptionDialog = new SubscriptionDialog(DetailsActivity.this, configViewModel);
        subscriptionDialog.setOnAdLoadingCallback(this);

        loadAd();

    }

    // Enlaza los ids del XML (activity_details y content_details) con las variables; sin esto no se puede mostrar ni controlar nada desde Java.
    public void initViews() {
        adView = findViewById(R.id.adView);
        llBottom = findViewById(R.id.llbottom);
        tvDes = findViewById(R.id.tv_details);
        //tvCast = findViewById(R.id.tv_cast);
        tvRelease = findViewById(R.id.tv_release_date);
        tvName = findViewById(R.id.text_name);
        tvDirector = findViewById(R.id.tv_director);
        tvGenre = findViewById(R.id.tv_genre);
        swipeRefreshLayout = findViewById(R.id.swipe_layout);
        imgAddFav = findViewById(R.id.add_fav);
        imgBack = findViewById(R.id.img_back);
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        llBottomParent = findViewById(R.id.llbottomparent);
        lPlay = findViewById(R.id.play);
        rvRelated = findViewById(R.id.rv_related);
        tvRelated = findViewById(R.id.tv_related);
        shimmerFrameLayout = findViewById(R.id.shimmer_view_container);
        btnComment = findViewById(R.id.btn_comment);
        etComment = findViewById(R.id.et_comment);
        rvComment = findViewById(R.id.recyclerView_comment);
        llcomment = findViewById(R.id.llcomments);
        simpleExoPlayerView = findViewById(R.id.video_view);
        youtubePlayerView = findViewById(R.id.youtubePlayerView);
        exoplayerLayout = findViewById(R.id.exoPlayerLayout);
        subtitleView = findViewById(R.id.subtitle);
        playerLayout = findViewById(R.id.player_layout);
        imgFull = findViewById(R.id.img_full_scr);
        aspectRatioIv = findViewById(R.id.aspect_ratio_iv);
        externalPlayerIv = findViewById(R.id.external_player_iv);
        volumControlIv = findViewById(R.id.volumn_control_iv);
        volumnControlLayout = findViewById(R.id.volumn_layout);
        volumnSeekbar = findViewById(R.id.volumn_seekbar);
        TextView volumnTv = findViewById(R.id.volumn_tv);
        rvServer = findViewById(R.id.rv_server_list);
        rvServerForTV = findViewById(R.id.rv_server_list_for_tv);
        seasonSpinner = findViewById(R.id.season_spinner);
        seasonSpinnerContainer = findViewById(R.id.spinner_container);
        imgSubtitle = findViewById(R.id.img_subtitle);
        imgAudio = findViewById(R.id.img_audio);
        mediaRouteButton = findViewById(R.id.media_route_button);
        chromeCastTv = findViewById(R.id.chrome_cast_tv);
        castControlView = findViewById(R.id.cast_control_view);
        tvLayout = findViewById(R.id.tv_layout);
        sheduleLayout = findViewById(R.id.p_shedule_layout);
        tvTitleTv = findViewById(R.id.tv_title_tv);
        programRv = findViewById(R.id.program_guide_rv);
        tvTopLayout = findViewById(R.id.tv_top_layout);
        tvThumbIv = findViewById(R.id.tv_thumb_iv);
        shareIv = findViewById(R.id.share_iv);
        tvReportIV = findViewById(R.id.tv_report_iv);
        watchStatusTv = findViewById(R.id.watch_status_tv);
        timeTv = findViewById(R.id.time_tv);
        programTv = findViewById(R.id.program_type_tv);
        exoRewind = findViewById(R.id.rewind_layout);
        exoForward = findViewById(R.id.forward_layout);
        seekbarLayout = findViewById(R.id.seekbar_layout);
        liveTv = findViewById(R.id.live_tv);
        castRv = findViewById(R.id.cast_rv);
        proGuideTv = findViewById(R.id.pro_guide_tv);
        watchLiveTv = findViewById(R.id.watch_live_tv);

        contentDetails = findViewById(R.id.content_details);
        subscriptionLayout = findViewById(R.id.subscribe_layout);
        subscribeBt = findViewById(R.id.subscribe_bt);
        backIv = findViewById(R.id.des_back_iv);
        subBackIv = findViewById(R.id.back_iv);
        topbarLayout = findViewById(R.id.topbar);

        descriptionLayout = findViewById(R.id.description_layout);
        descriptionContatainer = findViewById(R.id.lyt_parent);
        watchNowBt = findViewById(R.id.watch_now_bt);
        downloadBt = findViewById(R.id.download_bt);
        trailerBt = findViewById(R.id.trailer_bt);
        downloadAndTrailerBtContainer = findViewById(R.id.downloadBt_container);
        posterIv = findViewById(R.id.poster_iv);
        thumbIv = findViewById(R.id.image_thumb);
        audioOnlyPosterIv = findViewById(R.id.audio_only_poster_iv);
        audioOnlyLabelTv = findViewById(R.id.audio_only_label_tv);
        //descriptionBackIv = findViewById(R.id.back_iv);
        dGenryTv = findViewById(R.id.genre_tv);
        serverIv = findViewById(R.id.img_server);

        seriestLayout = findViewById(R.id.series_layout);
        favIv = findViewById(R.id.add_fav2);
        sereisTitleTv = findViewById(R.id.seriest_title_tv);
        shareIv2 = findViewById(R.id.share_iv2);
        reportIv = findViewById(R.id.report_iv);
        //season download
        seasonDownloadLayout = findViewById(R.id.seasonDownloadLayout);
        seasonDownloadSpinner = findViewById(R.id.seasonSpinnerField);
        seasonDownloadRecyclerView = findViewById(R.id.seasonDownloadRecyclerView);


    }

    // Alterna full screen (landscape, sin barras del sistema) y normal (portrait). isFullScr guarda el estado para no perderlo al rotar.
    @SuppressLint("SourceLockedOrientationActivity")
    public void controlFullScreenPlayer() {
        if (isFullScr) {
            fullScreenByClick = false;
            isFullScr = false;
            swipeRefreshLayout.setVisibility(VISIBLE);
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

            if (isVideo) {
                lPlay.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, playerHeight));
            } else {
                lPlay.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, playerHeight));
            }

            // reset the orientation
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        } else {

            fullScreenByClick = true;
            isFullScr = true;
            swipeRefreshLayout.setVisibility(GONE);
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

            lPlay.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));

            // reset the orientation
            //setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        }
    }


    // Se ejecuta cada vez que la actividad pasa a primer plano. Aquí se decide el camino: reanudar stream (Continuar viendo) o cargar detalle desde API.
    @Override
    protected void onStart() {
        super.onStart();
        // Si onCreate hizo return temprano (p. ej. VPN), las vistas no se inicializaron y cualquier uso causa NPE/crash.
        if (lPlay == null || imgBack == null) {
            Log.w(TAG, "DetailsFlow: onStart finishing (views not initialized)");
            finish();
            return;
        }
        if (!AppConfig.ENABLE_EXTERNAL_PLAYER) {
            externalPlayerIv.setVisibility(GONE);
        }
        try {
            // Continuar viendo ya trae URL y tipo en el Intent; no hace falta llamar a la API, solo iniciar el reproductor. El resto necesita getMovieData/getSeriesData/getTvData para obtener servidores y metadatos.
            if (isFromContinueWatching) {
                releasePlayer();
                resetCastPlayer();
                setPlayerFullScreen();
                progressBar.setVisibility(VISIBLE);
                swipeRefreshLayout.setVisibility(GONE);
                lPlay.setVisibility(VISIBLE);
                imgFull.setVisibility(GONE);
                initVideoPlayer(mediaUrl, DetailsActivity.this, serverType);
            } else {
                initGetData();
            }
        } catch (Exception e) {
            // Si initVideoPlayer o initGetData fallan (p. ej. URL null, NPE), se intenta al menos cargar datos con initGetData para que la pantalla no quede en blanco.
            Log.e(TAG, "onStart error: " + e.getMessage(), e);
            try {
                initGetData();
            } catch (Exception ex) {
                Log.e(TAG, "onStart retry error: " + ex.getMessage(), ex);
            }
        }

        if (mAudioManager != null) {
            volumnSeekbar.setMax(mAudioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
            int currentVolumn = mAudioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            volumnSeekbar.setProgress(currentVolumn);
        }

        volumnSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                if (b) {
                    //volumnTv.setText(i+"");
                    mAudioManager.setStreamVolume(AudioManager.STREAM_MUSIC, i, AudioManager.FLAG_SHOW_UI);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        volumControlIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                volumnControlLayout.setVisibility(VISIBLE);
            }
        });

        aspectRatioIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (aspectClickCount == 1) {
                    simpleExoPlayerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL);
                    player.setVideoScalingMode(C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                    aspectClickCount = 2;
                } else if (aspectClickCount == 2) {
                    simpleExoPlayerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
                    player.setVideoScalingMode(C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                    aspectClickCount = 3;
                } else if (aspectClickCount == 3) {
                    simpleExoPlayerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
                    player.setVideoScalingMode(C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                    aspectClickCount = 1;
                }

            }
        });

        externalPlayerIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (mediaUrl != null) {
                    if (!tv) {
                        // set player normal/ portrait screen if not tv
                        descriptionLayout.setVisibility(VISIBLE);
                        setPlayerNormalScreen();
                    }
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setDataAndType(Uri.parse(mediaUrl), "video/*");
                    startActivity(Intent.createChooser(intent, "Complete action using"));
                }

            }
        });

        // listServer lo rellena getMovieData/getTvData con las fuentes que devuelve la API. Un solo servidor -> reproducir directo; varios -> elegir en diálogo. Contenido de pago sin plan activo -> mostrar suscripción antes de reproducir.
        watchNowBt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!listServer.isEmpty()) {
                    if (listServer.size() == 1) {
                        if (isPaid) {
                            if (PreferenceUtils.isActivePlan(DetailsActivity.this)) {
                                playMovie(listServer.get(0));
                            } else {
                                selectedObj = listServer.get(0);
                                subscriptionDialog.showDialog();
                            }
                        } else {
                            playMovie(listServer.get(0));
                        }
                    } else {
                        openServerDialog();
                    }
                } else {
                    Toast.makeText(DetailsActivity.this, R.string.no_video_found, Toast.LENGTH_SHORT).show();
                }
            }
        });

        downloadBt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!listInternalDownload.isEmpty() || !listExternalDownload.isEmpty()) {
                    if (AppConfig.ENABLE_DOWNLOAD_TO_ALL) {
                        openDownloadServerDialog();
                    } else {
                        if (PreferenceUtils.isLoggedIn(DetailsActivity.this) && PreferenceUtils.isActivePlan(DetailsActivity.this)) {
                            openDownloadServerDialog();
                        } else {
                            Toast.makeText(DetailsActivity.this, R.string.download_not_permitted, Toast.LENGTH_SHORT).show();
                            Log.e("Download", "not permitted");
                        }
                    }
                } else {
                    Toast.makeText(DetailsActivity.this, R.string.no_download_server_found, Toast.LENGTH_SHORT).show();
                }
            }
        });

        trailerBt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (trailerUrl != null && !trailerUrl.equalsIgnoreCase("")) {
                    serverType = YOUTUBE;
                    mediaUrl = trailerUrl;
                    CommonModels commonModels = new CommonModels();
                    commonModels.setStremURL(trailerUrl);
                    commonModels.setServerType(YOUTUBE);
                    descriptionLayout.setVisibility(GONE);
                    lPlay.setVisibility(VISIBLE);
                    releasePlayer();
                    preparePlayer(commonModels);
                }

            }
        });

        watchLiveTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideExoControlForTv();
                initMoviePlayer(mediaUrl, serverType, DetailsActivity.this);

                watchStatusTv.setText(getString(R.string.watching_on) + " " + getString(R.string.app_name));
                watchLiveTv.setVisibility(GONE);

                timeTv.setText(currentProgramTime);
                programTv.setText(currentProgramTitle);
            }
        });

        shareIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Tools.share(DetailsActivity.this, title);
            }
        });

        tvReportIV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reportMovie();
            }
        });

        shareIv2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (title == null) {
                    new ToastMsg(DetailsActivity.this).toastIconError("Title should not be empty.");
                    return;
                }
                Tools.share(DetailsActivity.this, title);
            }
        });

        //report icon
        reportIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reportMovie();
            }
        });

        if (isCastApiAvailable() && castPlayer != null) {
            castPlayer.addListener(new Player.Listener() {
                @Override
                public void onPlayerStateChanged(boolean playWhenReady, int playbackState) {

                    if (playWhenReady && playbackState == CastPlayer.STATE_READY) {
                        progressBar.setVisibility(View.GONE);
                        Log.e("STATE PLAYER:::", String.valueOf(isPlaying));
                    } else if (playbackState == CastPlayer.STATE_READY) {
                        progressBar.setVisibility(View.GONE);
                        Log.e("STATE PLAYER:::", String.valueOf(isPlaying));
                    } else if (playbackState == CastPlayer.STATE_BUFFERING) {
                        progressBar.setVisibility(VISIBLE);
                        Log.e("STATE PLAYER:::", String.valueOf(isPlaying));
                    } else {
                        Log.e("STATE PLAYER:::", String.valueOf(isPlaying));
                    }
                }
            });

        }

        serverIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openServerDialog();
            }
        });

        simpleExoPlayerView.setControllerVisibilityListener(new PlayerControlView.VisibilityListener() {
            @Override
            public void onVisibilityChange(int visibility) {
                if (visibility == 0) {
                    imgBack.setVisibility(VISIBLE);

                    if (categoryType.equals("tv") || categoryType.equals("tvseries")) {
                        imgFull.setVisibility(VISIBLE);
                    } else {
                        imgFull.setVisibility(GONE);
                    }

                    // invisible download icon for live tv
                    if (download_check.equals("1")) {
                        if (!tv) {
                            if (activeMovie) {
                                serverIv.setVisibility(VISIBLE);
                            }
                        } else {
                        }
                    } else {
                    }

                    if (listSub.size() != 0) {
                        imgSubtitle.setVisibility(VISIBLE);
                    }
                    //imgSubtitle.setVisibility(VISIBLE);
                } else {
                    imgBack.setVisibility(GONE);
                    imgFull.setVisibility(GONE);
                    imgSubtitle.setVisibility(GONE);
                    volumnControlLayout.setVisibility(GONE);
                }
            }
        });

        subscribeBt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (userId == null) {
                    new ToastMsg(DetailsActivity.this).toastIconError(getResources().getString(R.string.subscribe_error));
                    startActivity(new Intent(DetailsActivity.this, LoginActivity.class));
                    finish();
                } else {
                    startActivity(new Intent(DetailsActivity.this, PurchasePlanActivity.class));
                }

            }
        });
        backIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        subBackIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

    }


    String videoReport = "", audioReport = "", subtitleReport = "", messageReport = "";

    private void reportMovie() {
        //open movie report dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.movie_report_dialog, null);
        builder.setView(view);
        final AlertDialog dialog = builder.create();
        dialog.setCancelable(false);

        TextView movieTitle = view.findViewById(R.id.movie_title);
        RadioGroup videoGroup = view.findViewById(R.id.radio_group_video);
        RadioGroup audioGroup = view.findViewById(R.id.radio_group_audio);
        RadioGroup subtitleGroup = view.findViewById(R.id.radio_group_subtitle);
        //EditText message = view.findViewById(R.id.report_message_et);
        TextInputEditText message = view.findViewById(R.id.report_message_et);
        Button submitButton = view.findViewById(R.id.submit_button);
        Button cancelButton = view.findViewById(R.id.cancel_button);
        LinearLayout subtitleLayout = view.findViewById(R.id.subtitleLayout);
        if (this.categoryType.equalsIgnoreCase("tv")) {
            subtitleLayout.setVisibility(GONE);
        }

        movieTitle.setText("Report for: " + title);
        if (!isDark) {
            movieTitle.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
        }


        videoGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // find the radiobutton by returned id
                RadioButton radioButton = (RadioButton) view.findViewById(checkedId);
                videoReport = radioButton.getText().toString();
            }
        });

        audioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // find the radiobutton by returned id
                RadioButton radioButton = (RadioButton) view.findViewById(checkedId);
                audioReport = radioButton.getText().toString();
            }
        });

        subtitleGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // find the radiobutton by returned id
                RadioButton radioButton = (RadioButton) view.findViewById(checkedId);
                subtitleReport = radioButton.getText().toString();
            }
        });

        submitButton.setOnClickListener(v -> {
            messageReport = message.getText().toString().trim();
            Retrofit retrofit = RetrofitClient.getRetrofitInstance();
            ReportApi api = retrofit.create(ReportApi.class);
            Call<ResponseBody> call = api.submitReport(AppConfig.API_KEY, categoryType, id, videoReport, audioReport, subtitleReport, messageReport);
            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.code() == 200) {
                        new ToastMsg(getApplicationContext()).toastIconSuccess("Report submitted");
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
        });
        cancelButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

    }

    private void updateContinueWatchingData() {
        if (!categoryType.equals("tv")) {
            try {
                long position = playerCurrentPosition;
                long duration = mediaDuration;
                float progress = 0;
                if (position != 0 && duration != 0) {
                    progress = calculateProgress(position, duration);
                }

                //---update into continueWatching------
                ContinueWatchingModel model = new ContinueWatchingModel(id, title,
                        castImageUrl, progress, position, mediaUrl,
                        categoryType, serverType);
                viewModel.update(model);
            } catch (NullPointerException e) {
                e.printStackTrace();
            }
        }
    }

    @SuppressLint("SourceLockedOrientationActivity")
    public void setPlayerNormalScreen() {
        swipeRefreshLayout.setVisibility(VISIBLE);
        lPlay.setVisibility(GONE);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        //close embed link playing
        if (webView.getVisibility() == VISIBLE) {
            if (webView != null) {
                Intent intent = new Intent(DetailsActivity.this, DetailsActivity.class);
                intent.putExtra("vType", categoryType);
                intent.putExtra("id", id);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        }

        lPlay.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, playerHeight));
    }

    @SuppressLint("SourceLockedOrientationActivity")
    public void setPlayerFullScreen() {
        swipeRefreshLayout.setVisibility(GONE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        if (isVideo) {
            lPlay.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));
        } else {
            lPlay.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT));
        }
    }

    private void openDownloadServerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.layout_download_server_dialog, null);
        internalDownloadLayout = view.findViewById(R.id.internal_download_layout);
        externalDownloadLayout = view.findViewById(R.id.external_download_layout);
        if (listExternalDownload.isEmpty()) {
            externalDownloadLayout.setVisibility(GONE);
        }
        if (listInternalDownload.isEmpty()) {
            internalDownloadLayout.setVisibility(GONE);
        }
        internalServerRv = view.findViewById(R.id.internal_download_rv);
        externalServerRv = view.findViewById(R.id.external_download_rv);
        DownloadAdapter internalDownloadAdapter = new DownloadAdapter(this, listInternalDownload, true, downloadViewModel);
        internalServerRv.setLayoutManager(new LinearLayoutManager(this));
        internalServerRv.setHasFixedSize(true);
        internalServerRv.setAdapter(internalDownloadAdapter);

        DownloadAdapter externalDownloadAdapter = new DownloadAdapter(this, listExternalDownload, true, downloadViewModel);
        externalServerRv.setLayoutManager(new LinearLayoutManager(this));
        externalServerRv.setHasFixedSize(true);
        externalServerRv.setAdapter(externalDownloadAdapter);

        builder.setView(view);

        final AlertDialog dialog = builder.create();
        dialog.show();
    }

    // Punto único de entrada para "empezar a reproducir": se llama desde el botón Ver ahora (con el primer servidor) o desde el listener del ServerAdapter al elegir uno. Siempre se libera el reproductor anterior para evitar estados inconsistentes.
    private void playMovie(CommonModels model) {
        releasePlayer();
        preparePlayer(model);
        descriptionLayout.setVisibility(GONE);
        lPlay.setVisibility(VISIBLE);
    }

    // Cuando hay más de un servidor, el usuario elige aquí. El mismo listener que en la lista de servidores de la pantalla (onItemClick) llama a playMovie o muestra el diálogo de suscripción si el contenido es de pago.
    private void openServerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.layout_server_dialog, null);
        serverRv = view.findViewById(R.id.serverRv);
        serverAdapter = new ServerAdapter(this, listServer, "movie");
        serverRv.setLayoutManager(new LinearLayoutManager(this));
        serverRv.setHasFixedSize(true);
        serverRv.setAdapter(serverAdapter);

        ImageView closeIv = view.findViewById(R.id.close_iv);
        builder.setView(view);

        final AlertDialog dialog = builder.create();
        dialog.show();

        closeIv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        final ServerAdapter.OriginalViewHolder[] viewHolder = {null};
        serverAdapter.setOnItemClickListener(new ServerAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, CommonModels obj, int position, ServerAdapter.OriginalViewHolder holder) {
                selectedObj = obj;
                if (isPaid && !PreferenceUtils.isActivePlan(DetailsActivity.this)) {
                    fromAds = false;
                    subscriptionDialog.showDialog();
                } else {
                    playMovie(selectedObj);
                }

                //serverAdapter.chanColor(viewHolder[0], position);
                //holder.name.setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
                //viewHolder[0] = holder;
            }

            @Override
            public void getFirstUrl(String url) {
                mediaUrl = url;
            }

            @Override
            public void hideDescriptionLayout() {
                descriptionLayout.setVisibility(GONE);
                lPlay.setVisibility(VISIBLE);
                dialog.dismiss();

            }
        });

    }

    // activeMovie = true hace que el botón atrás no cierre la actividad sino que vuelva a la descripción. Los subtítulos se cargan aquí para que el diálogo de subtítulos tenga la lista antes de que empiece el stream. Si hay sesión Chromecast se usa la cola de cast en vez de ExoPlayer local.
    public void preparePlayer(CommonModels obj) {
        activeMovie = true;
        setPlayerFullScreen();
        mediaUrl = obj.getStremURL();
        if (!castSession) {
            initMoviePlayer(obj.getStremURL(), obj.getServerType(), DetailsActivity.this);

            listSub.clear();
            if (obj.getListSub() != null) {
                listSub.addAll(obj.getListSub());
            }

            if (listSub.size() != 0) {
                imgSubtitle.setVisibility(VISIBLE);
            } else {
                imgSubtitle.setVisibility(GONE);
            }

        } else {
            if (obj.getServerType().equalsIgnoreCase("embed")) {
                castSession = false;
                if (castPlayer != null) {
                    castPlayer.setSessionAvailabilityListener(null);
                    castPlayer.release();
                }
                // invisible control ui of exoplayer
                player.setPlayWhenReady(true);
                simpleExoPlayerView.setUseController(true);
                // invisible control ui of casting
                castControlView.setVisibility(GONE);
                chromeCastTv.setVisibility(GONE);
            } else {
                showQueuePopup(DetailsActivity.this, null, getMediaInfo());
            }
        }
    }

    void clear_previous() {
        //strCast = "";
        strDirector = "";
        strGenre = "";
        //listDownload.clear();
        listInternalDownload.clear();
        listExternalDownload.clear();
        programs.clear();
        castCrews.clear();
    }

    private void prepareSubtitleList(Context context, List<SubtitleModel> list) {
    }

    public void showSubtitleDialog(Context context, List<SubtitleModel> list) {
        ViewGroup viewGroup = findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.custom_dialog_subtitle, viewGroup, false);
        ImageView cancel = dialogView.findViewById(R.id.cancel);

        RecyclerView recyclerView = dialogView.findViewById(R.id.recyclerView);
        SubtitleAdapter adapter = new SubtitleAdapter(context, list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);

        alertDialog = builder.create();
        alertDialog.show();

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.cancel();
            }
        });

    }

    @Override
    public void onCastSessionAvailable() {
        castSession = true;
        MediaMetadata movieMetadata = new MediaMetadata(MediaMetadata.MEDIA_TYPE_MOVIE);
        movieMetadata.putString(MediaMetadata.KEY_TITLE, title);
        //movieMetadata.putString(MediaMetadata.KEY_ALBUM_ARTIST, "Test Artist");
        movieMetadata.addImage(new WebImage(Uri.parse(castImageUrl)));
        MediaInfo mediaInfo = new MediaInfo.Builder(mediaUrl)
                .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
                .setContentType(MimeTypes.VIDEO_UNKNOWN)
                .setMetadata(movieMetadata).build();

        final MediaQueueItem[] mediaItems = {new MediaQueueItem.Builder(mediaInfo).build()};

        CastSession currentCastSession = CastContext.getSharedInstance(this).getSessionManager().getCurrentCastSession();
        if (currentCastSession != null && currentCastSession.isConnected()) {
            RemoteMediaClient remoteMediaClient = currentCastSession.getRemoteMediaClient();
            if (remoteMediaClient != null) {
                remoteMediaClient.queueLoad(mediaItems, 0, MediaStatus.REPEAT_MODE_REPEAT_OFF, 3000, null);
            }
        }

        // visible control ui of casting
        castControlView.setVisibility(VISIBLE);
        if (castPlayer != null) {
            castControlView.setPlayer(castPlayer);
        }
        castControlView.addVisibilityListener(new PlayerControlView.VisibilityListener() {
            @Override
            public void onVisibilityChange(int visibility) {
                if (visibility == GONE) {
                    castControlView.setVisibility(VISIBLE);
                    chromeCastTv.setVisibility(VISIBLE);
                }
            }
        });

        // invisible control ui of exoplayer
        player.setPlayWhenReady(false);
        simpleExoPlayerView.setUseController(false);
    }

    @Override
    public void onCastSessionUnavailable() {
        // make cast session false
        castSession = false;
        // invisible control ui of exoplayer
        player.setPlayWhenReady(true);
        simpleExoPlayerView.setUseController(true);

        // invisible control ui of casting
        castControlView.setVisibility(GONE);
        chromeCastTv.setVisibility(GONE);
    }

    public void initServerTypeForTv(String serverType) {
        this.serverType = serverType;
    }

    @Override
    public void onProgramClick(Program program) {
        if (program.getProgramStatus().equals("onaired") && program.getVideoUrl() != null) {
            showExoControlForTv();
            initMoviePlayer(program.getVideoUrl(), "tv", this);
            timeTv.setText(program.getTime());
            programTv.setText(program.getTitle());
        } else {
            new ToastMsg(DetailsActivity.this).toastIconError("Not Yet");
        }
    }

    //this method will be called when related tv channel is clicked
    @Override
    public void onRelatedTvClicked(CommonModels obj) {
        categoryType = obj.getVideoType();
        id = obj.getId();
        initGetData();
    }

    // this will call when any episode is clicked
    //if it is embed player will go full screen
    @Override
    public void onEpisodeItemClickTvSeries(String type, View view, EpiModel obj, int position, EpisodeAdapter.OriginalViewHolder holder) {
        if (type.equalsIgnoreCase("embed")) {
            CommonModels model = new CommonModels();
            model.setStremURL(obj.getStreamURL());
            model.setServerType(obj.getServerType());
            model.setListSub(null);
            releasePlayer();
            // resetCastPlayer();
            preparePlayer(model);
        } else {
            if (obj != null) {
                if (obj.getSubtitleList().size() != 0) {
                    listSub.clear();
                    listSub.addAll(obj.getSubtitleList());
                    imgSubtitle.setVisibility(VISIBLE);
                } else {
                    listSub.clear();
                    imgSubtitle.setVisibility(GONE);
                }

                initMoviePlayer(obj.getStreamURL(), obj.getServerType(), DetailsActivity.this);
            }
        }
    }

    @Override
    public void onAdShowedSuccessfully() {
        fromAds = true;
        playMovie(selectedObj);
    }

    @Override
    public void onFailedToShow() {
        fromAds = false;

    }

    private class SubtitleAdapter extends RecyclerView.Adapter<SubtitleAdapter.OriginalViewHolder> {
        private List<SubtitleModel> items = new ArrayList<>();
        private Context ctx;

        public SubtitleAdapter(Context context, List<SubtitleModel> items) {
            this.items = items;
            ctx = context;
        }

        @Override
        public SubtitleAdapter.OriginalViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            SubtitleAdapter.OriginalViewHolder vh;
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_subtitle, parent, false);
            vh = new SubtitleAdapter.OriginalViewHolder(v);
            return vh;
        }

        @Override
        public void onBindViewHolder(SubtitleAdapter.OriginalViewHolder holder, final int position) {
            final SubtitleModel obj = items.get(position);
            holder.name.setText(obj.getLanguage());

            holder.lyt_parent.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setSelectedSubtitle(mediaSource, obj.getUrl(), ctx);
                    alertDialog.cancel();
                }
            });

        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        public class OriginalViewHolder extends RecyclerView.ViewHolder {
            public TextView name;
            private View lyt_parent;

            public OriginalViewHolder(View v) {
                super(v);
                name = v.findViewById(R.id.name);
                lyt_parent = v.findViewById(R.id.lyt_parent);
            }
        }
    }

    private void loadAd() {
        ConfigViewModel configViewModel = new ViewModelProvider(DetailsActivity.this).get(ConfigViewModel.class);
        new BannerAds(this, this, adView, configViewModel).showBannerAds();
        new PopUpAds(this, DetailsActivity.this, configViewModel).showInterstitialAd();
    }

    // Primera carga de la pantalla cuando no vienes de Continuar viendo. Si la configuración del app exige login y no hay sesión, se redirige a Login y se hace finish() para no mostrar detalle sin estar logueado; al salir de Login quedas en la pantalla anterior (inicio). Luego se comprueba VPN y según categoryType se llama a getMovieData, getSeriesData o getTvData (cada uno rellena sus propias listas y vistas).
    private void initGetData() {
        if (configViewModel != null && PreferenceUtils.isMandatoryLogin(configViewModel) && !PreferenceUtils.isLoggedIn(DetailsActivity.this)) {
            Log.d(TAG, "DetailsFlow: initGetData finishing (mandatory login, not logged in)");
            startActivity(new Intent(DetailsActivity.this, LoginActivity.class));
            finish();
            return;
        }

        helperUtils = new HelperUtils(DetailsActivity.this);
        vpnStatus = helperUtils.isVpnConnectionAvailable();
        if (vpnStatus) {
            helperUtils.showWarningDialog(DetailsActivity.this, getString(R.string.vpn_detected), getString(R.string.close_vpn));
        } else {
            // Películas y series comparten la lista de "relacionados" (rvRelated). La rama tvseries no muestra Ver ahora/Descargar/Tráiler porque el flujo es por temporada/episodio; la rama movie sí y getMovieData rellena listServer.
            if (!"tv".equals(categoryType)) {

                relatedAdapter = new HomePageAdapter(this, listRelated, PreferenceUtils.isMandatoryLogin(configViewModel));
                rvRelated.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL,
                        false));
                rvRelated.setHasFixedSize(true);
                rvRelated.setAdapter(relatedAdapter);

                if ("tvseries".equals(categoryType)) {

                    seasonSpinnerContainer.setVisibility(VISIBLE);
                    rvServer.setVisibility(VISIBLE);
                    serverIv.setVisibility(GONE);

                    rvRelated.removeAllViews();
                    listRelated.clear();
                    rvServer.removeAllViews();
                    listServer.clear();
                    listServer.clear();

                    downloadBt.setVisibility(GONE);
                    watchNowBt.setVisibility(GONE);
                    trailerBt.setVisibility(GONE);

                    // cast & crew adapter
                    castCrewAdapter = new CastCrewAdapter(this, castCrews);
                    castRv.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
                    castRv.setHasFixedSize(true);
                    castRv.setAdapter(castCrewAdapter);

                    getSeriesData(categoryType, id);

                    if (listSub.size() == 0) {
                        imgSubtitle.setVisibility(GONE);
                    }

                } else {
                    imgFull.setVisibility(GONE);
                    listServer.clear();
                    rvRelated.removeAllViews();
                    listRelated.clear();
                    if (listSub.size() == 0) {
                        imgSubtitle.setVisibility(GONE);
                    }

                    castCrewAdapter = new CastCrewAdapter(this, castCrews);
                    castRv.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
                    castRv.setHasFixedSize(true);
                    castRv.setAdapter(castCrewAdapter);

                    getMovieData(categoryType, id);

                    final ServerAdapter.OriginalViewHolder[] viewHolder = {null};
                }

                if (PreferenceUtils.isLoggedIn(DetailsActivity.this)) {
                    getFavStatus();
                }

            } else {
                // TV en vivo: no hay subtítulos ni comentarios en la API; se muestra el layout específico de TV (guía de programas, canal actual) y getTvData además inicia la reproducción al recibir la respuesta.
                tv = true;
                imgSubtitle.setVisibility(GONE);
                llcomment.setVisibility(GONE);
                serverIv.setVisibility(GONE);

                rvServer.setVisibility(VISIBLE);
                descriptionLayout.setVisibility(GONE);
                lPlay.setVisibility(VISIBLE);

                // hide exo player some control
                hideExoControlForTv();

                tvLayout.setVisibility(VISIBLE);

                // hide program guide if its disable from api
                if (!PreferenceUtils.isProgramGuideEnabled(configViewModel)) {
                    proGuideTv.setVisibility(GONE);
                    programRv.setVisibility(GONE);

                }

                watchStatusTv.setText(getString(R.string.watching_on) + " " + getString(R.string.app_name));

                tvRelated.setText(getString(R.string.all_tv_channel));

                rvServer.removeAllViews();
                listServer.clear();
                rvRelated.removeAllViews();
                listRelated.clear();

                programAdapter = new ProgramAdapter(programs, this);
                programRv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
                programRv.setHasFixedSize(true);
                programRv.setAdapter(programAdapter);
                programAdapter.setOnProgramClickListener(this);

                //----related rv----------
                //relatedTvAdapter = new LiveTvHomeAdapter(this, listRelated, TAG);
                relatedTvAdapter = new RelatedTvAdapter(listRelated, DetailsActivity.this, PreferenceUtils.isMandatoryLogin(configViewModel));
                rvRelated.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
                rvRelated.setHasFixedSize(true);
                rvRelated.setAdapter(relatedTvAdapter);
                relatedTvAdapter.setListener(DetailsActivity.this);

                imgAddFav.setVisibility(GONE);

                serverAdapter = new ServerAdapter(this, listServer, "tv");
                rvServerForTV.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
                rvServerForTV.setHasFixedSize(true);
                rvServerForTV.setAdapter(serverAdapter);
                Log.e(TAG, "initGetData: TV");
                getTvData(categoryType, id);
                llBottom.setVisibility(GONE);

                final ServerAdapter.OriginalViewHolder[] viewHolder = {null};
                serverAdapter.setOnItemClickListener(new ServerAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(View view, CommonModels obj, int position, ServerAdapter.OriginalViewHolder holder) {
                        mediaUrl = obj.getStremURL();

                        if (!castSession) {
                            initMoviePlayer(obj.getStremURL(), obj.getServerType(), DetailsActivity.this);

                        } else {

                            if (obj.getServerType().toLowerCase().equals("embed")) {

                                castSession = false;
                                if (castPlayer != null) {
                                    castPlayer.setSessionAvailabilityListener(null);
                                    castPlayer.release();
                                }

                                // invisible control ui of exoplayer
                                player.setPlayWhenReady(true);
                                simpleExoPlayerView.setUseController(true);

                                // invisible control ui of casting
                                castControlView.setVisibility(GONE);
                                chromeCastTv.setVisibility(GONE);
                            } else {
                                showQueuePopup(DetailsActivity.this, null, getMediaInfo());
                            }
                        }

                        serverAdapter.chanColor(viewHolder[0], position);
                        holder.name.setTextColor(ContextCompat.getColor(DetailsActivity.this, R.color.colorPrimary));
                        viewHolder[0] = holder;
                    }

                    @Override
                    public void getFirstUrl(String url) {
                        mediaUrl = url;
                    }

                    @Override
                    public void hideDescriptionLayout() {

                    }
                });


            }
        }
    }

    private void openWebActivity(String s, Context context, String videoType) {
        if (isPlaying) {
            player.release();
        }
        progressBar.setVisibility(GONE);
        playerLayout.setVisibility(GONE);

        webView.loadUrl(s);
        webView.setWebChromeClient(new WebChromeClient());
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webView.setVisibility(VISIBLE);

    }

    // Algunas fuentes (embed, gdrive) son páginas web con reproductor propio; no se puede usar ExoPlayer con la URL cruda. El resto (hls, rtmp, mp4, etc.) pasa a initVideoPlayer para reproducir en esta misma pantalla.
    public void initMoviePlayer(String url, String type, Context context) {
        serverType = type;
        urlType = type;
        if (type.equals("embed") || type.equals("gdrive") /*|| type.equalsIgnoreCase("youtube-live")*/) {
            isVideo = false;
            openWebActivity(url, context, type);
        } else {
            isVideo = true;
            initVideoPlayer(url, context, type);
        }
    }

    // Se inserta en Continuar viendo para que luego el usuario pueda reanudar desde la lista. Se crea un único ExoPlayer y según el tipo de stream: hls/rtmp se construye MediaSource y se llama play(); youtube no se puede reproducir con ExoPlayer estándar, se abre YoutubeActivity y se hace finish() para que al volver no quede esta actividad en medio; el default son URLs que pueden ser de Dailymotion/Vimeo/etc. y necesitan ParseStreamLink para obtener la URL real antes de play().
    public void initVideoPlayer(String url, Context context, String type) {
        progressBar.setVisibility(VISIBLE);
        // Si el backend envía mp3 o la URL es .mp3, mostramos carátula y "Reproduciendo audio" desde el inicio (no dependemos de onTracksChanged, que puede llegar tarde o no dispararse si el contenedor se trata como video).
        boolean isAudioOnlyByType = "mp3".equalsIgnoreCase(type);
        boolean isAudioOnlyByUrl = url != null && url.toLowerCase().endsWith(".mp3");
        if (isAudioOnlyByType || isAudioOnlyByUrl) {
            isAudioOnlyContent = true;
            if (audioOnlyPosterIv != null) {
                audioOnlyPosterIv.setVisibility(View.VISIBLE);
                if (castImageUrl != null && !castImageUrl.isEmpty()) {
                    Picasso.get().load(castImageUrl)
                            .placeholder(R.drawable.placeholder_black)
                            .error(R.drawable.placeholder_black)
                            .into(audioOnlyPosterIv);
                }
            }
            if (audioOnlyLabelTv != null) audioOnlyLabelTv.setVisibility(View.VISIBLE);
        } else {
            isAudioOnlyContent = false;
            if (audioOnlyPosterIv != null) audioOnlyPosterIv.setVisibility(View.GONE);
            if (audioOnlyLabelTv != null) audioOnlyLabelTv.setVisibility(View.GONE);
        }
        Log.e(TAG, "initVideoPlayer: type: " + type);
        if (!categoryType.equals("tv")) {
            ContinueWatchingModel model = new ContinueWatchingModel(id, title, castImageUrl, 0, 0, url, categoryType, type);
            viewModel.insert(model);
        }

        if (player != null) {
            player.stop();
            player.release();
        }

        webView.setVisibility(GONE);
        playerLayout.setVisibility(VISIBLE);
        exoplayerLayout.setVisibility(VISIBLE);
        youtubePlayerView.setVisibility(GONE);
        swipeRefreshLayout.setVisibility(VISIBLE);

        trackSelector = new DefaultTrackSelector(DetailsActivity.this);
        DefaultRenderersFactory renderersFactory = new DefaultRenderersFactory(this);
        renderersFactory.setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER);
        player = new ExoPlayer.Builder(context, renderersFactory)
                .setTrackSelector(trackSelector)
                .build();

        Uri uri = Uri.parse(url);
        switch (type) {
            case "hls":
                mediaSource = hlsMediaSource(uri, context);
                play(mediaSource);
                break;
            case YOUTUBE:
            case YOUTUBE_LIVE:
                /**play Youtube-live video**/

                /**tag 18 : 360p, tag: 22 : 720p, 133: live*/
                //extractYoutubeUrl(url, context, 18);
                // initYoutubePlayer(url);
                //go to youtube player activity
                Intent youtubeIntent = new Intent(DetailsActivity.this, YoutubeActivity.class);
                youtubeIntent.putExtra("url", url);
                startActivity(youtubeIntent);
                finish();
                break;
            case "rtmp":
                mediaSource = rtmpMediaSource(uri);
                play(mediaSource);
                break;
            default:
                // URLs de Dailymotion, Vimeo, Tubi, etc. no son directas; ParseStreamLink resuelve la URL reproducible y en onSuccess se crea la MediaSource y se llama play(). onError muestra toast.
                Log.e(TAG, "initVideoPlayer: link: " + url );
                Log.e(TAG, "initVideoPlayer: type: " + type );
                new ParseStreamLink(DetailsActivity.this, url, type, new LinkParserCallback() {
                    @Override
                    public void onSuccess(List<Stream> result) {
                        String extension = result.get(0).getExtension();
                        if (extension.equalsIgnoreCase("m3u8")) {
                            mediaSource = hlsMediaSource(Uri.parse(result.get(0).getUrl()), context);
                        } else {
                            mediaSource = mediaSource(Uri.parse(result.get(0).getUrl()), context);
                        }
                        play(mediaSource);
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "onError: " + error);
                        new ToastMsg(DetailsActivity.this).toastIconError(error);

                    }
                }).parseLink();
                break;
        }


    }

    // Conecta la MediaSource al ExoPlayer y arranca. resumePosition > 0 viene de Continuar viendo y se hace seek para no empezar desde el principio. El listener actualiza la UI (progressBar, isPlaying) y mantiene Continuar viendo al día.
    private void play(MediaSource mediaSource) {
        try {
            player.setMediaSource(mediaSource, true);
            player.prepare();
            simpleExoPlayerView.setPlayer(player);
            player.setPlayWhenReady(true);

            if (resumePosition > 0) {
                player.seekTo(resumePosition);
                player.setPlayWhenReady(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (player != null) {
            player.addListener(playerListener);
        }
    }

    private void initYoutubePlayer(String url) {
        Log.e(TAG, "youtube_live: " + url);
        progressBar.setVisibility(GONE);

        playerLayout.setVisibility(GONE);
        exoplayerLayout.setVisibility(GONE);
        youtubePlayerView.setVisibility(VISIBLE);
        swipeRefreshLayout.setVisibility(VISIBLE);
        releasePlayer();
        String[] separated = url.split("=");

        YouTubePlayerFragment fragment = YouTubePlayerFragment.newInstance();
        FragmentTransaction transaction = getFragmentManager().beginTransaction();
        transaction.replace(R.id.youtubePlayerView, fragment);
        transaction.commit();
        fragment.initialize("AIzaSyBURBj1a4kTjmOJzaZ3naLOJ7x66vEb_KI"
                , new YouTubePlayer.OnInitializedListener() {
                    @Override
                    public void onInitializationSuccess(YouTubePlayer.Provider provider, YouTubePlayer youTubePlayer, boolean wasRestored) {
                        if (!wasRestored) {
                            youTubePlayer.cueVideo(separated[1]);
                            youTubePlayer.play();
                        }
                    }

                    @Override
                    public void onInitializationFailure(YouTubePlayer.Provider provider, YouTubeInitializationResult youTubeInitializationResult) {

                    }
                });
    }

    private Handler handler = new Handler(Looper.getMainLooper());
    // Callbacks del reproductor: cuando está READY y reproduciendo se programa un runnable que cada segundo actualiza la entrada en Continuar viendo (posición y duración). En ENDED se elimina de Continuar viendo. En error se deja de mostrar progreso para no dar sensación de carga infinita.
    private Player.Listener playerListener = new Player.Listener() {
        @Override
        public void onTimelineChanged(Timeline timeline, int reason) {
        }

        @Override
        public void onTracksChanged(Tracks tracks) {
            if (audioOnlyPosterIv == null || player == null) return;
            boolean hasVideo = false;
            for (Tracks.Group group : tracks.getGroups()) {
                if (group.getType() == C.TRACK_TYPE_VIDEO) {
                    hasVideo = true;
                    break;
                }
            }
            if (hasVideo) {
                isAudioOnlyContent = false;
                audioOnlyPosterIv.setVisibility(View.GONE);
                if (audioOnlyLabelTv != null) audioOnlyLabelTv.setVisibility(View.GONE);
            } else {
                isAudioOnlyContent = true;
                audioOnlyPosterIv.setVisibility(View.VISIBLE);
                if (audioOnlyLabelTv != null) audioOnlyLabelTv.setVisibility(View.VISIBLE);
                if (castImageUrl != null && !castImageUrl.isEmpty()) {
                    Picasso.get().load(castImageUrl)
                            .placeholder(R.drawable.placeholder_black)
                            .error(R.drawable.placeholder_black)
                            .into(audioOnlyPosterIv);
                }
            }
        }

        @Override
        public void onPlaybackStateChanged(int playbackState) {
            boolean playWhenReady = player != null && player.getPlayWhenReady();
            if (playWhenReady && playbackState == Player.STATE_READY) {
                isPlaying = true;
                progressBar.setVisibility(View.GONE);
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (!categoryType.equals("tv") && player != null) {
                            playerCurrentPosition = player.getCurrentPosition();
                            mediaDuration = player.getDuration();
                            updateContinueWatchingData();
                        }
                        handler.postDelayed(this, 1000);
                    }
                }, 1000);
            } else if (playbackState == Player.STATE_READY) {
                progressBar.setVisibility(View.GONE);
                isPlaying = false;
            } else if (playbackState == Player.STATE_BUFFERING) {
                isPlaying = false;
                progressBar.setVisibility(VISIBLE);
            } else if (playbackState == Player.STATE_ENDED) {
                ContinueWatchingModel model = new ContinueWatchingModel(id, title,
                        castImageUrl, 0, 0, mediaUrl,
                        categoryType, serverType);
                viewModel.delete(model);
            } else {
                isPlaying = false;
                if (player != null) {
                    playerCurrentPosition = player.getCurrentPosition();
                    mediaDuration = player.getDuration();
                }
            }
        }

        @Override
        public void onPlayerError(PlaybackException error) {
            isPlaying = false;
            progressBar.setVisibility(View.GONE);
            String message = isAudioOnlyContent
                    ? getString(R.string.audio_playback_error)
                    : getString(R.string.video_not_available);
            showToastNoIcon(message);
        }
    };

    private long calculateProgress(long position, long duration) {
        return (position * 100 / duration);
    }

    /** Toast discreto abajo, sin icono de app (evita el que Android 11+ añade por defecto). */
    @SuppressLint("ShowToast")
    private void showToastNoIcon(CharSequence message) {
        View view = LayoutInflater.from(this).inflate(R.layout.toast_text_only, null);
        ((TextView) view.findViewById(R.id.toast_message)).setText(message);
        Toast toast = new Toast(this);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(view);
        toast.show();
    }

    private MediaSource rtmpMediaSource(Uri uri) {
        DataSource.Factory dataSourceFactory = new RtmpDataSource.Factory();
        return new ProgressiveMediaSource.Factory(dataSourceFactory)
                .createMediaSource(MediaItem.fromUri(uri));
    }

    private MediaSource hlsMediaSource(Uri uri, Context context) {
        DataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(context,
                new DefaultHttpDataSource.Factory().setUserAgent(Util.getUserAgent(context, "oxoo")));
        return new HlsMediaSource.Factory(dataSourceFactory)
                .createMediaSource(MediaItem.fromUri(uri));
    }

    private MediaSource mediaSource(Uri uri, Context context) {
        return new DefaultMediaSourceFactory(
                new DefaultHttpDataSource.Factory().setUserAgent("exoplayer"))
                .createMediaSource(MediaItem.fromUri(uri));
    }

    public void setSelectedSubtitle(MediaSource mediaSource, String subtitle, Context context) {
        MergingMediaSource mergedSource;
        if (subtitle != null) {
            Uri subtitleUri = Uri.parse(subtitle);

            MediaItem.SubtitleConfiguration subtitleConfig =
                    new MediaItem.SubtitleConfiguration.Builder(subtitleUri)
                            .setMimeType(MimeTypes.TEXT_VTT)
                            .setLanguage("en")
                            .build();

            DataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(context,
                    new DefaultHttpDataSource.Factory().setUserAgent(Util.getUserAgent(context, CLASS_NAME)));

            MediaSource subtitleSource = new SingleSampleMediaSource
                    .Factory(dataSourceFactory)
                    .createMediaSource(subtitleConfig, C.TIME_UNSET);

            mergedSource = new MergingMediaSource(mediaSource, subtitleSource);
            player.setMediaSource(mergedSource, false);
            player.prepare();
            player.setPlayWhenReady(true);

        } else {
            Toast.makeText(context, "there is no subtitle", Toast.LENGTH_SHORT).show();
        }
    }

    private void addToFav() {
        if (userId == null || id == null) return;
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        FavouriteApi api = retrofit.create(FavouriteApi.class);
        Call<FavoriteModel> call = api.addToFavorite(AppConfig.API_KEY, userId, id);
        call.enqueue(new Callback<FavoriteModel>() {
            @Override
            public void onResponse(Call<FavoriteModel> call, retrofit2.Response<FavoriteModel> response) {
                if (response.code() == 200) {
                    if (response.body().getStatus().equalsIgnoreCase("success")) {
                        new ToastMsg(DetailsActivity.this).toastIconSuccess(response.body().getMessage());
                        isFav = true;
                        //imgAddFav.setBackgroundResource(R.drawable.ic_favorite_white);
                        imgAddFav.setImageResource(R.drawable.ic_favorite_white);
                    } else {
                        new ToastMsg(DetailsActivity.this).toastIconError(response.body().getMessage());
                    }
                } else {
                    new ToastMsg(DetailsActivity.this).toastIconError(getString(R.string.error_toast));
                }
            }

            @Override
            public void onFailure(Call<FavoriteModel> call, Throwable t) {
                new ToastMsg(DetailsActivity.this).toastIconError(getString(R.string.error_toast));

            }
        });

    }

    private void paidControl(String isPaid) {
        if (fromAds) {
            contentDetails.setVisibility(VISIBLE);
            subscriptionLayout.setVisibility(GONE);
            return;
        }
        if ("1".equals(isPaid)) {
            if (PreferenceUtils.isLoggedIn(DetailsActivity.this)) {
                if (PreferenceUtils.isActivePlan(DetailsActivity.this)) {
                    if (PreferenceUtils.isValid(DetailsActivity.this)) {
                        contentDetails.setVisibility(VISIBLE);
                        subscriptionLayout.setVisibility(GONE);
                    } else {
                        PreferenceUtils.updateSubscriptionStatus(DetailsActivity.this);
                    }
                } else {
                    contentDetails.setVisibility(GONE);
                    subscriptionLayout.setVisibility(VISIBLE);
                    releasePlayer();
                }
            } else {
                startActivity(new Intent(DetailsActivity.this, LoginActivity.class));
                finish();
            }
        } else {
            //free content
            contentDetails.setVisibility(VISIBLE);
            subscriptionLayout.setVisibility(GONE);
        }
    }

    private void getActiveStatus(String userId) {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        SubscriptionApi subscriptionApi = retrofit.create(SubscriptionApi.class);

        Call<ActiveStatus> call = subscriptionApi.getActiveStatus(AppConfig.API_KEY, userId);
        call.enqueue(new Callback<ActiveStatus>() {
            @Override
            public void onResponse(Call<ActiveStatus> call, retrofit2.Response<ActiveStatus> response) {
                ActiveStatus activeStatus = response.body();
                if (!activeStatus.getStatus().equals("active")) {
                    contentDetails.setVisibility(GONE);
                    subscriptionLayout.setVisibility(VISIBLE);
                } else {
                    contentDetails.setVisibility(VISIBLE);
                    subscriptionLayout.setVisibility(GONE);
                }

                PreferenceUtils.updateSubscriptionStatus(DetailsActivity.this);
            }

            @Override
            public void onFailure(Call<ActiveStatus> call, Throwable t) {
                t.printStackTrace();
            }
        });

    }

    // API de detalle de canal de TV. La respuesta trae el stream actual (y si es YouTube se abre YoutubeActivity). También se rellenan la guía de programas y la lista de otros canales (listRelated) para el RecyclerView lateral.
    private void getTvData(final String vtype, final String vId) {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        SingleDetailsTVApi api = retrofit.create(SingleDetailsTVApi.class);
        Call<SingleDetailsTV> call = api.getSingleDetails(AppConfig.API_KEY, vtype, vId);
        call.enqueue(new Callback<SingleDetailsTV>() {
            @Override
            public void onResponse(Call<SingleDetailsTV> call, retrofit2.Response<SingleDetailsTV> response) {
                swipeRefreshLayout.setRefreshing(false);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(GONE);
                if (response.code() != 200 || response.body() == null) {
                    Toast.makeText(DetailsActivity.this, getString(R.string.something_went_text), Toast.LENGTH_SHORT).show();
                    return;
                }
                SingleDetailsTV detailsModel = response.body();

                String isPaid = detailsModel.getIsPaid();
                if (isPaid != null && isPaid.equalsIgnoreCase("1")) {
                    paidControl(isPaid);
                }

                title = detailsModel.getTvName() != null ? detailsModel.getTvName() : "";
                tvName.setText(title);
                tvName.setVisibility(GONE);
                tvTitleTv.setText(title);
                tvDes.setText(detailsModel.getDescription() != null ? detailsModel.getDescription() : "");

                V_URL = detailsModel.getStreamUrl();
                castImageUrl = detailsModel.getThumbnailUrl();
                String thumbUrl = detailsModel.getThumbnailUrl();
                if (thumbUrl != null && !thumbUrl.isEmpty()) {
                    Picasso.get().load(thumbUrl).placeholder(R.drawable.placeholder_black).error(R.drawable.placeholder_black).into(tvThumbIv);
                } else {
                    tvThumbIv.setImageResource(R.drawable.placeholder_black);
                }

                String streamFrom = detailsModel.getStreamFrom();
                String streamUrl = detailsModel.getStreamUrl();
                if (streamFrom != null && streamUrl != null && !streamUrl.isEmpty()) {
                    CommonModels model = new CommonModels();
                    model.setTitle("HD");
                    model.setStremURL(streamUrl);
                    model.setServerType(streamFrom);
                    listServer.add(model);

                    if ("youtube".equalsIgnoreCase(streamFrom) || "youtube_live".equalsIgnoreCase(streamFrom)) {
                        Intent intent = new Intent(DetailsActivity.this, YoutubeActivity.class);
                        intent.putExtra("url", streamUrl);
                        startActivity(intent);
                    } else {
                        initMoviePlayer(streamUrl, streamFrom, DetailsActivity.this);
                    }
                } else {
                    Toast.makeText(DetailsActivity.this, getString(R.string.something_went_text), Toast.LENGTH_SHORT).show();
                }

                currentProgramTime = detailsModel.getCurrentProgramTime() != null ? detailsModel.getCurrentProgramTime() : "";
                currentProgramTitle = detailsModel.getCurrentProgramTitle() != null ? detailsModel.getCurrentProgramTitle() : "";
                timeTv.setText(currentProgramTime);
                programTv.setText(currentProgramTitle);

                if (PreferenceUtils.isProgramGuideEnabled(configViewModel)) {
                    List<ProgramGuide> programGuideList = detailsModel.getProgramGuide();
                    if (programGuideList != null) {
                        for (ProgramGuide programGuide : programGuideList) {
                            if (programGuide == null) continue;
                            Program program = new Program();
                            program.setId(programGuide.getId());
                            program.setTitle(programGuide.getTitle());
                            program.setProgramStatus(programGuide.getProgramStatus());
                            program.setTime(programGuide.getTime());
                            program.setVideoUrl(programGuide.getVideoUrl());
                            programs.add(program);
                        }
                    }
                    if (programs.size() <= 0) {
                        proGuideTv.setVisibility(GONE);
                        programRv.setVisibility(GONE);
                    } else {
                        proGuideTv.setVisibility(VISIBLE);
                        programRv.setVisibility(VISIBLE);
                        programAdapter.notifyDataSetChanged();
                    }
                }

                List<AllTvChannel> allTvChannelList = detailsModel.getAllTvChannel();
                if (allTvChannelList != null) {
                    for (AllTvChannel allTvChannel : allTvChannelList) {
                        if (allTvChannel == null) continue;
                        CommonModels models = new CommonModels();
                        models.setImageUrl(allTvChannel.getPosterUrl());
                        models.setTitle(allTvChannel.getTvName());
                        models.setVideoType("tv");
                        models.setIsPaid(allTvChannel.getIsPaid());
                        models.setId(allTvChannel.getLiveTvId());
                        listRelated.add(models);
                    }
                }
                if (listRelated.size() == 0) {
                    tvRelated.setVisibility(GONE);
                }
                relatedTvAdapter.notifyDataSetChanged();

                List<AdditionalMediaSource> serverArray = detailsModel.getAdditionalMediaSource();
                if (serverArray != null) {
                    for (AdditionalMediaSource jsonObject : serverArray) {
                        if (jsonObject == null) continue;
                        CommonModels models = new CommonModels();
                        models.setTitle(jsonObject.getLabel());
                        models.setStremURL(jsonObject.getUrl());
                        models.setServerType(jsonObject.getSource());
                        listServer.add(models);
                    }
                }
                serverAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<SingleDetailsTV> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(GONE);
                Toast.makeText(DetailsActivity.this, getString(R.string.something_went_text), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "getTvData onFailure", t);
            }
        });

    }

    // API de detalle de serie. La respuesta incluye temporadas y episodios por temporada; se construye seasonList para el spinner y se asigna un EpisodeAdapter que al pulsar un episodio llama a onEpisodeItemClickTvSeries (que termina en initMoviePlayer con la URL del episodio). También se rellenan reparto y relacionados.
    private void getSeriesData(String vtype, String vId) {
        Log.e(TAG, "getSeriesData: " + vId + ", userId: " + userId);
        final List<String> seasonList = new ArrayList<>();
        final List<String> seasonListForDownload = new ArrayList<>();
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        SingleDetailsApi api = retrofit.create(SingleDetailsApi.class);
        Call<SingleDetails> call = api.getSingleDetails(AppConfig.API_KEY, vtype, vId);
        call.enqueue(new Callback<SingleDetails>() {
            @Override
            public void onResponse(Call<SingleDetails> call, retrofit2.Response<SingleDetails> response) {
                if (response.code() == 200) {
                    swipeRefreshLayout.setRefreshing(false);
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(GONE);

                    SingleDetails singleDetails = response.body();
                    if (singleDetails == null) {
                        return;
                    }

                    paidControl(singleDetails.getIsPaid());

                    title = singleDetails.getTitle();
                    sereisTitleTv.setText(title);
                    castImageUrl = singleDetails.getThumbnailUrl();
                    seriesTitle = title;
                    tvName.setText(title);
                    tvRelease.setText("Release On " + singleDetails.getRelease());
                    tvDes.setText(singleDetails.getDescription());

                    Picasso.get().load(singleDetails.getPosterUrl()).placeholder(R.drawable.placeholder_black).error(R.drawable.placeholder_black)
                            .into(posterIv);
                    Picasso.get().load(singleDetails.getThumbnailUrl()).placeholder(R.drawable.placeholder_black).error(R.drawable.placeholder_black)
                            .into(thumbIv);

                    download_check = singleDetails.getEnableDownload();
                    trailerUrl = singleDetails.getTrailerUrl();
                    castImageUrl = singleDetails.getThumbnailUrl();
                    downloadBt.setVisibility(GONE);
                    trailerBt.setVisibility(GONE);
                    downloadAndTrailerBtContainer.setVisibility(GONE);
                    if (trailerUrl != null && !trailerUrl.equalsIgnoreCase("")) {
                        downloadAndTrailerBtContainer.setVisibility(VISIBLE);
                        trailerBt.setVisibility(VISIBLE);
                        downloadBt.setVisibility(GONE);
                    }

                    //----director---------------
                    if (singleDetails.getDirector() != null) {
                        for (int i = 0; i < singleDetails.getDirector().size(); i++) {
                            Director director = singleDetails.getDirector().get(i);
                            if (i == singleDetails.getDirector().size() - 1) {
                                strDirector = strDirector + director.getName();
                            } else {
                                strDirector = strDirector + director.getName() + ", ";
                            }
                        }
                    }
                    tvDirector.setText(strDirector);

                    //----cast---------------
                    if (singleDetails.getCast() != null) {
                        for (int i = 0; i < singleDetails.getCast().size(); i++) {
                            Cast cast = singleDetails.getCast().get(i);

                            CastCrew castCrew = new CastCrew();
                            castCrew.setId(cast.getStarId());
                            castCrew.setName(cast.getName());
                            castCrew.setUrl(cast.getUrl());
                            castCrew.setImageUrl(cast.getImageUrl());
                            castCrews.add(castCrew);
                        }
                    }
                    castCrewAdapter.notifyDataSetChanged();

                    //---genre---------------
                    if (singleDetails.getGenre() != null) {
                        for (int i = 0; i < singleDetails.getGenre().size(); i++) {
                            Genre genre = singleDetails.getGenre().get(i);
                            if (i == singleDetails.getGenre().size() - 1) {
                                strGenre = strGenre + genre.getName();
                            } else {
                                strGenre = strGenre + genre.getName() + ", ";
                            }
                        }
                    }
                    setGenreText();

                    //----related tv series---------------
                    if (singleDetails.getRelatedTvseries() != null)
                    for (int i = 0; i < singleDetails.getRelatedTvseries().size(); i++) {
                        RelatedMovie relatedTvSeries = singleDetails.getRelatedTvseries().get(i);

                        CommonModels models = new CommonModels();
                        models.setTitle(relatedTvSeries.getTitle());
                        models.setImageUrl(relatedTvSeries.getThumbnailUrl());
                        models.setId(relatedTvSeries.getVideosId());
                        models.setVideoType("tvseries");
                        models.setIsPaid(relatedTvSeries.getIsPaid());
                        listRelated.add(models);
                    }

                    if (listRelated.size() == 0) {
                        tvRelated.setVisibility(GONE);
                    }
                    relatedAdapter.notifyDataSetChanged();

                    //----season and episode download------------
                    if (singleDetails.getSeason() == null) return;
                    for (int i = 0; i < singleDetails.getSeason().size(); i++) {
                        Season season = singleDetails.getSeason().get(i);
                        CommonModels models = new CommonModels();
                        String season_name = season.getSeasonsName();
                        models.setTitle(season.getSeasonsName());
                        seasonList.add("Season: " + season.getSeasonsName());
                        seasonListForDownload.add(season.getSeasonsName());

                        //----episode------
                        List<EpiModel> epList = new ArrayList<>();
                        epList.clear();
                        for (int j = 0; j < singleDetails.getSeason().get(i).getEpisodes().size(); j++) {
                            Episode episode = singleDetails.getSeason().get(i).getEpisodes().get(j);

                            EpiModel model = new EpiModel();
                            model.setSeson(season_name);
                            model.setEpi(episode.getEpisodesName());
                            model.setStreamURL(episode.getFileUrl());
                            model.setServerType(episode.getFileType());
                            model.setImageUrl(episode.getImageUrl());
                            model.setSubtitleList(episode.getSubtitle());
                            epList.add(model);
                        }
                        models.setListEpi(epList);
                        listServer.add(models);
                    }

                     /*if season downloads are enable
                        generate a list of downloads of every season*/
                    //----download list--------
                    if (seasonList.size() > 0) {
                        setSeasonData(seasonList);
                        //check if download is enabled
                        if (singleDetails.getEnableDownload().equalsIgnoreCase("1")) {
                            setSeasonDownloadData(seasonListForDownload, singleDetails.getSeason());
                        } else {
                            seasonDownloadLayout.setVisibility(GONE);
                        }
                    } else {
                        seasonSpinnerContainer.setVisibility(GONE);
                    }
                }
            }

            @Override
            public void onFailure(Call<SingleDetails> call, Throwable t) {

            }
        });
    }

    public void setSeasonData(List<String> seasonData) {
        ArrayAdapter aa = new ArrayAdapter(this, android.R.layout.simple_spinner_item, seasonData);
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        //Setting the ArrayAdapter data on the Spinner
        seasonSpinner.setAdapter(aa);
        seasonSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                rvServer.removeAllViewsInLayout();
                rvServer.setLayoutManager(new LinearLayoutManager(DetailsActivity.this,
                        RecyclerView.VERTICAL, false));
                EpisodeAdapter episodeAdapter = new EpisodeAdapter(DetailsActivity.this,
                        listServer.get(i).getListEpi());
                rvServer.setAdapter(episodeAdapter);
                episodeAdapter.setOnEmbedItemClickListener(DetailsActivity.this);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void setSeasonDownloadData(List<String> seasonListArray, List<Season> seasonList) {
        ArrayAdapter arrayAdapter = new ArrayAdapter(this, android.R.layout.simple_spinner_item, seasonListArray);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seasonDownloadSpinner.setAdapter(arrayAdapter);

        seasonDownloadSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                List<DownloadLink> selectedSeasonDownloadList = new ArrayList<>();
                selectedSeasonDownloadList.clear();
                selectedSeasonDownloadList.addAll(seasonList.get(position).getDownloadLinks());
                seasonDownloadRecyclerView.removeAllViewsInLayout();
                seasonDownloadRecyclerView.setLayoutManager(new LinearLayoutManager(DetailsActivity.this,
                        RecyclerView.VERTICAL, false));
                EpisodeDownloadAdapter adapter = new EpisodeDownloadAdapter(DetailsActivity.this, selectedSeasonDownloadList, downloadViewModel);
                seasonDownloadRecyclerView.setAdapter(adapter);

            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void setGenreText() {
        tvGenre.setText(strGenre);
//        dGenryTv.setText(strGenre);
    }

    // API de detalle de película. La respuesta trae metadatos (título, descripción, director, género), reparto, películas relacionadas y sobre todo los "servidores" (URLs de streaming y tipo). Esos se guardan en listServer; el botón Ver ahora usa el primero o abre el diálogo si hay varios. Los enlaces de descarga van a listInternalDownload/listExternalDownload.
    private void getMovieData(String vtype, String vId) {
        shimmerFrameLayout.setVisibility(VISIBLE);
        shimmerFrameLayout.startShimmer();
        strDirector = "";
        strGenre = "";

        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        SingleDetailsApi api = retrofit.create(SingleDetailsApi.class);
        Call<SingleDetails> call = api.getSingleDetails(AppConfig.API_KEY, vtype, vId);
        call.enqueue(new Callback<SingleDetails>() {
            @Override
            public void onResponse(Call<SingleDetails> call, retrofit2.Response<SingleDetails> response) {
                if (response.code() == 200) {
                    shimmerFrameLayout.stopShimmer();
                    shimmerFrameLayout.setVisibility(GONE);
                    swipeRefreshLayout.setRefreshing(false);

                    SingleDetails singleDetails = response.body();
                    if (singleDetails == null) {
                        return;
                    }

                    String isPaidStr = singleDetails.getIsPaid();
                    isPaid = "1".equalsIgnoreCase(isPaidStr);
                    paidControl(isPaidStr);

                    download_check = singleDetails.getEnableDownload();
                    trailerUrl = singleDetails.getTrailerUrl();
                    castImageUrl = singleDetails.getThumbnailUrl();

                    if ("1".equals(download_check)) {
                        downloadBt.setVisibility(VISIBLE);
                    } else {
                        downloadBt.setVisibility(GONE);
                    }
                    if (trailerUrl == null || trailerUrl.equalsIgnoreCase("")) {
                        trailerBt.setVisibility(GONE);
                    } else {
                        trailerBt.setVisibility(VISIBLE);
                    }
                    if (!"1".equalsIgnoreCase(download_check)) {
                        if (trailerUrl == null || trailerUrl.equalsIgnoreCase(""))
                            downloadAndTrailerBtContainer.setVisibility(GONE);
                    } else {
                        downloadAndTrailerBtContainer.setVisibility(VISIBLE);
                    }
                    title = singleDetails.getTitle();
                    movieTitle = title;

                    tvName.setText(title);
                    tvRelease.setText("Release On " + singleDetails.getRelease());
                    tvDes.setText(singleDetails.getDescription());

                    Picasso.get().load(singleDetails.getPosterUrl()).placeholder(R.drawable.placeholder_black).error(R.drawable.placeholder_black)
                            .into(posterIv);
                    Picasso.get().load(singleDetails.getThumbnailUrl()).placeholder(R.drawable.placeholder_black).error(R.drawable.placeholder_black)
                            .into(thumbIv);

                    //----director---------------
                    if (singleDetails.getDirector() != null) {
                        for (int i = 0; i < singleDetails.getDirector().size(); i++) {
                            Director director = singleDetails.getDirector().get(i);
                            if (i == singleDetails.getDirector().size() - 1) {
                                strDirector = strDirector + director.getName();
                            } else {
                                strDirector = strDirector + director.getName() + ", ";
                            }
                        }
                    }
                    tvDirector.setText(strDirector);

                    //----cast---------------
                    if (singleDetails.getCast() != null) {
                        for (int i = 0; i < singleDetails.getCast().size(); i++) {
                            Cast cast = singleDetails.getCast().get(i);

                            CastCrew castCrew = new CastCrew();
                            castCrew.setId(cast.getStarId());
                            castCrew.setName(cast.getName());
                            castCrew.setUrl(cast.getUrl());
                            castCrew.setImageUrl(cast.getImageUrl());

                            castCrews.add(castCrew);
                        }
                    }
                    castCrewAdapter.notifyDataSetChanged();

                    //---genre---------------
                    if (singleDetails.getGenre() != null) {
                        for (int i = 0; i < singleDetails.getGenre().size(); i++) {
                            Genre genre = singleDetails.getGenre().get(i);
                            if (i == singleDetails.getGenre().size() - 1) {
                                strGenre = strGenre + genre.getName();
                            } else {
                                strGenre = strGenre + genre.getName() + ", ";
                            }
                        }
                    }
                    tvGenre.setText(strGenre);

                    //-----server----------
                    if (singleDetails.getVideos() != null) {
                        List<Video> serverList = new ArrayList<>(singleDetails.getVideos());
                        for (int i = 0; i < serverList.size(); i++) {
                            Video video = serverList.get(i);

                            CommonModels models = new CommonModels();
                            models.setTitle(video.getLabel());
                            models.setStremURL(video.getFileUrl());
                            models.setServerType(video.getFileType());

                            if ("mp4".equals(video.getFileType())) {
                                V_URL = video.getFileUrl();
                            }

                            //----subtitle-----------
                            List<Subtitle> subtitles = video.getSubtitle();
                            if (subtitles != null && subtitles.size() != 0) {
                                List<SubtitleModel> list = new ArrayList<>();
                                for (int j = 0; j < subtitles.size(); j++) {
                                    Subtitle subtitle = subtitles.get(j);
                                    SubtitleModel subtitleModel = new SubtitleModel();
                                    subtitleModel.setUrl(subtitle.getUrl());
                                    subtitleModel.setLanguage(subtitle.getLanguage());
                                    list.add(subtitleModel);
                                }
                                if (i == 0) {
                                    listSub.addAll(list);
                                }
                                models.setListSub(list);
                            } else {
                                models.setSubtitleURL(strSubtitle);
                            }
                            listServer.add(models);
                        }
                    }

                    if (serverAdapter != null) {
                        serverAdapter.notifyDataSetChanged();
                    }

                    //----related post---------------
                    if (singleDetails.getRelatedMovie() != null) {
                        for (int i = 0; i < singleDetails.getRelatedMovie().size(); i++) {
                            RelatedMovie relatedMovie = singleDetails.getRelatedMovie().get(i);
                            CommonModels models = new CommonModels();
                            models.setTitle(relatedMovie.getTitle());
                            models.setImageUrl(relatedMovie.getThumbnailUrl());
                            models.setId(relatedMovie.getVideosId());
                            models.setVideoType("movie");
                            models.setIsPaid(relatedMovie.getIsPaid());
                            listRelated.add(models);
                        }
                    }

                    if (listRelated.size() == 0) {
                        tvRelated.setVisibility(GONE);
                    }
                    relatedAdapter.notifyDataSetChanged();

                    //----download list---------
                    listExternalDownload.clear();
                    listInternalDownload.clear();
                    if (singleDetails.getDownloadLinks() != null) {
                        for (int i = 0; i < singleDetails.getDownloadLinks().size(); i++) {
                            DownloadLink downloadLink = singleDetails.getDownloadLinks().get(i);

                            CommonModels models = new CommonModels();
                            models.setTitle(downloadLink.getLabel());
                            models.setStremURL(downloadLink.getDownloadUrl());
                            models.setFileSize(downloadLink.getFileSize());
                            models.setResulation(downloadLink.getResolution());
                            models.setInAppDownload(downloadLink.isInAppDownload());
                            if (downloadLink.isInAppDownload()) {
                                listInternalDownload.add(models);
                            } else {
                                listExternalDownload.add(models);
                            }
                        }
                    }

                } else {
                    swipeRefreshLayout.setRefreshing(false);
                }
            }

            @Override
            public void onFailure(Call<SingleDetails> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
            }
        });
    }

    private void getFavStatus() {
        if (userId == null || id == null) return;
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        FavouriteApi api = retrofit.create(FavouriteApi.class);
        Call<FavoriteModel> call = api.verifyFavoriteList(AppConfig.API_KEY, userId, id);
        call.enqueue(new Callback<FavoriteModel>() {
            @Override
            public void onResponse(Call<FavoriteModel> call, retrofit2.Response<FavoriteModel> response) {
                if (response.code() == 200) {
                    if (response.body().getStatus().equalsIgnoreCase("success")) {
                        isFav = true;
                        //imgAddFav.setBackgroundResource(R.drawable.ic_favorite_white);
                        imgAddFav.setImageResource(R.drawable.ic_favorite_white);
                    } else {
                        isFav = false;
                        //imgAddFav.setBackgroundResource(R.drawable.ic_favorite_border_white);
                        imgAddFav.setImageResource(R.drawable.ic_favorite_border_white);
                    }
                    imgAddFav.setVisibility(VISIBLE);
                }
            }

            @Override
            public void onFailure(@NotNull Call<FavoriteModel> call, @NotNull Throwable t) {

            }
        });

    }

    private void removeFromFav() {
        if (userId == null || id == null) return;
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        FavouriteApi api = retrofit.create(FavouriteApi.class);
        Call<FavoriteModel> call = api.removeFromFavorite(AppConfig.API_KEY, userId, id);
        call.enqueue(new Callback<FavoriteModel>() {
            @Override
            public void onResponse(Call<FavoriteModel> call, retrofit2.Response<FavoriteModel> response) {
                if (response.code() == 200) {
                    if (response.body().getStatus().equalsIgnoreCase("success")) {
                        isFav = false;
                        new ToastMsg(DetailsActivity.this).toastIconSuccess(response.body().getMessage());
                        //imgAddFav.setBackgroundResource(R.drawable.ic_favorite_border_white);
                        imgAddFav.setImageResource(R.drawable.ic_favorite_border_white);
                    } else {
                        isFav = true;
                        new ToastMsg(DetailsActivity.this).toastIconError(response.body().getMessage());
                        //imgAddFav.setBackgroundResource(R.drawable.ic_favorite_white);
                        imgAddFav.setImageResource(R.drawable.ic_favorite_white);
                    }
                }
            }

            @Override
            public void onFailure(Call<FavoriteModel> call, Throwable t) {
                new ToastMsg(DetailsActivity.this).toastIconError(getString(R.string.fetch_error));
            }
        });
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager
                = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    private void addComment(String videoId, String userId, final String comments) {

        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        CommentApi api = retrofit.create(CommentApi.class);
        Call<PostCommentModel> call = api.postComment(AppConfig.API_KEY, videoId, userId, comments);
        call.enqueue(new Callback<PostCommentModel>() {
            @Override
            public void onResponse(Call<PostCommentModel> call, retrofit2.Response<PostCommentModel> response) {
                if (response.body().getStatus().equals("success")) {
                    rvComment.removeAllViews();
                    listComment.clear();
                    getComments();
                    etComment.setText("");
                    new ToastMsg(DetailsActivity.this).toastIconSuccess(response.body().getMessage());
                } else {
                    new ToastMsg(DetailsActivity.this).toastIconError(response.body().getMessage());
                }
            }

            @Override
            public void onFailure(Call<PostCommentModel> call, Throwable t) {

            }
        });
    }

    private void getComments() {

        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        CommentApi api = retrofit.create(CommentApi.class);
        Call<List<GetCommentsModel>> call = api.getAllComments(AppConfig.API_KEY, id);
        call.enqueue(new Callback<List<GetCommentsModel>>() {
            @Override
            public void onResponse(Call<List<GetCommentsModel>> call, retrofit2.Response<List<GetCommentsModel>> response) {
                if (response.code() == 200) {
                    listComment.addAll(response.body());

                    commentsAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<GetCommentsModel>> call, Throwable t) {

            }
        });

    }

    public void hideDescriptionLayout() {
        descriptionLayout.setVisibility(GONE);
        lPlay.setVisibility(VISIBLE);
    }

    public void showSeriesLayout() {
        seriestLayout.setVisibility(VISIBLE);
    }

    public void showDescriptionLayout() {
        descriptionLayout.setVisibility(VISIBLE);
        lPlay.setVisibility(GONE);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isPlaying && player != null) {
            //Log.e("PLAY:::","PAUSE");
            player.setPlayWhenReady(false);
        }
        subscriptionDialog.dismissDialog();

    }

    @Override
    protected void onStop() {
        super.onStop();
        //castManager.removeProgressWatcher(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        //updateContinueWatchingData();
        resetCastPlayer();
        releasePlayer();
        subscriptionDialog.dismissDialog();
    }


    @Override
    public void onBackPressed() {
        if (activeMovie) {
            setPlayerNormalScreen();
            if (player != null) {
                player.setPlayWhenReady(false);
                player.stop();
            }
            showDescriptionLayout();
            activeMovie = false;
        } else {
            releasePlayer();
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        //check vpn connection
        helperUtils = new HelperUtils(DetailsActivity.this);
        vpnStatus = helperUtils.isVpnConnectionAvailable();
        if (vpnStatus) {
            helperUtils.showWarningDialog(DetailsActivity.this, getString(R.string.vpn_detected), getString(R.string.close_vpn));
            player.setPlayWhenReady(false);
        }
    }

    public void releasePlayer() {
        if (player != null) {
            player.setPlayWhenReady(false);
            player.stop();
            player.release();
            player = null;
            simpleExoPlayerView.setPlayer(null);
            //simpleExoPlayerView = null;

        }
    }

    public void setMediaUrlForTvSeries(String url, String season, String episod) {
        mediaUrl = url;
        this.season = season;
        this.episod = episod;
    }

    public boolean getCastSession() {
        return castSession;
    }

    public void resetCastPlayer() {
        if (castPlayer != null) {
            castPlayer.setPlayWhenReady(false);
            castPlayer.release();
        }
    }

    public void showQueuePopup(final Context context, View view, final MediaInfo mediaInfo) {
        CastSession castSession =
                CastContext.getSharedInstance(context).getSessionManager().getCurrentCastSession();
        if (castSession == null || !castSession.isConnected()) {
            Log.w(TAG, "showQueuePopup(): not connected to a cast device");
            return;
        }
        final RemoteMediaClient remoteMediaClient = castSession.getRemoteMediaClient();
        if (remoteMediaClient == null) {
            Log.w(TAG, "showQueuePopup(): null RemoteMediaClient");
            return;
        }

        MediaQueueItem queueItem = new MediaQueueItem.Builder(mediaInfo).setAutoplay(
                true).setPreloadTime(PRELOAD_TIME_S).build();
        MediaQueueItem[] newItemArray = new MediaQueueItem[]{queueItem};
        remoteMediaClient.queueLoad(newItemArray, 0,
                MediaStatus.REPEAT_MODE_REPEAT_OFF, null);
    }

    public void playNextCast(MediaInfo mediaInfo) {
        if (castPlayer == null) return;
        //simpleExoPlayerView.setPlayer(castPlayer);
        simpleExoPlayerView.setUseController(false);
        castControlView.setVisibility(VISIBLE);
        castControlView.setPlayer(castPlayer);
        //simpleExoPlayerView.setDefaultArtwork();
        castControlView.addVisibilityListener(new PlayerControlView.VisibilityListener() {
            @Override
            public void onVisibilityChange(int visibility) {
                if (visibility == GONE) {
                    castControlView.setVisibility(VISIBLE);
                    chromeCastTv.setVisibility(VISIBLE);
                }
            }
        });
        CastSession castSession =
                CastContext.getSharedInstance(this).getSessionManager().getCurrentCastSession();

        if (castSession == null || !castSession.isConnected()) {
            Log.w(TAG, "showQueuePopup(): not connected to a cast device");
            return;
        }

        final RemoteMediaClient remoteMediaClient = castSession.getRemoteMediaClient();

        if (remoteMediaClient == null) {
            Log.w(TAG, "showQueuePopup(): null RemoteMediaClient");
            return;
        }
        MediaQueueItem queueItem = new MediaQueueItem.Builder(mediaInfo).setAutoplay(
                true).setPreloadTime(PRELOAD_TIME_S).build();
        MediaQueueItem[] newItemArray = new MediaQueueItem[]{queueItem};

        remoteMediaClient.queueLoad(newItemArray, 0,
                MediaStatus.REPEAT_MODE_REPEAT_OFF, null);
        castPlayer.setPlayWhenReady(true);

    }

    public MediaInfo getMediaInfo() {
        MediaMetadata movieMetadata = new MediaMetadata(MediaMetadata.MEDIA_TYPE_MOVIE);
        movieMetadata.putString(MediaMetadata.KEY_TITLE, title);
        //movieMetadata.putString(MediaMetadata.KEY_ALBUM_ARTIST, "Test Artist");
        movieMetadata.addImage(new WebImage(Uri.parse(castImageUrl)));
        MediaInfo mediaInfo = new MediaInfo.Builder(mediaUrl)
                .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
                .setContentType(MimeTypes.VIDEO_UNKNOWN)
                .setMetadata(movieMetadata).build();

        return mediaInfo;

    }


    private boolean checkPermission() {
        int result = ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if (result == PackageManager.PERMISSION_GRANTED) {
            return true;
        } else {
            return false;
        }
    }

    private void requestPermission() {
        if (shouldShowRequestPermissionRationale(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            Toast.makeText(this, "Write External Storage permission allows us to do store images. Please allow this permission in App Settings.", Toast.LENGTH_LONG).show();
        } else {
            requestPermissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
    }

    public void hideExoControlForTv() {
        exoRewind.setVisibility(GONE);
        exoForward.setVisibility(GONE);
        liveTv.setVisibility(VISIBLE);
        seekbarLayout.setVisibility(GONE);
    }

    public void showExoControlForTv() {
        exoRewind.setVisibility(VISIBLE);
        exoForward.setVisibility(VISIBLE);
        liveTv.setVisibility(GONE);
        seekbarLayout.setVisibility(VISIBLE);
        watchLiveTv.setVisibility(VISIBLE);
        liveTv.setVisibility(GONE);
        watchStatusTv.setText(getResources().getString(R.string.watching_catch_up_tv));
    }

    private void getScreenSize() {
        display = getWindowManager().getDefaultDisplay();
        size = new Point();
        display.getSize(size);
        sWidth = size.x;
        sHeight = size.y;
        //Toast.makeText(this, "fjiaf", Toast.LENGTH_SHORT).show();
    }

    public class RelativeLayoutTouchListener implements View.OnTouchListener {
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:

                    //touch is start
                    downX = event.getX();
                    downY = event.getY();
                    if (event.getX() < (sWidth / 2)) {

                        //here check touch is screen left or right side
                        intLeft = true;
                        intRight = false;

                    } else if (event.getX() > (sWidth / 2)) {

                        //here check touch is screen left or right side
                        intLeft = false;
                        intRight = true;
                    }
                    break;

                case MotionEvent.ACTION_UP:

                case MotionEvent.ACTION_MOVE:

                    //finger move to screen
                    float x2 = event.getX();
                    float y2 = event.getY();

                    diffX = (long) (Math.ceil(event.getX() - downX));
                    diffY = (long) (Math.ceil(event.getY() - downY));

                    if (Math.abs(diffY) > Math.abs(diffX)) {
                        if (intLeft) {
                            //if left its for brightness

                            if (downY < y2) {
                                //down swipe brightness decrease
                            } else if (downY > y2) {
                                //up  swipe brightness increase
                            }

                        } else if (intRight) {

                            //if right its for audio
                            if (downY < y2) {
                                //down swipe volume decrease
                                mAudioManager.adjustVolume(AudioManager.ADJUST_LOWER, AudioManager.FLAG_PLAY_SOUND);

                            } else if (downY > y2) {
                                //up  swipe volume increase
                                mAudioManager.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_PLAY_SOUND);
                            }
                        }
                    }
            }
            return true;
        }


    }

    @Override
    public void onSaveInstanceState(Bundle outState, PersistableBundle outPersistentState) {
        super.onSaveInstanceState(outState, outPersistentState);

    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
    }

    @SuppressLint("NewApi")
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }
}

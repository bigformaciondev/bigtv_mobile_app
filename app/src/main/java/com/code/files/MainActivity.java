package com.code.files;

import android.Manifest;
import android.app.Dialog;
import android.app.UiModeManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.core.view.MenuItemCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.code.files.adapters.NavigationAdapter;
import com.code.files.database.DatabaseHelper;
import com.code.files.database.config.ConfigViewModel;
import com.code.files.models.HomeContent;
import com.code.files.models.NavigationModel;
import com.code.files.nav_fragments.MainHomeFragment;
import com.code.files.network.RetrofitClient;
import com.code.files.network.apis.LogoutApi;
import com.code.files.network.model.User;
import com.code.files.network.model.config.Configuration;
import com.google.ads.consent.ConsentForm;
import com.google.ads.consent.ConsentFormListener;
import com.google.ads.consent.ConsentInfoUpdateListener;
import com.google.ads.consent.ConsentInformation;
import com.google.ads.consent.ConsentStatus;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.AdapterStatus;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.onesignal.OneSignal;
import com.bigtvbox.mobile.R;
import com.code.files.utils.Constants;
import com.code.files.utils.HelperUtils;
import com.code.files.utils.PreferenceUtils;
import com.code.files.utils.RtlUtils;
import com.code.files.utils.SpacingItemDecoration;
import com.code.files.utils.Tools;

import java.io.File;
import java.io.Serializable;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Retrofit;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, Serializable {
    private static final String TAG = MainActivity.class.getSimpleName();
    private DrawerLayout mDrawerLayout;
    private Toolbar toolbar;
    private LinearLayout navHeaderLayout;

    private RecyclerView recyclerView;
    private NavigationAdapter mAdapter;
    private List<NavigationModel> list = new ArrayList<>();
    private NavigationView navigationView;
    private String[] navItemImage;

    private String[] navItemName2;
    private String[] navItemImage2;
    private boolean status = false;

    private FirebaseAnalytics mFirebaseAnalytics;
    public boolean isDark;
    private String navMenuStyle;

    private Switch themeSwitch;
    private String searchType;
    private LinearLayout drawerFooter;
    private LinearLayout drawerFooterAjustes;
    private LinearLayout drawerFooterSalir;
    private View drawerLegalLink;

    private final ActivityResultLauncher<String[]> requestPermissionsLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean writeGranted = result.getOrDefault(Manifest.permission.WRITE_EXTERNAL_STORAGE, false);
                if (writeGranted != null && writeGranted) {
                    Log.e("value", "Permission Granted, Now you can use local drive .");
                    createDownloadDir();
                } else {
                    Log.e("value", "Permission Denied, You cannot use local drive .");
                }
            });
    private boolean[] selectedtype = new boolean[3]; // 0 for movie, 1 for series, 2 for live tv....
    private DatabaseHelper db;
    private boolean vpnStatus;
    private HelperUtils helperUtils;
    ConsentForm form;
    private ConfigViewModel configViewModel;
    private Configuration configuration;


    private boolean isNotTV() {
        UiModeManager uiModeManager = (UiModeManager) getSystemService(UI_MODE_SERVICE);
        return uiModeManager.getCurrentModeType() != android.content.res.Configuration.UI_MODE_TYPE_TELEVISION;
    }

    private boolean isCastApiAvailable() {
        return isNotTV() && GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS;

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        RtlUtils.setScreenDirection(this);
        db = DatabaseHelper.getInstance(MainActivity.this);
        SharedPreferences sharedPreferences = getSharedPreferences("push", MODE_PRIVATE);
        isDark = sharedPreferences.getBoolean("dark", false);
        if (isDark) {
            setTheme(R.style.AppThemeDark);
        } else {
            setTheme(R.style.AppThemeLight);
        }
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        //onesignal permission
        OneSignal.promptForPushNotifications();

        MobileAds.initialize(this, initializationStatus -> {
            Map<String, AdapterStatus> statusMap = initializationStatus.getAdapterStatusMap();
            for (String adapterClass : statusMap.keySet()) {
                AdapterStatus status = statusMap.get(adapterClass);
                Log.d("MyApp", String.format(
                        "Adapter name: %s, Description: %s, Latency: %d",
                        adapterClass, status.getDescription(), status.getLatency()));
            }
        });
        //check vpn connection
        helperUtils = new HelperUtils(MainActivity.this);
        vpnStatus = helperUtils.isVpnConnectionAvailable();
        if (vpnStatus) {
            helperUtils.showWarningDialog(MainActivity.this, getString(R.string.vpn_detected), getString(R.string.close_vpn));
            return;
        }
        // To resolve cast button visibility problem. Check Cast State when app is open.
        if (isCastApiAvailable()) {
            try {
                CastContext castContext = CastContext.getSharedInstance(this);
                castContext.getCastState();
            } catch (Exception e) {
                Log.e(TAG, "onCreate: cast is not available: " + e.getLocalizedMessage());
            }
        }


        configViewModel = new ViewModelProvider(MainActivity.this).get(ConfigViewModel.class);
        configuration = configViewModel.getConfigData();
        if (configuration != null && configuration.getAppConfig() != null) {
            navMenuStyle = configuration.getAppConfig().getMenu();
        }
        configViewModel.getConfigLiveData().observe(this, cfg -> {
            configuration = cfg;
            if (cfg != null && cfg.getAppConfig() != null) {
                navMenuStyle = cfg.getAppConfig().getMenu();
            }
        });

        //---analytics-----------
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        Bundle bundle = new Bundle();
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, "id");
        bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, "main_activity");
        bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "activity");
        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);

        if (sharedPreferences.getBoolean("firstTime", true)) {
            showTermServicesDialog();
        }

        //init gdpr dont load ads modal first time on app
//        initGDPR();


        //update subscription
        if (PreferenceUtils.isLoggedIn(MainActivity.this)) {
            PreferenceUtils.updateSubscriptionStatus(MainActivity.this);
        }

        // checking storage permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkStoragePermission()) {
                createDownloadDir();
            } else {
                requestPermission();
            }
        } else {
            createDownloadDir();
        }

        //----init---------------------------
        navigationView = findViewById(R.id.nav_view);
        mDrawerLayout = findViewById(R.id.drawer_layout);
        navHeaderLayout = findViewById(R.id.nav_head_layout);
        themeSwitch = findViewById(R.id.theme_switch);
        themeSwitch.setChecked(isDark);


        //----navDrawer------------------------
        //toolbar = findViewById(R.id.toolbar);
        drawerFooter = findViewById(R.id.drawer_footer);
        drawerFooterAjustes = findViewById(R.id.drawer_footer_ajustes);
        drawerFooterSalir = findViewById(R.id.drawer_footer_salir);
        drawerLegalLink = findViewById(R.id.drawer_legal_link);

        View darkModeCard = findViewById(R.id.drawer_dark_mode_card);
        TextView darkModeTitle = findViewById(R.id.dark_mode_title);
        TextView darkModeSubtitle = findViewById(R.id.dark_mode_subtitle);
        ImageView darkModeIcon = findViewById(R.id.dark_mode_icon);
        if (!isDark) {
            int navBarColor = ContextCompat.getColor(this, R.color.white);
            navHeaderLayout.setBackgroundColor(navBarColor);
            navigationView.setBackgroundColor(navBarColor);
            if (drawerFooter != null) drawerFooter.setBackgroundColor(navBarColor);
            if (darkModeCard != null) darkModeCard.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_drawer_dark_mode_card));
            TextView headerSubtitle = findViewById(R.id.drawer_header_subtitle);
            if (headerSubtitle != null) headerSubtitle.setTextColor(ContextCompat.getColor(this, R.color.default_text));
            if (darkModeTitle != null) darkModeTitle.setTextColor(ContextCompat.getColor(this, R.color.black));
            if (darkModeSubtitle != null) darkModeSubtitle.setTextColor(ContextCompat.getColor(this, R.color.default_text));
            if (darkModeIcon != null) darkModeIcon.setColorFilter(ContextCompat.getColor(this, R.color.grey_60));
        } else {
            View drawerDividerBelowHeader = findViewById(R.id.drawer_divider_below_header);
            View drawerDividerAboveFooter = findViewById(R.id.drawer_divider_above_footer);
            int drawerDividerCardTone = ContextCompat.getColor(this, R.color.drawer_dark_mode_card_bg_dark);
            if (drawerDividerBelowHeader != null) {
                drawerDividerBelowHeader.setBackgroundColor(drawerDividerCardTone);
            }
            if (drawerDividerAboveFooter != null) {
                drawerDividerAboveFooter.setBackgroundColor(drawerDividerCardTone);
            }
            // Mismo color que la barra de navegación inferior
            int navBarColor = ContextCompat.getColor(this, R.color.black_window_light);
            navHeaderLayout.setBackgroundColor(navBarColor);
            navigationView.setBackgroundColor(navBarColor);
            if (drawerFooter != null) drawerFooter.setBackgroundColor(navBarColor);
            if (darkModeCard != null) darkModeCard.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_drawer_dark_mode_card_dark));
            TextView headerSubtitle = findViewById(R.id.drawer_header_subtitle);
            if (headerSubtitle != null) headerSubtitle.setTextColor(ContextCompat.getColor(this, R.color.menu_design_section_text));
            if (darkModeTitle != null) darkModeTitle.setTextColor(ContextCompat.getColor(this, R.color.white));
            if (darkModeSubtitle != null) darkModeSubtitle.setTextColor(ContextCompat.getColor(this, R.color.menu_design_section_text));
            // Icono luna visible en dark mode (el contenedor es blanco, el icono debe ser oscuro)
            if (darkModeIcon != null) darkModeIcon.setColorFilter(ContextCompat.getColor(this, R.color.grey_60));
        }

        navigationView.setNavigationItemSelectedListener(this);

        //----fetch array------------
        String[] navItemName = getResources().getStringArray(R.array.nav_item_name);
        navItemImage = getResources().getStringArray(R.array.nav_item_image);

        navItemImage2 = getResources().getStringArray(R.array.nav_item_image_2);
        navItemName2 = getResources().getStringArray(R.array.nav_item_name_2);

        //----navigation view items---------------------
        // Menu Design: siempre orientación vertical (list), nunca grid
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        status = PreferenceUtils.isLoggedIn(this);
        list.clear();
        if (false) { // grid deshabilitado: diseño exige orientación vertical
            if (status) {
                PreferenceUtils.updateSubscriptionStatus(MainActivity.this);
                for (int i = 0; i < navItemName.length; i++) {
                    list.add(NavigationModel.item(navItemImage[i], navItemName[i], i, "Salir".equals(navItemName[i])));
                }
            } else {
                for (int i = 0; i < navItemName2.length; i++) {
                    list.add(NavigationModel.item(navItemImage2[i], navItemName2[i], i, false));
                }
            }
        } else {
            // Estilo list: secciones EXPLORAR / MI CUENTA (Menu Design). Ajustes y Salir/Login en footer.
            String explorar = getString(R.string.drawer_section_explorar);
            String miCuenta = getString(R.string.drawer_section_mi_cuenta);
            if (status) {
                PreferenceUtils.updateSubscriptionStatus(MainActivity.this);
                list.add(NavigationModel.section(explorar));
                list.add(NavigationModel.item(navItemImage[0], navItemName[0], 0, false));
                list.add(NavigationModel.item(navItemImage[1], navItemName[1], 1, false));
                list.add(NavigationModel.item(navItemImage[2], navItemName[2], 2, false));
                list.add(NavigationModel.item(navItemImage[3], navItemName[3], 3, false));
                list.add(NavigationModel.section(miCuenta));
                list.add(NavigationModel.item(navItemImage[4], navItemName[4], 4, false));
                list.add(NavigationModel.item(navItemImage[5], navItemName[5], 5, false));
                list.add(NavigationModel.item(navItemImage[6], navItemName[6], 6, false));
                // Ajustes y Salir: footer (no ítems 7–8 del array en lista)
            } else {
                // Sin sesión: solo EXPLORAR (4 items). Login y Ajustes en footer (como el diseño).
                list.add(NavigationModel.section(explorar));
                list.add(NavigationModel.item(navItemImage2[0], navItemName2[0], 0, false));
                list.add(NavigationModel.item(navItemImage2[1], navItemName2[1], 1, false));
                list.add(NavigationModel.item(navItemImage2[2], navItemName2[2], 2, false));
                list.add(NavigationModel.item(navItemImage2[3], navItemName2[3], 3, false));
                // Sin sección Mi Cuenta ni Login en lista; Login solo en footer
            }
        }

        //set data and list adapter (siempre estilo list para Menu Design vertical)
        mAdapter = new NavigationAdapter(this, list, "list", isDark);
        recyclerView.setAdapter(mAdapter);

        mAdapter.setOnItemClickListener(new NavigationAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, NavigationModel obj, int position, int logicalIndex, NavigationAdapter.OriginalViewHolder holder) {

                //----------------------action for click items nav (por índice lógico) ---------------------
                // Items 0-3 y 5 (Favoritos): misma ruta que la barra inferior (MainHomeFragment + tab)
                if (logicalIndex == 0) {
                    navigateToMainHomeTab(0);
                } else if (logicalIndex == 1) {
                    navigateToMainHomeTab(1);
                } else if (logicalIndex == 2) {
                    navigateToMainHomeTab(2);
                } else if (logicalIndex == 3) {
                    navigateToMainHomeTab(3);
                } else if (logicalIndex == 5 && status) {
                    // Favoritos (solo si hay sesión)
                    navigateToMainHomeTab(4);
                } else {
                    if (status) {
                        if (logicalIndex == 4) {
                            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                        } else if (logicalIndex == 6) {
                            startActivity(new Intent(MainActivity.this, DownloadActivity.class));
                        }
                    } else {
                        if (logicalIndex == 4) {
                            startActivity(new Intent(MainActivity.this, LoginActivity.class));
                        } else if (logicalIndex == 5) {
                            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                        }
                    }
                }

                //----estado seleccionado (Menu Design: píldora azul en list vertical)-----------------
                if (holder != null && !obj.isSalir() && !"Login".equals(obj.getTitle())) {
                    mAdapter.setSelectedLogicalIndexAndNotify(logicalIndex);
                }

                mDrawerLayout.closeDrawers();
            }
        });

        //----external method call--------------
        int openTab = getIntent().getIntExtra("open_tab", -1);
        if (openTab >= 0 && openTab <= 4) {
            loadFragment(MainHomeFragment.newInstance(openTab));
        } else {
            loadFragment(new MainHomeFragment());
        }

        themeSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    SharedPreferences.Editor editor = getSharedPreferences("push", MODE_PRIVATE).edit();
                    editor.putBoolean("dark", true);
                    editor.apply();

                } else {
                    SharedPreferences.Editor editor = getSharedPreferences("push", MODE_PRIVATE).edit();
                    editor.putBoolean("dark", false);
                    editor.apply();
                }

                mDrawerLayout.closeDrawers();
                startActivity(new Intent(MainActivity.this, MainActivity.class));
                finish();
            }
        });

        // Footer: Ajustes, Salir/Login, Legal (Menu Design)
        if (drawerFooterAjustes != null) {
            drawerFooterAjustes.setOnClickListener(v -> {
                mDrawerLayout.closeDrawers();
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            });
        }
        if (drawerFooterSalir != null) {
            TextView salirText = drawerFooterSalir.findViewById(R.id.drawer_footer_salir_text);
            if (status) {
                if (salirText != null) salirText.setText(R.string.drawer_logout);
                drawerFooterSalir.setOnClickListener(v -> {
                    mDrawerLayout.closeDrawers();
                    new MaterialAlertDialogBuilder(MainActivity.this)
                            .setMessage("¿Estas seguro de salir?")
                            .setPositiveButton("Si", (dialog, which) -> {
                                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                                if (user != null) FirebaseAuth.getInstance().signOut();
                                SharedPreferences.Editor editor = getSharedPreferences(Constants.USER_LOGIN_STATUS, MODE_PRIVATE).edit();
                                editor.putBoolean(Constants.USER_LOGIN_STATUS, false);
                                editor.apply();
                                DatabaseHelper databaseHelper = DatabaseHelper.getInstance(MainActivity.this);
                                User userdbh = databaseHelper.getUserData();
                                if (userdbh != null) {
                                    Retrofit retrofit = RetrofitClient.getRetrofitInstance();
                                    LogoutApi api = retrofit.create(LogoutApi.class);
                                    api.postLogoutStatus(AppConfig.API_KEY, userdbh.getUserId(), "");
                                }
                                databaseHelper.deleteUserData();
                                PreferenceUtils.clearSubscriptionSavedData(MainActivity.this);
                                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                                finish();
                            })
                            .setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel())
                            .create().show();
                });
            } else {
                if (salirText != null) {
                    salirText.setText(R.string.login);
                    salirText.setTextColor(ContextCompat.getColor(this, R.color.default_text));
                }
                ImageView salirIcon = drawerFooterSalir.findViewById(R.id.drawer_footer_salir_icon);
                if (salirIcon != null) salirIcon.setColorFilter(ContextCompat.getColor(this, R.color.default_text));
                drawerFooterSalir.setOnClickListener(v -> {
                    mDrawerLayout.closeDrawers();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                });
            }
        }
        if (drawerLegalLink != null) {
            drawerLegalLink.setOnClickListener(v -> {
                mDrawerLayout.closeDrawers();
                showTermServicesDialog();
            });
        }
    }

    private void initGDPR() {
        if (android.os.Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT) {
            return;
        }
        ConsentInformation consentInformation = ConsentInformation.getInstance(MainActivity.this);
        String[] publisherIds = {getResources().getString(R.string.admob_publisher_id)};
        consentInformation.requestConsentInfoUpdate(publisherIds, new ConsentInfoUpdateListener() {
            @Override
            public void onConsentInfoUpdated(ConsentStatus consentStatus) {
                Log.d(TAG, "onConsentInfoUpdated");
                switch (consentStatus) {
                    case PERSONALIZED:
                        Log.d(TAG, "onConsentInfoUpdated: PERSONALIZED");
                        ConsentInformation.getInstance(MainActivity.this).setConsentStatus(ConsentStatus.PERSONALIZED);
                        break;
                    case NON_PERSONALIZED:
                        Log.d(TAG, "NON_PERSONALIZED");
                        ConsentInformation.getInstance(MainActivity.this).setConsentStatus(ConsentStatus.NON_PERSONALIZED);
                        break;
                    case UNKNOWN:
                        Log.d(TAG, "UNKNOWN");
                        if
                        (ConsentInformation.getInstance(MainActivity.this).isRequestLocationInEeaOrUnknown()) {
                            URL privacyUrl = null;
                            try {
                                // TODO: Replace with your app's privacy policy URL.
                                privacyUrl = new URL(AppConfig.TERMS_URL);

                            } catch (MalformedURLException e) {
                                e.printStackTrace();
                                // Handle error.
                                Log.d(TAG, "onConsentInfoUpdated: " + e.getLocalizedMessage());
                            }
                            form = new ConsentForm.Builder(MainActivity.this,
                                    privacyUrl)
                                    .withListener(new ConsentFormListener() {
                                        @Override
                                        public void onConsentFormLoaded() {
                                            Log.d(TAG, "onConsentFormLoaded");
                                            showForm();
                                        }

                                        @Override
                                        public void onConsentFormOpened() {
                                            Log.d(TAG, "onConsentFormOpened");
                                        }

                                        @Override
                                        public void onConsentFormClosed(ConsentStatus consentStatus, Boolean userPrefersAdFree) {
                                            Log.d(TAG, "onConsentFormClosed");
                                        }

                                        @Override
                                        public void onConsentFormError(String errorDescription) {
                                            Log.d(TAG, "onConsentFormError");
                                            Log.d(TAG, errorDescription);
                                        }
                                    })
                                    .withPersonalizedAdsOption()
                                    .withNonPersonalizedAdsOption()
                                    .build();
                            form.load();
                        } else {
                            Log.d(TAG, "PERSONALIZED else");
                            ConsentInformation.getInstance(MainActivity.this).setConsentStatus(ConsentStatus.PERSONALIZED);
                        }
                        break;
                    default:
                        break;
                }
            }

            @Override
            public void onFailedToUpdateConsentInfo(String reason) {
                Log.d(TAG, "onFailedToUpdateConsentInfo: " + reason);
            }
        });
    }

    private void showForm() {
        if (form != null) {
            Log.d(TAG, "show ok");
            form.show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_action, menu);
        return true;
    }


    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    /**
     * Navega a MainHomeFragment con la pestaña indicada. Si ya está visible, solo cambia de tab
     * (preserva estado y caché). Si no, carga MainHomeFragment con esa pestaña.
     * Índices: 0=Inicio, 1=Hilo Musical, 2=En Directo, 3=A la Carta, 4=Favorito
     */
    private void navigateToMainHomeTab(int tabIndex) {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (current instanceof MainHomeFragment) {
            ((MainHomeFragment) current).switchToTab(tabIndex);
        } else {
            loadFragment(MainHomeFragment.newInstance(tabIndex));
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int openTab = intent.getIntExtra("open_tab", -1);
        if (openTab >= 0 && openTab <= 4) {
            navigateToMainHomeTab(openTab);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {

            case R.id.action_search:

                final SearchView searchView = (SearchView) MenuItemCompat.getActionView(item);
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String s) {

                        Intent intent = new Intent(MainActivity.this, SearchResultActivity.class);
                        intent.putExtra("q", s);
                        startActivity(intent);

                        return false;
                    }

                    @Override
                    public boolean onQueryTextChange(String s) {
                        return false;
                    }
                });

                return true;

        }
        return super.onOptionsItemSelected(item);
    }

    public void openDrawer() {
        mDrawerLayout.openDrawer(GravityCompat.START);
    }

    @Override
    public void onBackPressed() {

        if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
            mDrawerLayout.closeDrawers();
        } else {
            new AlertDialog.Builder(MainActivity.this).setMessage("¿Quieres salir?")
                    .setPositiveButton("Si", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                            dialog.dismiss();
                            finish();
                            System.exit(0);
                        }
                    })
                    .setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.cancel();
                        }
                    }).create().show();

        }
    }

    //----nav menu item click---------------
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        // set item as selected to persist highlight
        menuItem.setChecked(true);
        mDrawerLayout.closeDrawers();
        return true;
    }

    private void showTermServicesDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_term_of_services);
        dialog.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.MATCH_PARENT;

        WebView webView = dialog.findViewById(R.id.webView);
        Button declineBt = dialog.findViewById(R.id.bt_decline);
        Button acceptBt = dialog.findViewById(R.id.bt_accept);
        //populate webView with data
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return false;
            }
        });
        webView.loadUrl(AppConfig.TERMS_URL);

        if (isDark) {
            declineBt.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_rounded_grey_outline));
            acceptBt.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_rounded_dark));
        }

        ((ImageButton) dialog.findViewById(R.id.bt_close)).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                finish();
            }
        });

        acceptBt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = getSharedPreferences("push", MODE_PRIVATE).edit();
                editor.putBoolean("firstTime", false);
                editor.apply();
                dialog.dismiss();
            }
        });

        declineBt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                finish();
            }
        });

        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }


    // ------------------ checking storage permission ------------
    private boolean checkStoragePermission() {
        int result = ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if (result == PackageManager.PERMISSION_GRANTED) {
            return true;
        } else {
            return false;
        }
    }

    private void requestPermission() {
        String[] permissions = new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE};

        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            Toast.makeText(this, "Write External Storage permission allows us to do store images. Please allow this permission in App Settings.", Toast.LENGTH_LONG).show();
        } else {
            requestPermissionsLauncher.launch(permissions);
        }
    }

    // creating download folder
    public void createDownloadDir() {
        File file = new File(Constants.getDownloadDir(MainActivity.this), getResources().getString(R.string.app_name));
        if (!file.exists()) {
            file.mkdirs();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        //check vpn connection
        helperUtils = new HelperUtils(MainActivity.this);
        vpnStatus = helperUtils.isVpnConnectionAvailable();
        if (vpnStatus) {
            helperUtils.showWarningDialog(MainActivity.this, getString(R.string.vpn_detected), getString(R.string.close_vpn));
        }
    }
}

package com.code.files;

import androidx.core.content.ContextCompat;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.code.files.database.DatabaseHelper;
import com.code.files.database.config.ConfigViewModel;
import com.code.files.network.RetrofitClient;
import com.code.files.network.apis.PaymentApi;
import com.code.files.network.apis.SubscriptionApi;
import com.code.files.network.model.ActiveStatus;
import com.code.files.network.model.Package;
import com.code.files.network.model.config.PaymentConfig;
import com.code.files.utils.ApiResources;
import com.google.android.material.textfield.TextInputEditText;
import com.bigtvbox.mobile.R;
import com.code.files.utils.PreferenceUtils;
import com.code.files.utils.ToastMsg;
import com.stripe.android.ApiResultCallback;
import com.stripe.android.Stripe;
import com.stripe.android.model.Card;
import com.stripe.android.model.Token;
import com.stripe.android.view.CardInputWidget;
import com.stripe.exception.APIConnectionException;
import com.stripe.exception.APIException;
import com.stripe.exception.AuthenticationException;
import com.stripe.exception.CardException;
import com.stripe.exception.InvalidRequestException;
import com.stripe.model.Charge;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class StripePaymentActivity extends AppCompatActivity {
    private static final String TAG = StripePaymentActivity.class.getSimpleName();

    private Package aPackage;
    private Toolbar mToolbar;
    private TextInputEditText mCardNoEt, mValidDateEt, mCvvNoEt, mCardNameEt;
    private Button mSubmitBt;
    private ProgressBar progressBar;
    private CardInputWidget cardInputWidget;

    private Calendar myCalendar = Calendar.getInstance();
    private int month, year;
    private String userId;
    private String secretKey, publisherKey;
    private boolean isDark;
    private DatabaseHelper databaseHelper;
    private boolean isConfigReady = false;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences = getSharedPreferences("push", MODE_PRIVATE);
        isDark = sharedPreferences.getBoolean("dark", false);

        if (isDark) {
            setTheme(R.style.AppThemeDark);
        } else {
            setTheme(R.style.AppThemeLight);
        }

        setContentView(R.layout.activity_stripe_payment);
        databaseHelper = DatabaseHelper.getInstance(StripePaymentActivity.this);
        aPackage = (Package) getIntent().getSerializableExtra("package");

        intiView();

        userId = PreferenceUtils.getUserId(StripePaymentActivity.this);

        ConfigViewModel configViewModel = new ViewModelProvider(StripePaymentActivity.this).get(ConfigViewModel.class);
        configViewModel.getConfigLiveData().observe(this, cfg -> {
            PaymentConfig paymentConfig = cfg != null ? cfg.getPaymentConfig() : null;
            if (paymentConfig == null) return;
            secretKey = paymentConfig.getStripeSecretKey();
            publisherKey = paymentConfig.getStripePublishableKey();
            isConfigReady = secretKey != null && !secretKey.trim().isEmpty()
                    && publisherKey != null && !publisherKey.trim().isEmpty();
        });

        if (isDark) {
            mToolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.black_window_light));
            mSubmitBt.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_rounded_dark));
            cardInputWidget.setBackground(ContextCompat.getDrawable(this, R.drawable.rounded_black_transparent));
        }

        setSupportActionBar(mToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Payment For \""+ aPackage.getName()+"\"");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        final DatePickerDialog.OnDateSetListener date = new
                DatePickerDialog.OnDateSetListener() {

                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear,
                                          int dayOfMonth) {
                        // TODO Auto-generated method stub
                        myCalendar.set(Calendar.YEAR, year);
                        myCalendar.set(Calendar.MONTH, monthOfYear);
                        myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        updateLabel();
                    }

                };

        mValidDateEt.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    new DatePickerDialog(StripePaymentActivity.this, date, myCalendar
                            .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                            myCalendar.get(Calendar.DAY_OF_MONTH)).show();
                }
                return true;
            }
        });

    }

    private void updateLabel() {

        year = myCalendar.get(Calendar.YEAR);
        month = myCalendar.get(Calendar.MONTH);

        String myFormat = "MM/yy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        mValidDateEt.setText(sdf.format(myCalendar.getTime()));
    }

    @Override
    protected void onStart() {
        super.onStart();

        mSubmitBt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isConfigReady) {
                    new ToastMsg(StripePaymentActivity.this).toastIconError(getString(R.string.something_went_wrong));
                    return;
                }
                CardInputWidget mCardInputWidget = findViewById(R.id.card_iw);
                Card card = mCardInputWidget.getCard();
                if (card != null) {
                    if (!card.validateCard()) {
                        new ToastMsg(StripePaymentActivity.this).toastIconError(getResources().getString(R.string.invalid_card));
                        return;
                    }
                } else {
                    new ToastMsg(StripePaymentActivity.this).toastIconError(getResources().getString(R.string.invalid_card));
                    return;
                }

                progressBar.setVisibility(View.VISIBLE);
                mSubmitBt.setVisibility(View.GONE);
                Stripe stripe = new Stripe(StripePaymentActivity.this, publisherKey);

                stripe.createCardToken(
                        card, new ApiResultCallback<Token>() {
                            @Override
                            public void onSuccess(@NonNull Token result) {
                                createCharge(result.getId());
                            }

                            @Override
                            public void onError(@NonNull Exception e) {
                                Toast.makeText(StripePaymentActivity.this, e.getMessage(), Toast.LENGTH_LONG)
                                        .show();
                            }
                        }
                );

            }
        });

    }

    private void createCharge(final String id) {

        com.stripe.Stripe.apiKey = secretKey;

        Double amount = (Double.valueOf(aPackage.getPrice()) * 100);
        final Map<String, Object> params = new HashMap<>();
        params.put("amount", String.valueOf(amount.intValue()));
        params.put("currency", ApiResources.CURRENCY);
        params.put("description", aPackage.getName());
        params.put("source", id);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                Charge charge = Charge.create(params);
                Log.d("charge", charge.toJson());
                handler.post(() -> saveChargeData(charge, id));
            } catch (AuthenticationException | InvalidRequestException | APIConnectionException | CardException | APIException e) {
                e.printStackTrace();
            }
        });
    }

    private void intiView() {
        mToolbar = findViewById(R.id.payment_toolbar);
        mCardNoEt = findViewById(R.id.card_no_et);
        mCardNameEt = findViewById(R.id.card_name_et);
        mValidDateEt = findViewById(R.id.valid_date_et);
        mCvvNoEt = findViewById(R.id.cvv_no_et);
        mSubmitBt = findViewById(R.id.submit_bt);
        progressBar = findViewById(R.id.progress_bar);
        cardInputWidget = findViewById(R.id.card_iw);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    public void saveChargeData(Charge charge, String token) {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        PaymentApi paymentApi = retrofit.create(PaymentApi.class);
        Call<ResponseBody> call = paymentApi.savePayment(AppConfig.API_KEY, aPackage.getPlanId(), userId, String.valueOf(charge.getAmount()),
                token, "Stripe");
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.code() == 200) {
                    updateActiveStatus();

                } else {
                    new ToastMsg(StripePaymentActivity.this).toastIconError(getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
                new ToastMsg(StripePaymentActivity.this).toastIconError(getString(R.string.something_went_wrong));
            }
        });


    }

    private void updateActiveStatus() {
        Retrofit retrofit = RetrofitClient.getRetrofitInstance();
        SubscriptionApi subscriptionApi = retrofit.create(SubscriptionApi.class);

        Call<ActiveStatus> call = subscriptionApi.getActiveStatus(AppConfig.API_KEY, PreferenceUtils.getUserId(StripePaymentActivity.this));
        call.enqueue(new Callback<ActiveStatus>() {
            @Override
            public void onResponse(Call<ActiveStatus> call, Response<ActiveStatus> response) {
                if (response.code() == 200) {
                    ActiveStatus activeStatus = response.body();
                    DatabaseHelper db = DatabaseHelper.getInstance(getApplicationContext());
                    db.deleteAllActiveStatusData();
                    db.insertActiveStatusData(activeStatus);

                    progressBar.setVisibility(View.GONE);
                    new ToastMsg(StripePaymentActivity.this).toastIconSuccess(getResources().getString(R.string.payment_success));
                    Intent intent = new Intent(StripePaymentActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }
            }

            @Override
            public void onFailure(Call<ActiveStatus> call, Throwable t) {
                t.printStackTrace();
            }
        });

    }



}

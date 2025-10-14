package com.zebra.intentreceivetest;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
import java.net.URLDecoder;

public class MainActivity extends AppCompatActivity {

    private TextView et_results;
    private ScrollView sv_results;
    private Button btn_clear;
    private CheckBox cb_close_countdown;
    private TextView txt_countdown;
    private String mResults = "";
    private static final String TAG = "MainActivity";

    private String callbackURLParam = "";

    /*
     Handler and runnable to scroll down textview
  */
    private Handler mScrollDownHandler = null;
    private Runnable mScrollDownRunnable = null;

    /*
     Handler and runnable for countdown
  */
    private Handler mCountdownHandler = null;
    private Runnable mCountdownRunnable = null;
    private int mCountdownSeconds = 0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        et_results = (TextView)findViewById(R.id.et_results);
        sv_results = (ScrollView)findViewById(R.id.sv_results);
        btn_clear = (Button)findViewById(R.id.btn_clear);
        cb_close_countdown = (CheckBox)findViewById(R.id.cb_close_countdown);
        txt_countdown = (TextView)findViewById(R.id.txt_countdown);

        // Load shared preferences and set checkbox state
        loadPreferences();

        // Load saved results
        loadResults();

        // Set up clear button click listener
        btn_clear.setOnClickListener(v -> {
            mResults = "";
            et_results.setText("");
            saveResults(); // Save the cleared state first
            addLineToResults("Results cleared.");
        });

        // Set up checkbox change listener
        cb_close_countdown.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveCountdownPreference(isChecked);
            if (isChecked) {
            } else {
                stopCountdown();
            }
        });

        mScrollDownHandler = new Handler(Looper.getMainLooper());
        mCountdownHandler = new Handler(Looper.getMainLooper());


        // Handle the intent that started this activity
        handleIntent(getIntent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if(mScrollDownHandler == null)
            mScrollDownHandler = new Handler(Looper.getMainLooper());
        if(mCountdownHandler == null)
            mCountdownHandler = new Handler(Looper.getMainLooper());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    @Override
    protected void onPause() {
        if(mScrollDownRunnable != null)
        {
            mScrollDownHandler.removeCallbacks(mScrollDownRunnable);
            mScrollDownRunnable = null;
            mScrollDownHandler = null;
        }

        // Clean up countdown handler
        if(mCountdownRunnable != null)
        {
            mCountdownHandler.removeCallbacks(mCountdownRunnable);
            mCountdownRunnable = null;
            mCountdownHandler = null;
        }

        super.onPause();
    }

    private void handleIntent(Intent intent) {
        String action = intent.getAction();
        Uri data = intent.getData();

        if (Intent.ACTION_VIEW.equals(action) && data != null) {
            addLineToResults("=== Intent Received ===");
            addLineToResults("Action: " + action);
            addLineToResults("URI: " + data.toString());

            String scheme = data.getScheme();
            addLineToResults("Scheme: " + scheme);

            if (Constants.ZEBRADATA_SCHEME.equals(scheme)) {
                // Handle zebradata scheme with bundled extras
                addLineToResults("--- Bundled Data ---");

                // Extract string extra
                String stringExtra = intent.getStringExtra(Constants.INTENT_EXTRA_STRING);
                if (stringExtra != null) {
                    addLineToResults("String Extra: " + stringExtra);
                } else {
                    addLineToResults("String Extra: null");
                }

                // Extract integer extra
                int intExtra = intent.getIntExtra(Constants.INTENT_EXTRA_INTEGER, -999);
                if (intExtra != -999) {
                    addLineToResults("Integer Extra: " + intExtra);
                } else {
                    addLineToResults("Integer Extra: not found");
                }

                // Extract boolean extra
                boolean boolExtra = intent.getBooleanExtra(Constants.INTENT_EXTRA_BOOLEAN, false);
                boolean hasBooleanExtra = intent.hasExtra(Constants.INTENT_EXTRA_BOOLEAN);
                if (hasBooleanExtra) {
                    addLineToResults("Boolean Extra: " + boolExtra);
                } else {
                    addLineToResults("Boolean Extra: not found");
                }

                addLineToResults("--------------------");
                callbackURLParam = null;
            } else {
                // Handle other schemes (existing logic for URI intents)
                String dataParam = data.getQueryParameter(Constants.QUERY_DATA);
                if (dataParam != null) {
                    addLineToResults(Constants.QUERY_DATA + " Parameter:");
                    addLineToResults(dataParam);
                } else {
                    addLineToResults("No " + Constants.QUERY_DATA + " parameter found");
                }
                callbackURLParam = data.getQueryParameter(Constants.QUERY_CALLBACK_URL);
                if(callbackURLParam != null && callbackURLParam.isEmpty() == false)
                {
                    addLineToResults(Constants.QUERY_CALLBACK_URL +  " Parameter:");
                    addLineToResults(callbackURLParam);
                }
                else
                {
                    addLineToResults("No " + Constants.QUERY_CALLBACK_URL + " parameter found");
                    callbackURLParam = null;
                }
            }

            addLineToResults("======================");

            // Start countdown if checkbox is checked when receiving an intent
            if (cb_close_countdown.isChecked()) {
                startCountdown();
            }
        }
    }

    private void handleCallbackURL()
    {
        if(callbackURLParam != null && callbackURLParam.isEmpty() == false)
        {
            // Handle intent:// scheme
            if (callbackURLParam.startsWith("intent://")) {
                try {
                    Intent intentCallback = Intent.parseUri(callbackURLParam, Intent.URI_INTENT_SCHEME);
                    startActivity(intentCallback);
                } catch (URISyntaxException e) {
                    addLineToResults("Failed to parse intent URI: " + callbackURLParam);
                    addLineToResults(e.toString());
                    Log.e("WebViewFragment", "Failed to parse intent URI: " + callbackURLParam, e);
                } catch (Exception e) {
                    addLineToResults("Failed to start intent: " + callbackURLParam);
                    addLineToResults(e.toString());
                    Log.e("WebViewFragment", "Failed to start intent: " + callbackURLParam, e);
                }
            }
            else
            {
                if(callbackURLParam.startsWith("http://") || callbackURLParam.startsWith("https://"))
                {
                    addLineToResults("Callback URL is a classic http/https uri: " + callbackURLParam);
                    Uri webpage = Uri.parse(callbackURLParam);
                    Intent viewIntent = new Intent(Intent.ACTION_VIEW, webpage);
                    startActivity(viewIntent);
                }
                else
                {
                    addLineToResults("Callback URL is not recognized: " + callbackURLParam);
                }
            }
        }
        else
        {
            addLineToResults("No callback URL specified.");
        }
    }

    private void loadPreferences() {
        SharedPreferences prefs = getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, MODE_PRIVATE);
        boolean countdownEnabled = prefs.getBoolean(Constants.SHARED_PREFERENCES_COUNTDOWN, Constants.SHARED_PREFERENCES_COUNTDOWN_DEFAULT);
        cb_close_countdown.setChecked(countdownEnabled);
    }

    private void saveCountdownPreference(boolean enabled) {
        SharedPreferences prefs = getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(Constants.SHARED_PREFERENCES_COUNTDOWN, enabled);
        editor.apply();
    }

    private void saveResults() {
        String resultsToSave = mResults;

        // Truncate if too large
        if (resultsToSave.length() > Constants.SHARED_PREFERENCES_RESULTS_MAX_LENGTH) {
            int keepFromIndex = resultsToSave.length() - (Constants.SHARED_PREFERENCES_RESULTS_MAX_LENGTH * 3 / 4);
            resultsToSave = "...[previous results truncated]\n" + resultsToSave.substring(keepFromIndex);
        }

        SharedPreferences prefs = getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(Constants.SHARED_PREFERENCES_RESULTS, resultsToSave);
        editor.apply();
    }

    private void loadResults() {
        SharedPreferences prefs = getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, MODE_PRIVATE);
        mResults = prefs.getString(Constants.SHARED_PREFERENCES_RESULTS, Constants.SHARED_PREFERENCES_RESULTS_DEFAULT);
        if (!mResults.isEmpty()) {
            updateAndScrollDownTextView();
        }
    }

    private void startCountdown() {
        // Stop any existing countdown first
        stopCountdown();

        mCountdownSeconds = Constants.COUNTDOWN_IN_SECONDS;
        addLineToResults("Countdown started: " + Constants.COUNTDOWN_IN_SECONDS + " seconds");
        if(callbackURLParam == null || callbackURLParam.isEmpty() == true)
        {
            addLineToResults("Will close app after countdown.");
        }
        else
        {
            addLineToResults("Will process url after countdown: " + callbackURLParam);
        }
        txt_countdown.setVisibility(TextView.VISIBLE);

        mCountdownRunnable = new Runnable() {
            @Override
            public void run() {
                if (mCountdownSeconds > 0) {
                    txt_countdown.setText(String.valueOf(mCountdownSeconds));
                    mCountdownSeconds--;
                    if (mCountdownHandler != null) {
                        mCountdownHandler.postDelayed(this, 1000);
                    }
                } else {
                    // Countdown finished
                    txt_countdown.setText("0");
                    mCountdownHandler.postDelayed(() -> {
                        if(callbackURLParam == null || callbackURLParam.isEmpty() == true) {
                            addLineToResults("Countdown finished. Closing app.");
                            finish();
                        }
                        else
                        {
                            addLineToResults("Handling call back URL");
                            handleCallbackURL();
                        }
                    }, 500);
                }
            }
        };

        if (mCountdownHandler != null) {
            mCountdownHandler.post(mCountdownRunnable);
        }
    }

    private void stopCountdown() {
        if (mCountdownRunnable != null && mCountdownHandler != null) {
            mCountdownHandler.removeCallbacks(mCountdownRunnable);
            mCountdownRunnable = null;

            if (mCountdownSeconds > 0) {
                addLineToResults("Countdown canceled.");
                mCountdownSeconds = 0;
            }

            txt_countdown.setVisibility(TextView.GONE);
        }
    }

    private void addLineToResults(final String lineToAdd)
    {
        mResults += lineToAdd + "\n";
        updateAndScrollDownTextView();
        saveResults();
    }

    private void updateAndScrollDownTextView() {
        if (mScrollDownRunnable == null) {
            mScrollDownRunnable = new Runnable() {
                @Override
                public void run() {
                    MainActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            et_results.setText(mResults);
                            sv_results.post(new Runnable() {
                                @Override
                                public void run() {
                                    sv_results.fullScroll(ScrollView.FOCUS_DOWN);
                                }
                            });
                        }
                    });
                }
            };
        } else {
            // A new line has been added while we were waiting to scroll down
            // reset handler to repost it....
            mScrollDownHandler.removeCallbacks(mScrollDownRunnable);
        }
        if(mScrollDownHandler != null)
            mScrollDownHandler.postDelayed(mScrollDownRunnable, 300);
    }

}
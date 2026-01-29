package com.example.crashapp;

import android.os.Bundle;
import android.widget.Button;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import backtraceio.library.BacktraceClient;
import backtraceio.library.BacktraceCredentials;
import backtraceio.library.models.BacktraceData;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "CrashApp";

    // Load native library
    static {
        System.loadLibrary("native-lib");
    }

    // Native method declaration
    public native void triggerNativeCrash();

    private BacktraceClient backtraceClient;
    private Button crashButton;
    private Button testButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");

        android.widget.LinearLayout layout = createLayout();
        setContentView(layout);

        // Initialize Backtrace
        initializeBacktrace();

        // Setup crash button
        crashButton.setOnClickListener(v -> {
            Log.d(TAG, "Crash button clicked - triggering native crash");
            triggerNativeCrash();
        });

        // Setup test report button
        testButton.setOnClickListener(v -> {
            Log.d(TAG, "Test button clicked - sending test report");
            backtraceClient.send("Manual test crash report from Android app");
            Log.d(TAG, "Test report sent to Backtrace");
        });

        Log.d(TAG, "onCreate complete");
    }

    private android.widget.LinearLayout createLayout() {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);

        // Crash button
        crashButton = new Button(this);
        crashButton.setText("Trigger Native Crash");
        crashButton.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        // Test report button
        testButton = new Button(this);
        testButton.setText("Send Test Report");
        android.widget.LinearLayout.LayoutParams testParams =
                new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                );
        testParams.topMargin = 40;  // Add spacing between buttons
        testButton.setLayoutParams(testParams);

        layout.addView(crashButton);
        layout.addView(testButton);

        return layout;
    }

    private void initializeBacktrace() {
        Log.d(TAG, "Initializing Backtrace...");

        String backtraceUrl = "https://submit.backtrace.io/saini/de1281ab4413baab8df12996b4bab1d6559001410c5057b53223eae8d66bf8c1/json";

        BacktraceCredentials credentials = new BacktraceCredentials(backtraceUrl);
        Log.d(TAG, "Credentials created");

        backtraceClient = new BacktraceClient(getApplicationContext(), credentials);
        Log.d(TAG, "BacktraceClient created");

        // Enable native crash handling
        backtraceClient.enableNativeIntegration();
        Log.d(TAG, "Native integration enabled");

        // Optional: Add custom attributes
        backtraceClient.getAttributes().put("app.version", "1.0");
        backtraceClient.getAttributes().put("environment", "development");

        Log.d(TAG, "Backtrace initialization complete");
    }
}

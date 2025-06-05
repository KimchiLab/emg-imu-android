package org.sralab.emgimu.imu_streaming;

import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.crashlytics.FirebaseCrashlytics;
import org.sralab.emgimu.streaming.R;
import no.nordicsemi.android.nrftoolbox.widget.DividerItemDecoration;

public class ImuStreamingActivity extends AppCompatActivity {
    private static final String TAG = ImuStreamingActivity.class.getSimpleName();

    private Button startStopButton;

    private ImuStreamingAdapter streamingAdapter;
    private DeviceViewModel dvm;

    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_imu_streaming);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        FirebaseCrashlytics crashlytics = FirebaseCrashlytics.getInstance();
        crashlytics.setCrashlyticsCollectionEnabled(!org.sralab.emgimu.service.BuildConfig.DEBUG);

        final RecyclerView recyclerView = findViewById(R.id.emg_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL_LIST));

        dvm = new ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication())).get(DeviceViewModel.class);
        recyclerView.setAdapter(streamingAdapter = new ImuStreamingAdapter(this, dvm));

        startStopButton = findViewById(R.id.imuStartStopButton);
        startStopButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Boolean sampling = dvm.getImuIsSampling().getValue();
                if (sampling == null)
                    return;

                if (sampling) {
                    disableSampling();
                } else {
                    enableSampling();
                }
            }
        });

        dvm.getImuIsSampling().observe(this, isSampling -> {
            if (isSampling != null) {
                startStopButton.setEnabled(true);
                startStopButton.setText(isSampling ? "STOP" : "START");
            }
        });
    }

    @Override
    public void onPause() {
        dvm.onPause();
        super.onPause();
    }

    @Override
    public void onResume() {
        dvm.onResume();
        super.onResume();
    }

    private void enableSampling() {
        try {
            dvm.enableImuSampling();
        } catch (RemoteException exception) {
            Log.e(TAG, "Error enabling IMU sampling!");
        }
    }

    private void disableSampling() {
        try {
            dvm.disableImuSampling();
        } catch (RemoteException exception) {
            Log.e(TAG, "Error disabling IMU sampling!");
        }
    }
}

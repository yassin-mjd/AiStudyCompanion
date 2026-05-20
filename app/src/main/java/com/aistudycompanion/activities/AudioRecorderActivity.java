package com.aistudycompanion.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.aistudycompanion.databinding.ActivityAudioRecorderBinding;
import java.io.IOException;

public class AudioRecorderActivity extends AppCompatActivity {
    private ActivityAudioRecorderBinding binding;
    private MediaRecorder recorder;
    private String fileName = null;
    private boolean isRecording = false;
    private Handler timerHandler = new Handler();
    private int seconds = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAudioRecorderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fileName = getExternalCacheDir().getAbsolutePath() + "/audiorecord.3gp";

        binding.btnRecord.setOnClickListener(v -> {
            if (isRecording) {
                stopRecording();
            } else {
                if (checkPermissions()) {
                    startRecording();
                } else {
                    requestPermissions();
                }
            }
        });

        binding.btnUpload.setOnClickListener(v -> {
            uploadAudio();
        });
    }

    private void startRecording() {
        recorder = new MediaRecorder();
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        recorder.setOutputFile(fileName);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

        try {
            recorder.prepare();
            recorder.start();
            isRecording = true;
            binding.tvStatus.setText("Recording...");
            binding.btnUpload.setVisibility(View.GONE);
            startTimer();
        } catch (IOException e) {
            Toast.makeText(this, "Recording failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopRecording() {
        if (recorder != null) {
            recorder.stop();
            recorder.release();
            recorder = null;
        }
        isRecording = false;
        binding.tvStatus.setText("Recording saved");
        binding.btnUpload.setVisibility(View.VISIBLE);
        stopTimer();
    }

    private void startTimer() {
        seconds = 0;
        timerHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isRecording) {
                    seconds++;
                    int mins = seconds / 60;
                    int secs = seconds % 60;
                    binding.tvTimer.setText(String.format("%02d:%02d", mins, secs));
                    timerHandler.postDelayed(this, 1000);
                }
            }
        }, 1000);
    }

    private void stopTimer() {
        timerHandler.removeCallbacksAndMessages(null);
    }

    private void uploadAudio() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnUpload.setEnabled(false);
        // TODO: Implement file upload via Retrofit
        new Handler().postDelayed(() -> {
            binding.progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Lecture uploaded and summarized!", Toast.LENGTH_LONG).show();
            finish();
        }, 2000);
    }

    private boolean checkPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 200);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 200 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startRecording();
        }
    }
}

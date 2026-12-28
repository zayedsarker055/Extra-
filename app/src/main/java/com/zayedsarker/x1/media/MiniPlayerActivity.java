package com.zayedsarker.x1.media;

import android.app.Activity;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;

import java.io.IOException;

public final class MiniPlayerActivity extends Activity {
    private MediaPlayer audioPlayer;
    private VideoView videoPlayer;
    private TextView status;
    private Uri mediaUri;
    private boolean isVideo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mediaUri = getIntent().getData();
        if (mediaUri == null) {
            mediaUri = getIntent().getParcelableExtra(IntentKeys.MEDIA_URI);
        }
        if (mediaUri == null) {
            finishWithError("Choose a media file first.");
            return;
        }
        String mimeType = getContentResolver().getType(mediaUri);
        isVideo = mimeType != null && mimeType.startsWith("video/");
        buildInterface();
        startPlayback();
    }

    private void buildInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackgroundColor(0xFF101114);

        TextView title = new TextView(this);
        title.setText("X1 mini player");
        title.setTextColor(0xFFF1F1F5);
        title.setTextSize(22);
        root.addView(title);

        status = new TextView(this);
        status.setText("Preparing media…");
        status.setTextColor(0xFFBFC2CC);
        status.setTextSize(14);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = dp(12);
        root.addView(status, statusParams);

        if (isVideo) {
            videoPlayer = new VideoView(this);
            MediaController controls = new MediaController(this);
            controls.setAnchorView(videoPlayer);
            videoPlayer.setMediaController(controls);
            root.addView(videoPlayer, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            videoPlayer.setOnPreparedListener(player -> {
                status.setText("Playing video");
                player.start();
            });
            videoPlayer.setOnErrorListener((player, what, extra) -> {
                status.setText("This video format could not be played on this device.");
                return true;
            });
        } else {
            TextView audioLabel = new TextView(this);
            audioLabel.setText("Audio playback");
            audioLabel.setTextColor(0xFFB6C7FF);
            audioLabel.setTextSize(18);
            audioLabel.setGravity(Gravity.CENTER);
            root.addView(audioLabel, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

            Button toggle = new Button(this);
            toggle.setText("Play / pause");
            toggle.setOnClickListener(view -> toggleAudio());
            root.addView(toggle, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        Button close = new Button(this);
        close.setText("Close player");
        close.setOnClickListener(view -> finish());
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        closeParams.topMargin = dp(12);
        root.addView(close, closeParams);
        setContentView(root);
    }

    private void startPlayback() {
        if (isVideo) {
            videoPlayer.setVideoURI(mediaUri);
            return;
        }
        audioPlayer = new MediaPlayer();
        audioPlayer.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
        audioPlayer.setOnPreparedListener(player -> {
            status.setText("Playing audio");
            player.start();
        });
        audioPlayer.setOnCompletionListener(player -> status.setText("Playback complete"));
        audioPlayer.setOnErrorListener((player, what, extra) -> {
            status.setText("This audio format could not be played on this device.");
            return true;
        });
        try {
            audioPlayer.setDataSource(this, mediaUri);
            audioPlayer.prepareAsync();
        } catch (IOException | SecurityException | IllegalArgumentException
                 | IllegalStateException exception) {
            status.setText("Unable to read this media file.");
            releaseAudio();
        }
    }

    private void toggleAudio() {
        if (audioPlayer == null) {
            return;
        }
        try {
            if (audioPlayer.isPlaying()) {
                audioPlayer.pause();
                status.setText("Paused");
            } else {
                audioPlayer.start();
                status.setText("Playing audio");
            }
        } catch (IllegalStateException exception) {
            status.setText("The player is not ready.");
        }
    }

    private void finishWithError(String message) {
        new android.app.AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .show();
    }

    private void releaseAudio() {
        if (audioPlayer != null) {
            audioPlayer.release();
            audioPlayer = null;
        }

        private int dp(int value) {
            return Math.round(value * getResources().getDisplayMetrics().density);
        }
    }

    @Override
    protected void onDestroy() {
        if (videoPlayer != null) {
            videoPlayer.stopPlayback();
        }
        releaseAudio();
        super.onDestroy();
    }

    public static final class IntentKeys {
        public static final String MEDIA_URI = "com.zayedsarker.x1.MEDIA_URI";

        private IntentKeys() {
        }
    }
}

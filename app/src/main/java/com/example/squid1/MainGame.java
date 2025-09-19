package com.example.squid1;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainGame extends AppCompatActivity {

    private ImageView character, dollFront, dollBack;
    private TextView timerTextView;
    private View redLine;
    private MediaPlayer mediaPlayer;
    private Handler handler = new Handler();
    private boolean isRunning = false;
    private int characterPosition = 0;
    private int animationFrame = 0;
    private boolean isBack = true;
    private static final int BACK_TIME = 8000;
    private static final int FRONT_TIME = 5000;
    private static final int MUSIC_DURATION = 8000;
    private static final int REPEAT_COUNT = 6;
    private int repeatCount = 0;
    private boolean isMusicPlaying = false;

    private static final int MAX_TIME = 30000;
    private int timeRemaining = MAX_TIME;

    private boolean isDollFront = false;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_game);

        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        character = findViewById(R.id.character);
        dollFront = findViewById(R.id.dollfront);
        dollBack = findViewById(R.id.dollback);
        redLine = findViewById(R.id.redLine);
        timerTextView = findViewById(R.id.timerTextView);

        mediaPlayer = MediaPlayer.create(this, R.raw.doll_music);

        startCountdownTimer();

        character.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (isDollFront) {
                        navigateToTerminate();
                    } else {
                        startRunning();
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    stopRunning();
                    break;
            }
            return true;
        });

        startAnimationCycle();
    }

    private void startCountdownTimer() {
        handler.postDelayed(timerRunnable, 1000);
    }

    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (timeRemaining > 0) {
                timeRemaining -= 1000;
                updateTimerDisplay();
                handler.postDelayed(this, 1000);
            } else {
                navigateToTerminate();
            }
        }
    };

    private void updateTimerDisplay() {
        int seconds = timeRemaining / 1000;
        timerTextView.setText(String.format("%02d:%02d", seconds / 60, seconds % 60));
    }

    private void startRunning() {
        if (!isRunning) {
            isRunning = true;
            handler.post(runCharacter);
        }
    }

    private void stopRunning() {
        isRunning = false;
        handler.removeCallbacks(runCharacter);
    }

    private Runnable runCharacter = new Runnable() {
        @Override
        public void run() {
            if (isRunning) {
                characterPosition -= 5;
                character.setTranslationX(characterPosition);

                // Check character's position relative to the red line
                int[] redLineLocation = new int[2];
                redLine.getLocationOnScreen(redLineLocation);
                float redLineX = redLineLocation[0];

                int[] characterLocation = new int[2];
                character.getLocationOnScreen(characterLocation);
                float characterX = characterLocation[0];

                // If character crosses the red line, navigate to success
                if (characterX <= redLineX) {
                    navigateToSuccess();
                    return;
                }

                animateCharacter();
                handler.postDelayed(this, 70);
            }
        }
    };

    private void animateCharacter() {
        int[] runImages = {
                R.drawable.run_1, R.drawable.run_2, R.drawable.run_3, R.drawable.run_4,
                R.drawable.run_5, R.drawable.run_6, R.drawable.run_7, R.drawable.run_8
        };

        character.setImageResource(runImages[animationFrame]);
        animationFrame = (animationFrame + 1) % runImages.length;
    }

    private void navigateToTerminate() {
        Intent intent = new Intent(MainGame.this, terminate.class);
        startActivity(intent);
        finish();
    }

    private void navigateToSuccess() {
        Intent intent = new Intent(MainGame.this, Success.class);
        startActivity(intent);
        finish();
    }

    private void startAnimationCycle() {
        handler.postDelayed(animationRunnable, 0);
    }

    private Runnable animationRunnable = new Runnable() {
        @Override
        public void run() {
            if (repeatCount < REPEAT_COUNT) {
                if (isBack) {
                    dollBack.setVisibility(View.VISIBLE);
                    dollFront.setVisibility(View.GONE);
                    isDollFront = false;
                    startMusic();
                    isBack = false;

                    handler.postDelayed(() -> {
                        dollBack.setVisibility(View.GONE);
                        dollFront.setVisibility(View.VISIBLE);
                        isDollFront = true;
                        pauseMusic();

                        handler.postDelayed(() -> {
                            isBack = true;
                            repeatCount++;
                            handler.postDelayed(animationRunnable, 0);
                        }, FRONT_TIME);
                    }, MUSIC_DURATION);
                }
            } else {
                stopMusic();
            }
        }
    };

    private void startMusic() {
        if (!isMusicPlaying) {
            mediaPlayer.start();
            isMusicPlaying = true;
            mediaPlayer.setOnCompletionListener(mp -> handler.postDelayed(() -> {
                if (repeatCount < REPEAT_COUNT) {
                    mediaPlayer.start();
                }
            }, 5000));
        }
    }

    private void pauseMusic() {
        if (isMusicPlaying) {
            mediaPlayer.pause();
            isMusicPlaying = false;
        }
    }

    private void stopMusic() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        handler.removeCallbacks(timerRunnable);
    }
}

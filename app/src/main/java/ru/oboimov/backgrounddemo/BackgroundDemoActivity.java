package ru.oboimov.backgrounddemo;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class BackgroundDemoActivity extends AppCompatActivity {

    // Таймер
    private TextView mTimerText;
    private Button mStartTimerButton, mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;
    private Runnable mTimerRunnable;

    // Загрузка
    private ProgressBar mProgressBar;
    private TextView mProgressText, mResultText;
    private Button mStartLoadingButton, mCancelLoadingButton;
    private LoadingTask mLoadingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);
        initTimer();
        initLoading();
    }

    private void initTimer() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);

        mTimerRunnable = new Runnable() {
            @Override
            public void run() {
                if (mTimerRunning) {
                    mSeconds++;
                    mTimerText.setText(mSeconds + " секунд");
                    mHandler.postDelayed(this, 1000);
                }
            }
        };

        mStartTimerButton.setOnClickListener(v -> startTimer());
        mStopTimerButton.setOnClickListener(v -> stopTimer());
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mTimerText.setText("0 секунд");
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        mHandler.post(mTimerRunnable);
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
        mHandler.removeCallbacks(mTimerRunnable);
    }

    private void initLoading() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);
        mCancelLoadingButton = findViewById(R.id.cancel_loading_button);

        mStartLoadingButton.setOnClickListener(v -> startLoading());
        mCancelLoadingButton.setOnClickListener(v -> cancelLoading());
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mCancelLoadingButton.setEnabled(true);
        mResultText.setText("");
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");
        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100);
    }

    private void cancelLoading() {
        if (mLoadingTask != null && mLoadingTask.getStatus() == AsyncTask.Status.RUNNING) {
            mLoadingTask.cancel(true);
            mResultText.setText("Загрузка отменена");
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
        }
    }

    private class LoadingTask extends AsyncTask<Integer, Integer, String> {
        private boolean mHasError = false;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setText("Начинаем загрузку...");
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];
            try {
                for (int i = 1; i <= max; i++) {
                    if (isCancelled()) break;
                    Thread.sleep(100);
                    // Удалите или закомментируйте эти 4 строки:
                    // if (i == 30 && !isCancelled()) {
                    //     mHasError = true;
                    //     return "Ошибка сети: потеря соединения";
                    // }
                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Загрузка прервана";
            }
            return "Загрузка завершена! Загружено " + max + " элементов";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            mResultText.setText(result);
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            if (mHasError) {
                Toast.makeText(BackgroundDemoActivity.this, "Ошибка при загрузке", Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        protected void onCancelled(String result) {
            super.onCancelled(result);
            mResultText.setText("Загрузка отменена");
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
    }
}
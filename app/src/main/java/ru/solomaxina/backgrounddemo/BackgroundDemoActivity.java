package ru.solomaxina.backgrounddemo;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class BackgroundDemoActivity extends AppCompatActivity {

    // Таймер
    private TextView mTimerText;
    private Button mStartTimerButton;
    private Button mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;
    private Runnable mTimerRunnable;

    // Фоновая загрузка
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private Button mStartLoadingButton;
    private Button mCancelLoadingButton;  // Для задания 1
    private LoadingTask mLoadingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);
        initTimerUI();
        initLoadingUI();
    }

    private void initTimerUI() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);

        mStartTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
            }
        });

        mStopTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTimer();
            }
        });

        mStopTimerButton.setEnabled(false);
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mTimerText.setText("0 секунд");
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        runTimer();
    }

    private void runTimer() {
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
        mHandler.post(mTimerRunnable);
    }

    private void stopTimer() {
        mTimerRunning = false;
        if (mTimerRunnable != null) {
            mHandler.removeCallbacks(mTimerRunnable);
        }
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
    }

    private void initLoadingUI() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);
        mCancelLoadingButton = findViewById(R.id.cancel_loading_button);  // Для задания 1

        mStartLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startLoading();
            }
        });

        // Задание 1: Обработчик кнопки отмены
        mCancelLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelLoading();
            }
        });

        mCancelLoadingButton.setEnabled(false);
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mCancelLoadingButton.setEnabled(true);  // Задание 1: активируем кнопку отмены
        mResultText.setText("");
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");

        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100);
    }

    // Задание 1: Метод отмены загрузки
    private void cancelLoading() {
        if (mLoadingTask != null && !mLoadingTask.isCancelled()) {
            mLoadingTask.cancel(true);
            mCancelLoadingButton.setEnabled(false);
            mResultText.setText("Загрузка отменена пользователем");
        }
    }

    // AsyncTask: <Params, Progress, Result>
    private class LoadingTask extends AsyncTask<Integer, Integer, String> {

        private Random random = new Random();  // Для задания 2

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setText("Начинаем загрузку...");
        }

        @Override
        protected String doInBackground(Integer... params) {
            if (params.length == 0) return "Ошибка: нет параметров";

            int max = params[0];

            try {
                for (int i = 1; i <= max; i++) {
                    // Проверка на отмену (Задание 1)
                    if (isCancelled()) {
                        return "Загрузка прервана";
                    }

                    // Задание 2: Эмуляция ошибки сети с вероятностью 15%
                    int randomError = random.nextInt(100);
                    if (randomError < 15) {  // 15% шанс ошибки
                        // Симулируем разные типы ошибок
                        if (randomError < 5) {
                            return "Ошибка: Потеряно соединение с интернетом";
                        } else if (randomError < 10) {
                            return "Ошибка: Таймаут соединения";
                        } else {
                            return "Ошибка: Сервер временно недоступен (код 503)";
                        }
                    }

                    // Симуляция задержки сети
                    Thread.sleep(100);

                    // Отправляем прогресс
                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Загрузка прервана: " + e.getMessage();
            }

            return "Загрузка завершена! Загружено " + max + " элементов";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            if (values.length >= 2) {
                int current = values[0];
                int total = values[1];
                int percent = (current * 100) / total;
                mProgressBar.setProgress(percent);
                mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
            }
        }

        @Override
        protected void onPostExecute(String result) {
            mResultText.setText(result);
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);  // Задание 1: деактивируем кнопку отмены

            // Задание 2: Изменяем цвет текста при ошибке
            if (result.contains("Ошибка")) {
                mResultText.setTextColor(0xFFFF0000);  // Красный цвет для ошибки
            } else {
                mResultText.setTextColor(0xFF000000);  // Черный цвет для успеха
            }
        }

        @Override
        protected void onCancelled(String result) {
            // Задание 1: Обработка отмены задачи
            super.onCancelled(result);
            if (result != null) {
                mResultText.setText(result);
            } else {
                mResultText.setText("Загрузка отменена");
            }
            mResultText.setTextColor(0xFFFF0000);  // Красный цвет для отмены
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            mProgressBar.setProgress(0);
            mProgressText.setText("Прогресс: 0%");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Остановка таймера
        mTimerRunning = false;
        if (mTimerRunnable != null) {
            mHandler.removeCallbacks(mTimerRunnable);
        }

        // Задание 1: Отмена загрузки при уничтожении Activity
        if (mLoadingTask != null && !mLoadingTask.isCancelled()) {
            mLoadingTask.cancel(true);
        }
    }
}
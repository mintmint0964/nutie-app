package kr.nutie.app;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.browser.customtabs.CustomTabsIntent;

import com.google.androidbrowserhelper.trusted.LauncherActivity;

/**
 * 누티 시작 화면. 크롬이 화면을 넘겨받으면 스스로 닫힌다(androidbrowserhelper 2.7 이상).
 *
 * 크롬 연결이 끊기면 라이브러리는 아무 처리 없이 멈춰 로딩 그림만 계속 보인다.
 * 그래서 화면에 보이는 채로 일정 시간이 지나도 넘어가지 않으면 크롬 맞춤 탭으로 직접 연다.
 */
public class NutieLauncherActivity extends LauncherActivity {
    private static final String TAG = "NutieLauncher";
    private static final long STUCK_TIMEOUT_MS = 8000;

    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final Runnable mOpenDirectly = this::openDirectly;

    @Override
    protected void onResume() {
        super.onResume();
        mHandler.removeCallbacks(mOpenDirectly);
        if (!isFinishing()) mHandler.postDelayed(mOpenDirectly, STUCK_TIMEOUT_MS);
    }

    @Override
    protected void onPause() {
        mHandler.removeCallbacks(mOpenDirectly);
        super.onPause();
    }

    private void openDirectly() {
        if (isFinishing() || isDestroyed()) return;
        Log.w(TAG, "Launch did not complete in time; opening a Custom Tab instead.");
        Uri url = getLaunchingUrl();
        try {
            new CustomTabsIntent.Builder().build().launchUrl(this, url);
        } catch (RuntimeException e) {
            Log.e(TAG, "Could not open a browser", e);
        }
        finish();
    }
}

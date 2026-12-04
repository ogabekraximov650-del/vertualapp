package top.niunaijun.blackbox.utils;

import android.accounts.AccountManager;
import android.accounts.IAccountManagerResponse;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.fake.frameworks.BAccountManager;

/**
 * Starts the "add Google account" flow of the virtual space directly from the host UI:
 * asks the virtual AccountManager to add an account of type "com.google" for the given virtual
 * user and opens the authenticator's sign-in screen (the Google WebView login) inside the space.
 */
public final class GoogleAccountHelper {
    private static final String TAG = "GoogleAccountHelper";

    public interface Callback {
        /** ok=true: sign-in screen opened or account added; ok=false: info holds the reason. */
        void onResult(boolean ok, String info);
    }

    private GoogleAccountHelper() {
    }

    public static void addGoogleAccount(final int userId, final Callback callback) {
        final Handler main = new Handler(Looper.getMainLooper());
        IAccountManagerResponse response = new IAccountManagerResponse.Stub() {
            @Override
            public void onResult(Bundle result) {
                final Intent intent = result != null ? (Intent) result.getParcelable(AccountManager.KEY_INTENT) : null;
                final String name = result != null ? result.getString(AccountManager.KEY_ACCOUNT_NAME) : null;
                main.post(() -> {
                    if (intent != null) {
                        try {
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            BlackBoxCore.getBActivityManager().startActivity(intent, userId);
                            callback.onResult(true, null);
                        } catch (Throwable t) {
                            Slog.e(TAG, "Failed to open the sign-in screen", t);
                            callback.onResult(false, String.valueOf(t.getMessage()));
                        }
                    } else if (name != null) {
                        callback.onResult(true, name);
                    } else {
                        callback.onResult(false, "no sign-in screen returned by the authenticator");
                    }
                });
            }

            @Override
            public void onError(final int errorCode, final String errorMessage) {
                main.post(() -> callback.onResult(false, errorCode + ": " + errorMessage));
            }
        };
        try {
            BAccountManager.get().getService().addAccount(
                    response, "com.google", null, null, true, new Bundle(), userId);
        } catch (Throwable t) {
            Slog.e(TAG, "addAccount failed", t);
            callback.onResult(false, String.valueOf(t.getMessage()));
        }
    }
}

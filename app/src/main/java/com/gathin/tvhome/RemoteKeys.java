package com.gathin.tvhome;

/** Tap and hold selection from CleanYourTV, used only while the launcher is in front. */
final class RemoteKeys {
    static final long HOLD_MS = 500;

    private RemoteKeys() {}

    static String target(String app, String holdApp, long heldMs) {
        return heldMs >= HOLD_MS && holdApp != null ? holdApp : app;
    }
}

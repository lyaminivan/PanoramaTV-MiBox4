package com.gathin.tvhome;

import android.content.*;

/** Only restore the user's opt-in. Never open the mapped app on boot or update. */
public final class PrimeBootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context,Intent intent){
        String action=intent.getAction();
        if(!Intent.ACTION_BOOT_COMPLETED.equals(action)
                &&!Intent.ACTION_MY_PACKAGE_REPLACED.equals(action))return;
        if(!PrimeService.active&&PrimeFeature.autostart(context))PrimeFeature.start(context);
    }
}

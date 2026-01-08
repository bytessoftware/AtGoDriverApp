package in.atgo.deliveryboy;

import android.app.Application;
import android.content.Context;

import com.onesignal.OneSignal;


public class MyApplication extends Application {
    public static Context mContext;
    @Override
    public void onCreate() {
        super.onCreate();
        mContext=this;
        OneSignal.initWithContext(this);
        OneSignal.setAppId("82e0572a-720d-4f8c-bad7-fa67173676a0");
//         OneSignal Initialization

        OneSignal.promptForPushNotifications();
        /*OneSignal.startInit(this)
                .inFocusDisplaying(OneSignal.OSInFocusDisplayOption.Notification)
                .unsubscribeWhenNotificationsAreDisabled(true)
                .init();*/
    }
}
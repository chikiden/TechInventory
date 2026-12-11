package ru.kmpo.inventory.ui;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import java.util.Calendar;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import ru.kmpo.inventory.R;
public class ReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL="inspection";
    private static PendingIntent alarm(Context c){return PendingIntent.getBroadcast(c,42,new Intent(c,ReminderReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static void set(Context c,boolean enabled){AlarmManager manager=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);PendingIntent p=alarm(c);manager.cancel(p);if(!enabled)return;Calendar next=Calendar.getInstance();next.set(Calendar.HOUR_OF_DAY,9);next.set(Calendar.MINUTE,0);next.set(Calendar.SECOND,0);next.set(Calendar.MILLISECOND,0);if(next.getTimeInMillis()<=System.currentTimeMillis())next.add(Calendar.DATE,1);manager.setInexactRepeating(AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),AlarmManager.INTERVAL_DAY,p);}
    @Override public void onReceive(Context c,Intent intent){if(!c.getSharedPreferences("settings",Context.MODE_PRIVATE).getBoolean("reminder",false))return;if(Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(c,android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;
        NotificationManager m=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(Build.VERSION.SDK_INT>=26)m.createNotificationChannel(new NotificationChannel(CHANNEL,c.getString(R.string.reminder_channel),NotificationManager.IMPORTANCE_DEFAULT));
        Intent open=new Intent(c,LoginActivity.class);open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);PendingIntent click=PendingIntent.getActivity(c,43,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        m.notify(43,new NotificationCompat.Builder(c,CHANNEL).setSmallIcon(R.drawable.ic_bell).setContentTitle(c.getString(R.string.reminder_title)).setContentText(c.getString(R.string.reminder_body)).setContentIntent(click).setAutoCancel(true).build());}
}

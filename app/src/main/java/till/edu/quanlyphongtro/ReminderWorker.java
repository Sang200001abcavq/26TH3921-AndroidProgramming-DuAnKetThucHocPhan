package till.edu.quanlyphongtro;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class ReminderWorker extends Worker {
    private static final String CHANNEL_ID = "rental_reminders";

    public ReminderWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    @Override public Result doWork() {
        Context context = getApplicationContext();
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return Result.success();
        }

        TroDatabase database = new TroDatabase(context);
        int collectionDay = 5;
        int contractDays = 10;
        int residenceDays = 7;
        Cursor settings = database.settings();
        if (settings.moveToFirst()) {
            collectionDay = settings.getInt(4);
            contractDays = settings.getInt(5);
            residenceDays = settings.getInt(6);
        }
        settings.close();

        int expiring = 0;
        int overdueContracts = 0;
        int unregistered = 0;
        Cursor tenants = database.tenants("Đang ở");
        while (tenants.moveToNext()) {
            long daysToEnd = daysFromToday(tenants.getString(4));
            if (daysToEnd <= contractDays) {
                if (daysToEnd < 0) overdueContracts++;
                else expiring++;
            }
            long daysSinceMoveIn = -daysFromToday(tenants.getString(3));
            if (tenants.getInt(7) == 0 && daysSinceMoveIn >= residenceDays) unregistered++;
        }
        tenants.close();

        int unpaidCount = 0;
        Calendar today = Calendar.getInstance();
        if (today.get(Calendar.DAY_OF_MONTH) == collectionDay) {
            Cursor invoices = database.invoices();
            while (invoices.moveToNext()) if (invoices.getInt(7) == 0) unpaidCount++;
            invoices.close();
        }
        database.close();

        StringBuilder message = new StringBuilder();
        appendCount(message, expiring, "hợp đồng sắp hết hạn");
        appendCount(message, overdueContracts, "hợp đồng quá hạn");
        appendCount(message, unregistered, "người chưa đăng ký cư trú");
        appendCount(message, unpaidCount, "hóa đơn chưa thu");
        if (message.length() == 0) return Result.success();

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return Result.success();
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID,
                    "Nhắc việc nhà trọ", NotificationManager.IMPORTANCE_DEFAULT));
        }
        Intent openApp = new Intent(context, MainActivity.class);
        openApp.putExtra("open_reminders", true);
        openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 1001, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Nhắc việc nhà trọ")
                .setContentText(message.toString())
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message.toString()))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        manager.notify(1001, notification.build());
        return Result.success();
    }

    private static void appendCount(StringBuilder message, int count, String label) {
        if (count == 0) return;
        if (message.length() > 0) message.append(" • ");
        message.append(count).append(' ').append(label);
    }

    private static long daysFromToday(String value) {
        if (value == null || value.trim().isEmpty()) return Long.MAX_VALUE;
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        format.setLenient(false);
        try {
            Date target = format.parse(value);
            if (target == null) return Long.MAX_VALUE;
            Calendar start = Calendar.getInstance();
            start.set(Calendar.HOUR_OF_DAY, 0);
            start.set(Calendar.MINUTE, 0);
            start.set(Calendar.SECOND, 0);
            start.set(Calendar.MILLISECOND, 0);
            return TimeUnit.MILLISECONDS.toDays(target.getTime() - start.getTimeInMillis());
        } catch (ParseException e) {
            return Long.MAX_VALUE;
        }
    }
}

package com.example.nivi10;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    TextView tvSelectedTime;
    TimePicker timePicker;
    Button btnToggleAlarm;
    AlarmManager alarmManager;
    PendingIntent pendingIntent;
    boolean isAlarmOn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvSelectedTime = findViewById(R.id.tvSelectedTime);
        timePicker = findViewById(R.id.timePicker);
        btnToggleAlarm = findViewById(R.id.btnToggleAlarm);
        alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        // Update display initially
        updateTimeDisplay(timePicker.getHour(), timePicker.getMinute());

        // Listen for time changes
        timePicker.setOnTimeChangedListener((view, hourOfDay, minute) -> {
            updateTimeDisplay(hourOfDay, minute);
        });

        // Check if the activity was launched by the alarm trigger
        if (getIntent().getBooleanExtra("ALARM_TRIGGER", false)) {
            triggerAlarmAction();
        }

        btnToggleAlarm.setOnClickListener(v -> {
            if (!isAlarmOn) {
                setAlarm();
                btnToggleAlarm.setText("ALARM ON");
                btnToggleAlarm.setBackgroundColor(0xFF4CAF50); // Green
                isAlarmOn = true;
            } else {
                cancelAlarm();
                btnToggleAlarm.setText("ALARM OFF");
                btnToggleAlarm.setBackgroundColor(0xFFFF5722); // Red
                isAlarmOn = false;
            }
        });
    }

    private void updateTimeDisplay(int hour, int minute) {
        String am_pm = (hour < 12) ? "AM" : "PM";
        int displayHour = (hour == 0 || hour == 12) ? 12 : hour % 12;
        tvSelectedTime.setText(String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, am_pm));
    }

    private void setAlarm() {
        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("ALARM_TRIGGER", true);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        pendingIntent = PendingIntent.getActivity(this, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);

        Toast.makeText(this, "Alarm Set", Toast.LENGTH_SHORT).show();
    }

    private void cancelAlarm() {
        if (alarmManager != null && pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            Toast.makeText(this, "Alarm Cancelled", Toast.LENGTH_SHORT).show();
        }
    }

    private void triggerAlarmAction() {
        Toast.makeText(this, "ALARM TRIGGERED!", Toast.LENGTH_LONG).show();
        try {
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            Ringtone ringtone = RingtoneManager.getRingtone(this, alarmUri);
            ringtone.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent.getBooleanExtra("ALARM_TRIGGER", false)) {
            triggerAlarmAction();
        }
    }
}

package com.example.firealarmapp;

import android.media.MediaPlayer;
import android.util.Log;
import android.content.BroadcastReceiver;
import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.widget.TextView;
import android.os.Bundle;
import android.content.pm.PackageManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.firealarmapp.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {
    // textviews
    private TextView textViewTemperature;
    private TextView textViewGasLevel;
    private TextView textViewFireState;
    private TextView textViewGasDetection;

    private static final String HIGH_TEMP_CHANNEL = "high_temp_channel";
    private static final String FIRE_DETECTED_CHANNEL = "fire_detected_channel";
    private static final String GAS_DETECTED_CHANNEL = "gas_detected_channel";

    private static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 123;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Create notification channels (required for Android 8.0 and above)
        createNotificationChannels();

        // Initialize the TextViews
        textViewTemperature = findViewById(R.id.textViewTemperature);
        textViewGasLevel = findViewById(R.id.textViewGasLevel);
        textViewFireState = findViewById(R.id.textViewFireState);
        textViewGasDetection = findViewById(R.id.textViewGasDetection);

        // Temperature listener
        DatabaseReference tempRef = FirebaseDatabase.getInstance().getReference("sensors/temperature/value");
        tempRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Double value = dataSnapshot.getValue(Double.class);
                if (value != null) {
                    // Update UI on the main thread
                    runOnUiThread(() -> textViewTemperature.setText("Temperature: " + value + "°C"));

                    // Check if temperature is above threshold (e.g., 27°C)
                    if (value >= 27) {
                        showHighTempNotification();

                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Update UI on the main thread
                runOnUiThread(() -> textViewTemperature.setText("Failed to read value."));
            }
        });
        //gasstate listener
        DatabaseReference gasStateRef = FirebaseDatabase.getInstance().getReference("sensors/gasstate/state");
        gasStateRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String state = dataSnapshot.getValue(String.class);
                if (state != null) {
                    runOnUiThread(() -> textViewGasDetection.setText("Gas State: " + state));

                    // Trigger notification when gas state is "yes"
                    if (state.equalsIgnoreCase("yes")) {
                        showGasDetectedNotification();
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                runOnUiThread(() -> textViewGasLevel.setText("Failed to read gas state."));
            }
        });

        // Gas level listener
        DatabaseReference gasRef = FirebaseDatabase.getInstance().getReference("sensors/gas/value");
        gasRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Long value = dataSnapshot.getValue(Long.class);
                if (value != null) {
                    // Update UI on the main thread
                    runOnUiThread(() -> textViewGasLevel.setText("Gas level: " + value));

                    // Trigger notification for high gas levels
                    if (value >= 300) {
                        showGasDetectedNotification();
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Update UI on the main thread
                runOnUiThread(() -> textViewGasLevel.setText("Failed to read value."));
            }
        });

        // Fire state listener
        DatabaseReference fireRef = FirebaseDatabase.getInstance().getReference("sensors/fire/state");
        fireRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String state = dataSnapshot.getValue(String.class);
                if (state != null) {
                    // Update UI on the main thread
                    runOnUiThread(() -> textViewFireState.setText("Fire detected: " + state));

                    // Show notification when fire is detected
                    if (state.equals("yes")) {
                        showFireDetectedNotification();
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Update UI on the main thread
                runOnUiThread(() -> textViewFireState.setText("Failed to read value."));
            }
        });
    }
    private PendingIntent getIgnoreIntent(int notificationId) {
        Intent ignoreIntent = new Intent(this, NotificationDismissReceiver.class);
        ignoreIntent.putExtra("notification_id", notificationId);
        return PendingIntent.getBroadcast(this, notificationId, ignoreIntent, PendingIntent.FLAG_UPDATE_CURRENT);
    }
    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Create notification channels for different types of alerts
            NotificationChannel tempChannel = new NotificationChannel(
                    HIGH_TEMP_CHANNEL, "High Temperature Alerts",
                    NotificationManager.IMPORTANCE_HIGH);
            tempChannel.setDescription("Notifications for high temperature");

            NotificationChannel fireChannel = new NotificationChannel(
                    FIRE_DETECTED_CHANNEL, "Fire Detected Alerts",
                    NotificationManager.IMPORTANCE_HIGH);
            fireChannel.setDescription("Notifications for fire detection");

            NotificationChannel gasChannel = new NotificationChannel(
                    GAS_DETECTED_CHANNEL, "Gas Detected Alerts",
                    NotificationManager.IMPORTANCE_HIGH);
            gasChannel.setDescription("Notifications for gas detection");

            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(tempChannel);
            manager.createNotificationChannel(fireChannel);
            manager.createNotificationChannel(gasChannel);
        }
    }


    private void showHighTempNotification() {
        // Define the sound URI for the custom notification sound
        Uri soundUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.gasalert);

        // Create notification for high temperature
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, HIGH_TEMP_CHANNEL)
                .setSmallIcon(R.drawable.templogo)
                .setContentTitle("High Temperature Alert!")
                .setContentText("Temperature is above 27°C!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(soundUri)  // Set the custom sound here
                .addAction(R.drawable.ic_ignore, "Ignore", getIgnoreIntent(1)); // Notification ID 1

        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        builder.setContentIntent(pendingIntent);

        // Show the notification
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(1, builder.build());
    }



    private void showFireDetectedNotification() {
        // Play an immediate sound when fire is detected
        MediaPlayer mediaPlayer = MediaPlayer.create(this, R.raw.firealert); // Replace 'firealert' with your sound file name
        mediaPlayer.start();

        // Define the fire station number
        String fireStationNumber = "911"; // Replace with actual fire station number

        // Intent to directly dial the fire station number
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + fireStationNumber));

        // Make sure the app has permission to make phone calls
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, 1);
        }

        // Create a PendingIntent to start the call activity
        PendingIntent callPendingIntent = PendingIntent.getActivity(this, 0, callIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        // Define the sound URI for the custom notification sound
        Uri soundUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.firealert);

        // Create notification with action buttons
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, FIRE_DETECTED_CHANNEL)
                .setSmallIcon(R.drawable.firelogo)
                .setContentTitle("Fire Detected!")
                .setContentText("Fire has been detected, call the emergency services!")
                .addAction(R.drawable.ic_call, "Call Emergency", callPendingIntent)
                .addAction(R.drawable.ic_ignore, "Ignore", getIgnoreIntent(2)) // Ignore button does nothing
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(soundUri);  // Set the custom sound here

        // Create an Intent to open the app when the user clicks the notification
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        builder.setContentIntent(pendingIntent);

        // Show the notification
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(2, builder.build());
    }


    private void showGasDetectedNotification() {
        // Define the sound URI for the custom notification sound
        Uri soundUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.gasalert);

        // Create notification for gas detection
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, GAS_DETECTED_CHANNEL)
                .setSmallIcon(R.drawable.gaslogo)
                .setContentTitle("Gas Detected!")
                .setContentText("Gas level is too high!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(soundUri)  // Set the custom sound here
                .addAction(R.drawable.ic_ignore, "Ignore", getIgnoreIntent(3)) // Ignore button does nothing
                .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT));

        // Show the notification
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(3, builder.build());
    }

}


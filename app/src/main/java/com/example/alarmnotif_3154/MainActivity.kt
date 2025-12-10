package com.example.alarmnotif_3154

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.icu.util.Calendar
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var timePicker: TimePicker
    private lateinit var tvStatus: TextView

    private val requestNotificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) {
            Toast.makeText(this, "Izin notifikasi diperlukan untuk aplikasi ini.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timePicker = findViewById(R.id.timePicker)
        tvStatus = findViewById(R.id.tv_status)
        val btnSetAlarm: Button = findViewById(R.id.btn_set_alarm)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        btnSetAlarm.setOnClickListener {

            // Potongan kode di dalam setOnClickListener tombol
            val calendar = Calendar.getInstance()
            val etMessage = findViewById<EditText>(R.id.et_message)
            val btnCancel = findViewById<Button>(R.id.btn_cancel)
            val timePicker = findViewById<TimePicker>(R.id.timePicker)
            calendar.set(Calendar.HOUR_OF_DAY, timePicker.hour)
            calendar.set(Calendar.MINUTE, timePicker.minute)
            calendar.set(Calendar.SECOND, 0)

            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(this, AlarmReceiver::class.java)

// PendingIntent FLAG_IMMUTABLE wajib untuk Android 12+
            val pesanInput = etMessage.text.toString()
            intent.putExtra("PESAN_EXTRA", pesanInput)
            val pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

// Set Alarm
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)

                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
                }
            } else {
                Toast.makeText(this, "Alarm gagal diatur!", Toast.LENGTH_SHORT).show()
            }

            tvStatus.text = "Alarm berhasil diatur untuk pukul ${timePicker.hour}:${String.format("%02d", timePicker.minute)}"
            Toast.makeText(this, "Alarm diatur!", Toast.LENGTH_SHORT).show()

            btnCancel.setOnClickListener {
                val pendingIntent = PendingIntent.getBroadcast(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                // Perintah Cancel
                alarmManager.cancel(pendingIntent)
                Toast.makeText(this, "Alarm Dibatalkan!", Toast.LENGTH_SHORT).show()
            }

        }
    }

}


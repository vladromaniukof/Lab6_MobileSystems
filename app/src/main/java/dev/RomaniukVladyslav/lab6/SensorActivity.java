package dev.RomaniukVladyslav.lab6;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.UUID;

public class SensorActivity extends AppCompatActivity {

    private TextView tvUserInfo;
    private Button btnSquats, btnLunges, btnViewGraph, btnLogout;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    private long lastRecordTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = mAuth.getCurrentUser();

        tvUserInfo = findViewById(R.id.tvUserInfo);
        btnSquats = findViewById(R.id.btnSquats);
        btnLunges = findViewById(R.id.btnLunges);
        btnViewGraph = findViewById(R.id.btnViewGraph);
        btnLogout = findViewById(R.id.btnLogout);

        if (currentUser != null) {
            tvUserInfo.setText("Користувач: " + currentUser.getEmail());
        }

        btnSquats.setOnClickListener(v -> saveExerciseToCloud("Присідання"));
        btnLunges.setOnClickListener(v -> saveExerciseToCloud("Випади"));

        // ПЕРЕХІД НА ЕКРАН ГРАФІКІВ
        btnViewGraph.setOnClickListener(v -> {
            Intent intent = new Intent(SensorActivity.this, GraphActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(SensorActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void saveExerciseToCloud(String exerciseName) {
        long currentTime = System.currentTimeMillis();
        boolean isDuplicate = (currentTime - lastRecordTime) < 5000;
        lastRecordTime = currentTime;

        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        String deviceModel = Build.MANUFACTURER + " " + Build.MODEL;
        String osVersion = "Android " + Build.VERSION.RELEASE;
        String recordId = UUID.randomUUID().toString();
        String email = currentUser != null ? currentUser.getEmail() : "unknown";

        ExerciseRecord record = new ExerciseRecord(
                recordId, exerciseName, currentTime, deviceId, deviceModel, osVersion, isDuplicate, email
        );

        db.collection("exercises").document(recordId).set(record)
                .addOnSuccessListener(aVoid -> {
                    String msg = isDuplicate ? "Дублікат збережено!" : "Вправу успішно збережено!";
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                });
    }
}
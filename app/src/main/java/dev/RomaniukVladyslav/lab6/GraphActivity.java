package dev.RomaniukVladyslav.lab6;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GraphActivity extends AppCompatActivity {

    private Spinner spinnerDevices;
    private BarChart chartExercises;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    private List<ExerciseRecord> allRecords = new ArrayList<>();
    private List<String> deviceList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graph);

        spinnerDevices = findViewById(R.id.spinnerDevices);
        chartExercises = findViewById(R.id.chartExercises);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        setupChart();
        loadDataFromCloud();
    }

    private void setupChart() {
        chartExercises.getDescription().setEnabled(false);
        chartExercises.setDrawValueAboveBar(true);
        XAxis xAxis = chartExercises.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        chartExercises.getAxisRight().setEnabled(false);
    }

    private void loadDataFromCloud() {
        if (currentUser == null) return;

        // Завантажуємо дані лише поточного авторизованого користувача
        db.collection("exercises")
                .whereEqualTo("userEmail", currentUser.getEmail())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allRecords.clear();
                    Set<String> uniqueDevices = new HashSet<>();
                    uniqueDevices.add("Всі пристрої"); // Базовий фільтр

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        ExerciseRecord record = document.toObject(ExerciseRecord.class);
                        allRecords.add(record);
                        uniqueDevices.add(record.deviceModel); // Збираємо унікальні моделі телефонів
                    }

                    deviceList.clear();
                    deviceList.addAll(uniqueDevices);
                    setupSpinner();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Помилка завантаження: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, deviceList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDevices.setAdapter(adapter);

        spinnerDevices.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedDevice = deviceList.get(position);
                updateChart(selectedDevice); // Оновлюємо графік при виборі пристрою
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateChart(String selectedDevice) {
        Map<String, Integer> exerciseCounts = new HashMap<>();
        exerciseCounts.put("Присідання", 0);
        exerciseCounts.put("Випади", 0);

        // Фільтруємо дані
        for (ExerciseRecord record : allRecords) {
            if (selectedDevice.equals("Всі пристрої") || record.deviceModel.equals(selectedDevice)) {
                int currentCount = exerciseCounts.getOrDefault(record.exerciseName, 0);
                exerciseCounts.put(record.exerciseName, currentCount + 1);
            }
        }

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        int index = 0;
        for (Map.Entry<String, Integer> entry : exerciseCounts.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue()));
            labels.add(entry.getKey());
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Кількість виконань");

        // Згідно з вимогою - різні кольори на графіку
        dataSet.setColors(new int[]{Color.parseColor("#4CAF50"), Color.parseColor("#2196F3")});
        dataSet.setValueTextSize(14f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        chartExercises.setData(barData);
        chartExercises.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        chartExercises.invalidate(); // Перемальовуємо графік
    }
}
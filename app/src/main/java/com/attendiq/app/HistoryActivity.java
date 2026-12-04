package com.attendiq.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        ListView list = findViewById(R.id.listHistory);
        TextView tvEmpty = findViewById(R.id.tvEmpty);

        List<String> records = new AttendanceStore(this).getDisplayList();
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, records));
        tvEmpty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
    }
}

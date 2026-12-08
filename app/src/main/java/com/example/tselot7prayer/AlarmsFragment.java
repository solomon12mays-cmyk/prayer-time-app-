package com.example.tselot7prayer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AlarmsFragment extends Fragment {

    private RecyclerView recyclerView;
    private PrayerAdapter adapter;
    private List<Prayer> prayerList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_alarms, container, false);
        
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        if (getContext() != null) {
            prayerList = PrayerManager.getDefaultPrayers(getContext());
            adapter = new PrayerAdapter(getContext(), prayerList);
            recyclerView.setAdapter(adapter);
        }
        
        return view;
    }
}
package com.example.tselot7prayer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

public class AboutFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_about, container, false);
        
        Button btnCopyright = view.findViewById(R.id.btnCopyright);
        btnCopyright.setOnClickListener(v -> {
            if (getContext() != null) {
                new AlertDialog.Builder(getContext())
                        .setTitle("የባለቤትነት መብት (Copyright)")
                        .setMessage("የዚህ አፕሊኬሽን የባለቤትነት መብት በሕግ የተጠበቀ ነው። ያለ ባለቤቱ (ሰሎሞን አለማየሁ) ፈቃድ ኮፒ ማድረግ፣ ማባዛት፣ ማሻሻል፣ ሆነ ለንግድ ዓላማ ማዋል በሕግ ያስጠይቃል።\n\n© 2024 Solomon Alemayehu. All Rights Reserved.")
                        .setPositiveButton("እሺ", null)
                        .show();
            }
        });
        
        return view;
    }
}
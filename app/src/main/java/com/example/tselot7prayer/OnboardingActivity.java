package com.example.tselot7prayer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class OnboardingActivity extends AppCompatActivity {
    private int step = 0;
    private TextView tvTitle, tvDesc;
    private Button btnNext, btnPrev;

    private final String[] titles = {
        "እንኳን ደህና መጡ",
        "ሰዓት ማስተካከያ",
        "ወደ ነባሪ (Default) መመለስ",
        "ቅንብር እና ማውጫ"
    };
    
    private final String[] descriptions = {
        "ይህ አፕሊኬሽን የሰባቱን የጸሎት ጊዜያት እንዳይዘነጉ የሚያስታውስ መንፈሳዊ መተግበሪያ ነው።",
        "በዳሽቦርዱ ላይ የጸሎቱን ሰዓት በመንካት የራስዎን ሰዓት (Time Picker) ማስተካከልና መሞከር ይችላሉ።",
        "የተቀየረውን ሰዓት ወደ ትክክለኛው ለመመለስ፣ አናት ላይ ያለውን የማደሻ (Refresh) ቁልፍ ይጫኑ፣ ወይም ሰዓቱን ጫን ብለው ይያዙ (Long Press)።",
        "ከላይ በግራ በኩል ባለው የ'Back' ቁልፍ ወደ ዋናው 'ጸሎት' ገጽ መመለስ ይችላሉ። 'ቅንብር' ውስጥ ደግሞ የድምፅ መጠን እና የጨለማ ገጽታ (Dark Mode) ይገኛል።"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean isExplicit = getIntent().getBooleanExtra("EXPLICIT_LAUNCH", false);
        if (!isExplicit && !SettingsHelper.isFirstRun(this)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_onboarding);

        tvTitle = findViewById(R.id.tvOnboardTitle);
        tvDesc = findViewById(R.id.tvOnboardDesc);
        btnNext = findViewById(R.id.btnNextOnboard);
        btnPrev = findViewById(R.id.btnPrevOnboard);

        updateUI();

        btnNext.setOnClickListener(v -> {
            step++;
            if (step < titles.length) {
                updateUI();
            } else {
                SettingsHelper.setFirstRunDone(this);
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        });

        btnPrev.setOnClickListener(v -> goBack());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });
    }

    private void goBack() {
        if (step > 0) {
            step--;
            updateUI();
        } else {
            finish(); // Exit if on the first step
        }
    }

    private void updateUI() {
        tvTitle.setText(titles[step]);
        tvDesc.setText(descriptions[step]);
        
        if (step == 0) {
            btnPrev.setVisibility(View.GONE);
        } else {
            btnPrev.setVisibility(View.VISIBLE);
        }

        if (step == titles.length - 1) {
            btnNext.setText("ጀምር (Start)");
        } else {
            btnNext.setText("ቀጣይ (Next)");
        }
    }
}
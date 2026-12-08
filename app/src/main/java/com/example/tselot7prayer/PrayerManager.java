package com.example.tselot7prayer;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class PrayerManager {
    private static final String PREFS_NAME = "PrayerPrefs";

    private static Prayer createPrayer(SharedPreferences prefs, int id, String name, String desc, int defHour, int defMin) {
        int h = prefs.getInt("prayer_hour_" + id, defHour);
        int m = prefs.getInt("prayer_min_" + id, defMin);
        boolean enabled = prefs.getBoolean("prayer_" + id, true);
        return new Prayer(id, name, desc, h, m, enabled);
    }

    public static List<Prayer> getDefaultPrayers(Context context) {
        List<Prayer> prayers = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // 1. ነግህ
        prayers.add(createPrayer(prefs, 1, "የነግህ ጸሎት ሰዓት ደርሷል", 
                "«በማለዳ ድምፄን ትሰማለህ፤ በማለዳ በፊትህ እቆማለሁ።» (መዝ. ፭፥፫) — ለአዲስ ቀን ምስጋና እናቀርባለን።", 6, 0));
        
        // 2. ሠለስት
        prayers.add(createPrayer(prefs, 2, "የሠለስት ጸሎት ሰዓት ደርሷል", 
                "መንፈስ ቅዱስ ለሐዋርያት የወረደበት፣ ሔዋንም የተፈጠረችበት ሰዓት ነው። ጸጋውን እንዲያበዛልን እንጸልይ። ጌታን በጲላጦስ አደባባይ አቁመውት እንደ ወንጀለኛ ፈረዱበት ቀይ ግምጃ አለበሱት ዘበቱበት።", 9, 0));
        
        // 3. ቀትር
        prayers.add(createPrayer(prefs, 3, "የቀትር ጸሎት ሰዓት ደርሷል", 
                "ጌታችን ለድኅነታችን በመስቀል ላይ የተሰቀለበት ሰዓት ነው። ሕማሙን እያሰብን እንጸልይ።", 12, 0));
        
        // 4. ተሰዓት
        prayers.add(createPrayer(prefs, 4, "የተሰዓት ጸሎት ሰዓት ደርሷል", 
                "ጌታችን ነፍሱን ከሥጋው የለየበትና ዓለምን ያዳነበት ሰዓት ነው። ምሕረቱን እንለምን።", 15, 0));
        
        // 5. ሠርክ
        prayers.add(createPrayer(prefs, 5, "የሠርክ ጸሎት ሰዓት ደርሷል", 
                "የቀኑን ሥራ ፈጽመን ቀኑን በሰላም ስላዋለን ለፈጣሪ ምስጋና የምናቀርብበት ሰዓት ነው። ጌታችን መድኀኒታችን ወደ መቃብር የወረደበት ሰዓት ነው ኒቆዲሞስ እና ዮሴፍ ገንዘው የቀበሩበት ሰዓት ነው።", 18, 0));
        
        // 6. ንዋም
        prayers.add(createPrayer(prefs, 6, "የንዋም ጸሎት ሰዓት ደርሷል", 
                "ወደ መኝታ ከመሄዳችን በፊት ሌሊቱን በሰላም እንዲጠብቀን ራሳችንን ለእግዚአብሔር የምንሰጥበት ሰዓት ነው። ጌታችንን የያዙበት ሰዓት ነው።", 21, 0));
        
        // 7. መንፈቀ ሌሊት
        prayers.add(createPrayer(prefs, 7, "የመንፈቀ ሌሊት ጸሎት ሰዓት ደርሷል", 
                "«በእኩለ ሌሊት አመሰግንህ ዘንድ እነሣለሁ።» (መዝ. ፻፲፰፥፷፪) — መላእክት ፈጣሪያቸውን የሚያመሰግኑበት ሰዓት ነው።", 0, 0));

        return prayers;
    }

    public static void savePrayerTime(Context context, int prayerId, int hour, int minute) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
             .putInt("prayer_hour_" + prayerId, hour)
             .putInt("prayer_min_" + prayerId, minute)
             .apply();
    }

    public static void savePrayerState(Context context, int prayerId, boolean isEnabled) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean("prayer_" + prayerId, isEnabled).apply();
    }

    public static void resetAllPrayers(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}
package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=28,qualifiers="en-w960dp-h540dp-land-television-xhdpi")
public class PanoramaDateTest {
    private static final LocalDate DATE=LocalDate.of(2024,1,1);

    @Test public void russianWeekdayAndGenitiveMonthOnEnglishTv(){
        LauncherLocale.select(RuntimeEnvironment.getApplication(),"ru");
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            assertEquals("Понедельник, 1 января",ctrl.get().formatDate(DATE));
        }
    }

    @Test @Config(qualifiers="ru-w960dp-h540dp-land-television-xhdpi")
    public void englishMonthBeforeDayOnRussianTv(){
        LauncherLocale.select(RuntimeEnvironment.getApplication(),"en");
        try(var ctrl=Robolectric.buildActivity(PanoramaActivity.class).setup()){
            assertEquals("Monday, January 1",ctrl.get().formatDate(DATE));
        }
    }
}

package com.itq.fixitq;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MapaIncidenciasActivityTest {

    // Regla que abre MapaIncidenciasActivity antes de ejecutar la prueba
    @Rule
    public ActivityScenarioRule<MapaIncidenciasActivity> activityRule =
            new ActivityScenarioRule<>(MapaIncidenciasActivity.class);

    @Test
    public void mapaView_seMuestraEnPantalla() {
        // Verificar que la vista del mapa esté visible en pantalla
        onView(withId(R.id.mapView)).check(matches(isDisplayed()));
    }
}
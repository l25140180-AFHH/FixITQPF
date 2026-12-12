package com.itq.fixitq;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CampusUtilsTest {

    @Test
    public void coordenadasCampusITQ_sonValidas() {
        // Verificar que las constantes del campus no estén en cero
        assertNotEquals(0.0, CampusUtils.ITQ_LAT, 0.0001);
        assertNotEquals(0.0, CampusUtils.ITQ_LNG, 0.0001);

        // Verificar rangos aproximados de latitud y longitud en Querétaro
        assertTrue(CampusUtils.ITQ_LAT > 20.0 && CampusUtils.ITQ_LAT < 21.5);
        assertTrue(CampusUtils.ITQ_LNG < -99.5 && CampusUtils.ITQ_LNG > -101.0);
    }
}
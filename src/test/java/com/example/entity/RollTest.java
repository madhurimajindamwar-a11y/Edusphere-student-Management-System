package com.example.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RollTest {
    @Test void matchLateralEntry() {
        String prefixes = "24EG1,25EG1,25EG504";
        for (String roll : new String[]{"25eg504h10","25EG504A01","25EG504Z99"})
            assertEquals("R24", Student.resolveCurriculum(roll, prefixes, ""));
        for (String roll : new String[]{"25EG505H10","25EG504110","25EG504HA0","23EG504H10","25EG504H1"})
            assertEquals("UNKNOWN", Student.resolveCurriculum(roll, prefixes, ""));
    }
}

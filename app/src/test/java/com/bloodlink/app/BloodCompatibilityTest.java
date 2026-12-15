package com.bloodlink.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.bloodlink.app.utils.BloodCompatibility;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/**
 * Unit tests verifying ABO/Rh blood group transfusion compatibility rules.
 */
public class BloodCompatibilityTest {

    @Test
    public void oNegativeCanDonateToAllGroups() {
        for (String recipient : Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")) {
            assertTrue("O- should donate to " + recipient,
                    BloodCompatibility.canDonate("O-", recipient));
        }
    }

    @Test
    public void abPositiveCanReceiveFromAllGroups() {
        List<String> compatible = BloodCompatibility.getCompatibleDonors("AB+");
        assertEquals(8, compatible.size());
        for (String donor : Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")) {
            assertTrue(BloodCompatibility.canDonate(donor, "AB+"));
        }
    }

    @Test
    public void oNegativeCanOnlyReceiveFromONegative() {
        List<String> compatible = BloodCompatibility.getCompatibleDonors("O-");
        assertEquals(1, compatible.size());
        assertTrue(BloodCompatibility.canDonate("O-", "O-"));
        assertFalse(BloodCompatibility.canDonate("O+", "O-"));
        assertFalse(BloodCompatibility.canDonate("A-", "O-"));
    }

    @Test
    public void specificGroupChecks() {
        assertTrue(BloodCompatibility.canDonate("A-", "A+"));
        assertTrue(BloodCompatibility.canDonate("O+", "B+"));
        assertFalse(BloodCompatibility.canDonate("B+", "A+"));
        assertFalse(BloodCompatibility.canDonate("A+", "AB-"));
        assertTrue(BloodCompatibility.canDonate("B-", "AB-"));
    }
}

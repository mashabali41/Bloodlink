package com.bloodlink.app.utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Encapsulates ABO/Rh red-blood-cell transfusion compatibility rules.
 */
public final class BloodCompatibility {

    private static final Map<String, List<String>> COMPATIBLE_DONORS = new HashMap<>();

    static {
        COMPATIBLE_DONORS.put("A+", Arrays.asList("A+", "A-", "O+", "O-"));
        COMPATIBLE_DONORS.put("A-", Arrays.asList("A-", "O-"));
        COMPATIBLE_DONORS.put("B+", Arrays.asList("B+", "B-", "O+", "O-"));
        COMPATIBLE_DONORS.put("B-", Arrays.asList("B-", "O-"));
        COMPATIBLE_DONORS.put("AB+", Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"));
        COMPATIBLE_DONORS.put("AB-", Arrays.asList("AB-", "A-", "B-", "O-"));
        COMPATIBLE_DONORS.put("O+", Arrays.asList("O+", "O-"));
        COMPATIBLE_DONORS.put("O-", Collections.singletonList("O-"));
    }

    private BloodCompatibility() {
    }

    /**
     * Returns true if a donor with {@code donorGroup} can safely donate to {@code recipientGroup}.
     */
    public static boolean canDonate(String donorGroup, String recipientGroup) {
        if (donorGroup == null || recipientGroup == null) {
            return false;
        }
        String normalizedDonor = donorGroup.trim().toUpperCase(Locale.US);
        String normalizedRecipient = recipientGroup.trim().toUpperCase(Locale.US);
        List<String> allowed = COMPATIBLE_DONORS.get(normalizedRecipient);
        return allowed != null && allowed.contains(normalizedDonor);
    }

    /**
     * Returns an unmodifiable list of donor blood groups compatible with {@code recipientGroup}.
     */
    public static List<String> getCompatibleDonors(String recipientGroup) {
        if (recipientGroup == null) {
            return Collections.emptyList();
        }
        List<String> list = COMPATIBLE_DONORS.get(recipientGroup.trim().toUpperCase(Locale.US));
        return list != null ? Collections.unmodifiableList(list) : Collections.emptyList();
    }
}

package net.daveyx0.primitivemobs.util;

import java.util.function.BooleanSupplier;

/**
 * Safe common-side indirection for client-only checks (populated during client mod setup).
 */
public final class PMClientHooks {
    public static volatile BooleanSupplier shiftDownCheck = () -> false;

    private PMClientHooks() {}

    public static boolean isShiftDown() {
        return shiftDownCheck.getAsBoolean();
    }
}

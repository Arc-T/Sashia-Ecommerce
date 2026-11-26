package com.sashia.ecommerce.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public enum CurrencyCode {

    IRR(2, 0, RoundingMode.HALF_UP),
    USD(2, 2, RoundingMode.HALF_UP);

    private final int scale;
    private final int minorUnitScale;
    private final RoundingMode roundingMode;

    CurrencyCode(int scale, int minorUnitScale, RoundingMode roundingMode) {
        this.scale = scale;
        this.minorUnitScale = minorUnitScale;
        this.roundingMode = roundingMode;
    }

    public int scale() {
        return scale;
    }

    public int minorUnitScale() {
        return minorUnitScale;
    }

    public RoundingMode roundingMode() {
        return roundingMode;
    }

    public BigDecimal round(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO.setScale(scale, roundingMode);
        }
        return amount.setScale(scale, roundingMode);
    }

    public long toMinorUnits(BigDecimal amount) {
        if (amount == null) {
            return 0L;
        }
        return amount.movePointRight(minorUnitScale)
                .setScale(0, roundingMode)
                .longValueExact();
    }

    public BigDecimal fromMinorUnits(long minorUnits) {
        return BigDecimal.valueOf(minorUnits)
                .movePointLeft(minorUnitScale)
                .setScale(scale, roundingMode);
    }

}

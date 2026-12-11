package com.example.hydrohome;

/**
 * PriceCalculator - all pricing rules for HydroHome Delivery in one place.
 * Kept separate from the screen code so it is easy to explain and to test.
 *
 * Total = (bottle price x quantity) + delivery fee
 *   - Standard delivery: 1.000 OMR, FREE when quantity is 10 or more
 *   - Express delivery:  2.000 OMR (always charged)
 */
public final class PriceCalculator {

    // Product list and prices
    public static final String[] SIZES = {
            "5 Gallon Bottle (19L)",
            "1.5L Pack (6 bottles)",
            "500ml Pack (12 bottles)"
    };
    public static final double[] PRICES = {1.000, 0.700, 0.800};

    public static final String STANDARD = "Standard";
    public static final String EXPRESS = "Express";

    public static final double STANDARD_FEE = 1.000;
    public static final double EXPRESS_FEE = 2.000;
    public static final int FREE_DELIVERY_QTY = 10;

    private PriceCalculator() { }

    // Price of the water
    public static double subtotal(int sizeIndex, int qty) {
        return PRICES[sizeIndex] * qty;
    }

    // Delivery fee
    public static double deliveryFee(int qty, boolean express) {
        if (express) return EXPRESS_FEE;
        return qty >= FREE_DELIVERY_QTY ? 0 : STANDARD_FEE;
    }

    // Final amount to pay
    public static double total(int sizeIndex, int qty, boolean express) {
        return subtotal(sizeIndex, qty) + deliveryFee(qty, express);
    }
}

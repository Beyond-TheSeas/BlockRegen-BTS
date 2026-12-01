package nl.aurorion.blockregen.util;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ItemsTests {

    @Test
    public void doesNotChangeDropsWithoutFortune() {
        assertEquals(4, Items.applyMMOItemsFortune(4, 0, new Random(1)));
    }

    @Test
    public void appliesTheExpectedAverageForEachFortuneLevel() {
        assertEquals(4.6D, averageAmount(4, 1), 0.01D);
        assertEquals(5.2D, averageAmount(4, 2), 0.01D);
    }

    private double averageAmount(int amount, int fortuneLevel) {
        Random random = new Random(1);
        int attempts = 100_000;
        long total = 0;

        for (int i = 0; i < attempts; i++) {
            total += Items.applyMMOItemsFortune(amount, fortuneLevel, random);
        }

        return (double) total / attempts;
    }
}

package vn.edu.itdlu.a1610207.calculator;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import vn.edu.itdlu.a1610207.calculator.Core.CoreFunctions;
import vn.edu.itdlu.a1610207.calculator.Core.CurrencyService;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CoreFunctionsTest {

    private final CoreFunctions fn = new CoreFunctions();

    @Test
    public void lengthAndEnergyAccuracy() {
        // 1 mile = 1609.344 m
        int mileId = fn.findIndexInArray(fn.Length, "Miles");
        int meterId = fn.findIndexInArray(fn.Length, "Meters");
        assertEquals(1609.344, Double.parseDouble(fn.otherConverter(fn.Length, mileId, 1, meterId).toString()), 1e-6);

        // 1 yard = 0.9144 m
        int yardId = fn.findIndexInArray(fn.Length, "Yards");
        assertEquals(0.9144, Double.parseDouble(fn.otherConverter(fn.Length, yardId, 1, meterId).toString()), 1e-6);

        // 1 Food calorie = 1000 Thermal calories
        int thermalId = fn.findIndexInArray(fn.Energy, "Thermal calories");
        int foodId = fn.findIndexInArray(fn.Energy, "Food calories");
        assertEquals("1000", fn.otherConverter(fn.Energy, foodId, 1, thermalId).toString());
    }

    @Test
    public void dataConverterPowersOfTwoAndTen() {
        // Previously crashed with ClassCastException and parsed 2^20 as 10^20
        int mibId = fn.findIndexInArray(fn.Data, "Mebibytes");
        int kibId = fn.findIndexInArray(fn.Data, "Kibibytes");
        assertEquals("1024", fn.otherConverter(fn.Data, mibId, 1, kibId).toString());

        int mbId = fn.findIndexInArray(fn.Data, "Megabytes");
        int kbId = fn.findIndexInArray(fn.Data, "Kilobytes");
        assertEquals("1000", fn.otherConverter(fn.Data, mbId, 1, kbId).toString());

        int gibId = fn.findIndexInArray(fn.Data, "Gibibytes");
        assertEquals("1024", fn.otherConverter(fn.Data, gibId, 1, mibId).toString());
    }

    @Test
    public void temperatureConverterBothDirections() {
        // 0 C -> 32 F, 273.15 K
        assertEquals("32", fn.temperatureConverter(0, 0, 1).toString());
        assertEquals("273.15", fn.temperatureConverter(0, 0, 2).toString());

        // 212 F -> 100 C, 373.15 K
        assertEquals("100", fn.temperatureConverter(1, 212, 0).toString());
        assertEquals("373.15", fn.temperatureConverter(1, 212, 2).toString());

        // 0 K -> -273.15 C
        assertEquals("-273.15", fn.temperatureConverter(2, 0, 0).toString());
    }

    @Test
    public void angleConverter() {
        int degId = fn.findIndexInArray(fn.Angle, "Degrees");
        int radId = fn.findIndexInArray(fn.Angle, "Radians");
        assertEquals(Math.PI, Double.parseDouble(fn.otherConverter(fn.Angle, degId, 180, radId).toString()), 1e-9);
    }

    @Test
    public void baseConversionsAndBitRotations() {
        assertEquals("FF", fn.convertFromBaseToBase("255", 10, 16));
        assertEquals("11111111", fn.convertFromBaseToBase("255", 10, 2));
        assertEquals("FFFFFFFFFFFFFFFF", fn.convertFromBaseToBase("-1", 10, 16));
        assertEquals("2", fn.rotateLeft("1", 10));
        assertEquals("1", fn.rotateRight("2", 10));
    }

    @Test
    public void dateCalculations() {
        assertEquals("Same day", fn.different("15/12/2026", "15/12/2026"));

        String diff = fn.different("01/01/2024", "01/01/2025");
        assertNotNull(diff);
        assertTrue(diff.contains("1 year"));
        assertTrue(diff.contains("366 days total")); // 2024 is leap year

        // Order-independent
        assertEquals(diff, fn.different("01/01/2025", "01/01/2024"));

        Map<Character, Integer> delta = new HashMap<>();
        delta.put('y', 1);
        delta.put('m', 2);
        delta.put('d', 3);
        assertEquals("04/03/2025", fn.changeDay("01/01/2024", delta, '+'));
        assertEquals("01/01/2024", fn.changeDay("04/03/2025", delta, '-'));
    }

    @Test
    public void offlineCurrencyFallback() {
        Double usdToVnd = CurrencyService.getOfflineFallbackRate("USD", "VND");
        assertNotNull(usdToVnd);
        assertEquals(25400.0, usdToVnd, 1e-6);
        assertEquals(1.0, CurrencyService.getOfflineFallbackRate("EUR", "EUR"), 1e-9);
    }
}

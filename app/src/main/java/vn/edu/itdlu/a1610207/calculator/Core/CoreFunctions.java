package vn.edu.itdlu.a1610207.calculator.Core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

/**
 * Core mathematical, date, base-conversion, and unit-conversion functions.
 */
public class CoreFunctions {
    private static final String DATE_FORMAT = "dd/MM/yyyy";
    private static final long MAX_FORMAT_INTEGER = 1_000_000_000_000_000L;

    /**
     * Volume converter (base unit: Cubic meters)
     */
    public String[] Volume = new String[]{
            "Milliliters", "10^-6",
            "Cubic centimeters", "10^-6",
            "Liters", "10^-3",
            "Cubic meters", "1",
            "Cubic inches", "0.000016387064",
            "Cubic feet", "0.0283168466",
            "Cubic yards", "0.764554858"
    };

    /**
     * Length converter (base unit: Meters)
     */
    public String[] Length = new String[]{
            "Nanometers", "10^-9",
            "Microns", "10^-6",
            "Millimeters", "10^-3",
            "Centimeters", "10^-2",
            "Meters", "1",
            "Kilometers", "10^3",
            "Inches", "0.0254",
            "Feet", "0.3048",
            "Yards", "0.9144",
            "Miles", "1609.344"
    };

    /**
     * Mass converter (base unit: Kilograms)
     */
    public String[] Weight_Mass = new String[]{
            "Carats", "0.0002",
            "Milligrams", "10^-6",
            "Centigrams", "10^-5",
            "Decigrams", "10^-4",
            "Grams", "10^-3",
            "Dekagrams", "10^-2",
            "Hectograms", "10^-1",
            "Kilograms", "1",
            "Ounces", "0.0283495231",
            "Pounds", "0.45359237"
    };

    /**
     * Temperature converter
     */
    public String[] Temperature = new String[]{"Celsius", "Fahrenheit", "Kelvin"};

    /**
     * Energy converter (base unit: Joules)
     */
    public String[] Energy = new String[]{
            "Electron volts", "1.60217662×10^-19",
            "Joules", "1",
            "Kilojoules", "1000",
            "Thermal calories", "4.184",
            "Food calories", "4184",
            "Foot-pounds", "1.35581795"
    };

    /**
     * Data converter (base unit: Bits)
     */
    public String[] Data = new String[]{
            "Bits", "1", "Bytes", "8",
            "Kilobits", "1000", "Kibibits", "1024", "Kilobytes", "8000", "Kibibytes", "8192",
            "Megabits", "10^6", "Mebibits", "2^20", "Megabytes", "8×10^6", "Mebibytes", "8×2^20",
            "Gigabits", "10^9", "Gibibits", "2^30", "Gigabytes", "8×10^9", "Gibibytes", "8×2^30",
            "Terabits", "10^12", "Tebibits", "2^40", "Terabytes", "8×10^12", "Tebibytes", "8×2^40",
            "Petabits", "10^15", "Pebibits", "2^50", "Petabytes", "8×10^15", "Pebibytes", "8×2^50",
            "Exabits", "10^18", "Exbibits", "2^60", "Exabytes", "8×10^18", "Exbibytes", "8×2^60",
            "Zettabits", "10^21", "Zebibits", "2^70", "Zettabytes", "8×10^21", "Zebibytes", "8×2^70",
            "Yottabits", "10^24", "Yobibits", "2^80", "Yottabytes", "8×10^24", "Yobibytes", "8×2^80"
    };

    /**
     * Area converter (base unit: Square meters)
     */
    public String[] Area = new String[]{
            "Square millimeters", "10^-6",
            "Square centimeters", "0.0001",
            "Square meters", "1",
            "Hectares", "10^4",
            "Square kilometers", "10^6",
            "Square inches", "0.00064516",
            "Square feet", "0.09290304",
            "Square yards", "0.83612736",
            "Acres", "4046.85642",
            "Square miles", "2589988.11"
    };

    /**
     * Speed converter (base unit: Meters per second)
     */
    public String[] Speed = new String[]{
            "Centimeters per second", "0.01",
            "Meters per second", "1",
            "Kilometers per hour", "0.277777778",
            "Feet per second", "0.3048",
            "Miles per hour", "0.44704",
            "Knots", "0.514444444",
            "Mach", "340.29"
    };

    /**
     * Time converter (base unit: Seconds)
     */
    public String[] Time = new String[]{
            "Microseconds", "10^-6",
            "Milliseconds", "0.001",
            "Seconds", "1",
            "Minutes", "60",
            "Hours", "3600",
            "Days", "86400",
            "Weeks", "604800",
            "Years", "31556926"
    };

    /**
     * Power converter (base unit: Watts)
     */
    public String[] Power = new String[]{
            "Watts", "1",
            "Kilowatts", "1000",
            "Horsepower (US)", "745.699872",
            "Foot-pounds/minute", "0.0225969658",
            "BTUs/minute", "17.5842642"
    };

    /**
     * Pressure converter (base unit: Pascals)
     */
    public String[] Pressure = new String[]{
            "Atmospheres", "101325",
            "Bars", "10^5",
            "Kilopascals", "10^3",
            "Millimeters of mercury", "133.322368",
            "Pascals", "1",
            "Pounds per square inch", "6894.75729"
    };

    /**
     * Angle converter (base unit: Radians)
     */
    public String[] Angle = new String[]{
            "Degrees", "pi/180",
            "Radians", "1",
            "Gradians", "pi/200"
    };

    /**
     * List of world currencies
     */
    public String[] Currency = new String[]{
            "AFN ؋", "ALL Lek", "AMD", "ANG ƒ", "AOA", "ARS $", "AUD $", "AWG ƒ", "AZN \u20BC", "BAM KM", "BBD $", "BDT",
            "BGN лв", "BHD", "BIF", "BND $", "BOB $b", "BRL R$", "BSD $", "BTC", "BTN", "BWP P", "BYN Br",
            "BYR", "BZD BZ$", "CAD $", "CDF", "CHF CHF", "CLP $", "CNY ¥", "COP $", "CRC ₡", "CUP ₱", "CVE",
            "CZK Kč", "DJF", "DKK kr", "DOP RD$", "DZD", "EGP £", "ERN", "ETB", "EUR €", "FJD $", "FKP £",
            "GBP £", "GEL", "GHS ¢", "GIP £", "GMD", "GNF", "GTQ Q", "GYD $", "HKD $", "HNL L", "HRK kn",
            "HTG", "HUF Ft", "IDR Rp", "ILS ₪", "INR ₹", "IQD", "IRR ﷼", "ISK kr", "JMD J$", "JOD", "JPY ¥",
            "KES", "KGS лв", "KHR ៛", "KMF", "KPW ₩", "KRW ₩", "KWD", "KYD $", "KZT лв", "LAK ₭", "LBP £",
            "LKR ₨", "LRD $", "LSL", "LVL", "LYD", "MAD", "MDL", "MGA", "MKD ден", "MMK", "MNT ₮",
            "MOP", "MRO", "MUR ₨", "MVR", "MWK", "MXN $", "MYR RM", "MZN MT", "NAD $", "NGN ₦", "NIO C$",
            "NOK kr", "NPR ₨", "NZD $", "OMR ﷼", "PAB B/.", "PEN S/.", "PGK", "PHP ₱", "PKR ₨", "PLN zł", "PYG Gs",
            "QAR ﷼", "RON lei", "RSD Дин.", "RUB \u20BD", "RWF", "SAR ﷼", "SBD $", "SCR ₨", "SDG", "SEK kr", "SGD $",
            "SHP £", "SLL", "SOS S", "SRD $", "STD", "SYP £", "SZL", "THB ฿", "TJS", "TMT", "TND",
            "TOP", "TRY ₺", "TTD TT$", "TWD NT$", "TZS", "UAH ₴", "UGX", "USD $", "UYU $U", "UZS лв", "VEF Bs",
            "VND ₫", "VUV", "WST", "XAF", "XCD $", "XDR", "XOF", "XPF", "YER ﷼", "ZAR R", "ZMW"
    };

    /************************************** Calculator **************************************/

    public Object pow(double x, double y) {
        return fixType(Math.pow(x, y));
    }

    public Object percentage(double n) {
        return fixType(n / 100.0);
    }

    public double pi() {
        return format(Math.PI);
    }

    public double e() {
        return Math.E;
    }

    /**
     * Computes {@code n!} for non-negative integers up to 170.
     */
    public static double factorial(double n) {
        if (Double.isNaN(n) || Double.isInfinite(n) || n < 0 || n != Math.rint(n)) {
            throw new IllegalArgumentException("Factorial is only defined for non-negative integers");
        }
        if (n > 170) {
            throw new ArithmeticException("Factorial overflow");
        }
        double result = 1.0;
        for (int i = 2; i <= (int) n; i++) {
            result *= i;
        }
        return result;
    }

    /**
     * Converts decimal degrees (e.g. 12.5) to DMS format (e.g. 12.3000 for 12°30'00").
     */
    public static double toDms(double decimalDegrees) {
        double sign = decimalDegrees < 0 ? -1.0 : 1.0;
        double absVal = Math.abs(decimalDegrees);
        int deg = (int) Math.floor(absVal);
        double remMin = (absVal - deg) * 60.0;
        int min = (int) Math.floor(remMin + 1e-12);
        double sec = (remMin - min) * 60.0;
        if (sec >= 60.0 - 1e-9) {
            sec = 0.0;
            min++;
        }
        if (min >= 60) {
            min -= 60;
            deg++;
        }
        return sign * (deg + min / 100.0 + sec / 10000.0);
    }

    /**
     * Converts DMS representation (e.g. 12.30 for 12°30') back to decimal degrees (12.5).
     */
    public static double fromDms(double dms) {
        double sign = dms < 0 ? -1.0 : 1.0;
        double absVal = Math.abs(dms);
        int deg = (int) Math.floor(absVal);
        double frac = (absVal - deg) * 100.0;
        int min = (int) Math.floor(frac + 1e-12);
        double sec = (frac - min) * 100.0;
        return sign * (deg + min / 60.0 + sec / 3600.0);
    }

    /**
     * Parses a number string in the given radix, supporting 64-bit unsigned hex/oct/bin values.
     */
    public long parseLongInBase(String input, int base) {
        String cleaned = input == null ? "0" : input.trim();
        if (cleaned.isEmpty()) {
            return 0L;
        }
        if (base == 10) {
            return Long.parseLong(cleaned, 10);
        }
        return Long.parseUnsignedLong(cleaned, base);
    }

    /**
     * Formats a 64-bit integer into the given radix (two's complement unsigned for base 2/8/16).
     */
    public String formatLongInBase(long value, int base) {
        switch (base) {
            case 16:
                return Long.toHexString(value).toUpperCase(Locale.US);
            case 8:
                return Long.toOctalString(value);
            case 2:
                return Long.toBinaryString(value);
            default:
                return Long.toString(value, 10);
        }
    }

    /**
     * Rotate left the specified 64-bit integer value by 1 bit.
     */
    public String rotateLeft(String input, int currentBase) {
        long n = parseLongInBase(input, currentBase);
        return formatLongInBase(Long.rotateLeft(n, 1), currentBase);
    }

    /**
     * Rotate right the specified 64-bit integer value by 1 bit.
     */
    public String rotateRight(String input, int currentBase) {
        long n = parseLongInBase(input, currentBase);
        return formatLongInBase(Long.rotateRight(n, 1), currentBase);
    }

    /**
     * Convert from one base to another (supports negative decimal and 64-bit unsigned hex/oct/bin).
     */
    public String convertFromBaseToBase(String str, int fromBase, int toBase) {
        long value = parseLongInBase(str, fromBase);
        return formatLongInBase(value, toBase);
    }

    /************************************** Date Calculation **************************************/

    /**
     * Calculates the calendar difference and total days between two {@code dd/MM/yyyy} dates.
     */
    public String different(String start, String end) {
        SimpleDateFormat sdf = createDateFormat();
        try {
            Date d1 = sdf.parse(start);
            Date d2 = sdf.parse(end);
            if (d1 == null || d2 == null) {
                return null;
            }
            Calendar c1 = toCalendar(d1);
            Calendar c2 = toCalendar(d2);

            if (c1.equals(c2)) {
                return "Same day";
            }
            if (c1.after(c2)) {
                Calendar tmp = c1;
                c1 = c2;
                c2 = tmp;
            }

            long totalDays = Math.round((c2.getTimeInMillis() - c1.getTimeInMillis()) / 86_400_000.0);

            int years = c2.get(Calendar.YEAR) - c1.get(Calendar.YEAR);
            int months = c2.get(Calendar.MONTH) - c1.get(Calendar.MONTH);
            int days = c2.get(Calendar.DAY_OF_MONTH) - c1.get(Calendar.DAY_OF_MONTH);

            if (days < 0) {
                months--;
                Calendar prevMonth = (Calendar) c2.clone();
                prevMonth.add(Calendar.MONTH, -1);
                days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH);
            }
            if (months < 0) {
                years--;
                months += 12;
            }

            return formatPlural(years, "year") + ", "
                    + formatPlural(months, "month") + ", "
                    + formatPlural(days, "day")
                    + " (" + formatPlural(totalDays, "day") + " total)";
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * Adds or subtracts years, months, and days from {@code date1}.
     */
    public String changeDay(String date1, Map<Character, Integer> change, char c) {
        if (change == null) {
            return null;
        }
        SimpleDateFormat sdf = createDateFormat();
        try {
            Date parsed = sdf.parse(date1);
            if (parsed == null) {
                return null;
            }
            Calendar cal = toCalendar(parsed);
            int sign = (c == '-') ? -1 : 1;
            int years = change.containsKey('y') && change.get('y') != null ? change.get('y') : 0;
            int months = change.containsKey('m') && change.get('m') != null ? change.get('m') : 0;
            int days = change.containsKey('d') && change.get('d') != null ? change.get('d') : 0;

            cal.add(Calendar.YEAR, sign * years);
            cal.add(Calendar.MONTH, sign * months);
            cal.add(Calendar.DAY_OF_MONTH, sign * days);
            return sdf.format(cal.getTime());
        } catch (ParseException e) {
            return null;
        }
    }

    private SimpleDateFormat createDateFormat() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.US);
        sdf.setLenient(false);
        return sdf;
    }

    private Calendar toCalendar(Date date) {
        Calendar cal = Calendar.getInstance(Locale.US);
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    private String formatPlural(long value, String unit) {
        return value + " " + unit + (value == 1 ? "" : "s");
    }

    /************************************** Converter & Formatting **************************************/

    /**
     * Normalizes a double into either a {@link Long} (when exact integer) or formatted {@link Double}.
     */
    public Object fixType(double value) {
        if (Double.isNaN(value)) {
            return Double.NaN;
        }
        if (Double.isInfinite(value)) {
            return value;
        }
        if (value == 0.0) {
            return 0L;
        }
        if (Math.abs(value) < MAX_FORMAT_INTEGER && value == Math.rint(value)) {
            return (long) value;
        }
        double formatted = format(value);
        if (Math.abs(formatted) < MAX_FORMAT_INTEGER && formatted == Math.rint(formatted)) {
            return (long) formatted;
        }
        return formatted;
    }

    /**
     * Formats a double cleanly into a string for display.
     */
    public String formatDisplay(double value) {
        if (Double.isNaN(value)) {
            return "Error";
        }
        if (Double.isInfinite(value)) {
            return value > 0 ? "Infinity" : "-Infinity";
        }
        if (value == 0.0) {
            return "0";
        }
        double abs = Math.abs(value);
        if (abs >= 1e12 || abs < 1e-8) {
            BigDecimal bd = BigDecimal.valueOf(value).stripTrailingZeros();
            return bd.toString();
        }
        Object fixed = fixType(value);
        if (fixed instanceof Long) {
            return fixed.toString();
        }
        return BigDecimal.valueOf((Double) fixed).stripTrailingZeros().toPlainString();
    }

    /**
     * Rounds a double up to 10 decimal places while preserving very small non-zero magnitudes.
     */
    public double format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value == 0.0) {
            return value == 0.0 ? 0.0 : value;
        }
        if (Math.abs(value) < 1e-9 || Math.abs(value) >= 1e15) {
            return value;
        }
        return BigDecimal.valueOf(value)
                .setScale(10, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /**
     * Parses unit factor strings such as {@code "10^-6"}, {@code "2^20"}, {@code "8×2^30"},
     * or {@code "pi/180"} into a numeric factor.
     */
    public Object parseString(String string) {
        if (string == null || string.trim().isEmpty()) {
            return null;
        }
        try {
            String s = string.trim();
            if (s.contains("^")) {
                if (s.contains("×")) {
                    String[] mulParts = s.split("×");
                    double multiplier = Double.parseDouble(mulParts[0]);
                    String[] powParts = mulParts[1].split("\\^");
                    double base = Double.parseDouble(powParts[0]);
                    double exponent = Double.parseDouble(powParts[1]);
                    return multiplier * Math.pow(base, exponent);
                } else {
                    String[] powParts = s.split("\\^");
                    double base = Double.parseDouble(powParts[0]);
                    double exponent = Double.parseDouble(powParts[1]);
                    return Math.pow(base, exponent);
                }
            } else if (s.contains("/")) {
                String[] temp = s.split("/");
                double numerator = "pi".equalsIgnoreCase(temp[0].trim())
                        ? Math.PI
                        : Double.parseDouble(temp[0].trim());
                double denominator = Double.parseDouble(temp[1].trim());
                return numerator / denominator;
            } else {
                return Double.parseDouble(s);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            return null;
        }
    }

    /**
     * Converts a string to double, returning {@code 0} when empty or invalid.
     */
    public double convertToDouble(String str) {
        if (str == null) {
            return 0;
        }
        String trimmed = str.trim();
        if (trimmed.isEmpty() || ".".equals(trimmed) || "-".equals(trimmed)) {
            return 0;
        }
        try {
            return Double.parseDouble(trimmed);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Converts temperatures between Celsius (0), Fahrenheit (1), and Kelvin (2).
     */
    public Object temperatureConverter(int id1, Object value, int id2) {
        double val = Double.parseDouble(String.valueOf(value));
        double result;
        if (id1 == id2) {
            result = val;
        } else if (id1 == 0) {
            result = (id2 == 1) ? (9d / 5d * val + 32d) : (val + 273.15d);
        } else if (id1 == 1) {
            result = (id2 == 0) ? (5d / 9d * (val - 32d)) : (5d / 9d * (val - 32d) + 273.15d);
        } else {
            result = (id2 == 0) ? (val - 273.15d) : (9d / 5d * (val - 273.15d) + 32d);
        }
        return fixType(result);
    }

    /**
     * Finds index of {@code text} in {@code array}, or {@code -1} if absent.
     */
    public int findIndexInArray(String[] array, String text) {
        if (array == null || text == null) {
            return -1;
        }
        for (int i = 0; i < array.length; i++) {
            if (array[i].equals(text)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Converts a numeric value from unit {@code id1} to unit {@code id2} in {@code array}.
     */
    public Object otherConverter(String[] array, int id1, Object value, int id2) {
        if (id1 < 0 || id2 < 0 || id1 + 1 >= array.length || id2 + 1 >= array.length) {
            return 0;
        }
        double inputVal = Double.parseDouble(value.toString());
        if (id1 == id2) {
            return fixType(inputVal);
        }
        Object parsed1 = parseString(array[id1 + 1]);
        Object parsed2 = parseString(array[id2 + 1]);
        if (parsed1 == null || parsed2 == null) {
            return 0;
        }
        double base1 = Double.parseDouble(parsed1.toString());
        double base2 = Double.parseDouble(parsed2.toString());
        double result = inputVal * base1 / base2;
        if (Math.abs(result) < 1e-9 && result != 0.0) {
            return result;
        }
        return fixType(result);
    }
}

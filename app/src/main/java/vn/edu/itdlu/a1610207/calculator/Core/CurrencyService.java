package vn.edu.itdlu.a1610207.calculator.Core;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fetches live currency exchange rates asynchronously, caches rates in {@link SharedPreferences},
 * and provides offline reference fallback rates when no network is available.
 */
public class CurrencyService {
    public enum Source {
        LIVE,
        CACHED,
        OFFLINE_REFERENCE
    }

    public static class ExchangeRateResult {
        public final double rate;
        public final Source source;

        public ExchangeRateResult(double rate, Source source) {
            this.rate = rate;
            this.source = source;
        }
    }

    public interface Callback {
        void onResult(ExchangeRateResult result);

        void onError(String message);
    }

    private static final String PREFS_NAME = "currency_rates_cache";
    private static final String KEY_PREFIX_RATES = "rates_";
    private static final String KEY_PREFIX_TIME = "time_";
    private static final long CACHE_TTL_MS = 30 * 60 * 1000L; // 30 minutes

    private static final Map<String, Double> USD_FALLBACK_RATES = createFallbackRates();

    private final ServiceHandler serviceHandler;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public CurrencyService() {
        this(new ServiceHandler());
    }

    public CurrencyService(ServiceHandler serviceHandler) {
        this.serviceHandler = serviceHandler;
    }

    /**
     * Fetches the exchange rate for {@code 1 fromCurrency -> toCurrency}.
     */
    public void getExchangeRate(Context context, String fromCurrency, String toCurrency, Callback callback) {
        if (fromCurrency.equals(toCurrency)) {
            callback.onResult(new ExchangeRateResult(1.0, Source.LIVE));
            return;
        }

        final Context appContext = context.getApplicationContext();
        executor.execute(() -> {
            ExchangeRateResult result = resolveRate(appContext, fromCurrency, toCurrency);
            mainHandler.post(() -> {
                if (result != null) {
                    callback.onResult(result);
                } else {
                    callback.onError("Unable to retrieve exchange rate for " + fromCurrency + " -> " + toCurrency);
                }
            });
        });
    }

    public void shutdown() {
        executor.shutdownNow();
    }

    private ExchangeRateResult resolveRate(Context context, String from, String to) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();

        // 1. Fresh cache
        Double freshCached = readRateFromCache(prefs, from, to, now, CACHE_TTL_MS);
        if (freshCached != null) {
            return new ExchangeRateResult(freshCached, Source.CACHED);
        }

        // 2. Live API if network is available
        if (isNetworkAvailable(context)) {
            Double liveRate = fetchFromOpenErApi(prefs, from, to, now);
            if (liveRate != null) {
                return new ExchangeRateResult(liveRate, Source.LIVE);
            }
            Double frankfurterRate = fetchFromFrankfurter(from, to);
            if (frankfurterRate != null) {
                return new ExchangeRateResult(frankfurterRate, Source.LIVE);
            }
        }

        // 3. Stale cache fallback
        Double staleCached = readRateFromCache(prefs, from, to, now, Long.MAX_VALUE);
        if (staleCached != null) {
            return new ExchangeRateResult(staleCached, Source.CACHED);
        }

        // 4. Offline reference table fallback (via USD cross-rate)
        Double fallbackRate = getOfflineFallbackRate(from, to);
        if (fallbackRate != null) {
            return new ExchangeRateResult(fallbackRate, Source.OFFLINE_REFERENCE);
        }
        return null;
    }

    private Double fetchFromOpenErApi(SharedPreferences prefs, String from, String to, long now) {
        String url = "https://open.er-api.com/v6/latest/" + from;
        String json = serviceHandler.makeServiceCall(url, ServiceHandler.GET);
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            JSONObject root = new JSONObject(json);
            if (!"success".equalsIgnoreCase(root.optString("result"))) {
                return null;
            }
            JSONObject rates = root.optJSONObject("rates");
            if (rates == null || !rates.has(to)) {
                return null;
            }
            prefs.edit()
                    .putString(KEY_PREFIX_RATES + from, rates.toString())
                    .putLong(KEY_PREFIX_TIME + from, now)
                    .apply();
            return rates.getDouble(to);
        } catch (JSONException e) {
            return null;
        }
    }

    private Double fetchFromFrankfurter(String from, String to) {
        String url = "https://api.frankfurter.app/latest?from=" + from + "&to=" + to;
        String json = serviceHandler.makeServiceCall(url, ServiceHandler.GET);
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            JSONObject root = new JSONObject(json);
            JSONObject rates = root.optJSONObject("rates");
            if (rates == null || !rates.has(to)) {
                return null;
            }
            return rates.getDouble(to);
        } catch (JSONException e) {
            return null;
        }
    }

    private Double readRateFromCache(SharedPreferences prefs, String from, String to, long now, long maxAgeMs) {
        long savedTime = prefs.getLong(KEY_PREFIX_TIME + from, 0L);
        if (savedTime == 0L || (now - savedTime) > maxAgeMs) {
            return null;
        }
        String cachedJson = prefs.getString(KEY_PREFIX_RATES + from, null);
        if (cachedJson == null) {
            return null;
        }
        try {
            JSONObject rates = new JSONObject(cachedJson);
            if (rates.has(to)) {
                return rates.getDouble(to);
            }
        } catch (JSONException ignored) {
        }
        return null;
    }

    /**
     * Computes an approximate offline rate via USD reference values when completely offline.
     */
    public static Double getOfflineFallbackRate(String from, String to) {
        if (from.equals(to)) {
            return 1.0;
        }
        Double fromPerUsd = USD_FALLBACK_RATES.get(from);
        Double toPerUsd = USD_FALLBACK_RATES.get(to);
        if (fromPerUsd == null || toPerUsd == null || fromPerUsd == 0.0) {
            return null;
        }
        return toPerUsd / fromPerUsd;
    }

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            return false;
        }
        NetworkInfo active = cm.getActiveNetworkInfo();
        return active != null && active.isConnected();
    }

    private static Map<String, Double> createFallbackRates() {
        Map<String, Double> m = new HashMap<>();
        m.put("USD", 1.0);
        m.put("EUR", 0.92);
        m.put("GBP", 0.79);
        m.put("JPY", 154.0);
        m.put("CNY", 7.25);
        m.put("KRW", 1380.0);
        m.put("VND", 25400.0);
        m.put("AUD", 1.54);
        m.put("CAD", 1.39);
        m.put("CHF", 0.88);
        m.put("SGD", 1.34);
        m.put("THB", 34.8);
        m.put("INR", 84.4);
        m.put("MYR", 4.45);
        m.put("IDR", 15850.0);
        m.put("PHP", 58.6);
        m.put("TWD", 32.4);
        m.put("HKD", 7.78);
        m.put("NZD", 1.69);
        m.put("SEK", 10.9);
        m.put("NOK", 11.1);
        m.put("DKK", 6.86);
        m.put("PLN", 4.08);
        m.put("RUB", 98.0);
        m.put("BRL", 5.80);
        m.put("MXN", 20.3);
        m.put("ZAR", 18.1);
        m.put("AED", 3.6725);
        m.put("SAR", 3.75);
        m.put("TRY", 34.4);
        m.put("BTC", 0.000011);
        return Collections.unmodifiableMap(m);
    }
}

package com.brightforth.wallet.services;

import com.brightforth.wallet.config.NowPaymentsConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The coins NOWPayments supports, with their names, networks and logos. The logos are fetched here and served from
 * this service, so the web app does not depend on another site allowing it to read them.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CryptoCoinService {

    public record Coin(String code, String name, String network, boolean logo) {
    }

    private record Listing(List<Coin> coins, Map<String, String> logos, Instant until) {
    }

    private static final String SITE = "https://nowpayments.io";
    private static final int MAX_LOGO_BYTES = 200_000;

    private final NowPaymentsConfig config;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .callTimeout(Duration.ofSeconds(10))
            .followRedirects(false)
            .build();
    private final JsonMapper objectMapper = JsonMapper.builder().build();
    private final Map<String, byte[]> drawings = new ConcurrentHashMap<>();
    private volatile Listing listing = new Listing(List.of(), Map.of(), Instant.EPOCH);

    /** Empty when NOWPayments is not set up or does not answer. The app then shows its own short list. */
    public List<Coin> coins() {
        return current().coins();
    }

    public Optional<byte[]> logo(String code) {
        String key = code.toLowerCase(Locale.ROOT);
        byte[] kept = drawings.get(key);
        if (kept != null) return Optional.of(kept);
        // Only addresses that came from the listing are ever fetched.
        String url = current().logos().get(key);
        if (url == null) return Optional.empty();
        try (Response response = httpClient.newCall(new Request.Builder().url(url).build()).execute()) {
            if (!response.isSuccessful() || response.body() == null) return Optional.empty();
            byte[] bytes = response.peekBody(MAX_LOGO_BYTES + 1L).bytes();
            String text = new String(bytes, StandardCharsets.UTF_8).toLowerCase(Locale.ROOT);
            if (bytes.length > MAX_LOGO_BYTES || !text.contains("<svg") || text.contains("<script")) return Optional.empty();
            drawings.put(key, bytes);
            return Optional.of(bytes);
        } catch (Exception e) {
            log.warn("Could not fetch the logo of {}: {}", key, e.getMessage());
            return Optional.empty();
        }
    }

    private synchronized Listing current() {
        if (Instant.now().isBefore(listing.until())) return listing;
        List<Coin> coins = new ArrayList<>();
        Map<String, String> logos = new HashMap<>();
        if (config.getApiKey() != null && !config.getApiKey().isBlank() && config.getBaseUrl() != null) {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/v1/full-currencies")
                    .addHeader("x-api-key", config.getApiKey())
                    .build();
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    for (JsonNode node : objectMapper.readTree(response.body().string()).path("currencies")) {
                        String code = node.path("code").asString("").toLowerCase(Locale.ROOT);
                        if (!code.matches("[a-z0-9]{2,20}") || !node.path("enable").asBoolean(true)) continue;
                        String logo = address(node.path("logo_url").asString(""));
                        if (logo != null) logos.put(code, logo);
                        coins.add(new Coin(code, node.path("name").asString(code),
                                node.path("network").asString(""), logo != null));
                    }
                } else {
                    log.warn("NOWPayments did not list its coins: status={}", response.code());
                }
            } catch (Exception e) {
                log.warn("Could not list the NOWPayments coins: {}", e.getMessage());
            }
        }
        if (!coins.isEmpty()) {
            listing = new Listing(List.copyOf(coins), Map.copyOf(logos), Instant.now().plus(Duration.ofHours(6)));
        } else {
            // Keep what is already known and ask again shortly.
            listing = new Listing(listing.coins(), listing.logos(), Instant.now().plus(Duration.ofMinutes(5)));
        }
        return listing;
    }

    private static String address(String value) {
        if (value.startsWith("/images/")) return SITE + value;
        return value.startsWith(SITE + "/") ? value : null;
    }
}

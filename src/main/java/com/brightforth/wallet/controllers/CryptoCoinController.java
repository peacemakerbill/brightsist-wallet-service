package com.brightforth.wallet.controllers;

import com.brightforth.wallet.models.dto.ApiResponse;
import com.brightforth.wallet.services.CryptoCoinService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

/** The coins a person can pick for crypto deposits and withdrawals. */
@RestController
@RequestMapping("/api/v1/wallet/crypto")
@RequiredArgsConstructor
public class CryptoCoinController {

    private final CryptoCoinService coins;

    @GetMapping("/coins")
    public ResponseEntity<ApiResponse<List<CryptoCoinService.Coin>>> list() {
        return ResponseEntity.ok(ApiResponse.success("Coins", coins.coins()));
    }

    /** Public, because it is only a picture. */
    @GetMapping("/logos/{code}")
    public ResponseEntity<byte[]> logo(@PathVariable String code) {
        return coins.logo(code)
                .map(svg -> ResponseEntity.ok()
                        .contentType(MediaType.valueOf("image/svg+xml"))
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
                        // An SVG can carry code, so a browser that opens one directly may run nothing in it.
                        .header("Content-Security-Policy", "default-src 'none'; style-src 'unsafe-inline'")
                        .body(svg))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

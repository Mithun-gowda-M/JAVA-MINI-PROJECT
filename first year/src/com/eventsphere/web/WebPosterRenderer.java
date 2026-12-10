package com.eventsphere.web;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Generates warm, unmistakable, Indian entertainment-inspired inline SVG poster artwork
 * encoded as Base64 data URIs so every event card renders reliably with zero external images.
 */
public final class WebPosterRenderer {

    private WebPosterRenderer() {}

    public static String getPosterSvgDataUri(String eventType, String title) {
        String svg = switch (eventType) {
            case "Movie Screening" -> """
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 440 240">
                      <defs>
                        <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
                          <stop offset="0%" stop-color="#7f1d1d"/><stop offset="55%" stop-color="#b91c1c"/><stop offset="100%" stop-color="#f59e0b"/>
                        </linearGradient>
                      </defs>
                      <rect width="440" height="240" fill="url(#bg)"/>
                      <rect x="40" y="34" width="360" height="145" rx="14" fill="#1e1b2e" stroke="#fde68a" stroke-width="3"/>
                      <polygon points="198,82 198,132 246,107" fill="#fbbf24"/>
                      <circle cx="88" cy="175" r="34" fill="#111827" stroke="#fbbf24" stroke-width="4"/>
                      <circle cx="88" cy="175" r="10" fill="#fbbf24"/>
                      <polygon points="315,125 365,125 357,196 323,196" fill="#fef3c7" stroke="#dc2626" stroke-width="3"/>
                      <rect x="328" y="125" width="9" height="71" fill="#ef4444"/><rect x="345" y="125" width="9" height="71" fill="#ef4444"/>
                      <circle cx="332" cy="120" r="11" fill="#fde68a"/><circle cx="348" cy="118" r="12" fill="#fef08a"/>
                      <text x="24" y="218" fill="#fef3c7" font-family="Segoe UI,sans-serif" font-size="14" font-weight="800">CINEMA • IMAX / DOLBY SCREEN</text>
                    </svg>""";
            case "Drama & Theatre" -> """
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 440 240">
                      <defs>
                        <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
                          <stop offset="0%" stop-color="#4c0519"/><stop offset="60%" stop-color="#881337"/><stop offset="100%" stop-color="#d97706"/>
                        </linearGradient>
                      </defs>
                      <rect width="440" height="240" fill="url(#bg)"/>
                      <path d="M0,0 Q75,110 20,240 L0,240 Z" fill="#be123c"/>
                      <path d="M440,0 Q365,110 420,240 L440,240 Z" fill="#be123c"/>
                      <ellipse cx="220" cy="185" rx="140" ry="26" fill="#fbbf24" opacity="0.28"/>
                      <rect x="135" y="64" width="76" height="92" rx="34" fill="#fef3c7" stroke="#d97706" stroke-width="3"/>
                      <circle cx="158" cy="98" r="5" fill="#7f1d1d"/><circle cx="188" cy="98" r="5" fill="#7f1d1d"/>
                      <path d="M155,124 Q173,142 191,124" fill="none" stroke="#7f1d1d" stroke-width="4" stroke-linecap="round"/>
                      <rect x="228" y="76" width="76" height="92" rx="34" fill="#fde68a" stroke="#92400e" stroke-width="3"/>
                      <circle cx="251" cy="110" r="5" fill="#451a03"/><circle cx="281" cy="110" r="5" fill="#451a03"/>
                      <path d="M248,142 Q266,128 284,142" fill="none" stroke="#451a03" stroke-width="4" stroke-linecap="round"/>
                      <text x="24" y="218" fill="#fef3c7" font-family="Segoe UI,sans-serif" font-size="14" font-weight="800">STAGE DRAMA • ROYAL THEATRE</text>
                    </svg>""";
            case "Live Concert" -> """
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 440 240">
                      <defs>
                        <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
                          <stop offset="0%" stop-color="#7c2d12"/><stop offset="55%" stop-color="#c2410c"/><stop offset="100%" stop-color="#e11d48"/>
                        </linearGradient>
                      </defs>
                      <rect width="440" height="240" fill="url(#bg)"/>
                      <polygon points="220,10 85,240 165,240" fill="#fde68a" opacity="0.22"/>
                      <polygon points="220,10 275,240 355,240" fill="#fda4af" opacity="0.22"/>
                      <ellipse cx="145" cy="155" rx="42" ry="30" fill="#f59e0b" stroke="#fff7ed" stroke-width="3"/>
                      <rect x="130" y="138" width="30" height="34" rx="8" fill="#78350f"/>
                      <circle cx="295" cy="88" r="20" fill="#fef3c7" stroke="#f59e0b" stroke-width="3"/>
                      <rect x="289" y="108" width="12" height="72" rx="5" fill="#1f2937"/>
                      <text x="215" y="100" fill="#fef08a" font-size="38">♫</text>
                      <text x="72" y="90" fill="#fde68a" font-size="32">♪</text>
                      <text x="24" y="218" fill="#fff7ed" font-family="Segoe UI,sans-serif" font-size="14" font-weight="800">LIVE MUSIC CONCERT • ARENA</text>
                    </svg>""";
            case "Sports Match" -> """
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 440 240">
                      <defs>
                        <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
                          <stop offset="0%" stop-color="#14532d"/><stop offset="60%" stop-color="#15803d"/><stop offset="100%" stop-color="#0284c7"/>
                        </linearGradient>
                      </defs>
                      <rect width="440" height="240" fill="url(#bg)"/>
                      <ellipse cx="220" cy="160" rx="170" ry="52" fill="#22c55e" opacity="0.45" stroke="#bbf7d0" stroke-width="3"/>
                      <rect x="195" y="88" width="8" height="74" rx="2" fill="#fef3c7"/>
                      <rect x="214" y="88" width="8" height="74" rx="2" fill="#fef3c7"/>
                      <rect x="233" y="88" width="8" height="74" rx="2" fill="#fef3c7"/>
                      <rect x="193" y="84" width="50" height="6" rx="2" fill="#fbbf24"/>
                      <circle cx="308" cy="118" r="22" fill="#dc2626" stroke="#fecaca" stroke-width="3"/>
                      <text x="24" y="218" fill="#ecfdf5" font-family="Segoe UI,sans-serif" font-size="14" font-weight="800">STADIUM CRICKET DERBY</text>
                    </svg>""";
            case "Tech Conference" -> """
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 440 240">
                      <defs>
                        <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
                          <stop offset="0%" stop-color="#1e3a8a"/><stop offset="60%" stop-color="#1d4ed8"/><stop offset="100%" stop-color="#0d9488"/>
                        </linearGradient>
                      </defs>
                      <rect width="440" height="240" fill="url(#bg)"/>
                      <rect x="165" y="112" width="110" height="76" rx="10" fill="#fef3c7"/>
                      <circle cx="220" cy="68" r="24" fill="#fde68a"/>
                      <rect x="192" y="94" width="56" height="26" rx="12" fill="#f59e0b"/>
                      <circle cx="95" cy="165" r="16" fill="#93c5fd"/><circle cx="135" cy="172" r="16" fill="#bfdbfe"/>
                      <circle cx="305" cy="172" r="16" fill="#bfdbfe"/><circle cx="345" cy="165" r="16" fill="#93c5fd"/>
                      <text x="24" y="218" fill="#eff6ff" font-family="Segoe UI,sans-serif" font-size="14" font-weight="800">SUMMIT • SPEAKERS &amp; PANEL</text>
                    </svg>""";
            default -> """
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 440 240">
                      <defs>
                        <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
                          <stop offset="0%" stop-color="#78350f"/><stop offset="55%" stop-color="#b45309"/><stop offset="100%" stop-color="#ea580c"/>
                        </linearGradient>
                      </defs>
                      <rect width="440" height="240" fill="url(#bg)"/>
                      <ellipse cx="220" cy="156" rx="115" ry="26" fill="#fef3c7" opacity="0.9"/>
                      <path d="M165,135 Q220,68 275,135 Z" fill="#f97316" stroke="#fff7ed" stroke-width="3"/>
                      <circle cx="135" cy="105" r="22" fill="#fde68a"/><circle cx="305" cy="105" r="22" fill="#fed7aa"/>
                      <text x="24" y="218" fill="#fffbeb" font-family="Segoe UI,sans-serif" font-size="14" font-weight="800">HANDS-ON CREATIVE WORKSHOP</text>
                    </svg>""";
        };
        return "data:image/svg+xml;base64," + Base64.getEncoder().encodeToString(svg.getBytes(StandardCharsets.UTF_8));
    }
}

package com.eventsphere.web;

import com.eventsphere.model.ticket.Booking;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Generates a self-contained printable HTML E-Ticket pass with an embedded SVG QR matrix.
 */
public final class HtmlTicketGenerator {

    private HtmlTicketGenerator() {}

    public static File generatePass(Booking booking) throws IOException {
        File dir = new File("tickets");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File outFile = new File(dir, booking.getBookingId() + ".html");
        String svgQr = buildDeterministicQrSvg(booking.getBookingId() + "|" + booking.getCheckInToken());

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8" />
                  <title>EventSphere E-Ticket - %s</title>
                  <style>
                    body { background:#0b1120; color:#e2e8f0; font-family: 'Segoe UI', Arial, sans-serif; display:flex; justify-content:center; padding:40px; }
                    .ticket { width:720px; background:linear-gradient(135deg,#111827,#1e293b); border:1px solid #334155; border-radius:20px; overflow:hidden; box-shadow:0 24px 60px rgba(0,0,0,0.5); display:flex; }
                    .main { flex:1; padding:28px 32px; border-right:2px dashed #475569; }
                    .stub { width:210px; padding:28px 20px; background:#0f172a; display:flex; flex-direction:column; align-items:center; justify-content:center; text-align:center; }
                    .badge { display:inline-block; background:#0ea5e9; color:#082f49; font-weight:700; font-size:11px; letter-spacing:1px; padding:4px 10px; border-radius:999px; text-transform:uppercase; }
                    h1 { margin:12px 0 6px; font-size:24px; color:#f8fafc; }
                    .sub { color:#94a3b8; font-size:13px; margin-bottom:20px; }
                    .grid { display:grid; grid-template-columns:1fr 1fr; gap:14px; margin-top:14px; }
                    .label { font-size:11px; color:#64748b; text-transform:uppercase; letter-spacing:0.8px; }
                    .val { font-size:15px; font-weight:600; color:#f1f5f9; margin-top:2px; }
                    .price { margin-top:20px; padding-top:14px; border-top:1px solid #334155; display:flex; justify-content:space-between; font-size:14px; }
                    .token { margin-top:12px; font-family:monospace; font-size:13px; color:#38bdf8; letter-spacing:1px; }
                  </style>
                </head>
                <body>
                  <div class="ticket">
                    <div class="main">
                      <span class="badge">%s</span>
                      <h1>%s</h1>
                      <div class="sub">%s • Booked %s</div>
                      <div class="grid">
                        <div><div class="label">Attendee</div><div class="val">%s (%s)</div></div>
                        <div><div class="label">Seat &amp; Zone</div><div class="val">Seat %s • %s</div></div>
                        <div><div class="label">Ticket Tier</div><div class="val">%s</div></div>
                        <div><div class="label">Payment</div><div class="val">%s</div></div>
                      </div>
                      <div class="price">
                        <span>Booking ID: <strong>%s</strong></span>
                        <span>Paid: <strong>₹%.2f</strong></span>
                      </div>
                    </div>
                    <div class="stub">
                      %s
                      <div class="token">%s</div>
                      <div style="font-size:11px;color:#64748b;margin-top:6px;">Scan or verify at gate</div>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(
                escape(booking.getBookingId()),
                escape(booking.getEventType()),
                escape(booking.getEventTitle()),
                escape(booking.getVenue()),
                escape(booking.getFormattedTime()),
                escape(booking.getParticipantName()),
                escape(booking.getParticipantType()),
                escape(booking.getSeatCode()),
                escape(booking.getSeatTier().getLabel()),
                escape(booking.getTicketCategory().getDisplayName()),
                escape(booking.getPaymentMethodName()),
                escape(booking.getBookingId()),
                booking.getFinalAmount(),
                svgQr,
                escape(booking.getCheckInToken())
        );

        Files.writeString(outFile.toPath(), html, StandardCharsets.UTF_8);
        return outFile;
    }

    /**
     * Generates a clean 15x15 deterministic matrix barcode SVG from the ticket payload.
     */
    public static boolean[][] buildQrMatrix(String payload) {
        int size = 15;
        boolean[][] grid = new boolean[size][size];
        int hash = payload.hashCode();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                boolean topLeft = r < 4 && c < 4;
                boolean topRight = r < 4 && c >= size - 4;
                boolean bottomLeft = r >= size - 4 && c < 4;
                if (topLeft || topRight || bottomLeft) {
                    int lr = r < 4 ? r : r - (size - 4);
                    int lc = c < 4 ? c : c - (size - 4);
                    grid[r][c] = (lr == 0 || lr == 3 || lc == 0 || lc == 3 || (lr == 1 && lc == 1) || (lr == 2 && lc == 2));
                } else {
                    int idx = (r * size + c) % payload.length();
                    int mix = payload.charAt(idx) ^ (hash >>> ((r + c) % 16)) ^ (r * 31 + c * 17);
                    grid[r][c] = (mix & 1) == 1;
                }
            }
        }
        return grid;
    }

    public static String buildDeterministicQrSvg(String payload) {
        boolean[][] matrix = buildQrMatrix(payload);
        StringBuilder sb = new StringBuilder();
        int cell = 8;
        int dim = matrix.length * cell + 16;
        sb.append("<svg width=\"").append(dim).append("\" height=\"").append(dim)
          .append("\" viewBox=\"0 0 ").append(dim).append(" ").append(dim)
          .append("\" xmlns=\"http://www.w3.org/2000/svg\" style=\"background:#ffffff;border-radius:10px;\">");
        for (int r = 0; r < matrix.length; r++) {
            for (int c = 0; c < matrix.length; c++) {
                if (matrix[r][c]) {
                    sb.append("<rect x=\"").append(8 + c * cell).append("\" y=\"").append(8 + r * cell)
                      .append("\" width=\"").append(cell).append("\" height=\"").append(cell)
                      .append("\" fill=\"#0f172a\"/>");
                }
            }
        }
        sb.append("</svg>");
        return sb.toString();
    }

    private static String escape(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}

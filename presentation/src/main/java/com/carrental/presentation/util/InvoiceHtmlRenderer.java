package com.carrental.presentation.util;

import com.carrental.core.domain.Customer;
import com.carrental.core.domain.Invoice;
import com.carrental.core.domain.InvoiceItem;
import com.carrental.core.domain.Reservation;
import com.carrental.core.domain.Vehicle;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Renders an Invoice as a printable HTML file (saved to a temp file) and
 * returns its path. Designed to be opened in the system browser, from which
 * the user can hit Cmd-P / Ctrl-P and "Save as PDF" — works on macOS, Windows
 * and Linux with zero PDF libraries.
 */
public final class InvoiceHtmlRenderer {

    private InvoiceHtmlRenderer() {}

    public static File renderToTempFile(Invoice invoice) throws IOException {
        Reservation r = invoice.getReservation();
        Customer    c = r != null ? r.getCustomer() : null;
        Vehicle     v = r != null ? r.getVehicle()  : null;

        StringBuilder lines = new StringBuilder();
        for (InvoiceItem it : invoice.getItems()) {
            lines.append("<tr>")
                 .append("<td>").append(escape(it.getDescription())).append("</td>")
                 .append("<td class='num'>").append(it.getQuantity().toPlainString()).append("</td>")
                 .append("<td class='num'>").append(CurrencyFormatter.format(it.getUnitPrice())).append("</td>")
                 .append("<td class='num'>").append(CurrencyFormatter.format(it.getAmount())).append("</td>")
                 .append("</tr>");
        }

        String html = """
            <!DOCTYPE html>
            <html lang="es">
            <head>
              <meta charset="UTF-8">
              <title>Factura %s</title>
              <style>
                @page { size: A4; margin: 18mm; }
                * { box-sizing: border-box; }
                body { font-family: -apple-system, "Segoe UI", Arial, sans-serif;
                       color: #1f2328; margin: 0; padding: 32px; max-width: 760px;
                       margin: 0 auto; }
                .header { display: flex; justify-content: space-between;
                          align-items: flex-start; border-bottom: 3px solid #0969da;
                          padding-bottom: 16px; margin-bottom: 24px; }
                .brand { font-size: 24px; font-weight: bold; color: #0969da; }
                .brand-sub { font-size: 12px; color: #57606a; margin-top: 4px; }
                .doc-title { font-size: 18px; font-weight: bold; text-align: right; }
                .doc-meta { font-size: 12px; color: #57606a; text-align: right;
                            margin-top: 4px; }
                .parties { display: flex; gap: 32px; margin-bottom: 24px; }
                .party { flex: 1; }
                .party h4 { font-size: 11px; text-transform: uppercase;
                            color: #57606a; margin: 0 0 6px 0; letter-spacing: 0.06em; }
                .party .name { font-weight: bold; font-size: 14px; }
                .party .line { font-size: 12px; color: #57606a; }
                table.items { width: 100%%; border-collapse: collapse; margin: 16px 0; }
                table.items th { background: #f6f8fa; padding: 10px 12px;
                                 text-align: left; border-bottom: 2px solid #d0d7de;
                                 font-size: 12px; }
                table.items td { padding: 10px 12px; border-bottom: 1px solid #eaeef2;
                                 font-size: 13px; vertical-align: top; }
                table.items .num { text-align: right; }
                .totals { margin-top: 16px; margin-left: auto;
                          width: 320px; font-size: 13px; }
                .totals .row { display: flex; justify-content: space-between;
                               padding: 6px 0; }
                .totals .row.subtotal { border-top: 1px solid #d0d7de;
                                        padding-top: 10px; }
                .totals .row.total { font-size: 16px; font-weight: bold;
                                     border-top: 2px solid #1f2328;
                                     padding-top: 10px; margin-top: 6px; color: #0969da; }
                .badge { display: inline-block; padding: 3px 10px; border-radius: 4px;
                         font-size: 11px; font-weight: bold; }
                .badge-paid { background: #dafbe1; color: #1a7f37; }
                .badge-overdue { background: #ffebe9; color: #cf222e; }
                .badge-sent { background: #ddf4ff; color: #0969da; }
                .badge-draft { background: #fff8c5; color: #9a6700; }
                .badge-cancelled { background: #eaeef2; color: #57606a; }
                .footer { margin-top: 40px; padding-top: 16px;
                          border-top: 1px solid #d0d7de; font-size: 10px;
                          color: #8c959f; text-align: center; }
                .no-print { background: #ddf4ff; border-left: 4px solid #0969da;
                            padding: 12px 16px; margin-bottom: 20px;
                            border-radius: 4px; font-size: 13px; }
                @media print { .no-print { display: none; } }
              </style>
            </head>
            <body>
              <div class="no-print">
                💡 Pulsa <strong>Cmd-P</strong> (Mac) o <strong>Ctrl-P</strong> (Windows/Linux)
                y selecciona "Guardar como PDF" en el diálogo de impresión para descargar la factura.
              </div>
              <div class="header">
                <div>
                  <div class="brand">🚗 CarFleet ERP</div>
                  <div class="brand-sub">CanaryDrive Rent a Car, S.L. · CIF B-38123456<br>
                    Avda. de la Trinidad 47, 38201 La Laguna, Tenerife</div>
                </div>
                <div>
                  <div class="doc-title">FACTURA %s</div>
                  <div class="doc-meta">
                    Fecha emisión: %s<br>
                    Fecha vencimiento: %s<br>
                    Estado: <span class="badge %s">%s</span>
                  </div>
                </div>
              </div>

              <div class="parties">
                <div class="party">
                  <h4>Datos del cliente</h4>
                  <div class="name">%s</div>
                  <div class="line">%s</div>
                  <div class="line">%s</div>
                  <div class="line">DNI / Carnet: %s</div>
                </div>
                <div class="party">
                  <h4>Datos de la reserva</h4>
                  <div class="name">Reserva %s</div>
                  <div class="line">Vehículo: %s</div>
                  <div class="line">Matrícula: %s</div>
                  <div class="line">Recogida: %s</div>
                  <div class="line">Devolución: %s</div>
                </div>
              </div>

              <table class="items">
                <thead>
                  <tr>
                    <th>Descripción</th>
                    <th style="text-align:right;">Cantidad</th>
                    <th style="text-align:right;">Precio Unit.</th>
                    <th style="text-align:right;">Importe</th>
                  </tr>
                </thead>
                <tbody>%s</tbody>
              </table>

              <div class="totals">
                <div class="row"><span>Subtotal</span><span>%s</span></div>
                <div class="row"><span>IGIC (%s)</span><span>%s</span></div>
                <div class="row subtotal total"><span>TOTAL</span><span>%s</span></div>
              </div>

              <div style="font-size: 11px; color: #57606a; margin-top: 24px;">
                %s
              </div>

              <div class="footer">
                CarFleet ERP — Esta factura cumple con el Real Decreto 1619/2012,
                de 30 de noviembre, por el que se aprueba el Reglamento de facturación.
                IGIC liquidado a la Agencia Tributaria Canaria.
              </div>
            </body>
            </html>
            """.formatted(
                escape(invoice.getInvoiceNumber()),
                escape(invoice.getInvoiceNumber()),
                DateFormatter.format(invoice.getIssueDate()),
                DateFormatter.format(invoice.getDueDate()),
                statusClass(invoice.getStatus().name()),
                escape(invoice.getStatus().getDisplayName()),
                c != null ? escape(c.getFullName())                                  : "—",
                c != null && c.getEmail() != null ? escape(c.getEmail())             : "",
                c != null && c.getAddress() != null
                    ? escape(c.getAddress() + (c.getCity() != null ? ", " + c.getCity() : "")) : "",
                c != null ? escape(c.getDriverLicense())                             : "—",
                escape(r != null ? r.getReservationNumber() : "—"),
                v != null ? escape(v.getFullName())                                  : "—",
                v != null ? escape(v.getLicensePlate())                              : "—",
                r != null ? DateFormatter.format(r.getStartDate())
                            + (r.getPickupLocation() != null ? " · " + escape(r.getPickupLocation()) : "") : "—",
                r != null ? DateFormatter.format(r.getEndDate())
                            + (r.getReturnLocation() != null ? " · " + escape(r.getReturnLocation()) : "") : "—",
                lines.toString(),
                CurrencyFormatter.format(invoice.getSubtotal()),
                invoice.getTaxRate().movePointRight(2).stripTrailingZeros().toPlainString() + " %",
                CurrencyFormatter.format(invoice.getTaxAmount()),
                CurrencyFormatter.format(invoice.getTotal()),
                invoice.getNotes() != null ? escape(invoice.getNotes()) : ""
            );

        // Save in the user's Downloads folder so it's easy to find
        File downloads = new File(System.getProperty("user.home"), "Downloads");
        if (!downloads.exists() || !downloads.isDirectory()) {
            downloads = new File(System.getProperty("user.home"));   // fallback
        }
        String safeName = invoice.getInvoiceNumber().replaceAll("[^A-Za-z0-9.-]", "_");
        File out = new File(downloads, "factura-" + safeName + ".html");
        Files.writeString(out.toPath(), html, StandardCharsets.UTF_8);
        return out;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String statusClass(String name) {
        return switch (name) {
            case "PAID"      -> "badge-paid";
            case "OVERDUE"   -> "badge-overdue";
            case "SENT"      -> "badge-sent";
            case "CANCELLED" -> "badge-cancelled";
            default          -> "badge-draft";
        };
    }
}

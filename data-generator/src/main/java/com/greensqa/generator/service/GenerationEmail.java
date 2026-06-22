package com.greensqa.generator.service;

final class GenerationEmail {

    private GenerationEmail() {}

    static String subject(String timestamp) {
        return "Data de la generación ejecutada " + timestamp;
    }

    static String body(String timestamp, long personas, long empresas, long total, String archivo) {
        return """
            <div style="font-family:Arial,Helvetica,sans-serif;color:#222;max-width:600px;margin:0 auto;">
              <div style="background:#1b9e4b;color:#fff;padding:16px 20px;border-radius:8px 8px 0 0;">
                <h2 style="margin:0;font-size:18px;">GreenSQA · Generación de datos</h2>
              </div>
              <div style="border:1px solid #e3e3e3;border-top:none;padding:20px;border-radius:0 0 8px 8px;">
                <p>Hola,</p>
                <p>Hacemos entrega de los datos generados para la ejecución del
                   <strong>%s</strong>.</p>
                <table style="border-collapse:collapse;margin:18px 0;font-size:14px;width:100%%;">
                  <tr style="background:#f5f7f6;">
                    <td style="padding:8px 14px;border:1px solid #e3e3e3;">Personas</td>
                    <td style="padding:8px 14px;border:1px solid #e3e3e3;text-align:right;">%d</td>
                  </tr>
                  <tr>
                    <td style="padding:8px 14px;border:1px solid #e3e3e3;">Empresas</td>
                    <td style="padding:8px 14px;border:1px solid #e3e3e3;text-align:right;">%d</td>
                  </tr>
                  <tr style="background:#f5f7f6;">
                    <td style="padding:8px 14px;border:1px solid #e3e3e3;"><strong>Total</strong></td>
                    <td style="padding:8px 14px;border:1px solid #e3e3e3;text-align:right;"><strong>%d</strong></td>
                  </tr>
                </table>
                <p>Adjuntamos el archivo <strong>%s</strong> con el detalle completo de los registros.</p>
                <p style="color:#888;font-size:12px;margin-top:24px;">
                  Mensaje automático del generador de datos · GreenSQA Latam
                </p>
              </div>
            </div>
            """
                .formatted(timestamp, personas, empresas, total, archivo);
    }
}

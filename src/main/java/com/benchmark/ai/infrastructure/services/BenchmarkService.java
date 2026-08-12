package com.benchmark.ai.infrastructure.services;

import com.benchmark.ai.infrastructure.models.BenchmarkRespuesta;
import com.benchmark.ai.infrastructure.models.Usuario;
import com.benchmark.ai.infrastructure.repositories.BenchmarkRespuestaRepository;
import com.benchmark.ai.infrastructure.repositories.UsuarioRepository;
import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class BenchmarkService {

    private final BenchmarkRespuestaRepository benchmarkRepository;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public BenchmarkService(BenchmarkRespuestaRepository benchmarkRepository,
                            UsuarioRepository usuarioRepository) {
        this.benchmarkRepository = benchmarkRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public String procesarBenchmark(String email, Map<String, String> respuestas) throws Exception {

        int score = calcularScore(respuestas);
        String nivel = score >= 80 ? "Avanzado" : (score >= 50 ? "Intermedio" : "Principiante");

        String aiRecomendacion = "Nuestro análisis automatizado indica que su infraestructura se encuentra en un nivel " + nivel + " con un puntaje de " + score + "/100. Recomendamos encarecidamente transicionar hacia un modelo de contención térmica más avanzado (como la refrigeración líquida) e implementar un orquestador de cargas basado en Inteligencia Artificial.\n\n" +
                "Dar estos pasos le permitirá reducir los picos de capacidad ociosa y mitigar significativamente el desperdicio energético anual, optimizando tanto su presupuesto como su impacto ambiental.";

        Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(() -> new Exception("Usuario no encontrado"));

        String pdfFileName = "report_" + UUID.randomUUID().toString() + ".pdf";
        String pdfPath = "pdfs/" + pdfFileName;

        String htmlContent = generarHtml(usuario.getNombreEmpresa(), usuario.getEmail(), score, nivel, aiRecomendacion);

        new File("pdfs").mkdirs();
        HtmlConverter.convertToPdf(htmlContent, new FileOutputStream(pdfPath), new ConverterProperties());

        BenchmarkRespuesta respuesta = new BenchmarkRespuesta();
        respuesta.setUsuario(usuario);
        respuesta.setScoreEficiencia(score);
        respuesta.setNivelMadurez(nivel);

        int posicion = Math.max(1, 100 - score);
        respuesta.setPosicionIndustria(posicion);
        respuesta.setPdfUrl("/pdfs/" + pdfFileName);
        benchmarkRepository.save(respuesta);

        return respuesta.getPdfUrl();
    }

    private int calcularScore(Map<String, String> respuestas) {
        int score = 0;
        for (String val : respuestas.values()) {
            if ("c".equals(val)) score += 33;
            else if ("b".equals(val)) score += 20;
            else if ("a".equals(val)) score += 10;
        }
        return Math.min(score, 100);
    }

    private String generarHtml(String empresa, String email, int score, String nivel, String aiText) {
        String nombreEmpresa = (empresa != null && !empresa.trim().isEmpty()) ? empresa : email;
        return "<!DOCTYPE html>" +
                "<html><head><style>" +
                "body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; color: #333; margin: 40px; }" +
                "h1 { color: #1a472a; border-bottom: 2px solid #d4af37; padding-bottom: 10px; }" +
                ".score-box { background-color: #f8f9fa; border-left: 5px solid #d4af37; padding: 15px; margin: 20px 0; }" +
                ".score { font-size: 24px; font-weight: bold; color: #1a472a; }" +
                "p { line-height: 1.6; font-size: 14px; }" +
                ".footer { margin-top: 50px; font-size: 12px; color: #777; border-top: 1px solid #eee; padding-top: 10px; }" +
                "</style></head><body>" +
                "<h1>AI Infrastructure Benchmark Report</h1>" +
                "<p>Reporte ejecutivo para: <strong>" + nombreEmpresa + "</strong></p>" +
                "<div class='score-box'>" +
                "  <span class='score'>Puntaje Global: " + score + " / 100</span><br>" +
                "  <span>Nivel de Madurez: " + nivel + "</span>" +
                "</div>" +
                "<h2>Diagnóstico de Inteligencia Artificial</h2>" +
                "<p>" + aiText.replace("\n", "<br><br>") + "</p>" +
                "<div class='footer'>" +
                "  <p>Generado automáticamente. Para contactar a un experto, escriba a founder@aiinfra.com</p>" +
                "</div>" +
                "</body></html>";
    }

    public byte[] generarIndustryReportPdf() throws Exception {
        String htmlContent = "<!DOCTYPE html>" +
                "<html><head><style>" +
                "body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; color: #333; margin: 40px; }" +
                "h1 { color: #1a472a; border-bottom: 2px solid #d4af37; padding-bottom: 10px; }" +
                ".metric-box { background-color: #f8f9fa; border-left: 5px solid #22c55e; padding: 15px; margin: 15px 0; }" +
                "h2 { color: #1a472a; margin-top: 30px; }" +
                "p { line-height: 1.6; font-size: 14px; }" +
                "table { width: 100%; border-collapse: collapse; margin-top: 20px; }" +
                "th, td { padding: 12px; border-bottom: 1px solid #ddd; text-align: left; }" +
                "th { background-color: #f2f2f2; color: #333; }" +
                ".footer { margin-top: 50px; font-size: 12px; color: #777; border-top: 1px solid #eee; padding-top: 10px; }" +
                "</style></head><body>" +
                "<h1>Global Industry Infrastructure Report 2026</h1>" +
                "<p>This report compiles global data center efficiency benchmarks and sets standards for carbon emissions and power efficiency.</p>" +

                "<h2>Key Industry Benchmarks</h2>" +
                "<table>" +
                "  <tr><th>Metric</th><th>Industry Average</th><th>Optimal Target</th></tr>" +
                "  <tr><td>Power Usage Effectiveness (PUE)</td><td>1.58 PUE</td><td>&lt; 1.20 PUE</td></tr>" +
                "  <tr><td>Idle Computing Capacity</td><td>30.00%</td><td>&lt; 10.00%</td></tr>" +
                "  <tr><td>Average Efficiency Score</td><td>68 / 100</td><td>&gt; 85 / 100</td></tr>" +
                "</table>" +

                "<h2>Global Maturity Distribution</h2>" +
                "<div class='metric-box'>" +
                "  <strong>Advanced Tier (Score > 80):</strong> 25% of Global Organizations<br>" +
                "  <strong>Intermediate Tier (Score 50-80):</strong> 50% of Global Organizations<br>" +
                "  <strong>Beginner Tier (Score < 50):</strong> 25% of Global Organizations" +
                "</div>" +

                "<h2>Strategic Recommendations</h2>" +
                "<p>To stay competitive and meet environmental regulations, organizations are advised to transition toward liquid cooling models (such as direct-to-chip) and implement dynamic workload orchestration using artificial intelligence to reduce idle hardware waste.</p>" +

                "<div class='footer'>" +
                "  <p>AI Infrastructure Benchmark Global Research Unit. Contact research@aiinfra.com for full data access.</p>" +
                "</div>" +
                "</body></html>";

        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        HtmlConverter.convertToPdf(htmlContent, baos, new ConverterProperties());
        return baos.toByteArray();
    }
}

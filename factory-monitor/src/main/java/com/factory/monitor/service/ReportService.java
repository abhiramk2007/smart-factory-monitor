package com.factory.monitor.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service that generates a full PDF performance report.
 * It gathers SQL data and renders rule-based analysis using OpenPDF.
 */
@Service
public class ReportService {
    private static final Logger log = LoggerFactory.getLogger(ReportService.class);
    private final JdbcTemplate jdbcTemplate;

    public ReportService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Builds the report PDF for the given date range.
     * @param from start date (yyyy-MM-dd)
     * @param to end date (yyyy-MM-dd)
     * @return generated PDF bytes
     */
    public byte[] generateReport(String from, String to) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 24, Font.BOLD);
            Font sectionFont = new Font(Font.HELVETICA, 16, Font.BOLD);
            Font bodyFont = new Font(Font.HELVETICA, 11);

            addCoverPage(document, from, to, titleFont, bodyFont);
            addExecutiveSummary(document, from, to, sectionFont, bodyFont);
            addConveyorTable(document, from, to, sectionFont, bodyFont);
            addWorkerTable(document, from, to, sectionFont, bodyFont);
            addAlertsTable(document, from, to, sectionFont, bodyFont);
            addAnalysisSection(document, from, to, sectionFont, bodyFont);

            document.close();
            return out.toByteArray();
        } catch (Exception ex) {
            log.error("Failed to generate report", ex);
            return new byte[0];
        }
    }

    /** Adds report title page and generated timestamp. */
    private void addCoverPage(Document document, String from, String to, Font titleFont, Font bodyFont) throws Exception {
        document.add(new Paragraph("Factory Performance Report", titleFont));
        document.add(new Paragraph("Date range: " + from + " to " + to, bodyFont));
        document.add(new Paragraph("Generated: " + LocalDateTime.now(), bodyFont));
        document.newPage();
    }

    /** Adds auto-generated executive summary based on aggregate metrics. */
    private void addExecutiveSummary(Document document, String from, String to, Font sectionFont, Font bodyFont) throws Exception {
        Map<String, Object> a = aggregateForConveyor("conveyor_a", from, to);
        Map<String, Object> b = aggregateForConveyor("conveyor_b", from, to);
        Map<String, Object> alerts = jdbcTemplate.queryForMap("SELECT COUNT(*) AS n, SUM(CASE WHEN severity='CRITICAL' THEN 1 ELSE 0 END) AS c FROM alerts WHERE date(timestamp) BETWEEN date(?) AND date(?)", from, to);
        String text = String.format("Between %s and %s, Conveyor A processed %d items with an average current draw of %.2fA. Conveyor B processed %d items with an average current draw of %.2fA. Alert Summary: %d alerts were triggered, %d were critical.",
                from, to, ((Number) a.get("items")).intValue(), ((Number) a.get("avg_current")).doubleValue(), ((Number) b.get("items")).intValue(), ((Number) b.get("avg_current")).doubleValue(), ((Number) alerts.get("n")).intValue(), alerts.get("c") == null ? 0 : ((Number) alerts.get("c")).intValue());
        document.add(new Paragraph("Executive Summary", sectionFont));
        document.add(new Paragraph(text, bodyFont));
    }

    /** Adds conveyor performance table section. */
    private void addConveyorTable(Document document, String from, String to, Font sectionFont, Font bodyFont) throws Exception {
        document.add(new Paragraph("Conveyor Performance", sectionFont));
        PdfPTable table = new PdfPTable(6);
        addHeaders(table, List.of("Date", "Conveyor", "Items", "Avg Vibration", "Avg Current", "Status"));
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT date(timestamp) AS d, conveyor_id, SUM(item_count) AS items, AVG(vibration_level) AS vib, AVG(current_draw) AS curr FROM sensor_data WHERE date(timestamp) BETWEEN date(?) AND date(?) GROUP BY d, conveyor_id ORDER BY d", from, to);
        fillConveyorRows(table, rows, bodyFont);
        document.add(table);
    }

    /** Adds worker attendance summary table section. */
    private void addWorkerTable(Document document, String from, String to, Font sectionFont, Font bodyFont) throws Exception {
        document.add(new Paragraph("Worker Attendance", sectionFont));
        PdfPTable table = new PdfPTable(3);
        addHeaders(table, List.of("Worker Name", "Total Check-ins", "Working Days"));
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT MAX(worker_name) AS name, SUM(CASE WHEN event_type='CHECK_IN' THEN 1 ELSE 0 END) AS checkins, COUNT(DISTINCT date(timestamp)) AS days FROM worker_events WHERE date(timestamp) BETWEEN date(?) AND date(?) GROUP BY worker_id", from, to);
        fillSimpleRows(table, rows, List.of("name", "checkins", "days"), bodyFont);
        document.add(table);
    }

    /** Adds alerts log table section with detail messages. */
    private void addAlertsTable(Document document, String from, String to, Font sectionFont, Font bodyFont) throws Exception {
        document.add(new Paragraph("Alerts Log", sectionFont));
        PdfPTable table = new PdfPTable(5);
        addHeaders(table, List.of("Date", "Conveyor", "Alert Type", "Severity", "Message"));
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT date(timestamp) AS d, conveyor_id, alert_type, severity, message FROM alerts WHERE date(timestamp) BETWEEN date(?) AND date(?) ORDER BY timestamp", from, to);
        fillSimpleRows(table, rows, List.of("d", "conveyor_id", "alert_type", "severity", "message"), bodyFont);
        document.add(table);
    }

    /** Adds rule-based AI analysis paragraph section. */
    private void addAnalysisSection(Document document, String from, String to, Font sectionFont, Font bodyFont) throws Exception {
        document.add(new Paragraph("AI-Generated Analysis", sectionFont));
        document.add(new Paragraph(generateAnalysisText(from, to), bodyFont));
    }

    /** Generates analysis text using deterministic data rules. */
    public String generateAnalysisText(String from, String to) {
        Map<String, Object> curr = jdbcTemplate.queryForMap("SELECT COALESCE(AVG(current_draw),0) AS c, COALESCE(AVG(vibration_level),0) AS v FROM sensor_data WHERE date(timestamp) BETWEEN date(?) AND date(?)", from, to);
        double avgCurrent = ((Number) curr.get("c")).doubleValue();
        double avgVibration = ((Number) curr.get("v")).doubleValue();
        double firstHalfVib = jdbcTemplate.queryForObject("SELECT COALESCE(AVG(vibration_level),0) FROM sensor_data WHERE date(timestamp) BETWEEN date(?, '-6 days') AND date(?)", Double.class, from, from);
        int avgDailyCheckIns = jdbcTemplate.queryForObject("SELECT COALESCE(AVG(cnt),0) FROM (SELECT COUNT(*) AS cnt FROM worker_events WHERE event_type='CHECK_IN' AND date(timestamp) BETWEEN date(?) AND date(?) GROUP BY date(timestamp))", Integer.class, from, to);
        int thisWeek = jdbcTemplate.queryForObject("SELECT COALESCE(SUM(item_count),0) FROM sensor_data WHERE date(timestamp) BETWEEN date(?) AND date(?)", Integer.class, from, to);
        int lastWeek = jdbcTemplate.queryForObject("SELECT COALESCE(SUM(item_count),0) FROM sensor_data WHERE date(timestamp) BETWEEN date(?, '-7 days') AND date(?, '-7 days')", Integer.class, from, to);

        List<String> lines = new ArrayList<>();
        lines.add(avgCurrent < 5 ? "Motor efficiency is good." : (avgCurrent > 7 ? "Motor showing signs of overload." : "Motor load appears stable."));
        lines.add(avgVibration > firstHalfVib ? "Vibration levels are trending upward. Recommend mechanical inspection." : "Vibration trend remains stable." );
        lines.add(avgDailyCheckIns < 2 ? "Worker attendance below expected levels." : "Worker attendance is within expected range.");
        double pct = lastWeek == 0 ? 0 : ((thisWeek - lastWeek) * 100.0 / lastWeek);
        lines.add(String.format("Item throughput %s by %.2f%% this week.", pct >= 0 ? "increased" : "decreased", Math.abs(pct)));
        return String.join(" ", lines);
    }

    private Map<String, Object> aggregateForConveyor(String conveyorId, String from, String to) {
        return jdbcTemplate.queryForMap("SELECT COALESCE(SUM(item_count),0) AS items, COALESCE(AVG(current_draw),0) AS avg_current FROM sensor_data WHERE conveyor_id = ? AND date(timestamp) BETWEEN date(?) AND date(?)", conveyorId, from, to);
    }

    private void addHeaders(PdfPTable table, List<String> headers) {
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header));
            cell.setBackgroundColor(Color.LIGHT_GRAY);
            table.addCell(cell);
        }
    }

    private void fillConveyorRows(PdfPTable table, List<Map<String, Object>> rows, Font bodyFont) {
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            boolean warning = ((Number) row.get("vib")).doubleValue() > 60 || ((Number) row.get("curr")).doubleValue() > 6.5;
            String status = warning ? "WARNING" : "NORMAL";
            List<Object> values = List.of(row.get("d"), row.get("conveyor_id"), row.get("items"), String.format("%.2f", row.get("vib")), String.format("%.2f", row.get("curr")), status);
            addCells(table, values, i, bodyFont);
        }
    }

    private void fillSimpleRows(PdfPTable table, List<Map<String, Object>> rows, List<String> keys, Font bodyFont) {
        for (int i = 0; i < rows.size(); i++) {
            List<Object> values = new ArrayList<>();
            for (String key : keys) {
                values.add(rows.get(i).get(key));
            }
            addCells(table, values, i, bodyFont);
        }
    }

    private void addCells(PdfPTable table, List<Object> values, int rowIndex, Font bodyFont) {
        for (Object value : values) {
            PdfPCell cell = new PdfPCell(new Phrase(String.valueOf(value), bodyFont));
            if (rowIndex % 2 == 0) {
                cell.setBackgroundColor(new Color(245, 245, 245));
            }
            table.addCell(cell);
        }
    }
}

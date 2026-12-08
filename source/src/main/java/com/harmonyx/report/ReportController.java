package com.harmonyx.report;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** UC-11 System-wide Reports dashboard + CSV export (Dissanayake's part). */
@Controller
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/admin/reports")
    public String dashboard(Model model) {
        model.addAttribute("report", reportService.generate());
        return "admin/reports";
    }

    @GetMapping("/admin/reports/export.csv")
    public ResponseEntity<String> exportCsv() {
        String csv = reportService.toCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=harmonyx-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}

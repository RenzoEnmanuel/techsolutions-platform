package pe.techsolutions.platform.report;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.techsolutions.platform.auth.BearerToken;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/financial")
    public FinancialReport financial(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return reportService.getFinancialReport(BearerToken.from(authorization));
    }
}
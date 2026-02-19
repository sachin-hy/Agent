package com.myapp.tools;

import com.myapp.entity.SupportTicket;
import com.myapp.service.SupportService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;


@Configuration
public class SupportTools {


    SupportService supportService;
    // ==========================================
    // 1. report for technical issue
    // ==========================================
    public record ReportIssueRequest(String employeeId, String issueCategory, String issueDescription, String urgencyLevel) {}
    public record ReportIssueResponse(String ticketId, String status, String message) {}

    @Bean
    @Description("Creates an IT support ticket for hardware, software, or network issues. Extracts the category (Hardware/Software/Network) and urgency level (Low/Medium/High/Critical) from the user's description.")
    public Function<ReportIssueRequest, ReportIssueResponse> reportTechnicalIssueTool() {
        return request -> {

            String generatedTicketId = supportService.createTicket(request.employeeId(), request.issueCategory(), request.issueDescription(), request.urgencyLevel());

            return new ReportIssueResponse(
                    generatedTicketId,
                    "OPEN",
                    "Ticket created successfully. A technician has been assigned to your " + request.urgencyLevel() + " priority issue."
            );
        };
    }

    // ==========================================
    // check the status
    // ==========================================
    public record TicketStatusRequest(String employeeId, String ticketId) {}
    public record TicketStatusResponse(String ticketId, String status, String technicianNotes) {}

    @Bean
    @Description("Looks up the current status (OPEN, IN_PROGRESS, RESOLVED) of an existing IT support ticket.")
    public Function<TicketStatusRequest, TicketStatusResponse> checkTicketStatusTool() {
        return request -> {

            SupportTicket.TicketStatus status =  supportService.getTicketStatus(request.ticketId());
            return new TicketStatusResponse(
                    request.ticketId(),
                    status.name(),
                    ""
            );
        };
    }

//    // ==========================================
//    // request for password
//    // ==========================================
//    public record PasswordResetRequest(String employeeId, String systemName) {}
//    public record PasswordResetResponse(String status, String instructions) {}
//
//    @Bean
//    @Description("Generates a secure password reset link or token for specific company systems  and sends it to the user.")
//    public Function<PasswordResetRequest, PasswordResetResponse> passwordResetRequestTool() {
//        return request -> {
//            // In reality: supportService.triggerPasswordResetFlow(request.employeeId(), request.systemName());
//            return new PasswordResetResponse(
//                    "EMAIL_SENT",
//                    "A secure password reset link for " + request.systemName() + " has been sent to your backup email address and SMS. It expires in 15 minutes."
//            );
//        };
//    }
}

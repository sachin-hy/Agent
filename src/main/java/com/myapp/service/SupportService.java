package com.myapp.service;


import com.myapp.entity.Employee;
import com.myapp.entity.SupportTicket;
import com.myapp.repository.EmployeeRepository;
import com.myapp.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupportService {


    private final SupportTicketRepository supportTicketRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public String createTicket(
            String employeeId,
            String issueCategory,
            String issueDescription,
            String urgencyLevel
    ) {

        Employee employee = employeeRepository
                .findByEmployeeId(employeeId)
                .orElseThrow(() ->
                        new RuntimeException("No employee found with employeeId: " + employeeId)
                );

        String ticketId = generateTicketId();
        SupportTicket ticket = new SupportTicket();
        ticket.setTicketId(ticketId);
        ticket.setEmployee(employee);
        ticket.setIssueCategory(issueCategory);
        ticket.setIssueDescription(issueDescription);
        ticket.setUrgencyLevel(urgencyLevel);
        ticket.setStatus(SupportTicket.TicketStatus.OPEN);
        ticket.setCreatedAt(LocalDateTime.now());

         supportTicketRepository.save(ticket);

         return ticketId;
    }

    private String generateTicketId() {
        return "INC-" + UUID.randomUUID().toString()
                .substring(0, 6)
                .toUpperCase();
    }



    @Transactional(readOnly = true)
    public SupportTicket.TicketStatus getTicketStatus(String ticketId) {

        SupportTicket supportTicket = supportTicketRepository.findByTicketId(ticketId);

        return supportTicket.getStatus();

    }
}

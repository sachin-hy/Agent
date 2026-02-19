package com.myapp.repository;

import com.myapp.entity.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

    SupportTicket findByTicketId(String ticketId);
}

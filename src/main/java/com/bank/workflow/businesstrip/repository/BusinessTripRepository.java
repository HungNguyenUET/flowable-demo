package com.bank.workflow.businesstrip.repository;

import com.bank.workflow.businesstrip.domain.BusinessTripRequest;
import com.bank.workflow.businesstrip.domain.BusinessTripStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessTripRepository extends JpaRepository<BusinessTripRequest, Long> {

    List<BusinessTripRequest> findByRequesterIdOrderByCreatedAtDesc(String requesterId);

    List<BusinessTripRequest> findByStatusOrderByCreatedAtDesc(BusinessTripStatus status);

    List<BusinessTripRequest> findByRequesterIdAndStatusOrderByCreatedAtDesc(String requesterId, BusinessTripStatus status);
}

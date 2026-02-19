package com.myapp.repository;


import com.myapp.entity.AssetRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRequestRepository extends JpaRepository<AssetRequest, Long> {

    Optional<AssetRequest> findByOrderId(String orderId);

    List<AssetRequest> findByEmployeeId(Long employeeId);

    List<AssetRequest> findByStatus(AssetRequest.RequestStatus status);


}
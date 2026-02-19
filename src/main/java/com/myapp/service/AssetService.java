package com.myapp.service;


import com.myapp.entity.Asset;
import com.myapp.entity.AssetRequest;
import com.myapp.entity.Employee;
import com.myapp.repository.AssetRepository;
import com.myapp.repository.AssetRequestRepository;
import com.myapp.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;
    private final EmployeeRepository employeeRepository;
    private final AssetRequestRepository assetRequestRepository;

    @Transactional
    public String processAssetOrder(String employeeId, String assetType, String reason) {
        // verify employee exist in database
        Employee employee = employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee ID not found: " + employeeId));

        //  create the new asset request
        AssetRequest request = new AssetRequest();
        request.setEmployee(employee);
        request.setRequestedAssetType(assetType);
        request.setReason(reason);
        request.setStatus(AssetRequest.RequestStatus.PENDING);
        request.setRequestDate(LocalDateTime.now());

        // Generate a unique, professional-looking Order ID
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        request.setOrderId(orderId);

        // Save it to PostgreSQL
        assetRequestRepository.save(request);

        return orderId;
    }

    @Transactional(readOnly = true)
    public AssetRequest.RequestStatus getAssetRequestStatus(String orderId) {

        AssetRequest request = assetRequestRepository
                .findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found with ID: " + orderId));

        return request.getStatus();
    }

    @Transactional(readOnly = true)
    public List<Asset> getAssignedAssetsForEmployee(String employeeId)
    {
        Optional<Employee> emp =  employeeRepository.findByEmployeeId(employeeId);

        if(emp.isPresent())
        {
            return emp.get().getAssignedAssets();
        }else{
            return null;
        }
    }

    @Transactional
    public void initiateReturn(String employeeId, String assetName) {

        Asset asset = assetRepository
                .findByNameAndAssignedTo_EmployeeId(assetName, employeeId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Asset not found or not assigned to this employee"
                        )
                );

        if (asset.getStatus() != Asset.AssetStatus.IN_USE) {
            throw new IllegalStateException("Asset is not currently in use.");
        }


        asset.setAssignedTo(null);
        asset.setStatus(Asset.AssetStatus.AVAILABLE);
        assetRepository.save(asset);
    }

    @Transactional
    public void approveAndAssignAsset(String orderId, Long assetId) {
        AssetRequest request = assetRequestRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));

        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new IllegalArgumentException("Asset not found in inventory"));

        if (asset.getStatus() != Asset.AssetStatus.AVAILABLE) {
            throw new IllegalStateException("This asset is not available for assignment.");
        }


        request.setStatus(AssetRequest.RequestStatus.APPROVED);
        assetRequestRepository.save(request);


        asset.setAssignedTo(request.getEmployee());
        asset.setStatus(Asset.AssetStatus.IN_USE);
        assetRepository.save(asset);
    }



}
package com.myapp.tools;


import com.myapp.entity.Asset;
import com.myapp.entity.AssetRequest;

import com.myapp.service.AssetService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.List;
import java.util.function.Function;

@Configuration
public class AssetTools {
    private final AssetService assetService;

    public AssetTools(AssetService assetService) {
        this.assetService = assetService;
    }

    // ==========================================
    // order a new assest
    // ==========================================
    public record AssetOrderRequest(String employeeId, String assetType, String reason) {}
    public record AssetOrderResponse(String orderId, String status, String message) {}

    @Bean
    @Description("Places an order for a new enterprise asset (like a laptop, monitor, or software license) for an employee.")
    public Function<AssetOrderRequest, AssetOrderResponse> orderAssetTool() {
        return request -> {
            try {
                String orderId = assetService.processAssetOrder(request.employeeId(), request.assetType(), request.reason());
                return new AssetOrderResponse(orderId, "SUCCESS", "Order saved successfully.");
            } catch (Exception e) {
                return new AssetOrderResponse("N/A", "FAILED", e.getMessage());
            }
        };
    }

    // ==========================================
    // check the order status
    // ==========================================
    public record OrderStatusRequest(String employeeId, String orderId) {}
    public record OrderStatusResponse(String orderId, String status, String updateMessage) {}

    @Bean
    @Description("Looks up the current status (PENDING, APPROVED, FULFILLED, REJECTED) of an employee's asset request using order ID.")
    public Function<OrderStatusRequest, OrderStatusResponse> checkOrderStatusTool() {

        return request -> {

            try {

                AssetRequest.RequestStatus status =
                        assetService.getAssetRequestStatus(request.orderId());

                return new OrderStatusResponse(
                        request.orderId(),
                        status.name(),
                        "Status retrieved successfully."
                );

            } catch (Exception e) {

                return new OrderStatusResponse(
                        request.orderId(),
                        "NOT_FOUND",
                        e.getMessage()
                );
            }
        };
    }


    // ==========================================
    // get the assigned equipments
    // ==========================================
    public record MyEquipmentRequest(String employeeId) {}
    public record MyEquipmentResponse(List<String> assignedAssets) {}

    @Bean
    @Description("Retrieves a list of all active hardware and software assets currently assigned to the user.")
    public Function<MyEquipmentRequest, MyEquipmentResponse> getMyAssignedEquipmentTool() {

        return request -> {

            List<Asset> assets =
                    assetService.getAssignedAssetsForEmployee(request.employeeId());

            if (assets == null || assets.isEmpty()) {

                return new MyEquipmentResponse(List.of());
            }

            List<String> assetNames = assets.stream()
                    .map(Asset::getName)
                    .toList();

            return new MyEquipmentResponse(assetNames);
        };
    }


    // ==========================================
    // return a assest to company
    // ==========================================
    public record ReturnAssetRequest(String employeeId, String assetName, String reason) {}
    public record ReturnAssetResponse(String status, String nextStepsInstructions) {}

    @Bean
    @Description("Initiates a return process for a company asset currently assigned to the employee.")
    public Function<ReturnAssetRequest, ReturnAssetResponse> returnAssetTool() {

        return request -> {

            try {

                assetService.initiateReturn(
                        request.employeeId(),
                        request.assetName()
                );

                return new ReturnAssetResponse(
                        "SUCCESS",
                        "Return initiated successfully for " + request.assetName()
                );

            } catch (Exception e) {

                return new ReturnAssetResponse(
                        "FAILED",
                        e.getMessage()
                );
            }
        };
    }

}
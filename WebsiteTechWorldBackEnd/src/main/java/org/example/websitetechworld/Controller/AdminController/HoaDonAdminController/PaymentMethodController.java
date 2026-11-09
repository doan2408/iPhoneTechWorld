package org.example.websitetechworld.Controller.AdminController.HoaDonAdminController;

import org.example.websitetechworld.Dto.Response.AdminResponse.AdminResponseHoaDon.PaymentMethodResponse;
import org.example.websitetechworld.Services.AdminServices.HoaDonAdminServices.PaymentMethod.PaymentMethodServices;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/payment-methods")
public class PaymentMethodController {
    private final PaymentMethodServices paymentMethodServices;

    public PaymentMethodController(PaymentMethodServices paymentMethodServices) {
        this.paymentMethodServices = paymentMethodServices;
    }

    @GetMapping
    public ResponseEntity<List<PaymentMethodResponse>> getAllPaymentMethods() {
        List<PaymentMethodResponse> paymentMethods = paymentMethodServices.getPaymentMethoOffine();
        System.out.println(paymentMethods);
        return ResponseEntity.ok(paymentMethods);
    }
}

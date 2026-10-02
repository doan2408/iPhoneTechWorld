package org.example.websitetechworld.Controller.ClientController;

import lombok.RequiredArgsConstructor;
import org.example.websitetechworld.Services.ClientServices.SanPhamClientServices.SanPhamClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
public class TrangChuController {
    private final SanPhamClientService clientService;

    @GetMapping("/home")
    public ResponseEntity<?> getSanPham() {
        return ResponseEntity.ok(clientService.getAllSanPham());
    }
}

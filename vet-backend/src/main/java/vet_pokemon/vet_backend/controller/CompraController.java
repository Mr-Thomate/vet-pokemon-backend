package vet_pokemon.vet_backend.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import vet_pokemon.vet_backend.service.CompraService;

@RestController
@RequestMapping("/api/v1/ventas")
@ConditionalOnProperty(
    name = "checkout.demo.enabled",
    havingValue = "true"
)
public class CompraController {

    private final CompraService compraService;

    public CompraController(CompraService compraService) {
        this.compraService = compraService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<CompraService.Resultado> comprar(
        @RequestBody CompraService.Solicitud solicitud
    ) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(compraService.comprar(solicitud));
    }
}
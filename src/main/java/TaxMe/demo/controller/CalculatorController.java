package TaxMe.demo.controller;

import TaxMe.demo.dto.CalculationRequest;
import TaxMe.demo.dto.CalculationResult;
import TaxMe.demo.service.CalculatorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/calculator")
@RequiredArgsConstructor
public class CalculatorController {

    private final CalculatorService calculatorService;

    @PostMapping("/estimate")
    public ResponseEntity<CalculationResult> estimate(@Valid @RequestBody CalculationRequest request) {
        return ResponseEntity.ok(calculatorService.calculate(request));
    }
}

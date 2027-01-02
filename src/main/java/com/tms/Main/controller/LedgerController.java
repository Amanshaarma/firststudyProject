package com.tms.Main.controller;

import com.tms.Main.Dto.LedgerRequestDTO;
import com.tms.Main.Dto.LedgerResponseDTO;
import com.tms.Main.Service.LedgerService;
import com.tms.Main.enumData.GroupType;
import com.tms.Main.response.ApiResponsePattern;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ledgers")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    // ✅ POST
    @PostMapping
    public ResponseEntity<ApiResponsePattern<LedgerResponseDTO>> addLedger(
            @Valid @RequestBody LedgerRequestDTO request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponsePattern.success(
                        ledgerService.addLedger(request),
                        "Ledger added successfully"));
    }


    //GET All
    @GetMapping
    public ResponseEntity<ApiResponsePattern<List<Map<String, Object>>>> getAllLedgers(
            @RequestParam(required = true) Long companyId,
            @RequestParam(required = false) List<String> select,   // ✅ column names
            @RequestParam(required = false) List<GroupType> groupType) {

        return ResponseEntity.ok(
                ApiResponsePattern.success(
                        ledgerService.getAllLedgers(
                                companyId, select, groupType)));
    }

    // GET by ID
    @GetMapping("/{ledgerId}")
    public ResponseEntity<ApiResponsePattern<Map<String, Object>>> getLedgerById(
            @PathVariable Long ledgerId,
            @RequestParam(required = true) Long companyId,
            @RequestParam(required = false) List<String> select) {  // ✅ column names

        return ResponseEntity.ok(
                ApiResponsePattern.success(
                        ledgerService.getLedgerById(ledgerId,companyId, select)));
    }

    // ✅ UPDATE
    @PutMapping("/{ledgerId}")
    public ResponseEntity<ApiResponsePattern<LedgerResponseDTO>> updateLedger(
            @PathVariable Long ledgerId,
            @Valid @RequestBody LedgerRequestDTO request) {
        return ResponseEntity.ok(
                ApiResponsePattern.success(
                        ledgerService.updateLedger(ledgerId, request),
                        "Ledger updated successfully"));
    }

    // ✅ DELETE
    @DeleteMapping("/{ledgerId}")
    public ResponseEntity<ApiResponsePattern<Object>> deleteLedger(
            @PathVariable Long ledgerId,
            @RequestParam(required = true) Long companyId) {
        ledgerService.deleteLedger(ledgerId, companyId);
        return ResponseEntity.ok(
                ApiResponsePattern.success(null, "Ledger deleted successfully"));
    }
}

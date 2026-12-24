package com.tms.Main.controller;

import com.tms.Main.Dto.LrPartyRequestDto;
import com.tms.Main.Dto.LrPartyResponseDto;
import com.tms.Main.Service.LrPartyService;
import com.tms.Main.response.ApiResponsePattern;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lr-parties")
@RequiredArgsConstructor
public class LrPartyController {

    private final LrPartyService service;


    // GET: By id
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponsePattern<Map<String, Object>>> getById(
            @PathVariable("id") Long id,
            @RequestParam("companyId") Long companyId,
            @RequestParam(name = "fields", required = false) List<String> fields) {
        return ResponseEntity.ok(
                ApiResponsePattern.success(
                        service.getById(id, companyId, fields),
                        "Lr party fetched successfully"));
    }

    // GET: All
    @GetMapping
    public ResponseEntity<ApiResponsePattern<List<Map<String, Object>>>> getAll(
            @RequestParam("companyId") Long companyId,
            @RequestParam(name = "fields", required = false) List<String> fields) {
        return ResponseEntity.ok(
                ApiResponsePattern.success(
                        service.getAll(companyId, fields), "All Lr Parties fetched successfully"));
    }

    // POST
    @PostMapping
    public ResponseEntity<ApiResponsePattern<LrPartyResponseDto>> create(
            @Valid @RequestBody LrPartyRequestDto request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponsePattern.success(
                        service.create(request),
                        "Lr party added successfully"));
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponsePattern<LrPartyResponseDto>> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody LrPartyRequestDto request) {
        return ResponseEntity.ok(
                ApiResponsePattern.success(
                        service.update(id, request),
                        "Lr party updated successfully"));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponsePattern<Object>> delete(
            @PathVariable("id") Long id,
            @RequestParam("companyId") Long companyId) {
        service.delete(id, companyId);

        return ResponseEntity.ok(
                ApiResponsePattern.success(null, "Ledger deleted successfully"));
    }
}
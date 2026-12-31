package com.tms.Main.controller;

import com.tms.Main.Dto.LrPartyResponseDto;
import com.tms.Main.Dto.LrRequestDTO;
import com.tms.Main.Dto.LrResponseDTO;
import com.tms.Main.Dto.LrUpdateDTO;
import com.tms.Main.Service.LrBookService;
import com.tms.Main.response.ApiResponsePattern;
import com.tms.Main.util.PageableResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lr-book")
@RequiredArgsConstructor
public class LrBookController {

    private final LrBookService lrBookService;

    // GET: By Id
    @GetMapping("/{lrId}")
    public ResponseEntity<ApiResponsePattern<LrResponseDTO>> getById(
            @PathVariable Long lrId,
            @RequestParam Long companyId) {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponsePattern.success(
                        lrBookService.getLrById(lrId, companyId),
                        "LR fetched successfully"
                ));
    }

    // GET: All
    @GetMapping
    public ResponseEntity<ApiResponsePattern<PageableResponse>> getAll(
            @RequestParam Long companyId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(defaultValue = "false") boolean withoutTrip,
            @RequestParam(required = false) List<String> fields,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponsePattern.success(
                        lrBookService.getAll(companyId, from, to, vehicleId, withoutTrip, fields, page, size),
                        "All LRs fetched successfully"
                ));
    }

    // POST
    @PostMapping
    public ResponseEntity<ApiResponsePattern<Long>> createLr(@Valid @RequestBody LrRequestDTO request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponsePattern.success(
                        lrBookService.createLr(request),
                        "Lr added successfully"));
    }

    // PUT
    @PutMapping("/{lrId}")
    public ResponseEntity<ApiResponsePattern<Map<String, Object>>> update(
            @PathVariable Long lrId,
            @Valid @RequestBody LrUpdateDTO request) {
        Long version = lrBookService.updateLr(lrId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponsePattern.success(
                        Map.of("lrId", lrId, "version", version),
                        "Lr added successfully"));
    }

    // DELETE
    @DeleteMapping("/{lrId}")
    public ResponseEntity<ApiResponsePattern<Object>> delete(
            @PathVariable Long lrId,
            @RequestParam Long companyId,
            @RequestParam Long version) {

        lrBookService.deleteLr(lrId, companyId, version);

        return ResponseEntity.ok(
                ApiResponsePattern.success(null, "LR deleted successfully"));
    }
}

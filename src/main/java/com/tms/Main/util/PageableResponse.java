package com.tms.Main.util;

import java.util.List;
import java.util.Map;

public record PageableResponse(
        List<Map<String, Object>> content,
        Integer page,
        Integer size,
        long totalElements,
        int totalPages
) {}

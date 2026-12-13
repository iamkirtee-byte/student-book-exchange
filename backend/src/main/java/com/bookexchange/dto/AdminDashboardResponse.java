package com.bookexchange.dto;

import java.util.Map;

public record AdminDashboardResponse(long students, long books, long openRequests,
                                     Map<String, Long> booksByStatus) { }

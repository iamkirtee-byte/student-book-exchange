package com.bookexchange.dto;

import java.util.List;

public record DashboardResponse(long myListings, long availableListings, long pendingRequests,
                                long activeBorrowings, List<BookResponse> recentBooks) { }

package com.bookexchange.dto;

import com.bookexchange.enums.RequestType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RequestCreateRequest(@NotNull RequestType requestType, Long offeredBookId, LocalDate expectedReturnDate) { }

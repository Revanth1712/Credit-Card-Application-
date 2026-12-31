package com.creditflow.rating.dto;

import com.creditflow.rating.enums.ScoreSource;
import java.time.LocalDateTime;

public record CreditScoreResponse(

    String customerId,
    Integer creditScore,
    ScoreSource scoreSource,
    LocalDateTime updatedAt

) {}
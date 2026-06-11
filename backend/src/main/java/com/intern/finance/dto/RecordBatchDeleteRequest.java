package com.intern.finance.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class RecordBatchDeleteRequest {

    @NotEmpty
    private List<Long> ids;
}

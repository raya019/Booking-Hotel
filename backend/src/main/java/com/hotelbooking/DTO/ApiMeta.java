package com.hotelbooking.DTO;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class ApiMeta {

    private Integer page;
    private Integer limit;
    private Integer totalPage;
    private Long totalData;
    private Boolean hasNext;
    private Boolean hasPrevious;
}

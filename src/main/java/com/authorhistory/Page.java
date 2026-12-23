package com.authorhistory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** One page of an API response. Both endpoints use this same envelope. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Page<T>(
        int page,
        @JsonProperty("total_pages") int totalPages,
        List<T> data) {

    public Page {
        data = data == null ? List.of() : data;
    }
}

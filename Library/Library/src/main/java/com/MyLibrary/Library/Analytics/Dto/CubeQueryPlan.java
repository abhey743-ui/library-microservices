package com.MyLibrary.Library.Analytics.Dto;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;



public record CubeQueryPlan(

        Boolean isQueryPossible,

        List<String> measures,

        List<String> dimensions,

        List<CubeFilter> filters,

        Map<String, String> order,

        Integer limit,

        String whyNotQueryPossible

) {

    public record CubeFilter(
            String member,
            String operator,
            List<String> values
    ) {}
}
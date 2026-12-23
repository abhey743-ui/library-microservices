package com.MyLibrary.Library.GraphNodesDto;
import lombok.Data;

@Data
public class RagDecisionDto {
    private Boolean isItAnalyticsQuery;
    private Boolean isItNormalRagQuery;
    private Boolean isItNormalToolCallingQuery;

}

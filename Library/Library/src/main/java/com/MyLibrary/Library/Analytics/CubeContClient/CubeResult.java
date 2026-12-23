package com.MyLibrary.Library.Analytics.CubeContClient;

import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;


public record CubeResult(JsonNode data) {

    public int rowCount() {
        return data == null ? 0 : data.size();
    }

    public boolean isEmpty() {
        return rowCount() == 0;
    }

}
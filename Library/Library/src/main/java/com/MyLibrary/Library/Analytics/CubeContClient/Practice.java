package com.MyLibrary.Library.Analytics.CubeContClient;

import tools.jackson.databind.ObjectMapper;

import java.util.Map;

public class Practice {

    public static void main(String[] args) {
        String json = """
        {
    "id": 101,
    "name": "Alex",
    "age": 25,
    "active": true,
    "skills": ["Java", "Spring Boot"],
    "address": {
        "city": "London",
        "country": "UK"
    }
}
""";

        ObjectMapper object= new ObjectMapper();
        Map<String,Object>  data = object.readValue(json,Map.class);
        object.writeValueAsString(data);
        object.readTree(json);
    }



}

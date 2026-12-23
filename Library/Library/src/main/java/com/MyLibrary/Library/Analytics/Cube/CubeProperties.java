package com.MyLibrary.Library.Analytics.Cube;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.time.Duration;


@ConfigurationProperties(prefix = "cube")
public record CubeProperties(
        String url,
        Duration connectTimeout,
        Duration readTimeout
) {
    public CubeProperties {

        if (connectTimeout == null) connectTimeout = Duration.ofSeconds(3);
        if (readTimeout == null) readTimeout = Duration.ofSeconds(30);
    }
}
package com.DataIngestion.SecurityUtils;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "permission")
public class PermissionConfiguredData extends HashMap<String, List<String>> {

}

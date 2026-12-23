package com.MyLibrary.Library.SecutiyUtilities;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;




@Component
@ConfigurationProperties(prefix = "permissions")
public class PermissionProperties extends HashMap<String, List<String>> {

}
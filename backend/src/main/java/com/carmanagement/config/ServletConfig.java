package com.carmanagement.config;

import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ServletComponentScan(basePackages = "com.carmanagement.servlet")
public class ServletConfig {
    // This enables @WebServlet annotation scanning
}


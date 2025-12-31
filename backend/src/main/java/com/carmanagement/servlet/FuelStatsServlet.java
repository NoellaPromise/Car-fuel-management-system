package com.carmanagement.servlet;

import com.carmanagement.exception.CarNotFoundException;
import com.carmanagement.model.FuelStats;
import com.carmanagement.service.CarService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import java.io.IOException;

@WebServlet(name = "FuelStatsServlet", urlPatterns = "/servlet/fuel-stats")
public class FuelStatsServlet extends HttpServlet {
    
    private CarService carService;
    private ObjectMapper objectMapper;
    
    @Override
    public void init() throws ServletException {
        super.init();
        // Get CarService bean from Spring context
        WebApplicationContext context = WebApplicationContextUtils
                .getWebApplicationContext(getServletContext());
        if (context != null) {
            carService = context.getBean(CarService.class);
        }
        objectMapper = new ObjectMapper();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. Manually parse carId from query parameter
        String carIdParam = request.getParameter("carId");
        
        // 2. Validate carId is present and is a valid number
        if (carIdParam == null || carIdParam.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"carId parameter is required\"}");
            return;
        }
        
        try {
            Long carId = Long.parseLong(carIdParam);
            
            // 3. Call service to get stats
            FuelStats stats = carService.getFuelStats(carId);
            
            // 4. Manually set response headers
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setStatus(HttpServletResponse.SC_OK);
            
            // 5. Convert stats to JSON using ObjectMapper
            String json = objectMapper.writeValueAsString(stats);
            
            // 6. Write response
            response.getWriter().write(json);
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Invalid carId format\"}");
        } catch (CarNotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}


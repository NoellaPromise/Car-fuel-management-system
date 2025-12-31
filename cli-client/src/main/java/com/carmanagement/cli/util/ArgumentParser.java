package com.carmanagement.cli.util;

import java.util.HashMap;
import java.util.Map;

public class ArgumentParser {
    private final Map<String, String> arguments;
    
    public ArgumentParser(String[] args) {
        this.arguments = new HashMap<>();
        parseArguments(args);
    }
    
    private void parseArguments(String[] args) {
        // Parse args in format: --key value --key2 value2
        for (int i = 0; i < args.length; i++) {
            if (args[i].startsWith("--") && i + 1 < args.length) {
                String key = args[i].substring(2); // Remove "--"
                String value = args[++i];
                arguments.put(key, value);
            }
        }
    }
    
    public String getString(String key) {
        return arguments.get(key);
    }
    
    public int getInt(String key) {
        String value = arguments.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required argument: --" + key);
        }
        return Integer.parseInt(value);
    }
    
    public long getLong(String key) {
        String value = arguments.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required argument: --" + key);
        }
        return Long.parseLong(value);
    }
    
    public double getDouble(String key) {
        String value = arguments.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required argument: --" + key);
        }
        return Double.parseDouble(value);
    }
    
    public boolean hasArgument(String key) {
        return arguments.containsKey(key);
    }
}


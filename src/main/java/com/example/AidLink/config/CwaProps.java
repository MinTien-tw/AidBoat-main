package com.example.AidLink.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@ConfigurationProperties(prefix = "cwa")
public class CwaProps {
    
    private String baseUrl;
    private String apiKey;

    private Dataset dataset = new Dataset();

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public Dataset getDataset() {
        return dataset;
    }

    public void setDataset(Dataset dataset) {
        this.dataset = dataset;
    }

    @Data
    public static class Dataset {
        private String forecast36h;
        private String rainfall;
        private String eqFelt;
    }
}

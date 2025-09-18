package com.example.AidLink.service;

import com.example.AidLink.config.CwaProps;
import com.example.AidLink.entity.DisasterInfo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import javax.net.ssl.*;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class CwaApiService {
    
    private static final Logger logger = LoggerFactory.getLogger(CwaApiService.class);
    
    @Autowired
    private CwaProps cwaProps;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public CwaApiService() {
        // 配置忽略 SSL 憑證驗證
        disableSSLVerification();
        
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * 禁用 SSL 憑證驗證（僅用於開發環境）
     */
    private void disableSSLVerification() {
        try {
            // 創建信任所有憑證的 TrustManager
            TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[0];
                    }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                }
            };
            
            // 創建忽略主機名稱驗證的 HostnameVerifier
            HostnameVerifier allHostsValid = (hostname, session) -> true;
            
            // 配置 SSL 上下文
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
            
            logger.info("SSL 憑證驗證已禁用（僅用於開發環境）");
            
        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            logger.error("配置 SSL 時發生錯誤: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 取得36小時天氣預報
     */
    public List<DisasterInfo> getWeatherForecast() {
        try {
            String url = buildApiUrl(cwaProps.getDataset().getForecast36h());
            logger.info("呼叫中央氣象局天氣預報API: {}", url);
            
            JsonNode response = callCwaApi(url);
            if (response == null) return new ArrayList<>();
            
            return parseWeatherForecast(response);
            
        } catch (Exception e) {
            logger.error("取得天氣預報時發生錯誤: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 取得即時雨量資料
     */
    public List<DisasterInfo> getRainfallData() {
        try {
            String url = buildApiUrl(cwaProps.getDataset().getRainfall());
            logger.info("呼叫中央氣象局雨量API: {}", url);
            
            JsonNode response = callCwaApi(url);
            if (response == null) return new ArrayList<>();
            
            return parseRainfallData(response);
            
        } catch (Exception e) {
            logger.error("取得雨量資料時發生錯誤: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 取得顯著有感地震資料
     */
    public List<DisasterInfo> getEarthquakeData() {
        try {
            String url = buildApiUrl(cwaProps.getDataset().getEqFelt());
            logger.info("呼叫中央氣象局地震API: {}", url);
            
            JsonNode response = callCwaApi(url);
            if (response == null) return new ArrayList<>();
            
            return parseEarthquakeData(response);
            
        } catch (Exception e) {
            logger.error("取得地震資料時發生錯誤: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 取得所有災害資訊
     */
    public List<DisasterInfo> getAllDisasterInfo() {
        List<DisasterInfo> allDisasters = new ArrayList<>();
        
        logger.info("開始取得所有災害資訊...");
        
        // 取得各種災害資訊
        List<DisasterInfo> weatherDisasters = getWeatherForecast();
        logger.info("天氣預報災害資訊: {} 筆", weatherDisasters.size());
        
        List<DisasterInfo> rainfallDisasters = getRainfallData();
        logger.info("雨量災害資訊: {} 筆", rainfallDisasters.size());
        
        List<DisasterInfo> earthquakeDisasters = getEarthquakeData();
        logger.info("地震災害資訊: {} 筆", earthquakeDisasters.size());
        
        allDisasters.addAll(weatherDisasters);
        allDisasters.addAll(rainfallDisasters);
        allDisasters.addAll(earthquakeDisasters);
        
        // 按風險等級排序
        allDisasters.sort((a, b) -> Integer.compare(b.getRiskValue(), a.getRiskValue()));
        
        logger.info("總共取得 {} 筆災害資訊", allDisasters.size());
        
        return allDisasters;
    }
    
    /**
     * 建立API URL
     */
    private String buildApiUrl(String dataset) {
        return UriComponentsBuilder
            .fromHttpUrl(cwaProps.getBaseUrl() + "/" + dataset)
            .queryParam("Authorization", cwaProps.getApiKey())
            .queryParam("format", "JSON")
            .toUriString();
    }
    
    /**
     * 呼叫中央氣象局API
     */
    private JsonNode callCwaApi(String url) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>("", headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                String.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return objectMapper.readTree(response.getBody());
            } else {
                logger.error("呼叫中央氣象局API失敗，狀態碼: {}, 回應: {}", response.getStatusCode(), response.getBody());
            }
            
        } catch (Exception e) {
            logger.error("呼叫中央氣象局API時發生錯誤: {}", e.getMessage(), e);
        }
        
        return null;
    }
    
    /**
     * 解析天氣預報資料
     */
    private List<DisasterInfo> parseWeatherForecast(JsonNode response) {
        List<DisasterInfo> disasters = new ArrayList<>();
        
        try {
            logger.info("開始解析天氣預報資料...");
            logger.info("完整API回應: {}", response.toString());
            
            if (response.has("records")) {
                logger.info("找到 records 節點");
                if (response.get("records").has("location")) {
                    JsonNode locations = response.get("records").get("location");
                    logger.info("找到 {} 個地區", locations.size());
                    
                    for (JsonNode location : locations) {
                        String locationName = location.path("locationName").asText();
                        logger.info("處理地區: {}", locationName);
                        
                        if (location.has("weatherElement")) {
                            JsonNode weatherElements = location.get("weatherElement");
                            logger.info("地區 {} 有 {} 個天氣元素", locationName, weatherElements.size());
                            
                            for (JsonNode element : weatherElements) {
                                String elementName = element.path("elementName").asText();
                                logger.info("天氣元素: {}", elementName);
                                
                                if ("Wx".equals(elementName) && element.has("time")) {
                                    JsonNode times = element.get("time");
                                    logger.info("地區 {} 有 {} 個時間點的天氣資料", locationName, times.size());
                                    
                                    for (JsonNode time : times) {
                                        String weatherDesc = time.path("parameter").path("parameterName").asText();
                                        logger.info("地區: {}, 天氣: {}", locationName, weatherDesc);
                                        
                                        // 判斷是否為災害性天氣
                                        if (isDisasterWeather(weatherDesc)) {
                                            DisasterInfo disaster = createDisasterInfo(
                                                getDisasterType(weatherDesc),
                                                "天氣警報 - " + locationName,
                                                locationName + "地區" + weatherDesc + "，請注意防災",
                                                locationName,
                                                locationName,
                                                assessWeatherRisk(weatherDesc),
                                                "中等",
                                                "CWA API",
                                                time.toString(),
                                                LocalDateTime.now().plusHours(36)
                                            );
                                            
                                            disasters.add(disaster);
                                            logger.info("新增天氣災害資訊: {} - {}", locationName, weatherDesc);
                                        } else {
                                            logger.info("天氣 {} 不屬於災害性天氣", weatherDesc);
                                        }
                                    }
                                }
                            }
                        } else {
                            logger.warn("地區 {} 沒有天氣元素", locationName);
                        }
                    }
                } else {
                    logger.warn("records 節點中沒有 location 子節點");
                }
            } else {
                logger.warn("API 回應中沒有 records 節點");
                logger.info("可用的根節點: {}", response.fieldNames());
            }
            
        } catch (Exception e) {
            logger.error("解析天氣預報資料時發生錯誤: {}", e.getMessage(), e);
        }
        
        logger.info("天氣預報解析完成，共找到 {} 筆災害資訊", disasters.size());
        return disasters;
    }
    
    /**
     * 解析雨量資料
     */
    private List<DisasterInfo> parseRainfallData(JsonNode response) {
        List<DisasterInfo> disasters = new ArrayList<>();
        
        try {
            if (response.has("records") && response.get("records").has("location")) {
                JsonNode locations = response.get("records").get("location");
                
                for (JsonNode location : locations) {
                    String locationName = location.path("locationName").asText();
                    
                    if (location.has("weatherElement")) {
                        JsonNode weatherElements = location.get("weatherElement");
                        
                        for (JsonNode element : weatherElements) {
                            String elementName = element.path("elementName").asText();
                            
                            if ("RAIN".equals(elementName) && element.has("time")) {
                                JsonNode times = element.get("time");
                                
                                for (JsonNode time : times) {
                                    String rainValue = time.path("elementValue").path("value").asText();
                                    
                                    if (!rainValue.equals("0") && !rainValue.equals("-999")) {
                                        double rainAmount = Double.parseDouble(rainValue);
                                        
                                        if (rainAmount > 50) { // 大雨標準
                                            DisasterInfo disaster = createDisasterInfo(
                                                "豪雨",
                                                "豪雨警報 - " + locationName,
                                                locationName + "地區降雨量達" + rainAmount + "mm，請注意防災",
                                                locationName,
                                                locationName,
                                                assessRainfallRisk(rainAmount),
                                                assessRainfallSeverity(rainAmount),
                                                "CWA API",
                                                time.toString(),
                                                LocalDateTime.now().plusHours(24)
                                            );
                                            
                                            disasters.add(disaster);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
        } catch (Exception e) {
            logger.error("解析雨量資料時發生錯誤: {}", e.getMessage(), e);
        }
        
        return disasters;
    }
    
    /**
     * 解析地震資料
     */
    private List<DisasterInfo> parseEarthquakeData(JsonNode response) {
        List<DisasterInfo> disasters = new ArrayList<>();
        
        try {
            if (response.has("records") && response.get("records").has("earthquake")) {
                JsonNode earthquakes = response.get("records").get("earthquake");
                
                for (JsonNode earthquake : earthquakes) {
                    String reportContent = earthquake.path("reportContent").asText();
                    String magnitude = earthquake.path("magnitude").path("magnitudeValue").asText();
                    String depth = earthquake.path("depth").path("depthValue").asText();
                    String location = earthquake.path("epicenter").path("epicenterName").asText();
                    
                    if (!magnitude.equals("-999")) {
                        double magValue = Double.parseDouble(magnitude);
                        
                        if (magValue >= 4.0) { // 有感地震標準
                            DisasterInfo disaster = createDisasterInfo(
                                "地震",
                                "地震警報 - " + location,
                                location + "地區發生規模" + magnitude + "地震，深度" + depth + "公里",
                                location,
                                location,
                                assessEarthquakeRisk(magValue),
                                assessEarthquakeSeverity(magValue),
                                "CWA API",
                                earthquake.toString(),
                                LocalDateTime.now().plusHours(6)
                            );
                            
                            disasters.add(disaster);
                        }
                    }
                }
            }
            
        } catch (Exception e) {
            logger.error("解析地震資料時發生錯誤: {}", e.getMessage(), e);
        }
        
        return disasters;
    }
    
    /**
     * 建立災害資訊物件
     */
    private DisasterInfo createDisasterInfo(String type, String title, String description, 
                                          String location, String county, String riskLevel, 
                                          String severityLevel, String dataSource, 
                                          String apiResponse, LocalDateTime expiryDate) {
        DisasterInfo disaster = new DisasterInfo();
        disaster.setDisasterType(type);
        disaster.setTitle(title);
        disaster.setDescription(description);
        disaster.setLocation(location);
        disaster.setCounty(county);
        disaster.setRiskLevel(riskLevel);
        disaster.setSeverityLevel(severityLevel);
        disaster.setDataSource(dataSource);
        disaster.setApiResponse(apiResponse);
        disaster.setExpiryDate(expiryDate);
        
        return disaster;
    }
    
    /**
     * 根據天氣描述判斷災害類型
     */
    private String getDisasterType(String weatherDesc) {
        if (weatherDesc.contains("豪雨") || weatherDesc.contains("暴雨") || weatherDesc.contains("大雨")) {
            return "豪雨";
        } else if (weatherDesc.contains("颱風")) {
            return "颱風";
        } else if (weatherDesc.contains("寒流") || weatherDesc.contains("冷")) {
            return "寒流";
        } else if (weatherDesc.contains("雷") || weatherDesc.contains("強風")) {
            return "強風雷雨";
        } else if (weatherDesc.contains("雪") || weatherDesc.contains("冰")) {
            return "冰雪";
        } else if (weatherDesc.contains("霧") || weatherDesc.contains("霾") || weatherDesc.contains("沙塵")) {
            return "能見度不良";
        } else {
            return "天氣預報";
        }
    }
    
    /**
     * 判斷是否為災害性天氣
     */
    private boolean isDisasterWeather(String weatherDesc) {
        // 放寬災害判斷條件，包含更多天氣類型
        String[] disasterKeywords = {"雷", "雨", "雪", "霧", "霾", "沙塵", "強風", "大雨", "豪雨", "暴雨", "颱風", "寒流"};
        
        logger.debug("檢查天氣描述: {}", weatherDesc);
        
        for (String keyword : disasterKeywords) {
            if (weatherDesc.contains(keyword)) {
                logger.debug("發現災害關鍵字: {}", keyword);
                return true;
            }
        }
        
        // 如果沒有找到災害關鍵字，也記錄一下
        logger.debug("未發現災害關鍵字，天氣描述: {}", weatherDesc);
        return false;
    }
    
    /**
     * 評估天氣風險等級
     */
    private String assessWeatherRisk(String weatherDesc) {
        if (weatherDesc.contains("雷") || weatherDesc.contains("強風")) return "高";
        if (weatherDesc.contains("雨") || weatherDesc.contains("雪")) return "中";
        return "低";
    }
    
    /**
     * 評估雨量風險等級
     */
    private String assessRainfallRisk(double rainAmount) {
        if (rainAmount > 200) return "極高";
        if (rainAmount > 100) return "高";
        if (rainAmount > 50) return "中";
        return "低";
    }
    
    /**
     * 評估雨量災害等級
     */
    private String assessRainfallSeverity(double rainAmount) {
        if (rainAmount > 200) return "緊急";
        if (rainAmount > 100) return "嚴重";
        if (rainAmount > 50) return "中等";
        return "輕微";
    }
    
    /**
     * 評估地震風險等級
     */
    private String assessEarthquakeRisk(double magnitude) {
        if (magnitude >= 6.0) return "極高";
        if (magnitude >= 5.0) return "高";
        if (magnitude >= 4.0) return "中";
        return "低";
    }
    
    /**
     * 評估地震災害等級
     */
    private String assessEarthquakeSeverity(double magnitude) {
        if (magnitude >= 6.0) return "緊急";
        if (magnitude >= 5.0) return "嚴重";
        if (magnitude >= 4.0) return "中等";
        return "輕微";
    }
}

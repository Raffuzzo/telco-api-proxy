package com.raffa.telco.api.proxy.core.client;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.accenture.opco.api.proxy.dao.OpcoApiConfiguration;
import com.accenture.sdp.core.client.BaseClient;
import com.accenture.sdp.core.client.ClientResponse;
import com.accenture.sdp.core.client.exception.SdpClientException;
import com.raffa.telco.api.proxy.core.utils.OpcoApiProxyConstants;

public class OpcoBaseClient extends BaseClient {
    private static final Logger logger = LogManager.getLogger(OpcoBaseClient.class);
    

    
    // THREAD LOCAL PER AGGIORNARE LE VARIABILI CONCORRENTI
    private static final ThreadLocal<CallLogDetails> callLogDetails = new ThreadLocal<>();
    
    public OpcoBaseClient() {
        super();
    }
    
    public ClientResponse executeCall(OpcoApiConfiguration apiConfig, String payload, Map<String, String> headers)
            throws SdpClientException, Exception {
        
        // DETTAGLIO LOG
        CallLogDetails logDetails = new CallLogDetails();
        callLogDetails.set(logDetails);
        
        OpcoBaseConfiguration config = new OpcoBaseConfiguration(apiConfig);
        String url = apiConfig.getStubEnabled() ? apiConfig.getStubUrl() : apiConfig.getApiHostname() + apiConfig.getApiEndpointPath();
        
        //METTO NEI LOG DETAILS LA REQ 
        logDetails.setRequestPayload(payload);
        logDetails.setUrl(url);
        logDetails.setStartTime(System.currentTimeMillis());
        
        // SETTO IL TIMESTAMP PER LA CHIAMATA NEL FORMATO CON L ORARIO ISODATETIME
        String callTimestamp = Instant.ofEpochMilli(System.currentTimeMillis())
                .atZone(ZoneOffset.systemDefault())
                .format(OpcoApiProxyConstants.ISO_DATETIME_FORMAT);
        logDetails.setCallTimestamp(callTimestamp);
        
        OpcoApiProxyConstants.HTTP_METHOD httpMethod;
        try {
            httpMethod = OpcoApiProxyConstants.HTTP_METHOD.valueOf(apiConfig.getHttpMethod().name().toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.error("Invalid HTTP method: {}", apiConfig.getHttpMethod());
            throw new SdpClientException("Invalid HTTP method: " + apiConfig.getHttpMethod(), e);
        }
        
        logger.debug("Executing {} call to URL: {}, payload: {}, timestamp: {}", httpMethod, url, payload, callTimestamp);
        
        ClientResponse response = null;
        try {
            switch (httpMethod) {
                case POST:
                    response = doPost(config, url, headers, payload);
                    break;
                case GET:
                    response = doGet(config, url, headers, null);
                    break;
                case DELETE:
                    response = doDelete(config, url, headers, null);
                    break;
                case PATCH:
                    response = doPatch(config, url, headers, payload);
                    break;
                case PUT:
                	response = doPut(config, url, headers, payload);
                	break;
                case OPTIONS:
                case HEAD:
                    logger.error("Unsupported HTTP method: {}", httpMethod);
                    throw new SdpClientException("Unsupported HTTP method: " + httpMethod);
                default:
                    logger.error("Unknown HTTP method: {}", httpMethod);
                    throw new SdpClientException("Unknown HTTP method: " + httpMethod);
            }
            
            logDetails.setEndTime(System.currentTimeMillis());
            logDetails.setStatusLine(response.getStatusLine().toString());
            logDetails.setResponseBody(response.getBody());
            logDetails.setSuccess(true);
            logDetails.getDuration();
            
            return response;
            
        } catch (Exception e) {
            logDetails.setEndTime(System.currentTimeMillis());
            logDetails.setErrorMessage(e.getMessage());
            logDetails.setSuccess(false);
            logDetails.getDuration();
            throw e;
        }
    }
    
    public static CallLogDetails getCallLogDetails() {
        return callLogDetails.get();
    }
    public static void clearCallLogDetails() {
        callLogDetails.remove();
    }
    
    public static class CallLogDetails {
        private String requestPayload;
        private String url;
        private long startTime;
        private long endTime;
        private String statusLine;
        private String responseBody;
        private String errorMessage;
        private boolean success;
        private String callTimestamp; 
        
        public String getRequestPayload() { return requestPayload; }
        public void setRequestPayload(String requestPayload) { this.requestPayload = requestPayload; }
        
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        
        public long getStartTime() { return startTime; }
        public void setStartTime(long startTime) { this.startTime = startTime; }
        
        public long getEndTime() { return endTime; }
        public void setEndTime(long endTime) { this.endTime = endTime; }
        
        public String getStatusLine() { return statusLine; }
        public void setStatusLine(String statusLine) { this.statusLine = statusLine; }
        
        public String getResponseBody() { return responseBody; }
        public void setResponseBody(String responseBody) { this.responseBody = responseBody; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getCallTimestamp() { return callTimestamp; }
        public void setCallTimestamp(String callTimestamp) { this.callTimestamp = callTimestamp; }
        
        public long getDuration() { return endTime - startTime; }
        
        public String buildLogString() {
            StringBuilder log = new StringBuilder();
            log.append("timestamp ").append(callTimestamp != null ? callTimestamp : "null");
            log.append(" | request ").append(requestPayload != null ? requestPayload : "null");
            log.append(" | getURI ").append(url);
            
            if (success) {
                log.append(" - statusLine ").append(statusLine);
                log.append(" - time: ").append(getDuration()).append("ms");
                log.append(" | response: ").append(responseBody != null ? responseBody : "null");
            } else {
                log.append(" - ERROR: ").append(errorMessage);
                log.append(" - time: ").append(getDuration()).append("ms");
            }
            
            return log.toString();
        }
    }
}
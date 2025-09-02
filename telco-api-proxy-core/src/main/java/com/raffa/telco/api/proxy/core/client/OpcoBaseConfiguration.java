package com.raffa.telco.api.proxy.core.client;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.accenture.opco.api.proxy.dao.OpcoApiConfiguration;
import com.accenture.sdp.core.client.configuration.Authentication;
import com.accenture.sdp.core.client.configuration.BaseConfiguration;
import com.fasterxml.jackson.core.type.TypeReference;
import com.raffa.telco.api.proxy.core.baseline.Utils;

public class OpcoBaseConfiguration extends BaseConfiguration {
    private static final Logger logger = LogManager.getLogger(OpcoBaseConfiguration.class);
    private final OpcoApiConfiguration config;

    public OpcoBaseConfiguration(OpcoApiConfiguration config) {
        super(config.getOpcoId());
        this.config = config;
        init();
    }

    private void init() {
        setApiHostName(config.getApiHostname());
        setConnectionTimeout(config.getConnectionTimeoutMs() != null ? config.getConnectionTimeoutMs() : 5000);
        setSocketTimeout(Utils.getIntFromJson(config.getExtraConfigs(), "socket_timeout_ms", 10000));
        setConnectionRequestTimeout(config.getTimeoutMs() != null ? config.getTimeoutMs() : 90000);
        setUseCertificate(config.getUseCertificate());
        setCertificatePath(config.getCertPath());
        setCertificatePassword(config.getCertPassword());
        setVerbose(true);
        setLogClassPackage(OpcoBaseClient.class);

        if (config.getAuthType() != null) {
            Authentication auth = new Authentication();
            switch (config.getAuthType()) {
                case "BEARER":
                    auth.setType(Authentication.AutenticationType.BEARER);
                    if (config.getAuthUrl() != null) {
                        setAuthorizationUrl(config.getAuthUrl());
                        auth.setParams(config.getAuthCredentials());
                    } else if (config.getAuthCredentials() != null) {
                        auth.setParams(config.getAuthCredentials());
                    }
                    auth.setGetTokenGoodRegex("2\\d\\d"); // 200-299
                    auth.setGetTokenRetryRegex("5\\d\\d|429"); // 500, 429
                    break;
                case "BASIC":
                    auth.setType(Authentication.AutenticationType.BASIC);
                    Map<String, String> credentials = Utils.parseJson(config.getAuthCredentials(), new TypeReference<Map<String, String>>() {});
                    auth.setConsumerKey(credentials.get("client_id"));
                    auth.setConsumerSecret(credentials.get("client_secret"));
                    auth.setGetTokenGoodRegex("2\\d\\d"); // 200-299
                    auth.setGetTokenRetryRegex("5\\d\\d|429"); // 500, 429
                    break;
                case "CUSTOM_HEADER":
                    auth.setType(Authentication.AutenticationType.CUSTOM_HEADER);
                    if (config.getHeaders() != null) {
                        logger.debug("Parsing headers: {}", config.getHeaders());
                        Map<String, String> headers = Utils.parseJson(config.getHeaders(), new TypeReference<Map<String, String>>() {});
                        auth.setExtraHeader(headers);
                        auth.setGetTokenGoodRegex("2\\d\\d"); // 200-299
                        auth.setGetTokenRetryRegex("5\\d\\d|429"); // 500, 429
                    }
                    break;
                default:
                    auth.setType(Authentication.AutenticationType.NONE);
                    auth.setGetTokenGoodRegex("2\\d\\d"); // 200-299
                    auth.setGetTokenRetryRegex("5\\d\\d|429"); // 500, 429
            }
            setAuthentication(auth);
        }
    }
}
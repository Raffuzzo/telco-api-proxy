package com.raffa.telco.api.proxy.dao;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Index;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Entity
@Table(name = "opco_api_configurations", 
       uniqueConstraints = {
           @UniqueConstraint(name = "opco_id", columnNames = {"opco_id", "api_id"})
       },
       indexes = {
           @Index(name = "idx_opco_api", columnList = "opco_id, api_id")
       })
public class OpcoApiConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @Column(name = "opco_id", nullable = false, columnDefinition = "INT(10) DEFAULT 0")
    private Integer opcoId;

    @NotNull
    @Size(max = 50)
    @Column(name = "opco_name", nullable = false, length = 50)
    private String opcoName;

    @NotNull
    @Size(max = 2)
    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @NotNull
    @Size(max = 50)
    @Column(name = "api_id", nullable = false, length = 50)
    private String apiId;

    @NotNull
    @Size(max = 255)
    @Column(name = "api_hostname", nullable = false, length = 255)
    private String apiHostname;

    @NotNull
    @Size(max = 255)
    @Column(name = "api_endpoint_path", nullable = false, length = 255)
    private String apiEndpointPath;

    @Size(max = 512)
    @Column(name = "stub_url", length = 512)
    private String stubUrl;

    @Column(name = "stub_enabled", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean stubEnabled = false;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "http_method", nullable = false)
    private HttpMethod httpMethod;

    @Size(max = 20)
    @Column(name = "auth_type", length = 20)
    private String authType;

    @Column(name = "auth_credentials", columnDefinition = "JSON")
    private String authCredentials;

    @Size(max = 255)
    @Column(name = "auth_url", length = 255)
    private String authUrl;

    @Column(name = "headers", columnDefinition = "JSON")
    private String headers;

    @Column(name = "use_certificate", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean useCertificate = false;

    @Size(max = 255)
    @Column(name = "cert_path", length = 255)
    private String certPath;

    @Size(max = 255)
    @Column(name = "cert_password", length = 255)
    private String certPassword;

    @Column(name = "timeout_ms", columnDefinition = "INT(10) DEFAULT 90000")
    private Integer timeoutMs = 90000;

    @Column(name = "connection_timeout_ms", columnDefinition = "INT(10) DEFAULT 5000")
    private Integer connectionTimeoutMs = 5000;

    @Column(name = "is_active", columnDefinition = "TINYINT(1) DEFAULT 1")
    private Boolean isActive = true;

    @Column(name = "extra_configs", columnDefinition = "TEXT")
    private String extraConfigs;

    public enum HttpMethod {
        GET, POST, PUT, DELETE, PATCH, OPTIONS, HEAD
    }

    public OpcoApiConfiguration() {}

    public OpcoApiConfiguration(Integer opcoId, String opcoName, String countryCode, 
                               String apiId, String apiHostname, String apiEndpointPath, 
                               HttpMethod httpMethod) {
        this.opcoId = opcoId;
        this.opcoName = opcoName;
        this.countryCode = countryCode;
        this.apiId = apiId;
        this.apiHostname = apiHostname;
        this.apiEndpointPath = apiEndpointPath;
        this.httpMethod = httpMethod;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getOpcoId() {
        return opcoId;
    }

    public void setOpcoId(Integer opcoId) {
        this.opcoId = opcoId;
    }

    public String getOpcoName() {
        return opcoName;
    }

    public void setOpcoName(String opcoName) {
        this.opcoName = opcoName;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getApiId() {
        return apiId;
    }

    public void setApiId(String apiId) {
        this.apiId = apiId;
    }

    public String getApiHostname() {
        return apiHostname;
    }

    public void setApiHostname(String apiHostname) {
        this.apiHostname = apiHostname;
    }

    public String getApiEndpointPath() {
        return apiEndpointPath;
    }

    public void setApiEndpointPath(String apiEndpointPath) {
        this.apiEndpointPath = apiEndpointPath;
    }

    public String getStubUrl() {
        return stubUrl;
    }

    public void setStubUrl(String stubUrl) {
        this.stubUrl = stubUrl;
    }

    public Boolean getStubEnabled() {
        return stubEnabled;
    }

    public void setStubEnabled(Boolean stubEnabled) {
        this.stubEnabled = stubEnabled;
    }

    public HttpMethod getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(HttpMethod httpMethod) {
        this.httpMethod = httpMethod;
    }

    public String getAuthType() {
        return authType;
    }

    public void setAuthType(String authType) {
        this.authType = authType;
    }

    public String getAuthCredentials() {
        return authCredentials;
    }

    public void setAuthCredentials(String authCredentials) {
        this.authCredentials = authCredentials;
    }

    public String getAuthUrl() {
        return authUrl;
    }

    public void setAuthUrl(String authUrl) {
        this.authUrl = authUrl;
    }

    public String getHeaders() {
        return headers;
    }

    public void setHeaders(String headers) {
        this.headers = headers;
    }

    public Boolean getUseCertificate() {
        return useCertificate;
    }

    public void setUseCertificate(Boolean useCertificate) {
        this.useCertificate = useCertificate;
    }

    public String getCertPath() {
        return certPath;
    }

    public void setCertPath(String certPath) {
        this.certPath = certPath;
    }

    public String getCertPassword() {
        return certPassword;
    }

    public void setCertPassword(String certPassword) {
        this.certPassword = certPassword;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public Integer getConnectionTimeoutMs() {
        return connectionTimeoutMs;
    }

    public void setConnectionTimeoutMs(Integer connectionTimeoutMs) {
        this.connectionTimeoutMs = connectionTimeoutMs;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getExtraConfigs() {
        return extraConfigs;
    }

    public void setExtraConfigs(String extraConfigs) {
        this.extraConfigs = extraConfigs;
    }

    @Override
    public String toString() {
        return "OpcoApiConfiguration{" +
                "id=" + id +
                ", opcoId=" + opcoId +
                ", opcoName='" + opcoName + '\'' +
                ", countryCode='" + countryCode + '\'' +
                ", apiId='" + apiId + '\'' +
                ", apiHostname='" + apiHostname + '\'' +
                ", apiEndpointPath='" + apiEndpointPath + '\'' +
                ", httpMethod=" + httpMethod +
                ", isActive=" + isActive +
                '}';
    }
}
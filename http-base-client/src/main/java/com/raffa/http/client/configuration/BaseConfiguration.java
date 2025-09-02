package com.raffa.http.client.configuration;

public class BaseConfiguration {

	protected Integer opcoId=-1;
	protected boolean verbose;
	protected Integer socketTimeout = 30000;
	protected Integer connectionTimeout = 10000;
	protected Integer connectionRequestTimeout = 30000;
	protected boolean useCertificate;
	protected String certificatePath;
	protected String certificatePassword;
	protected String authorizationUrl;
	protected Authentication authentication;
	protected String apiHostName;
	protected Class<?> logClassPackage;
	
	public Class<?> getLogClassPackage() {
		return logClassPackage;
	}
	public void setLogClassPackage(Class<?> logClassPackage) {
		this.logClassPackage = logClassPackage;
	}
	public BaseConfiguration(Integer opcoId){
		this.opcoId=opcoId;
	}
	public Integer getOpcoId() {
		return opcoId;
	}
	public void setOpcoId(Integer opcoId) {
		this.opcoId = opcoId;
	}
	public Integer getSocketTimeout() {
		return socketTimeout;
	}
	public void setSocketTimeout(Integer socketTimeout) {
		this.socketTimeout = socketTimeout;
	}
	public Integer getConnectionTimeout() {
		return connectionTimeout;
	}
	public void setConnectionTimeout(Integer connectionTimeout) {
		this.connectionTimeout = connectionTimeout;
	}
	public Integer getConnectionRequestTimeout() {
		return connectionRequestTimeout;
	}
	public void setConnectionRequestTimeout(Integer connectionRequestTimeout) {
		this.connectionRequestTimeout = connectionRequestTimeout;
	}
	public boolean isUseCertificate() {
		return useCertificate;
	}
	public void setUseCertificate(boolean useCertificate) {
		this.useCertificate = useCertificate;
	}
	public String getCertificatePath() {
		return certificatePath;
	}
	public void setCertificatePath(String certificatePath) {
		this.certificatePath = certificatePath;
	}
	public String getCertificatePassword() {
		return certificatePassword;
	}
	public void setCertificatePassword(String certificatePassword) {
		this.certificatePassword = certificatePassword;
	}
	public Authentication getAuthentication() {
		return authentication;
	}
	public void setAuthentication(Authentication authentication) {
		this.authentication = authentication;
	}
	public String getAuthorizationUrl() {
		return authorizationUrl;
	}
	public void setAuthorizationUrl(String authorizationUrl) {
		this.authorizationUrl = authorizationUrl;
	}
	public boolean isVerbose() {
		return verbose;
	}
	public void setVerbose(boolean verbose) {
		this.verbose = verbose;
	}
	public String getApiHostName() {
		return apiHostName;
	}
	public void setApiHostName(String apiHostName) {
		this.apiHostName = apiHostName;
	}
	@Override
	public String toString() {
		return "BaseConfiguration [" + (opcoId != null ? "opcoId=" + opcoId + ", " : "") + "verbose=" + verbose + ", "
				+ (socketTimeout != null ? "socketTimeout=" + socketTimeout + ", " : "")
				+ (connectionTimeout != null ? "connectionTimeout=" + connectionTimeout + ", " : "")
				+ (connectionRequestTimeout != null ? "connectionRequestTimeout=" + connectionRequestTimeout + ", "
						: "")
				+ "useCertificate=" + useCertificate + ", "
				+ (certificatePath != null ? "certificatePath=" + certificatePath + ", " : "")
				+ (certificatePassword != null ? "certificatePassword=" + certificatePassword + ", " : "")
				+ (authorizationUrl != null ? "authorizationUrl=" + authorizationUrl + ", " : "")
				+ (authentication != null ? "authentication=" + authentication + ", " : "")
				+ (apiHostName != null ? "apiHostName=" + apiHostName + ", " : "")
				+ (logClassPackage != null ? "logClassPackage=" + logClassPackage : "") + "]";
	}
	
	
}

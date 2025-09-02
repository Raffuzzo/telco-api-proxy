package com.raffa.http.client.configuration;

import java.util.Map;

import org.apache.commons.codec.binary.Base64;

public class Authentication {
	
	public enum AutenticationType {NONE,BASIC,BEARER,CUSTOM_HEADER;}
	
	private String consumerKey;
	private String consumerSecret;
	
	private String params;
	
	private String getTokenGoodRegex;
	
	private String getTokenRetryRegex;
	
	private AutenticationType type;
	
	private Map<String, String> extraHeader;
	
	public Authentication() {
		this.type=AutenticationType.NONE;
	}
	
	public Authentication(AutenticationType type) {
		this.type=type;
	}
	
	public Authentication(AutenticationType type, String params, String goodRegex, String retryRegex) {
		this.type=type;
		this.params = params;
		this.getTokenGoodRegex = goodRegex;
		this.getTokenRetryRegex = retryRegex;
	}

	public Authentication(AutenticationType type,String consumerKey,String consumerSecret) {
		this.type=type;
		this.consumerKey=consumerKey;
		this.consumerSecret=consumerSecret;
	}

	public String getConsumerKey() {
		return consumerKey;
	}

	public void setConsumerKey(String consumerKey) {
		this.consumerKey = consumerKey;
	}

	public String getClientSecret() {
		return consumerSecret;
	}

	public void setConsumerSecret(String consumerSecret) {
		this.consumerSecret = consumerSecret;
	}

	public AutenticationType getType() {
		return type;
	}

	public void setType(AutenticationType type) {
		this.type = type;
	}	


	public String getParams() {
		return params;
	}

	public void setParams(String params) {
		this.params = params;
	}

	public Map<String, String> getExtraHeader() {
		return extraHeader;
	}

	public void setExtraHeader(Map<String, String> extraHeader) {
		this.extraHeader = extraHeader;
	}

	public String getBasicHeaderValue() {
		return "Basic " + Base64.encodeBase64String((consumerKey + ":" + consumerSecret).getBytes());
	}

	public String getGetTokenGoodRegex() {
		return getTokenGoodRegex;
	}

	public void setGetTokenGoodRegex(String getTokenGoodRegex) {
		this.getTokenGoodRegex = getTokenGoodRegex;
	}

	public String getGetTokenRetryRegex() {
		return getTokenRetryRegex;
	}

	public void setGetTokenRetryRegex(String getTokenRetryRegex) {
		this.getTokenRetryRegex = getTokenRetryRegex;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Authentication [");
		if (consumerKey != null) {
			builder.append("consumerKey=");
			builder.append(consumerKey);
			builder.append(", ");
		}
		if (consumerSecret != null) {
			builder.append("consumerSecret=");
			builder.append(consumerSecret);
			builder.append(", ");
		}
		if (params != null) {
			builder.append("params=");
			builder.append(params);
			builder.append(", ");
		}
		if (type != null) {
			builder.append("type=");
			builder.append(type);
			builder.append(", ");
		}
		if (extraHeader != null) {
			builder.append("extraHeader=");
			builder.append(extraHeader);
		}
		builder.append("]");
		return builder.toString();
	}
	
}

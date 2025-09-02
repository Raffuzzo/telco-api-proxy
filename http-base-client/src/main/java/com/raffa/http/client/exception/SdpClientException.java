package com.raffa.http.client.exception;

public class SdpClientException extends Exception {

	private static final long serialVersionUID = -8186254141104180280L;
	
	private String reason;
	private String url;
	private Long elapsedTime;

	public SdpClientException() {
		super();
	}

	public SdpClientException(String message, Throwable cause) {
		super(message, cause);
		this.reason = message;
	}

	public SdpClientException(String message, Throwable cause, String url, Long elapsedTime) {
		super(message, cause);
		this.reason = (cause != null) ? cause.getClass().getName() : null;
		this.url = url;
		this.elapsedTime = elapsedTime;
	}

	public SdpClientException(String message) {
		super(message);
		this.reason = message;
	}

	public SdpClientException(String message, String url, Long elapsedTime) {
		super(message);
		this.reason = message;
		this.url = url;
		this.elapsedTime = elapsedTime;
	}

	public SdpClientException(Throwable cause) {
		super(cause);
		this.reason = (cause != null) ? cause.getClass().getName() : null;
	}
	
	public String getUrl() {
		return url;
	}

	public Long getElapsedTime() {
		return elapsedTime;
	}

	public String getReason() {
		return reason;
	}


}

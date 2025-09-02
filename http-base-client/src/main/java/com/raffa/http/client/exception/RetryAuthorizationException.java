package com.raffa.http.client.exception;

public class RetryAuthorizationException extends SdpClientException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 506373727932901043L;

	public RetryAuthorizationException() {
		super();
	}

	public RetryAuthorizationException(String message, Throwable cause, String statusCode) {
		super(message, cause);
	}
	
	public RetryAuthorizationException(String message, Throwable cause) {
		super(message, cause);
	}
	

	public RetryAuthorizationException(String message) {
		super(message);
	}

	public RetryAuthorizationException(Throwable cause) {
		super(cause);
	}

}

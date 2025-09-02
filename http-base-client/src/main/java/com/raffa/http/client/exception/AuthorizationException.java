package com.raffa.http.client.exception;

public class AuthorizationException extends SdpClientException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 506373727932901043L;

	public AuthorizationException() {
		super();
	}

	public AuthorizationException(String message, Throwable cause) {
		super(message, cause);
	}

	public AuthorizationException(String message) {
		super(message);
	}

	public AuthorizationException(Throwable cause) {
		super(cause);
	}

}

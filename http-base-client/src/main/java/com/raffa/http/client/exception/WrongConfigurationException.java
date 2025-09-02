package com.raffa.http.client.exception;

public class WrongConfigurationException extends SdpClientException{

	/**
	 * 
	 */
	private static final long serialVersionUID = 6671216079382539461L;

	public WrongConfigurationException() {
		super();
	}

	public WrongConfigurationException(String message, Throwable cause) {
		super(message, cause);
	}

	public WrongConfigurationException(String message) {
		super(message);
	}

	public WrongConfigurationException(Throwable cause) {
		super(cause);
	}

}

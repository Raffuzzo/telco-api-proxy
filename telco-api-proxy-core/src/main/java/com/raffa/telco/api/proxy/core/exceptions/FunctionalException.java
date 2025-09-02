package com.raffa.telco.api.proxy.core.exceptions;

public class FunctionalException extends Exception{

	/**
	 * 
	 */
	private static final long serialVersionUID = -1089344037993586085L;
	
	public static final String EXCEPTION_MSG_CODE = "errorCode [";

	public static final String EXCEPTION_MSG_DESC = "] errorDescription [";
	
	private String errorCode;
	private String errorDescription;
	
	public FunctionalException(String errorCode, String errorDescription) {

		super(EXCEPTION_MSG_CODE + errorCode + EXCEPTION_MSG_DESC + errorDescription + "]");
		this.errorCode = errorCode;
		this.errorDescription = errorDescription;

	}
	
	public FunctionalException(String errorCode,String errorDescription, Throwable t) {
		super(t);
		this.errorCode=errorCode;
		this.errorDescription=errorDescription;
	}
	
	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
	public String getErrorDescription() {
		return errorDescription;
	}
	public void setErrorDescription(String errorDescription) {
		this.errorDescription = errorDescription;
	}
	
	@Override
	public String toString() {
		return "FunctionalException [errorCode=" + errorCode + ", errorDescription=" + errorDescription + "]";
	}
	
}

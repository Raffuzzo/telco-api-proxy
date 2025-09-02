package com.raffa.telco.api.proxy.core.exceptions;

public class DataAccessException extends Exception {

	
	private static final long serialVersionUID = -2536233009089220876L;
	private String errorCode;
	private String errorDescription;
	
	public DataAccessException(String errorCode,String errorDescription, Throwable t) {
		super(t);
		this.errorCode=errorCode;
		this.errorDescription=errorDescription;
	}
	public DataAccessException() {
		this("03","Generic Error",null);
	}
	public DataAccessException(String errorCode,String errorDescription) {
		this(errorCode,errorDescription,null);
	}
	public DataAccessException(Throwable t) {
		this("03","Generic Error",t);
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
		return "DataAccessException [errorCode=" + errorCode + ", errorDescription=" + errorDescription + ", getMessage()="
				+ getMessage() + ", getCause()=" + getCause() + "]";
	}
	
	
	
}

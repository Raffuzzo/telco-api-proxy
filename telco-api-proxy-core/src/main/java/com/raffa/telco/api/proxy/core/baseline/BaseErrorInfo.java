package com.raffa.telco.api.proxy.core.baseline;

import java.io.Serializable;

public class BaseErrorInfo implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -7041610165944822418L;
	private String code;
	private String message;
	
	public BaseErrorInfo(String message) {
		this.message=message;
	}
	
	public BaseErrorInfo(String code,String message) {
		this.code=code;
		this.message=message;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	@Override
	public String toString() {
		return "SdpErrorInfo [code=" + code + ", message=" + message + "]";
	}
	
	public String toErrorMessage(Object... params) {
		if(params!=null && params.length>0) {
			return String.format(message, params);
		}
		return message;
	}
}

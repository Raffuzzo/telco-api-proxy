package com.raffa.http.client;

import java.util.HashMap;
import java.util.Map;

import org.apache.http.Header;
import org.apache.http.StatusLine;


public class RestResponse<T>{

	private Map<String,String> headers;
	private StatusLine statusLine;
	private T entity;
	
	public RestResponse(Header[] headersArray, StatusLine statusLine, T entity) {
		super();
		if (headersArray != null && headersArray.length != 0) {
			this.headers = new HashMap<String, String>();
			for (Header headerItem : headersArray) {
				this.headers.put(headerItem.getName(), headerItem.getValue());
			}
		}
		this.statusLine = statusLine;
		this.entity = entity;
	}
	
	public RestResponse(Map<String,String> headers, StatusLine statusLine, T entity) {
		super();
		this.headers = headers;
		this.statusLine = statusLine;
		this.entity = entity;
	}
	
	public RestResponse() {
		super();
	}
	
	public StatusLine getStatusLine() {
		return statusLine;
	}
	public void setStatusLine(StatusLine statusLine) {
		this.statusLine = statusLine;
	}
	public T getEntity() {
		return entity;
	}
	public void setEntity(T entity) {
		this.entity = entity;
	}
	public Map<String,String> getHeaders() {
		return headers;
	}
	public void setHeaders(Map<String,String> headers) {
		this.headers = headers;
	}
	public String getHeader(String headerName) {
		if(headers != null) {
			return headers.get(headerName);
		}else {
			return null;
		}
	}

	@Override
	public String toString() {
		return "RestResponse [headers=" + headers + ", statusLine=" + statusLine + ", entity=" + entity + "]";
	}
	
}


package com.raffa.http.client;

public class ReportLine {
	
	public static final String UNPARSABLE_RESPONSE = "Unparsable response";

	private Long startTime;
	private Long endTime;
	private String name;
	private String url;
	private int statusLine = -1;
	private long elapsedTime = -1L;
	private String error;

	public ReportLine(String name) {
		this.name = name;
	}

	public void setStartTime(Long startTime) {
		this.startTime = startTime;
	}

	public void setEndTime(Long endTime) {
		this.endTime = endTime;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public void setStatusLine(Integer statusLine) {
		if (statusLine!= null)
			this.statusLine = statusLine.intValue();
	}

	public void setElapsedTime(Long elapsedTime) {
		if (elapsedTime != null)
			this.elapsedTime = elapsedTime.longValue();
	}

	public void setError(String response) {
		if (this.error == null)
			this.error = response; 
	}

	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append((this.name != null) ? this.name : "");
		builder.append("|");
		builder.append((this.url != null) ? this.url : "");
		builder.append("|");
		builder.append(this.statusLine);
		builder.append("|");
		builder.append((this.error != null) ? this.error : "");
		builder.append("|");
		if (this.startTime != null && this.endTime != null) {
			builder.append(this.endTime.longValue() - this.startTime.longValue());
		} else {
			builder.append(this.elapsedTime);
		} 
		return builder.toString();
	}

}

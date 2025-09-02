package com.raffa.telco.api.proxy.wind3.utils;

public class PartnerConstants  {
	
	public static class COMMON_HEADERS {
		//HEADERS CHE MI SERVONO PER RECUPERARE TRACCIA EXCHANGE ID E SETTARE I LOG DETAILS DA RESTITUIRE AL MITTENTE CHE USA IL PROXY
		public static final String EXCHANGE_ID = "exchangeId";
		public static final String OPCO_LOG_HEADER = "x-opco-api-log";
	}
	
	
	public enum PROPERTIES {
		
		OPCO_ID("partner.opco.id","1");
		
		
		
		private String key;
		private String defaultValue;
		PROPERTIES (String key, String defValue){
			this.key = key;
			this.defaultValue = defValue;
		}
		public String getKey() {return key;}
		public String getDefaultValue(){return defaultValue;}
	}
	
}
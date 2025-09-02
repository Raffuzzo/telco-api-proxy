package com.raffa.telco.api.proxy.core.baseline;

import java.time.format.DateTimeFormatter;

public interface BaseConstants {
	    public static final DateTimeFormatter ISO_DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");
	    public static final DateTimeFormatter ISO_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	    public static final DateTimeFormatter ISO_DATETIME_FORMAT_UTC = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		

		public static final String OK = "OK";
		public static final String KO = "KO";
		public static final String CONTENT_TYPE_HEADER = "Content-Type";
		public static final String APPLICATION_JSON = "application/json";
		public static final String TEXT_PLAIN = "text/plain";
		public static final String CAMEL_HTTP_RESPONSE_CODE_HEADER = "CamelHttpResponseCode";
		
		public static final String LOG_OBJECT_VALUE = "[{}]: [{}]";
		public static final String TOPIC_NOT_MANAGED = "topic not managed" ;
		
		public static class COMMON_HEADERS {
			public static final String EXCHANGE_ID = "exchangeId";
			public static final String CAMEL_HTTP_METHOD = "CamelHttpMethod";
			public static final String CAMEL_HTTP_PATH ="CamelHttpPath";
			public static final String METHOD = "method";
			public static final String OPCO_ID="opcoId";
			public static final String OPCO_CUSTOMER_ID = "opcoCustomerId";
			public static final String TRANSACTION_ID = "transactionId";
			public static final String UNIQUE_ID= "uniqueid";
			public static final String KEY_MESSAGE_TIMESTAMP = "sdpTimestamp";
			public static final String OPERAION_NAME = "operationName";
			public static final String DH_SERIVCE_ID = "dhServiceId";
		}
		
		public static class THREAD_CONTEXT_MAP {
			public static final String EXCHANGE_ID = "exchangeId";
			public static final String KEY_MESSAGE_TIMESTAMP = "sdpTimestamp";
			public static final String OPERATION_NAME = "operationName";
			public static final String OPCO_ID = "opcoId";
			public static final String DH_SERIVCE_ID = "dhServiceId";
			public static final String CUSTOMER_ID = "customerId";
			public static final String OPCO_CUSTOMER_ID = "opcoCustomerId";
			public static final String TRANSACTION_ID = "transactionId";
			public static final String UNIQUE_ID = "uniqueId";
			public static final String TYPE = "type";
			public static final String ADDRESS = "address";
			public static final String HTTP_METHOD = "httpMethod";
			public static final String CONTENT_TYPE = "contentType";
			public static final String RESPONSE_CODE = "responseCode";
			public static final String MESSAGE_ID  = "messageId";
			public static final String SERVICE_NAME = "serviceName";
			public static final String PORT_NAME = "portName";
			public static final String PORT_TYPE_NAME = "portTypeName";
			public static final String FULL_CONTENT_FILE = "fullContentFile";
			public static final String HEADERS = "headers";
			public static final String APP = "app";
			public static final String STEP = "step";
		}
		
	}

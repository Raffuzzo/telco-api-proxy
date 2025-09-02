package com.raffa.telco.api.proxy.core.baseline;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

public class Utils {

	private static final Logger logger = LogManager.getLogger(Utils.class);

	/**
	 * Formats a Date into a date/time ISO 8601 string (yyyy-MM-dd'T'HH:mm:ss'Z').
	 * 
	 * @param dateToBeformat the date value to be formatted into a datetime string.
	 * @return the formatted date string or null.
	 */
	// OLD ONE WITH SIMPLE DATE FORMAT
//	public static String formatISODateTime(Date dateToBeformat) {
//		if(dateToBeformat == null)
//			return null;
//		return  SdpBaseConstants.ISO_DATETIME_FORMAT.format(dateToBeformat);
//	}

	// NEW ONE WITH DATETIMEFORMATTER
	public static String formatISODateTime(Date dateToBeFormat) {
		if (dateToBeFormat == null)
			return null;
		return ZonedDateTime.ofInstant(dateToBeFormat.toInstant(), ZoneId.systemDefault())
				.format(BaseConstants.ISO_DATETIME_FORMAT);
	}

	/**
	 * Parses text from the beginning of the given string to produce a date in ISO
	 * 8601 date/time format (yyyy-MM-dd'T'HH:mm:ss'Z'). The method may not use the
	 * entire text of the given string.
	 * 
	 * @param dateToBeChecked A String whose beginning should be parsed.
	 * @return A Date parsed from the string or null.
	 */
	// OLD ONE WITH SIMPLE DATE FORMAT
//	public static Date parseISOFormatDateTime(String dateToBeChecked) {
//		
//		if (StringUtils.isBlank(dateToBeChecked)) return null;
//		try {
//			return  SdpBaseConstants.ISO_DATETIME_FORMAT.parse(dateToBeChecked);
//		} catch (Exception e) {
//			return null;
//		}
//	}

	// NEW ONE WITH DATETIMEFORMATTER
	public static Date parseISOFormatDateTime(String dateToBeChecked) {
		if (dateToBeChecked == null)
			return null;
		try {
			ZonedDateTime zonedDateTime = ZonedDateTime.parse(dateToBeChecked, BaseConstants.ISO_DATETIME_FORMAT);
			return Date.from(zonedDateTime.toInstant());
		} catch (Exception e) {
			return null;
		}
	}
	// OLD ONE WITH SIMPLE DATE FORMAT
//	public static Date parseISOFormatDateTimeUtc(String dateToBeChecked) {
//		
//		if (StringUtils.isBlank(dateToBeChecked)) return null;
//		try {
//			return  SdpBaseConstants.ISO_DATETIME_FORMAT_UTC.parse(dateToBeChecked);
//		} catch (Exception e) {
//			return null;
//		}
//	}

	// NEW ONE WITH DATETIMEFORMATTER
	public static Date parseISOFormatDateTimeUtc(String dateToBeChecked) {
		if (dateToBeChecked == null)
			return null;
		try {
			ZonedDateTime zonedDateTime = ZonedDateTime.parse(dateToBeChecked, BaseConstants.ISO_DATETIME_FORMAT_UTC);
			return Date.from(zonedDateTime.toInstant());
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * Formats a Date into a date ISO 8601 string (yyyy-MM-dd).
	 * 
	 * @param dateToBeformat the date value to be formatted into a date string.
	 * @return the formatted date string or null.
	 */
	// OLD ONE WITH SIMPLE DATE FORMAT
//	public static String formatISODate(Date dateToBeformat) {
//		if(dateToBeformat == null)
//			return null;
//		return  SdpBaseConstants.ISO_DATE_FORMAT.format(dateToBeformat);
//	}
	// NEW ONE WITH DATETIMEFORMATTER
	public static String formatISODate(Date dateToBeFormat) {
		if (dateToBeFormat == null)
			return null;
		return dateToBeFormat.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
				.format(BaseConstants.ISO_DATE_FORMAT);
	}

	/**
	 * Parses text from the beginning of the given string to produce a date in ISO
	 * 8601 date format (yyyy-MM-dd). The method may not use the entire text of the
	 * given string.
	 * 
	 * @param dateToBeChecked A String whose beginning should be parsed.
	 * @return A Date parsed from the string or null.
	 */
	// OLD ONE WITH SIMPLE DATE FORMAT
//	public static Date parseISOFormatDate(String dateToBeChecked) {
//		
//		if (StringUtils.isBlank(dateToBeChecked)) return null;
//		try {
//			return  SdpBaseConstants.ISO_DATE_FORMAT.parse(dateToBeChecked);
//		} catch (Exception e) {
//			return null;
//		}
//	}

	// NEW ONE WITH DATETIMEFORMATTER
//    public static Date parseISOFormatDate(String dateToBeChecked) {
//        if (dateToBeChecked == null) return null;
//        try {
//            LocalDate localDate = LocalDate.parse(dateToBeChecked, SdpBaseConstants.ISO_DATE_FORMAT);
//            return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
//        } catch (Exception e) {
//            return null;
//        }
//    }

	public static Date parseISOFormatDate(String dateToBeChecked) {
		if (dateToBeChecked == null)
			return null;
		try {
			String dateOnly = dateToBeChecked.split("T")[0];

			LocalDate localDate = LocalDate.parse(dateOnly, BaseConstants.ISO_DATE_FORMAT);
			return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
		} catch (Exception e) {
			logger.error("parseISOFormatDate: Error parsing date '{}'", dateToBeChecked, e);
			return null;
		}
	}

	public static void put(Set<String> keys, String key, String value) {
		if (value != null) {

			ThreadContext.put(key, value);
			keys.add(key);
		}
	}

	public static void clearLogAttribute() {
		ThreadContext.clearMap();
	}

//	public static void putRequestInfoIntoHeaderAndThreadMap(Exchange exchange, String opcoId, String opcoCustomerId, String transactionId) {
//		ThreadContext.put( SdpBaseConstants.THREAD_CONTEXT_MAP.OPCO_ID, opcoId);
//		ThreadContext.put( SdpBaseConstants.THREAD_CONTEXT_MAP.OPCO_CUSTOMER_ID, opcoCustomerId);
//		ThreadContext.put( SdpBaseConstants.THREAD_CONTEXT_MAP.CUSTOMER_ID, opcoCustomerId);
//		if(transactionId!=null)
//			ThreadContext.put( SdpBaseConstants.THREAD_CONTEXT_MAP.TRANSACTION_ID, transactionId);
//		else
//			ThreadContext.put( SdpBaseConstants.THREAD_CONTEXT_MAP.TRANSACTION_ID, ""+System.currentTimeMillis());
//		
//		exchange.getIn().setHeader( SdpBaseConstants.COMMON_HEADERS.OPCO_ID, opcoId);
//		exchange.getIn().setHeader( SdpBaseConstants.COMMON_HEADERS.OPCO_CUSTOMER_ID, opcoCustomerId);
//		exchange.getIn().setHeader( SdpBaseConstants.COMMON_HEADERS.TRANSACTION_ID, transactionId);
//	}
//	
//	public static void putRequestInfoIntoHeaderAndThreadMap(Exchange exchange, SdpBaseRequest sdpCommonRequest) {
//		putRequestInfoIntoHeaderAndThreadMap(exchange, String.valueOf(sdpCommonRequest.getOpcoId()), String.valueOf(sdpCommonRequest.getOpcoCustomerId()), sdpCommonRequest.getTransactionId());
//	}
//	
//	public static void putHeaderIntoContextMap(Exchange exchange, String headerKey, String contextMapKey) {
//		Object headerObj = exchange.getIn().getHeader(headerKey, "");
//		if(headerObj!=null)
//			ThreadContext.put(contextMapKey, String.valueOf(headerObj));
//	}
//	
//	public static Map<String,Object> createHeaderMapForDirectMessage(Exchange exchange){
//		Map<String,Object> headers = new HashMap<String, Object>();
//		headers.put(SdpBaseConstants.COMMON_HEADERS.EXCHANGE_ID, extractExghangeId(exchange));
//		headers.put(SdpBaseConstants.COMMON_HEADERS.OPERAION_NAME, exchange.getIn().getHeader( SdpBaseConstants.COMMON_HEADERS.OPERAION_NAME));
//		headers.put(SdpBaseConstants.COMMON_HEADERS.OPCO_ID, exchange.getIn().getHeader(SdpBaseConstants.COMMON_HEADERS.OPCO_ID));
//		headers.put(SdpBaseConstants.COMMON_HEADERS.TRANSACTION_ID, exchange.getIn().getHeader( SdpBaseConstants.COMMON_HEADERS.TRANSACTION_ID));
//		headers.put(SdpBaseConstants.COMMON_HEADERS.DH_SERIVCE_ID, exchange.getIn().getHeader( SdpBaseConstants.COMMON_HEADERS.DH_SERIVCE_ID));
//		headers.put(SdpBaseConstants.COMMON_HEADERS.OPCO_CUSTOMER_ID, exchange.getIn().getHeader( SdpBaseConstants.COMMON_HEADERS.OPCO_CUSTOMER_ID));
//		return headers;
//	}

	@SuppressWarnings("rawtypes")
	public static boolean isNullOrEmpty(Object evaluateObject) {
		if (evaluateObject == null)
			return true;
		if (evaluateObject instanceof String) {
			if (((String) evaluateObject).isEmpty()) {
				return true;
			}
		} else if (evaluateObject instanceof List<?>) {
			return ((List) evaluateObject).isEmpty();
		} else if (evaluateObject instanceof Map) {
			return ((Map) evaluateObject).isEmpty();
		}
		return false;
	}

	public static boolean isNullOrEmpty(Object[] array) {
		return (array == null || array.length == 0);
	}

	private static final ObjectMapper mapper = new ObjectMapper();

	public static <T> T parseJson(String json, TypeReference<T> type) {
		try {
			return mapper.readValue(json, type);
		} catch (Exception e) {
			throw new RuntimeException("Failed to parse JSON: " + json, e);
		}
	}

	public static int getIntFromJson(String json, String key, int defaultValue) {
		try {
			Map<String, Object> map = parseJson(json, new TypeReference<Map<String, Object>>() {
			});
			Object value = map.get(key);
			return value instanceof Number ? ((Number) value).intValue() : defaultValue;
		} catch (Exception e) {
			return defaultValue;
		}
	}

//	public static String extractExchangeId(Exchange exchange) {
//		String exchangeId = null;
//		Message cxfMessage = exchange.getIn().getHeader(CxfConstants.CAMEL_CXF_MESSAGE, Message.class);
//		if (cxfMessage != null) {
//			exchangeId = String.valueOf(cxfMessage.getExchange().get(SdpBaseConstants.COMMON_HEADERS.EXCHANGE_ID));
//		}
//		else {
//			exchangeId = exchange.getIn().getHeader(SdpBaseConstants.COMMON_HEADERS.EXCHANGE_ID, String.class);
//			if (Utils.isNullOrEmpty(exchangeId)){
//				exchangeId = exchange.getExchangeId();
//			}
//		}
//		return exchangeId;
//	}
}

package com.raffa.telco.api.proxy.core.baseline;

public class BaseError {
	
	public static BaseErrorInfo AVAST_ROUTE_NOT_FOUND = new BaseErrorInfo("01", "OpcoId not found" );  
	public static BaseErrorInfo AVAST_MISSING_MANDATORY_PARAMETER = new BaseErrorInfo("02", "Missing mandatory parameter" );
	public static BaseErrorInfo AVAST_INTERNAL_ERROR = new BaseErrorInfo("03", "Generic error" );
	public static BaseErrorInfo AVAST_UNKNOW_PROPERTY = new BaseErrorInfo("03", "Unknow request properties" );
	
	public static BaseErrorInfo ROUTE_NOT_FOUND = new BaseErrorInfo("OpcoId not found" );
	public static BaseErrorInfo ROUTE_NOT_IMPLEMENTED = new BaseErrorInfo("Service not implemented" );
	public static BaseErrorInfo INVALID_MSISDN = new BaseErrorInfo("Invalid msisdn '%s'" );
	public static BaseErrorInfo INVALID_CUSTOMER_ID = new BaseErrorInfo("Invalid customerId '%s'" );             
	public static BaseErrorInfo MISSING_MANDATORY_PARAMETER = new BaseErrorInfo("Missing mandatory parameter '%s'" );              
	public static BaseErrorInfo UNKNOW_PROPERTY = new BaseErrorInfo("Unknown request properties" );
	public static BaseErrorInfo INTERNAL_ERROR = new BaseErrorInfo("Generic error" );
	public static BaseErrorInfo NO_MATCH_MSISDN = new BaseErrorInfo("Generic Error  = new SdpErrorInfo(master msisdn not match)" ); 
	public static BaseErrorInfo DH_SERVICE_ID_NOT_ENABLED = new BaseErrorInfo("DhServiceId not enabled for opcoId" );
	public static BaseErrorInfo PARTNER_INTEGRATION_ERROR = new BaseErrorInfo("Partner Integration Error" );
	public static BaseErrorInfo OPCO_INTEGRATION_ERROR = new BaseErrorInfo("Opco integration error" );     
	public static BaseErrorInfo ILLEGAL_PARAMETER = new BaseErrorInfo("Illegal parameter" );
	public static BaseErrorInfo ALREADY_SUBSCRIBED = new BaseErrorInfo("Subscription already activated for the customer" ); 
	public static BaseErrorInfo ALREADY_DEACTIVE = new BaseErrorInfo("Subscription already deactivated for the customer" ); 
	public static BaseErrorInfo ALREADY_DEACTIVE_9 = new BaseErrorInfo("Subscription already deactivated for the customer" ); 
	public static BaseErrorInfo ENDDATE_NOT_ALLOWED = new BaseErrorInfo("Endate not allowed" );
	public static BaseErrorInfo SUBSCRIPTION_NOT_FOUND = new BaseErrorInfo("No subscription found" );
	public static BaseErrorInfo INVALID_REVOKE_END_DATE = new BaseErrorInfo("Invalid end date" );
	public static BaseErrorInfo DH_SERVICE_ID_NOT_FOUND = new BaseErrorInfo("No partner found with dhServiceId '%s'" );
	public static BaseErrorInfo SERVICE_ID_NOT_FOUND = new BaseErrorInfo("No service found with serviceId '%s'" );
	public static BaseErrorInfo PRODUCT_ID_NOT_FOUND = new BaseErrorInfo("No product found with productId '%s'" );
	public static BaseErrorInfo SERVICE_PRODUCT_ID_NOT_FOUND = new BaseErrorInfo("No service found with productId '%s'" );
	public static BaseErrorInfo ACTION_NOT_FOUND = new BaseErrorInfo("No service found with action '%s'" );
	public static BaseErrorInfo TIMEOUT_INTEGRATION_ERROR = new BaseErrorInfo("Timeout Error" );
	public static BaseErrorInfo INVALID_PARAMETER = new BaseErrorInfo("Invalid value for parameter '%s'" );
	public static BaseErrorInfo INVALID_SUBSCRIPTION_STATUS = new BaseErrorInfo("Operation not permitted by subscription status" );
	public static BaseErrorInfo SUBSCRIPTION_LOCKED = new BaseErrorInfo("Subscription locked by '%s'");
	
	public static BaseErrorInfo INVALID_SUBSCRIPTION_STATUS_PRODUCT = new BaseErrorInfo("Operation not permitted by subscription status/productId");
}

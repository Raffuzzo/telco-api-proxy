package com.raffa.http.client;

public interface LogLine {

	public static final String DH_SENDSMSMT = "sendSmsMt";
	public static final String DH_ONESTEP = "onestep";
	public static final String DH_GETPROFILE = "getProfile";
	public static final String DH_CHECKNUMBER = "checkNumber";
	public static final String OPCO_GETCUSTOMERID = "opcoGetCustomerId";
	public static final String OPCO_GETMSISDN = "opcoGetMsisdn";
	public static final String OPCO_STATUSCHANGE = "opcoSubscriptionStatusChangeNotify";
	public static final String OPCO_AUTHORIZESUBSCRIPTION = "opcoAuthorizeSubscriptionActivation";
	public static final String OPCO_GETCUSTOMERDATA = "opcoGetCustomerData";

	void setName(String paramString);

	void setUrl(String paramString);

	void setStatusLine(int paramInt);

	void setElapsedTime(long paramLong);

	void setResponseCode(String paramString);
}

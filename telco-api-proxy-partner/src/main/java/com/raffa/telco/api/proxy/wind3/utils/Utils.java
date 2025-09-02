package com.raffa.telco.api.proxy.wind3.utils;

import com.accenture.opco.api.proxy.core.baseline.PropertiesManager;
import com.raffa.telco.api.proxy.wind3.utils.PartnerConstants.PROPERTIES;

public class Utils  {

	public static String getProperty(PROPERTIES property) {
		return PropertiesManager.getString(property.getKey(), property.getDefaultValue());
	}
	
	public static Integer getPropertyAsInteger(PROPERTIES property) {
		return PropertiesManager.getInteger(property.getKey(), Integer.parseInt(property.getDefaultValue()));
	}
	
	public static Long getPropertyAsLong(PROPERTIES property) {
		return PropertiesManager.getLong(property.getKey(), Long.parseLong(property.getDefaultValue()));
	}

	public static Boolean getPropertyAsBoolean(PROPERTIES property) {
		return PropertiesManager.getBoolean(property.getKey(), Boolean.parseBoolean(property.getDefaultValue()));
	}
	
}
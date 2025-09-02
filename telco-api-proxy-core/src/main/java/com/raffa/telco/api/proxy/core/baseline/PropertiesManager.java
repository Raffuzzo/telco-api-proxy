package com.raffa.telco.api.proxy.core.baseline;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;

import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.ConversionException;
import org.apache.commons.configuration.PropertiesConfiguration;
import org.apache.commons.configuration.event.ConfigurationListener;
import org.apache.commons.configuration.reloading.FileChangedReloadingStrategy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class PropertiesManager {

//	private static final Log logger = LogFactory.getLog(PropertiesManager.class);
	private static final Logger logger = LogManager.getLogger(PropertiesManager.class);
	private static PropertiesManager instance;
	private static final char CHAR_DELIMITER = '§';
	private Configuration config;
	private boolean init = false;
	private static Object lockObject = new Object();

	private PropertiesManager() {
	}
	
	/**
	 * Creates an empty propererties object 
	 */
	public static void init() {
		init((Properties)null);
	}

	private void init(Configuration config) {
		this.config = config;
		this.init = true;
	}
	
	public static void init(Properties properties) {
		synchronized (lockObject) {

			if (instance == null)
				instance = new PropertiesManager();

			
			PropertiesConfiguration.setDefaultListDelimiter(CHAR_DELIMITER);
			PropertiesConfiguration propsConfig = new PropertiesConfiguration();
			propsConfig.setEncoding("UTF-8");
			
			if(properties!=null) {
				Set<Entry<Object,Object>> entries = properties.entrySet();
				for (Entry<Object,Object> entry : entries) {
					propsConfig.addProperty(String.valueOf(entry.getKey()), String.valueOf(entry.getKey()));
				}
			} else {
				propsConfig.addProperty("nullkey","nullvalue");
			}
			
			instance.init(propsConfig);
	
		}
	}

	/**
	 * Creates and loads the extended properties from the specified file and add
	 * a configuration listener to this object. The specified file can contain
	 * "include = " properties which then are loaded and merged into the
	 * properties.
	 * 
	 * @param fileName
	 *            The name of the properties file to load.
	 * @param listener
	 *            the listener to add
	 * @throws java.io.IOException
	 *             IOException
	 * @throws java.io.FileNotFoundException
	 *             FileNotFoundException
	 * @throws ConfigurationException
	 *             Error while loading the properties file
	 * @see org.apache.commons.configuration.PropertiesConfiguration#addConfigurationListener(ConfigurationListener)
	 *      org.apache.commons.configuration.PropertiesConfiguration.
	 *      addConfigurationListener(ConfigurationListener)
	 */
	public static void init(String fileName, ConfigurationListener listener) throws ConfigurationException, FileNotFoundException, IOException {

		synchronized (lockObject) {
			if (instance == null)
				instance = new PropertiesManager();

			PropertiesConfiguration.setDefaultListDelimiter(CHAR_DELIMITER);
			PropertiesConfiguration propsConfig = new PropertiesConfiguration();

			try {
				propsConfig.setEncoding("UTF-8");
				propsConfig.setReloadingStrategy(new FileChangedReloadingStrategy());
				
				File file = new File(fileName);
				if (file.exists() && file.canRead()) {
//					propsConfig.setFileName(fileName);
					propsConfig.load(new FileInputStream(file),"UTF-8");
				} else {
					URL fileUrl = PropertiesManager.class.getClassLoader().getResource(fileName);
					if (fileUrl != null) {
//						propsConfig.setURL(fileUrl);
						propsConfig.load(new FileInputStream(new File(fileUrl.getFile())),"UTF-8");
					}
					else {
						InputStream is = PropertiesManager.class.getClassLoader().getResourceAsStream(fileName);
						if (is != null)
							propsConfig.load(is,"UTF-8");
					}
				}
				
				propsConfig.load();
			} catch (Exception e) {
				logger.error("Init properties error",e);
			}

			
			if (listener != null)
				propsConfig.addConfigurationListener(listener);

			instance.init(propsConfig);
		}

	}

	public static void init(File file, ConfigurationListener listener) throws ConfigurationException, FileNotFoundException, IOException {

		synchronized (lockObject) {

			if (file.exists() && file.canRead()) {
				if (instance == null)
					instance = new PropertiesManager();

				PropertiesConfiguration.setDefaultListDelimiter(CHAR_DELIMITER);
				PropertiesConfiguration propsConfig = new PropertiesConfiguration();
				propsConfig.setReloadingStrategy(new FileChangedReloadingStrategy());
				propsConfig.setEncoding("UTF-8");
				propsConfig.load(new FileInputStream(file),"UTF-8");
				if (listener != null)
					propsConfig.addConfigurationListener(listener);

				instance.init(propsConfig);
			}
		}
	}

	public static void init(File file) throws ConfigurationException, FileNotFoundException, IOException {
		init(file, null);
	}

	/**
	 * Creates and loads the extended properties from the specified file. The
	 * specified file can contain "include = " properties which then are loaded
	 * and merged into the properties.
	 * 
	 * @param fileName
	 *            The name of the properties file to load.
	 * @throws java.io.IOException
	 *             IOException
	 * @throws java.io.FileNotFoundException
	 *             FileNotFoundException
	 * @throws ConfigurationException
	 *             Error while loading the properties file
	 */
	public static void init(String fileName) throws ConfigurationException, FileNotFoundException, IOException {
		init(fileName, null);
	}

	/**
	 * Gets the status of the configuration
	 * 
	 * @return true if the configuration is init
	 */
	public static boolean isInit() {
		if (instance == null)
			return false;
		return instance.init;
	}

	
	/**
	 * Adds a new property loaded from a file to this configuration. This
	 * implementation checks if the auto save mode is enabled and saves the
	 * configuration if necessary.
	 * 
	 * @param fileName
	 *            The name of the properties file to load.
	 */
	public static void addProperties(String fileName) {
		if (fileName != null) {

			try {

				if (instance == null)
					init(new File(fileName));
				else {
					Properties properties = new Properties();
					properties.load(new FileInputStream(fileName));
					addProperties(properties);
				}
			} catch (FileNotFoundException ex) {
				logger.error("addProperties file not found "+ex);
			} catch (IOException ex) {
				logger.error("addProperties reading file error "+ex);
			} catch (ConfigurationException ex) {
				logger.error("addProperties ConfigurationException ",ex);
			}
		}
	}

	public static void addProperties(InputStream is) {
		// if (is != null) {

		try {
			if (instance == null) {
				instance = new PropertiesManager();
				instance.config = new PropertiesConfiguration();
			}
			Properties properties = new Properties();
			properties.load(is);
			addProperties(properties);
		} catch (FileNotFoundException ex) {
			logger.error("addProperties file not found "+ex);
		} catch (IOException ex) {
			logger.error("addProperties reading file error "+ex);
		}
		// }
	}

	/**
	 * Adds a new property loaded from a <code>Properties</code> to this
	 * configuration. This implementation checks if the auto save mode is
	 * enabled and saves the configuration if necessary.
	 * 
	 * @param properties
	 *            The name of the properties file to load.
	 */
	@SuppressWarnings("rawtypes")
	public static void addProperties(Properties properties) {
		if (properties != null) {
			Set set = properties.keySet();
			for (Iterator iter = set.iterator(); iter.hasNext();) {
				String key = (String) iter.next();
				instance.config.addProperty(key, properties.get(key));
			}
		}
	}

	/**
	 * Get a string associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated string.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             String.
	 */
	public static String getString(String key) {
		return instance.config.getString(key);
	}

	/**
	 * Get a string associated with the given configuration key. If the key
	 * doesn't map to an existing object, the default value is returned.
	 * 
	 * @param key
	 *            The configuration key.
	 * @param defaultValue
	 *            The default value.
	 * @return The associated string if key is found and has valid format,
	 *         default value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             String.
	 */
	public static String getString(String key, String defaultValue) {
		return instance.config.getString(key, defaultValue);
	}

	/**
	 * Get a <code>BigDecimal</code> associated with the given configuration
	 * key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated BigDecimal if key is found and has valid format.
	 */
	public static BigDecimal getBigDecimal(String key) {
		return instance.config.getBigDecimal(key);
	}

	/**
	 * Get a <code>BigDecimal</code> associated with the given configuration
	 * key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated BigDecimal if key is found and has valid format,
	 *         default value otherwise.
	 */
	public static BigDecimal getBigDecimal(String key, BigDecimal defaultValue) {
		return instance.config.getBigDecimal(key, defaultValue);
	}

	/**
	 * Get a <code>BigInteger</code> associated with the given configuration
	 * key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated BigInteger if key is found and has valid format.
	 */
	public static BigInteger getBigInteger(String key) {
		return instance.config.getBigInteger(key);
	}

	/**
	 * Get a <code>BigInteger</code> associated with the given configuration
	 * key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated BigInteger if key is found and has valid format,
	 *         default value otherwise.
	 */
	public static BigInteger getBigInteger(String key, BigInteger defaultValue) {
		return instance.config.getBigInteger(key, defaultValue);
	}

	/**
	 * Get a <code>boolean</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated boolean if key is found and has valid format.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             Boolean.
	 */
	public static boolean getBoolean(String key) {
		return instance.config.getBoolean(key);
	}

	/**
	 * Get a <code>boolean</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated boolean if key is found and has valid format,
	 *         default value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             Boolean.
	 */
	public static boolean getBoolean(String key, boolean defaultValue) {
		return instance.config.getBoolean(key, defaultValue);
	}

	/**
	 * Get a <code>Boolean</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated Boolean if key is found and has valid format,
	 *         default value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             Boolean.
	 */
	public static Boolean getBoolean(String key, Boolean defaultValue) {
		return instance.config.getBoolean(key, defaultValue);
	}

	/**
	 * Get a <code>double</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated double if key is found and has valid format.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             Double.
	 */
	public static double getDouble(String key) {
		return instance.config.getDouble(key);
	}

	/**
	 * Get a <code>double</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated double if key is found and has valid format,
	 *         default value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             Double.
	 */
	public static double getDouble(String key, double defaultValue) {
		return instance.config.getDouble(key, defaultValue);
	}

	/**
	 * Get a <code>Double</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated Double if key is found and has valid format,
	 *         default value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             Double.
	 */
	public static Double getDouble(String key, Double defaultValue) {
		return instance.config.getDouble(key, defaultValue);
	}

	/**
	 * Get a <code>int</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated double if key is found and has valid format.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             Integer.
	 */
	public static int getInt(String key) {
		return instance.config.getInt(key);
	}

	/**
	 * Get a <code>int</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated int if key is found and has valid format, default
	 *         value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             Integer.
	 */
	public static int getInt(String key, int defaultValue) {
		return instance.config.getInt(key, defaultValue);
	}

	/**
	 * Get a <code>Integer</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated Integer if key is found and has valid format,
	 *         default value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             Integer.
	 */
	public static Integer getInteger(String key, Integer defaultValue) {
		return instance.config.getInteger(key, defaultValue);
	}

	/**
	 * Get a <code>long</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated long if key is found and has valid format.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Long.
	 */
	public static long getLong(String key) {
		return instance.config.getLong(key);
	}

	/**
	 * Get a <code>long</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated long if key is found and has valid format, default
	 *         value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Long.
	 */
	public static long getLong(String key, long defaultValue) {
		return instance.config.getLong(key, defaultValue);
	}

	/**
	 * Get a <code>Long</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated Long if key is found and has valid format, default
	 *         value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Long.
	 */
	public static Long getLong(String key, Long defaultValue) {
		return instance.config.getLong(key, defaultValue);
	}

	/**
	 * Get a <code>short</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated short if key is found and has valid format.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Short.
	 */
	public static short getShort(String key) {
		return instance.config.getShort(key);
	}

	/**
	 * Get a <code>short</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated long if key is found and has valid format, default
	 *         value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Short.
	 */
	public static short getShort(String key, short defaultValue) {
		return instance.config.getShort(key, defaultValue);
	}

	/**
	 * Get a <code>Short</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated Short if key is found and has valid format,
	 *         default value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Short.
	 */
	public static Short getShort(String key, Short defaultValue) {
		return instance.config.getShort(key, defaultValue);
	}

	/**
	 * Get a <code>float</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated float if key is found and has valid format.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Float.
	 */
	public static float getFloat(String key) {
		return instance.config.getFloat(key);
	}

	/**
	 * Get a <code>float</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated float if key is found and has valid format,
	 *         default value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Float.
	 */
	public static float getFloat(String key, float defaultValue) {
		return instance.config.getFloat(key, defaultValue);
	}

	/**
	 * Get a <code>Float</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated Float if key is found and has valid format,
	 *         default value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Float.
	 */
	public static Float getFloat(String key, Float defaultValue) {
		return instance.config.getFloat(key, defaultValue);
	}

	/**
	 * Get a <code>byte</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated byte if key is found and has valid format.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Byte.
	 */
	public static byte getByte(String key) {
		return instance.config.getByte(key);
	}

	/**
	 * Get a <code>byte</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated byte if key is found and has valid format, default
	 *         value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Byte.
	 */
	public static byte getByte(String key, byte defaultValue) {
		return instance.config.getByte(key, defaultValue);
	}

	/**
	 * Get a <code>Byte</code> associated with the given configuration key.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated Byte if key is found and has valid format, default
	 *         value otherwise.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a Byte.
	 */
	public static Byte getByte(String key, Byte defaultValue) {
		return instance.config.getByte(key, defaultValue);
	}

	/**
	 * Get an array of strings associated with the given configuration key. If
	 * the key doesn't map to an existing object an empty array is returned
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated string array if key is found.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             String/List of Strings.
	 */
	public static String[] getStringArray(String key) {
		return instance.config.getStringArray(key);
	}

	/**
	 * Get the list of the keys contained in the configuration. The returned
	 * iterator can be used to obtain all defined keys. Note that the exact
	 * behavior of the iterator's remove() method is specific to a concrete
	 * implementation. It may remove the corresponding property from the
	 * configuration, but this is not guaranteed. In any case it is no
	 * replacement for calling {@link #clearProperty(String)
	 * clearProperty(String)} for this property. So it is highly recommended to
	 * avoid using the iterator's remove() method.
	 * 
	 * @return An Iterator.
	 */
	@SuppressWarnings("rawtypes")
	public static Iterator getKeys() {
		return instance.config.getKeys();
	}

	/**
	 * Get the list of the keys contained in the configuration that match the
	 * specified prefix.
	 * 
	 * @param prefix
	 *            The prefix to test against.
	 * @return An Iterator of keys that match the prefix.
	 * @see #getKeys()
	 */
	@SuppressWarnings("rawtypes")
	public static Iterator getKeys(String prefix) {
		return instance.config.getKeys(prefix);
	}

	/**
	 * Remove a property from the configuration.
	 * 
	 * @param key
	 *            - the key to remove along with corresponding value.
	 */
	public void clearProperty(String key) {
		instance.config.clearProperty(key);
	}

	/**
	 * Remove all properties from the configuration.
	 */
	public void clear() {
		instance.config.clear();
	}

	/**
	 * Gets a property from the configuration. This is the most basic get method
	 * for retrieving values of properties. In a typical implementation of the
	 * Configuration interface the other get methods (that return specific data
	 * types) will internally make use of this method. O n this level variable
	 * substitution is not yet performed. The returned object is an internal
	 * representation of the property value for the passed in key. It is owned
	 * by the Configuration object. So a caller should not modify this object.
	 * It cannot be guaranteed that this object will stay constant over time
	 * (i.e. further update operations on the configuration may change its
	 * internal state).
	 * 
	 * @param key
	 *            property to retrieve
	 * @return the value to which this configuration maps the specified key, or
	 *         null if the configuration contains no mapping for this key.
	 */
	public Object getProperty(String key) {
		return instance.config.getProperty(key);
	}

	/**
	 * Get a List of strings associated with the given configuration key. If the
	 * key doesn't map to an existing object an empty List is returned.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated List.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a List.
	 */
	@SuppressWarnings("rawtypes")
	public static List getList(String key) {
		return instance.config.getList(key);
	}

	/**
	 * Get a List of strings associated with the given configuration key. If the
	 * key doesn't map to an existing object, the default value is returned. Get
	 * a List of strings associated with the given configuration key. If the key
	 * doesn't map to an existing object, the default value is returned.
	 * 
	 * @param key
	 *            The configuration key.
	 * @param defaultValue
	 *            The default value.
	 * @return The associated List.
	 * @throws ConversionException
	 *             - is thrown if the key maps to an object that is not a List.
	 */
	@SuppressWarnings("rawtypes")
	public static List getList(String key, List defaultValue) {
		if (defaultValue != null)
			return instance.config.getList(key, defaultValue);
		return instance.config.getList(key, Collections.EMPTY_LIST);
	}

	/**
	 * Get a list of properties associated with the given configuration key.
	 * This method expects the given key to have an arbitrary number of String
	 * values, each of which is of the form key=value. These strings are
	 * splitted at the equals sign, and the key parts will become keys of the
	 * returned Properties object, the value parts become values.
	 * 
	 * @param key
	 *            The configuration key.
	 * @return The associated properties if key is found.
	 * @throws org.apache.commons.configuration.ConversionException
	 *             - is thrown if the key maps to an object that is not a
	 *             String/List.
	 * @throws java.lang.IllegalArgumentException
	 *             - if one of the tokens is malformed (does not contain an
	 *             equals sign).
	 */
	public static Properties getProperties(String key) throws ConversionException, IllegalArgumentException {
		return instance.config.getProperties(key);
	}
	
	public static Configuration getConfiguration(){
		return instance.config;
	}

}

package com.raffa.telco.api.proxy.wind3.init;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.util.Properties;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.ConfigurationFactory;
import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.log4j.core.config.xml.XmlConfigurationFactory;

import com.accenture.opco.api.proxy.core.baseline.PropertiesManager;

@WebServlet(loadOnStartup=1)
public class InitApplication extends HttpServlet {

	private static final long serialVersionUID = 5881554252486808465L;
	
	private static final Logger logger = LogManager.getLogger(InitApplication.class);
	
	public void init() throws ServletException {
		String appversion = null;
		InputStream is = null;
		try {
			super.init();
			logger.info("-------------------------------------------");
			logger.info(" TELCO API PROXY PARTNER - INIT CONFIGURATION");
			logger.info("-------------------------------------------");
			try {
				Properties properties = null;
				String folderName = null;
				String fileName = null;
				logger.info(getClass().getClassLoader().getResource("resource.txt").toString());
				is = getClass().getClassLoader().getResourceAsStream("resource.txt");
				logger.info(is);
				if (is != null) {
					properties = new Properties();
					properties.load(is);
					folderName = properties.getProperty("properties.folder.name");
					fileName = properties.getProperty("properties.file.name");
					appversion = properties.getProperty("app.version");
				} 
				logger.info("properties folder name: " + folderName);
				logger.info("properties file name: " + fileName);
				File file = new File(folderName + File.separator + fileName);
				//System.out.println("properties file: [" + file.getAbsolutePath() + "] exist[" + file.exists() + "]");
				if (file.exists()) {
					logger.info("load configuration from file " + file.getAbsolutePath());
					PropertiesManager.init(file);
					logger.info("Properties loaded");
					logger.debug("PUT properties.location " + file.getAbsolutePath());
				} else {
					PropertiesManager.init();
				} 
				if (properties != null) {
					PropertiesManager.addProperties(properties);
				}
				
				String logFilePath = PropertiesManager.getString("log.configuration.file.name");
				System.out.println("log4jFilePath [" + logFilePath + "]");
				if (StringUtils.isNotBlank(logFilePath)) {
					
					file = new File(logFilePath);
					System.out.println("log4j file: [" + file.getAbsolutePath() + "] exist[" + file.exists() + "]");
					if (file.exists()) {
						ConfigurationFactory.setConfigurationFactory(new XmlConfigurationFactory());
						Configurator.reconfigure(new URI(file.getAbsolutePath()));
						System.out.println(file);
					}
				}
			} catch (Exception ex) {
				logger.info("Error in loadProperties " + ex);
				logger.error("Exception", ex);
			} 
			
			logger.info("-------------------------------------------");
			logger.info(" TELCO API PROXY PARTNER " + ((appversion != null) ? (" v" + appversion) : "") + " - INIT CONFIGURATION DONE");
			logger.info("-------------------------------------------");
			logger.debug("done.");
		} catch (Throwable ex) {
			logger.info("Throwable " + ex);
			logger.error("Throwable", ex);
		} finally {
			 if (is!=null)
			       safeClose(is);
		  }
	}
	
	public static void safeClose(InputStream is) {
        if(is != null) {
      	try {
			  is.close();
               } catch (Exception e) {
	       logger.error("Init properties error",e);
          }
        }
   }

}

package com.raffa.http.client;

import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.annotation.Annotation;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import javax.net.ssl.SSLContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHeaders;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.CookieSpecs;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLContexts;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Logger;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.raffa.http.client.configuration.BaseConfiguration;
import com.raffa.http.client.exception.AuthorizationException;
import com.raffa.http.client.exception.RetryAuthorizationException;
import com.raffa.http.client.exception.SdpClientException;
import com.raffa.http.client.exception.WrongConfigurationException;

public abstract class BaseClient {
	
	protected static Log REPORT_LOGGER = LogFactory.getLog("REPORT_LOG");
	private static HashMap<String, SSLConnectionSocketFactory> connectionFactories = new HashMap<String, SSLConnectionSocketFactory>();
	private static HashMap<String, RequestConfig> requestConfigs = new HashMap<String, RequestConfig>();
	private static HashMap<String, TokenResponse> tokens = new HashMap<String, TokenResponse>();

	public static RequestConfig getRequestConfig(BaseConfiguration config, String host, int port) {
		RequestConfig requestConfig = requestConfigs.get(config.getOpcoId() + "_" + host + "_" + port);
		if (requestConfig == null) {
			requestConfig = RequestConfig.custom().setConnectTimeout(config.getConnectionTimeout())
					.setSocketTimeout(config.getSocketTimeout())
					.setConnectionRequestTimeout(config.getConnectionRequestTimeout()).build();
			requestConfigs.put(config.getOpcoId() + "_" + host + "_" + port, requestConfig);
		}
		return requestConfig;
	}
	
	private void manageAuth(BaseConfiguration config, HttpRequestBase httpRequest, String host ,int port) throws Exception{
		if (config.getAuthentication() != null) {
			switch(config.getAuthentication().getType()) {
				case BASIC:
					httpRequest.setHeader(HttpHeaders.AUTHORIZATION, config.getAuthentication().getBasicHeaderValue());
					break;
				case BEARER:
					TokenResponse tokenResponse = tokens.get(config.getOpcoId() + "_" + host + "_" + port);
					if (tokenResponse == null || !tokenResponse.isValid()) {
						tokenResponse = getToken(config, host, port, config.getAuthentication().getExtraHeader());
						if (tokenResponse != null)
							tokens.put(config.getOpcoId() + "_" + host + "_" + port, tokenResponse);
					}
					if (tokenResponse != null) {
						httpRequest.setHeader(HttpHeaders.AUTHORIZATION, tokenResponse.getAuthToken());

					} else
						throw new AuthorizationException();
					break;
				case CUSTOM_HEADER:
					for (Entry<String,String> header : config.getAuthentication().getExtraHeader().entrySet()) {
						httpRequest.addHeader(header.getKey(), header.getValue());
					}
					break;
				case NONE:
				default:
					break;
			}
		}
	}

	public static SSLConnectionSocketFactory getSSLConnectionSocketFactory(BaseConfiguration config, String host,
			int port) throws WrongConfigurationException, KeyStoreException, NoSuchAlgorithmException,
			CertificateException, IOException, KeyManagementException, UnrecoverableKeyException {
		SSLConnectionSocketFactory sslf = connectionFactories.get(config.getOpcoId() + "_" + host + "_" + port);

		if (sslf == null) {
			SSLContext sslcontext = null;

			if (config != null && config.isUseCertificate()) {
				if (!StringUtils.isBlank(config.getCertificatePath())) {
					File cert = new File(config.getCertificatePath());
					if (!cert.exists()) {
						throw new WrongConfigurationException(
								"Certificate file " + config.getCertificatePath() + " not found");
					}
					KeyStore keyStore = KeyStore.getInstance("PKCS12"); // client certificate holder
					FileInputStream instream = new FileInputStream(cert);
					try {
						keyStore.load(instream, config.getCertificatePassword().toCharArray());
					} finally {
						instream.close();
					}
					sslcontext = SSLContexts.custom()
							.loadTrustMaterial(null, /* new TrustSelfSignedStrategy() */ new TrustStrategy() {
								// @Override
								public boolean isTrusted(X509Certificate[] chain, String authType)
										throws CertificateException {
									return true;
								}
							})

							.loadKeyMaterial(keyStore, config.getCertificatePassword().toCharArray()) /*
																										 * this keystore
																										 * must contain
																										 * the key/cert
																										 * of the client
																										 */
							.build();
				}
			}

			if (sslcontext == null) {
//				sslcontext = SSLContexts.createDefault();
				sslcontext = SSLContexts.custom().loadTrustMaterial(null, new TrustStrategy() {
					public boolean isTrusted(X509Certificate[] chain, String authType) throws CertificateException {
						return true;
					}
				}).build();
			}

			sslf = new SSLConnectionSocketFactory(sslcontext, SSLConnectionSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
			connectionFactories.put(config.getOpcoId() + "_" + host + "_" + port, sslf);
		}
		return sslf;
	}

	public static CloseableHttpClient getHttpClient(BaseConfiguration config, String host, int port)
			throws KeyManagementException, UnrecoverableKeyException, WrongConfigurationException, KeyStoreException,
			NoSuchAlgorithmException, CertificateException, IOException {

		SSLConnectionSocketFactory sslsf = getSSLConnectionSocketFactory(config, host, port);
		
		org.apache.http.config.Registry<ConnectionSocketFactory> registry = org.apache.http.config.RegistryBuilder
				.<ConnectionSocketFactory>create().register("https", sslsf)
				.register("http", new PlainConnectionSocketFactory()).build();
		PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager(registry);
		
		// CloseableHttpClient
		return HttpClients.custom().setSSLSocketFactory(sslsf).setConnectionManager(cm)
				.setDefaultRequestConfig(RequestConfig.custom().setCookieSpec(CookieSpecs.STANDARD).build())
				.disableAutomaticRetries().build();
		
	}

	public ReportLine buildReportLine(ReportLine reportLine, ClientResponse clientResponse) {
		if (clientResponse != null) {
			reportLine.setStatusLine(Integer.valueOf(clientResponse.getStatusLine().getStatusCode()));
			reportLine.setStartTime(Long.valueOf(clientResponse.getStart()));
			reportLine.setEndTime(Long.valueOf(clientResponse.getEnd()));
			reportLine.setUrl(clientResponse.getUrl());
		} else {
			reportLine.setError("Unparsable response");
		} 
		return reportLine;
	}

	public ReportLine buildReportLine(ReportLine reportLine, Exception e) {
		if (e instanceof SdpClientException) {
			reportLine.setElapsedTime(((SdpClientException)e).getElapsedTime());
			reportLine.setError(((SdpClientException)e).getReason());
		} else {
			reportLine.setError((e.getCause() != null) ? e.getCause().getClass().getName() : e.getClass().getName());
		} 
		return reportLine;
	}
	
	public <T> ClientResponse doGet(BaseConfiguration config, String url, Map<String, String> headers,
			Map<String, String> parameters) throws Exception {
		
		Logger logger = LogManager.getLogger(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);
		
		ClientResponse clientResponse = new ClientResponse();

		CloseableHttpResponse response = null;

		try {
			HttpGet method = new HttpGet(url);
			

			if (parameters != null) {
				URIBuilder builder = new URIBuilder(method.getURI());
				for (Entry<String, String> entry : parameters.entrySet()) {
					builder.addParameter(entry.getKey(), entry.getValue());
					if (config.isVerbose())
						logger.debug("add Parameter " + entry.getKey() + ":" + entry.getValue());
				}
				method.setURI(builder.build());
			}

			if (headers != null && !headers.isEmpty()) {

				for (Entry<String, String> entry : headers.entrySet()) {
					if (entry.getValue() != null) {
						method.addHeader(entry.getKey(), entry.getValue());
						if (config.isVerbose())
							logger.debug("add Header " + entry.getKey() + ":" + entry.getValue());
					}
				}
			}

			String host = method.getURI().getHost();
			int port = method.getURI().getPort() > 0 ? method.getURI().getPort()
					: "https".equals(method.getURI().getScheme()) ? 443 : 80;

			CloseableHttpClient client = getHttpClient(config, host, port);
			method.setConfig(getRequestConfig(config, host, port));

//			if (config.getAuthentication() != null) {
//				if (config.getAuthentication().getType() == AutenticationType.BASIC) {
//					method.setHeader(HttpHeaders.AUTHORIZATION, config.getAuthentication().getBasicHeaderValue());
//
//				} else if (config.getAuthentication().getType() == AutenticationType.BEARER) {
//					TokenResponse tokenResponse = tokens.get(config.getOpcoId() + "_" + host + "_" + port);
//					if (tokenResponse == null || !tokenResponse.isValid()) {
//						tokenResponse = getToken(config, host, port, config.getAuthentication().getExtraHeader());
//						if (tokenResponse != null)
//							tokens.put(config.getOpcoId() + "_" + host + "_" + port, tokenResponse);
//
//					}
//
//					if (tokenResponse != null) {
//						method.setHeader(HttpHeaders.AUTHORIZATION, tokenResponse.getAuthToken());
//
////						if (config.isVerbose())
////							logger.debug("add AUTHORIZATION Header - "+HttpHeaders.AUTHORIZATION+":"+tokenResponse.getAuthToken());
//
//					} else
//						throw new AuthorizationException();
//				}
//			}
			manageAuth(config, method, host, port);
			HttpEntity entity = null;
			long start = System.currentTimeMillis();
			long end = -1L;
			try {
				url = method.getURI().toString();
				if (config.isVerbose())
					logger.debug("getURI  " + url);
				
				clientResponse.setUrl(url);
		        clientResponse.setStart(start);
				response = client.execute(method);
				end = System.currentTimeMillis();
				logger.info(method.getMethod() + " " + url + " - statusLine " + response.getStatusLine() + " - time: " + (end - start) + "ms");

				clientResponse.setEnd(end);
				clientResponse.setHeaders(response.getAllHeaders());
				clientResponse.setStatusLine(response.getStatusLine());

				entity = response.getEntity();

				
				if (entity != null) {
					String body = EntityUtils.toString(entity, "UTF-8");
					clientResponse.setBody(body);
					if (config.isVerbose())
						logger.debug("response: " + (body != null ? body.replaceAll("[\n\r\t]+", "") : null));

				}
			} catch (ConnectException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("ConnectException " + e.getMessage() + " - uri " + url + " - time: " + (end - start) + "ms",e );
				throw new SdpClientException("ConnectException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (IOException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("IOException - uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("IOException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (Exception e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("Exception uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("Exception while calling " + url, e, url, Long.valueOf(end - start));
			} finally {
				if (entity != null) {
					// do something useful with the response body and ensure it is fully consumed
					EntityUtils.consume(entity);
				}
				if (response != null)
					response.close();
			}
		} catch (SdpClientException e) {
			throw e;
		} catch (Exception e) {
			logger.error("Exception ", e);
			throw new SdpClientException("Exception", e);
		}
		return clientResponse;
	}

	public <T> ClientResponse doPost(BaseConfiguration config, String url, Map<String, String> headers, T requestObject)
			throws SdpClientException, Exception {
//		Log logger = LogFactory
//				.getLog(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);
		 Logger logger = LogManager.getLogger(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);
		ClientResponse clientResponse = new ClientResponse();

		CloseableHttpResponse response = null;

		try {
			HttpPost method = new HttpPost(url);

			if (headers != null && !headers.isEmpty()) {

				for (Entry<String, String> entry : headers.entrySet()) {
					if (entry.getValue() != null) {
						method.addHeader(entry.getKey(), entry.getValue());
						if (config.isVerbose())
							logger.debug("add Header " + entry.getKey() + ":" + entry.getValue());
					}
				}
			}

			String host = method.getURI().getHost();
			int port = method.getURI().getPort() > 0 ? method.getURI().getPort()
					: "https".equals(method.getURI().getScheme()) ? 443 : 80;

			CloseableHttpClient client = getHttpClient(config, host, port);
			method.setConfig(getRequestConfig(config, host, port));
			

			manageAuth(config, method, host, port);
			HttpEntity entity = null;
			long start = System.currentTimeMillis();
			long end = -1L;
			try {
				if (requestObject != null) {

					if (requestObject instanceof String) {
						if (config.isVerbose())
							logger.debug("request " + ((String) requestObject).replaceAll("[\n\r\t]+", ""));

						StringEntity stringEntity = new StringEntity((String) requestObject,
								ContentType.APPLICATION_JSON);
						method.setEntity(stringEntity);
					} 
					
					else if (requestObject instanceof FormTypeRequest) {
						BeanInfo info = Introspector.getBeanInfo(requestObject.getClass(), Object.class);
						List<NameValuePair> fieldList = new ArrayList<NameValuePair>();
						
						List<PropertyDescriptor> propDescList = Arrays.asList(info.getPropertyDescriptors());
						for (PropertyDescriptor descriptor :propDescList) {
							
							boolean ignore = requestObject.getClass().getDeclaredField(descriptor.getName()).isAnnotationPresent(JsonIgnore.class);
							if (!ignore) {
								Object value = getPropertyValue(requestObject, descriptor);
								if (value != null) {
									JsonProperty propertyName = getAnnotation(descriptor.getName(), requestObject.getClass(), JsonProperty.class);
									fieldList.add(new BasicNameValuePair(propertyName==null?descriptor.getName():propertyName.value(), value.toString()));
								}
							}
						}
						HttpEntity requestEntity =  new UrlEncodedFormEntity(fieldList,StandardCharsets.UTF_8);
						if (config.isVerbose()) {
							
							logger.debug("request :" + requestEntity );
							logger.debug("content :" + new BufferedReader(new InputStreamReader(requestEntity.getContent(),StandardCharsets.UTF_8)).lines().collect(Collectors.joining("\n")));
						}
						method.setEntity(requestEntity);
					}
					
					else {
						ObjectMapper mapper = new ObjectMapper();
						mapper.setSerializationInclusion(Include.NON_NULL);

						String requestString = mapper.writeValueAsString(requestObject);
						if (config.isVerbose())
							logger.debug("request " + requestString.replaceAll("[\n\r\t]+", ""));

						StringEntity stringEntity = new StringEntity(requestString, ContentType.APPLICATION_JSON);
						method.setEntity(stringEntity);
					}
				}
				url = method.getURI().toString();
				if (config.isVerbose())
					logger.debug("getURI  " + url); 
				clientResponse.setUrl(url);
				clientResponse.setStart(start);
				response = client.execute(method);
				end = System.currentTimeMillis();
				logger.info(method.getMethod() + " " + url + " - statusLine " + response.getStatusLine() + " - time: " + (end - start) + "ms");
		        clientResponse.setEnd(end);
				
				clientResponse.setHeaders(response.getAllHeaders());
				clientResponse.setStatusLine(response.getStatusLine());

				entity = response.getEntity();

				
				if (entity != null) {
					String body = EntityUtils.toString(entity, "UTF-8");
					clientResponse.setBody(body);
					if (config.isVerbose())
						logger.debug("response: " + (body != null ? body.replaceAll("[\n\r\t]+", "") : null));

				}
			} catch (ConnectException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("ConnectException " + e.getMessage() + " - uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("ConnectException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (IOException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("IOException - uri " + url + " - time: " + (end - start) + "ms",e);
				throw new SdpClientException("IOException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (Exception e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("Exception uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("Exception while calling " + url, e, url, Long.valueOf(end - start));
			} finally {
				if (entity != null) {
					// do something useful with the response body and ensure it is fully consumed
					EntityUtils.consume(entity);
				}
				if (response != null)
					response.close();
			}
		} catch (SdpClientException e) {
			throw e;
		} catch (Exception e) {
			logger.error("Exception ", e);
			throw new SdpClientException("Exception", e);
		}
		return clientResponse;
	}

	public <T> ClientResponse doDelete(BaseConfiguration config, String url, Map<String, String> headers,
			Map<String, String> parameters) throws SdpClientException, Exception {

//		Log logger = LogFactory
//				.getLog(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);
		 Logger logger = LogManager.getLogger(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);

		ClientResponse clientResponse = new ClientResponse();

		CloseableHttpResponse response = null;

		try {
			HttpDelete method = new HttpDelete(url);

			if (parameters != null) {
				URIBuilder builder = new URIBuilder(method.getURI());
				for (Entry<String, String> entry : parameters.entrySet()) {
					builder.addParameter(entry.getKey(), entry.getValue());
					if (config.isVerbose())
						logger.debug("add Parameter " + entry.getKey() + ":" + entry.getValue());
				}
				method.setURI(builder.build());
			}

			if (headers != null && !headers.isEmpty()) {

				for (Entry<String, String> entry : headers.entrySet()) {
					if (entry.getValue() != null) {
						method.addHeader(entry.getKey(), entry.getValue());
						if (config.isVerbose())
							logger.debug("add Header " + entry.getKey() + ":" + entry.getValue());
					}
				}
			}

			String host = method.getURI().getHost();
			int port = method.getURI().getPort() > 0 ? method.getURI().getPort()
					: "https".equals(method.getURI().getScheme()) ? 443 : 80;

			CloseableHttpClient client = getHttpClient(config, host, port);
			method.setConfig(getRequestConfig(config, host, port));
			
//			if (config.getAuthentication() != null) {
//				if (config.getAuthentication().getType() == AutenticationType.BASIC) {
//					method.setHeader(HttpHeaders.AUTHORIZATION, config.getAuthentication().getBasicHeaderValue());
//
//				} else if (config.getAuthentication().getType() == AutenticationType.BEARER) {
//					TokenResponse tokenResponse = tokens.get(config.getOpcoId() + "_" + host + "_" + port);
//					if (tokenResponse == null || !tokenResponse.isValid()) {
//						tokenResponse = getToken(config, host, port, config.getAuthentication().getExtraHeader());
//						if (tokenResponse != null)
//							tokens.put(config.getOpcoId() + "_" + host + "_" + port, tokenResponse);
//
//					}
//
//					if (tokenResponse != null) {
//						method.setHeader(HttpHeaders.AUTHORIZATION, tokenResponse.getAuthToken());
//
////						if (config.isVerbose())
////							logger.debug("add AUTHORIZATION Header - "+HttpHeaders.AUTHORIZATION+":"+tokenResponse.getAuthToken());
//
//					} else
//						throw new AuthorizationException();
//				}
//			}
			manageAuth(config, method, host, port);
			HttpEntity entity = null;
			long start = System.currentTimeMillis();
			long end = -1L;
			try {
				url = method.getURI().toString();
				if (config.isVerbose())
					logger.debug("getURI  " + url); 
				clientResponse.setUrl(url);
				clientResponse.setStart(start);
				response = client.execute(method);
				end = System.currentTimeMillis();
				logger.info(method.getMethod() + " " + url + " - statusLine " + response.getStatusLine() + " - time: " + (end - start) + "ms");
		        clientResponse.setEnd(end);

				clientResponse.setHeaders(response.getAllHeaders());
				clientResponse.setStatusLine(response.getStatusLine());

				entity = response.getEntity();

				if (entity != null) {
					String body = EntityUtils.toString(entity, "UTF-8");
					clientResponse.setBody(body);
					if (config.isVerbose())
						logger.debug("response: " + (body != null ? body.replaceAll("[\n\r\t]+", "") : null));

				}
			}catch (ConnectException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("ConnectException " + e.getMessage() + " - uri " + url + " - time: " + (end - start) + "ms",e);
				throw new SdpClientException("ConnectException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (IOException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("IOException - uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("IOException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (Exception e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("Exception uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("Exception while calling " + url, e, url, Long.valueOf(end - start));
			} finally {
				if (entity != null) {
					// do something useful with the response body and ensure it is fully consumed
					EntityUtils.consume(entity);
				}
				if (response != null)
					response.close();
			}
		} catch (SdpClientException e) {
			throw e;
		} catch (Exception e) {
			logger.error("Exception ", e);
			throw new SdpClientException("Exception", e);
		}
		return clientResponse;
	}

	public <T> ClientResponse doDelete(BaseConfiguration config, String url, Map<String, String> headers,
			Map<String, String> parameters, T requestObject) throws SdpClientException, Exception {

		 Logger logger = LogManager.getLogger(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);
		ClientResponse clientResponse = new ClientResponse();

		CloseableHttpResponse response = null;

		try {
			HttpPost method = new HttpPost(url) {
				public final static String METHOD_NAME = "DELETE";

				@Override
				public String getMethod() {
					return METHOD_NAME;
				}

			};

			if (parameters != null) {
				URIBuilder builder = new URIBuilder(method.getURI());
				for (Entry<String, String> entry : parameters.entrySet()) {
					builder.addParameter(entry.getKey(), entry.getValue());
					if (config.isVerbose())
						logger.debug("add Parameter " + entry.getKey() + ":" + entry.getValue());
				}
				method.setURI(builder.build());
			}

			if (headers != null && !headers.isEmpty()) {

				for (Entry<String, String> entry : headers.entrySet()) {
					if (entry.getValue() != null) {
						method.addHeader(entry.getKey(), entry.getValue());
						if (config.isVerbose())
							logger.debug("add Header " + entry.getKey() + ":" + entry.getValue());
					}
				}
			}

			String host = method.getURI().getHost();
			int port = method.getURI().getPort() > 0 ? method.getURI().getPort()
					: "https".equals(method.getURI().getScheme()) ? 443 : 80;

			CloseableHttpClient client = getHttpClient(config, host, port);
			method.setConfig(getRequestConfig(config, host, port));


			manageAuth(config, method, host, port);
			HttpEntity entity = null;
			long start = System.currentTimeMillis();
			long end = -1L;
			try {
				if (requestObject != null) {

					if (requestObject instanceof String) {
						if (config.isVerbose())
							logger.debug("request " + ((String) requestObject).replaceAll("[\n\r\t]+", ""));

						StringEntity stringEntity = new StringEntity((String) requestObject,
								ContentType.APPLICATION_JSON);
						method.setEntity(stringEntity);
					} 
					else if (requestObject instanceof FormTypeRequest) {
						BeanInfo info = Introspector.getBeanInfo(requestObject.getClass(), Object.class);
						List<NameValuePair> fieldList = new ArrayList<NameValuePair>();
						
						List<PropertyDescriptor> propDescList = Arrays.asList(info.getPropertyDescriptors());
						for (PropertyDescriptor descriptor :propDescList) {
							
							boolean ignore = requestObject.getClass().getDeclaredField(descriptor.getName()).isAnnotationPresent(JsonIgnore.class);
							if (!ignore) {
								Object value = getPropertyValue(requestObject, descriptor);
								if (value != null) {
									JsonProperty propertyName = getAnnotation(descriptor.getName(), requestObject.getClass(), JsonProperty.class);
									fieldList.add(new BasicNameValuePair(propertyName==null?descriptor.getName():propertyName.value(), value.toString()));
								}
							}
						}
						HttpEntity requestEntity =  new UrlEncodedFormEntity(fieldList,StandardCharsets.UTF_8);
						if (config.isVerbose()) {
							logger.debug("request :" + requestEntity );
							logger.debug("content :" + new BufferedReader(new InputStreamReader(requestEntity.getContent(),StandardCharsets.UTF_8)).lines().collect(Collectors.joining("\n")));
							
						}
						method.setEntity(requestEntity);
					}
					
					else {
						ObjectMapper mapper = new ObjectMapper();
						mapper.setSerializationInclusion(Include.NON_NULL);

						String requestString = mapper.writeValueAsString(requestObject);
						if (config.isVerbose())
							logger.debug("request " + requestString.replaceAll("[\n\r\t]+", ""));

						StringEntity stringEntity = new StringEntity(requestString, ContentType.APPLICATION_JSON);
						method.setEntity(stringEntity);
					}
				}

				url = method.getURI().toString();
				if (config.isVerbose())
					logger.debug("getURI  " + url); 
				clientResponse.setUrl(url);
				clientResponse.setStart(start);
				response = client.execute((HttpUriRequest)method);
				end = System.currentTimeMillis();
				logger.info(method.getMethod() + " " + url + " - statusLine " + response.getStatusLine() + " - time: " + (end - start) + "ms");
				clientResponse.setEnd(end);
				
				clientResponse.setHeaders(response.getAllHeaders());
				clientResponse.setStatusLine(response.getStatusLine());

				entity = response.getEntity();

				if (entity != null) {
					String body = EntityUtils.toString(entity, "UTF-8");
					clientResponse.setBody(body);
					if (config.isVerbose())
						logger.debug("response: " + (body != null ? body.replaceAll("[\n\r\t]+", "") : null));

				}
			} catch (ConnectException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("ConnectException " + e.getMessage() + " - uri " + url + " - time: " + (end - start) + "ms",e );
				throw new SdpClientException("ConnectException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (IOException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("IOException - uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("IOException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (Exception e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("Exception uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("Exception while calling " + url, e, url, Long.valueOf(end - start));
			} finally {
				if (entity != null) {
					// do something useful with the response body and ensure it is fully consumed
					EntityUtils.consume(entity);
				}
				if (response != null)
					response.close();
			}
		} catch (SdpClientException e) {
			throw e;
		} catch (Exception e) {
			logger.error("Exception ", e);
			throw new SdpClientException("Exception", e);
		}
		return clientResponse;
	}

	public <T> ClientResponse doPatch(BaseConfiguration config, String url, Map<String, String> headers,
			T requestObject) throws SdpClientException, Exception {
//		Log logger = LogFactory
//				.getLog(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);
		 Logger logger = LogManager.getLogger(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);
		ClientResponse clientResponse = new ClientResponse();

		CloseableHttpResponse response = null;

		try {
			HttpPatch method = new HttpPatch(url);

			if (headers != null && !headers.isEmpty()) {

				for (Entry<String, String> entry : headers.entrySet()) {
					if (entry.getValue() != null) {
						method.addHeader(entry.getKey(), entry.getValue());
						if (config.isVerbose())
							logger.debug("add Header " + entry.getKey() + ":" + entry.getValue());
					}
				}
			}

			String host = method.getURI().getHost();
			int port = method.getURI().getPort() > 0 ? method.getURI().getPort()
					: "https".equals(method.getURI().getScheme()) ? 443 : 80;

			CloseableHttpClient client = getHttpClient(config, host, port);
			method.setConfig(getRequestConfig(config, host, port));

			manageAuth(config, method, host, port);
			HttpEntity entity = null;
			long start = System.currentTimeMillis();
			long end = -1L;
			try {
				if (requestObject != null) {

					if (requestObject instanceof String) {
						if (config.isVerbose())
							logger.debug("request " + ((String) requestObject).replaceAll("[\n\r\t]+", ""));

						StringEntity stringEntity = new StringEntity((String) requestObject,
								ContentType.APPLICATION_JSON);
						method.setEntity(stringEntity);
					} else if (requestObject instanceof FormTypeRequest) {
						BeanInfo info = Introspector.getBeanInfo(requestObject.getClass(), Object.class);
						List<NameValuePair> fieldList = new ArrayList<NameValuePair>();
						
						List<PropertyDescriptor> propDescList = Arrays.asList(info.getPropertyDescriptors());
						for (PropertyDescriptor descriptor :propDescList) {
							
							boolean ignore = requestObject.getClass().getDeclaredField(descriptor.getName()).isAnnotationPresent(JsonIgnore.class);
							if (!ignore) {
								Object value = getPropertyValue(requestObject, descriptor);
								if (value != null) {
									JsonProperty propertyName = getAnnotation(descriptor.getName(), requestObject.getClass(), JsonProperty.class);
									fieldList.add(new BasicNameValuePair(propertyName==null?descriptor.getName():propertyName.value(), value.toString()));
								}
							}
						}
						HttpEntity requestEntity =  new UrlEncodedFormEntity(fieldList,StandardCharsets.UTF_8);
						if (config.isVerbose()) {
							logger.debug("request :" + requestEntity );
							logger.debug("content :" + new BufferedReader(new InputStreamReader(requestEntity.getContent(),StandardCharsets.UTF_8)).lines().collect(Collectors.joining("\n")));
						}
						method.setEntity(requestEntity);
					}else {
						ObjectMapper mapper = new ObjectMapper();
						mapper.setSerializationInclusion(Include.NON_NULL);

						String requestString = mapper.writeValueAsString(requestObject);
						if (config.isVerbose())
							logger.debug("request " + requestString.replaceAll("[\n\r\t]+", ""));

						StringEntity stringEntity = new StringEntity(requestString, ContentType.APPLICATION_JSON);
						method.setEntity(stringEntity);
					}
				}
				url = method.getURI().toString();
		        if (config.isVerbose())
		          logger.debug("getURI  " + url); 
		        clientResponse.setUrl(url);
		        clientResponse.setStart(start);
		        response = client.execute((HttpUriRequest)method);
		        end = System.currentTimeMillis();
		        logger.info(method.getMethod() + " " + url + " - statusLine " + response.getStatusLine() + " - time: " + (end - start) + "ms");
		        clientResponse.setEnd(end);

				clientResponse.setHeaders(response.getAllHeaders());
				clientResponse.setStatusLine(response.getStatusLine());

				entity = response.getEntity();

				logger.debug("statusLine " + response.getStatusLine());
				if (entity != null) {
					String body = EntityUtils.toString(entity, "UTF-8");
					clientResponse.setBody(body);
					if (config.isVerbose())
						logger.debug("response: " + (body != null ? body.replaceAll("[\n\r\t]+", "") : null));

				}
			} catch (ConnectException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("ConnectException " + e.getMessage() + " - uri " + url + " - time: " + (end - start) + "ms",e);
				throw new SdpClientException("ConnectException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (IOException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("IOException - uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("IOException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (Exception e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("Exception uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("Exception while calling " + url, e, url, Long.valueOf(end - start));
			} finally {
				if (entity != null) {
					// do something useful with the response body and ensure it is fully consumed
					EntityUtils.consume(entity);
				}
				if (response != null)
					response.close();
			}
		} catch (SdpClientException e) {
			throw e;
		} catch (Exception e) {
			logger.error("Exception ", e);
			throw new SdpClientException("Exception", e);
		}
		return clientResponse;
	}
	
	//NEW ONE MISSING METHOD 
	
	public <T> ClientResponse doPut(BaseConfiguration config, String url, Map<String, String> headers,
			T requestObject) throws SdpClientException, Exception {
//		Log logger = LogFactory
//				.getLog(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);
		 Logger logger = LogManager.getLogger(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);
		ClientResponse clientResponse = new ClientResponse();

		CloseableHttpResponse response = null;

		try {
			HttpPut method = new HttpPut(url);

			if (headers != null && !headers.isEmpty()) {

				for (Entry<String, String> entry : headers.entrySet()) {
					if (entry.getValue() != null) {
						method.addHeader(entry.getKey(), entry.getValue());
						if (config.isVerbose())
							logger.debug("add Header " + entry.getKey() + ":" + entry.getValue());
					}
				}
			}

			String host = method.getURI().getHost();
			int port = method.getURI().getPort() > 0 ? method.getURI().getPort()
					: "https".equals(method.getURI().getScheme()) ? 443 : 80;

			CloseableHttpClient client = getHttpClient(config, host, port);
			method.setConfig(getRequestConfig(config, host, port));

			manageAuth(config, method, host, port);
			HttpEntity entity = null;
			long start = System.currentTimeMillis();
			long end = -1L;
			try {
				if (requestObject != null) {

					if (requestObject instanceof String) {
						if (config.isVerbose())
							logger.debug("request " + ((String) requestObject).replaceAll("[\n\r\t]+", ""));

						StringEntity stringEntity = new StringEntity((String) requestObject,
								ContentType.APPLICATION_JSON);
						method.setEntity(stringEntity);
					} else if (requestObject instanceof FormTypeRequest) {
						BeanInfo info = Introspector.getBeanInfo(requestObject.getClass(), Object.class);
						List<NameValuePair> fieldList = new ArrayList<NameValuePair>();
						
						List<PropertyDescriptor> propDescList = Arrays.asList(info.getPropertyDescriptors());
						for (PropertyDescriptor descriptor :propDescList) {
							
							boolean ignore = requestObject.getClass().getDeclaredField(descriptor.getName()).isAnnotationPresent(JsonIgnore.class);
							if (!ignore) {
								Object value = getPropertyValue(requestObject, descriptor);
								if (value != null) {
									JsonProperty propertyName = getAnnotation(descriptor.getName(), requestObject.getClass(), JsonProperty.class);
									fieldList.add(new BasicNameValuePair(propertyName==null?descriptor.getName():propertyName.value(), value.toString()));
								}
							}
						}
						HttpEntity requestEntity =  new UrlEncodedFormEntity(fieldList,StandardCharsets.UTF_8);
						if (config.isVerbose()) {
							logger.debug("request :" + requestEntity );
							logger.debug("content :" + new BufferedReader(new InputStreamReader(requestEntity.getContent(),StandardCharsets.UTF_8)).lines().collect(Collectors.joining("\n")));
						}
						method.setEntity(requestEntity);
					}else {
						ObjectMapper mapper = new ObjectMapper();
						mapper.setSerializationInclusion(Include.NON_NULL);

						String requestString = mapper.writeValueAsString(requestObject);
						if (config.isVerbose())
							logger.debug("request " + requestString.replaceAll("[\n\r\t]+", ""));

						StringEntity stringEntity = new StringEntity(requestString, ContentType.APPLICATION_JSON);
						method.setEntity(stringEntity);
					}
				}
				url = method.getURI().toString();
		        if (config.isVerbose())
		          logger.debug("getURI  " + url); 
		        clientResponse.setUrl(url);
		        clientResponse.setStart(start);
		        response = client.execute((HttpUriRequest)method);
		        end = System.currentTimeMillis();
		        logger.info(method.getMethod() + " " + url + " - statusLine " + response.getStatusLine() + " - time: " + (end - start) + "ms");
		        clientResponse.setEnd(end);

				clientResponse.setHeaders(response.getAllHeaders());
				clientResponse.setStatusLine(response.getStatusLine());

				entity = response.getEntity();

				logger.debug("statusLine " + response.getStatusLine());
				if (entity != null) {
					String body = EntityUtils.toString(entity, "UTF-8");
					clientResponse.setBody(body);
					if (config.isVerbose())
						logger.debug("response: " + (body != null ? body.replaceAll("[\n\r\t]+", "") : null));

				}
			} catch (ConnectException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("ConnectException " + e.getMessage() + " - uri " + url + " - time: " + (end - start) + "ms",e);
				throw new SdpClientException("ConnectException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (IOException e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("IOException - uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("IOException while calling " + url, e, url, Long.valueOf(end - start));
			} catch (Exception e) {
				end = System.currentTimeMillis();
				logger.error(e.getMessage(), e);
				logger.error("Exception uri " + url + " - time: " + (end - start) + "ms", e);
				throw new SdpClientException("Exception while calling " + url, e, url, Long.valueOf(end - start));
			} finally {
				if (entity != null) {
					// do something useful with the response body and ensure it is fully consumed
					EntityUtils.consume(entity);
				}
				if (response != null)
					response.close();
			}
		} catch (SdpClientException e) {
			throw e;
		} catch (Exception e) {
			logger.error("Exception ", e);
			throw new SdpClientException("Exception", e);
		}
		return clientResponse;
	}

	public TokenResponse getToken(BaseConfiguration config, String host, int port, Map<String, String> extraHeaders)
			throws SdpClientException {
		Logger logger = LogManager.getLogger(config.getLogClassPackage() != null ? config.getLogClassPackage() : BaseClient.class);
		TokenResponse token = null;
		CloseableHttpResponse response = null;
		try {
			RequestConfig requestConfig = getRequestConfig(config, host, port);
			HttpPost httpPost = new HttpPost(config.getAuthorizationUrl());
			httpPost.setConfig(requestConfig);
			String params = config.getAuthentication().getParams();
			if (params == null) {
				httpPost.setHeader(HttpHeaders.AUTHORIZATION, config.getAuthentication().getBasicHeaderValue());
				httpPost.setEntity(new StringEntity("grant_type=client_credentials", ContentType.APPLICATION_FORM_URLENCODED));
			}else {
				httpPost.setEntity(new StringEntity(params, ContentType.APPLICATION_FORM_URLENCODED));
			}
			httpPost.setHeader(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_FORM_URLENCODED.getMimeType());

			if (extraHeaders != null) {
				for (Entry<String, String> entry : extraHeaders.entrySet()) {
					httpPost.addHeader(entry.getKey(), entry.getValue());
					if (config.isVerbose())
						logger.debug("add header - key[{}] value[{}]",entry.getKey(),entry.getValue());
				}
			}

			CloseableHttpClient httpclient = getHttpClient(config, host, port);
		
			// Executing the request.

			HttpEntity entity = null;
			try {
				if (config.isVerbose())
					logger.debug("calling url [{}] whith header Authorization [{}]", config.getAuthorizationUrl(), (config.getAuthentication()!=null?config.getAuthentication().getBasicHeaderValue():null) );
				long executionTime = System.currentTimeMillis();
				response = httpclient.execute(httpPost);
				
				if (response != null) {
					
					if (config.isVerbose())
						logger.debug("response: {} statusLine: {}",response,(response != null ? response.getStatusLine() : null));
					
					int statusCode = response.getStatusLine().getStatusCode();
					String stringStatuCode = String.valueOf(statusCode);
					if (stringStatuCode.matches(config.getAuthentication().getGetTokenGoodRegex())) {
						//OK 
						entity = response.getEntity();
						String responseString = EntityUtils.toString(entity);
						if (config.isVerbose())
							logger.debug("responseString [{}]",responseString);
						Gson gson = new Gson();
						token = gson.fromJson(responseString, TokenResponse.class);
						
						if (token == null || token.getAccessToken()==null)
							throw new RetryAuthorizationException("Token error is retriable");
						
						token.creationDate = executionTime;
						if (config.isVerbose())
							logger.debug("token [{}]",token);
					}
					else if (stringStatuCode.matches(config.getAuthentication().getGetTokenRetryRegex())) {
						//ERROR RETRY 
						//NEW AUTH EXCEPTION
						if (config.isVerbose()) 
							logger.debug("getToken statusCode [{}] throw retry exception", stringStatuCode);
						throw new RetryAuthorizationException("Token error is retriable");
						
					}else {
						if (config.isVerbose()) 
							logger.debug("getToken statusCode [{}] throw erorr exception", stringStatuCode);
						throw new AuthorizationException("Token error IS NOT retriable");
					}
				}
			}
			catch (ConnectException e) {
				logger.error("ConnectException ");
				throw new RetryAuthorizationException("ConnectException while calling " + config.getAuthorizationUrl(), e);
			}
			catch (IOException e) {
				logger.error("IOException ");
				throw new RetryAuthorizationException("IOException while calling " + config.getAuthorizationUrl(), e);
			}
			catch (SdpClientException sdpEx) {
				throw sdpEx;
			}
			catch (Exception e) {
				logger.error("Exception ", e);
				throw new AuthorizationException("Exception while calling " + config.getAuthorizationUrl(), e);
			} finally {
				if (entity != null) {
					// do something useful with the response body
					// and ensure it is fully consumed
					EntityUtils.consume(entity);
				}
				if (response != null)
					response.close();
			}
		} catch (SdpClientException e) {
			throw e;
		} catch (Exception e) {
			logger.debug("Exception ", e);
			throw new SdpClientException("Exception", e);
		} finally {

		}

		return token;
	}

	

	protected class TokenResponse {
		private String scope;
		private String token_type;
		private int expires_in;
		private String refresh_token;
		private String access_token;
		private long creationDate;

		public String getScope() {
			return scope;
		}

		public void setScope(String scope) {
			this.scope = scope;
		}

		public String getTokenType() {
			return token_type;
		}

		public void setTokenType(String tokenType) {
			this.token_type = tokenType;
		}

		public int getExpiresIn() {
			return expires_in;
		}

		public void setExpiresIn(int expiresIn) {
			this.expires_in = expiresIn;
		}

		public String getRefreshToken() {
			return refresh_token;
		}

		public void setRefreshToken(String refreshToken) {
			this.refresh_token = refreshToken;
		}

		public String getAccessToken() {
			return access_token;
		}

		public void setAccessToken(String accessToken) {
			this.access_token = accessToken;
		}

		public long getCreationDate() {
			return creationDate;
		}

		public void setCreationDate(long creationDate) {
			this.creationDate = creationDate;
		}

		public String getAuthToken() {
			return StringUtils.capitalize(token_type + " " + access_token);
		}

		public boolean isValid() {
//			return (System.currentTimeMillis() < (creationDate + expires_in + 10));
			return (System.currentTimeMillis() < (creationDate+(expires_in*1000) - 10000));
		}

		@Override
		public String toString() {
			return "TokenResponse [" + (scope != null ? "scope=" + scope + ", " : "")
					+ (token_type != null ? "token_type=" + token_type + ", " : "") + "expires_in=" + expires_in + ", "
					+ (refresh_token != null ? "refresh_token=" + refresh_token + ", " : "")
					+ (access_token != null ? "access_token=" + access_token + ", " : "")
					+ (getAuthToken() != null ? "getAuthToken=" + getAuthToken() + ", " : "") + "]";
		}

	}
	
	private static Object getPropertyValue(Object instance, PropertyDescriptor descriptor) {
		Object value = null;
		try {
			value = descriptor.getReadMethod().invoke(instance);
		}
		catch (Exception e) {
			value = null;
		}
		return value;
	}
	
	public static <T extends Annotation> T getAnnotation(String fieldname, Class entity, Class<T> annotationClass){
		try {
			return entity.getDeclaredField(fieldname).getAnnotation(annotationClass);
		}catch (Exception e) {
			return null;
		}
	}

}

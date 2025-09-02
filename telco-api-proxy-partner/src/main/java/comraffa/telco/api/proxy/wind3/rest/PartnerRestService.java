package comraffa.telco.api.proxy.wind3.rest;

import java.util.Base64;
import java.util.Map;

import javax.ejb.EJB;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

import com.accenture.opco.api.proxy.core.client.OpcoBaseClient;
import com.accenture.opco.api.proxy.core.dal.OpcoCoreDalService;
import com.accenture.opco.api.proxy.dao.OpcoApiConfiguration;
import com.accenture.sdp.core.client.ClientResponse;
import com.accenture.sdp.core.client.exception.SdpClientException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.raffa.telco.api.proxy.wind3.utils.Utils;
import com.raffa.telco.api.proxy.wind3.utils.PartnerConstants;
import com.raffa.telco.api.proxy.wind3.utils.PartnerConstants.PROPERTIES;

@Path("{apiId}")
public class PartnerRestService {
    private static final Logger logger = LogManager.getLogger(PartnerRestService.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private final OpcoBaseClient client = new OpcoBaseClient();
    private static final Integer opcoId = Utils.getPropertyAsInteger(PROPERTIES.OPCO_ID);
    
    @EJB
    private OpcoCoreDalService dalService;
    
    @POST @GET @PATCH @PUT @DELETE
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response proxyApiCall(@PathParam("apiId") String apiId, String opcoRequestPayload, @HeaderParam("x-sdp-exchange-id") String exchangeId) {
        try {
            ThreadContext.put(PartnerConstants.COMMON_HEADERS.EXCHANGE_ID, exchangeId);
            logger.info("Entered Wind3RestService");
            logger.info("Received request for opcoId: {}, apiId: {}", opcoId, apiId);
            
            OpcoApiConfiguration config = dalService.findApiConfigByOpcoIdAndApiId(opcoId, apiId);
            if (config == null || !config.getIsActive()) {
                logger.error("No active configuration found for opcoId: {}, apiId: {}", opcoId, apiId);
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Configuration not found or inactive")
                        .build();
            }
            
            logger.info("DB OPCO API PROXY CONF: {}", config);
            
            Map<String, String> headers = config.getHeaders() != null ?
                    mapper.readValue(config.getHeaders(), new TypeReference<Map<String, String>>() {}) :
                    null;
            
            //HTTP CALL
            ClientResponse clientResponse = client.executeCall(config, opcoRequestPayload, headers);
            
            //I LOG DETAILS DALLA CHIAMATA HTTP
            OpcoBaseClient.CallLogDetails logDetails = OpcoBaseClient.getCallLogDetails();
            String logString = null;
            
            if (logDetails != null) {
                logString = logDetails.buildLogString();
                try {
                    return Response.status(clientResponse.getStatusLine().getStatusCode())
                            .entity(clientResponse.getBody())
                            .header(PartnerConstants.COMMON_HEADERS.OPCO_LOG_HEADER, logString)
                            .build();
                } finally {
                    OpcoBaseClient.clearCallLogDetails();
                    ThreadContext.clearAll();
                    
                }
            } else {
            	ThreadContext.clearAll();
                return Response.status(clientResponse.getStatusLine().getStatusCode())
                        .entity(clientResponse.getBody())
                        .build();
            }
                    
        } catch (SdpClientException e) {
            logger.error("Client error for opcoId: {}, apiId: {}", opcoId, apiId, e);
            
            // ANCHE GESTIONE DEGLI ERRORI IN CASO SERVISSE
            OpcoBaseClient.CallLogDetails logDetails = OpcoBaseClient.getCallLogDetails();
            if (logDetails != null) {
                try {
                    String logString = logDetails.buildLogString();
                    String encodedLogDetails = Base64.getEncoder().encodeToString(logString.getBytes("UTF-8"));
                    ThreadContext.clearAll();
                    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .entity("Client error: " + e.getMessage())
                            .header(PartnerConstants.COMMON_HEADERS.OPCO_LOG_HEADER, encodedLogDetails)
                            .build();
                } catch (Exception encEx) {
                	// IGNORO ERRORI DI ENCODING
                	logger.error(encEx);
                } finally {
                    OpcoBaseClient.clearCallLogDetails();
                }
            }
            ThreadContext.clearAll();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Client error: " + e.getMessage())
                    .build();
        } catch (Exception e) {
            logger.error("Error processing request for opcoId: {}, apiId: {}", opcoId, apiId, e);
            
            OpcoBaseClient.CallLogDetails logDetails = OpcoBaseClient.getCallLogDetails();
            if (logDetails != null) {
                try {
                    String logString = logDetails.buildLogString();
                    String encodedLogDetails = Base64.getEncoder().encodeToString(logString.getBytes("UTF-8"));
                    
                    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .entity("Error processing request: " + e.getMessage())
                            .header(PartnerConstants.COMMON_HEADERS.OPCO_LOG_HEADER, encodedLogDetails)
                            .build();
                } catch (Exception encEx) {
                    // IGNORO ERRORI DI ENCODING
                	logger.error(encEx);
                } finally {
                	ThreadContext.clearAll();
                    OpcoBaseClient.clearCallLogDetails();
                }
            }
            ThreadContext.clearAll();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error processing request: " + e.getMessage())
                    .build();
        }
    }
}
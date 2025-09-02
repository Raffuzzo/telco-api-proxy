# Telco API Proxy
This is a project that I've made all by myself for a specific internal new development.
It is a modular Java project that implements a **Telco API Proxy**, allowing API calls to be routed through a centralized service instead of hitting the original endpoints directly.

## Overview
This proxy essentially acts as an intermediary between the client and the original API endpoint.  
It intercepts API calls, logs all relevant details to a dedicated log, and returns key information in the response headers.
This setup was designed to meet a specific business requirement from the partner:  
instead of calling the partner API directly, all requests go through a central element (the proxy), allowing for controlled logging, masking, and processing of requests.

The proxy can be used for any API simply by calling the exposed URL, which listens on the server using JAX-RS in a Spring Env, deployed on a JBOSS Wildfly Server:
Example: http://192.167.2.xxx:xxxx/telco-api-proxy-partner/v1/api/opcos/{partner_id}/{api_id}


## PROS

- **Centralized logging:** All API calls are logged in a structured way, simplifying monitoring and auditing (Splunk purpose and KPI monitoring).  
- **Business logic enforcement:** Requests pass through a controlled flow, allowing for partner-specific business rules.  
- **Decoupling:** The system isolates the direct API calls from the client, improving maintainability and security.  
- **Reusability:** The same proxy design can be applied to multiple partners or APIs without rewriting code.
- **Modular design:** Separate modules for core logic, database handling, partner integrations, and HTTP communications.
- **Clean architecture:** Clear separation of responsibilities, making the system easy to understand and extend.
- **Configuration-driven design:** The proxy can be configured via external settings to connect with different partner APIs.
- **Best practices in Java development:** Consistent coding style, error handling, and maintainable structure.

Basically, you just call the proxy the way you want,with just the functional confs and urls, he does all the job, and retrieve your expected result masking all confs and settings.





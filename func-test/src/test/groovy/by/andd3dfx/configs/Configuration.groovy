package by.andd3dfx.configs

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

class Configuration {
    private static final String host = "localhost"
    private static final String serviceUrl = "http://$host:8099"

    public static final RestClient restClient = new RestClient(serviceUrl)

    static class RestClient {
        private final String baseUrl
        private final HttpClient httpClient = HttpClient.newHttpClient()
        private final JsonSlurper jsonSlurper = new JsonSlurper()

        RestClient(String baseUrl) {
            this.baseUrl = baseUrl
        }

        Map get(Map args) { send("GET", args) }

        Map post(Map args) { send("POST", args) }

        Map patch(Map args) { send("PATCH", args) }

        Map delete(Map args) { send("DELETE", args) }

        private Map send(String method, Map args) {
            URI uri = buildUri(args)
            String requestBody = args.body != null ? JsonOutput.toJson(args.body) : null
            HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                .header("Accept", "application/json")
            if (requestBody != null) {
                builder.header("Content-Type", args.requestContentType ?: "application/json")
            }
            HttpRequest.BodyPublisher bodyPublisher = requestBody != null
                ? HttpRequest.BodyPublishers.ofString(requestBody)
                : HttpRequest.BodyPublishers.noBody()
            builder.method(method, bodyPublisher)

            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString())
            String responseBody = response.body()
            def responseData = responseBody?.trim() ? jsonSlurper.parseText(responseBody) : null
            return [status: response.statusCode(), responseData: responseData]
        }

        private URI buildUri(Map args) {
            String url = baseUrl + args.path
            if (args.query) {
                String queryString = args.query.collect { key, value ->
                    "${encode(key.toString())}=${encode(value.toString())}"
                }.join("&")
                url += "?" + queryString
            }
            return URI.create(url)
        }

        private static String encode(String value) {
            return URLEncoder.encode(value, "UTF-8")
        }
    }
}

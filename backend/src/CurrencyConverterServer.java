
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.HashMap;
import java.io.IOException;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class CurrencyConverterServer {

    private static Map<String, Double> ratesMap = new HashMap<>();

    public static void main(String[] args) throws IOException {
        System.out.println("Starting server...");

        try {
            ratesMap = fetchLiveRates();
            System.out.println("Rates fetched. Number of currencies: " + ratesMap.size());
        } catch (Exception e) {
            System.out.println("Failed to fetch rates at startup:");
            e.printStackTrace();
            // Optionally add fallback static rates here if needed
            ratesMap.put("USD", 1.0);
            ratesMap.put("INR", 82.5);
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/convert", new ConvertHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("Server started on port 8080");
    }

    static class ConvertHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            System.out.println("Received a request: " + exchange.getRequestURI());

            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = queryToMap(query);

            String from = params.get("from");
            String to = params.get("to");
            String amountStr = params.get("amount");

            if (from == null || to == null || amountStr == null) {
                sendResponse(exchange, "{\"message\":\"Missing parameters\"}", 400);
                return;
            }

            double amount = 0.0;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                sendResponse(exchange, "{\"message\":\"Invalid amount\"}", 400);
                return;
            }

            if (!ratesMap.containsKey(from) || !ratesMap.containsKey(to)) {
                sendResponse(exchange, "{\"message\":\"Unknown currency code\"}", 400);
                return;
            }

            double convertedAmount = amount / ratesMap.get(from) * ratesMap.get(to);

            String response = String.format("{\"convertedAmount\": %.2f}", convertedAmount);
            sendResponse(exchange, response, 200);
        }
    }

    private static Map<String, Double> fetchLiveRates() throws IOException, InterruptedException {
        String apiKey = "0db573d6351846fb66883049cccb5ba0";
        String url = "https://v6.exchangerate-api.com/v6/" + apiKey + "/latest/USD";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to fetch rates, HTTP code: " + response.statusCode());
        }

        Gson gson = new Gson();

        Type type = new TypeToken<Map<String, Object>>() {
        }.getType();
        Map<String, Object> responseMap = gson.fromJson(response.body(), type);

        Object ratesObject = responseMap.get("conversion_rates");
        if (ratesObject == null) {
            throw new IOException("No conversion_rates found in response");
        }

        String ratesJson = gson.toJson(ratesObject);
        Type rateType = new TypeToken<Map<String, Double>>() {
        }.getType();
        Map<String, Double> rates = gson.fromJson(ratesJson, rateType);

        return rates;
    }

    private static void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*"); // CORS header
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private static Map<String, String> queryToMap(String query) {
        Map<String, String> result = new HashMap<>();
        if (query != null) {
            for (String param : query.split("&")) {
                String[] entry = param.split("=");
                if (entry.length > 1) {
                    result.put(entry[0], entry[1]);
                } else {
                    result.put(entry[0], "");
                }
            }
        }
        return result;
    }
}

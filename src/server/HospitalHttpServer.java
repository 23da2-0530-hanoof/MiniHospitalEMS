package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import model.Patient;
import model.TreatmentRecord;
import service.HospitalManager;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class HospitalHttpServer {
    private int port;
    private HospitalManager manager;
    private File webDir;

    public HospitalHttpServer(int port, HospitalManager manager, File webDir) {
        this.port = port;
        this.manager = manager;
        this.webDir = webDir;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/stats", new StatsHandler());
        server.createContext("/api/patients", new PatientsHandler());
        server.createContext("/api/patients/search", new PatientSearchHandler());
        server.createContext("/api/queue", new QueueHandler());
        server.createContext("/api/stack", new StackHandler());
        server.createContext("/api/visits", new VisitsHandler());
        server.createContext("/api/logs", new LogsHandler());

        // Static file handler for web UI assets
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Hospital Emergency Management System Server started at http://localhost:" + port);
    }

    private class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String json = String.format(
                    "{\"totalPatients\":%d,\"queueLength\":%d,\"stackDepth\":%d}",
                    manager.getPatientBST().getSize(),
                    manager.getEmergencyQueue().getSize(),
                    manager.getTreatmentStack().getSize()
                );
                sendJsonResponse(exchange, 200, json);
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    private class PatientsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equals(method)) {
                String treeJson = manager.getPatientBST().treeToJSON();
                String inOrderJson = manager.getPatientBST().inOrderToJSON();
                String json = String.format("{\"tree\":%s,\"inOrder\":%s}", treeJson, inOrderJson);
                sendJsonResponse(exchange, 200, json);
            } else if ("POST".equals(method)) {
                Map<String, String> body = parseRequestBody(exchange);
                try {
                    int id = Integer.parseInt(body.get("patientId"));
                    String name = body.get("patientName");
                    int age = Integer.parseInt(body.get("age"));
                    String contact = body.get("contactNumber");
                    String condition = body.get("medicalCondition");
                    String triage = body.get("triageLevel");

                    Patient p = new Patient(id, name, age, contact, condition, triage);
                    boolean success = manager.insertPatient(p);
                    if (success) {
                        sendJsonResponse(exchange, 201, "{\"message\":\"Patient inserted into BST successfully\",\"patient\":" + p.toJSON() + "}");
                    } else {
                        sendJsonResponse(exchange, 400, "{\"error\":\"Patient ID already exists in BST\"}");
                    }
                } catch (Exception e) {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Invalid patient payload: " + e.getMessage() + "\"}");
                }
            } else if ("DELETE".equals(method)) {
                Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
                if (params.containsKey("id")) {
                    try {
                        int id = Integer.parseInt(params.get("id"));
                        boolean deleted = manager.deletePatient(id);
                        if (deleted) {
                            sendJsonResponse(exchange, 200, "{\"message\":\"Patient deleted from BST successfully\"}");
                        } else {
                            sendJsonResponse(exchange, 440, "{\"error\":\"Patient ID not found in BST\"}");
                        }
                    } catch (Exception e) {
                        sendJsonResponse(exchange, 400, "{\"error\":\"Invalid ID format\"}");
                    }
                } else {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Missing patient ID parameter\"}");
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    private class PatientSearchHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
                if (params.containsKey("id")) {
                    try {
                        int id = Integer.parseInt(params.get("id"));
                        Patient p = manager.searchPatient(id);
                        if (p != null) {
                            sendJsonResponse(exchange, 200, "{\"found\":true,\"patient\":" + p.toJSON() + "}");
                        } else {
                            sendJsonResponse(exchange, 404, "{\"found\":false,\"message\":\"Patient ID #" + id + " not found in BST\"}");
                        }
                    } catch (Exception e) {
                        sendJsonResponse(exchange, 400, "{\"error\":\"Invalid ID format\"}");
                    }
                } else {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Missing patient ID\"}");
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    private class QueueHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equals(method)) {
                sendJsonResponse(exchange, 200, manager.getEmergencyQueue().toJSON());
            } else if ("POST".equals(method)) {
                Map<String, String> body = parseRequestBody(exchange);
                String action = body.get("action");
                if ("enqueue".equalsIgnoreCase(action)) {
                    try {
                        int id = Integer.parseInt(body.get("patientId"));
                        boolean success = manager.enqueueEmergency(id);
                        if (success) {
                            sendJsonResponse(exchange, 200, "{\"message\":\"Patient enqueued into ER Queue successfully\"}");
                        } else {
                            sendJsonResponse(exchange, 404, "{\"error\":\"Patient ID not found in BST. Register patient first.\"}");
                        }
                    } catch (Exception e) {
                        sendJsonResponse(exchange, 400, "{\"error\":\"Invalid request data\"}");
                    }
                } else if ("dequeue".equalsIgnoreCase(action)) {
                    String doctor = body.getOrDefault("doctorName", "Dr. On-Call");
                    String details = body.getOrDefault("treatmentDetails", "Emergency Medical Treatment");
                    TreatmentRecord record = manager.dequeueAndTreat(doctor, details);
                    if (record != null) {
                        sendJsonResponse(exchange, 200, "{\"message\":\"Patient dequeued and treated\",\"treatment\":" + record.toJSON() + "}");
                    } else {
                        sendJsonResponse(exchange, 400, "{\"error\":\"Emergency Queue is currently EMPTY!\"}");
                    }
                } else {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Invalid action\"}");
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    private class StackHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equals(method)) {
                sendJsonResponse(exchange, 200, manager.getTreatmentStack().toJSON());
            } else if ("POST".equals(method)) {
                Map<String, String> body = parseRequestBody(exchange);
                String action = body.get("action");
                if ("pop".equalsIgnoreCase(action)) {
                    TreatmentRecord popped = manager.popTreatmentStack();
                    if (popped != null) {
                        sendJsonResponse(exchange, 200, "{\"message\":\"Popped treatment record from Stack\",\"treatment\":" + popped.toJSON() + "}");
                    } else {
                        sendJsonResponse(exchange, 400, "{\"error\":\"Treatment Stack is currently EMPTY!\"}");
                    }
                } else {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Invalid stack action\"}");
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    private class VisitsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("POST".equals(method)) {
                Map<String, String> body = parseRequestBody(exchange);
                try {
                    int patientId = Integer.parseInt(body.get("patientId"));
                    String date = body.get("visitDate");
                    String doctor = body.get("doctorName");
                    String diagnosis = body.get("diagnosis");
                    String treatment = body.get("treatment");

                    boolean success = manager.addPatientVisit(patientId, date, doctor, diagnosis, treatment);
                    if (success) {
                        sendJsonResponse(exchange, 200, "{\"message\":\"Visit record added to patient's Singly Linked List\"}");
                    } else {
                        sendJsonResponse(exchange, 404, "{\"error\":\"Patient ID not found in BST\"}");
                    }
                } catch (Exception e) {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Invalid visit parameters\"}");
                }
            } else if ("DELETE".equals(method)) {
                Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
                if (params.containsKey("patientId") && params.containsKey("visitId")) {
                    try {
                        int patientId = Integer.parseInt(params.get("patientId"));
                        String visitId = params.get("visitId");
                        boolean removed = manager.removePatientVisit(patientId, visitId);
                        if (removed) {
                            sendJsonResponse(exchange, 200, "{\"message\":\"Visit record removed from Singly Linked List\"}");
                        } else {
                            sendJsonResponse(exchange, 404, "{\"error\":\"Visit ID not found in patient history\"}");
                        }
                    } catch (Exception e) {
                        sendJsonResponse(exchange, 400, "{\"error\":\"Invalid input\"}");
                    }
                } else {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Missing patientId or visitId\"}");
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    private class LogsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                StringBuilder sb = new StringBuilder("[");
                var logs = manager.getExecutionLogs();
                for (int i = 0; i < logs.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append("\"").append(logs.get(i).replace("\"", "\\\"")).append("\"");
                }
                sb.append("]");
                sendJsonResponse(exchange, 200, sb.toString());
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    private class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            File requestedFile = new File(webDir, path);
            if (!requestedFile.exists() || requestedFile.isDirectory()) {
                requestedFile = new File(webDir, "index.html");
            }

            String contentType = getContentType(requestedFile.getName());
            byte[] bytes = Files.readAllBytes(requestedFile.toPath());

            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    private String getContentType(String fileName) {
        if (fileName.endsWith(".html")) return "text/html; charset=utf-8";
        if (fileName.endsWith(".css")) return "text/css; charset=utf-8";
        if (fileName.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (fileName.endsWith(".json")) return "application/json; charset=utf-8";
        if (fileName.endsWith(".png")) return "image/png";
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) return "image/jpeg";
        if (fileName.endsWith(".svg")) return "image/svg+xml";
        return "text/plain";
    }

    private void sendJsonResponse(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(status, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        for (String param : query.split("&")) {
            String[] pair = param.split("=");
            if (pair.length > 1) {
                map.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8), URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
            } else if (pair.length == 1) {
                map.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8), "");
            }
        }
        return map;
    }

    private Map<String, String> parseRequestBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder body = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            body.append(line);
        }
        String content = body.toString();
        Map<String, String> map = new HashMap<>();
        if (content.startsWith("{") && content.endsWith("}")) {
            // Simple JSON key-value parser for basic strings and numbers
            content = content.substring(1, content.length() - 1);
            String[] pairs = content.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            for (String pair : pairs) {
                String[] kv = pair.split(":", 2);
                if (kv.length == 2) {
                    String k = kv[0].trim().replaceAll("^\"|\"$", "");
                    String v = kv[1].trim().replaceAll("^\"|\"$", "");
                    map.put(k, v);
                }
            }
        } else {
            map = parseQueryParams(content);
        }
        return map;
    }
}

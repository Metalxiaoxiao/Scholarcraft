package com.scholarcraft.http;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;

import java.util.*;
import java.io.*;

public class HttpService {
    private final HttpClient client;

    public HttpService() {

        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    // post实现接口
    public HttpResponse<String> post(String uri, String body, Map<String,String> headers) throws IOException, InterruptedException{

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                                        .uri(URI.create(uri))
                                        .timeout(Duration.ofSeconds(120));

        

        for (Map.Entry<String, String> entry : headers.entrySet()) {
            builder.header(entry.getKey(), entry.getValue());
        }

        HttpRequest request =  builder.POST(HttpRequest.BodyPublishers.ofString(body))
                                        .build();


        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

}

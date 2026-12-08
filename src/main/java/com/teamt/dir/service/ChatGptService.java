package com.teamt.dir.service;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

@Service
public class ChatGptService {
    private final String apiKey;

    public ChatGptService(@Value("${chat-key}") String apiKey) {
        this.apiKey = apiKey;
    }

    public String send(String prompt){
        OpenAIClient client = OpenAIOkHttpClient.builder().apiKey(apiKey).build();

        ResponseCreateParams params = ResponseCreateParams.builder()
                .input(prompt)
                .model("gpt-5.2")
                .build();

        Response response = client.responses().create(params);

        return response.output().getFirst().message().get().content().getFirst().asOutputText().text();
    }
}

package com.example.homeoasis;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Url;

public interface GeminiApiService {
    @POST
    Call<GeminiResponse> generateContent(@Url String url, @Body GeminiRequest request);

    class GeminiRequest {
        public List<Content> contents;
        public GeminiRequest(List<Content> contents) { this.contents = contents; }
    }

    class Content {
        public List<Part> parts;
        public Content(List<Part> parts) { this.parts = parts; }
    }

    class Part {
        public String text;
        public InlineData inlineData;

        public Part(String text) { this.text = text; }
        public Part(InlineData inlineData) { this.inlineData = inlineData; }
    }

    class InlineData {
        public String mimeType;
        public String data;
        public InlineData(String mimeType, String data) {
            this.mimeType = mimeType;
            this.data = data;
        }
    }

    // هنا تكمن معالجة الـ 404 وفك استجابة السيرفر بشكل صحيح
    class GeminiResponse {
        public List<Candidate> candidates;

        public static class Candidate {
            public ResponseContent content;
        }

        public static class ResponseContent {
            public List<ResponsePart> parts;
        }

        public static class ResponsePart {
            public String text;
        }
    }
}
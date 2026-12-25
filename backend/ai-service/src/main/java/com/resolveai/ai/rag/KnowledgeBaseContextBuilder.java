package com.resolveai.ai.rag;

import java.util.List;
import java.util.Objects;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

@Component
public class KnowledgeBaseContextBuilder {

    public String buildContext(List<Document> documents) {

        if (documents == null || documents.isEmpty()) {
            return "";
        }

        StringBuilder contextBuilder = new StringBuilder();
        int sourceNumber = 1;

        for (Document document : documents) {

            String content = document.getText();

            if (content == null || content.isBlank()) {
                continue;
            }

            String source = Objects.toString(
                    document.getMetadata().get("source"),
                    "Unknown source"
            );

            if (source.isBlank()) {
                source = "Unknown source";
            }

            contextBuilder.append("[Source ")
                    .append(sourceNumber)
                    .append(": ")
                    .append(source)
                    .append("]\n")
                    .append(content)
                    .append("\n\n");

            sourceNumber++;
        }

        return contextBuilder.toString().trim();
    }
}
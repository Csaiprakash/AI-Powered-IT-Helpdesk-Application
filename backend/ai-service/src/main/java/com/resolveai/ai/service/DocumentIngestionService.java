package com.resolveai.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;

import org.springframework.core.io.FileSystemResource;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.stream.Stream;

@Service
public class DocumentIngestionService {

    private final String knowledgeBasePath;

    public DocumentIngestionService(
            @Value("${resolveai.knowledge-base.path}")
            String knowledgeBasePath) {

        this.knowledgeBasePath = knowledgeBasePath;
    }

    private List<Document> readDocument(Path filePath) {

        String fileName = filePath.getFileName()
                .toString().toLowerCase(Locale.ROOT);

        FileSystemResource resource =
                new FileSystemResource(filePath);

        DocumentReader reader;

        if (fileName.endsWith(".txt")) {

            reader = new TextReader(resource);

        } else if (fileName.endsWith(".pdf")) {

            reader = new PagePdfDocumentReader(resource);

        } else {

            return List.of();
        }

        return reader.get();
    }

    private String determineCategory(String fileName) {

        String name = fileName.toLowerCase(Locale.ROOT);

        if (name.contains("vpn") || name.contains("network")) {
            return "NETWORK";
        }

        if (name.contains("password")) {
            return "ACCESS";
        }

        if (name.contains("outlook")) {
            return "SOFTWARE";
        }

        if (name.contains("laptop")) {
            return "HARDWARE";
        }

        return "OTHER";
    }

    private void enrichMetadata(
            List<Document> documents, Path filePath) {

        String fileName = filePath.getFileName().toString();

        int extensionIndex = fileName.lastIndexOf('.');

        String title = fileName.substring(0, extensionIndex)
                .replace("-", " ")
                .replace("_", " ");

        String fileType = fileName.substring(extensionIndex + 1)
                .toUpperCase(Locale.ROOT);

        String category = determineCategory(fileName);

        for (Document document : documents) {

            document.getMetadata().put("source", fileName);
            document.getMetadata().put("title", title);
            document.getMetadata().put("category", category);
            document.getMetadata().put("fileType", fileType);
        }
    }

    public List<Document> ingestDocuments() {

        Path directory = Path.of(knowledgeBasePath)
                .toAbsolutePath().normalize();

        if (!Files.isDirectory(directory)) {

            throw new IllegalStateException(
                    "Knowledge base directory not found: " + directory);
        }

        List<Document> allDocuments = new ArrayList<>();

        try (Stream<Path> paths = Files.list(directory)) {

            List<Path> files = paths
                    .filter(Files::isRegularFile)
                    .sorted()
                    .toList();

            for (Path filePath : files) {

                List<Document> documents;

                try {
                    documents = readDocument(filePath);

                    if (documents.isEmpty()) {
                        continue;
                    }

                    enrichMetadata(documents, filePath);

                    allDocuments.addAll(documents);

                } catch (RuntimeException e) {

                    throw new IllegalStateException(
                            "Failed to process document: " + filePath, e);
                }
            }

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Failed to read knowledge base directory", e);
        }

        return allDocuments;
    }
}
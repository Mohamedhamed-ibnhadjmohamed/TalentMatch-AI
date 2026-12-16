package com.talentmatch.ts.mcpragserver.rag;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Pipeline d'ingestion RAG : Lire -> Découper -> Vectoriser.
 * Exécuté au démarrage (quand l'ingestion est activée).
 */
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "rag.ingestion.enabled", havingValue = "true", matchIfMissing = true)
public class RagIngestionService {

    private final VectorStore vectorStore;
    private final ResourcePatternResolver resourcePatternResolver;

    @Value("${rag.documents.location:classpath*:docs/*.*}")
    private String documentsLocation;

    @PostConstruct
    public void ingestDocuments() throws IOException {
        System.out.println("=== Debut de l'ingestion RAG ===");

        Resource[] resources = resourcePatternResolver.getResources(documentsLocation);
        List<Resource> files = new ArrayList<>();
        for (Resource resource : resources) {
            if (!resource.exists() || !resource.isReadable() || !resource.isFile()) {
                continue;
            }
            String filename = resource.getFilename();
            if (filename == null) {
                continue;
            }
            String lower = filename.toLowerCase(Locale.ROOT);
            if (lower.endsWith(".txt") || lower.endsWith(".pdf")) {
                files.add(resource);
            }
        }
        files.sort(Comparator.comparing(r -> String.valueOf(r.getFilename())));

        // 1. Lire les documents (TXT / PDF)
        List<Document> documents = new ArrayList<>();
        for (Resource resource : files) {
            String filename = resource.getFilename();
            String lower = filename == null ? "" : filename.toLowerCase(Locale.ROOT);

            List<Document> loaded;
            if (lower.endsWith(".pdf")) {
                loaded = new PagePdfDocumentReader(resource).read();
            } else {
                loaded = new TextReader(resource).read();
            }

            for (Document doc : loaded) {
                // Métadonnées utiles pour la restitution des sources
                doc.getMetadata().put("source", filename);
                if (lower.endsWith(".pdf") && !doc.getMetadata().containsKey("page")) {
                    Object pageNumber = doc.getMetadata().get("page_number");
                    if (pageNumber != null) {
                        doc.getMetadata().put("page", pageNumber);
                    }
                }
            }

            documents.addAll(loaded);
            System.out.println("Document ingere : " + filename + " (" + loaded.size() + " segment(s))");
        }

        // 2. Découper en chunks
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(200)
                .build();
        List<Document> chunks = splitter.apply(documents);

        // 3. Vectoriser et stocker
        System.out.println("Documents lus : " + documents.size());
        System.out.println("Chunks generes : " + chunks.size());
        if (!chunks.isEmpty()) {
            vectorStore.add(chunks);
        }
        System.out.println("=== Ingestion RAG terminee ===");
    }
}

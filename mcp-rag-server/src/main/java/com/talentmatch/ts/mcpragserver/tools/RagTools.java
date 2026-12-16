package com.talentmatch.ts.mcpragserver.tools;

import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RagTools {

    private final VectorStore vectorStore;

    /** Nombre de chunks retournes par la recherche vectorielle. */
    private final int topK;

    /** Score minimal de similarite pour retenir un chunk. */
    private final double similarityThreshold;

    public RagTools(VectorStore vectorStore,
                    @Value("${rag.top-k:10}") int topK,
                    @Value("${rag.similarity-threshold:0.5}") double similarityThreshold) {
        this.vectorStore = vectorStore;
        this.topK = topK;
        this.similarityThreshold = similarityThreshold;
    }

    @McpTool(name = "searchKnowledgeBase", description = """
            Recherche semantique dans la base documentaire recrutement TalentMatch
            (politique de recrutement, guide d'entretien, grille d'evaluation, CGV prestation).
            Retourne les passages pertinents avec leurs sources (nom de document / page).
            A utiliser pour repondre aux questions sur les procedures RH, l'evaluation des candidats
            et les conditions commerciales. Ne contient pas de donnees candidats/offres en base.
            """)
    public String searchKnowledgeBase(@McpToolParam(description = "Question utilisateur en langage naturel") String query) {

        if (query == null || query.isBlank()) {
            return "Question vide. Merci de fournir une question.";
        }

        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .similarityThreshold(similarityThreshold)
                        .topK(topK)
                        .build()
        );

        if (docs == null || docs.isEmpty()) {
            return "Aucun passage pertinent trouve dans la base documentaire recrutement.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Passages pertinents (sources incluses) :\n\n");

        for (int i = 0; i < docs.size(); i++) {
            Document doc = docs.get(i);
            String source = sourceLabel(doc);
            String text = doc.getText() == null ? "" : doc.getText().trim();
            sb.append("[Source ").append(i + 1).append("] ").append(source).append("\n");
            sb.append(text).append("\n\n");
        }

        Set<String> uniqueSources = docs.stream()
                .map(this::sourceLabel)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        sb.append("Sources: ").append(String.join(" | ", uniqueSources));
        return sb.toString().trim();
    }

    private String sourceLabel(Document doc) {
        Object sourceObj = doc.getMetadata().get("source");
        if (sourceObj == null) {
            sourceObj = doc.getMetadata().get("file_name");
        }
        if (sourceObj == null) {
            sourceObj = doc.getMetadata().get("filename");
        }
        String source = sourceObj == null ? "document inconnu" : String.valueOf(sourceObj);

        Object pageObj = doc.getMetadata().get("page");
        if (pageObj == null) {
            pageObj = doc.getMetadata().get("page_number");
        }
        if (pageObj == null) {
            pageObj = doc.getMetadata().get("pageNumber");
        }

        if (pageObj instanceof Number number) {
            int page = number.intValue();
            // Certains lecteurs commencent a 0, d'autres a 1 : on normalise l'affichage humain.
            int displayPage = page <= 0 ? page + 1 : page;
            return String.format(Locale.ROOT, "%s (page %d)", source, displayPage);
        }
        if (pageObj != null) {
            String raw = String.valueOf(pageObj).trim();
            if (!raw.isEmpty()) {
                return source + " (page " + raw + ")";
            }
        }
        return source;
    }
}

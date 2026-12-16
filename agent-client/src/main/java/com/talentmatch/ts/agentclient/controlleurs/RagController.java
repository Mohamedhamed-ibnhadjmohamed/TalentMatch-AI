package com.talentmatch.ts.agentclient.controlleurs;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Locale;

/**
 * Assistant RAG documentaire.
 *
 * Le RAG a ete deplace dans le serveur MCP dedie {@code mcp-rag-server} (port 9091).
 * Ce controleur ne fait donc plus d'ingestion locale : il expose uniquement l'outil
 * MCP {@code searchKnowledgeBase} au modele de chat.
 */
@RestController
public class RagController {

    /** Nom de l'outil MCP expose par le serveur mcp-rag-server. */
    private static final String KNOWLEDGE_TOOL_NAME = "searchKnowledgeBase";

    private final ChatClient chatClient;

    public RagController(ChatClient.Builder chatClientBuilder,
                         SyncMcpToolCallbackProvider mcpToolCallbackProvider) {

        ToolCallback[] knowledgeCallbacks = Arrays.stream(mcpToolCallbackProvider.getToolCallbacks())
                .filter(callback -> KNOWLEDGE_TOOL_NAME.equals(callback.getToolDefinition().name()))
                .toArray(ToolCallback[]::new);

        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Tu es l'assistant du service client de la boutique TalentMatch.

                        Regles :
                        1. Reponds uniquement a la question posee par l'utilisateur.
                        2. Utilise UNIQUEMENT les informations retournees par l'outil searchKnowledgeBase.
                        3. Distingue clairement les delais (heures/jours) des frais (DT).
                        4. Si l'information n'est pas dans les documents, reponds exactement :
                           "Je ne dispose pas de cette information dans nos documents."
                        5. Cite l'article ou la section utilisee quand c'est possible. Sois concis.
                        """)
                .defaultTools((Object[]) knowledgeCallbacks)
                .defaultAdvisors(new SimpleLoggerAdvisor(1))
                .build();
    }

    @GetMapping({"/naive-rag", "/rag-naif"})
    public String ragNaif(@RequestParam String question) {

        // Les salutations ne necessitent pas de recherche vectorielle.
        String normalized = question.trim().toLowerCase(Locale.ROOT);
        if (normalized.matches("^(bonjour|bonsoir|salut|hello|hi|coucou|hey)\\b.*")) {
            return "Bonjour ! Comment puis-je vous aider ? Je peux repondre a vos questions "
                    + "sur la garantie, la livraison, les retours et les conditions generales de vente.";
        }

        return chatClient
                .prompt()
                .user(question)
                .call()
                .content();
    }
}
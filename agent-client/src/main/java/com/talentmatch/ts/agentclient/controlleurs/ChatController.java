package com.talentmatch.ts.agentclient.controlleurs;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder chatClient,
                          ChatMemory chatMemory,
                          SyncMcpToolCallbackProvider mcpToolCallbackProvider) {

        this.chatClient = chatClient
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(mcpToolCallbackProvider.getToolCallbacks())
                .defaultSystem("""
                        Tu es l'assistant TalentMatch (recrutement). Tu aides sur les candidats, offres,
                        candidatures, matching et sur les documents internes (politique RH, guide d'entretien,
                        grille d'evaluation, CGV prestation).

                        Regles IMPORTANTES :
                        - Salutation / politesse (bonjour, merci, etc.) : reponds directement, SANS appeler d'outil.
                        - Question sur les donnees metier (candidats, offres, competences, candidatures, matching, scores) :
                          utilise les outils MCP metier (serveur data MySQL). Ne reponds jamais avec des donnees inventees.
                        - Question sur les documents / procedures / regles / CGV / evaluation / entretien :
                          utilise UNIQUEMENT l'outil searchKnowledgeBase (RAG documentaire) et appuie-toi sur les sources retournees.
                        - Question mixte (metier + documentaire) : appelle les deux types d'outils, puis combine la reponse
                          en distinguant clairement "Donnees metier" et "Documents (sources)".
                        - Si aucun outil pertinent ne donne l'information, ou si la question est hors sujet recrutement/TalentMatch :
                          refuse poliment et explique ce que tu peux faire.
                        - N'invente jamais de faits, de chiffres, de candidats, d'offres, de regles ou de sources.
                        - Reponses claires, concises, en francais.
                        """)
                .build();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String request,
                       @RequestParam(required = false, defaultValue = "default") String conversationId) {
        String id = (conversationId == null || conversationId.isBlank()) ? "default" : conversationId.trim();
        return chatClient.prompt()
                .user(request)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, id))
                .call()
                .content();
    }
}

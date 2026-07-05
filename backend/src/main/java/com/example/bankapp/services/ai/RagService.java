package com.example.bankapp.services.ai;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Chahrazad Khatiri
 * Chatbot bancaire basé sur RAG (Retrieval Augmented Generation) : indexe le
 * document des conditions bancaires dans un VectorStore en mémoire et répond
 * aux questions en se limitant strictement au contexte retrouvé.
 */
@Service
@Slf4j
public class RagService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Value("classpath:documents/conditions-bancaires.txt")
    private Resource documentResource;

    public RagService(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.chatClient = chatClientBuilder.build();
        this.vectorStore = vectorStore;
    }

    private volatile boolean indexed = false;

    @PostConstruct
    public void init() {
        // Ne bloque jamais le démarrage de l'application bancaire : si la clé OpenAI
        // est absente/invalide ou l'API injoignable, le chatbot est simplement
        // indisponible (voir askQuestion) au lieu de faire planter tout le contexte Spring.
        try {
            log.info("Indexation du document de conditions bancaires...");

            TextReader textReader = new TextReader(documentResource);
            List<Document> documents = textReader.get();

            TokenTextSplitter textSplitter = new TokenTextSplitter();
            List<Document> splitDocuments = textSplitter.apply(documents);

            vectorStore.add(splitDocuments);
            indexed = true;

            log.info("{} chunks indexés dans le VectorStore", splitDocuments.size());
        } catch (Exception e) {
            log.warn("Indexation RAG impossible (clé OpenAI absente/invalide ou API injoignable) : "
                    + "le chatbot sera indisponible tant que ce n'est pas corrigé. Cause : {}", e.getMessage());
        }
    }

    public String askQuestion(String question) {
        if (!indexed) {
            return "Le chatbot est momentanément indisponible (vérifiez la configuration de la clé OpenAI dans application-secrets.properties).";
        }

        log.info("Question reçue : {}", question);

        List<Document> relevantDocs = vectorStore.similaritySearch(
                SearchRequest.builder().query(question).topK(3).build()
        );

        if (relevantDocs == null || relevantDocs.isEmpty()) {
            return "Désolé, je n'ai pas trouvé d'informations pertinentes dans nos conditions bancaires.";
        }

        String context = relevantDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        log.info("Contexte RAG trouvé ({} documents)", relevantDocs.size());

        String promptText = """
                Tu es un assistant bancaire virtuel pour Bank App.

                Réponds à la question de l'utilisateur en utilisant UNIQUEMENT les informations du contexte ci-dessous.
                Si la réponse n'est pas dans le contexte, dis poliment que tu ne sais pas et suggère de contacter le service client.

                CONTEXTE :
                %s

                QUESTION : %s

                RÉPONSE (en français, claire et concise) :
                """.formatted(context, question);

        try {
            String response = chatClient.prompt()
                    .user(promptText)
                    .call()
                    .content();

            log.info("Réponse générée : {}", response);
            return response;
        } catch (Exception e) {
            log.error("Erreur lors de l'appel au modèle OpenAI", e);
            return "Désolé, le service AI est momentanément indisponible. Veuillez réessayer plus tard.";
        }
    }
}

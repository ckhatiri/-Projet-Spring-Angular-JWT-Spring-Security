package com.example.bankapp.config;

import com.example.bankapp.services.telegram.BankTelegramBot;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

/**
 * @author Chahrazad Khatiri
 * Enregistrement du bot désactivé par défaut (telegram.bot.enabled=false) tant qu'un
 * vrai token Telegram (obtenu via @BotFather) n'a pas été configuré.
 */
@Configuration
@ConditionalOnProperty(name = "telegram.bot.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class TelegramBotConfig {

    private final BankTelegramBot bankTelegramBot;

    @PostConstruct
    public void init() {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(bankTelegramBot);
            log.info("Bot Telegram enregistré avec succès !");
        } catch (TelegramApiException e) {
            log.error("Erreur lors de l'enregistrement du bot Telegram", e);
        }
    }
}

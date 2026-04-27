package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private static final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskRepository notificationTaskRepository;

    private static final Pattern PATTERN = Pattern.compile(
            "(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})\\s+(.+)",
            Pattern.UNICODE_CHARACTER_CLASS
    );

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            if (update.message() != null) {
                String messageText = update.message().text();
                Long chatId = update.message().chat().id();

                // ===== ОТЛАДКА: показываем точное сообщение =====
                logger.info("=== ОТЛАДКА ===");
                logger.info("Длина сообщения: {}", messageText.length());
                logger.info("Оригинальное сообщение: '{}'", messageText);
                // Показываем каждый символ
                StringBuilder sb = new StringBuilder();
                for (char c : messageText.toCharArray()) {
                    sb.append(c).append("(").append((int) c).append(") ");
                }
                logger.info("Символы: {}", sb.toString());
                logger.info("=== КОНЕЦ ОТЛАДКИ ===");
                // =============================

                logger.info("Получено сообщение: {} от chatId: {}", messageText, chatId);

                if ("/start".equals(messageText)) {
                    sendWelcomeMessage(chatId);
                    return;
                }

                Matcher matcher = PATTERN.matcher(messageText);
                if (matcher.matches()) {
                    String dateTimeStr = matcher.group(1);
                    String notificationText = matcher.group(2);

                    try {
                        LocalDateTime notificationDateTime = LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);

                        NotificationTask task = new NotificationTask();
                        task.setChatId(chatId);
                        task.setMessageText(notificationText);
                        task.setNotificationDateTime(notificationDateTime);

                        notificationTaskRepository.save(task);

                        sendMessage(chatId, "✅ Напоминание сохранено! Я напомню тебе " + dateTimeStr);

                    } catch (Exception e) {
                        logger.error("Ошибка при парсинге даты: {}", dateTimeStr, e);
                        sendMessage(chatId, "❌ Ошибка в формате даты. Используй: ДД.ММ.ГГГГ ЧЧ:ММ");
                    }
                } else {
                    sendMessage(chatId, "❌ Неверный формат.\n\n" +
                            "Отправь сообщение в формате:\n" +
                            "ДД.ММ.ГГГГ ЧЧ:ММ Текст напоминания\n\n" +
                            "Пример:\n" +
                            "01.01.2025 20:00 Сделать домашнюю работу");
                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private void sendWelcomeMessage(Long chatId) {
        String welcomeMessage = "🤖 Привет! Я бот-напоминатель!\n\n" +
                "Чтобы создать напоминание, отправь мне сообщение в формате:\n" +
                "ДД.ММ.ГГГГ ЧЧ:ММ Текст напоминания\n\n" +
                "Пример:\n" +
                "01.01.2025 20:00 Сделать домашнюю работу";
        sendMessage(chatId, welcomeMessage);
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = new SendMessage(chatId, text);
        telegramBot.execute(message);
        logger.info("Отправлено сообщение в чат {}: {}", chatId, text);
    }
}
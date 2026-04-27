package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationTaskRepository notificationTaskRepository;

    @Autowired
    private TelegramBot telegramBot;

    public void sendNotifications() {

        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

        List<NotificationTask> tasks = notificationTaskRepository.findByNotificationDateTime(now);

        logger.info("Найдено напоминаний для отправки: {}", tasks.size());

        for (NotificationTask task : tasks) {
            try {
                SendMessage message = new SendMessage(task.getChatId(),
                        "🔔 Напоминание!\n\n" + task.getMessageText());
                telegramBot.execute(message);
                logger.info("Отправлено напоминание в чат {}: {}", task.getChatId(), task.getMessageText());
            } catch (Exception e) {
                logger.error("Ошибка при отправке напоминания {}", task.getId(), e);
            }
        }
    }
}
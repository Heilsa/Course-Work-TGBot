package pro.sky.telegrambot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class SchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(SchedulerService.class);

    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0/1 * * * *")
    public void checkNotifications() {
        logger.info("Запуск проверки напоминаний...");
        notificationService.sendNotifications();
    }

}
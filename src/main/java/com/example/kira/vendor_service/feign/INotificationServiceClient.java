package com.example.kira.vendor_service.feign;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name ="kira.notificationservice", url = "http://localhost:8080")
public interface INotificationServiceClient {

    @PostMapping("/api/notifications/send")
    void sendNotification(@RequestBody Map<String, Object> notificationRequest);

}

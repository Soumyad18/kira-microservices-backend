// MongoDB initialization script for Kira Notification Service
db = db.getSiblingDB('kira_notifications');

// Create collections
db.createCollection('notifications');
db.createCollection('notification_templates');
db.createCollection('user_preferences');

// Create indexes for better performance
db.notifications.createIndex({ "userId": 1 });
db.notifications.createIndex({ "status": 1 });
db.notifications.createIndex({ "createdAt": 1 });
db.notifications.createIndex({ "eventType": 1 });

db.notification_templates.createIndex({ "eventType": 1 });
db.notification_templates.createIndex({ "channel": 1 });

db.user_preferences.createIndex({ "userId": 1 });

// Insert sample notification templates
db.notification_templates.insertMany([
  {
    eventType: "USER_REGISTRATION",
    channel: "EMAIL",
    subject: "Welcome to Kira!",
    template: "Welcome {{userName}}! Your account has been created successfully.",
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: "ORDER_CREATED",
    channel: "EMAIL",
    subject: "Order Confirmation",
    template: "Your order #{{orderId}} has been created successfully.",
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: "PAYMENT_SUCCESS",
    channel: "SMS",
    template: "Payment of ${{amount}} for order #{{orderId}} was successful.",
    isActive: true,
    createdAt: new Date()
  }
]);

print('MongoDB initialization completed successfully!');

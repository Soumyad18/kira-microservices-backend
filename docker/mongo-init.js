// MongoDB initialization script for Kira Notification Service
db = db.getSiblingDB('kira_notifications');

// Create collections
db.createCollection('notifications');
db.createCollection('notification_templates');
db.createCollection('customer_preferences');

// Create indexes for better performance
db.notifications.createIndex({ "customerId": 1 });
db.notifications.createIndex({ "status": 1 });
db.notifications.createIndex({ "createdAt": 1 });
db.notifications.createIndex({ "eventType": 1 });

db.notification_templates.createIndex({ "eventType": 1 });
db.notification_templates.createIndex({ "channel": 1 });

db.customer_preferences.createIndex({ "customerId": 1 });

// Insert sample notification templates
db.notification_templates.insertMany([
  {
    eventType: "CUSTOMER_REGISTRATION",
    channel: "EMAIL",
    subject: "Welcome to Kira!",
    template: "Welcome {{customerName}}! Your account has been created successfully.",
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

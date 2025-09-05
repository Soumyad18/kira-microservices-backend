// Add comprehensive notification templates for all event types
db = db.getSiblingDB('kira_notifications');

// Clear existing templates first
db.notification_templates.deleteMany({});

// Insert comprehensive templates for all event types
db.notification_templates.insertMany([
  // CUSTOMER EVENTS
  {
    eventType: 'CUSTOMER_REGISTRATION',
    channel: 'EMAIL',
    subject: 'Welcome to Kira Platform!',
    template: 'Hi {{customerName}}, Welcome to Kira! Your account has been successfully created. Start exploring our amazing features.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'CUSTOMER_REGISTRATION',
    channel: 'SMS',
    template: 'Welcome {{customerName}}! Your Kira account is ready. Login now to get started.',
    isActive: true,
    createdAt: new Date()
  },

  // ORDER EVENTS
  {
    eventType: 'ORDER_CREATED',
    channel: 'EMAIL',
    subject: 'Order Confirmation #{{orderId}}',
    template: 'Hi {{customerName}}, Your order #{{orderId}} for {{totalAmount}} has been confirmed. Expected delivery: {{deliveryDate}}.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_CREATED',
    channel: 'SMS',
    template: 'Order #{{orderId}} confirmed! Amount: {{totalAmount}}. Track your order in the app.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_CANCELED',
    channel: 'EMAIL',
    subject: 'Order Cancellation #{{orderId}}',
    template: 'Hi {{customerName}}, Your order #{{orderId}} has been cancelled. Refund will be processed within 3-5 business days.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_CANCELED',
    channel: 'SMS',
    template: 'Order #{{orderId}} cancelled. Refund of {{refundAmount}} will be processed soon.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_SHIPPED',
    channel: 'EMAIL',
    subject: 'Your Order is On the Way! #{{orderId}}',
    template: 'Great news {{customerName}}! Your order #{{orderId}} has been shipped. Tracking ID: {{trackingId}}. Expected delivery: {{deliveryDate}}.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_SHIPPED',
    channel: 'SMS',
    template: 'Order #{{orderId}} shipped! Track with ID: {{trackingId}}. Delivery expected: {{deliveryDate}}.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_DELIVERED',
    channel: 'EMAIL',
    subject: 'Order Delivered Successfully! #{{orderId}}',
    template: 'Hi {{customerName}}, Your order #{{orderId}} has been delivered successfully. Thank you for choosing Kira!',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_DELIVERED',
    channel: 'SMS',
    template: 'Order #{{orderId}} delivered! Please rate your experience in the app. Thank you!',
    isActive: true,
    createdAt: new Date()
  },

  // PAYMENT EVENTS
  {
    eventType: 'PAYMENT_SUCCEEDED',
    channel: 'EMAIL',
    subject: 'Payment Successful - {{transactionId}}',
    template: 'Hi {{customerName}}, Your payment of {{amount}} for order #{{orderId}} was successful. Transaction ID: {{transactionId}}.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'PAYMENT_SUCCEEDED',
    channel: 'SMS',
    template: 'Payment successful! {{amount}} paid for order #{{orderId}}. Transaction ID: {{transactionId}}.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'PAYMENT_FAILED',
    channel: 'EMAIL',
    subject: 'Payment Failed - Action Required',
    template: 'Hi {{customerName}}, Your payment of {{amount}} for order #{{orderId}} failed. Reason: {{failureReason}}. Please try again.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'PAYMENT_FAILED',
    channel: 'SMS',
    template: 'Payment failed for order #{{orderId}}. Amount: {{amount}}. Please retry payment in the app.',
    isActive: true,
    createdAt: new Date()
  },

  // PRODUCT EVENTS
  {
    eventType: 'PRODUCT_ADDED',
    channel: 'EMAIL',
    subject: 'New Product Alert: {{productName}}',
    template: 'Hi {{customerName}}, Check out our new product: {{productName}} at {{productPrice}}. Limited time offer!',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'PRODUCT_REMOVED',
    channel: 'EMAIL',
    subject: 'Product Discontinued: {{productName}}',
    template: 'Hi {{customerName}}, {{productName}} has been discontinued. Check out similar products in our catalog.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'PRODUCT_LOW_STOCK',
    channel: 'EMAIL',
    subject: 'Hurry! {{productName}} - Low Stock Alert',
    template: 'Hi {{customerName}}, Only {{stockCount}} left of {{productName}}! Order now before it runs out.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'PRODUCT_LOW_STOCK',
    channel: 'SMS',
    template: 'Low stock alert! Only {{stockCount}} {{productName}} left. Order now!',
    isActive: true,
    createdAt: new Date()
  },

  // SYSTEM EVENTS
  {
    eventType: 'SYSTEM_ALERT',
    channel: 'EMAIL',
    subject: 'System Alert: {{alertType}}',
    template: 'System Alert: {{alertMessage}}. Severity: {{severity}}. Time: {{timestamp}}.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'SYSTEM_ALERT',
    channel: 'SMS',
    template: 'System Alert: {{alertMessage}}. Check admin panel for details.',
    isActive: true,
    createdAt: new Date()
  }
]);

print('All notification templates created successfully!');
print('Total templates: ' + db.notification_templates.countDocuments());
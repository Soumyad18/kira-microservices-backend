// Update notification templates to align with 3-role system
db = db.getSiblingDB('kira_notifications');

// Clear existing templates
db.notification_templates.deleteMany({});

// Insert role-specific templates
db.notification_templates.insertMany([
  // CUSTOMER EVENTS
  {
    eventType: 'CUSTOMER_REGISTRATION',
    channel: 'EMAIL',
    subject: 'Welcome to Kira Marketplace!',
    template: 'Hi {{customerName}}, Welcome to Kira! Your customer account has been successfully created. Start shopping with amazing vendors.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'CUSTOMER_REGISTRATION',
    channel: 'SMS',
    template: 'Welcome {{customerName}}! Your Kira customer account is ready. Start shopping now!',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'CUSTOMER_LOGIN',
    channel: 'EMAIL',
    subject: 'Login Alert - Kira Account',
    template: 'Hi {{customerName}}, You have successfully logged into your Kira account at {{loginTime}}.',
    isActive: true,
    createdAt: new Date()
  },

  // VENDOR EVENTS
  {
    eventType: 'VENDOR_REGISTRATION',
    channel: 'EMAIL',
    subject: 'Vendor Application Received - Kira',
    template: 'Hi {{vendorName}}, Your vendor application has been received. We will review and get back to you within 2-3 business days.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'VENDOR_REGISTRATION',
    channel: 'SMS',
    template: 'Hi {{vendorName}}, Your Kira vendor application is under review. We will notify you soon!',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'VENDOR_APPROVED',
    channel: 'EMAIL',
    subject: 'Congratulations! Vendor Account Approved',
    template: 'Hi {{vendorName}}, Great news! Your vendor account has been approved. You can now start selling on Kira marketplace.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'VENDOR_APPROVED',
    channel: 'SMS',
    template: 'Congratulations {{vendorName}}! Your Kira vendor account is approved. Start selling now!',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'VENDOR_REJECTED',
    channel: 'EMAIL',
    subject: 'Vendor Application Update - Kira',
    template: 'Hi {{vendorName}}, Unfortunately, your vendor application was not approved. Reason: {{rejectionReason}}. You can reapply after addressing the issues.',
    isActive: true,
    createdAt: new Date()
  },

  // ORDER EVENTS (Customer-focused)
  {
    eventType: 'ORDER_CREATED',
    channel: 'EMAIL',
    subject: 'Order Confirmation #{{orderId}}',
    template: 'Hi {{customerName}}, Your order #{{orderId}} for {{totalAmount}} has been confirmed. Vendor: {{vendorName}}. Expected delivery: {{deliveryDate}}.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_CREATED',
    channel: 'SMS',
    template: 'Order #{{orderId}} confirmed! Amount: {{totalAmount}} from {{vendorName}}. Track in app.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_CANCELED',
    channel: 'EMAIL',
    subject: 'Order Cancellation #{{orderId}}',
    template: 'Hi {{customerName}}, Your order #{{orderId}} has been cancelled. Refund of {{refundAmount}} will be processed within 3-5 business days.',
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
    template: 'Great news {{customerName}}! Your order #{{orderId}} from {{vendorName}} has been shipped. Tracking ID: {{trackingId}}.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_SHIPPED',
    channel: 'SMS',
    template: 'Order #{{orderId}} shipped by {{vendorName}}! Track: {{trackingId}}',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_DELIVERED',
    channel: 'EMAIL',
    subject: 'Order Delivered Successfully! #{{orderId}}',
    template: 'Hi {{customerName}}, Your order #{{orderId}} has been delivered successfully. Please rate {{vendorName}} and your experience!',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ORDER_DELIVERED',
    channel: 'SMS',
    template: 'Order #{{orderId}} delivered! Please rate your experience with {{vendorName}} in the app.',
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
    template: 'Payment successful! {{amount}} paid for order #{{orderId}}. Transaction: {{transactionId}}',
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
    template: 'Payment failed for order #{{orderId}}. Amount: {{amount}}. Please retry in the app.',
    isActive: true,
    createdAt: new Date()
  },

  // PRODUCT EVENTS (Vendor-focused)
  {
    eventType: 'PRODUCT_ADDED',
    channel: 'EMAIL',
    subject: 'Product Successfully Added - {{productName}}',
    template: 'Hi {{vendorName}}, Your product "{{productName}}" has been successfully added to Kira marketplace at {{productPrice}}.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'PRODUCT_REMOVED',
    channel: 'EMAIL',
    subject: 'Product Removed - {{productName}}',
    template: 'Hi {{vendorName}}, Your product "{{productName}}" has been removed from the marketplace. Reason: {{removalReason}}.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'PRODUCT_LOW_STOCK',
    channel: 'EMAIL',
    subject: 'Low Stock Alert - {{productName}}',
    template: 'Hi {{vendorName}}, Your product "{{productName}}" is running low on stock. Only {{stockCount}} items left. Please restock soon.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'PRODUCT_LOW_STOCK',
    channel: 'SMS',
    template: 'Low stock alert! {{productName}} has only {{stockCount}} left. Please restock.',
    isActive: true,
    createdAt: new Date()
  },

  // ADMIN/SYSTEM EVENTS
  {
    eventType: 'SYSTEM_ALERT',
    channel: 'EMAIL',
    subject: 'System Alert - {{alertType}}',
    template: 'System Alert: {{alertMessage}}. Severity: {{severity}}. Time: {{timestamp}}. Immediate action required.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'SYSTEM_ALERT',
    channel: 'SMS',
    template: 'URGENT: {{alertMessage}}. Check admin panel immediately.',
    isActive: true,
    createdAt: new Date()
  },
  {
    eventType: 'ADMIN_NOTIFICATION',
    channel: 'EMAIL',
    subject: 'Admin Notification - {{notificationType}}',
    template: 'Admin Alert: {{message}}. Action required: {{actionRequired}}. Priority: {{priority}}.',
    isActive: true,
    createdAt: new Date()
  }
]);

print('Role-specific notification templates created successfully!');
print('Total templates: ' + db.notification_templates.countDocuments());
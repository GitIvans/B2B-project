// Reset notification-service demo data.
// Run in MongoDB after PostgreSQL demo data is seeded if you want a clean notification/audit state.

db = db.getSiblingDB("notification_db");

db.notifications.deleteMany({});
db.audit_events.deleteMany({});

db.notifications.insertMany([
  {
    userId: 3,
    type: "QUOTE_PENDING_APPROVAL",
    title: "Quote awaiting approval",
    message: "Quote Q-0002 was submitted for your approval",
    entityType: "QUOTE",
    entityId: 2,
    isRead: false,
    createdAt: new Date()
  },
  {
    userId: 2,
    type: "QUOTE_APPROVED",
    title: "Quote approved",
    message: "Quote Q-0003 was approved",
    entityType: "QUOTE",
    entityId: 3,
    isRead: false,
    createdAt: new Date()
  },
  {
    userId: 2,
    type: "ORDER_CREATED",
    title: "Order created",
    message: "Order O-0001 was created from approved quote",
    entityType: "ORDER",
    entityId: 1,
    isRead: false,
    createdAt: new Date()
  }
]);

db.audit_events.insertMany([
  {
    entityType: "QUOTE",
    entityId: 2,
    action: "QUOTE_SUBMITTED",
    performedBy: 2,
    performedByUsername: "sales",
    details: { quoteNumber: "Q-0002", oldStatus: "DRAFT", newStatus: "SUBMITTED" },
    createdAt: new Date()
  },
  {
    entityType: "QUOTE",
    entityId: 3,
    action: "QUOTE_APPROVED",
    performedBy: 3,
    performedByUsername: "director",
    details: { quoteNumber: "Q-0003", oldStatus: "SUBMITTED", newStatus: "APPROVED" },
    createdAt: new Date()
  },
  {
    entityType: "ORDER",
    entityId: 1,
    action: "ORDER_CREATED",
    performedBy: 2,
    performedByUsername: "sales",
    details: { orderNumber: "O-0001", quoteId: 3, status: "CREATED" },
    createdAt: new Date()
  }
]);

//  Не сработал скрипт почему-то

// Creates a new database "notificationServiceDB"
db = db.getSiblingDB("notificationServiceDB");

// Creates a new user with rights to read and writes the database "notificationServiceDB"
db.createUser({
    user: "admin",
    pwd: "admin",
    roles: [root],
});

// Creates a new collection "user_events_collection" in the database "notificationServiceDB"
db.createCollection("user_events_collection");

// Insertion of a list of documents (each corresponding to a user) in the collection collection "user_events_collection"
db.user_events_collection.insertMany([
    {
        user_id: "1",
        username: "admin",
        email: "admin@mail.ru",
        phone_number: "79221110500",
        events: [
            {
                event_id: "N001",
                created_at: "15.10.2024",
                updated_at: "15.10.2024",
                communication_channel: "mail",
                message_sending_status: "Delivered", // Delivered, Send, Failed ...
                message: "Hi User",
            }
        ],
    },
    {
        user_id: "2",
        username: "usernameMongoDB2",
        email: "admin2@mail.ru",
        phone_number: "79221110503",
        events: [
            {
                event_id: "N002",
                created_at: "15.10.2024",
                updated_at: "15.10.2024",
                communication_channel: "mail",
                message_sending_status: "Failed", // Delivered, Send, Failed ...
                message: "Hi User",
            }
        ],
    },
]);
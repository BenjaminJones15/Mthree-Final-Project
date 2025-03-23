use restaurantdb;

insert into restaurantClient(clientId, clientName, email, clientPassword, isAdmin) values
(1,"admin","admin@admin.com", "admin", true),
(2,"user2","user2@test.com", "password", false),
(3,"user3","user3@test.com", "password", false),
(4,"user4","user4@test.com", "password", false),
(5,"user5","user5@test.com", "password", false);

insert into allergen(allergenId, allergenName) values
(1, "Gluten"),
(2, "Seafood"),
(3, "Eggs"),
(4, "Nuts"),
(5, "Dairy");

insert into restaurantTables(tableId, seatNumber) values
(1,2),
(2,4),
(3,10),
(4,2),
(5,3);

insert into item(itemId, itemName, itemPrice) values
(1, "Mushroom Soup", 9.50),
(2, "Steak", 19),
(3, "Fish and Chips", 14),
(4, "Fajitas", 13),
(5, "Vegeterian Paella", 16.99);

insert into itemAllergen(itemId, allergenId) values
(1, 5),
(3, 1),
(3, 2),
(3, 3),
(4, 1),
(5, 1);

insert into Orders(orderId, orderDateTime, clientId) values
(1, '2025-03-21 22:00:00', 2),
(2, '2025-03-24 18:00:00', 5),
(3, '2025-03-21 22:00:00', 4);

insert into ordersitems(orderId, itemId) values
(1, 1),  -- Order 1: Mushroom Soups
(1, 2),  -- Order 1: Steak
(2, 3),  -- Order 2: Fish and Chips
(2, 4),  -- Order 2: Fajitas
(3, 5);  -- Order 3: Vegetarian Paella

insert into paymentDetails (paymentId, clientId, paypalTransactionId, amount, paymentDate, orderId, payerEmail) values 
(1, 2, 'PAYPAL2', 29.99, '2025-03-21 22:00:00', 1, '2@example.com'),
(2, 5, 'PAYPAL5', 20.05, '2025-03-24 18:00:00', 2, '5@example.com'),
(3, 4, 'PAYPAL4', 95.21, '2025-03-21 22:00:00', 3, '4@example.com');

insert into reservation (reservationId, reservationDateTime, tableId, clientId) values
(0, '2025-03-21 19:00:00', 3, 2),
(0, '2025-03-21 19:00:00', 5, 3),
(0, '2025-03-21 20:00:00', 1, 4),
(0, '2025-03-21 20:30:00', 4, 5);





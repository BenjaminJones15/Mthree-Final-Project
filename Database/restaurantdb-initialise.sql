drop database if exists restaurantdb;

create database restaurantdb;

use restaurantdb;

drop table if exists restaurantClient;
create table restaurantClient(
	clientId int primary key auto_increment,
    clientName varchar(255) not null,
    email varchar(255) not null,
    clientPassword varchar(255) not null,
    isAdmin boolean default false
);

drop table if exists allergen;
create table allergen(
	allergenId int primary key auto_increment,
    allergenName varchar(255)
);

drop table if exists restaurantTables;
create table restaurantTables(
	tableId int primary key auto_increment,
    seatNumber int
);

drop table if exists item;
create table item(
	itemId int primary key auto_increment,
    itemName varchar(255),
    itemPrice decimal(10, 2)
);

drop table if exists itemAllergen;
create table itemAllergen(
	itemId int,
    allergenId int,
	primary key (itemId, allergenId),
    foreign key (itemId) references item(itemId),
    foreign key (allergenId) references allergen(allergenId)
);

drop table if exists orders;
create table orders(
	orderId int primary key auto_increment,
    orderDateTime timestamp not null,
    clientId int,
    foreign key (clientId) references restaurantclient(clientId)
);

drop table if exists ordersitems;
create table ordersitems(
    orderId int,
	itemId int,
	primary key (orderId, itemId),
    foreign key (orderId) references orders(orderId),
	foreign key (itemId) references item(itemId)
);


drop table if exists paymentDetails;
create table paymentDetails (
    paymentId INT PRIMARY KEY auto_increment,
    clientId int,
    paypalTransactionId VARCHAR(255),  -- Unique ID from PayPal for each transaction
    amount DECIMAL(10, 2),            -- Payment amount
    paymentDate TIMESTAMP,            -- Date and time of payment
    orderId INT UNIQUE,   -- Link to the order
    payerEmail VARCHAR(255),          -- PayPal email used for payment
    FOREIGN KEY (orderId) REFERENCES Orders(orderId),
    FOREIGN KEY (clientId) REFERENCES restaurantClient(clientId)
); 

drop table if exists reservation;
create table reservation(
	reservationId int primary key auto_increment,
    reservationDateTime timestamp,
    tableId int,
    clientId int,
    foreign key (tableId) references restauranttables(tableId),
    foreign key (clientId) references restaurantclient(clientId)
);
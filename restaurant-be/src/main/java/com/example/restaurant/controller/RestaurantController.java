package com.example.restaurant.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.restaurant.dao.ClientDao;
import com.example.restaurant.dao.ItemDao;
import com.example.restaurant.dao.OrdersDao;
import com.example.restaurant.dao.OrdersItemsDao;
import com.example.restaurant.dao.ReservationDao;
import com.example.restaurant.model.item;
import com.example.restaurant.model.orders;
import com.example.restaurant.model.paymentDetails;
import com.example.restaurant.model.reservation;
import com.example.restaurant.model.restaurantClient;
import com.example.restaurant.service.ClientService;
import com.example.restaurant.service.ItemService;
import com.example.restaurant.service.PayPalService;
import com.example.restaurant.service.ReservationService;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class RestaurantController {

    @Autowired
    private ClientDao clientDao;

    @Autowired
    private ReservationDao reservationDao;

    @Autowired
    private ItemDao itemDao;

    @Autowired
    private OrdersItemsDao ordersItemsDao;

    @Autowired
    private ClientService clientService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private ItemService itemService;

    @Autowired
    private OrdersDao ordersDao;

    @Autowired
    private PayPalService payPalService;

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody Map<String, String> request) {
        String clientName = request.get("clientName");
        String email = request.get("email");
        String clientPassword = request.get("clientPassword");

        String response = clientService.registerClient(clientName, email, clientPassword);
        if (response.equals("Email Already Exists")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String password = request.get("clientPassword");

            restaurantClient client = clientService.authenticateClient(email, password);
            return ResponseEntity.ok(client);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @GetMapping("/client/{id}")
    public ResponseEntity<restaurantClient> getClientById(@PathVariable("id") Integer id) {
        Optional<restaurantClient> existingClient = clientDao.findById(id);
        if (existingClient.isPresent()) {
            restaurantClient client = existingClient.get();
            return ResponseEntity.status(HttpStatus.OK).body(client);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/menu")
    public ResponseEntity<List<item>> getAllItems() {
        List<item> itemList = itemDao.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(itemList);
    }

    @PostMapping("/reservation")
    public ResponseEntity<String> addReservation(@RequestBody Map<String, String> request) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        LocalDateTime resDateTime = LocalDateTime.parse(request.get("reservationDateTime"), formatter);

        Integer resTableId = Integer.parseInt(request.get("tableId"));
        Integer resClientId = Integer.parseInt(request.get("clientId"));

        String response = reservationService.createReservation(resDateTime, resTableId, resClientId);
        if (response.equals("Reservation already exists for that table and time/date")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/reservations")
    public ResponseEntity<List<reservation>> getAllReservations(@RequestBody Map<String, Integer> request) {
        List<reservation> reservationList = getAllReservations(request.get("clientId"));
        return ResponseEntity.ok(reservationList);
    }

    @PostMapping("/reservation/last")
    public ResponseEntity<reservation> confirmReservation(@RequestBody Map<String, Integer> request) {
        reservation res = getLastReservation(request.get("clientId"));
        return ResponseEntity.ok(res);
    }

    @PutMapping("/reservation/{id}")
    public ResponseEntity<String> updateReservation(@PathVariable("id") Integer id,  @RequestBody Map<String, String> request) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        LocalDateTime resDateTime = LocalDateTime.parse(request.get("reservationDateTime"), formatter);

        Integer resId = Integer.parseInt(request.get("reservationId"));
        Integer resTableId = Integer.parseInt(request.get("tableId"));

        String response = reservationService.updateReservation(resId, resDateTime, resTableId);
        if (response.equals("Reservation already exists for that table and time/date")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @DeleteMapping("/reservation/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable("id") Integer id) {
        reservationDao.deleteById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/item")
    public ResponseEntity<String> createItem(@RequestBody Map<String, String> request) {

        boolean Gluten = false;
        boolean Seafood = false;
        boolean Eggs = false;
        boolean Nuts = false;
        boolean Dairy = false;

        if (request.get("Gluten").equals("true")) {
            Gluten = Boolean.valueOf(request.get("Gluten"));
        }
        if (request.get("Seafood").equals("true")) {
            Seafood = Boolean.valueOf(request.get("Seafood"));
        }
        if (request.get("Eggs").equals("true")) {
            Eggs = Boolean.valueOf(request.get("Eggs"));
        }
        if (request.get("Nuts").equals("true")) {
            Nuts = Boolean.valueOf(request.get("Nuts"));
        }
        if (request.get("Dairy").equals("true")) {
            Dairy = Boolean.valueOf(request.get("Dairy"));
        }

        String itemName = request.get("itemName");
        double itemPrice = Double.parseDouble(request.get("itemPrice"));

        String response = itemService.createItem(itemName, itemPrice, Gluten, Seafood, Eggs, Nuts, Dairy);
        if (response.equals("An item with that name already exists")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/item/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable("id") Integer id) {

        itemService.deleteItem(id);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/order/{id}")
    public ResponseEntity<List<item>> getItemByOrderId(@PathVariable("id") Integer orderId) {
        List<item> itemList = ordersItemsDao.findItemsByOrderId(orderId);
        return ResponseEntity.status(HttpStatus.OK).body(itemList);
    }

    public reservation getLastReservation(Integer clientId) {
        return reservationDao.findLatestReservationById(clientId)
                .orElseThrow(() -> new RuntimeException("No such id found"));
    }

    public List<reservation> getAllReservations(Integer clientId) {
        return reservationDao.findAllReservationsById(clientId)
                .orElseThrow(() -> new RuntimeException("No such id found"));
    }

    @GetMapping("/client/active/{id}")
    public ResponseEntity<?> getOrCreateActiveOrder(@PathVariable("id") Integer id) {
        restaurantClient client = clientDao.findById(id).orElse(null);
        if (client == null)
            return ResponseEntity.badRequest().body("Client not found");

        // get last order if its open
        List<orders> allOrders = ordersDao.findByOrdersClient_id(client.getId());
        for (orders order : allOrders) {
            if (order.getPaymentDetails() == null) {
                return ResponseEntity.ok(order);
            }
        }
        // create new order

        orders newOrder = new orders();
        newOrder.setOrdersClient(client);
        newOrder.setOrderDateTime(LocalDateTime.now());
        newOrder.setCurrentItems(new HashSet<>());
        orders saved = ordersDao.save(newOrder);
        return ResponseEntity.ok(saved);

    }

    @PostMapping("/{orderid}/additem/{itemid}")
    public ResponseEntity<?> addItemToOrder(@PathVariable("orderid") Integer orderid,
            @PathVariable("itemid") Integer itemid) {
        orders order = ordersDao.findById(orderid).orElse(null);
        item itemToAdd = itemDao.findById(itemid).orElse(null);
        if (order == null || itemToAdd == null)
            return ResponseEntity.badRequest().body("Order or item not found");

        order.getCurrentItems().add(itemToAdd);
        orders updatedOrder = ordersDao.save(order);
        return ResponseEntity.ok(updatedOrder);
    }

    @GetMapping("/orders/{clientId}")
    public ResponseEntity<List<orders>> getOrdersByClient(@PathVariable("clientId") Integer clientId) {
        List<orders> ordersList = ordersDao.findByOrdersClient_id(clientId);

        // Force load paymentDetails for serialization
        for (orders order : ordersList) {
            if (order.getPaymentDetails() != null) {
                order.getPaymentDetails().getPaymentId(); // triggers loading
            }
        }
        for (orders order : ordersList) {
            System.out.println("Order ID: " + order.getOrderId());
            if (order.getPaymentDetails() != null) {
                System.out.println("  ✅ Payment: " + order.getPaymentDetails().getPaymentId());
            } else {
                System.out.println("  ❌ No payment details");
            }
        }

        return ResponseEntity.ok(ordersList);
    }

    @PostMapping("/{orderid}/checkout")
    public ResponseEntity<?> checkoutOrder(@PathVariable("orderid") Integer orderid,
            @RequestBody Map<String, String> payload) {
        orders order = ordersDao.findById(orderid).orElse(null);
        if (order == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order not found");

        restaurantClient client = clientDao.findById(order.getClientId()).orElse(null);
        if (client == null)
            return ResponseEntity.badRequest().body("Client not found");

        String paymentMethod = payload.get("paymentMethod");
        if ("PayPal".equalsIgnoreCase(paymentMethod))
            return ResponseEntity.badRequest().body("PayPal payments must go through the PayPal checkout");
        String paypalTransactionId = payload.get("paypalTransactionId");
        String payerEmail = client.getEmail();

        BigDecimal totalAmount = orderTotal(order);

        // create new details
        paymentDetails paymentDetails = new paymentDetails();
        paymentDetails.setPaymentDate(LocalDateTime.now());
        paymentDetails.setAmount(totalAmount);
        paymentDetails.setPaypalTransactionId(paypalTransactionId);
        paymentDetails.setClientId(client.getId());
        paymentDetails.setPaymentdetailsClient(client);
        paymentDetails.setPaymentdetailsOrder(order);
        paymentDetails.setPayerEmail(payerEmail);

        order.setPaymentDetails(paymentDetails);
        ordersDao.save(order);

        return ResponseEntity.ok("Order #" + orderid + "checked out successfully");
    }
    private BigDecimal orderTotal(orders order) {
        return order.getCurrentItems().stream()
                .map(item -> BigDecimal.valueOf(item.getItemPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }

    // PayPal step 1: create a PayPal order for this order's total.
    @PostMapping("/{orderid}/paypal/create")
    public ResponseEntity<?> createPayPalOrder(@PathVariable("orderid") Integer orderid) {
        orders order = ordersDao.findById(orderid).orElse(null);
        if (order == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order not found");
        if (order.getPaymentDetails() != null)
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Order has already been paid");

        BigDecimal total = orderTotal(order);
        if (total.signum() <= 0)
            return ResponseEntity.badRequest().body("Order has no items to pay for");

        try {
            return ResponseEntity.ok(Map.of("id", payPalService.createOrder(total)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(e.getMessage());
        }
    }

    // PayPal step 2: capture the approved PayPal order and record the payment.
    @PostMapping("/{orderid}/paypal/capture")
    public ResponseEntity<?> capturePayPalOrder(@PathVariable("orderid") Integer orderid,
            @RequestBody Map<String, String> payload) {
        String paypalOrderId = payload.get("paypalOrderId");
        if (paypalOrderId == null || paypalOrderId.isBlank())
            return ResponseEntity.badRequest().body("paypalOrderId is required");

        orders order = ordersDao.findById(orderid).orElse(null);
        if (order == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order not found");
        if (order.getPaymentDetails() != null)
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Order has already been paid");

        restaurantClient client = clientDao.findById(order.getClientId()).orElse(null);
        if (client == null)
            return ResponseEntity.badRequest().body("Client not found");

        PayPalService.CaptureResult result;
        try {
            result = payPalService.captureOrder(paypalOrderId, orderTotal(order));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(e.getMessage());
        }

        paymentDetails details = new paymentDetails();
        details.setPaymentDate(LocalDateTime.now());
        details.setAmount(result.amount());
        details.setPaypalTransactionId(result.captureId());
        details.setClientId(client.getId());
        details.setPaymentdetailsClient(client);
        details.setPaymentdetailsOrder(order);
        details.setPayerEmail(result.payerEmail() != null ? result.payerEmail() : client.getEmail());

        order.setPaymentDetails(details);
        ordersDao.save(order);

        return ResponseEntity.ok("Order #" + orderid + " paid with PayPal successfully");
    }
}

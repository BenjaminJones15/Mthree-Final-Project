package com.example.restaurant;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.restaurant.controller.RestaurantController;
import com.example.restaurant.dao.ClientDao;
import com.example.restaurant.dao.ItemDao;
import com.example.restaurant.dao.OrdersDao;
import com.example.restaurant.dao.OrdersItemsDao;
import com.example.restaurant.dao.ReservationDao;
import com.example.restaurant.model.item;
import com.example.restaurant.model.orders;
import com.example.restaurant.model.restaurantClient;
import com.example.restaurant.service.ClientService;
import com.example.restaurant.service.ItemService;
import com.example.restaurant.service.PayPalService;
import com.example.restaurant.service.ReservationService;

@WebMvcTest(RestaurantController.class)
public class RestaurantApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ClientDao clientDao;

	@MockitoBean
	private ReservationDao reservationDao;

	@MockitoBean
	private ItemDao itemDao;

	@MockitoBean
	private OrdersItemsDao ordersItemsDao;

	@MockitoBean
	private ClientService clientService;

	@MockitoBean
	private ItemService itemService;

	@MockitoBean
	private ReservationService reservationService;

	@MockitoBean
	private OrdersDao ordersDao;

	@MockitoBean
	private PayPalService payPalService;

	private final ObjectMapper objectMapper = new ObjectMapper();

	//Test Signup
	@Test
	public void testSignup() throws Exception {
		// Prepare mock response
		String requestJson = "{\"clientName\":\"John Doe\",\"email\":\"john.doe@example.com\",\"clientPassword\":\"password123\"}";
		when(clientService.registerClient(anyString(), anyString(), anyString())).thenReturn("Client registered successfully");

		mockMvc.perform(post("/api/signup")
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestJson))
				.andExpect(status().isCreated())
				.andExpect(content().string("Client registered successfully"));
	}

	//Test Login
	@Test
	public void testLogin() throws Exception{
		Map<String, String> request = new HashMap<>();
		request.put("email", "john@example.com");
		request.put("clientPassword", "password");

		restaurantClient mockClient = new restaurantClient(1, "John", "john@example.com", "password", false);

		when(clientService.authenticateClient(any(), any())).thenReturn(mockClient);

		mockMvc.perform(post("/api/login")
				.contentType("application/json")
				.content("{\"email\":\"john@example.com\", \"clientPassword\":\"password\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("john@example.com"));
	}

	//Test getClientById
	@Test
	public void testGetClientById() throws Exception{
		restaurantClient mockClient = new restaurantClient(1, "John", "john@example.com", "password", false);

		when(clientDao.findById(1)).thenReturn(Optional.of(mockClient));

		mockMvc.perform(get("/api/client/{id}", 1))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("john@example.com"));
	}

	//Test getAllItems
	@Test
	public void testGetAllItems() throws Exception{
		item mockItem = new item();
		mockItem.setItemId(1);
		mockItem.setItemName("Pizza");
		mockItem.setItemPrice(10.50);
		List<item> items = Collections.singletonList(mockItem);

		when(itemDao.findAll()).thenReturn(items);

		mockMvc.perform(get("/api/menu"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].itemName").value("Pizza"));
	}

	//Test addReservation
	@Test
	public void testAddReservation() throws Exception{
		String requestJson = "{\"reservationDateTime\":\"2025-03-30T22:00:00\", \"tableId\": 1, \"clientId\": 1}";
		when(reservationService.createReservation(any(), anyInt(), anyInt())).thenReturn("Reservation added successfully");

		mockMvc.perform(post("/api/reservation")
				.contentType("application/json")
				.content(requestJson))
				.andExpect(status().isCreated())
				.andExpect(content().string("Reservation added successfully"));
	}

	//Test Successful updateReservation
	@Test
	public void testUpdateReservation_Success() throws Exception {
		Map<String, String> request = new HashMap<>();
		request.put("reservationDateTime", "2025-03-30T22:00:00");
		request.put("reservationId", "1");
		request.put("tableId", "10");

		when(reservationService.updateReservation(anyInt(), any(LocalDateTime.class), anyInt()))
				.thenReturn("Reservation updated successfully");

		mockMvc.perform(put("/api/reservation/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(content().string("Reservation updated successfully"));
	}

	//Test invalid updateReservation
	@Test
	public void testUpdateReservation_Conflict() throws Exception {
		Map<String, String> request = new HashMap<>();
		request.put("reservationDateTime", "2025-06-15T19:30:00");
		request.put("reservationId", "1");
		request.put("tableId", "10");

		when(reservationService.updateReservation(anyInt(), any(LocalDateTime.class), anyInt()))
				.thenReturn("Reservation already exists for that table and time/date");

		mockMvc.perform(put("/api/reservation/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isConflict())
				.andExpect(content().string("Reservation already exists for that table and time/date"));
	}

	//Test deleteReservation
	@Test
	public void testDeleteReservation() throws Exception{
		doNothing().when(reservationDao).deleteById(1);
		mockMvc.perform(delete("/api/reservation/{id}", 1))
				.andExpect(status().isNoContent());
	}

	// Test createItem
	@Test
	public void testCreateItem() throws Exception {
		String requestJson = "{\"itemName\":\"Pizza\",\"itemPrice\":\"15.0\",\"Gluten\":\"true\",\"Seafood\":\"false\",\"Eggs\":\"false\",\"Nuts\":\"false\",\"Dairy\":\"false\"}";
		when(itemService.createItem(any(), anyDouble(), anyBoolean(), anyBoolean(), anyBoolean(), anyBoolean(), anyBoolean()))
				.thenReturn("New item added!");

		mockMvc.perform(post("/api/item")
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestJson))
				.andExpect(status().isCreated())
				.andExpect(content().string("New item added!"));
	}

	// Test deleteItem
	@Test
	public void testDeleteItem() throws Exception {
		when(itemService.deleteItem(1)).thenReturn("Item deleted successfully");

		mockMvc.perform(delete("/api/item/{id}", 1))
				.andExpect(status().isNoContent());
	}

	// Test getItemByOrderId
	@Test
	public void testGetItemByOrderId() throws Exception {
		item mockItem = new item();
		mockItem.setItemId(1);
		mockItem.setItemName("Pizza");
		mockItem.setItemPrice(10.50);
		List<item> items = Collections.singletonList(mockItem);

		when(ordersItemsDao.findItemsByOrderId(1)).thenReturn(items);

		mockMvc.perform(get("/api/order/{id}", 1))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].itemName").value("Pizza"));
	}

	private orders orderWithOneItem() {
		item mockItem = new item();
		mockItem.setItemId(1);
		mockItem.setItemName("Pizza");
		mockItem.setItemPrice(10.50);
		restaurantClient client = new restaurantClient(1, "John", "john@example.com", "password", false);
		orders order = new orders();
		order.setOrderId(5);
		order.setClientId(1);
		order.setOrdersClient(client);
		order.setCurrentItems(new HashSet<>(Collections.singletonList(mockItem)));
		return order;
	}

	// Test PayPal create order
	@Test
	public void testCreatePayPalOrder() throws Exception {
		when(ordersDao.findById(5)).thenReturn(Optional.of(orderWithOneItem()));
		when(payPalService.createOrder(new BigDecimal("10.50"))).thenReturn("PAYPAL-ORDER-1");

		mockMvc.perform(post("/api/5/paypal/create"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value("PAYPAL-ORDER-1"));
	}

	@Test
	public void testCreatePayPalOrder_EmptyOrder() throws Exception {
		orders order = orderWithOneItem();
		order.setCurrentItems(new HashSet<>());
		when(ordersDao.findById(5)).thenReturn(Optional.of(order));

		mockMvc.perform(post("/api/5/paypal/create"))
				.andExpect(status().isBadRequest());
	}

	// Test PayPal capture order
	@Test
	public void testCapturePayPalOrder() throws Exception {
		orders order = orderWithOneItem();
		when(ordersDao.findById(5)).thenReturn(Optional.of(order));
		when(clientDao.findById(1)).thenReturn(Optional.of(order.getOrdersClient()));
		when(payPalService.captureOrder("PAYPAL-ORDER-1", new BigDecimal("10.50")))
				.thenReturn(new PayPalService.CaptureResult("CAPTURE-1", "buyer@example.com", new BigDecimal("10.50")));

		mockMvc.perform(post("/api/5/paypal/capture")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"paypalOrderId\":\"PAYPAL-ORDER-1\"}"))
				.andExpect(status().isOk());

		org.mockito.Mockito.verify(ordersDao).save(order);
	}

	@Test
	public void testCapturePayPalOrder_PayPalFailure() throws Exception {
		orders order = orderWithOneItem();
		when(ordersDao.findById(5)).thenReturn(Optional.of(order));
		when(clientDao.findById(1)).thenReturn(Optional.of(order.getOrdersClient()));
		when(payPalService.captureOrder(any(), any()))
				.thenThrow(new IllegalStateException("PayPal order amount does not match the order total"));

		mockMvc.perform(post("/api/5/paypal/capture")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"paypalOrderId\":\"PAYPAL-ORDER-1\"}"))
				.andExpect(status().isBadGateway());

		org.mockito.Mockito.verify(ordersDao, org.mockito.Mockito.never()).save(any());
	}

	@Test
	void contextLoads() {
	}

}

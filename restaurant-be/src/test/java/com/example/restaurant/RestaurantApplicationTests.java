package com.example.restaurant;

import com.example.restaurant.controller.RestaurantController;
import com.example.restaurant.dao.ClientDao;
import com.example.restaurant.dao.ItemDao;
import com.example.restaurant.dao.OrdersItemsDao;
import com.example.restaurant.dao.ReservationDao;
import com.example.restaurant.model.item;
import com.example.restaurant.model.reservation;
import com.example.restaurant.model.restaurantClient;
import com.example.restaurant.service.ClientService;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RunWith(SpringRunner.class)
@WebMvcTest(RestaurantController.class)
class RestaurantApplicationTests {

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

	//Test Signup
	@Test
	public void testSignup() throws Exception{
		Map<String, String> request = new HashMap<>();
		request.put("clientName", "John");
		request.put("email", "john@example.com");
		request.put("clientPassword", "password");

		when(clientService.registerClient(any(), any(), any())).thenReturn("Client registered");

		mockMvc.perform(post("/api/signup")
				.contentType("application/json")
				.content("{\"clientName\":\"John\", \"email\":\"john@example.com\", \"clientPassword\":\"password\"}"))
				.andExpect(status().isCreated())
				.andExpect(content().string("Client registered"));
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
		reservation mockReservation = new reservation(1, null, 1, 1);
		mockReservation.setReservationDateTime(LocalDateTime.of(2025, 3, 30, 22, 0, 0));

		when(reservationDao.save(any(reservation.class))).thenReturn(mockReservation);

		mockMvc.perform(post("/api/reservation")
				.contentType("application/json")
				.content("{\"reservationDateTime\":\"2025-03-30T22:00:00\", \"tableId\": 1, \"clientId\": 1}"))
				.andExpect(status().isCreated())
				.andExpect(content().string("New reservation added!"));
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
		item mockItem = new item();
		mockItem.setItemId(1);
		mockItem.setItemName("Pizza");
		mockItem.setItemPrice(10.50);

		when(itemDao.save(any(item.class))).thenReturn(mockItem);

		mockMvc.perform(post("/api/item")
						.contentType("application/json")
						.content("{\"itemName\":\"Pizza\", \"itemPrice\":10.0}"))
				.andExpect(status().isCreated())
				.andExpect(content().string("New item added!"));
	}

	// Test deleteItem
	@Test
	public void testDeleteItem() throws Exception {
		doNothing().when(itemDao).deleteById(1);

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

	@Test
	void contextLoads() {
	}

}

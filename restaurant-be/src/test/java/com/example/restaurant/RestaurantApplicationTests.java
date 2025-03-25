package com.example.restaurant;

import com.example.restaurant.controller.RestaurantController;
import com.example.restaurant.dao.ClientDao;
import com.example.restaurant.dao.ItemDao;
import com.example.restaurant.dao.OrdersItemsDao;
import com.example.restaurant.dao.ReservationDao;
import com.example.restaurant.model.restaurantClient;
import com.example.restaurant.service.ClientService;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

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

	@Test
	public void testGetClientById() throws Exception{
		restaurantClient mockClient = new restaurantClient(1, "John", "john@example.com", "password", false);

		when(clientDao.findById(1)).thenReturn(Optional.of(mockClient));

		mockMvc.perform(get("/api/client/{id}", 1))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("john@example.com"));
	}

	@Test
	void contextLoads() {
	}

}

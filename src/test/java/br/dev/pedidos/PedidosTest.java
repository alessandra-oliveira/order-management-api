package br.dev.pedidos;

import br.dev.pedidos.domain.*;
import java.math.BigDecimal;
import br.dev.pedidos.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PedidosTest {
    @Autowired MockMvc api;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    private static final String BODY = """
        {"name":"Bia","phone":"123","email":"bia@example.com"}
        """;

    private static final String CREATE = """
        {"name":"Bia","phone":"123","email":"bia@example.com","password":"exemplo-local"}
        """;

    @Test void userLifecycle() throws Exception {
        var location = api.perform(post("/users").contentType(APPLICATION_JSON).content(CREATE))
            .andExpect(status().isCreated()).andExpect(header().exists("Location"))
            .andReturn().getResponse().getHeader("Location");
        api.perform(put(location).contentType(APPLICATION_JSON).content(BODY.replace("Bia","Ana")))
            .andExpect(status().isOk());
        api.perform(get(location)).andExpect(jsonPath("$.name").value("Ana"))
            .andExpect(jsonPath("$.password").doesNotExist());
        api.perform(delete(location)).andExpect(status().isNoContent());
        api.perform(get(location)).andExpect(status().isNotFound());
    }

    @Test void errors() throws Exception {
        api.perform(post("/users").contentType(APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
        api.perform(post("/users").contentType(APPLICATION_JSON).content(CREATE.replace("bia@", "ana@")))
            .andExpect(status().isConflict());
        api.perform(put("/users/999").contentType(APPLICATION_JSON).content(BODY))
            .andExpect(status().isNotFound()).andExpect(jsonPath("$.path").value("/users/999"));
        api.perform(delete("/users/999")).andExpect(status().isNotFound());
    }

    @Test void linkedCustomerIsPreserved() throws Exception {
        api.perform(delete("/users/1")).andExpect(status().isConflict());
        api.perform(get("/users/1")).andExpect(status().isOk());
        api.perform(get("/orders/1")).andExpect(jsonPath("$.client.id").value(1));
    }

    @Test void catalog() throws Exception {
        for (String route : new String[]{"/products","/categories","/orders","/users"}) {
            api.perform(get(route)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").exists());
            api.perform(get(route+"/1")).andExpect(status().isOk());
            api.perform(get(route+"/999")).andExpect(status().isNotFound());
        }
        api.perform(get("/products/1")).andExpect(jsonPath("$.categories.length()").value(2));
    }

    @Test void orderValues() throws Exception {
        api.perform(get("/orders/1")).andExpect(jsonPath("$.total").value(38.0))
            .andExpect(jsonPath("$.items.length()").value(2)).andExpect(jsonPath("$.payment.id").value(1));
        api.perform(get("/orders/2")).andExpect(jsonPath("$.payment").doesNotExist())
            .andExpect(jsonPath("$.total").value(50.0));
    }

    @Test @Transactional
    void passwordIsHashedAndPreservedOnUpdate() throws Exception {
        var path = api.perform(post("/users").contentType(APPLICATION_JSON).content(CREATE))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.password").doesNotExist())
            .andReturn().getResponse().getHeader("Location");
        long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
        var hash = users.findById(id).orElseThrow().getPassword();
        assertNotEquals("exemplo-local", hash);
        assertTrue(encoder.matches("exemplo-local", hash));
        api.perform(put(path).contentType(APPLICATION_JSON).content(BODY))
            .andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotExist());
        assertEquals(hash, users.findById(id).orElseThrow().getPassword());
        api.perform(put(path).contentType(APPLICATION_JSON).content(CREATE))
            .andExpect(status().isBadRequest());
    }

    @Test void passwordIsRequiredOnCreation() throws Exception {
        for (var input : new String[]{BODY, CREATE.replace("exemplo-local", " ")}) {
            api.perform(post("/users").contentType(APPLICATION_JSON).content(input))
                .andExpect(status().isBadRequest());
        }
    }

    @Test void entityIdentityAndCollections() throws Exception {
        Product product = new Product();
        Product other = new Product();
        assertNotEquals(product, other);
        var category = new Category(1L, "Livros");
        category.getProducts().add(product);
        product.setId(1L);
        other.setId(1L);
        assertTrue(category.getProducts().contains(other));
        assertThrows(NoSuchMethodException.class,
            () -> Category.class.getMethod("setProducts", java.util.Set.class));
        Order order = new Order();
        product.setPrice(BigDecimal.ONE);
        other.setPrice(BigDecimal.TEN);
        assertEquals(new OrderItem(order, product, 1), new OrderItem(order, other, 2));
    }

    @Test void priceSnapshot() {
        Product p = new Product();
        Order order = new Order();
        p.setPrice(new BigDecimal("1.15"));
        order.addItem(p, 3);
        p.setPrice(BigDecimal.TEN);
        assertEquals(new BigDecimal("3.45"), order.getTotal());
        assertThrows(IllegalArgumentException.class, () -> order.addItem(p, 0));
    }
}

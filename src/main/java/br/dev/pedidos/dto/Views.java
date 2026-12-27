package br.dev.pedidos.dto;

import br.dev.pedidos.domain.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import jakarta.validation.constraints.*;

public final class Views {
    private Views() {}

    public record CreateUserInput(@NotBlank @Size(max=120) String name,
                                  @NotBlank @Email @Size(max=180) String email,
                                  @NotBlank @Size(max=30) String phone,
                                  @NotBlank @Size(max=255) String password) {
        public UserInput contact() {
            return new UserInput(name, email, phone);
        }

        @Override
        public String toString() {
            return "CreateUserInput[redacted]";
        }
    }

    public record UserInput(@NotBlank @Size(max=120) String name,
                            @NotBlank @Email @Size(max=180) String email,
                            @NotBlank @Size(max=30) String phone) {}

    public record UserView(Long id, String name, String email, String phone) {
        public UserView(User u) {
            this(u.getId(), u.getName(), u.getEmail(), u.getPhone());
        }
    }

    public record CategoryView(Long id, String name) {
        public CategoryView(Category c) {
            this(c.getId(), c.getName());
        }
    }

    public record ProductView(Long id, String name, String description, BigDecimal price,
                              String imgUrl, List<CategoryView> categories) {
        public ProductView(Product p) {
            this(p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.getImgUrl(),
                p.getCategories().stream().map(CategoryView::new).toList());
        }
    }

    public record ItemView(ProductView product, int quantity, BigDecimal price, BigDecimal subTotal) {
        public ItemView(OrderItem item) {
            this(new ProductView(item.getId().getProduct()), item.getQuantity(),
                 item.getPrice(), item.getSubTotal());
        }
    }

    public record PaymentView(Long id, Instant moment) {}

    public record OrderView(Long id, Instant moment, OrderStatus orderStatus, UserView client,
                            List<ItemView> items, PaymentView payment, BigDecimal total) {
        public OrderView(Order o) {
            this(o.getId(), o.getMoment(), o.getOrderStatus(), new UserView(o.getClient()),
                 o.getItems().stream().map(ItemView::new).toList(),
                 o.getPayment() == null ? null : new PaymentView(o.getPayment().getId(), o.getPayment().getMoment()),
                 o.getTotal());
        }
    }
}

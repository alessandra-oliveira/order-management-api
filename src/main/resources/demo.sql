INSERT INTO tb_user (name,email,phone) VALUES
('Ana Lima','ana@example.com','11999990001'), ('Rui Alves','rui@example.com','11999990002');
INSERT INTO tb_category (name) VALUES ('Livros'), ('Informática'), ('Acessórios');
INSERT INTO tb_product (name,description,price,img_url) VALUES
('Guia Java','Livro de programação',15.00,null), ('Cabo USB','Cabo de um metro',8.00,null),
('Mouse','Mouse óptico',50.00,null);
INSERT INTO tb_product_category (product_id,category_id) VALUES (1,1),(1,2),(2,3),(3,2),(3,3);
INSERT INTO tb_order (client_id,moment,order_status) VALUES
(1,'2026-01-05 09:00:00+00','PAID'),(1,'2026-01-06 12:00:00+00','WAITING_PAYMENT'),
(2,'2026-01-07 18:00:00+00','SHIPPED');
INSERT INTO tb_order_item (order_id,product_id,quantity,price) VALUES (1,1,2,15),(1,2,1,8),(2,3,1,50),(3,2,2,8);
INSERT INTO tb_payment (order_id,moment) VALUES (1,'2026-01-05 09:05:00+00'),(3,'2026-01-07 18:10:00+00');

package com.md.basePlatform.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.md.basePlatform.domain.Order;
import com.md.basePlatform.domain.OrderItem;
import com.md.basePlatform.domain.Product;
import com.md.basePlatform.domain.User;
import com.md.basePlatform.domain.enums.OrderStatus;
import com.md.basePlatform.domain.enums.Role;
import com.md.basePlatform.mapper.OrderItemMapper;
import com.md.basePlatform.mapper.OrderMapper;
import com.md.basePlatform.repository.ProductRepository;
import com.md.basePlatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User user1 = userRepository.save(User.builder()
                .username("testuser")
                .password(passwordEncoder.encode("123456"))
                .phone("13800138000")
                .address("北京市朝阳区")
                .role(Role.USER)
                .build());

        userRepository.save(User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .phone("13900139000")
                .address("上海市浦东新区")
                .role(Role.ADMIN)
                .build());

        Product p1 = productRepository.save(Product.builder()
                .name("Apple iPhone 15")
                .description("苹果最新旗舰手机，A17芯片，4800万像素摄像头")
                .price(new BigDecimal("6999.00"))
                .stock(100)
                .imageUrl("https://via.placeholder.com/200?text=iPhone15")
                .build());

        Product p2 = productRepository.save(Product.builder()
                .name("MacBook Pro 14")
                .description("Apple M3芯片，14英寸Liquid Retina XDR显示屏")
                .price(new BigDecimal("14999.00"))
                .stock(50)
                .imageUrl("https://via.placeholder.com/200?text=MacBook")
                .build());

        Product p3 = productRepository.save(Product.builder()
                .name("Sony WH-1000XM5")
                .description("索尼旗舰降噪耳机，30小时续航")
                .price(new BigDecimal("2499.00"))
                .stock(200)
                .imageUrl("https://via.placeholder.com/200?text=SonyXM5")
                .build());

        Product p4 = productRepository.save(Product.builder()
                .name("iPad Air")
                .description("M1芯片，10.9英寸全面屏设计")
                .price(new BigDecimal("4799.00"))
                .stock(80)
                .imageUrl("https://via.placeholder.com/200?text=iPadAir")
                .build());

        Product p5 = productRepository.save(Product.builder()
                .name("AirPods Pro 2")
                .description("Apple H2芯片，主动降噪，自适应透明模式")
                .price(new BigDecimal("1899.00"))
                .stock(150)
                .imageUrl("https://via.placeholder.com/200?text=AirPods")
                .build());

        LocalDateTime now = LocalDateTime.now();

        // Order 1
        Order order1 = new Order();
        order1.setOrderNo("ORD" + System.currentTimeMillis() + "001");
        order1.setUserId(user1.getId());
        order1.setTotalAmount(new BigDecimal("9498.00"));
        order1.setStatus(OrderStatus.PAID);
        order1.setCreatedAt(now);
        orderMapper.insert(order1);

        orderItemMapper.insert(OrderItem.builder()
                .orderId(order1.getId()).productId(p3.getId()).quantity(2).price(p3.getPrice()).build());
        orderItemMapper.insert(OrderItem.builder()
                .orderId(order1.getId()).productId(p5.getId()).quantity(1).price(p5.getPrice()).build());

        // Order 2
        Order order2 = new Order();
        order2.setOrderNo("ORD" + System.currentTimeMillis() + "002");
        order2.setUserId(user1.getId());
        order2.setTotalAmount(new BigDecimal("6999.00"));
        order2.setStatus(OrderStatus.SHIPPED);
        order2.setCreatedAt(now);
        orderMapper.insert(order2);

        orderItemMapper.insert(OrderItem.builder()
                .orderId(order2.getId()).productId(p1.getId()).quantity(1).price(p1.getPrice()).build());
    }
}

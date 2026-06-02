package com.nhaphangtusite;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.nhaphangtusite.view.OrderDashboardFrame;

import java.awt.EventQueue;

@SpringBootApplication
public class ImportOrderSystemApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = new SpringApplicationBuilder(ImportOrderSystemApplication.class)
                .headless(false)
                .run(args);

        EventQueue.invokeLater(() -> {
            OrderDashboardFrame dashboard = context.getBean(OrderDashboardFrame.class);
            dashboard.setVisible(true);
        });
    }
}
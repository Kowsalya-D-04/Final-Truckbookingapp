//package com.example.TruckBookingApp.config;
//
//import org.springframework.boot.servlet.MultipartConfigFactory;
//import org.springframework.context.annotation.Bean;
//import org.springframework.util.unit.DataSize;
//
//import jakarta.servlet.MultipartConfigElement;
//
//public class MultipartConfig {
//    @Bean
//    public MultipartConfigElement multipartConfigElement() {
//        MultipartConfigFactory factory = new MultipartConfigFactory();
//
//        factory.setMaxFileSize(DataSize.ofMegabytes(25));
//        factory.setMaxRequestSize(DataSize.ofMegabytes(150));
//
//        // 🔥 IMPORTANT — FILE COUNT LIMIT FIX
//        factory.setFileSizeThreshold(DataSize.ofKilobytes(0));
//
//        return factory.createMultipartConfig();
//    }
//}


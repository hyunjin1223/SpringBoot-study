package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
// JSON 파일의 필드 구조를 읽기 위한 DTO다.
public class PharmacyJson {
    private String name;
    private String phone;
    private String address;
    private LocationJson location;

    // JSON의 location 객체에 포함된 경도(x)와 위도(y)를 담는다.
    @Data
    public static class LocationJson {
        private double x;
        private double y;
    }
}

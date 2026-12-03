package com.example.demo.model;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

// MongoDB의 pharmacy 컬렉션에 저장되는 약국 문서다.
@Document
@Data
@Builder
public class Pharmacy {
    @Id
    private String id;
    public String name;
    public String phone;
    public String address;
    // 구면 좌표 기반 거리 및 영역 검색을 위한 2dsphere 인덱스다.
    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private Point location;
}

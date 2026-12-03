package com.example.demo.repository;

import com.example.demo.model.Pharmacy;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Point;
import org.springframework.data.geo.Polygon;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

// 약국 문서의 기본 CRUD와 위치 기반 검색을 제공한다.
public interface PharmacyRepository extends MongoRepository<Pharmacy, String> {
    // 기준 좌표에서 지정한 거리 안에 있는 약국을 검색한다.
    List<Pharmacy> findByLocationNear(Point point, Distance distance);
    // 지정한 다각형 영역 안에 있는 약국을 검색한다.
    List<Pharmacy> findByLocationWithin(Polygon polygon);
}

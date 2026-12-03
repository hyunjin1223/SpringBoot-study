package com.example.demo;

import com.example.demo.repository.PharmacyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.geo.Polygon;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PharmacyApplication implements ApplicationRunner {
    private final PharmacyRepository pharmacyRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        // 서울시청 좌표를 기준으로 반경 2km 안의 약국을 검색한다.
        // 좌표 위치는 지도에서 확인할 수 있다: https://www.google.com/maps/@37.5637072,126.9776214,16z

        // Point는 (경도, 위도) 순서로 좌표를 전달한다.
        var point = new Point(126.9776214, 37.5637072);
        var distance = new Distance(2.0, Metrics.KILOMETERS);
        var pharmacies = pharmacyRepository.findByLocationNear(point, distance);
        log.info("find {} pharmacies near", pharmacies.size());
        log.info("{}", pharmacies);

        // 서울의 대략적인 위도·경도 범위를 다각형 검색 영역으로 사용한다.
        // 북쪽 위도: 37.715133 / 남쪽 위도: 37.413294
        // 서쪽 경도: 126.734086 / 동쪽 경도: 127.269311

        // 서울시 대략적인 경계를 Polygon으로 만들어 영역 안의 약국을 조회한다.
        pharmacies = pharmacyRepository.findByLocationWithin(new Polygon(
                new Point(126.734086, 37.715133),
                new Point(127.269311, 37.715133),
                new Point(127.269311, 37.413294),
                new Point(126.734086, 37.413294)));
        log.info("find {} pharmacies within", pharmacies.size());
        log.info("{}", pharmacies);
    }
}

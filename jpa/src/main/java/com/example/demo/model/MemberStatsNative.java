package com.example.demo.model;

// Native SQL 조회 결과를 getter 이름으로 매핑하는 인터페이스 프로젝션이다.
public interface MemberStatsNative {
    String getName();
    String getEmail();
    Long getCount();
}

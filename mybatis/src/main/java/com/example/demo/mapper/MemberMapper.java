package com.example.demo.mapper;

import com.example.demo.model.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

// 메서드 이름과 같은 ID를 가진 SQL은 mapper/MemberMapper.xml에서 찾는다.
@Mapper
public interface MemberMapper {
    List<Member> selectAll();

    // @Param 이름은 XML에서 #{id}로 참조한다.
    Optional<Member> selectById(@Param("id") Long id);

    Optional<Member> selectByEmail(@Param("email") String email);

    List<Member> selectAllOrderByAgeAsc();

    List<Member> selectAllOrderBy(@Param("order") String order, @Param("dir") String dir);

    List<Member> selectByNameLike(@Param("name") String name);

    int selectAllCount();

    // 전달한 객체의 필드는 XML에서 #{member.name}처럼 사용할 수 있다.
    int insert(@Param("member") Member member);

    int update(@Param("member") Member member);

    int delete(@Param("member") Member member);

    int deleteById(@Param("id") Long id);

    int deleteAll();
}

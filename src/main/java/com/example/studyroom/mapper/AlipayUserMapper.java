package com.example.studyroom.mapper;

import com.example.studyroom.entity.AlipayUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

@Mapper
public interface AlipayUserMapper {

    AlipayUser selectByAccount(@Param("account") String account);

    AlipayUser selectById(@Param("id") Long id);

    int deductBalanceAtomic(@Param("id") Long id, @Param("amount") BigDecimal amount);

    int insert(AlipayUser alipayUser);
}

package com.hsc.hospital.config;

import com.baomidou.mybatisplus.extension.plugins.OptimisticLockerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.PaginationInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// Mybatis - plus 配置
@Configuration
public class MyBatisPlusConfig {

    /**
     * 分页插件配置
     * @return 分页插件拦截器
     */
    //拦截查询请求，分析SQL语句
    //根据不同数据库类型，自动添加分页SQL（如MySQL的LIMIT）
    //执行分页查询，获取分页结果
    //将结果封装到IPage对象中返回
    @Bean
    public PaginationInterceptor paginationInterceptor(){
        return new PaginationInterceptor();
    }

    /**
     * 乐观锁配置
     * @return 乐观锁拦截器
     */
    @Bean
    public OptimisticLockerInterceptor optimisticLockerInterceptor(){
        return new OptimisticLockerInterceptor();
    }


}

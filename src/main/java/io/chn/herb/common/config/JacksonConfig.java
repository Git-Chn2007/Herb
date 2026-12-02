package io.chn.herb.common.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Configuration
public class JacksonConfig {
    // TODO 完善Jackson配置
    private final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // 修改默认Jackson配置
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer () {
        return builder -> {
            // 更改Long类型序列化方式为String
            builder.serializerByType(Long.class, ToStringSerializer.instance);
            // 更改long基本数据类型序列化方式为String
            builder.serializerByType(Long.TYPE, ToStringSerializer.instance);

            // 更改日期序列化与反序列化
            builder.serializerByType(LocalDateTime.class, new LocalDateTimeSerializer(DATE_TIME));
            builder.serializerByType(LocalDate.class, new LocalDateSerializer(DATE));

            builder.deserializerByType(LocalDate.class, new LocalDateDeserializer(DATE));
            builder.deserializerByType(LocalDateTime.class, new LocalDateTimeDeserializer((DATE_TIME)));

            builder.featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            // 前端传字段不应导致400， 向后兼容
            builder.featuresToDisable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        };
    }
}

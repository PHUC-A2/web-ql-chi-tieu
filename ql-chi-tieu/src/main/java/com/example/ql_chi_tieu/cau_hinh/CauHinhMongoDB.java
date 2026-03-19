package com.example.ql_chi_tieu.cau_hinh;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Kích hoạt MongoDB Auditing để @CreatedDate và @LastModifiedDate hoạt động
 */
@Configuration
@EnableMongoAuditing
public class CauHinhMongoDB {
}

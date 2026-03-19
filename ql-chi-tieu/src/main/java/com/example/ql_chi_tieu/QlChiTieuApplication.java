package com.example.ql_chi_tieu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAsync

public class QlChiTieuApplication {

	public static void main(String[] args) {
		SpringApplication.run(QlChiTieuApplication.class, args);
	}

}

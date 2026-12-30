package com.example.banque_multi_operateurs;

import org.springframework.boot.SpringApplication;

public class TestBanqueMultiOperateursApplication {

	public static void main(String[] args) {
		SpringApplication.from(BanqueMultiOperateursApplication::main).with(PostgreSQLTestConfiguration.class).run(args);
	}

}
